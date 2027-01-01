package app.vault7th

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.Context
import android.content.IntentSender
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ======================================================================
// tr("Pronto para liberar", "Ready to free"): fotos/vídeos do aparelho que já estão no cofre
// ======================================================================

class FreeCandidate(val uri: Uri, val size: Long)
class FreeScan(val files: List<FreeCandidate>, val bytes: Long, val skippedRecent: Int)

private val UNSAFE_NAME = Regex("[\\\\/:*?\"<>|]")

/**
 * Compara arquivo do aparelho com o do cofre: tamanho exato em bytes e mesmo nome. O Telegram encurta nomes longos
 * (comum em Download), então um nome longo cortado, com a mesma extensão e tamanho, também conta.
 */
class VaultNames {
    private val bySize = HashMap<Long, MutableList<String>>()
    // O Telegram troca ou remove símbolos do nome (' & | # emojis…): compara só letras e números, mais a extensão.
    private fun norm(n: String): String {
        val dot = n.lastIndexOf('.')
        val stem = if (dot > 0) n.substring(0, dot) else n
        val ext = if (dot > 0) n.substring(dot + 1) else ""
        return stem.filter { it.isLetterOrDigit() }.lowercase() + "." + ext.lowercase()
    }

    fun add(name: String, size: Long) { bySize.getOrPut(size) { ArrayList() }.add(norm(name)) }

    fun has(localName: String, size: Long): Boolean {
        val n = norm(localName)
        return bySize[size]?.any { v ->
            if (v == n) return@any true
            val stem = v.substringBeforeLast('.')
            stem.length >= 30 && v.substringAfterLast('.').equals(n.substringAfterLast('.'), true) &&
                n.substringBeforeLast('.').startsWith(stem)
        } == true
    }
}

/**
 * Procura na galeria do aparelho arquivos que JÁ existem no cofre. Regra conservadora: mesmo nome e
 * exatamente o mesmo tamanho em bytes de um item do cofre (itens divididos em partes e fotos que o
 * Telegram recomprimiu não entram, pois o tamanho não bate).
 */
suspend fun scanFreeable(ctx: Context, vault: Vault, keepDays: Int): FreeScan = withContext(Dispatchers.IO) {
    val names = VaultNames()
    for (it in vault.itemsAll.value) {
        // Só o que está na Galeria; o que foi enviado para a aba Arquivos é liberado no card Arquivos.
        if (isSynced(vault, it) && it.parts.isEmpty() && it.showInGallery && it.folder.isEmpty() && it.size > 0) names.add(it.name, it.size)
    }
    val cutoff = System.currentTimeMillis() / 1000 - keepDays * 86400L
    val out = ArrayList<FreeCandidate>()
    var recent = 0
    val cols = arrayOf(
        MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.SIZE,
        MediaStore.MediaColumns.DATE_MODIFIED, MediaStore.MediaColumns.DATE_ADDED,
        MediaStore.MediaColumns.RELATIVE_PATH,
    )
    for (base in listOf(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)) {
        ctx.contentResolver.query(base, cols, null, null, null)?.use { c ->
            val iId = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val iName = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val iSize = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val iMod = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
            val iAdd = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            val iRel = c.getColumnIndexOrThrow(MediaStore.MediaColumns.RELATIVE_PATH)
            while (c.moveToNext()) {
                // Nunca oferece apagar o que foi baixado do próprio Heaven Cloud.
                if ((c.getString(iRel) ?: "").startsWith("Download/HeavenCloud/", ignoreCase = true)) continue
                val name = c.getString(iName) ?: continue
                val size = c.getLong(iSize)
                if (size <= 0L) continue
                if (!names.has(name, size)) continue
                val t = maxOf(c.getLong(iMod), c.getLong(iAdd))
                if (keepDays > 0 && t > cutoff) { recent++; continue }
                out.add(FreeCandidate(ContentUris.withAppendedId(base, c.getLong(iId)), size))
            }
        }
    }
    FreeScan(out, out.sumOf { it.size }, recent)
}

/** Pede ao Android para mandar os arquivos à lixeira (recuperáveis por 30 dias). O sistema pede a confirmação. */
@RequiresApi(Build.VERSION_CODES.R)
private fun trashSender(ctx: Context, uris: List<Uri>): IntentSender =
    MediaStore.createTrashRequest(ctx.contentResolver, uris, true).intentSender

private class TrashRun(val chunks: List<List<FreeCandidate>>) {
    var i = 0
    var freed = 0L
    var count = 0
}

// ======================================================================
// Álbuns do aparelho (aba Buscar): pastas locais com fotos/vídeos, estado do backup e "Liberar espaço"
// ======================================================================

class LocalMedia(val uri: Uri, val name: String, val size: Long, val isVideo: Boolean, val added: Long, val ar: Float = 1f)

class LocalAlbum(val key: String, val name: String, val pending: List<LocalMedia>, val backed: List<LocalMedia>, val cover: Uri?) {
    val total get() = pending.size + backed.size
    /** Tudo o que há na pasta (com e sem backup), mais recente primeiro. */
    val items: List<LocalMedia> = (pending + backed).sortedByDescending { it.added }
    /** Tudo o que há na pasta já está no cofre. */
    val done get() = pending.isEmpty() && backed.isNotEmpty()
}

/**
 * Lê as pastas do aparelho que têm fotos/vídeos (MediaStore) e separa o que já está no cofre
 * (mesmo nome e tamanho exato, a mesma regra do "Liberar espaço") do que ainda não tem backup.
 */
suspend fun scanLocalAlbums(ctx: Context, vault: Vault): List<LocalAlbum> = withContext(Dispatchers.IO) {
    val names = VaultNames()
    for (x in vault.itemsAll.value) {
        if (isSynced(vault, x) && x.parts.isEmpty() && x.isMedia && x.size > 0) names.add(x.name, x.size)
    }
    class Acc { val pending = ArrayList<LocalMedia>(); val backed = ArrayList<LocalMedia>(); var cover: Uri? = null }
    val map = LinkedHashMap<String, Acc>()
    val cols = arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.RELATIVE_PATH, MediaStore.MediaColumns.DATE_ADDED, MediaStore.MediaColumns.WIDTH, MediaStore.MediaColumns.HEIGHT)
    for (base in listOf(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)) {
        ctx.contentResolver.query(base, cols, null, null, MediaStore.MediaColumns.DATE_ADDED + " DESC")?.use { c ->
            val iId = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val iName = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val iSize = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val iRel = c.getColumnIndexOrThrow(MediaStore.MediaColumns.RELATIVE_PATH)
            val iAdd = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            val iW = c.getColumnIndexOrThrow(MediaStore.MediaColumns.WIDTH)
            val iH = c.getColumnIndexOrThrow(MediaStore.MediaColumns.HEIGHT)
            while (c.moveToNext()) {
                val name = c.getString(iName) ?: continue
                val size = c.getLong(iSize)
                if (size <= 0L) continue
                val rel = (c.getString(iRel) ?: "").trim()
                if (rel.startsWith("Android/") || rel.startsWith("Download/HeavenCloud/")) continue // dados de apps e downloads do próprio app
                val uri = ContentUris.withAppendedId(base, c.getLong(iId))
                val acc = map.getOrPut(rel) { Acc() }
                if (acc.cover == null) acc.cover = uri
                val w = c.getInt(iW); val h = c.getInt(iH)
                val m = LocalMedia(uri, name, size, base == MediaStore.Video.Media.EXTERNAL_CONTENT_URI, c.getLong(iAdd), if (w > 0 && h > 0) (w.toFloat() / h).coerceIn(0.5f, 2.2f) else 1f)
                if (names.has(name, size)) acc.backed.add(m) else acc.pending.add(m)
            }
        }
    }
    val raw = map.map { (rel, a) ->
        val parts = rel.trim('/').split('/').filter { it.isNotEmpty() }
        Triple(rel, parts, a)
    }
    val dupNames = raw.groupBy { it.second.lastOrNull().orEmpty() }.filter { it.value.size > 1 }.keys
    raw.map { (rel, parts, a) ->
        val last = parts.lastOrNull() ?: tr(R.string.internal_storage)
        // Duas pastas com o mesmo nome (ex.: Camera): mostra também a pasta de cima.
        val name = if (parts.lastOrNull().orEmpty() in dupNames && parts.size > 1) last + " (" + parts[parts.size - 2] + ")" else last
        LocalAlbum(rel, name, a.pending, a.backed, a.cover)
    }.sortedWith(compareByDescending<LocalAlbum> { it.pending.size }.thenBy { it.name.lowercase() })
}

class LocalAlbumsUi(
    val albums: List<LocalAlbum>?,   // null = ainda lendo
    val permOk: Boolean,
    val requestPerm: () -> Unit,
    val onTap: (LocalAlbum) -> Unit,                       // abre a pasta
    val opened: LocalAlbum?,                               // pasta aberta (com os arquivos dentro)
    val closeOpened: () -> Unit,
    val uploadMedia: (LocalAlbum, List<LocalMedia>) -> Unit, // envia os arquivos escolhidos
    val askAll: (LocalAlbum) -> Unit,                      // pergunta: backup de tudo (ou liberar espaço, se já tem backup)
    val askRename: (LocalAlbum) -> Unit = {},
    val askDelete: (LocalAlbum) -> Unit = {},
    val askFree: (LocalAlbum) -> Unit = {},               // libera só o que já tem backup
    val setBackup: (LocalAlbum, Boolean) -> Unit = { _, _ -> },
    val rescan: () -> Unit = {},                          // relê as pastas do aparelho
)

private var lastAlbums: List<LocalAlbum>? = null
private var lastEverything: List<LocalAlbum>? = null

/**
 * Estado da seção "Álbuns" da aba Buscar. Lista as pastas do aparelho que têm fotos/vídeos sem backup (e as que
 * tiveram o backup feito aqui, com a nuvem), faz o backup e o "Liberar espaço" (manda as cópias do aparelho para a
 * lixeira do Android; depois disso a pasta sai da lista). Também mostra os diálogos de confirmação.
 */
@Composable
fun rememberLocalAlbums(vault: Vault): LocalAlbumsUi {
    val ctx = LocalContext.current
    val prefs = (ctx.applicationContext as VaultApp).prefs
    val loadingNow by vault.loading.collectAsState()
    val items by vault.items.collectAsState()
    val transfers by vault.transfers.collectAsState()
    val busyUp = transfers.any { it.up && (it.state == TState.Active || it.state == TState.Preparing) }
    val perms = remember {
        if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
        else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    fun hasPerm() = perms.all { ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED }
    var permOk by remember { mutableStateOf(hasPerm()) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permOk = hasPerm() }
    var albums by remember { mutableStateOf(lastAlbums) }
    var everything by remember { mutableStateOf(lastEverything) }
    var openedKey by remember { mutableStateOf<String?>(null) }
    var tick by remember { mutableIntStateOf(0) }
    var hidden by remember { mutableStateOf(setOf<String>()) }
    var sheet by remember { mutableStateOf<LocalAlbum?>(null) }
    var run by remember { mutableStateOf<TrashRun?>(null) }
    var freeingKey by remember { mutableStateOf("") }
    val launcherRef = remember { arrayOfNulls<ActivityResultLauncher<IntentSenderRequest>>(1) }
    val scope = rememberCoroutineScope()
    var renaming by remember { mutableStateOf<LocalAlbum?>(null) }
    var deleting by remember { mutableStateOf<LocalAlbum?>(null) }

    LaunchedEffect(permOk, tick, items.size, busyUp, loadingNow) {
        if (!permOk || loadingNow) return@LaunchedEffect
        delay(600) // junta várias mudanças seguidas (envio em andamento)
        val all = runCatching { scanLocalAlbums(ctx, vault) }.getOrNull() ?: return@LaunchedEffect
        val kept = prefs.bkAlbums
        everything = all.also { lastEverything = it }
        // Aparecem: pastas com algo sem backup e as que tiveram o backup feito aqui (até liberar o espaço).
        albums = all.filter { it.pending.isNotEmpty() || (it.done && (it.key in kept || it.key in prefs.autoBackup)) }.also { lastAlbums = it }
    }

    fun finishRun(r: TrashRun, cancelled: Boolean) {
        run = null
        if (r.count > 0 && !cancelled) {
            // Espaço liberado: a pasta sai da lista, a não ser que ainda tenha arquivos sem backup.
            if (everything?.firstOrNull { it.key == freeingKey }?.pending.isNullOrEmpty()) {
                prefs.bkAlbums = prefs.bkAlbums - freeingKey
                hidden = hidden + freeingKey
            }
            openedKey = null
        }
        val msg = if (r.count == 0) tr(R.string.nothing_was_moved) else
            tr(R.string.x_file_s_in_the_android, r.count, fmtSize(r.freed)) + (if (cancelled) tr(R.string.stopped_halfway) else "")
        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
        tick++
    }

    fun launchChunk(r: TrashRun) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        try {
            val sender = trashSender(ctx, r.chunks[r.i].map { it.uri })
            launcherRef[0]?.launch(IntentSenderRequest.Builder(sender).build())
        } catch (e: Throwable) {
            Toast.makeText(ctx, e.message ?: tr(R.string.couldn_t_request_permission), Toast.LENGTH_LONG).show()
            finishRun(r, true)
        }
    }

    // Renomear a pasta de verdade (Arquivos do aparelho): exige "Acesso a todos os arquivos".
    fun renameFolder(al: LocalAlbum, newName: String) {
        val clean = newName.trim().replace(UNSAFE_NAME, "-").trim('.', ' ')
        val oldRel = al.key.trim('/')
        if (clean.isEmpty() || clean == oldRel.substringAfterLast('/')) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            Toast.makeText(ctx, tr(R.string.to_rename_folders_allow_all_files), Toast.LENGTH_LONG).show()
            runCatching {
                ctx.startActivity(
                    android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${ctx.packageName}"))
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
            return
        }
        val parent = oldRel.substringBeforeLast('/', "")
        val newRel = if (parent.isEmpty()) clean else "$parent/$clean"
        scope.launch {
            val err = withContext(Dispatchers.IO) {
                val root = Environment.getExternalStorageDirectory()
                val src = java.io.File(root, oldRel)
                val dst = java.io.File(root, newRel)
                when {
                    !src.isDirectory -> tr(R.string.folder_not_found)
                    dst.exists() -> tr(R.string.a_folder_with_that_name_already)
                    !src.renameTo(dst) -> tr(R.string.couldn_t_rename_the_folder)
                    else -> {
                        // Atualiza o MediaStore: some o caminho antigo e entra o novo.
                        val paths = al.items.map { java.io.File(src, it.name).absolutePath } + al.items.map { java.io.File(dst, it.name).absolutePath }
                        android.media.MediaScannerConnection.scanFile(ctx, paths.toTypedArray(), null, null)
                        null
                    }
                }
            }
            if (err != null) Toast.makeText(ctx, err, Toast.LENGTH_LONG).show()
            else {
                if (al.key in prefs.bkAlbums) prefs.bkAlbums = prefs.bkAlbums - al.key + "$newRel/"
                if (al.key in prefs.autoBackup) prefs.autoBackup = prefs.autoBackup - al.key + "$newRel/"
                openedKey = null
                Toast.makeText(ctx, tr(R.string.folder_renamed), Toast.LENGTH_SHORT).show()
                delay(1200)
                tick++
            }
        }
    }

    // Excluir a pasta: manda tudo o que há nela para a lixeira do Android (30 dias), com a confirmação do sistema.
    fun deleteFolder(al: LocalAlbum) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            Toast.makeText(ctx, tr(R.string.deleting_a_folder_is_available_on), Toast.LENGTH_LONG).show()
            return
        }
        (ctx.applicationContext as VaultApp).sync.setFolderBackup(al.key, false)
        freeingKey = al.key
        val nr = TrashRun(al.items.map { FreeCandidate(it.uri, it.size) }.chunked(1500))
        run = nr
        launchChunk(nr)
    }

    val trashLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
        val r = run ?: return@rememberLauncherForActivityResult
        if (res.resultCode == Activity.RESULT_OK) {
            r.freed += r.chunks[r.i].sumOf { it.size }
            r.count += r.chunks[r.i].size
            r.i++
            if (r.i < r.chunks.size) {
                run = r
                launchChunk(r)
            } else finishRun(r, false)
        } else finishRun(r, true)
    }
    SideEffect { launcherRef[0] = trashLauncher }

    sheet?.let { al ->
        val bytes = (if (al.done) al.backed else al.pending).sumOf { it.size }
        if (!al.done) {
            GlassAlertDialog(
                onDismissRequest = { sheet = null },
                title = { Text(tr(R.string.back_up_x, al.name)) },
                text = {
                    Text(
                        tr(R.string.x_file_s_x_not_backed, al.pending.size, fmtSize(bytes)),
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        sheet = null
                        prefs.bkAlbums = prefs.bkAlbums + al.key
                        prefs.backupOff = prefs.backupOff - al.key
                        (ctx.applicationContext as VaultApp).vault.upload(al.pending.map { it.uri }, "", false, al.name)
                        Toast.makeText(ctx, tr(R.string.uploading_x_file_s_track_in, al.pending.size), Toast.LENGTH_LONG).show()
                    }) { Text(tr(R.string.back_up)) }
                },
                dismissButton = { TextButton(onClick = { sheet = null }) { Text(tr(R.string.cancel)) } },
            )
        } else {
            val canFree = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
            GlassAlertDialog(
                onDismissRequest = { sheet = null },
                title = { Text(tr(R.string.x_is_backed_up, al.name)) },
                text = {
                    Text(
                        if (canFree) tr(R.string.x_file_s_x_are_already, al.backed.size, fmtSize(bytes))
                        else tr(R.string.freeing_up_space_is_available_on),
                    )
                },
                confirmButton = {
                    if (canFree) TextButton(onClick = {
                        sheet = null
                        freeingKey = al.key
                        val nr = TrashRun(al.backed.map { FreeCandidate(it.uri, it.size) }.chunked(1500))
                        run = nr
                        launchChunk(nr)
                    }) { Text(tr(R.string.free_up_space)) }
                },
                dismissButton = { TextButton(onClick = { sheet = null }) { Text(if (canFree) tr(R.string.cancel) else tr(R.string.close)) } },
            )
        }
    }

    renaming?.let { al ->
        var nome by remember(al.key) { mutableStateOf(al.key.trim('/').substringAfterLast('/')) }
        GlassAlertDialog(
            onDismissRequest = { renaming = null },
            title = { Text(tr(R.string.rename_folder)) },
            text = {
                Column {
                    OutlinedTextField(nome, { nome = it }, singleLine = true, label = { Text(tr(R.string.new_name)) })
                    Spacer(Modifier.height(6.dp))
                    Text(al.key.trim('/'), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(enabled = nome.isNotBlank(), onClick = { val n = nome; renaming = null; renameFolder(al, n) }) { Text(tr(R.string.rename)) } },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text(tr(R.string.cancel)) } },
        )
    }
    deleting?.let { al ->
        GlassAlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(tr(R.string.delete_x_2, al.name)) },
            text = {
                Text(
                    tr(R.string.x_file_s_x_in_this, al.total, fmtSize(al.items.sumOf { it.size })) +
                        (if (al.pending.isNotEmpty()) tr(R.string.warning_x_are_not_backed_up, al.pending.size) else ""),
                )
            },
            confirmButton = { TextButton(onClick = { deleting = null; deleteFolder(al) }) { Text(tr(R.string.delete_folder), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(tr(R.string.cancel)) } },
        )
    }

    val opened = openedKey?.let { k -> everything?.firstOrNull { it.key == k } }
    return LocalAlbumsUi(
        // Backup ligado vem primeiro (o último ligado na frente), depois as já enviadas, depois o resto.
        albums = albums?.filter { it.key !in hidden }?.let { list ->
            val on = prefs.autoBackup.toList()
            list.sortedWith(compareByDescending<LocalAlbum> { on.indexOf(it.key) }.thenByDescending { it.done })
        },
        permOk = permOk,
        requestPerm = { permLauncher.launch(perms) },
        onTap = { openedKey = it.key },
        opened = opened,
        closeOpened = { openedKey = null },
        rescan = { tick++ },
        uploadMedia = { al, list ->
            if (list.isNotEmpty()) {
                prefs.bkAlbums = prefs.bkAlbums + al.key
                prefs.backupOff = prefs.backupOff - al.key
                (ctx.applicationContext as VaultApp).vault.upload(list.map { it.uri }, "", false, al.name)
                Toast.makeText(ctx, tr(R.string.uploading_x_file_s_track_in, list.size), Toast.LENGTH_LONG).show()
            }
        },
        askAll = { sheet = it },
        askRename = { renaming = it },
        askDelete = { deleting = it },
        askFree = { sheet = LocalAlbum(it.key, it.name, emptyList(), it.backed, it.cover) },
        setBackup = { al, on ->
            if (on) prefs.bkAlbums = prefs.bkAlbums + al.key
            val sync = (ctx.applicationContext as VaultApp).sync
            sync.setFolderBackup(al.key, on)
            if (on && !sync.enabled.value) Toast.makeText(ctx, tr(R.string.folder_selected_turn_on_automatic_sync), Toast.LENGTH_LONG).show()
        },
    )
}

// ======================================================================
// Página
// ======================================================================

@Composable
private fun SectionTitle(text: String) = SettingsLabel(text)

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    SettingsCard { Column(Modifier.fillMaxWidth().padding(16.dp), content = content) }
}

@Composable
private fun KvRow(k: String, v: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(k, Modifier.weight(1f), fontSize = 14.sp)
        Text(v, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
    }
}

// Guardados entre aberturas da tela: evita recalcular do zero (e piscar) toda vez que a página abre.
private var lastCache: List<Pair<String, Long>>? = null
private var lastCloudTotals = List(3) { 0 to 0L }
private var lastScan: FreeScan? = null

/** Símbolo de infinito em degradê, com um brilho suave (o espaço no Telegram não tem limite). */
@Composable
private fun InfinitySymbol(modifier: Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.50f, h * 0.50f)
            cubicTo(w * 0.64f, h * 0.20f, w * 0.93f, h * 0.14f, w * 0.93f, h * 0.50f)
            cubicTo(w * 0.93f, h * 0.86f, w * 0.64f, h * 0.80f, w * 0.50f, h * 0.50f)
            cubicTo(w * 0.36f, h * 0.20f, w * 0.07f, h * 0.14f, w * 0.07f, h * 0.50f)
            cubicTo(w * 0.07f, h * 0.86f, w * 0.36f, h * 0.80f, w * 0.50f, h * 0.50f)
            close()
        }
        val brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(androidx.compose.ui.graphics.lerp(accent, Color.White, 0.3f), accent))
        fun line(width: Float, alpha: Float) = drawPath(
            path, brush, alpha,
            androidx.compose.ui.graphics.drawscope.Stroke(width, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round),
        )
        line(18.dp.toPx(), 0.08f)
        line(13.dp.toPx(), 0.16f)
        line(8.dp.toPx(), 1f)
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun StoragePage(app: VaultApp) {
    val vault = app.vault
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val items by vault.items.collectAsState()
    val loadingNow by vault.loading.collectAsState()
    val transfers by vault.transfers.collectAsState()
    val transferring = transfers.any { it.state == TState.Active || it.state == TState.Preparing }

    // ---- nuvem: mesma regra das abas (Galeria = foto/vídeo na raiz que não é "arquivo") ----
    val totals by produceState(lastCloudTotals, items) {
        value = withContext(Dispatchers.Default) {
            val g = items.filter { it.showInGallery && it.folder.isEmpty() }
            val photos = g.filter { !it.isVideo }
            val videos = g.filter { it.isVideo }
            val others = items.filter { !(it.showInGallery && it.folder.isEmpty()) }
            listOf(photos, videos, others).map { l -> l.size to l.sumOf { it.size } }
        }
        lastCloudTotals = value
    }
    val stats = listOf(R.string.photos, R.string.videos, R.string.files).mapIndexed { i, label -> Triple(tr(label), totals[i].first, totals[i].second) }
    val catIcons: List<ImageVector> = listOf(Ic.Image, Ic.Play, Ic.File)
    val catColors = listOf(cs.primary, cs.tertiary, cs.secondary)
    val totalBytes = stats.sumOf { it.third }

    // ---- aparelho ----
    var tick by remember { mutableIntStateOf(0) }
    var cache by remember { mutableStateOf(lastCache) }
    LaunchedEffect(tick) { cache = vault.cacheBreakdown().also { lastCache = it } }
    val dev = remember(tick) {
        runCatching { StatFs(Environment.getDataDirectory().path).let { it.totalBytes to it.availableBytes } }.getOrNull()
    }
    var clearing by remember { mutableStateOf(false) }
    var freedMsg by remember { mutableStateOf<String?>(null) }

    // ---- liberar espaço ----
    val perms = remember {
        if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
        else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    fun hasPerm() = perms.all { ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED }
    var permOk by remember { mutableStateOf(hasPerm()) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permOk = hasPerm() }
    var scan by remember { mutableStateOf(lastScan) }
    var scanning by remember { mutableStateOf(false) }
    var scanTick by remember { mutableIntStateOf(0) }
    var confirm by remember { mutableStateOf(false) }
    var run by remember { mutableStateOf<TrashRun?>(null) }
    val launcherRef = remember { arrayOfNulls<ActivityResultLauncher<IntentSenderRequest>>(1) }

    LaunchedEffect(permOk, scanTick, loadingNow) {
        if (!permOk || loadingNow || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return@LaunchedEffect
        scanning = true
        scan = runCatching { scanFreeable(ctx, vault, 0) }.getOrNull().also { lastScan = it }
        scanning = false
    }

    fun finishRun(r: TrashRun, cancelled: Boolean) {
        run = null
        val msg = if (r.count == 0) tr(R.string.nothing_was_moved) else
            tr(R.string.x_file_s_in_the_android, r.count, fmtSize(r.freed)) + (if (cancelled) tr(R.string.stopped_halfway) else "")
        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
        scanTick++
        tick++
    }

    fun launchChunk(r: TrashRun) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        try {
            val sender = trashSender(ctx, r.chunks[r.i].map { it.uri })
            launcherRef[0]?.launch(IntentSenderRequest.Builder(sender).build())
        } catch (e: Throwable) {
            Toast.makeText(ctx, e.message ?: tr(R.string.couldn_t_request_permission), Toast.LENGTH_LONG).show()
            finishRun(r, true)
        }
    }

    val trashLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
        val r = run ?: return@rememberLauncherForActivityResult
        if (res.resultCode == Activity.RESULT_OK) {
            r.freed += r.chunks[r.i].sumOf { it.size }
            r.count += r.chunks[r.i].size
            r.i++
            if (r.i < r.chunks.size) {
                run = r // força a tela a atualizar o "lote x de y"
                launchChunk(r)
            } else finishRun(r, false)
        } else finishRun(r, true)
    }
    SideEffect { launcherRef[0] = trashLauncher }

    // Atualizar a lista: só puxando para baixo (pull-to-refresh).
    PullToRefreshBox(isRefreshing = loadingNow, onRefresh = { vault.reload() }) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = LocalPagePad.current)) {
        PageHeader()
        // ---------- resumo da nuvem ----------
        SectionTitle(tr(R.string.cloud))
        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InfinitySymbol(Modifier.size(width = 92.dp, height = 56.dp))
                Spacer(Modifier.width(18.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${fmtSize(totalBytes)} " + tr(R.string.used), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr(R.string.in_vault), fontSize = 11.sp, color = cs.primary,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(cs.primary.copy(alpha = 0.16f)).padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                    Text(tr(R.string.no_storage_limit), fontSize = 12.sp, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(tr(R.string.saved_in_saved_messages_x_items, items.size), fontSize = 11.sp, color = cs.onSurfaceVariant)
                }
            }
            if (loadingNow) {
                Spacer(Modifier.height(10.dp))
                Text(tr(R.string.updating_the_list_numbers_may_change), fontSize = 12.sp, color = cs.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stats.forEachIndexed { i, s ->
                SettingsCard(Modifier.weight(1f)) { Column(Modifier.padding(12.dp)) {
                    Icon(catIcons[i], null, tint = catColors[i], modifier = Modifier.size(20.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(s.first, fontSize = 14.sp)
                    Text(tr(R.string.x_items, s.second), fontSize = 11.sp, color = cs.onSurfaceVariant)
                    Text(fmtSize(s.third), fontSize = 13.sp, color = catColors[i])
                } }
            }
        }

        // ---------- neste aparelho ----------
        SectionTitle(tr(R.string.on_this_device))
        Card {
            if (dev != null) {
                val used = (dev.first - dev.second).coerceAtLeast(0L)
                Text(tr(R.string.free_x_of_x, fmtSize(dev.second), fmtSize(dev.first)), fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(progress = { (used.toFloat() / dev.first.toFloat()).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape))
                Spacer(Modifier.height(8.dp))
            }
            val rows = cache
            if (rows == null) Text(tr(R.string.calculating), color = cs.onSurfaceVariant)
            else {
                rows.forEach { (k, v) -> KvRow(k, fmtSize(v)) }
                KvRow(tr(R.string.total_cache), fmtSize(rows.sumOf { it.second }))
            }
            Spacer(Modifier.height(10.dp))
            Button(
                modifier = Modifier.fillMaxWidth().height(44.dp),
                enabled = !clearing && !transferring && cache != null,
                onClick = {
                    scope.launch {
                        clearing = true
                        val before = cache?.sumOf { it.second } ?: 0L
                        runCatching { vault.clearCache() }.onFailure { Toast.makeText(ctx, it.message ?: tr(R.string.error), Toast.LENGTH_LONG).show() }
                        val after = vault.cacheBreakdown()
                        cache = after
                        freedMsg = tr(R.string.freed_x, fmtSize((before - after.sumOf { it.second }).coerceAtLeast(0L)))
                        tick++
                        clearing = false
                    }
                },
            ) {
                if (clearing) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text(tr(R.string.clear_cache))
            }
            freedMsg?.let { Text(it, color = cs.primary, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }
            Text(
                if (transferring) tr(R.string.wait_for_transfers_to_finish_before)
                else tr(R.string.the_cache_keeps_thumbnails_and_files),
                fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
            )
        }

        // ---------- liberar espaço ----------
        SectionTitle(tr(R.string.media))
        Card {
            when {
                Build.VERSION.SDK_INT < Build.VERSION_CODES.R ->
                    Text(tr(R.string.available_on_android_11_and_newer_2), color = cs.onSurfaceVariant)
                !permOk -> {
                    Text(tr(R.string.to_find_device_photos_and_videos), fontSize = 14.sp, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Button(modifier = Modifier.fillMaxWidth().height(44.dp), onClick = { permLauncher.launch(perms) }) { Text(tr(R.string.allow_access)) }
                }
                else -> {
                    val sc = scan
                    val r = run
                    when {
                        loadingNow && sc == null -> Text(tr(R.string.wait_for_the_vault_to_finish), color = cs.onSurfaceVariant)
                        sc == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(tr(R.string.checking_the_gallery), color = cs.onSurfaceVariant)
                        }
                        else -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(R.string.ready_to_free), Modifier.weight(1f), fontSize = 15.sp)
                                Text(fmtSize(sc!!.bytes), fontSize = 18.sp, color = cs.primary)
                            }
                            Text(tr(R.string.x_file_s_are_already_in, sc!!.files.size), fontSize = 13.sp, color = cs.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Button(
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                enabled = sc!!.files.isNotEmpty() && r == null,
                                onClick = { confirm = true },
                            ) {
                                Text(if (r != null) tr(R.string.batch_x_of_x, r.i + 1, r.chunks.size) else tr(R.string.free_up_space))
                            }
                            Text(
                                tr(R.string.files_go_to_the_android_trash),
                                fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        }


        SectionTitle(tr(R.string.files))
        FilesCleanupCard(vault, loadingNow)
    }
    }

    if (confirm) {
        val sc = scan
        GlassAlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(tr(R.string.free_up_space_on_this_device)) },
            text = {
                Text(
                    tr(R.string.x_file_s_x_already_in, sc?.files?.size ?: 0, fmtSize(sc?.bytes ?: 0L)),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    val files = sc?.files.orEmpty()
                    if (files.isNotEmpty()) {
                        val nr = TrashRun(files.chunked(1500))
                        run = nr
                        launchChunk(nr)
                    }
                }) { Text(tr(R.string.continue_label)) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(tr(R.string.cancel)) } },
        )
    }
}

// ---------- limpeza de files/: documentos, compactados, instaladores etc. ----------

private val MEDIA_EXT = setOf("jpg", "jpeg", "png", "webp", "gif", "heic", "heif", "bmp", "avif", "dng", "mp4", "mov", "mkv", "webm", "3gp", "avi", "m4v")
private val STD_DIRS = setOf("Download", "Documents", "DCIM", "Pictures", "Movies", "Music", "Android")

/** Confirmado pelo servidor (id definitivo do TDLib), fora da Lixeira e sem envio na fila com o mesmo nome. */
private fun isSynced(vault: Vault, x: VaultItem) =
    x.msgId % (1L shl 20) == 0L && x.trashedAt == 0L &&
        vault.transfers.value.none { it.up && it.state != TState.Done && it.name == x.name }

private class LocalFile(val file: java.io.File, val size: Long, val group: String)

/** Pasta de origem: o primeiro nível abaixo de Download/Documents (ou a pasta própria na memória). Vazio = arquivo solto. */
private fun originOf(rel: String): String {
    val p = rel.split('/').dropLast(1)
    return when {
        p.isEmpty() -> ""
        p[0] in STD_DIRS -> p.getOrNull(1).orEmpty()
        else -> p[0]
    }
}

private suspend fun scanFiles(ctx: Context, vault: Vault): List<LocalFile> = withContext(Dispatchers.IO) {
    // Fotos e vídeos guardados na aba Arquivos também entram aqui (mkv, mp4 etc.); os da Galeria ficam no card de mídia.
    val all = VaultNames()
    val inFiles = VaultNames()
    for (x in vault.itemsAll.value) {
        if (x.parts.isNotEmpty() || x.size <= 0 || !isSynced(vault, x)) continue
        all.add(x.name, x.size)
        if (!x.showInGallery || x.folder.isNotEmpty()) inFiles.add(x.name, x.size)
    }
    // Memória interna e cartão SD (a raiz do cartão é o que vem antes de "/Android/" na pasta do app nele).
    val roots = (listOf(Environment.getExternalStorageDirectory()) +
        ctx.getExternalFilesDirs(null).filterNotNull().map { java.io.File(it.path.substringBefore("/Android/")) }).distinctBy { it.path }
    roots.flatMap { root ->
        // Downloads feitos pelo próprio Heaven Cloud não são oferecidos para apagar (mesma regra da limpeza de fotos e vídeos).
        val own = java.io.File(root, "Download/HeavenCloud")
        val android = java.io.File(root, "Android")
        root.walkTopDown()
            // Todas as pastas, inclusive as ocultas; só a pasta Android (dados de apps) fica de fora.
            .onEnter { it == root || (it != own && it != android && it.name != ".thumbnails") }
            // Arquivos que começam com ponto ficam de fora: é assim que o Android nomeia o que já está na lixeira.
            .filter { it.isFile && !it.name.startsWith(".") }
            .filter { (if (it.extension.lowercase() in MEDIA_EXT) inFiles else all).has(it.name, it.length()) }
            .map { LocalFile(it, it.length(), originOf(it.relativeTo(root).invariantSeparatorsPath)) }
            .toList()
    }
}

/** Manda a foto/vídeo para a lixeira (30 dias). Se não der, o arquivo fica onde está: nunca apaga de vez. */
private suspend fun trashFile(ctx: Context, file: java.io.File): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
    return runCatching {
        val base = MediaStore.Files.getContentUri("external")
        val indexed = ctx.contentResolver.query(base, arrayOf(MediaStore.MediaColumns._ID), MediaStore.MediaColumns.DATA + "=?", arrayOf(file.path), null)
            ?.use { c -> if (c.moveToFirst()) ContentUris.withAppendedId(base, c.getLong(0)) else null }
        // Ainda fora do índice do Android: manda indexar antes.
        val uri = indexed ?: kotlinx.coroutines.withTimeoutOrNull(5_000L) {
            kotlinx.coroutines.suspendCancellableCoroutine<Uri?> { cont ->
                android.media.MediaScannerConnection.scanFile(ctx, arrayOf(file.path), null) { _, u -> if (cont.isActive) cont.resumeWith(Result.success(u)) }
            }
        } ?: return false
        val values = android.content.ContentValues().apply { put(MediaStore.MediaColumns.IS_TRASHED, 1) }
        ctx.contentResolver.update(uri, values, null, null) > 0
    }.getOrDefault(false)
}

@Composable
private fun FilesCleanupCard(vault: Vault, loading: Boolean) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var found by remember { mutableStateOf<List<LocalFile>?>(null) }
    var off by remember { mutableStateOf(setOf<String>()) } // grupos desmarcados
    var confirm by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val allow = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { tick++ }
    val granted = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && remember(tick) { Environment.isExternalStorageManager() }

    LaunchedEffect(granted, loading, tick) {
        if (granted && !loading) found = runCatching { scanFiles(ctx.applicationContext, vault) }.getOrDefault(emptyList())
    }

    Card {
        val list = found
        when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.R -> Text(tr(R.string.available_on_android_11_and_newer_2))
            !granted -> {
                Text(tr(R.string.to_find_uploaded_documents_allow_access), fontSize = 13.sp)
                Button(modifier = Modifier.fillMaxWidth().padding(top = 10.dp), onClick = {
                    allow.launch(android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${ctx.packageName}")))
                }) { Text(tr(R.string.allow_access)) }
            }
            list == null -> Text(tr(R.string.checking_files), color = cs.onSurfaceVariant)
            else -> {
                val chosen = list.filter { it.group !in off }
                list.groupBy { it.group }.toSortedMap().forEach { (g, l) ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(g !in off, { on -> off = if (on) off - g else off + g })
                        Text(g.ifEmpty { tr(R.string.loose_files) } + " (${l.size})", Modifier.weight(1f), fontSize = 14.sp)
                        Text(fmtSize(l.sumOf { it.size }), fontSize = 13.sp, color = cs.primary)
                    }
                }
                if (list.isEmpty()) Text(tr(R.string.no_uploaded_files_found), color = cs.onSurfaceVariant)
                Button(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), enabled = chosen.isNotEmpty() && !busy && !loading, onClick = { confirm = true }) {
                    Text(if (busy) tr(R.string.deleting) else tr(R.string.free) + " " + fmtSize(chosen.sumOf { it.size }))
                }
                TextButton(onClick = { found = null; tick++ }, enabled = !busy) { Text(tr(R.string.check_again)) }
            }
        }
    }

    if (confirm) {
        val chosen = found.orEmpty().filter { it.group !in off }
        GlassAlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(tr(R.string.delete_from_this_device)) },
            text = { Text(tr(R.string.x_file_s_will_be_permanently, chosen.size)) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    busy = true
                    scope.launch {
                        // confere de novo na hora: o que mudou ou entrou na fila fica de fora
                        val paths = chosen.map { it.file.path }.toHashSet()
                        // Fotos e vídeos vão para a lixeira do Android; o resto é apagado direto.
                        var failed = 0
                        val n = withContext(Dispatchers.IO) {
                            scanFiles(ctx.applicationContext, vault).filter { it.file.path in paths }.count { local ->
                                if (local.file.extension.lowercase() !in MEDIA_EXT) local.file.delete()
                                else trashFile(ctx.applicationContext, local.file).also { if (!it) failed++ }
                            }
                        }
                        val msg = tr(R.string.x_file_s_deleted, n) + if (failed > 0) "\n" + tr(R.string.x_not_moved_to_trash, failed) else ""
                        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
                        busy = false
                        tick++
                    }
                }) { Text(tr(R.string.delete_2)) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(tr(R.string.cancel)) } },
        )
    }
}
