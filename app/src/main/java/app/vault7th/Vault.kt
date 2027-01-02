package app.vault7th

import android.app.Application
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.ContentUris
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

data class VaultItem(
    val msgId: Long,
    val fileId: Int,
    val name: String,
    val mime: String,
    val size: Long,
    val date: Int,
    val folder: String,       // "" = raiz; senão "/Pasta/Sub"
    val thumbFileId: Int,     // 0 = sem miniatura
    val isVideo: Boolean,
    val duration: Int,
    val labels: String = "",  // etiquetas separadas por " , " (vêm da legenda hv1)
    val caption: String = "",   // legenda original da mensagem (bloco hv1)
    val asFile: Boolean = false, // marcado como "arquivo": não aparece na Galeria, só na aba Arquivos
    val fav: Boolean = false,    // favorito
    val secret: Boolean = false, // guardado no Cofre (chave sec=1 na legenda hv1)
    val partGid: String = "",    // arquivo grande dividido: id do grupo de partes
    val parts: List<PartRef> = emptyList(), // partes (ordenadas) quando é um arquivo dividido
    val origin: String = "",     // pasta do celular de onde o arquivo foi enviado (ex.: "Screenshots")
    val manualAlbum: Boolean = false,  // [origin] é um álbum criado pela pessoa (chave al=1)
    val backupOrigin: Boolean = false, // [origin] veio só do envio/backup (chave bk=1)
    val hvFile: String = "",     // formato hv1: ID do arquivo ("" = mensagem sem hv1)
    val hvDir: String = "",      // formato hv1: ID da pasta ("" = raiz)
    val trashedAt: Long = 0L,    // ms em que foi para a Lixeira (0 = fora dela); vem da legenda hv1 (del=)
    val geo: String = "", // "lat,lon" lido no envio (chave g= da legenda hv1); vazio = sem localização
    val fileFav: Boolean = false, // favorito da aba Arquivos (chave ff=1 na legenda hv1; separado do favorito da Galeria)
    val ar: Float = 1f,           // proporção largura/altura (Mosaico da Galeria); 1 = desconhecida
    val uploadedAt: Int = 0,      // quando foi enviado ao cofre (data da mensagem). [date] é a data de criação (t=), se existir.
) {
    /** Data de envio ao cofre. Usada nos cards do topo da Galeria e em "Recentes". */
    val sentAt: Int get() = if (uploadedAt > 0) uploadedAt else date
    /** Todas as mensagens que formam este item (1 normalmente; várias se for um arquivo dividido). */
    val allMsgIds: List<Long> get() = if (parts.isEmpty()) listOf(msgId) else parts.map { it.msgId }
    val isImage get() = mime.startsWith("image/")
    val isMedia get() = isImage || isVideo
    /** Aparece na Galeria: foto/vídeo que não foi marcado como "arquivo". */
    val showInGallery get() = isMedia && !asFile
}

/** Uma parte de um arquivo maior que o limite do Telegram (enviado dividido, remontado ao baixar). */
data class PartRef(
    val msgId: Long, val fileId: Int, val size: Long,
    val idx: Int, val name: String, val caption: String,
)

/** Tamanho de cada parte (abaixo dos 2 GB do Telegram). */
const val PART_SIZE = 1_950_000_000L

/** Quantas transferências concluídas/falhas ficam na lista do gestor (as da fila e ativas ficam sempre). */
private const val MAX_FINISHED_TRANSFERS = 100

/** Quantos downloads rodam ao mesmo tempo (o resto espera na fila, em ordem). */
private const val DL_PARALLEL = 3
/** Arquivo maior que isso baixa sozinho (nenhum outro download roda junto). */
private const val DL_BIG_BYTES = 10L * 1024 * 1024

enum class TState { Preparing, Active, Done, Failed }

data class Transfer(
    val id: Long,
    val name: String,
    val up: Boolean,
    val progress: Float,
    val state: TState,
    val error: String? = null,
    val item: VaultItem? = null,   // downloads: o item (miniatura e tamanho no gestor)
    val path: String? = null,      // downloads concluídos: onde foi salvo
    val uri: String? = null,       // downloads concluídos: Uri do arquivo salvo (para abrir/compartilhar)
    val src: String? = null,       // envios: Uri de origem (para mostrar a miniatura no gestor)
    val startedAt: Long = 0,       // ms: quando começou a transferir
    val doneAt: Long = 0,          // ms: quando terminou (tempo total = doneAt - startedAt)
    val speedBps: Long = 0,        // bytes/s (média suavizada)
    val etaSec: Long = -1,         // segundos restantes; -1 = ainda calculando
    val lastAt: Long = 0,          // amostragem interna da velocidade
    val lastBytes: Long = 0,
    val size: Long = 0,            // envios: tamanho do arquivo (downloads usam item.size)
)

/** Atualiza progresso e recalcula velocidade/ETA no máximo a cada ~700 ms. */
private fun Transfer.withProgress(frac: Float, totalFallback: Long): Transfer {
    val now = System.currentTimeMillis()
    val start = if (startedAt > 0) startedAt else now
    val total = item?.size?.takeIf { it > 0 } ?: totalFallback
    val bytes = (frac.toDouble() * total).toLong()
    if (lastAt == 0L) return copy(progress = frac, startedAt = start, lastAt = now, lastBytes = bytes)
    val dt = now - lastAt
    if (dt < 700) return copy(progress = frac, startedAt = start)
    val inst = ((bytes - lastBytes).coerceAtLeast(0) * 1000.0 / dt)
    val bps = if (speedBps == 0L) inst.toLong() else (speedBps * 0.7 + inst * 0.3).toLong()
    val eta = if (bps > 0 && total > bytes) (total - bytes) / bps else -1L
    return copy(progress = frac, startedAt = start, speedBps = bps, etaSec = eta, lastAt = now, lastBytes = bytes)
}

fun normalizeFolder(p: String): String {
    val parts = p.split("/").map { it.trim() }.filter { it.isNotEmpty() }
    return if (parts.isEmpty()) "" else "/" + parts.joinToString("/")
}

private val IMAGE_MIME_BY_EXT = mapOf(
    "png" to "image/png", "jpg" to "image/jpeg", "jpeg" to "image/jpeg", "webp" to "image/webp",
    "gif" to "image/gif", "bmp" to "image/bmp", "heic" to "image/heic", "heif" to "image/heif", "hif" to "image/heif",
)

private val VIDEO_EXT = setOf("mp4", "mkv", "mov", "webm", "avi", "3gp", "m4v", "ts")

/** Lê a mensagem do cofre. Só o formato próprio (hv1) guarda pasta, favorito, etiquetas, partes e lixeira; sem ele o item fica solto na raiz. */
fun TdApi.Message.toItem(): VaultItem? {
    val base = (toItemBase() ?: return null).let { it.copy(uploadedAt = it.date) } // aqui date ainda é a da mensagem
    val cap = when (val c = content) {
        is TdApi.MessageDocument -> c.caption?.text
        is TdApi.MessageVideo -> c.caption?.text
        is TdApi.MessageAnimation -> c.caption?.text
        is TdApi.MessagePhoto -> c.caption?.text
        else -> null
    }.orEmpty()
    val hv = HvCaption.parse(cap) ?: return base.copy(caption = cap)
    val taken = hv.extra["t"]?.toIntOrNull()?.takeIf { it > 0 }
    var out = base.copy(
        date = taken ?: base.date,
        name = hv.extra["n"]?.takeIf { it.isNotBlank() } ?: base.name,
        caption = cap, hvFile = hv.file, hvDir = hv.dir, labels = hv.labels.joinToString(" , "),
        fav = hv.fav, asFile = hv.asFile, origin = hv.origin, trashedAt = hv.trashedAt * 1000L,
        fileFav = hv.extra["ff"] == "1", manualAlbum = hv.extra["al"] == "1", backupOrigin = hv.extra["bk"] == "1", secret = hv.extra["sec"] == "1",
        geo = hv.extra["g"].orEmpty(),
    )
    if (content is TdApi.MessageDocument && hv.part >= 0) {
        out = out.copy(partGid = hv.file, parts = listOf(PartRef(id, base.fileId, base.size, hv.part, base.name, cap)))
    }
    return out
}

/** Junta as partes de um arquivo dividido num único item (usa a primeira parte como representante). */
private fun buildGroup(g: List<VaultItem>): VaultItem {
    val parts = g.flatMap { it.parts }.distinctBy { it.idx }.sortedBy { it.idx }
    val first = g.minByOrNull { it.parts.firstOrNull()?.idx ?: Int.MAX_VALUE } ?: g.first()
    val p0 = parts.first()
    // O nome original é o da parte 0; se ela não foi carregada, tira o prefixo numérico da parte k.
    val origName = parts.firstOrNull { it.idx == 0 }?.name ?: p0.name.removePrefix((p0.idx - 1).coerceAtLeast(0).toString())
    val ext = origName.substringAfterLast('.', "").lowercase()
    var mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: ""
    if (mime.startsWith("image/") || mime.startsWith("video/")) mime = "" // arquivo dividido: só na aba Arquivos
    return first.copy(name = origName, size = parts.sumOf { it.size }, mime = mime, thumbFileId = 0, isVideo = false, duration = 0, asFile = true, parts = parts)
}

private fun groupParts(list: List<VaultItem>): List<VaultItem> {
    if (list.none { it.partGid.isNotEmpty() }) return list
    val out = ArrayList<VaultItem>(list.size)
    val groups = LinkedHashMap<String, MutableList<VaultItem>>()
    for (x in list) if (x.partGid.isEmpty()) out.add(x) else groups.getOrPut(x.partGid) { ArrayList() }.add(x)
    for ((_, g) in groups) out.add(buildGroup(g))
    return out.sortedByDescending { it.date }
}

/** Proporção largura/altura limitada (panoramas e tiras muito finas não quebram o Mosaico). */
private fun arOf(w: Int, h: Int): Float = if (w > 0 && h > 0) (w.toFloat() / h).coerceIn(0.5f, 2.2f) else 1f

private fun TdApi.Message.toItemBase(): VaultItem? {
    val c = content
    return when (c) {
        is TdApi.MessageDocument -> {
            val d = c.document
            val ext = (d.fileName ?: "").substringAfterLast('.', "").lowercase()
            val rawMime = d.mimeType ?: ""
            // iPhone/outros clientes às vezes mandam HEIC sem tipo ou como application/octet-stream.
            val mime = if (rawMime.isBlank() || rawMime == "application/octet-stream") IMAGE_MIME_BY_EXT[ext] ?: rawMime else rawMime
            // Sem limite de tamanho: imagens grandes (PNG de 10 MB+) sem miniatura do Telegram
            // usam o próprio arquivo, e thumbPath() gera uma miniatura pequena em cache.
            val thumb = d.thumbnail?.file?.id
                ?: if (mime.startsWith("image/") && d.document.size > 0L) d.document.id else 0
            val isVid = mime.startsWith("video/") || ext in VIDEO_EXT
            VaultItem(id, d.document.id, d.fileName ?: "arquivo", mime, d.document.size, date,
                "", thumb, isVid, 0, ar = arOf(d.thumbnail?.width ?: 0, d.thumbnail?.height ?: 0))
        }
        is TdApi.MessageVideo -> {
            val v = c.video
            VaultItem(id, v.video.id, v.fileName ?: "video_$id.mp4", v.mimeType ?: "video/mp4", v.video.size, date,
                "", v.thumbnail?.file?.id ?: 0, true, v.duration, ar = arOf(v.width, v.height))
        }
        is TdApi.MessageAnimation -> {
            val a = c.animation
            VaultItem(id, a.animation.id, a.fileName ?: "gif_$id.mp4", a.mimeType ?: "video/mp4", a.animation.size, date,
                "", a.thumbnail?.file?.id ?: 0, true, a.duration, ar = arOf(a.width, a.height))
        }
        is TdApi.MessagePhoto -> {
            val sizes = c.photo.sizes
            if (sizes.isEmpty()) return null
            val big = sizes.maxByOrNull { it.width * it.height } ?: return null
            val thumb = sizes.sortedBy { it.width }.firstOrNull { it.width >= 300 } ?: big
            VaultItem(id, big.photo.id, "foto_$id.jpg", "image/jpeg", big.photo.size, date,
                "", thumb.photo.id, false, 0, ar = arOf(big.width, big.height))
        }
        else -> null
    }
}

class Vault(private val app: Application, private val td: TdService, private val prefs: Prefs) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Tudo que existe no cofre, inclusive o que está na Lixeira. */
    val itemsAll = MutableStateFlow<List<VaultItem>>(emptyList())

    /** Lixeira: guardada na legenda (del=) de cada mensagem, então vale em todos os aparelhos. id da mensagem -> quando foi para lá (ms). */
    val trash: kotlinx.coroutines.flow.StateFlow<Map<Long, Long>> =
        itemsAll.map { l -> l.filter { it.trashedAt > 0 }.associate { it.msgId to it.trashedAt } }
            .stateIn(scope, kotlinx.coroutines.flow.SharingStarted.Eagerly, emptyMap())

    /** Pastas guardadas no Cofre (só a de cima; subpastas seguem junto). */
    val secretRoots = MutableStateFlow<Set<String>>(emptySet())
    fun inSecret(folder: String, roots: Set<String> = secretRoots.value) = roots.any { folder == it || folder.startsWith("$it/") }

    private fun visible(trashed: Boolean) = kotlinx.coroutines.flow.combine(itemsAll, secretRoots) { l, r ->
        l.filter { (it.trashedAt > 0) == trashed && !it.secret && !inSecret(it.folder, r) }
    }

    /** O que as telas enxergam: sem a Lixeira e sem o Cofre. */
    val items: kotlinx.coroutines.flow.StateFlow<List<VaultItem>> =
        visible(false).stateIn(scope, kotlinx.coroutines.flow.SharingStarted.Eagerly, emptyList())
    val trashedItems: kotlinx.coroutines.flow.StateFlow<List<VaultItem>> =
        visible(true).map { l -> l.sortedByDescending { it.trashedAt } }
            .stateIn(scope, kotlinx.coroutines.flow.SharingStarted.Eagerly, emptyList())
    val loading = MutableStateFlow(false)
    /** true depois da primeira lista completa do cofre (o backup só compara a partir daí). */
    val loadedOnce = MutableStateFlow(false)
    /** Caminhos de todas as pastas registradas (inclui as vazias). */
    val registryFolders = MutableStateFlow<Set<String>>(emptySet())
    val publicFolders = kotlinx.coroutines.flow.combine(registryFolders, secretRoots) { f, r -> f.filterNot { inSecret(it, r) }.toSet() }
    /** Pastas do formato hv1 (uma mensagem de texto por pasta). */
    @Volatile private var hvIndex = HvFolderIndex()
    private val hvMutex = Mutex()
    /** Carregamento em páginas de 100: itens já lidos e fração estimada (null = total desconhecido). */
    val loadedCount = MutableStateFlow(0)
    val loadFraction = MutableStateFlow<Float?>(null)
    val ready = MutableStateFlow(false)
    /** Seu nome no Telegram (mostrado na aba Você). */
    val meName = MutableStateFlow("")
    /** Foto de perfil do Telegram (arquivo local), se houver. */
    val meAvatar = MutableStateFlow<String?>(null)
    val error = MutableStateFlow<String?>(null)
    val transfers = MutableStateFlow<List<Transfer>>(emptyList())

    private var chatId = 0L
    /** Miniatura escolhida para cada pasta (caminho -> msgId). Vem do registro hv1 da pasta (campo cover), sincroniza entre aparelhos. */
    val folderCovers = MutableStateFlow<Map<String, Long>>(emptyMap())

    /** Caminhos das pastas marcadas como favoritas na aba Arquivos. */
    val folderFavs = MutableStateFlow<Set<String>>(emptySet())

    /** Favorita (ou desfavorita) uma pasta: o campo "ff" do registro hv1 da pasta; vale em todos os aparelhos. */
    fun setFolderFav(path: String, fav: Boolean) {
        folderFavs.value = if (fav) folderFavs.value + path else folderFavs.value - path
        scope.launch {
            runCatching {
                val id = ensureHvFolder(normalizeFolder(path))
                val rec = hvIndex[id] ?: return@runCatching
                saveHvFolder(rec.copy(fav = fav))
            }.onFailure { toast(it.message ?: tr(R.string.couldn_t_add_the_folder_to)) }
            refreshCovers()
        }
    }

    private fun refreshCovers() {
        secretRoots.value = hvIndex.all().filter { it.sec }.map { hvIndex.pathOf(it.id) }.toSet()
        folderFavs.value = hvIndex.all().filter { it.fav }.map { hvIndex.pathOf(it.id) }.toSet()
        val byFile = HashMap<String, Long>()
        for (x in itemsAll.value) if (x.hvFile.isNotEmpty() && x.trashedAt == 0L) byFile.putIfAbsent(x.hvFile, x.msgId)
        val m = LinkedHashMap<String, Long>()
        for (r in hvIndex.all()) {
            if (r.cover.isEmpty()) continue
            val id = byFile[r.cover] ?: continue
            m[hvIndex.pathOf(r.id)] = id
        }
        folderCovers.value = m
    }

    /** Define (ou remove, com null) a miniatura da pasta [path]. */
    fun setFolderCover(path: String, msgId: Long?) {
        val file = msgId?.let { id -> itemsAll.value.firstOrNull { it.msgId == id }?.hvFile }.orEmpty()
        // Atualiza na hora; o registro da pasta é gravado em seguida.
        folderCovers.value = if (msgId == null) folderCovers.value - path else folderCovers.value + (path to msgId)
        scope.launch {
            runCatching {
                val id = ensureHvFolder(normalizeFolder(path))
                val rec = hvIndex[id] ?: return@runCatching
                saveHvFolder(rec.copy(cover = file))
            }.onFailure { toast(it.message ?: tr(R.string.couldn_t_save_the_thumbnail)) }
            refreshCovers()
        }
    }

    private var started = false
    private val nextId = AtomicLong(1)
    /** Mesma regra do download: até DL_PARALLEL envios juntos; arquivo acima de 10 MB pega todas as vagas e sobe sozinho. */
    private val upSem = Semaphore(DL_PARALLEL)
    private val upGate = Mutex()
    private val thumbSem = Semaphore(6)
    private val bigThumbSem = Semaphore(2) // miniaturas geradas a partir do arquivo original (grandes)
    private val thumbDir get() = File(app.cacheDir, "thumbs2")
    private val housekeeping = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val thumbWrites = java.util.concurrent.atomic.AtomicInteger(0)
    init { housekeeping.launch { trimThumbCache() } }

    /** Chamado a cada miniatura gravada: de tempos em tempos confere o tamanho total do cache. */
    private fun thumbWritten() {
        if (thumbWrites.incrementAndGet() % 30 == 0) housekeeping.launch { trimThumbCache() }
    }

    /** Mantém o cache de miniaturas abaixo de [THUMB_CACHE_MAX] apagando as mais antigas primeiro. */
    private fun trimThumbCache() {
        runCatching {
            File(app.cacheDir, "thumbs").takeIf { it.exists() }?.deleteRecursively() // cache antigo (512 px)
            val marker = File(thumbDir, ".v2")
            if (!marker.exists()) {
                thumbDir.listFiles()?.filter { it.name.endsWith(".v") }?.forEach { it.delete() } // quadros pretos de versões antigas
                thumbDir.mkdirs()
                marker.createNewFile()
            }
            val files = thumbDir.listFiles()?.filter { it.isFile } ?: return
            var total = files.sumOf { it.length() }
            if (total <= THUMB_CACHE_MAX) return
            val goal = (THUMB_CACHE_MAX * 0.8).toLong()
            for (f in files.sortedBy { it.lastModified() }) {
                if (total <= goal) break
                total -= f.length()
                f.delete()
            }
        }
    }
    private val viewSem = Semaphore(2)
    private val dlSem = Semaphore(DL_PARALLEL)
    /** Quem pega vagas entra um de cada vez, na ordem: o arquivo grande junta todas as vagas e roda sozinho. */
    private val dlGate = Mutex()
    private fun dlWeight(item: VaultItem): Int = if (item.size > DL_BIG_BYTES) DL_PARALLEL else 1
    private suspend fun dlAcquire(w: Int) {
        var got = 0
        try {
            dlGate.withLock { repeat(w) { dlSem.acquire(); got++ } }
        } catch (e: Throwable) {
            repeat(got) { dlSem.release() }
            throw e
        }
    }
    private fun dlRelease(w: Int) { repeat(w) { dlSem.release() } }
    /** Pausa geral: os downloads em andamento terminam o arquivo atual; a fila só volta a andar ao retomar. */
    val dlPaused = MutableStateFlow(false)
    fun setDownloadsPaused(p: Boolean) { dlPaused.value = p; upPaused.value = p }
    /** Pausa dos envios: o que já está subindo termina; os da fila esperam. */
    private val upPaused = MutableStateFlow(false)
    private val upJobs = ConcurrentHashMap<Long, kotlinx.coroutines.Job>()
    /** Downloads na fila ainda não iniciados (cancelar = tirar daqui; a fila pula os que não estão mais aqui). */
    private val dlQueued = ConcurrentHashMap.newKeySet<Long>()
    private val dlJobs = ConcurrentHashMap<Long, kotlinx.coroutines.Job>()
    /** transferência -> (parte atual, total de partes): o progresso é calculado sobre o arquivo todo. */
    private val partInfo = ConcurrentHashMap<Long, Pair<Int, Int>>()
    private val partWait = ConcurrentHashMap<Long, kotlinx.coroutines.CompletableDeferred<String?>>()
    private val fileToTransfer = ConcurrentHashMap<Int, Long>()
    private val msgToTransfer = ConcurrentHashMap<Long, Pair<Long, File>>()
    private val earlyDone = ConcurrentHashMap<Long, String>() // oldMessageId -> erro ("" = ok)

    init {
        // Terminou o último envio em andamento: recarrega a lista sozinha (sem precisar puxar para atualizar).
        scope.launch {
            var wasUploading = false
            transfers.collect { list ->
                val uploading = list.any { it.up && (it.state == TState.Active || it.state == TState.Preparing) }
                if (wasUploading && !uploading) {
                    delay(800)
                    reload()
                }
                wasUploading = uploading
            }
        }
        scope.launch { td.updates.collect { onUpdate(it) } }
        scope.launch {
            td.auth.collect { st ->
                if (st is AuthState.Ready) start() else resetState()
            }
        }
        // Avisos de envio: progresso enquanto sobe e um resumo ao terminar (também com o app fechado).
        scope.launch {
            val batch = HashSet<Long>()
            var doneBefore = 0
            var last = 0L
            transfers.collect { l ->
                val active = l.filter { it.up && (it.state == TState.Active || it.state == TState.Preparing) }
                if (active.isNotEmpty()) {
                    if (batch.isEmpty()) doneBefore = transferTotals.value.upDone
                    val fresh = active.count { batch.add(it.id) }
                    val now = android.os.SystemClock.uptimeMillis()
                    if (fresh == 0 && now - last < 1000) return@collect
                    last = now
                    val sum = active.sumOf { it.progress.toDouble() } + (batch.size - active.size)
                    UploadNotify.progress(app, active.size, (sum / batch.size * 100).toInt())
                } else if (batch.isNotEmpty()) {
                    delay(300)
                    val ok = (transferTotals.value.upDone - doneBefore).coerceAtLeast(0)
                    val failed = l.count { it.id in batch && it.state == TState.Failed && it.error != tr(R.string.canceled) }
                    val first = l.firstOrNull { it.id in batch && it.state == TState.Done }?.name.orEmpty()
                    batch.clear()
                    UploadNotify.finished(app, ok, failed, first)
                }
            }
        }
        scope.launch {
            var last = 0L
            transfers.collect { l ->
                val active = l.filter { !it.up && (it.state == TState.Active || it.state == TState.Preparing) }
                if (active.isEmpty()) return@collect
                val now = android.os.SystemClock.uptimeMillis()
                if (now - last < 600) return@collect
                last = now
                DownloadNotify.progress(app, active.size, (active.map { it.progress }.average() * 100).toInt())
            }
        }
        scope.launch {
            transfers.map { l -> l.any { it.state == TState.Active || it.state == TState.Preparing } }
                .distinctUntilChanged()
                .collectLatest { on ->
                    if (on) setService(true)
                    else {
                        // Espera um pouco antes de parar: entre um download e o próximo da fila a lista fica
                        // "sem ativos" por um instante; ligar/desligar o serviço nesse vai-e-vem derruba o app
                        // (o Android exige startForeground logo após startForegroundService).
                        delay(4000)
                        setService(false)
                    }
                }
        }
    }

    private fun setService(on: Boolean) {
        try {
            val i = Intent(app, TransferService::class.java)
            if (on) ContextCompat.startForegroundService(app, i) else app.stopService(i)
        } catch (_: Throwable) {
        }
    }

    @Synchronized
    private fun resetState() {
        started = false
        ready.value = false
        loadedOnce.value = false
        itemsAll.value = emptyList()
    }

    @Synchronized
    private fun start() {
        if (started) return
        started = true
        scope.launch {
            try {
                error.value = null
                chatId = resolveChat()
                prefs.chatId = chatId
                ready.value = true
                scope.launch { trimDownloads() }
                loadAll()
            } catch (e: Throwable) {
                error.value = e.message ?: tr(R.string.error_opening_the_vault)
                started = false
            }
        }
    }

    fun retry() {
        resetState()
        start()
    }

    fun reload() {
        if (!ready.value || loading.value) return
        scope.launch { runCatching { loadAll() }.onFailure { error.value = it.message } }
    }

    /** O cofre são as "Mensagens salvas": o chat privado com você mesmo (id = seu user id). */
    private suspend fun resolveChat(): Long {
        val me = td.call(TdApi.GetMe())
        meName.value = listOf(me.firstName, me.lastName).filter { !it.isNullOrBlank() }.joinToString(" ")
        me.profilePhoto?.let { ph ->
            scope.launch {
                runCatching {
                    val f = td.call(TdApi.DownloadFile().apply { fileId = ph.big.id; priority = 1; synchronous = true })
                    val p = f.local?.path
                    if (!p.isNullOrEmpty() && File(p).exists()) meAvatar.value = p
                }
            }
        }
        val chat = td.call(TdApi.CreatePrivateChat().apply {
            userId = me.id
            force = false
        })
        return chat.id
    }

    private suspend fun loadAll() {
        loading.value = true
        try {
            val firstLoad = itemsAll.value.isEmpty()
            val estimate = itemsAll.value.size // total da carga anterior, base da barra de progresso
            loadedCount.value = 0
            loadFraction.value = null
            val acc = ArrayList<VaultItem>()
            val hvRecs = ArrayList<HvFolder>()
            var from = 0L
            var lastPub = 0 // publicações parciais espaçadas: reprocessar a lista inteira a cada 100 mensagens pesa com milhares de arquivos
            while (true) {
                val r = td.call(TdApi.GetChatHistory().apply {
                    chatId = this@Vault.chatId
                    fromMessageId = from
                    offset = 0
                    limit = 100
                    onlyLocal = false
                })
                if (r.messages.isEmpty()) break
                for (m in r.messages) {
                    val x = m.toItem()
                    if (x != null) acc.add(x)
                    else (m.content as? TdApi.MessageText)?.text?.text?.let { t -> HvFolder.parse(t, m.id)?.let { hvRecs.add(it) } }
                }
                from = r.messages.last().id
                if (firstLoad && hvRecs.isNotEmpty()) hvIndex = HvFolderIndex(hvRecs)
                loadedCount.value = acc.size
                loadFraction.value = if (estimate > 0) (acc.size.toFloat() / estimate).coerceIn(0.02f, 0.97f) else null
                // Só publica resultados parciais na primeira carga (lista vazia). Ao atualizar, mantém a lista atual
                // até terminar, senão itens somem/aparecem e as contagens da Galeria oscilam.
                // O Telegram costuma devolver só 1 mensagem no primeiro pedido (a última enviada): publicar já mostrava
                // uma foto solta no topo. A primeira publicação espera um bloco de 200.
                val due = if (lastPub == 0) acc.size >= 200 else acc.size - lastPub >= 1500
                if (firstLoad && due) { itemsAll.value = resolveAll(acc); lastPub = acc.size }
            }
            hvIndex = HvFolderIndex(hvRecs)
            itemsAll.value = resolveAll(acc)
            registryFolders.value = hvIndex.allPaths()
            refreshCovers()
            loadedOnce.value = true
        } finally {
            loading.value = false
            loadFraction.value = null
        }
    }

    /** A pasta de cada item vem do registro hv1 (ID da pasta -> caminho). Pasta ainda não carregada aparece pelo começo do ID, nunca na raiz. */
    private fun resolveItem(x: VaultItem): VaultItem =
        if (x.hvDir.isNotEmpty()) x.copy(folder = hvIndex.pathOf(x.hvDir)) else x

    private fun resolveAll(acc: List<VaultItem>): List<VaultItem> =
        groupParts(acc.distinctBy { it.msgId }.map { x -> resolveItem(x) }).sortedByDescending { it.date }

    // ---------- atualizações do TDLib ----------

    private fun onUpdate(u: TdApi.Object) {
        when (u) {
            is TdApi.UpdateFile -> onFile(u.file)
            is TdApi.UpdateMessageSendSucceeded -> {
                hvIndex = hvIndex.remapMsg(u.oldMessageId, u.message.id)
                if (u.message.chatId == chatId) u.message.toItem()?.let { x -> addItem(resolveItem(x)) }
                finishSend(u.oldMessageId, null)
                (u.message.content as? TdApi.MessageDocument)?.document?.document?.local?.path
                    ?.takeIf { it.startsWith(File(app.cacheDir, "up").absolutePath) }?.let { cleanup(File(it)) }
                // O servidor só gera a miniatura de vídeo/GIF depois do envio: relê a mensagem para a capa aparecer logo.
                if (u.message.chatId == chatId) refreshThumbLater(u.message.id, 2_500L, 8_000L, 25_000L)
            }
            is TdApi.UpdateMessageContent -> if (u.chatId == chatId) {
                val cur = itemsAll.value.firstOrNull { it.msgId == u.messageId }
                if (cur != null && cur.partGid.isEmpty() && (cur.thumbFileId == 0 || cur.thumbFileId == cur.fileId)) refreshThumbLater(u.messageId, 300L)
            }
            is TdApi.UpdateMessageSendFailed -> finishSend(u.oldMessageId, u.error?.message ?: tr(R.string.upload_failed))
            else -> Unit
        }
    }

    // ---------- backup automático em espera do Wi-Fi ----------

    private val autoIds: MutableSet<Long> = ConcurrentHashMap.newKeySet()
    private val autoPendingFile by lazy { File(app.filesDir, "auto_pending.txt") }
    /** Mensagens do backup automático ainda subindo (id → chave do arquivo). Fica em disco: o TDLib retoma sozinho ao reabrir. */
    private val autoPending: MutableMap<Long, String> by lazy {
        val m = ConcurrentHashMap<Long, String>()
        runCatching { autoPendingFile.forEachLine { l -> l.substringBefore('\t').toLongOrNull()?.let { m[it] = l.substringAfter('\t') } } }
        m
    }

    @Synchronized private fun saveAutoPending() {
        runCatching { autoPendingFile.writeText(autoPending.entries.joinToString("") { "${it.key}\t${it.value}\n" }) }
    }

    /** Tira da fila só o que é backup automático. Devolve as chaves que precisam ser enviadas de novo depois. */
    suspend fun holdAutoUploads(): Set<String> {
        val ids = transfers.value.filter { it.id in autoIds && (it.state == TState.Active || it.state == TState.Preparing) }.map { it.id }.toHashSet()
        for (id in ids) upJobs.remove(id)?.cancel()
        msgToTransfer.entries.filter { it.value.first in ids }.forEach { msgToTransfer.remove(it.key)?.let { p -> cleanup(p.second) } }
        transfers.update { l -> l.filter { it.id !in ids } }
        autoIds.removeAll(ids)
        val waiting = HashMap(autoPending)
        if (waiting.isEmpty()) return emptySet()
        val ok = runCatching {
            td.call(TdApi.DeleteMessages().apply { chatId = this@Vault.chatId; messageIds = waiting.keys.toLongArray(); revoke = true })
        }.isSuccess
        if (!ok) return emptySet()
        waiting.keys.forEach { autoPending.remove(it) }
        saveAutoPending()
        return waiting.values.toSet()
    }

    private fun finishSend(oldId: Long, err: String?) {
        if (autoPending.remove(oldId) != null) saveAutoPending()
        partWait.remove(oldId)?.let { it.complete(err); return }
        val tr = synchronized(msgToTransfer) {
            msgToTransfer.remove(oldId).also { if (it == null) earlyDone[oldId] = err ?: "" }
        } ?: return
        cleanup(tr.second)
        if (err == null) setTransfer(tr.first) { copy(progress = 1f, state = TState.Done) }
        else setTransfer(tr.first) { copy(state = TState.Failed, error = err) }
    }

    /** O TDLib avisa o progresso dezenas de vezes por segundo; repassa à tela no máximo ~5 vezes por segundo por transferência. */
    private val lastProgressAt = ConcurrentHashMap<Long, Long>()

    private fun progressDue(tid: Long): Boolean {
        val now = System.currentTimeMillis()
        if (now - (lastProgressAt[tid] ?: 0L) < 200L) return false
        lastProgressAt[tid] = now
        return true
    }

    /**
     * Relê a mensagem e atualiza só a miniatura do item (campo thumbFileId). Pára assim que o item tem a miniatura do
     * Telegram. Sem isso, um vídeo/GIF recém-enviado ficaria sem capa até a lista ser recarregada.
     */
    private fun refreshThumbLater(msgId: Long, vararg delaysMs: Long) {
        scope.launch {
            for (d in delaysMs) {
                delay(d)
                val cur = itemsAll.value.firstOrNull { it.msgId == msgId } ?: return@launch
                if (cur.partGid.isNotEmpty() || (cur.thumbFileId != 0 && cur.thumbFileId != cur.fileId)) return@launch
                val m = runCatching { td.call(TdApi.GetMessage().apply { chatId = this@Vault.chatId; messageId = msgId }) }.getOrNull() ?: continue
                val x = m.toItem() ?: continue
                if (x.thumbFileId != 0 && x.thumbFileId != cur.thumbFileId) {
                    itemsAll.update { l -> l.map { if (it.msgId == msgId) it.copy(thumbFileId = x.thumbFileId) else it } }
                    return@launch
                }
            }
        }
    }

    private fun onFile(f: TdApi.File) {
        val tid = fileToTransfer[f.id] ?: return
        if (!progressDue(tid)) return
        val pi = partInfo[tid]
        fun overall(frac: Float) = if (pi != null) ((pi.first + frac) / pi.second).coerceIn(0f, 1f) else frac.coerceIn(0f, 1f)
        val parts = (pi?.second ?: 1).toLong()
        if (f.remote.isUploadingActive && f.size > 0) {
            setTransfer(tid) { withProgress(overall(f.remote.uploadedSize.toFloat() / f.size), f.size * parts).copy(state = TState.Active) }
        } else if (f.local.isDownloadingActive) {
            val total = if (f.size > 0) f.size else f.expectedSize
            if (total > 0) setTransfer(tid) { withProgress(overall(f.local.downloadedSize.toFloat() / total), total * parts) }
        }
    }

    private fun addItem(it: VaultItem) {
        itemsAll.update { l ->
            if (it.partGid.isEmpty()) {
                (listOf(it) + l.filter { x -> x.msgId != it.msgId }).sortedByDescending { x -> x.date }
            } else {
                val same = l.filter { x -> x.partGid == it.partGid }
                (listOf(buildGroup(same + it)) + l.filter { x -> x.partGid != it.partGid }).sortedByDescending { x -> x.date }
            }
        }
    }

    private fun cleanup(f: File) {
        runCatching { f.delete(); File(f.parentFile, SEND_THUMB_NAME).delete(); f.parentFile?.delete() }
    }

    /**
     * Mantém tudo que está na fila ou ativo e só as últimas [MAX_FINISHED_TRANSFERS] concluídas/falhas, sem repetir
     * nenhuma entrada. (Antes, passando de 200 itens, cada novo download duplicava ~100 entradas: ~860 downloads viravam
     * ~67 mil linhas, o contador mostrava números absurdos e as chaves repetidas derrubavam a lista.)
     */
    private fun trimTransfers(t: List<Transfer>): List<Transfer> {
        if (t.size <= MAX_FINISHED_TRANSFERS * 2) return t
        val finished = t.count { it.state != TState.Active && it.state != TState.Preparing }
        if (finished <= MAX_FINISHED_TRANSFERS) return t
        var drop = finished - MAX_FINISHED_TRANSFERS // as concluídas mais antigas saem primeiro
        return t.filter { x ->
            val fin = x.state != TState.Active && x.state != TState.Preparing
            if (fin && drop > 0) { drop--; false } else true
        }
    }

    private fun newTransfer(name: String, up: Boolean, state: TState, item: VaultItem? = null, src: String? = null, size: Long = 0): Long {
        val id = nextId.getAndIncrement()
        transfers.update { l -> trimTransfers(l + Transfer(id, name, up, 0f, state, item = item, src = src, size = size)) }
        return id
    }

    /** Cria de uma vez as transferências de vários downloads: uma só atualização da lista, não uma por arquivo. */
    private fun newDownloads(list: List<VaultItem>): List<Long> {
        val first = nextId.getAndAdd(list.size.toLong())
        val ids = List(list.size) { first + it }
        val added = list.mapIndexed { i, x -> Transfer(ids[i], x.name, false, 0f, TState.Preparing, item = x) }
        transfers.update { l -> trimTransfers(l + added) }
        return ids
    }

    /** Contadores da sessão: continuam certos mesmo quando a lista descarta as transferências antigas. */
    data class TransferTotals(val dlDone: Int = 0, val dlBytes: Long = 0L, val upDone: Int = 0)

    val transferTotals = MutableStateFlow(TransferTotals())
    private val countedDone = ConcurrentHashMap.newKeySet<Long>()

    private fun setTransfer(id: Long, f: Transfer.() -> Transfer) {
        var justDone: Transfer? = null
        transfers.update { l ->
            justDone = null
            l.map {
                if (it.id != id) it else {
                    var n = it.f()
                    val now = System.currentTimeMillis()
                    if (n.state == TState.Failed && it.state != TState.Failed && n.error != "Cancelado") AppLog.error("${if (n.up) "Envio" else "Download"} falhou: ${n.name}", n.error ?: "")
                    // O relógio só começa quando os bytes começam a andar: envio entra como "Active" já na criação, e esperar a vez na fila não conta.
                    if (n.state == TState.Active && n.startedAt == 0L && (!n.up || n.progress > 0f)) n = n.copy(startedAt = now)
                    if (n.state == TState.Done && it.state != TState.Done && n.doneAt == 0L) n = n.copy(doneAt = now, speedBps = 0, etaSec = 0)
                    if (n.state == TState.Done && it.state != TState.Done) justDone = n
                    n
                }
            }
        }
        justDone?.let { t ->
            if (countedDone.add(t.id)) {
                transferTotals.update { c ->
                    if (t.up) c.copy(upDone = c.upDone + 1)
                    else c.copy(dlDone = c.dlDone + 1, dlBytes = c.dlBytes + (t.item?.size ?: 0L))
                }
            }
        }
    }

    /** Tira um item do gestor; se ainda estiver baixando, cancela. */
    fun removeTransfer(id: Long) {
        dlQueued.remove(id)
        dlJobs.remove(id)?.cancel()
        transfers.update { l -> l.filter { it.id != id } }
    }

    /** Cancela todos os downloads em andamento ou na fila (ficam como "Cancelado", com opção de tentar de novo). */
    fun cancelDownloads() {
        val active = transfers.value.filter { !it.up && (it.state == TState.Active || it.state == TState.Preparing) }
        if (active.isEmpty()) return
        for (t in active) { dlQueued.remove(t.id); dlJobs.remove(t.id)?.cancel() }
        val ids = active.map { it.id }.toHashSet()
        // Uma só atualização da lista (antes era uma por download: travava com muitos itens).
        transfers.update { l -> l.map { if (it.id in ids) it.copy(state = TState.Failed, error = tr(R.string.canceled)) else it } }
    }

    /** Cancela todos os envios em andamento ou na fila (os que já estão subindo são apagados das Mensagens salvas). */
    fun cancelUploads() {
        val active = transfers.value.filter { it.up && (it.state == TState.Active || it.state == TState.Preparing) }
        if (active.isEmpty()) return
        val ids = active.map { it.id }.toHashSet()
        for (id in ids) upJobs.remove(id)?.cancel()
        transfers.update { l -> l.map { if (it.id in ids) it.copy(state = TState.Failed, error = tr(R.string.canceled)) else it } }
        val pending = msgToTransfer.entries.filter { it.value.first in ids }
        pending.forEach { msgToTransfer.remove(it.key)?.let { p -> cleanup(p.second) } }
        // Cancelado pela pessoa: não volta a ser enviado quando o Wi-Fi mudar.
        pending.forEach { autoPending.remove(it.key) }
        saveAutoPending()
        if (pending.isNotEmpty()) scope.launch {
            runCatching {
                td.call(TdApi.DeleteMessages().apply { chatId = this@Vault.chatId; messageIds = pending.map { it.key }.toLongArray(); revoke = true })
            }
        }
    }

    /** Tenta de novo um download que falhou. */
    fun retryDownload(t: Transfer) = retryDownloads(listOf(t))

    /** Tenta de novo vários downloads de uma vez: uma só atualização da lista e uma só notificação. */
    fun retryDownloads(list: List<Transfer>) {
        val items = list.mapNotNull { it.item }
        if (items.isEmpty()) return
        val ids = list.filter { it.item != null }.map { it.id }.toHashSet()
        for (id in ids) { dlQueued.remove(id); dlJobs.remove(id)?.cancel() }
        transfers.update { l -> l.filter { it.id !in ids } }
        downloadToDevice(items)
    }

    fun clearFinishedTransfers() {
        transfers.update { l -> l.filter { it.state == TState.Active || it.state == TState.Preparing } }
        transferTotals.value = TransferTotals()
        countedDone.clear()
    }

    // ---------- envio ----------

    fun upload(uris: List<Uri>, folder: String, asFile: Boolean = false, origin: String? = null, onHandedOff: ((Uri) -> Unit)? = null, autoKeys: Map<Uri, String>? = null) {
        val dir = normalizeFolder(folder)
        val metas = uris.map { queryMeta(it) }
        // Uma só atualização da lista para todos os arquivos (uma por arquivo travava o app em envios grandes).
        val first = nextId.getAndAdd(uris.size.toLong())
        val added = uris.mapIndexed { i, uri ->
            Transfer(first + i, metas[i].first, true, 0f, TState.Preparing, src = uri.toString(), size = metas[i].second)
        }
        transfers.update { l -> trimTransfers(l + added) }
        for ((i, uri) in uris.withIndex()) {
            val (name, size) = metas[i]
            // Pasta do celular de onde o arquivo vem: serve à Galeria (cards e "Pastas de origem").
            // O que é enviado pela aba Arquivos não leva esse nome na legenda.
            val org = if (asFile) "" else origin ?: resolveOrigin(uri)
            val tid = first + i
            val w = if (size > DL_BIG_BYTES) DL_PARALLEL else 1
            val job = scope.launch(Dispatchers.IO) {
                var got = 0
                try {
                    while (true) {
                        while (upPaused.value) delay(300)
                        upGate.withLock { while (got < w) { upSem.acquire(); got++ } }
                        if (!upPaused.value) break
                        while (got > 0) { upSem.release(); got-- }
                    }
                    // Maior que o limite do Telegram (2 GB) e enviado pela aba Arquivos: divide em partes.
                    if (asFile && size > PART_SIZE) uploadSplit(uri, name, size, dir, tid) else uploadOne(uri, name, dir, tid, asFile, org, onHandedOff, autoKeys?.get(uri))
                    // A vaga só é liberada quando o arquivo termina de subir, não quando entra na fila do Telegram.
                    transfers.first { l -> l.firstOrNull { it.id == tid }?.let { it.state == TState.Done || it.state == TState.Failed } ?: true }
                } finally {
                    repeat(got) { upSem.release() }
                }
            }
            upJobs[tid] = job
            if (autoKeys != null) autoIds.add(tid)
            job.invokeOnCompletion { upJobs.remove(tid) }
        }
    }

    /**
     * Descobre o nome da pasta do celular de onde o arquivo vem (Screenshots, Download, Camera…).
     * Funciona com URIs do MediaStore e dos provedores de documentos; se não achar, devolve "".
     */
    private fun resolveOrigin(uri: Uri): String = runCatching {
        val cr = app.contentResolver
        fun lastSeg(p: String?): String = p.orEmpty().trim('/').substringAfterLast('/').trim()
        val auth = uri.authority.orEmpty()
        // 1) Pasta pelo MediaStore (RELATIVE_PATH = "Pictures/Screenshots/").
        var media: Uri? = null
        if (auth == MediaStore.AUTHORITY) media = uri
        else if (auth == "com.android.providers.media.documents") {
            val id = DocumentsContract.getDocumentId(uri)
            val n = id.substringAfter(':').toLongOrNull()
            media = if (Build.VERSION.SDK_INT >= 31) runCatching { MediaStore.getMediaUri(app, uri) }.getOrNull() else null
            if (media == null && n != null) {
                val base = when (id.substringBefore(':')) {
                    "video" -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    "audio" -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                    else -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }
                media = ContentUris.withAppendedId(base, n)
            }
        }
        if (media != null) {
            cr.query(media, arrayOf(MediaStore.MediaColumns.RELATIVE_PATH, MediaStore.MediaColumns.BUCKET_DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val rel = lastSeg(c.getString(0))
                    if (rel.isNotEmpty()) return@runCatching rel
                    val b = c.getString(1).orEmpty().trim()
                    if (b.isNotEmpty()) return@runCatching b
                }
            }
        }
        // 2) Armazenamento interno/cartão: o ID do documento é o caminho ("primary:DCIM/Camera/IMG.jpg").
        if (auth == "com.android.externalstorage.documents") {
            val id = DocumentsContract.getDocumentId(uri)
            return@runCatching lastSeg(id.substringAfter(':', "").substringBeforeLast('/', ""))
        }
        if (auth == "com.android.providers.downloads.documents") return@runCatching "Download"
        ""
    }.getOrDefault("")

    /** Endereço do item "de verdade" no MediaStore (para ler a data de captura), a partir da URI devolvida pelo seletor. */
    private fun realMediaUri(uri: Uri): Uri? = runCatching {
        val auth = uri.authority.orEmpty()
        if (auth == MediaStore.AUTHORITY) {
            // Seletor de fotos do Android: content://media/picker/0/<provedor>/media/<id>. O <id> é o do MediaStore de verdade,
            // onde estão a data de captura e a de modificação (o endereço do seletor responde bem menos colunas).
            if (uri.pathSegments.firstOrNull() == "picker") {
                val id = uri.lastPathSegment?.toLongOrNull()
                if (id != null) {
                    val video = (app.contentResolver.getType(uri) ?: "").startsWith("video/")
                    val base = if (video) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    return@runCatching ContentUris.withAppendedId(base, id)
                }
            }
            return@runCatching uri
        }
        if (auth == "com.android.providers.media.documents") {
            val id = DocumentsContract.getDocumentId(uri)
            val n = id.substringAfter(':').toLongOrNull()
            val viaApi = if (Build.VERSION.SDK_INT >= 31) runCatching { MediaStore.getMediaUri(app, uri) }.getOrNull() else null
            if (viaApi != null) return@runCatching viaApi
            if (n != null) {
                val base = when (id.substringBefore(':')) {
                    "video" -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    "audio" -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                    else -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }
                return@runCatching ContentUris.withAppendedId(base, n)
            }
        }
        null
    }.getOrNull()

    /** Lê "yyyyMMdd'T'HHmmss" (UTC) da data de criação gravada dentro de um vídeo. */
    private fun videoCreationSecs(copy: File): Long = runCatching {
        val r = android.media.MediaMetadataRetriever()
        try {
            r.setDataSource(copy.absolutePath)
            val raw = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DATE) ?: return@runCatching 0L
            val f = java.text.SimpleDateFormat("yyyyMMdd'T'HHmmss", java.util.Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
            f.parse(raw.take(15))?.time?.div(1000) ?: 0L
        } finally { runCatching { r.release() } }
    }.getOrDefault(0L)

    /** Lê data (e hora, se houver) do nome do arquivo: IMG_20240315_142530, Screenshot_2024-03-15-14-25-30, IMG-20240315-WA0001 (sem hora = meio-dia). */
    private fun dateFromName(name: String): Long? {
        val full = Regex("(20\\d{2})[-_.]?(0[1-9]|1[0-2])[-_.]?(0[1-9]|[12]\\d|3[01])[-_. T]?([01]\\d|2[0-3])[-_.:]?([0-5]\\d)[-_.:]?([0-5]\\d)").find(name)
        val g = full?.groupValues
            ?: Regex("(20\\d{2})[-_.]?(0[1-9]|1[0-2])[-_.]?(0[1-9]|[12]\\d|3[01])").find(name)?.groupValues?.let { it + listOf("12", "00", "00") }
            ?: return null
        return runCatching {
            val c = java.util.Calendar.getInstance()
            c.clear()
            c.set(g[1].toInt(), g[2].toInt() - 1, g[3].toInt(), g[4].toInt(), g[5].toInt(), g[6].toInt())
            c.timeInMillis / 1000
        }.getOrNull()
    }

    // ---- Datas de criação dos arquivos baixados ----
    // No download o arquivo recebe a data/hora do download (como o usuário quer ver no celular). Para que, ao enviar esse mesmo
    // arquivo de volta pela Galeria, a data de criação original não se perca (fotos sem EXIF, PNG, vídeos…), ela fica anotada
    // aqui, ligada ao tamanho + nome do arquivo.
    private val dlDatesFile by lazy { File(app.filesDir, "dl_dates.txt") }
    private val dlDates: MutableMap<String, Long> by lazy {
        val m = ConcurrentHashMap<String, Long>()
        runCatching {
            dlDatesFile.forEachLine { l ->
                val i = l.lastIndexOf('\t')
                if (i > 0) l.substring(i + 1).toLongOrNull()?.let { m[l.substring(0, i)] = it }
            }
        }
        m
    }

    /** "tamanho|nome" sem o sufixo " (1)" que o Android põe quando o nome já existe. */
    private fun dlKey(name: String, size: Long): String =
        "$size|" + name.lowercase().replace('\t', ' ').replace('\n', ' ').replace(Regex(" \\(\\d+\\)(?=(\\.[^./]*)?$)"), "")

    private fun rememberDownloadDate(item: VaultItem) {
        if (!item.isMedia || item.size <= 0 || item.date <= 0) return
        val k = dlKey(item.name, item.size)
        if (dlDates.put(k, item.date.toLong()) == item.date.toLong()) return
        synchronized(dlDatesFile) {
            runCatching {
                if (dlDates.size > 40_000) {
                    val keep = dlDates.entries.take(30_000).map { it.key to it.value }
                    dlDates.clear(); keep.forEach { dlDates[it.first] = it.second }
                    dlDatesFile.writeText(keep.joinToString("") { "${it.first}\t${it.second}\n" })
                } else dlDatesFile.appendText("$k\t${item.date}\n")
            }
        }
    }

    /**
     * Data/hora em que a foto ou o vídeo foi FEITO (segundos), nunca a do backup. Ordem de confiança:
     * 1) EXIF da foto; 2) data de criação gravada no vídeo; 3) data de captura do MediaStore; 4) data no nome do arquivo;
     * 5) data de modificação do original. 0 = desconhecida (aí vale a data da mensagem).
     */
    private fun takenSecs(uri: Uri, copy: File, name: String = copy.name): Long {
        val now = System.currentTimeMillis() / 1000
        fun ok(t: Long) = t in 315_532_800L..now + 86_400
        runCatching {
            val ex = android.media.ExifInterface(copy.absolutePath)
            val d = ex.getAttribute(android.media.ExifInterface.TAG_DATETIME_ORIGINAL)
                ?: ex.getAttribute(android.media.ExifInterface.TAG_DATETIME_DIGITIZED)
                ?: ex.getAttribute(android.media.ExifInterface.TAG_DATETIME)
            if (d != null) {
                val t = java.text.SimpleDateFormat("yyyy:MM:dd HH:mm:ss", java.util.Locale.US).parse(d.trim())?.time?.div(1000) ?: 0L
                if (ok(t)) return t
            }
        }
        videoCreationSecs(copy).takeIf { ok(it) }?.let { return it }
        // A cópia entregue pelo seletor de fotos pode vir sem metadados: tenta o EXIF do arquivo original.
        runCatching {
            val orig = MediaStore.setRequireOriginal(realMediaUri(uri) ?: uri)
            app.contentResolver.openInputStream(orig)?.use { ins ->
                val ex = android.media.ExifInterface(ins)
                val d = ex.getAttribute(android.media.ExifInterface.TAG_DATETIME_ORIGINAL)
                    ?: ex.getAttribute(android.media.ExifInterface.TAG_DATETIME_DIGITIZED)
                    ?: ex.getAttribute(android.media.ExifInterface.TAG_DATETIME)
                if (d != null) {
                    val t = java.text.SimpleDateFormat("yyyy:MM:dd HH:mm:ss", java.util.Locale.US).parse(d.trim())?.time?.div(1000) ?: 0L
                    if (ok(t)) return t
                }
            }
        }
        // Arquivo que veio do próprio cofre (baixado antes): a data de criação ficou anotada no download.
        dlDates[dlKey(name, copy.length())]?.takeIf { ok(it) }?.let { return it }
        // Mesmo nome + tamanho de um item que já está no cofre = é a cópia de uma foto/vídeo baixado daqui (inclusive os baixados
        // antes desta versão): vale a data que ele tem no cofre, e não a do download.
        run {
            val sz = copy.length()
            val key = dlKey(name, sz)
            itemsAll.value.firstOrNull { it.isMedia && it.size == sz && dlKey(it.name, it.size) == key }
                ?.date?.toLong()?.takeIf { ok(it) }?.let { return it }
        }
        // O seletor do Android pode trocar o nome do arquivo (vira só um número). Em foto/vídeo o tamanho exato em bytes
        // identifica bem o original: vale se todos os registros daquele tamanho têm a mesma data.
        run {
            val sz = copy.length()
            if (sz < SAME_SIZE_MIN) return@run
            val downloaded = dlDates.entries.filter { it.key.startsWith("$sz|") }.map { it.value }.distinct()
            downloaded.singleOrNull()?.takeIf { ok(it) }?.let { return it }
            itemsAll.value.filter { it.isMedia && it.size == sz }.map { it.date.toLong() }.distinct()
                .singleOrNull()?.takeIf { ok(it) }?.let { return it }
        }
        val sources = listOfNotNull(realMediaUri(uri), uri).distinct()
        fun query(col: String, div: Long): Long? {
            for (u in sources) {
                runCatching {
                    app.contentResolver.query(u, arrayOf(col), null, null, null)?.use { c ->
                        if (c.moveToFirst() && !c.isNull(0)) { val t = c.getLong(0) / div; if (ok(t)) return t }
                    }
                }
            }
            return null
        }
        // O "datetaken" do sistema vira a hora do download em arquivos baixados/copiados. Se o nome do arquivo traz outra data
        // (IMG_20241220_…, Screenshot_2024-12-20…), ela é a de criação de verdade.
        val byName = dateFromName(name)?.takeIf { ok(it) }
        val taken = query("datetaken", 1000L)
        if (taken != null && byName != null) return if (kotlin.math.abs(taken - byName) > 86_400L) byName else taken
        taken?.let { return it }
        byName?.let { return it }
        query("last_modified", 1000L)?.let { return it }
        query("date_modified", 1L)?.let { return it }
        AppLog.error("Envio sem data de criação: $name", "uri=$uri\nauthority=${uri.authority}\nmediaUri=${realMediaUri(uri)}\ntamanho=${copy.length()}")
        return 0L
    }

    /** Localização GPS da mídia ("lat,lon") lida do arquivo local no envio; null = sem GPS. */
    private fun geoOf(uri: Uri, copy: File): String? {
        fun fmt(a: Double, b: Double) = if (a == 0.0 && b == 0.0 || a !in -90.0..90.0 || b !in -180.0..180.0) null
            else String.format(java.util.Locale.US, "%.5f,%.5f", a, b)
        runCatching {
            val ll = FloatArray(2)
            if (android.media.ExifInterface(copy.absolutePath).getLatLong(ll)) fmt(ll[0].toDouble(), ll[1].toDouble())?.let { return it }
        }
        // O seletor de fotos do Android remove o GPS da cópia; com ACCESS_MEDIA_LOCATION dá para ler o original.
        runCatching {
            val orig = android.provider.MediaStore.setRequireOriginal(uri)
            app.contentResolver.openInputStream(orig)?.use { ins ->
                val ll = FloatArray(2)
                if (android.media.ExifInterface(ins).getLatLong(ll)) fmt(ll[0].toDouble(), ll[1].toDouble())?.let { return it }
            }
        }
        // Vídeos: tenta a cópia e, se ela veio sem GPS, o arquivo original.
        fun videoGeo(open: (android.media.MediaMetadataRetriever) -> Unit): String? = runCatching {
            val r = android.media.MediaMetadataRetriever()
            try {
                open(r)
                r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_LOCATION)
                    ?.let { Regex("([+-]\\d+(?:\\.\\d+)?)([+-]\\d+(?:\\.\\d+)?)").find(it) }
                    ?.let { fmt(it.groupValues[1].toDouble(), it.groupValues[2].toDouble()) }
            } finally { runCatching { r.release() } }
        }.getOrNull()
        videoGeo { it.setDataSource(copy.absolutePath) }?.let { return it }
        runCatching {
            app.contentResolver.openFileDescriptor(android.provider.MediaStore.setRequireOriginal(uri), "r")?.use { fd ->
                videoGeo { it.setDataSource(fd.fileDescriptor) }?.let { return it }
            }
        }
        return null
    }

    private fun queryMeta(uri: Uri): Pair<String, Long> {
        var name = uri.lastPathSegment ?: "arquivo"
        var size = 0L
        runCatching {
            app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    c.getString(0)?.let { name = it }
                    size = c.getLong(1)
                }
            }
        }
        if (size <= 0L) runCatching {
            app.contentResolver.openAssetFileDescriptor(uri, "r")?.use { size = it.length }
        }
        return name.replace(Regex("[\\\\/:*?\"<>|]"), "_") to size
    }

    /**
     * Arquivo maior que o limite do Telegram: corta em partes de ~1,9 GB, envia uma por vez (só uma parte
     * fica em disco), cada uma com p=<parte>/<total> e o mesmo f= na legenda hv1. A lista junta as partes num único arquivo.
     */
    private suspend fun uploadSplit(uri: Uri, name: String, size: Long, folder: String, tid: Long) {
        val total = ((size + PART_SIZE - 1) / PART_SIZE).toInt()
        val dir = File(app.cacheDir, "up/${System.nanoTime()}").apply { mkdirs() }
        setTransfer(tid) { copy(state = TState.Active, progress = 0f) }
        val hvGid = Hv.newId()
        try {
            val hvDir = ensureHvFolder(normalizeFolder(folder))
            app.contentResolver.openInputStream(uri)!!.use { input ->
                val buf = ByteArray(1 shl 16)
                for (i in 1..total) {
                    val k = i - 1
                    // Parte 0 = nome original; parte k = "<k-1><nome>" (o nome da parte 0 é recuperado a partir daí se ela faltar).
                    val partName = if (k == 0) name else "${k - 1}$name"
                    dir.mkdirs()
                    val part = File(dir, partName)
                    var left = minOf(PART_SIZE, size - (i - 1) * PART_SIZE)
                    part.outputStream().use { out ->
                        while (left > 0) {
                            val n = input.read(buf, 0, minOf(buf.size.toLong(), left).toInt())
                            if (n < 0) break
                            out.write(buf, 0, n)
                            left -= n
                        }
                    }
                    partInfo[tid] = (i - 1) to total
                    val cap = HvCaption(file = hvGid, dir = hvDir, part = k, parts = total, asFile = true).encode()
                    val msg = td.call(TdApi.SendMessage().apply {
                        chatId = this@Vault.chatId
                        inputMessageContent = TdApi.InputMessageDocument().apply {
                            document = TdApi.InputDocument().apply {
                                document = TdApi.InputFileLocal().apply { path = part.absolutePath }
                                disableContentTypeDetection = true
                            }
                            caption = TdApi.FormattedText().apply { text = cap; entities = emptyArray() }
                        }
                    })
                    val c = msg.content
                    val fid = (c as? TdApi.MessageDocument)?.document?.document?.id
                    if (fid != null) fileToTransfer[fid] = tid
                    val waiter = kotlinx.coroutines.CompletableDeferred<String?>()
                    partWait[msg.id] = waiter
                    earlyDone.remove(msg.id)?.let { e -> if (partWait.remove(msg.id) != null) waiter.complete(e.ifEmpty { null }) }
                    val err = try { waiter.await() } finally { partWait.remove(msg.id); if (fid != null) fileToTransfer.remove(fid) }
                    runCatching { part.delete() } // só o arquivo: a pasta temporária ainda é usada pelas próximas partes
                    if (err != null) throw IllegalStateException(err)
                }
            }
            setTransfer(tid) { copy(progress = 1f, state = TState.Done) }
        } catch (e: kotlinx.coroutines.CancellationException) {
            withContext(kotlinx.coroutines.NonCancellable) { rollbackParts(hvGid) }
            throw e
        } catch (e: Throwable) {
            setTransfer(tid) { copy(state = TState.Failed, error = e.message ?: tr(R.string.error)) }
            withContext(kotlinx.coroutines.NonCancellable) { rollbackParts(hvGid) }
        } finally {
            partInfo.remove(tid)
            runCatching { dir.deleteRecursively() }
            runCatching { app.contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
    }

    /** Envio dividido que falhou ou foi cancelado: apaga as partes que já subiram, para não sobrar um arquivo pela metade. */
    private suspend fun rollbackParts(gid: String) {
        runCatching {
            val ids = itemsAll.value.filter { it.partGid == gid }.flatMap { it.allMsgIds }.distinct()
            if (ids.isEmpty()) return
            td.call(TdApi.DeleteMessages().apply {
                chatId = this@Vault.chatId
                messageIds = ids.toLongArray()
                revoke = true
            })
            itemsAll.update { l -> l.filter { x -> x.partGid != gid } }
        }
    }

    private suspend fun uploadOne(uri: Uri, name: String, folder: String, tid: Long, asFile: Boolean, origin: String = "", onHandedOff: ((Uri) -> Unit)? = null, autoKey: String? = null) {
        var tmp: File? = null
        var preId = 0
        try {
            val dir = File(app.cacheDir, "up/${System.nanoTime()}").apply { mkdirs() }
            val file = File(dir, name)
            tmp = file
            app.contentResolver.openInputStream(uri)!!.use { input ->
                file.outputStream().use { out -> input.copyTo(out, 1 shl 16) }
            }
            val hvDir = ensureHvFolder(normalizeFolder(folder))
            // GIF: com a detecção de tipo ligada o Telegram converte em "animação" (MP4). Mantém o .gif original.
            val isGif = name.endsWith(".gif", true) || runCatching {
                file.inputStream().use { s -> val b = ByteArray(4); s.read(b) == 4 && String(b, Charsets.ISO_8859_1) == "GIF8" }
            }.getOrDefault(false)
            // GIF/WebP vão sem o pré-envio: ele registra o arquivo como documento comum e o Telegram volta a convertê-lo.
            val keepAsFile = isGif || name.endsWith(".webp", true)
            val preUpload: TdApi.InputFile? = if (prefs.speedUpload && !keepAsFile) runCatching {
                val f = td.call(TdApi.PreliminaryUploadFile(TdApi.InputFileLocal().apply { path = file.absolutePath }, TdApi.FileTypeDocument(), 32))
                preId = f.id
                TdApi.InputFileId(f.id)
            }.getOrNull() else null
            // Foto ou vídeo enviado pela Galeria/sincronização: guarda a data em que foi feito. Tudo o que é enviado pela
            // aba Arquivos (zip, PDF, e também fotos e vídeos) vale a hora do envio (a da própria mensagem): não grava a data de criação.
            val useCaptureDate = !asFile && run {
                val mime = app.contentResolver.getType(uri)
                    ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substringAfterLast('.', "").lowercase())
                mime != null && (mime.startsWith("image/") || mime.startsWith("video/"))
            }
            // Foto: manda junto uma miniatura, para os aparelhos mostrarem a prévia sem baixar o original.
            val sendThumb = withContext(Dispatchers.IO) { makeSendThumb(uri, file, name) }
            val send = TdApi.SendMessage().apply {
                chatId = this@Vault.chatId
                inputMessageContent = TdApi.InputMessageDocument().apply {
                    document = TdApi.InputDocument().apply {
                        thumbnail = sendThumb
                        // Velocidade de upload: pré-envio com prioridade máxima (32) no TDLib; se falhar, envio normal.
                        document = preUpload ?: TdApi.InputFileLocal().apply { path = file.absolutePath }
                        // WebP: sem isso o Telegram o vira "figurinha" (sticker), que perde a legenda hv1 e some do app.
                        disableContentTypeDetection = keepAsFile
                    }
                    caption = TdApi.FormattedText().apply {
                        // Na raiz o arquivo pode ser marcado "só Arquivos"; dentro de pasta vale o tipo (foto/vídeo na Galeria).
                        text = HvCaption(file = Hv.newId(), dir = hvDir, asFile = asFile && hvDir.isEmpty(),
                            extra = buildMap { if (useCaptureDate) takenSecs(uri, file, name).takeIf { it > 0 }?.let { put("t", it.toString()) }; geoOf(uri, file)?.let { put("g", it) }; if (origin.isNotBlank()) put("bk", "1") },
                            origin = origin.replace(Regex("[\\r\\n]+"), " ").trim().take(80)).encode()
                        entities = emptyArray()
                    }
                }
            }
            val msg = td.call(send)
            // A partir daqui o TDLib guarda a mensagem e retoma o envio sozinho, mesmo que o app seja encerrado.
            if (autoKey != null) { autoPending[msg.id] = autoKey; saveAutoPending() }
            preId = 0
            onHandedOff?.invoke(uri)
            val c = msg.content
            if (c is TdApi.MessageDocument) fileToTransfer[c.document.document.id] = tid
            val early = synchronized(msgToTransfer) { msgToTransfer[msg.id] = tid to file; earlyDone.remove(msg.id) }
            setTransfer(tid) { copy(state = TState.Active) }
            early?.let { e -> finishSend(msg.id, e.ifEmpty { null }) }
        } catch (e: Throwable) {
            tmp?.let { cleanup(it) }
            if (e is kotlinx.coroutines.CancellationException) {
                // Envio cancelado: para também o pré-envio, senão ele continua gastando dados.
                if (preId != 0) withContext(kotlinx.coroutines.NonCancellable) { runCatching { td.call(TdApi.CancelPreliminaryUploadFile(preId)) } }
                throw e
            }
            setTransfer(tid) { copy(state = TState.Failed, error = e.message ?: tr(R.string.error)) }
        } finally {
            runCatching { app.contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
    }

    // ---------- download / abrir / apagar ----------

    // Vídeo sem miniatura do Telegram (ex.: .mkv enviado como arquivo): gera um frame do próprio conteúdo.
    private val frameSem = Semaphore(2)
    private val noFrame: MutableSet<Long> = ConcurrentHashMap.newKeySet()
    private val FRAME_PREFIX = 10L * 1024 * 1024 // só o começo do vídeo; não baixa o arquivo inteiro

    private val tempLock = Any()
    private val tempUsers = HashMap<Int, Int>()
    private val tempFiles = HashSet<Int>()

    /**
     * Para arquivos baixados só para gerar miniatura ou capa: se não estavam no aparelho antes, são apagados no fim,
     * inclusive quando a pessoa rola a tela no meio do download (aí o download também é cancelado).
     * [block] recebe uma função para avisar que o arquivo precisa ficar (a tela vai usá-lo direto).
     */
    private suspend fun <T> temporary(fileId: Int, block: suspend (keep: () -> Unit) -> T): T {
        synchronized(tempLock) { tempUsers[fileId] = (tempUsers[fileId] ?: 0) + 1 }
        var keep = false
        try {
            val local = runCatching { td.call(TdApi.GetFile(fileId)).local }.getOrNull()
            if (local != null && !local.isDownloadingCompleted && local.downloadedPrefixSize <= 0) {
                synchronized(tempLock) { tempFiles.add(fileId) }
            }
            return block { keep = true }
        } finally {
            val drop = synchronized(tempLock) {
                if (keep) tempFiles.remove(fileId)
                val left = (tempUsers[fileId] ?: 1) - 1
                if (left > 0) { tempUsers[fileId] = left; false }
                else { tempUsers.remove(fileId); tempFiles.remove(fileId) }
            }
            if (drop && fileId !in touchedFiles) withContext(kotlinx.coroutines.NonCancellable) {
                runCatching { td.call(TdApi.CancelDownloadFile(fileId, false)) }
                runCatching { td.call(TdApi.DeleteFile().apply { this.fileId = fileId }) }
            }
        }
    }

    /** Ao abrir o cofre: limita os originais guardados e apaga sobras antigas de envios interrompidos. */
    private suspend fun trimDownloads() {
        runCatching {
            td.call(TdApi.OptimizeStorage().apply {
                size = DOWNLOAD_CACHE_MAX
                ttl = -1
                count = -1
                immunityDelay = 3600
                fileTypes = emptyArray()
                chatIds = LongArray(0)
                excludeChatIds = LongArray(0)
                returnDeletedFileStatistics = false
                chatLimit = 0
            })
        }
        runCatching {
            val old = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
            File(app.cacheDir, "up").listFiles()?.filter { it.lastModified() < old }?.forEach { it.deleteRecursively() }
        }
    }

    private suspend fun videoFramePath(item: VaultItem): String? {
        val cached = File(thumbDir, "${item.msgId}.v")
        if (cached.exists() && cached.length() > 0) return cached.absolutePath
        if (item.fileId == 0 || item.parts.isNotEmpty() || item.msgId in noFrame) return null
        return frameSem.withPermit { temporary(item.fileId) { _ ->
            val f = td.call(TdApi.DownloadFile().apply {
                fileId = item.fileId
                priority = 1
                offset = 0
                limit = FRAME_PREFIX
                synchronous = true
            })
            val path = f.local.path
            val ok = !path.isNullOrEmpty() && (f.local.isDownloadingCompleted || f.local.downloadedPrefixSize > 0)
            // Arquivo parcial: só até onde há dados (estimado pela fração baixada); o resto vem zerado = quadro preto.
            val prefix = if (f.local.isDownloadingCompleted) item.size else f.local.downloadedPrefixSize
            val covered = if (f.local.isDownloadingCompleted || item.size <= 0 || item.duration <= 0) Long.MAX_VALUE
                else item.duration * 1_000_000L * prefix / item.size * 4 / 5
            val out = if (ok) withContext(Dispatchers.IO) { grabFrame(File(path), cached, covered) } else null
            if (out == null) noFrame.add(item.msgId) else thumbWritten()
            out
        } }
    }

    /** Brilho médio (0..255) de um quadro, medido numa versão 16x16. */
    private fun frameLuma(b: Bitmap): Float {
        val s = Bitmap.createScaledBitmap(b, 16, 16, true)
        val px = IntArray(256)
        s.getPixels(px, 0, 16, 0, 0, 16, 16)
        if (s !== b) s.recycle()
        var sum = 0f
        for (c in px) sum += 0.299f * ((c shr 16) and 255) + 0.587f * ((c shr 8) and 255) + 0.114f * (c and 255)
        return sum / 256f
    }

    /**
     * Escolhe um quadro do vídeo e salva reduzido em [dst] (~[FRAME_PX] px no lado menor).
     * Testa vários instantes e pula quadros pretos (abertura em fade, ou trecho ainda não baixado, que vem zerado);
     * [coveredUs] é até onde o arquivo parcial realmente tem dados. Se todos forem pretos, devolve null (a grade mostra o ícone).
     */
    private fun grabFrame(src: File, dst: File, coveredUs: Long = Long.MAX_VALUE): String? = runCatching<String?> {
        val r = android.media.MediaMetadataRetriever()
        try {
            r.setDataSource(src.absolutePath)
            val durUs = (r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L) * 1000L
            val limit = if (durUs > 0) minOf(coveredUs, durUs) else coveredUs
            val times = listOf(2_000_000L, 4_000_000L, 7_000_000L, 12_000_000L, 0L).filter { it == 0L || it < limit }
            var best: Bitmap? = null
            var bestLuma = -1f
            for (t in times) {
                val f = r.getFrameAtTime(t, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: r.getFrameAtTime(t, android.media.MediaMetadataRetriever.OPTION_CLOSEST) ?: continue
                val l = frameLuma(f)
                if (l >= BLACK_LUMA) { best?.recycle(); best = f; bestLuma = l; break }
                if (l > bestLuma) { best?.recycle(); best = f; bestLuma = l } else f.recycle()
            }
            val pick = best ?: return@runCatching null
            if (bestLuma < 8f) { pick.recycle(); return@runCatching null }
            saveThumb(pick, dst, FRAME_PX)
        } finally {
            runCatching { r.release() }
        }
    }.getOrNull()

    private val coverSem = Semaphore(3)

    /**
     * Capa em boa qualidade (~[COVER_PX] px) para os cartões grandes do topo da Galeria. Foto do Telegram: baixa o
     * tamanho grande com prioridade máxima (fila própria, sem esperar as miniaturas da grade) e guarda uma versão
     * reduzida em cache. Vídeo, GIF e arquivo pesado: null (a tela usa a miniatura normal).
     */
    suspend fun coverPath(item: VaultItem): String? {
        if (item.isVideo || item.mime == "image/gif" || item.fileId == 0 || item.parts.isNotEmpty()) return null
        if (item.thumbFileId == item.fileId || item.size > COVER_SRC_MAX) return null
        val cached = File(thumbDir, "${item.msgId}.c")
        if (cached.exists() && cached.length() > 0) return cached.absolutePath
        return coverSem.withPermit { temporary(item.fileId) { _ ->
            val f = td.call(TdApi.DownloadFile().apply {
                fileId = item.fileId
                priority = 32
                offset = 0
                limit = 0
                synchronous = true
            })
            val path = if (f.local.isDownloadingCompleted && !f.local.path.isNullOrEmpty()) f.local.path else null
            if (path == null) null
            else withContext(Dispatchers.IO) { makeThumb(File(path), cached, COVER_PX, COVER_QUALITY) }?.also { thumbWritten() }
        } }
    }

    suspend fun thumbPath(item: VaultItem): String? {
        if (item.thumbFileId == 0) return if (item.isVideo) videoFramePath(item) else null
        // Sem miniatura do Telegram: a "miniatura" é o próprio arquivo.
        val isOriginal = item.thumbFileId == item.fileId
        val cached = File(thumbDir, "${item.msgId}.t")
        if (isOriginal && cached.exists() && cached.length() > 0) return cached.absolutePath
        if (!isOriginal) return thumbSem.withPermit { downloadThumb(item.thumbFileId, 4) }
        return bigThumbSem.withPermit {
            temporary(item.thumbFileId) { keep ->
                val path = downloadThumb(item.thumbFileId, 2)
                val thumb = path?.let { p -> withContext(Dispatchers.IO) { makeThumb(File(p), cached) } }?.also { thumbWritten() }
                // Arquivo pequeno, ou miniatura que não deu para gerar: o original fica, porque a grade o usa.
                if (thumb == null || item.size <= DROP_ORIGINAL_MIN) keep()
                thumb ?: path
            }
        }
    }

    private suspend fun downloadThumb(id: Int, prio: Int): String? {
        val f = td.call(TdApi.DownloadFile().apply {
            fileId = id
            priority = prio
            offset = 0
            limit = 0
            synchronous = true
        })
        return if (f.local.isDownloadingCompleted && !f.local.path.isNullOrEmpty()) f.local.path else null
    }

    /** Miniatura JPEG (até 320 px, já na orientação certa) para ir anexada à foto; null se não for imagem ou não der para ler. */
    private fun makeSendThumb(uri: Uri, src: File, name: String): TdApi.InputThumbnail? = runCatching<TdApi.InputThumbnail?> {
        val mime = app.contentResolver.getType(uri)
            ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substringAfterLast('.', "").lowercase())
        if (mime == null || !mime.startsWith("image/")) return@runCatching null
        val decoded = if (Heif.looksHeif(src)) Heif.decode(src, SEND_THUMB_PX * 3) ?: return@runCatching null
        else android.graphics.ImageDecoder.decodeBitmap(android.graphics.ImageDecoder.createSource(src)) { d, info, _ ->
            d.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
            val k = minOf(1f, SEND_THUMB_PX.toFloat() / maxOf(info.size.width, info.size.height))
            d.setTargetSize((info.size.width * k).toInt().coerceAtLeast(1), (info.size.height * k).toInt().coerceAtLeast(1))
        }
        val k = minOf(1f, SEND_THUMB_PX.toFloat() / maxOf(decoded.width, decoded.height))
        val w = (decoded.width * k).toInt().coerceAtLeast(1)
        val h = (decoded.height * k).toInt().coerceAtLeast(1)
        // Fundo branco: JPEG não tem transparência.
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(out).apply {
            drawColor(android.graphics.Color.WHITE)
            drawBitmap(decoded, null, android.graphics.Rect(0, 0, w, h), android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
        }
        decoded.recycle()
        val dst = File(src.parentFile, SEND_THUMB_NAME)
        dst.outputStream().use { out.compress(Bitmap.CompressFormat.JPEG, 80, it) }
        out.recycle()
        TdApi.InputThumbnail().apply {
            thumbnail = TdApi.InputFileLocal().apply { path = dst.absolutePath }
            width = w
            height = h
        }
    }.getOrNull()

    /** Reduz a imagem para ~[THUMB_PX] px no lado menor e salva em [dst]. Devolve o caminho ou null se falhar. */
    private fun makeThumb(src: File, dst: File, px: Int = THUMB_PX, quality: Int = THUMB_QUALITY): String? = runCatching<String?> {
        if (Heif.looksHeif(src)) {
            val bmp = Heif.decode(src, px * 3) ?: return@runCatching null
            return@runCatching saveThumb(bmp, dst, px, quality)
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(src.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= px && bounds.outHeight / (sample * 2) >= px) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeFile(src.absolutePath, opts) ?: return@runCatching null
        saveThumb(bmp, dst, px, quality)
    }.getOrNull()

    /** Reduz [raw] (e o recicla), grava em [dst] já comprimida (WebP no Android 11+, JPEG antes) e devolve o caminho. */
    private fun saveThumb(raw: Bitmap, dst: File, px: Int, quality: Int = THUMB_QUALITY): String? {
        val k = px.toFloat() / minOf(raw.width, raw.height)
        val bmp = if (k < 1f) Bitmap.createScaledBitmap(raw, (raw.width * k).toInt().coerceAtLeast(1), (raw.height * k).toInt().coerceAtLeast(1), true) else raw
        if (bmp !== raw) raw.recycle()
        dst.parentFile?.mkdirs()
        val tmp = File(dst.parentFile, dst.name + ".tmp")
        val fmt = when {
            Build.VERSION.SDK_INT >= 30 -> Bitmap.CompressFormat.WEBP_LOSSY
            bmp.hasAlpha() -> Bitmap.CompressFormat.PNG
            else -> Bitmap.CompressFormat.JPEG
        }
        tmp.outputStream().use { bmp.compress(fmt, quality, it) }
        bmp.recycle()
        return if (tmp.renameTo(dst)) dst.absolutePath else null
    }

    /** Baixa o arquivo completo para o visualizador, sem criar item em Transferências. */
    /** Progresso (0..1) do download de um arquivo do TDLib, para o anel do player. */
    fun fileProgress(fileId: Int, fallbackSize: Long): Flow<Float> =
        td.updates.filterIsInstance<TdApi.UpdateFile>().filter { it.file.id == fileId }.map { u ->
            val total = if (u.file.size > 0) u.file.size else if (u.file.expectedSize > 0) u.file.expectedSize else fallbackSize
            if (total > 0) (u.file.local.downloadedSize.toFloat() / total).coerceIn(0f, 1f) else 0f
        }

    /**
     * Baixa o ORIGINAL (sem limite de tamanho). Só é chamado ao abrir o item no visualizador/player;
     * a grade usa apenas miniaturas leves. Imagens sem miniatura do Telegram ganham aqui a miniatura em cache.
     */
    suspend fun fullFile(item: VaultItem): File {
        val out = viewSem.withPermit {
            val f = downloadWhole(item.fileId, 8)
            if (!f.local.isDownloadingCompleted || f.local.path.isNullOrEmpty()) throw IllegalStateException(tr(R.string.incomplete_download))
            File(f.local.path)
        }
        if (!item.isVideo && item.thumbFileId == item.fileId) {
            val cached = File(thumbDir, "${item.msgId}.t")
            if (!cached.exists()) housekeeping.launch { if (makeThumb(out, cached) != null) thumbWritten() }
        }
        return out
    }

    /** Arquivos que o usuário abriu/baixou nesta sessão: a miniatura nunca apaga o original desses. */
    private val touchedFiles: MutableSet<Int> = ConcurrentHashMap.newKeySet()
    /** fileId -> quantos pedidos de download inteiro estão esperando (visualizador, player, gestor…). */
    private val wholeUsers = ConcurrentHashMap<Int, java.util.concurrent.atomic.AtomicInteger>()

    /**
     * Baixa o arquivo inteiro. Se quem pediu for cancelado (cancelar no gestor, fechar o player, remover da lista),
     * cancela também o download dentro do TDLib quando ninguém mais o espera. Antes o TDLib seguia baixando em
     * segundo plano: o botão de downloads sumia, mas o tráfego (KB/s) continuava ativo.
     */
    private suspend fun downloadWhole(fileId: Int, prio: Int): TdApi.File {
        touchedFiles.add(fileId)
        val users = wholeUsers.getOrPut(fileId) { java.util.concurrent.atomic.AtomicInteger(0) }
        users.incrementAndGet()
        var cancelled = false
        try {
            return td.call(TdApi.DownloadFile().apply {
                this.fileId = fileId
                priority = if (prefs.speedDownload) 32 else prio
                offset = 0
                limit = 0
                synchronous = true
            })
        } catch (e: kotlinx.coroutines.CancellationException) {
            cancelled = true
            throw e
        } finally {
            val left = users.decrementAndGet()
            if (left <= 0) {
                wholeUsers.remove(fileId, users)
                if (cancelled) withContext(kotlinx.coroutines.NonCancellable) {
                    runCatching { td.call(TdApi.CancelDownloadFile(fileId, false)) }
                }
            }
        }
    }

    /** Transmissão: o arquivo conta como aberto pelo usuário (a limpeza de miniaturas não o apaga). */
    fun startStream(fileId: Int) { touchedFiles.add(fileId) }

    /** O usuário abriu/baixou este arquivo, ou há um download inteiro esperando por ele. */
    fun fileInUse(fileId: Int): Boolean = fileId in touchedFiles || wholeUsers.containsKey(fileId)

    /** Player fechado: interrompe o download se mais ninguém estiver esperando o arquivo. */
    fun endStream(fileId: Int) {
        if (wholeUsers.containsKey(fileId)) return
        housekeeping.launch { runCatching { td.call(TdApi.CancelDownloadFile(fileId, false)) } }
    }

    private suspend fun downloadOne(fileId: Int, tid: Long, prio: Int): File {
        fileToTransfer[fileId] = tid
        try {
            val f = downloadWhole(fileId, prio)
            if (!f.local.isDownloadingCompleted || f.local.path.isNullOrEmpty()) throw IllegalStateException(tr(R.string.incomplete_download))
            return File(f.local.path)
        } finally {
            fileToTransfer.remove(fileId)
        }
    }

    /** As partes (0, 1, 2…) precisam estar todas na lista; senão o arquivo remontado sairia corrompido. */
    private fun checkParts(item: VaultItem) {
        val idxs = item.parts.map { it.idx }
        val miss = (0..(idxs.maxOrNull() ?: 0)).firstOrNull { it !in idxs }
        if (miss != null) throw IllegalStateException(tr(R.string.part_x_of_this_file_is, miss + 1))
    }

    /** Baixa todas as partes e monta o arquivo inteiro no cache (para "Abrir"). */
    private suspend fun joinParts(item: VaultItem, tid: Long): File = withContext(Dispatchers.IO) {
        checkParts(item)
        val dest = File(app.cacheDir, "joined/${item.partGid}/${item.name}")
        if (dest.exists() && dest.length() == item.size) return@withContext dest
        dest.parentFile?.mkdirs()
        val tmp = File(dest.parentFile, dest.name + ".tmp")
        try {
            tmp.outputStream().use { out ->
                item.parts.forEachIndexed { i, p ->
                    partInfo[tid] = i to item.parts.size
                    val src = downloadOne(p.fileId, tid, 16)
                    src.inputStream().use { it.copyTo(out, 1 shl 16) }
                    runCatching { td.call(TdApi.DeleteFile().apply { fileId = p.fileId }) }
                }
            }
            if (!tmp.renameTo(dest)) throw IllegalStateException(tr(R.string.couldn_t_assemble_the_file))
            dest
        } finally {
            partInfo.remove(tid)
            tmp.delete()
        }
    }

    /** Baixa o arquivo (remontando se for dividido) e devolve o caminho local. Usado por "Abrir"/compartilhar. */
    suspend fun fetch(item: VaultItem): File {
        val tid = newTransfer(item.name, false, TState.Active, item)
        try {
            val f = if (item.parts.isEmpty()) downloadOne(item.fileId, tid, 16) else joinParts(item, tid)
            setTransfer(tid) { copy(progress = 1f, state = TState.Done) }
            return f
        } catch (e: Throwable) {
            setTransfer(tid) { copy(state = TState.Failed, error = e.message ?: tr(R.string.error)) }
            throw e
        }
    }

    private fun toast(msg: String) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            android.widget.Toast.makeText(app, msg, android.widget.Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Baixa para Download/HeavenCloud no escopo do próprio Vault: continua mesmo se a tela fechar ou o usuário
     * trocar de aba (antes o download morria junto com a tela). Cada item aparece no Gestor de downloads.
     */
    fun downloadToDevice(list: List<VaultItem>) {
        if (list.isEmpty()) return
        val remaining = java.util.concurrent.atomic.AtomicInteger(list.size)
        val okCount = java.util.concurrent.atomic.AtomicInteger(0)
        DownloadNotify.started(app, list.size, list[0].name)
        val tids = newDownloads(list)
        dlQueued.addAll(tids)
        fun finishOne() {
            if (remaining.decrementAndGet() == 0) {
                val n = okCount.get()
                DownloadNotify.finished(app, n, list.size, list[0].name)
                toast(
                    when {
                        n == list.size && n == 1 -> tr(R.string.saved_to_x, downloadDir(list[0]))
                        n == list.size -> tr(R.string.x_files_saved_to_download_heavencloud, n)
                        else -> tr(R.string.x_saved_x_didn_t_finish_2, n, list.size - n)
                    }
                )
            }
        }
        // Fila em ordem: uma única corrotina entrega os itens na ordem da lista, no máximo DL_PARALLEL por vez (arquivo > 10 MB roda sozinho).
        scope.launch {
            for ((i, item) in list.withIndex()) {
                val tid = tids[i]
                if (tid !in dlQueued) { finishOne(); continue } // cancelado ainda na fila
                val w = dlWeight(item)
                while (true) {
                    while (dlPaused.value && tid in dlQueued) delay(300)
                    dlAcquire(w)
                    if (dlPaused.value && tid in dlQueued) { dlRelease(w); continue }
                    break
                }
                if (!dlQueued.remove(tid)) { dlRelease(w); finishOne(); continue }
                val job = scope.launch(Dispatchers.IO) {
                    try {
                        setTransfer(tid) { copy(state = TState.Active) }
                        val p = saveInternal(item, tid)
                        setTransfer(tid) { copy(progress = 1f, state = TState.Done, path = p) }
                        okCount.incrementAndGet()
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Throwable) {
                        setTransfer(tid) { copy(state = TState.Failed, error = e.message ?: tr(R.string.error)) }
                    } finally {
                        dlRelease(w)
                        dlJobs.remove(tid)
                        finishOne()
                    }
                }
                dlJobs[tid] = job
                if (!job.isActive) dlJobs.remove(tid)
            }
        }
    }

    /** Tudo sem subpastas: fotos e vídeos em Download/HeavenCloud/media, o resto em Download/HeavenCloud/files. */
    private fun downloadDir(item: VaultItem): String =
        if (item.isMedia) "Download/HeavenCloud/media" else "Download/HeavenCloud/files"

    private suspend fun saveInternal(item: VaultItem, tid: Long): String {
        val dir = downloadDir(item)
        val r = app.contentResolver
        val mime = item.mime.ifBlank {
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(item.name.substringAfterLast('.', "")) ?: "application/octet-stream"
        }
        val v = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, item.name)
            put(MediaStore.Downloads.MIME_TYPE, mime)
            put(MediaStore.Downloads.RELATIVE_PATH, dir)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = r.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v) ?: throw IllegalStateException(tr(R.string.couldn_t_create_the_file))
        val savedUri = uri.toString()
        setTransfer(tid) { copy(uri = savedUri) }
        try {
            r.openOutputStream(uri)!!.use { out ->
                if (item.parts.isEmpty()) {
                    val src = downloadOne(item.fileId, tid, 16)
                    src.inputStream().use { it.copyTo(out, 1 shl 16) }
                } else {
                    // Arquivo dividido: baixa e grava parte por parte direto no destino (sem arquivo temporário gigante).
                    checkParts(item)
                    item.parts.forEachIndexed { i, p ->
                        partInfo[tid] = i to item.parts.size
                        val src = downloadOne(p.fileId, tid, 16)
                        src.inputStream().use { it.copyTo(out, 1 shl 16) }
                        runCatching { td.call(TdApi.DeleteFile().apply { fileId = p.fileId }) }
                    }
                }
            }
            v.clear()
            v.put(MediaStore.Downloads.IS_PENDING, 0)
            r.update(uri, v, null, null)
            // Data do arquivo salvo = o momento em que foi baixado (não a data do envio nem a da foto).
            // Sem isto, a galeria do sistema usaria a data da foto lida do EXIF.
            val nowMs = System.currentTimeMillis()
            runCatching {
                val d = ContentValues().apply {
                    put(MediaStore.MediaColumns.DATE_MODIFIED, nowMs / 1000L)
                    put(MediaStore.MediaColumns.DATE_TAKEN, nowMs)
                }
                r.update(uri, d, null, null)
            }
            // A galeria do sistema também olha a data do próprio arquivo.
            runCatching {
                r.query(uri, arrayOf(MediaStore.MediaColumns.DATA), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0)?.let { File(it).setLastModified(nowMs) }
                }
            }
            rememberDownloadDate(item)
        } catch (e: Throwable) {
            runCatching { r.delete(uri, null, null) }
            throw e
        } finally {
            partInfo.remove(tid)
        }
        // O Android renomeia se já existir "nome.jpg" (vira "nome (1).jpg"): mostra o nome real.
        val actual = runCatching {
            r.query(uri, arrayOf(MediaStore.Downloads.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
        }.getOrNull() ?: item.name
        return "$dir/$actual"
    }

    // ---------- formato hv1 ----------

    /** Devolve o ID hv da pasta [path] ("" = raiz), criando no Telegram os registros que faltarem. */
    private suspend fun ensureHvFolder(path: String): String = hvMutex.withLock {
        val (id, missing) = hvIndex.plan(path)
        for (r in missing) {
            val msg = td.call(TdApi.SendMessage().apply {
                chatId = this@Vault.chatId
                inputMessageContent = TdApi.InputMessageText().apply {
                    text = TdApi.FormattedText().apply { this.text = r.encode(); entities = emptyArray() }
                }
            })
            hvIndex = hvIndex.withRecord(r.copy(msgId = msg.id))
        }
        if (missing.isNotEmpty()) registryFolders.value = registryFolders.value + hvIndex.allPaths()
        id
    }

    /** Grava o registro de uma pasta editando a mensagem dela. */
    private suspend fun saveHvFolder(rec: HvFolder) {
        td.call(TdApi.EditMessageText().apply {
            chatId = this@Vault.chatId
            messageId = rec.msgId
            inputMessageContent = TdApi.InputMessageText().apply {
                text = TdApi.FormattedText().apply { this.text = rec.encode(); entities = emptyArray() }
            }
        })
        hvIndex = hvIndex.withRecord(rec)
    }

    /**
     * Aplica [f] ao bloco hv da legenda de cada mensagem do item (partes incluídas); devolve as legendas novas.
     * Mensagem sem hv1 (ex.: enviada por outro app) é "adotada": ganha um ID novo e a legenda passa a ser só o hv1.
     */
    private suspend fun editHvCaptions(item: VaultItem, f: (HvCaption) -> HvCaption): List<String> {
        val msgs = if (item.parts.isEmpty()) listOf(Triple(item.msgId, item.caption, -1)) else item.parts.map { Triple(it.msgId, it.caption, it.idx) }
        val gid = Hv.newId()
        return msgs.map { (id, cap, idx) ->
            val old = HvCaption.parse(cap)
            val c = if (old != null) HvCaption.replaceIn(cap, f(old))
            else f(HvCaption(file = gid, part = idx, parts = if (idx >= 0) msgs.size else 0, asFile = idx >= 0)).encode()
            if (c != cap) editCaption(id, c)
            c
        }
    }

    /** Edita as legendas hv1 do item e atualiza a lista local com o resultado ([upd] ajusta os campos do item). */
    private suspend fun editItem(item: VaultItem, f: (HvCaption) -> HvCaption, upd: (VaultItem) -> VaultItem) {
        val caps = editHvCaptions(item, f)
        val np = item.parts.mapIndexed { i, p -> p.copy(caption = caps[i]) }
        val file = HvCaption.parse(caps.first())?.file.orEmpty()
        itemsAll.update { l -> l.map { if (it.msgId == item.msgId) upd(it.copy(caption = caps.first(), parts = np, hvFile = file)) else it } }
    }

    private suspend fun moveHv(item: VaultItem, to: String) {
        val dirId = ensureHvFolder(to)
        val asFile = item.parts.isNotEmpty() || dirId.isEmpty()
        val path = hvIndex.pathOf(dirId)
        editItem(item, { it.copy(dir = dirId, asFile = asFile) }) { it.copy(folder = path, hvDir = dirId, asFile = asFile) }
    }

    private suspend fun editCaption(msgId: Long, cap: String) {
        td.call(TdApi.EditMessageCaption().apply {
            chatId = this@Vault.chatId
            messageId = msgId
            caption = TdApi.FormattedText().apply {
                text = cap
                entities = emptyArray()
            }
        })
    }

    /** Cria a pasta (e as que faltarem no caminho): uma mensagem de texto hv1 por pasta, então ela existe mesmo vazia. */
    /** Guarda no Cofre (ou tira) sem mudar o lugar original. */
    fun setSecret(list: List<VaultItem>, folders: List<String>, on: Boolean) {
        scope.launch {
            var failed = 0
            for (p in folders) runCatching {
                val rec = hvIndex[ensureHvFolder(p)] ?: error(p)
                saveHvFolder(rec.copy(sec = on))
                refreshCovers()
            }.onFailure { failed++ }
            for (x in list) runCatching {
                editItem(x, { it.copy(extra = if (on) it.extra + ("sec" to "1") else it.extra - "sec", trashedAt = if (on) it.trashedAt else 0L) }) { it.copy(secret = on, trashedAt = if (on) it.trashedAt else 0L) }
            }.onFailure { failed++ }
            if (failed > 0) toast(tr(R.string.failed_to_update_the_vault_for, failed))
        }
    }

    suspend fun createFolder(path: String) {
        if (inSecret(normalizeFolder(path))) { toast(tr(R.string.this_name_can_t_be_used)); return }
        ensureHvFolder(normalizeFolder(path))
        registryFolders.value = hvIndex.allPaths()
    }

    /** Move um arquivo para outra pasta: troca o ID da pasta (d=) na legenda hv1. Preserva etiquetas e favorito. */
    suspend fun move(item: VaultItem, to: String, keepTag: String? = null) {
        moveHv(item, normalizeFolder(to))
    }

    /** Renomeia: o nome novo fica na legenda hv1 (n=), sem reenviar o arquivo. Vale em todos os aparelhos. */
    suspend fun rename(item: VaultItem, newName: String) {
        val nm = newName.replace(Regex("[\\r\\n/]+"), " ").trim()
        if (nm.isEmpty()) return
        editItem(item, { it.copy(extra = it.extra + ("n" to nm)) }) { it.copy(name = nm) }
    }

    /** Copia para outra pasta: novo envio do mesmo arquivo (pelo id remoto, sem reenviar os bytes) com legenda hv1 nova. */
    suspend fun copyTo(item: VaultItem, to: String) {
        if (item.parts.isNotEmpty()) throw IllegalStateException(tr(R.string.files_stored_in_parts_can_t))
        val dirId = ensureHvFolder(normalizeFolder(to))
        val old = HvCaption.parse(item.caption)
        val cap = (old?.copy(file = Hv.newId(), dir = dirId, asFile = item.parts.isNotEmpty() || dirId.isEmpty() || old.asFile, trashedAt = 0L)
            ?: HvCaption(file = Hv.newId(), dir = dirId, asFile = dirId.isEmpty())).encode()
        td.call(TdApi.SendMessage().apply {
            chatId = this@Vault.chatId
            inputMessageContent = TdApi.InputMessageDocument().apply {
                document = TdApi.InputDocument().apply {
                    document = TdApi.InputFileId(item.fileId)
                    disableContentTypeDetection = true
                }
                caption = TdApi.FormattedText().apply { text = cap; entities = emptyArray() }
            }
        })
        reload()
    }

    /**
     * Favorita (ou tira dos favoritos) vários arquivos da aba Arquivos de uma vez. A tela muda na hora;
     * a legenda de cada um é gravada em seguida e, se algum falhar, volta ao estado anterior.
     */
    fun setFileFavMany(list: List<VaultItem>, fav: Boolean) {
        val todo = list.filter { it.fileFav != fav }
        if (todo.isEmpty()) return
        val ids = todo.map { it.msgId }.toSet()
        itemsAll.update { l -> l.map { if (it.msgId in ids) it.copy(fileFav = fav) else it } }
        scope.launch {
            var failed = 0
            for (x in todo) {
                try {
                    editItem(x, { it.copy(extra = if (fav) it.extra + ("ff" to "1") else it.extra - "ff") }) { it.copy(fileFav = fav) }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    failed++
                    itemsAll.update { l -> l.map { if (it.msgId == x.msgId) it.copy(fileFav = !fav) else it } }
                }
            }
            if (failed > 0) toast(tr(R.string.couldn_t_update_favorite_for_x, failed))
        }
    }

    suspend fun setFav(item: VaultItem, fav: Boolean) {
        editItem(item, { it.copy(fav = fav) }) { it.copy(fav = fav) }
    }

    /** Define as etiquetas manuais do item (grava na legenda hv1). */
    suspend fun setLabels(item: VaultItem, labels: List<String>) {
        val ls = labels.map { it.trim().replace(",", " ").replace(Regex("\\s+"), " ") }.filter { it.isNotEmpty() }.distinct()
        editItem(item, { it.copy(labels = ls) }) { it.copy(labels = ls.joinToString(" , ")) }
    }

    /** Define o álbum (pasta de origem) dos itens: grava "o=" na legenda hv1. Serve para renomear um álbum ou juntar vários. */
    fun setOrigin(list: List<VaultItem>, origin: String) {
        val o = origin.replace(Regex("[\\r\\n]+"), " ").trim().take(80)
        if (list.isEmpty() || o.isEmpty()) return
        // Quem já está nesse álbum (mesma origem, marcada como álbum) não é regravado.
        val todo = list.filter { !(it.origin == o && it.manualAlbum) }
        val skipped = list.size - todo.size
        if (todo.isEmpty()) { toast(tr(R.string.album_all_already_in)); return }
        scope.launch {
            var failed = 0
            for (x in todo) {
                try {
                    editItem(x, { it.copy(origin = o, extra = it.extra - "bk" + ("al" to "1")) }) { it.copy(origin = o, manualAlbum = true, backupOrigin = false) }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    failed++
                }
            }
            toast(
                if (failed == 0) {
                    val moved = todo.size
                    val unit = if (moved == 1) tr(R.string.item) else tr(R.string.items)
                    if (skipped == 0) tr(R.string.album_updated_x_x, moved, unit) else tr(R.string.album_updated_x_x_skipped, moved, unit, skipped)
                } else tr(R.string.couldn_t_update_x_of_x, failed, todo.size),
            )
        }
    }

    /** Renomeia uma pasta: edita UM registro hv1; os arquivos seguem o ID e mudam de caminho sozinhos. */
    suspend fun renameFolder(path: String, newName: String): Int {
        val name = newName.trim().replace("/", "-")
        if (name.isEmpty()) return 0
        val rec = hvIndex.recordAtPath(path) ?: return 0
        if (rec.name != name) {
            saveHvFolder(rec.copy(name = name))
            itemsAll.update { l -> l.map { resolveItem(it) } }
            registryFolders.value = hvIndex.allPaths()
            refreshCovers()
        }
        return 0
    }

    /** Move uma pasta inteira para dentro de [toParent]: troca o "pai" no registro; o conteúdo segue sozinho. */
    suspend fun moveFolder(from: String, toParent: String): Int {
        val name = from.substringAfterLast('/')
        val base = normalizeFolder("$toParent/$name")
        if (base == from || base.startsWith("$from/")) return 0
        val rec = hvIndex.recordAtPath(from) ?: return 0
        saveHvFolder(rec.copy(parent = ensureHvFolder(normalizeFolder(toParent))))
        itemsAll.update { l -> l.map { resolveItem(it) } }
        registryFolders.value = hvIndex.allPaths()
        refreshCovers()
        return 0
    }

    /** Apaga a pasta, o que há dentro dela e os registros dela e das subpastas. */
    suspend fun deleteFolder(path: String) {
        val ids = itemsAll.value.filter { it.folder == path || it.folder.startsWith("$path/") }.flatMap { it.allMsgIds }
        for (chunk in ids.chunked(100)) {
            td.call(TdApi.DeleteMessages().apply {
                chatId = this@Vault.chatId
                messageIds = chunk.toLongArray()
                revoke = true
            })
        }
        val gone = ids.toSet()
        itemsAll.update { l -> l.filter { it.msgId !in gone && it.allMsgIds.none { m -> m in gone } } }
        val hvGone = hvIndex.underPath(path)
        for (chunk in hvGone.map { it.msgId }.filter { it > 0 }.chunked(100)) {
            runCatching { td.call(TdApi.DeleteMessages().apply { chatId = this@Vault.chatId; messageIds = chunk.toLongArray(); revoke = true }) }
        }
        hvIndex = hvIndex.without(hvGone.map { it.id })
        registryFolders.value = registryFolders.value.filterNot { it == path || it.startsWith("$path/") }.toSet()
        refreshCovers()
    }

    suspend fun deleteMany(list: List<VaultItem>) {
        val ids = list.flatMap { it.allMsgIds }
        for (chunk in ids.chunked(100)) {
            td.call(TdApi.DeleteMessages().apply {
                chatId = this@Vault.chatId
                messageIds = chunk.toLongArray()
                revoke = true
            })
        }
        val gone = list.map { it.msgId }.toSet()
        itemsAll.update { l -> l.filter { it.msgId !in gone } }
    }

    /** Manda para a Lixeira: grava del=<agora> na legenda. Some das telas (em todos os aparelhos) e só é apagado do Telegram por exclusão manual. */
    fun moveToTrash(list: List<VaultItem>) = setTrashed(list, System.currentTimeMillis())

    fun restoreFromTrash(list: List<VaultItem>) = setTrashed(list, 0L)

    private fun setTrashed(list: List<VaultItem>, ms: Long) {
        if (list.isEmpty()) return
        val ids = list.map { it.msgId }.toSet()
        // Muda na tela na hora; a legenda é gravada em seguida (se falhar, desfaz).
        val before = itemsAll.value.filter { it.msgId in ids }.associate { it.msgId to it.trashedAt }
        itemsAll.update { l -> l.map { if (it.msgId in ids) it.copy(trashedAt = ms) else it } }
        scope.launch {
            var failed = 0
            for (x in list) {
                try {
                    editItem(x, { it.copy(trashedAt = ms / 1000L) }) { it.copy(trashedAt = ms) }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    failed++
                    val old = before[x.msgId] ?: 0L
                    itemsAll.update { l -> l.map { if (it.msgId == x.msgId) it.copy(trashedAt = old) else it } }
                }
            }
            if (failed > 0) toast(tr(R.string.couldn_t_update_the_trash_for, failed))
        }
    }

    /** Apaga de vez (do Telegram) o que está na Lixeira. */
    suspend fun deleteForever(list: List<VaultItem>) {
        if (list.isEmpty()) return
        deleteMany(list)
    }

    suspend fun delete(item: VaultItem) {
        td.call(TdApi.DeleteMessages().apply {
            chatId = this@Vault.chatId
            messageIds = item.allMsgIds.toLongArray()
            revoke = true
        })
        itemsAll.update { l -> l.filter { it.msgId != item.msgId } }
    }

    // ---------- armazenamento local ----------

    /** Quanto cada tipo de cache local ocupa (para a página de armazenamento). */
    suspend fun cacheBreakdown(): List<Pair<String, Long>> = withContext(Dispatchers.IO) {
        fun sz(f: File) = f.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        listOf(
            tr(R.string.thumbnails) to sz(thumbDir),
            tr(R.string.downloaded_from_vault) to sz(File(app.filesDir, "tdfiles")),
            tr(R.string.reassembled_files) to sz(File(app.cacheDir, "joined")),
            tr(R.string.uploads_in_progress) to sz(File(app.cacheDir, "up")),
        )
    }

    suspend fun clearCache() {
        withContext(Dispatchers.IO) {
            runCatching { thumbDir.deleteRecursively() }
            runCatching { File(app.cacheDir, "joined").deleteRecursively() }
        }
        td.call(TdApi.OptimizeStorage().apply {
            size = 0
            ttl = 0
            count = 0
            immunityDelay = 0
            fileTypes = emptyArray()
            chatIds = LongArray(0)
            excludeChatIds = LongArray(0)
            returnDeletedFileStatistics = false
            chatLimit = 0
        })
    }
}

// Miniaturas: pequenas e comprimidas para o cache ficar leve.
private const val THUMB_PX = 360                         // lado menor das miniaturas de imagem
private const val FRAME_PX = 480                         // lado menor do quadro de vídeo (também é o pôster)
private const val THUMB_QUALITY = 74
private const val THUMB_CACHE_MAX = 96L * 1024 * 1024    // teto do cache de miniaturas
private const val DOWNLOAD_CACHE_MAX = 1024L * 1024 * 1024 // teto dos originais guardados no aparelho
private const val DROP_ORIGINAL_MIN = 1L * 1024 * 1024    // original baixado só para a miniatura e maior que isso é apagado depois
private const val BLACK_LUMA = 22f // brilho médio abaixo disso = quadro considerado preto
private const val SAME_SIZE_MIN = 100L * 1024          // abaixo disso o tamanho sozinho não identifica um arquivo
private const val SEND_THUMB_PX = 320                    // lado maior da miniatura enviada junto com a foto (limite do Telegram)
private const val SEND_THUMB_NAME = ".hv_thumb.jpg"
private const val COVER_PX = 720                         // lado menor da capa dos cartões do topo da Galeria
private const val COVER_QUALITY = 82
private const val COVER_SRC_MAX = 6L * 1024 * 1024       // só gera capa em alta a partir de fotos até esse tamanho
