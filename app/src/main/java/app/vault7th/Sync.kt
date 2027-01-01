package app.vault7th

import android.app.Application
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.MediaStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import java.io.File

/** Pasta do celular vigiada. [since]: só envia arquivos modificados depois desse instante (ms). */
class SyncFolder(val uri: String, val since: Long)

/**
 * Envia automaticamente para o cofre as fotos e vídeos novos das pastas escolhidas.
 * A verificação roda ao abrir o app, ao puxar para atualizar, quando o Android avisa que chegou
 * mídia nova (JobScheduler) e a cada ~15 min como reforço.
 */
class SyncManager(private val app: Application, private val prefs: Prefs, private val vault: Vault) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private val doneFile = File(app.filesDir, "sync_done.txt")
    private val done: MutableSet<String> = java.util.concurrent.ConcurrentHashMap.newKeySet<String>().also { s ->
        runCatching { if (doneFile.exists()) doneFile.forEachLine { l -> if (l.isNotBlank()) s.add(l) } }
    }

    val folders = MutableStateFlow(loadFolders())
    val enabled = MutableStateFlow(prefs.syncEnabled)
    val scanning = MutableStateFlow(false)
    val lastMsg = MutableStateFlow<String?>(null)

    private fun loadFolders(): List<SyncFolder> = runCatching {
        val a = JSONArray(prefs.syncFolders.ifBlank { "[]" })
        (0 until a.length()).map { val o = a.getJSONObject(it); SyncFolder(o.getString("u"), o.optLong("s", 0L)) }
    }.getOrDefault(emptyList())

    val wifiOnly = MutableStateFlow(prefs.syncWifiOnly)

    private fun onWifi(): Boolean {
        val cm = app.getSystemService(ConnectivityManager::class.java)
        return cm.getNetworkCapabilities(cm.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    }

    private fun waitingWifi() = prefs.syncWifiOnly && !onWifi()

    fun setWifiOnly(on: Boolean) {
        prefs.syncWifiOnly = on
        wifiOnly.value = on
        // O requisito de rede faz parte do agendamento: agenda de novo.
        SyncScheduler.cancel(app)
        refreshSchedule()
        if (waitingWifi()) hold() else scanNow()
    }

    /** Fora do Wi-Fi: tira o backup automático da fila; ele volta na próxima verificação com Wi-Fi. */
    private fun hold() {
        scope.launch {
            vault.ready.first { it }
            if (!waitingWifi()) return@launch
            val keys = vault.holdAutoUploads()
            if (keys.isNotEmpty()) synchronized(done) {
                done.removeAll(keys)
                runCatching { doneFile.writeText(done.joinToString("") { it + "\n" }) }
            }
            lastMsg.value = tr(R.string.waiting_for_wifi)
        }
    }

    /** Chamado uma vez, na abertura do app: acompanha a troca entre Wi-Fi e dados móveis. */
    fun watchNetwork() {
        var last: Boolean? = null
        fun changed(wifi: Boolean) {
            if (wifi == last) return
            last = wifi
            if (!prefs.syncWifiOnly) return
            if (wifi) scanNow() else hold()
        }
        runCatching {
            app.getSystemService(ConnectivityManager::class.java).registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) =
                    changed(caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))
                override fun onLost(network: Network) = changed(false)
            })
        }.onFailure { AppLog.error("Falha ao acompanhar a rede", it.message ?: "") }
        if (waitingWifi()) hold()
    }

    fun label(uri: String): String {
        val id = runCatching { DocumentsContract.getTreeDocumentId(Uri.parse(uri)) }.getOrDefault("")
        val path = id.substringAfter(':', "")
        return if (path.isEmpty()) tr(R.string.internal_storage) else path
    }

    fun setEnabled(on: Boolean) {
        prefs.syncEnabled = on
        enabled.value = on
        refreshSchedule()
        if (on) scanNow()
    }

    fun refreshSchedule() {
        if (active()) SyncScheduler.schedule(app) else SyncScheduler.cancel(app)
    }

    /** Reagenda o gatilho de mídia nova, se o backup continua ligado. */
    fun rearm() { if (active()) SyncScheduler.rearmTrigger(app) }

    // A chave "Sincronização automática" manda em tudo: desligada, nada é enviado sozinho.
    private fun active() = enabled.value && (folders.value.isNotEmpty() || prefs.autoBackup.isNotEmpty())

    /** Botão "Backup" dentro de uma pasta do aparelho: envia o que falta e os arquivos novos dela. */
    fun setFolderBackup(rel: String, on: Boolean) {
        prefs.autoBackup = if (on) prefs.autoBackup + rel else prefs.autoBackup - rel
        prefs.backupOff = if (on) prefs.backupOff - rel else prefs.backupOff + rel
        refreshSchedule()
        if (!on) return
        scope.launch {
            // Religar o botão tenta de novo o que ficou sem envio.
            mutex.withLock {
                synchronized(done) {
                    if (done.removeAll { it.startsWith("ms:$rel|") }) runCatching { doneFile.writeText(done.joinToString("") { it + "\n" }) }
                }
            }
            runCatching { scan() }
        }
    }

    /** Só marca como enviado quando o arquivo chegou ao TDLib: se o app for encerrado antes, ele entra de novo na próxima vez. */
    private fun markDone(key: String) {
        synchronized(done) {
            if (done.add(key)) runCatching { doneFile.appendText(key + "\n") }
        }
    }

    /** Envios na fila agora (nome|tamanho), para não mandar o mesmo arquivo duas vezes. */
    private fun queued() = vault.transfers.value
        .filter { it.up && (it.state == TState.Active || it.state == TState.Preparing) }
        .map { it.name + "|" + it.size }.toHashSet()

    private suspend fun backupFolders(): Int {
        val wanted = prefs.autoBackup
        if (!enabled.value || wanted.isEmpty()) return 0
        // Só compara com o cofre depois de a lista carregar por completo, para não duplicar.
        withTimeoutOrNull(5 * 60_000L) { vault.loadedOnce.first { it }; vault.loading.first { !it } } ?: return 0
        if (vault.error.value != null) return 0
        var count = 0
        for (al in scanLocalAlbums(app, vault)) {
            if (al.key !in wanted) continue
            val busy = queued()
            val fresh = al.pending.map { it to "ms:${al.key}|${it.name}|${it.size}" }
                .filter { (m, k) -> k !in done && (m.name + "|" + m.size) !in busy }
            if (fresh.isEmpty()) continue
            val keys = fresh.associate { it.first.uri to it.second }
            if (waitingWifi()) break
            vault.upload(fresh.map { it.first.uri }, "", false, al.name, { uri -> keys[uri]?.let(::markDone) }, keys)
            count += fresh.size
        }
        return count
    }

    fun scanNow() {
        scope.launch { runCatching { scan() } }
    }

    private class Entry(val uri: Uri, val key: String, val modified: Long, val origin: String)

    private fun list(tree: Uri, docId: String, dirName: String, depth: Int, out: MutableList<Entry>) {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId)
        val cols = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            DocumentsContract.Document.COLUMN_SIZE,
        )
        app.contentResolver.query(children, cols, null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0) ?: continue
                val name = c.getString(1) ?: ""
                val mime = c.getString(2) ?: ""
                val lm = c.getLong(3)
                val size = c.getLong(4)
                if (name.startsWith(".")) continue // .pending-…, .trashed-… e ocultos
                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                    if (depth < 3) list(tree, id, name, depth + 1, out)
                } else if (mime.startsWith("image/") || mime.startsWith("video/")) {
                    out.add(Entry(DocumentsContract.buildDocumentUriUsingTree(tree, id), "$id|$size|$lm", lm, dirName))
                }
            }
        }
    }

    /** Procura arquivos novos nas pastas e coloca na fila de envio. Devolve quantos foram enviados. */
    suspend fun scan(): Int = kotlinx.coroutines.withContext(Dispatchers.IO) { mutex.withLock {
        if (!active()) return@withLock 0
        if (waitingWifi()) { lastMsg.value = tr(R.string.waiting_for_wifi); return@withLock 0 }
        scanning.value = true
        try {
            withTimeoutOrNull(60_000) { vault.ready.first { it } } ?: return@withLock 0
            val now = System.currentTimeMillis()
            val fresh = ArrayList<Entry>()
            val fromFolders = backupFolders()
            // O que o botão "Backup" das pastas já enviou (ou está na fila) não é reenviado pela sincronização.
            val handled = queued().apply {
                done.filter { it.startsWith("ms:") }.forEach { add(it.substringAfter('|')) }
            }
            for (f in if (enabled.value) folders.value else emptyList()) {
                val tree = Uri.parse(f.uri)
                val all = ArrayList<Entry>()
                runCatching { list(tree, DocumentsContract.getTreeDocumentId(tree), label(f.uri).substringAfterLast('/'), 0, all) }
                for (e in all) {
                    val newer = e.modified > f.since || (f.since == 0L)
                    val nameSize = e.key.substringBeforeLast('|').let { it.substringBefore('|').substringAfterLast('/').substringAfterLast(':') + "|" + it.substringAfterLast('|') }
                    if (newer && e.key !in done && nameSize !in handled && now - e.modified > 4000) fresh.add(e)
                }
            }
            if (fresh.isEmpty()) {
                lastMsg.value = if (fromFolders > 0) tr(R.string.uploading_x_new_file_s_follow, fromFolders) else tr(R.string.nothing_new_to_upload)
                return@withLock fromFolders
            }
            // Um envio por pasta de origem: a legenda guarda de qual pasta do celular veio cada arquivo.
            if (waitingWifi()) { lastMsg.value = tr(R.string.waiting_for_wifi); return@withLock fromFolders }
            val keys = fresh.associate { it.uri to it.key }
            fresh.groupBy { it.origin }.forEach { (org, es) -> vault.upload(es.map { it.uri }, "", false, org, { uri -> keys[uri]?.let(::markDone) }, keys) }
            lastMsg.value = tr(R.string.uploading_x_new_file_s_follow, fresh.size)
            fresh.size + fromFolders
        } finally {
            scanning.value = false
        }
    } }

    /** Espera os envios terminarem (usado pelo job para o Android não encerrar o processo antes). */
    suspend fun awaitIdle() {
        withTimeoutOrNull(9 * 60_000L) {
            vault.transfers.first { l -> l.none { it.state == TState.Active || it.state == TState.Preparing } }
        }
    }
}

object SyncScheduler {
    const val ID_TRIGGER = 7101
    private const val ID_PERIODIC = 7102

    /**
     * Agenda o gatilho de mídia nova e o reforço periódico, sem mexer no que já está agendado
     * (reagendar o mesmo ID interrompe a tarefa que estiver rodando).
     */
    fun schedule(ctx: Context) {
        val js = ctx.getSystemService(JobScheduler::class.java)
        runCatching { if (js.getPendingJob(ID_PERIODIC) == null) js.schedule(periodic(ctx)) }
            .onFailure { AppLog.error("Falha ao agendar o backup periódico", it.message ?: "") }
        runCatching { if (js.getPendingJob(ID_TRIGGER) == null) js.schedule(trigger(ctx)) }
            .onFailure { AppLog.error("Falha ao agendar o backup de mídia nova", it.message ?: "") }
    }

    /** O gatilho é de uso único: ao terminar, a própria tarefa se agenda de novo. */
    fun rearmTrigger(ctx: Context) {
        runCatching { ctx.getSystemService(JobScheduler::class.java).schedule(trigger(ctx)) }
            .onFailure { AppLog.error("Falha ao agendar o backup de mídia nova", it.message ?: "") }
    }

    private fun periodic(ctx: Context) = JobInfo.Builder(ID_PERIODIC, ComponentName(ctx, SyncJobService::class.java))
        .setPeriodic(15 * 60 * 1000L)
        .network(ctx)
        .setPersisted(true)
        .build()

    // Sem setPersisted: o Android não aceita junto com gatilho de conteúdo. Depois de reiniciar o aparelho,
    // o job periódico abre o app e o gatilho é agendado de novo.
    private fun trigger(ctx: Context) = JobInfo.Builder(ID_TRIGGER, ComponentName(ctx, SyncJobService::class.java))
        .addTriggerContentUri(JobInfo.TriggerContentUri(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS))
        .addTriggerContentUri(JobInfo.TriggerContentUri(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS))
        .setTriggerContentUpdateDelay(2000)
        .setTriggerContentMaxDelay(10000)
        .network(ctx)
        .build()

    private fun JobInfo.Builder.network(ctx: Context): JobInfo.Builder =
        if (!(ctx.applicationContext as VaultApp).prefs.syncWifiOnly) setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
        else setRequiredNetwork(
            NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                // Sem isto, o Wi-Fi com VPN ligada não conta.
                .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN).build(),
        )

    fun cancel(ctx: Context) {
        runCatching {
            val js = ctx.getSystemService(JobScheduler::class.java)
            js.cancel(ID_TRIGGER)
            js.cancel(ID_PERIODIC)
        }
    }
}

class SyncJobService : JobService() {
    private val jobs = HashMap<Int, Job>()

    override fun onStartJob(params: JobParameters): Boolean {
        val app = application as VaultApp
        jobs[params.jobId] = CoroutineScope(Dispatchers.Main).launch {
            runCatching {
                app.sync.scan()
                app.sync.awaitIdle()
            }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }
            jobs.remove(params.jobId)
            if (params.jobId == SyncScheduler.ID_TRIGGER) {
                // Agendar o mesmo ID no lugar do jobFinished, como o Android pede para gatilhos de conteúdo.
                app.sync.rearm()
            } else {
                jobFinished(params, false)
                app.sync.refreshSchedule()
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        jobs.remove(params.jobId)?.cancel()
        return true
    }
}
