package app.vault7th

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

@OptIn(ExperimentalFoundationApi::class)
/** Conteúdo do Cofre. Só é aberto depois da autenticação e fecha quando o app sai da tela. */
@Composable
fun CofreScreen(vault: Vault, prefs: Prefs, hz: HazeState, onClose: () -> Unit) {
    val all by vault.itemsAll.collectAsState()
    val roots by vault.secretRoots.collectAsState()
    val registry by vault.registryFolders.collectAsState()
    val public by vault.items.collectAsState()
    var path by remember { mutableStateOf("") }
    var viewer by remember { mutableStateOf<Pair<List<VaultItem>, Int>?>(null) }
    var sheet by remember { mutableStateOf<VaultItem?>(null) }
    var selF by remember { mutableStateOf(setOf<String>()) }
    var selI by remember { mutableStateOf(setOf<Long>()) }
    var deleting by remember { mutableStateOf(false) }
    val selecting = selF.isNotEmpty() || selI.isNotEmpty()
    fun clear() { selF = emptySet(); selI = emptySet() }
    fun toggleF(f: String) { selF = if (f in selF) selF - f else selF + f }
    fun toggleI(id: Long) { selI = if (id in selI) selI - id else selI + id }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(path) { clear() }
    val view = rememberFileView(prefs, "cofre", 1)

    val act = LocalContext.current.findActivity()
    DisposableEffect(act) {
        val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP) onClose() }
        act?.lifecycle?.addObserver(o)
        onDispose { act?.lifecycle?.removeObserver(o) }
    }
    BackHandler {
        if (selecting) clear()
        else if (path.isEmpty()) onClose()
        else path = path.substringBeforeLast('/').takeIf { vault.inSecret(it, roots) }.orEmpty()
    }

    val every = (registry + all.map { it.folder }.filter { it.isNotEmpty() })
        .flatMap { p -> p.trim('/').split('/').runningReduce { a, b -> "$a/$b" }.map { "/$it" } }.toSortedSet()
    val folders = if (path.isEmpty()) roots.sorted() else every.filter { it.substringBeforeLast('/') == path }
    val files = if (path.isEmpty()) all.filter { it.secret && !vault.inSecret(it.folder, roots) } else all.filter { it.folder == path }

    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).pointerInput(Unit) {}.statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (path.isEmpty()) onClose() else path = "" }) { Icon(Ic.Back, "Voltar") }
            Text(path.substringAfterLast('/').ifEmpty { "Cofre" }, fontSize = 22.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            ViewMenu(view)
        }
        if (folders.isEmpty() && files.isEmpty()) Text("Nada aqui. Selecione itens no app e toque no ícone do Cofre.", Modifier.padding(24.dp))
        LazyVerticalGrid(
            GridCells.Fixed(if (view.grid) view.cols else 1), Modifier.fillMaxSize().pinchFiles({ view.grid }, { view.level }) { view.level = it },
            contentPadding = PaddingValues(bottom = 130.dp),
        ) {
            items(folders, key = { "d$it" }) { f ->
                val inside = all.filter { it.folder == f || it.folder.startsWith("$f/") }
                val name = f.substringAfterLast('/')
                val long = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); toggleF(f) }
                val tap = { if (selecting) toggleF(f) else path = f }
                if (view.grid) FolderCard(name, "${inside.size} itens", inside.firstOrNull { it.isMedia }, vault, Modifier.padding(horizontal = 6.dp, vertical = 5.dp), fav = false, selected = f in selF, onLong = long) { tap() }
                else Row(
                    Modifier.fillMaxWidth().background(if (f in selF) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color.Transparent)
                        .combinedClickable(onClick = { tap() }, onLongClick = long)
                        .padding(horizontal = 20.dp, vertical = ((if (view.compact) 8 else 14) + view.zoom * 3).dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Ic.Folder, null, Modifier.size(((if (view.compact) 28 else 36) + view.zoom * 4).dp))
                    Text(name, Modifier.padding(start = 14.dp), fontSize = ((if (view.compact) 13 else 15) + view.zoom).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            items(files, key = { it.msgId }) { x ->
                val long = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); toggleI(x.msgId) }
                val on = x.msgId in selI
                val open = {
                    if (selecting) toggleI(x.msgId)
                    else if (x.isMedia) { val m = files.filter { it.isMedia }; viewer = m to m.indexOf(x) }
                    else sheet = x
                }
                if (view.grid) Box(Modifier.padding(horizontal = 6.dp, vertical = 5.dp)) { CloudFileCard(x, vault, on, selecting, view.cols, onLong = long) { open() } }
                else CloudFileRow(x, vault, on, selecting, showFolder = false, onLong = long, compact = view.compact, zoom = view.zoom) { open() }
            }
        }
    }
    if (selecting) {
    val takeOut: () -> Unit = {
        // Dentro de uma pasta guardada o item segue a pasta: restaura-se a pasta inteira, no início do Cofre.
        if (path.isNotEmpty()) Toast.makeText(ctx, "Restaure a pasta inteira no início do Cofre", Toast.LENGTH_SHORT).show()
        else { vault.setSecret(files.filter { it.msgId in selI }, selF.toList(), false); clear() }
    }
        val chosen = { files.filter { it.msgId in selI } }
        SelectionHost(
            hz, selF.size + selI.size, onClose = { clear() },
            onAll = { selF = folders.toSet(); selI = files.map { it.msgId }.toSet() },
            actions = listOf(
                SelAction(Ic.Share, tr("Compartilhar", "Share")) {
                    shareMany(ctx.applicationContext, vault, all.filter { x -> x.msgId in selI || selF.any { x.folder == it || x.folder.startsWith("$it/") } })
                },
                SelAction(Ic.HeartOutline, tr("Favorito", "Favorite")) {
                    val l = chosen()
                    vault.setFileFavMany(l, !l.all { it.fileFav })
                    selF.forEach { vault.setFolderFav(it, true) }
                    clear()
                },
                SelAction(Ic.Lock, tr("Tirar do Cofre", "Remove"), onClick = takeOut),
                SelAction(Ic.DeleteO, tr("Excluir", "Delete"), danger = true) { deleting = true },
            ),
        )
    }
    }
    viewer?.let { (l, i) -> CompositionLocalProvider(LocalCanTag provides false) { MediaViewer(l, i, vault) { viewer = null } } }
    sheet?.let { ItemSheet(it, vault) { sheet = null } }
    if (deleting) ConfirmDeleteDialog("${selF.size + selI.size} item(ns) do Cofre", permanent = true, onConfirm = {
        val l = files.filter { it.msgId in selI }
        val fs = selF.toList()
        deleting = false
        clear()
        scope.launch {
            try {
                if (l.isNotEmpty()) vault.deleteForever(l)
                for (f in fs) vault.deleteFolder(f)
            } catch (e: Exception) { Toast.makeText(ctx, e.message ?: "Erro ao excluir", Toast.LENGTH_LONG).show() }
        }
    }, onDismiss = { deleting = false })
}

/** Indica se a tela atual permite etiquetar (Galeria e Álbuns). */
val LocalCanTag = compositionLocalOf { true }

/** Mesmo controle de grade e densidade da aba Arquivos, salvo por local. */
class FileView(v: IntArray) {
    var grid by mutableStateOf(v[0] == 2)
    var compact by mutableStateOf(v[0] == 0)
    var zoom by mutableIntStateOf(v[1].coerceIn(0, 3))
    var cols by mutableIntStateOf(v[2].coerceIn(2, 7))
    /** O que a pinça ajusta: colunas na grade, zoom na lista. */
    var level: Int
        get() = if (grid) cols else zoom
        set(x) { if (grid) cols = x else zoom = x }
}

@Composable
fun rememberFileView(prefs: Prefs, key: String, default: Int): FileView {
    val view = remember(key) { FileView(prefs.viewFor(key) ?: intArrayOf(default, 1, 3)) }
    LaunchedEffect(view.grid, view.compact, view.zoom, view.cols) {
        prefs.setViewFor(key, intArrayOf(if (view.grid) 2 else if (view.compact) 0 else 1, view.zoom, view.cols))
    }
    return view
}

@Composable
fun ViewMenu(view: FileView) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }) { Text(if (view.grid) "▦" else "☰", fontSize = 20.sp) }
        GlassMenu(open, { open = false }) {
            fun mark(on: Boolean, t: String) = (if (on) "✓ " else "") + t
            DropdownMenuItem(text = { Text(mark(!view.grid && view.compact, "Compacto")) }, onClick = { view.grid = false; view.compact = true; open = false })
            DropdownMenuItem(text = { Text(mark(!view.grid && !view.compact, "Detalhado")) }, onClick = { view.grid = false; view.compact = false; open = false })
            DropdownMenuItem(text = { Text(mark(view.grid, "Grade em colunas")) }, onClick = { view.grid = true; open = false })
        }
    }
}
