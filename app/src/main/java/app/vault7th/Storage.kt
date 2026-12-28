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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
    private fun norm(n: String) = n.replace(UNSAFE_NAME, "_").replace(Regex("[_ ]+"), "_").trim('.', ' ')

    fun add(name: String, size: Long) { bySize.getOrPut(size) { ArrayList() }.add(norm(name)) }

    fun has(localName: String, size: Long): Boolean {
        val n = norm(localName)
        return bySize[size]?.any { v ->
            if (v == n) return@any true
            val stem = v.substringBeforeLast('.')
            stem.length >= 40 && v.substringAfterLast('.').equals(n.substringAfterLast('.'), true) &&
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
        if (isSynced(vault, it) && it.parts.isEmpty() && it.isMedia && it.size > 0) names.add(it.name, it.size)
    }
    val cutoff = System.currentTimeMillis() / 1000 - keepDays * 86400L
    val out = ArrayList<FreeCandidate>()
    var recent = 0
    val cols = arrayOf(
        MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.SIZE,
        MediaStore.MediaColumns.DATE_MODIFIED, MediaStore.MediaColumns.DATE_ADDED,
    )
    for (base in listOf(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)) {
        ctx.contentResolver.query(base, cols, null, null, null)?.use { c ->
            val iId = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val iName = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val iSize = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val iMod = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
            val iAdd = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            while (c.moveToNext()) {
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
        val last = parts.lastOrNull() ?: "Armazenamento interno"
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
        val msg = if (r.count == 0) "Nada foi movido." else
            "${r.count} arquivo(s) na lixeira do Android · ${fmtSize(r.freed)} liberados" + (if (cancelled) " (parou no meio)" else "")
        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
        tick++
    }

    fun launchChunk(r: TrashRun) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        try {
            val sender = trashSender(ctx, r.chunks[r.i].map { it.uri })
            launcherRef[0]?.launch(IntentSenderRequest.Builder(sender).build())
        } catch (e: Throwable) {
            Toast.makeText(ctx, e.message ?: tr("Não foi possível pedir a permissão", "Couldn't request permission"), Toast.LENGTH_LONG).show()
            finishRun(r, true)
        }
    }

    // Renomear a pasta de verdade (Arquivos do aparelho): exige "Acesso a todos os arquivos".
    fun renameFolder(al: LocalAlbum, newName: String) {
        val clean = newName.trim().replace(UNSAFE_NAME, "-").trim('.', ' ')
        val oldRel = al.key.trim('/')
        if (clean.isEmpty() || clean == oldRel.substringAfterLast('/')) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            Toast.makeText(ctx, tr("Para renomear pastas, permita “Acesso a todos os arquivos” ao Heaven Cloud.", "To rename folders, allow “All files access” for Heaven Cloud."), Toast.LENGTH_LONG).show()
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
                    !src.isDirectory -> tr("Pasta não encontrada", "Folder not found")
                    dst.exists() -> tr("Já existe uma pasta com esse nome", "A folder with that name already exists")
                    !src.renameTo(dst) -> tr("Não foi possível renomear a pasta", "Couldn't rename the folder")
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
                Toast.makeText(ctx, tr("Pasta renomeada", "Folder renamed"), Toast.LENGTH_SHORT).show()
                delay(1200)
                tick++
            }
        }
    }

    // Excluir a pasta: manda tudo o que há nela para a lixeira do Android (30 dias), com a confirmação do sistema.
    fun deleteFolder(al: LocalAlbum) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            Toast.makeText(ctx, tr("Excluir pasta está disponível a partir do Android 11.", "Deleting a folder is available on Android 11 and newer."), Toast.LENGTH_LONG).show()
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
                title = { Text(tr("Fazer backup de “${al.name}”?", "Back up “${al.name}”?")) },
                text = {
                    Text(
                        "${al.pending.size} arquivo(s) (${fmtSize(bytes)}) ainda sem backup serão enviados para a Galeria do Heaven Cloud. " +
                            tr("Os originais continuam no aparelho.", "The originals stay on this device."),
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        sheet = null
                        prefs.bkAlbums = prefs.bkAlbums + al.key
                        prefs.backupOff = prefs.backupOff - al.key
                        (ctx.applicationContext as VaultApp).vault.upload(al.pending.map { it.uri }, "", false, al.name)
                        Toast.makeText(ctx, tr("Enviando ${al.pending.size} arquivo(s)… acompanhe em Transferências", "Uploading ${al.pending.size} file(s)… track in Transfers"), Toast.LENGTH_LONG).show()
                    }) { Text(tr("Fazer backup", "Back up")) }
                },
                dismissButton = { TextButton(onClick = { sheet = null }) { Text(tr("Cancelar", "Cancel")) } },
            )
        } else {
            val canFree = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
            GlassAlertDialog(
                onDismissRequest = { sheet = null },
                title = { Text(tr("“${al.name}” já tem backup", "“${al.name}” is backed up")) },
                text = {
                    Text(
                        if (canFree) "${al.backed.size} arquivo(s) (${fmtSize(bytes)}) já estão no cofre. Liberar espaço move as cópias do aparelho para a lixeira do Android " +
                            "(recuperáveis por 30 dias; o Android pede a sua confirmação) e tira a pasta desta lista. Nada é apagado do cofre."
                        else tr("Liberar espaço está disponível a partir do Android 11.", "Freeing up space is available on Android 11 and newer."),
                    )
                },
                confirmButton = {
                    if (canFree) TextButton(onClick = {
                        sheet = null
                        freeingKey = al.key
                        val nr = TrashRun(al.backed.map { FreeCandidate(it.uri, it.size) }.chunked(1500))
                        run = nr
                        launchChunk(nr)
                    }) { Text(tr("Liberar espaço", "Free up space")) }
                },
                dismissButton = { TextButton(onClick = { sheet = null }) { Text(tr(if (canFree) "Cancelar" else "Fechar", if (canFree) "Cancel" else "Close")) } },
            )
        }
    }

    renaming?.let { al ->
        var nome by remember(al.key) { mutableStateOf(al.key.trim('/').substringAfterLast('/')) }
        GlassAlertDialog(
            onDismissRequest = { renaming = null },
            title = { Text(tr("Renomear pasta", "Rename folder")) },
            text = {
                Column {
                    OutlinedTextField(nome, { nome = it }, singleLine = true, label = { Text(tr("Novo nome", "New name")) })
                    Spacer(Modifier.height(6.dp))
                    Text(al.key.trim('/'), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(enabled = nome.isNotBlank(), onClick = { val n = nome; renaming = null; renameFolder(al, n) }) { Text(tr("Renomear", "Rename")) } },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text(tr("Cancelar", "Cancel")) } },
        )
    }
    deleting?.let { al ->
        GlassAlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(tr("Excluir “${al.name}”?", "Delete “${al.name}”?")) },
            text = {
                Text(
                    tr(
                        "${al.total} arquivo(s) (${fmtSize(al.items.sumOf { it.size })}) desta pasta vão para a lixeira do Android e ficam recuperáveis por 30 dias; o Android pede a sua confirmação." +
                            (if (al.pending.isNotEmpty()) " Atenção: ${al.pending.size} ainda não têm backup no Heaven Cloud." else ""),
                        "${al.total} file(s) (${fmtSize(al.items.sumOf { it.size })}) in this folder will go to the Android trash and stay recoverable for 30 days; Android asks you to confirm." +
                            (if (al.pending.isNotEmpty()) " Warning: ${al.pending.size} are not backed up in Heaven Cloud yet." else ""),
                    ),
                )
            },
            confirmButton = { TextButton(onClick = { deleting = null; deleteFolder(al) }) { Text(tr("Excluir pasta", "Delete folder"), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(tr("Cancelar", "Cancel")) } },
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
                Toast.makeText(ctx, tr("Enviando ${list.size} arquivo(s)… acompanhe em Transferências", "Uploading ${list.size} file(s)… track in Transfers"), Toast.LENGTH_LONG).show()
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
            if (on && !sync.enabled.value) Toast.makeText(ctx, tr("Pasta marcada. Ligue a sincronização automática para enviar.", "Folder selected. Turn on automatic sync to upload."), Toast.LENGTH_LONG).show()
        },
    )
}

// ======================================================================
// Página
// ======================================================================

@Composable
private fun Donut(parts: List<Pair<Float, Color>>, track: Color, modifier: Modifier) {
    Canvas(modifier) {
        val sw = 16.dp.toPx()
        val d = size.minDimension - sw
        val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
        val box = Size(d, d)
        drawArc(track, 0f, 360f, false, tl, box, style = Stroke(sw))
        val total = parts.sumOf { it.first.toDouble() }.toFloat()
        if (total > 0f) {
            var start = -90f
            for ((v, c) in parts) {
                val sweep = 360f * v / total
                if (sweep > 0f) {
                    drawArc(c, start, (sweep - 2f).coerceAtLeast(0.6f), false, tl, box, style = Stroke(sw, cap = StrokeCap.Butt))
                    start += sweep
                }
            }
        }
    }
}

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
private var lastScan: FreeScan? = null

/** Símbolo de infinito em degradê, com um brilho suave (o espaço no Telegram não tem limite). */
@Composable
private fun InfinitySymbol(modifier: Modifier) {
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
        val brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF22E6F2), Color(0xFF4DA8FF)))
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
    val stats = remember(items) {
        val g = items.filter { it.showInGallery && it.folder.isEmpty() }
        val photos = g.filter { !it.isVideo }
        val videos = g.filter { it.isVideo }
        val others = items.filter { !(it.showInGallery && it.folder.isEmpty()) }
        listOf(
            Triple(tr("Fotos", "Photos"), photos.size, photos.sumOf { it.size }),
            Triple(tr("Vídeos", "Videos"), videos.size, videos.sumOf { it.size }),
            Triple(tr("Arquivos", "Files"), others.size, others.sumOf { it.size }),
        )
    }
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
        val msg = if (r.count == 0) "Nada foi movido." else
            "${r.count} arquivo(s) na lixeira do Android · ${fmtSize(r.freed)} liberados" + (if (cancelled) " (parou no meio)" else "")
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
            Toast.makeText(ctx, e.message ?: tr("Não foi possível pedir a permissão", "Couldn't request permission"), Toast.LENGTH_LONG).show()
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
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        // ---------- resumo da nuvem ----------
        SectionTitle(tr("Nuvem", "Cloud"))
        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InfinitySymbol(Modifier.size(width = 92.dp, height = 56.dp))
                Spacer(Modifier.width(18.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${fmtSize(totalBytes)} " + tr("usados", "used"), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr("no cofre", "in vault"), fontSize = 11.sp, color = cs.primary,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(cs.primary.copy(alpha = 0.16f)).padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                    Text(tr("Sem limite de espaço", "No storage limit"), fontSize = 12.sp, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(tr("Salvo nas Mensagens Salvas · ${items.size} itens", "Saved in Saved Messages · ${items.size} items"), fontSize = 11.sp, color = cs.onSurfaceVariant)
                }
            }
            if (loadingNow) {
                Spacer(Modifier.height(10.dp))
                Text(tr("Atualizando a lista… os números podem mudar.", "Updating the list… numbers may change."), fontSize = 12.sp, color = cs.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stats.forEachIndexed { i, s ->
                SettingsCard(Modifier.weight(1f)) { Column(Modifier.padding(12.dp)) {
                    Icon(catIcons[i], null, tint = catColors[i], modifier = Modifier.size(20.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(s.first, fontSize = 14.sp)
                    Text("${s.second} itens", fontSize = 11.sp, color = cs.onSurfaceVariant)
                    Text(fmtSize(s.third), fontSize = 13.sp, color = catColors[i])
                } }
            }
        }

        // ---------- neste aparelho ----------
        SectionTitle(tr("Neste aparelho", "On this device"))
        Card {
            if (dev != null) {
                val used = (dev.first - dev.second).coerceAtLeast(0L)
                Text("Livre: ${fmtSize(dev.second)} de ${fmtSize(dev.first)}", fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(progress = { (used.toFloat() / dev.first.toFloat()).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape))
                Spacer(Modifier.height(8.dp))
            }
            val rows = cache
            if (rows == null) Text("Calculando…", color = cs.onSurfaceVariant)
            else {
                rows.forEach { (k, v) -> KvRow(k, fmtSize(v)) }
                KvRow(tr("Total do cache", "Total cache"), fmtSize(rows.sumOf { it.second }))
            }
            Spacer(Modifier.height(10.dp))
            Button(
                modifier = Modifier.fillMaxWidth().height(44.dp),
                enabled = !clearing && !transferring && cache != null,
                onClick = {
                    scope.launch {
                        clearing = true
                        val before = cache?.sumOf { it.second } ?: 0L
                        runCatching { vault.clearCache() }.onFailure { Toast.makeText(ctx, it.message ?: tr("Erro", "Error"), Toast.LENGTH_LONG).show() }
                        val after = vault.cacheBreakdown()
                        cache = after
                        freedMsg = "Liberados ${fmtSize((before - after.sumOf { it.second }).coerceAtLeast(0L))}"
                        tick++
                        clearing = false
                    }
                },
            ) {
                if (clearing) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text(tr("Limpar cache", "Clear cache"))
            }
            freedMsg?.let { Text(it, color = cs.primary, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }
            Text(
                if (transferring) tr("Espere as transferências terminarem para limpar o cache.", "Wait for transfers to finish before clearing the cache.")
                else "O cache guarda miniaturas e arquivos já abertos. Apagar não remove nada do Telegram; tudo baixa de novo quando precisar.",
                fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
            )
        }

        // ---------- liberar espaço ----------
        SectionTitle(tr("Mídia (media/)", "Media (media/)"))
        Card {
            when {
                Build.VERSION.SDK_INT < Build.VERSION_CODES.R ->
                    Text(tr("Disponível a partir do Android 11.", "Available on Android 11 and newer."), color = cs.onSurfaceVariant)
                !permOk -> {
                    Text("Para achar as fotos e vídeos do aparelho que já estão no cofre, o Heaven Cloud precisa ler sua galeria. Escolha \"Permitir tudo\".", fontSize = 14.sp, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Button(modifier = Modifier.fillMaxWidth().height(44.dp), onClick = { permLauncher.launch(perms) }) { Text(tr("Permitir acesso", "Allow access")) }
                }
                else -> {
                    val sc = scan
                    val r = run
                    when {
                        loadingNow && sc == null -> Text("Espere o cofre terminar de carregar para conferir o que já foi salvo.", color = cs.onSurfaceVariant)
                        sc == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(tr("Conferindo a galeria…", "Checking the gallery…"), color = cs.onSurfaceVariant)
                        }
                        else -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tr("Pronto para liberar", "Ready to free"), Modifier.weight(1f), fontSize = 15.sp)
                                Text(fmtSize(sc!!.bytes), fontSize = 18.sp, color = cs.primary)
                            }
                            Text("${sc!!.files.size} arquivo(s) já estão no cofre (mesmo nome e tamanho exato).", fontSize = 13.sp, color = cs.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Button(
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                enabled = sc!!.files.isNotEmpty() && r == null,
                                onClick = { confirm = true },
                            ) {
                                Text(if (r != null) "Lote ${r.i + 1} de ${r.chunks.size}…" else "Liberar espaço")
                            }
                            Text(
                                "Os arquivos vão para a lixeira do Android e ficam recuperáveis por 30 dias. O Android pede a sua confirmação antes. Nada é apagado do cofre.",
                                fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        }


        SectionTitle(tr("Arquivos (files/)", "Files (files/)"))
        FilesCleanupCard(vault, loadingNow)
    }
    }

    if (confirm) {
        val sc = scan
        GlassAlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(tr("Liberar espaço no aparelho?", "Free up space on this device?")) },
            text = {
                Text(
                    "${sc?.files?.size ?: 0} arquivo(s) (${fmtSize(sc?.bytes ?: 0L)}) que já estão no cofre serão movidos para a lixeira do Android, onde ficam 30 dias antes de sumir de vez. " +
                        tr("O Android vai pedir confirmação, em lotes de até 1.500 itens.", "Android will ask for confirmation, in batches of up to 1,500 items."),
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
                }) { Text(tr("Continuar", "Continue")) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(tr("Cancelar", "Cancel")) } },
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
        rel.startsWith("Download/HeavenCloud/files/") -> p.getOrNull(3).orEmpty()
        rel.startsWith("Download/HeavenCloud/") -> ""
        p.isEmpty() -> ""
        p[0] in STD_DIRS -> p.getOrNull(1).orEmpty()
        else -> p[0]
    }
}

private suspend fun scanFiles(vault: Vault): List<LocalFile> = withContext(Dispatchers.IO) {
    val keys = vault.itemsAll.value.filter { it.parts.isEmpty() && it.size > 0 && isSynced(vault, it) }.map { it.name + "|" + it.size }.toHashSet()
    val root = Environment.getExternalStorageDirectory()
    root.walkTopDown()
        .onEnter { it == root || (!it.name.startsWith(".") && !(it.parentFile == root && it.name == "Android")) }
        .filter { it.isFile && !it.name.startsWith(".") && it.extension.lowercase() !in MEDIA_EXT }
        .filter { (it.name.replace(UNSAFE_NAME, "_") + "|" + it.length()) in keys }
        .map { LocalFile(it, it.length(), originOf(it.relativeTo(root).invariantSeparatorsPath)) }
        .toList()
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
        if (granted && !loading) found = runCatching { scanFiles(vault) }.getOrDefault(emptyList())
    }

    Card {
        val list = found
        when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.R -> Text(tr("Disponível a partir do Android 11.", "Available on Android 11 and newer."))
            !granted -> {
                Text(tr("Para achar documentos já enviados, permita o acesso a todos os arquivos.", "To find uploaded documents, allow access to all files."), fontSize = 13.sp)
                Button(modifier = Modifier.fillMaxWidth().padding(top = 10.dp), onClick = {
                    allow.launch(android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${ctx.packageName}")))
                }) { Text(tr("Permitir acesso", "Allow access")) }
            }
            list == null -> Text(tr("Conferindo os arquivos…", "Checking files…"), color = cs.onSurfaceVariant)
            else -> {
                val chosen = list.filter { it.group !in off }
                list.groupBy { it.group }.toSortedMap().forEach { (g, l) ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(g !in off, { on -> off = if (on) off - g else off + g })
                        Text(g.ifEmpty { tr("Arquivos soltos", "Loose files") } + " (${l.size})", Modifier.weight(1f), fontSize = 14.sp)
                        Text(fmtSize(l.sumOf { it.size }), fontSize = 13.sp, color = cs.primary)
                    }
                }
                if (list.isEmpty()) Text(tr("Nenhum arquivo já enviado encontrado.", "No uploaded files found."), color = cs.onSurfaceVariant)
                Button(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), enabled = chosen.isNotEmpty() && !busy && !loading, onClick = { confirm = true }) {
                    Text(if (busy) tr("Apagando…", "Deleting…") else tr("Liberar", "Free") + " " + fmtSize(chosen.sumOf { it.size }))
                }
                TextButton(onClick = { found = null; tick++ }, enabled = !busy) { Text(tr("Conferir de novo", "Check again")) }
            }
        }
    }

    if (confirm) {
        val chosen = found.orEmpty().filter { it.group !in off }
        GlassAlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(tr("Apagar do aparelho?", "Delete from this device?")) },
            text = { Text(tr("${chosen.size} arquivo(s) serão apagados de vez, sem lixeira. As cópias na nuvem continuam.", "${chosen.size} file(s) will be permanently deleted, with no trash. Cloud copies remain.")) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    busy = true
                    scope.launch {
                        // confere de novo na hora: o que mudou ou entrou na fila fica de fora
                        val paths = chosen.map { it.file.path }.toHashSet()
                        val n = withContext(Dispatchers.IO) { scanFiles(vault).count { it.file.path in paths && it.file.delete() } }
                        Toast.makeText(ctx, tr("$n arquivo(s) apagado(s)", "$n file(s) deleted"), Toast.LENGTH_LONG).show()
                        busy = false
                        tick++
                    }
                }) { Text(tr("Apagar", "Delete")) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(tr("Cancelar", "Cancel")) } },
        )
    }
}
