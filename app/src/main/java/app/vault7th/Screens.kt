@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)

package app.vault7th

import androidx.compose.runtime.derivedStateOf
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.MainScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import kotlin.math.abs
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.graphics.Path
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.zIndex
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.vault7th.glass.BarTab
import app.vault7th.glass.GlassStyle
import app.vault7th.glass.LiquidBottomBar
import app.vault7th.glass.LiquidGlassIconButton
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import coil.compose.AsyncImage
import coil.request.ImageRequest
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// ======================================================================
// Barras que somem ao rolar + barra de rolagem lateral
// ======================================================================

class ChromeState {
    var visible by mutableStateOf(true)
    /** Botão "Carregar" da tela atual (desenhado pelo MainShell, fora da área de fundo do vidro). */
    var upload by mutableStateOf<UploadSpec?>(null)
    var uploadVisible by mutableStateOf(true)
    /** Pesquisa da Galeria: fica na barra flutuante de baixo (botão de lupa embutido). */
    var searchOpen by mutableStateOf(false)
    var query by mutableStateOf("")
    var searchCount by mutableIntStateOf(0)
    /** Visualizador em tela cheia aberto: a barra e o botão de vidro saem da composição. */
    var immersive by mutableStateOf(false)
    /** Incrementa quando o usuário toca em "Galeria" estando nela: a grade volta ao topo. */
    var scrollTop by mutableIntStateOf(0)
    /** Botão do Gestor de downloads está visível no topo (as telas deixam espaço no canto). */
    var dlButton by mutableStateOf(false)
    /** Há itens selecionados: a barra de seleção ocupa o topo, então a pesquisa fixa some. */
    var selecting by mutableStateOf(false)
    /** Com itens selecionados (Fotos/Arquivos) o botão flutuante vira "baixar selecionados". */
    var selectionDownload by mutableStateOf<(() -> Unit)?>(null)
    var selectionCount by mutableIntStateOf(0)
    /** Pesquisa fixa no topo (vidro): a Galeria abre o hub ao tocar; a aba Arquivos filtra a lista. */
    var filesQuery by mutableStateOf("")
    var filesCount by mutableIntStateOf(0)
    /** Incrementa quando o usuário toca em "Arquivos" estando nela: volta para a tela inicial de Arquivos. */
    var filesHome by mutableIntStateOf(0)
    /** Toque em "Você" já estando nela: o menu volta à página principal. */
    var menuHome by mutableIntStateOf(0)
    /** Toque em "Buscar" já estando nela (dentro de uma sub-aba): volta para a tela inicial de Buscar. */
    var searchHome by mutableIntStateOf(0)
}

data class UploadSpec(val mimes: List<String>, val folder: String, val asFile: Boolean)

/** A tela registra aqui o que o botão "Carregar" deve fazer e se ele aparece. */
@Composable
private fun RegisterUpload(chrome: ChromeState, spec: UploadSpec, visible: Boolean) {
    SideEffect {
        chrome.upload = spec
        chrome.uploadVisible = visible
    }
    DisposableEffect(spec) { onDispose { if (chrome.upload == spec) chrome.upload = null } }
}

private fun ChromeState.connection() = object : NestedScrollConnection {
    override fun onPreScroll(available: androidx.compose.ui.geometry.Offset, source: NestedScrollSource): androidx.compose.ui.geometry.Offset {
        if (available.y < -6f) visible = false else if (available.y > 6f) visible = true
        return androidx.compose.ui.geometry.Offset.Zero
    }
}

/**
 * Altura (px) de cada item já medido da lista, para a alça de Arquivos. Itens ainda não medidos valem a média dos medidos.
 * Como a posição da alça e o destino do arrasto usam esta MESMA tabela, os dois sempre concordam (antes dependiam da altura
 * média dos itens visíveis, que muda a cada rolagem e fazia a lista pular e voltar enquanto se arrastava).
 */
private class HeightCache {
    private val h = HashMap<Int, Float>()
    private var sum = 0f
    fun put(i: Int, v: Float) { val old = h.put(i, v); sum += v - (old ?: 0f) }
    val avg: Float get() = if (h.isEmpty()) 1f else (sum / h.size).coerceAtLeast(1f)
    /** Posição (px) onde o item [i] começa = soma das alturas de tudo que vem antes dele. */
    fun before(i: Int): Float { val a = avg; var t = 0f; for (j in 0 until i) t += h[j] ?: a; return t }
    /** Item que contém a posição [t] (px) e quantos px dele já ficaram para cima. */
    fun locate(t: Float, count: Int): Pair<Int, Int> {
        val a = avg; var acc = 0f
        for (j in 0 until count) { val x = h[j] ?: a; if (acc + x > t) return j to (t - acc).toInt().coerceAtLeast(0); acc += x }
        return (count - 1).coerceAtLeast(0) to 0
    }
}

/** Posição da alça; [scrollable] = há o que rolar. */
private data class ScrollMetrics(val total: Int, val frac: Float, val maxPos: Float, val scrollable: Boolean)

private fun scrollMetrics(state: LazyGridState, smooth: Boolean, cache: HeightCache): ScrollMetrics {
    val layout = state.layoutInfo
    val total = layout.totalItemsCount
    val vis = layout.visibleItemsInfo
    if (smooth) {
        // Itens da mesma linha dividem a altura da linha, assim a soma até o começo de qualquer linha é exata.
        for ((_, line) in vis.groupBy { it.row }) {
            val rowH = line.maxOf { it.size.height }.toFloat()
            val part = rowH / line.size
            for (x in line) cache.put(x.index, part)
        }
    }
    val viewPx = (layout.viewportSize.height - layout.beforeContentPadding - layout.afterContentPadding).coerceAtLeast(1)
    val maxPos = if (smooth) (cache.before(total) - viewPx).coerceAtLeast(1f)
        else (total - vis.size.coerceAtLeast(1)).coerceAtLeast(1).toFloat()
    val pos = if (smooth) cache.before(state.firstVisibleItemIndex) + state.firstVisibleItemScrollOffset
        else state.firstVisibleItemIndex.toFloat()
    val frac = when {
        smooth && !state.canScrollBackward -> 0f
        smooth && !state.canScrollForward -> 1f
        else -> (pos / maxPos).coerceIn(0f, 1f)
    }
    return ScrollMetrics(total, frac, maxPos, state.canScrollForward || state.canScrollBackward)
}

/** Informação mostrada no balão ao arrastar a alça (mês/ano, quantidade de itens e uma capa). */
class ScrubInfo(val title: String, val subtitle: String, val cover: VaultItem?)

/**
 * Alça em aba no canto direito: aparece ao rolar, some ao parar e pode ser arrastada para navegar rápido.
 * Ao arrastar, muda para a cor de destaque e mostra um balão com a capa, o mês/ano e a contagem de itens.
 */
@Composable
private fun BoxScope.GridScrollbar(
    state: LazyGridState, topPad: Dp, bottomPad: Dp,
    vault: Vault? = null, smooth: Boolean = false, resetKey: Any? = null, backdrop: com.kyant.backdrop.Backdrop? = null, info: (Int) -> ScrubInfo? = { null },
) {
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val density = androidx.compose.ui.platform.LocalDensity.current
    var dragging by remember { mutableStateOf(false) }
    var show by remember { mutableStateOf(false) }
    var trackH by remember { mutableIntStateOf(0) }
    var dragFrac by remember { mutableFloatStateOf(0f) }
    val scrolling = state.isScrollInProgress
    LaunchedEffect(scrolling, dragging) {
        if (scrolling || dragging) show = true else { delay(600); show = false }
    }
    val alphaState = animateFloatAsState(if (show) 1f else 0f, label = "sb")
    // Lidos por derivedStateOf: a alça não é recomposta a cada quadro da rolagem nem do esmaecer.
    val visible by remember(alphaState) { derivedStateOf { alphaState.value >= 0.01f } }
    val opaque by remember(alphaState) { derivedStateOf { alphaState.value > 0.35f } }
    // smooth = lista de uma coluna (ou grade) com itens de alturas bem diferentes (Arquivos): usa a tabela de alturas medidas.
    val cache = remember(resetKey) { HeightCache() }
    val curCache by rememberUpdatedState(cache)
    val metrics by remember(state, smooth, cache) { derivedStateOf { scrollMetrics(state, smooth, cache) } }
    val total = metrics.total
    val maxPos = metrics.maxPos
    val maxIdx = if (smooth) 1 else maxPos.toInt().coerceAtLeast(1)
    val frac = metrics.frac
    val handleH = 52.dp
    val thumbH = with(density) { handleH.roundToPx() }
    val range = (trackH - thumbH).coerceAtLeast(1)
    val curFrac by rememberUpdatedState(frac)
    val curRange by rememberUpdatedState(range)
    val curMax by rememberUpdatedState(maxPos)
    val curTotal by rememberUpdatedState(total)
    // Sem nada para rolar (lista curta, ou tudo cabendo na tela) não há alça, nem área de toque.
    if (total <= 1 || !metrics.scrollable || (!visible && !show)) return

    val shown = if (dragging) dragFrac else frac
    val y = (shown * range).toInt()
    // A caixa externa ocupa a área toda (sem capturar toques) para o balão poder ser largo.
    Box(
        Modifier.align(Alignment.TopEnd).padding(top = topPad, bottom = bottomPad).fillMaxSize()
            .graphicsLayer { this.alpha = alphaState.value }
            .onSizeChanged { trackH = it.height },
    ) {
        if (dragging) {
            info((shown * maxIdx).toInt())?.let { si ->
                val bubbleH = with(density) { 76.dp.roundToPx() }
                val gap = with(density) { 56.dp.roundToPx() }
                Row(
                    Modifier.align(Alignment.TopEnd)
                        .offset { IntOffset(-gap, (y + thumbH / 2 - bubbleH / 2).coerceAtLeast(0)) }
                        .height(76.dp)
                        // Com fundo disponível (Galeria): o mesmo liquid glass da barra de vídeo; senão, a cor de destaque suave.
                        .then(if (backdrop != null) Modifier.videoGlass(backdrop, RoundedCornerShape(38.dp)) else Modifier.clip(RoundedCornerShape(38.dp)).background(cs.primaryContainer))
                        .padding(start = 10.dp, end = 26.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val cover = si.cover
                    if (cover != null && vault != null) {
                        Thumb(cover, vault, Modifier.size(56.dp).clip(CircleShape))
                        Spacer(Modifier.width(14.dp))
                    } else Spacer(Modifier.width(16.dp))
                    Column {
                        val bubbleText = if (backdrop != null) Color.White else cs.onPrimaryContainer
                        Text(si.title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = bubbleText, maxLines = 1)
                        Text(si.subtitle, fontSize = 15.sp, color = bubbleText.copy(alpha = 0.8f), maxLines = 1)
                    }
                }
            }
        }
        // Área de toque: do tamanho da aba (48 dp) e só ativa com a alça visível, para não roubar o toque/segurar dos itens ao lado da borda.
        // Só toques que viram arrasto vertical aqui dentro são consumidos.
        val touchable = opaque || dragging
        Box(
            Modifier.align(Alignment.TopEnd).offset { IntOffset(0, y) }.width(40.dp).height(handleH)
                .then(if (!touchable) Modifier else Modifier.pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { dragging = true; dragFrac = curFrac },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                    ) { change, drag ->
                        change.consume()
                        dragFrac = (dragFrac + drag / curRange).coerceIn(0f, 1f)
                        if (smooth) {
                            // Mesma tabela de alturas usada para posicionar a alça: o destino é sempre o mesmo para a mesma posição.
                            val (idx, off) = curCache.locate(dragFrac * curMax, curTotal)
                            scope.launch { state.scrollToItem(idx, off) }
                        } else {
                            val idx = (dragFrac * curMax).toInt().coerceIn(0, (curTotal - 1).coerceAtLeast(0))
                            scope.launch { state.scrollToItem(idx, 0) }
                        }
                    }
                }),
            contentAlignment = Alignment.CenterEnd,
        ) {
            // Aba presa no canto direito: metade de uma pílula, com os dois triângulos.
            val mark = if (dragging) cs.onPrimary else cs.onSurface
            val tabShape = RoundedCornerShape(topStartPercent = 50, topEndPercent = 0, bottomEndPercent = 0, bottomStartPercent = 50)
            androidx.compose.foundation.Canvas(
                Modifier.width(32.dp).fillMaxHeight().clip(tabShape)
                    // Base translúcida para os triângulos continuarem legíveis por cima das fotos.
                    .background(if (dragging) cs.primary else cs.background.copy(alpha = 0.55f))
                    .glassCard(tabShape),
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val w = 4.5.dp.toPx()
                val h = 5.dp.toPx()
                val gap = 2.dp.toPx()
                for (dir in listOf(-1f, 1f)) drawPath(
                    androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx - w, cy + dir * gap)
                        lineTo(cx + w, cy + dir * gap)
                        lineTo(cx, cy + dir * (gap + h))
                        close()
                    },
                    mark,
                )
            }
        }
    }
}

// ======================================================================
// Raiz
// ======================================================================

/** Mostra o texto da última falha fatal (se houve) com botão de copiar. */
@Composable
private fun CrashReportDialog(app: VaultApp) {
    val file = remember { java.io.File(app.filesDir, "last_crash.txt") }
    var text by remember { mutableStateOf(runCatching { if (file.exists()) file.readText() else null }.getOrNull()) }
    val clip = androidx.compose.ui.platform.LocalClipboardManager.current
    val ctx = LocalContext.current
    val t = text ?: return
    GlassAlertDialog(
        onDismissRequest = { runCatching { file.delete() }; text = null },
        title = { Text(tr(R.string.the_app_closed_unexpectedly)) },
        text = {
            Column {
                Text(tr(R.string.copy_this_text_and_send_it), fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text(t, fontSize = 10.sp, lineHeight = 12.sp, modifier = Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState()))
            }
        },
        confirmButton = {
            TextButton(onClick = { clip.setText(androidx.compose.ui.text.AnnotatedString(t)); Toast.makeText(ctx, tr(R.string.copied), Toast.LENGTH_SHORT).show() }) { Text(tr(R.string.copy)) }
        },
        dismissButton = { TextButton(onClick = { runCatching { file.delete() }; text = null }) { Text(tr(R.string.close)) } },
    )
}

@Composable
fun VaultRoot(app: VaultApp) {
    val mode = app.prefs.theme
    val amoled = app.prefs.amoled
    var accent by remember { mutableIntStateOf(app.prefs.accent) }
    val sysDark = androidx.compose.foundation.isSystemInDarkTheme()
    val dark = when (mode) { 1 -> true; 2 -> false; else -> sysDark }
    val fontMode = app.prefs.fontMode
    val fontRev = app.prefs.fontRev
    val fontFamily = remember(fontMode, fontRev) { loadFontFamily(app, fontMode) }
    val lite by rememberLiteMode(app.prefs.liteMode)
    CompositionLocalProvider(LocalLite provides lite) {
    VaultTheme(dark, accent, fontFamily, amoled) {
        val auth by app.td.auth.collectAsState()
        var showCreds by remember { mutableStateOf(false) }
        var onboarded by remember { mutableStateOf(app.prefs.onboarded) }
        // Quem já está logado (atualização do app) não vê a apresentação.
        LaunchedEffect(auth) { if (auth == AuthState.Ready && !onboarded) { app.prefs.onboarded = true; onboarded = true } }
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxSize()) {
            if (!onboarded && (auth == AuthState.WaitPhone || auth == AuthState.NeedCredentials)) {
                OnboardingScreen { app.prefs.onboarded = true; onboarded = true }
            } else when (val a = auth) {
                AuthState.Init -> Unit // sem aviso no meio da tela enquanto conecta
                AuthState.NeedCredentials -> CredentialsScreen(app.td)
                AuthState.WaitPhone -> if (showCreds) {
                    CredentialsScreen(app.td, onBack = { showCreds = false }, onDone = { showCreds = false })
                } else {
                    PhoneScreen(app.td) { showCreds = true }
                }
                AuthState.WaitCode -> CodeScreen(app.td)
                is AuthState.WaitPassword -> PasswordScreen(app.td, a.hint)
                AuthState.Ready -> MainShell(app, dark, accent, { accent = it; app.prefs.accent = it }) {
                    app.prefs.theme = if (dark) 2 else 1
                }
                is AuthState.Unsupported -> UnsupportedScreen(a.what) { app.td.start() }
            }
            if (app.lock.locked) LockOverlay(app.lock, app.prefs)
            CrashReportDialog(app)
            if (auth == AuthState.Ready && !app.lock.locked) UpdatePrompt(app.prefs)
            }
        }
    }
    }
}

/** Fonte escolhida: 0 = sistema, 1 = serifada, 2 = monoespaçada, 3 = arquivo .ttf/.otf importado. */
private fun loadFontFamily(app: VaultApp, mode: Int): FontFamily? = when (mode) {
    1 -> FontFamily.Serif
    2 -> FontFamily.Monospace
    3 -> runCatching {
        val f = File(app.filesDir, "fonts/custom.ttf")
        if (!f.exists()) null
        else android.graphics.Typeface.Builder(f).build()?.let { FontFamily(it) }
    }.getOrNull()
    else -> null
}

// ======================================================================
// Shell com barra de vidro flutuante
// ======================================================================

@Composable
fun MainShell(app: VaultApp, dark: Boolean, accent: Int, onAccent: (Int) -> Unit, onToggleTheme: () -> Unit) {
    val vault = app.vault
    val hz = rememberHazeState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val ready by vault.ready.collectAsState()
    val error by vault.error.collectAsState()
    val chrome = remember { ChromeState() }
    var showDownloads by remember { mutableStateOf(false) }
    LaunchedEffect(tab) { chrome.visible = true }
    // Puxar para atualizar: recarrega a lista do cofre e procura arquivos novos nas pastas sincronizadas.
    val refresh: () -> Unit = { vault.reload(); app.sync.scanNow() }
    LaunchedEffect(ready) { if (ready) app.sync.scanNow() }

    val notif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) notif.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    // Necessário para ler a localização (GPS) das fotos escolhidas no seletor, que por padrão a remove.
    val mediaLoc = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 29) mediaLoc.launch(arrayOf(
            "android.permission.ACCESS_MEDIA_LOCATION",
            *(if (Build.VERSION.SDK_INT >= 33) arrayOf("android.permission.READ_MEDIA_IMAGES", "android.permission.READ_MEDIA_VIDEO") else arrayOf("android.permission.READ_EXTERNAL_STORAGE")),
        ))
    }

    val backdrop = rememberLayerBackdrop()
    val glass = remember { GlassStyle() }
    val meName by vault.meName.collectAsState()
    val meAvatar by vault.meAvatar.collectAsState()
    val tabs = remember(meName, meAvatar) {
        listOf(
            BarTab(Ic.Image, tr(R.string.gallery)), BarTab(Ic.Folder, tr(R.string.files)),
            BarTab(Ic.Search, tr(R.string.search)),
            BarTab(Ic.Person, tr(R.string.you), custom = { _ -> Box(Modifier.offset(y = 3.dp)) { UserAvatar(meName, 25.dp, 11.sp, photo = meAvatar, ring = false, whiteRing = false) } }),
        )
    }
    val lite = LocalLite.current
    val cs = MaterialTheme.colorScheme

    // Saiu da Galeria: fecha e limpa a pesquisa.
    LaunchedEffect(tab) {
        if (tab != 0) { chrome.searchOpen = false; chrome.query = "" }
        if (tab != 1) chrome.filesQuery = ""
    }
    // Voltar (gesto) em qualquer aba que não seja a Galeria leva para a Galeria.
    BackHandler(enabled = tab != 0) { tab = 0 }
    val closeSearch = { chrome.searchOpen = false; chrome.query = "" }
    BackHandler(enabled = chrome.searchOpen) { closeSearch() }

    Box(Modifier.fillMaxSize()) {
        // Tudo que fica aqui dentro é o "fundo" que o liquid glass refrata (no modo leve nada é gravado).
        Box(
            Modifier.fillMaxSize()
                .then(if (lite) Modifier else Modifier.layerBackdrop(backdrop))
                .background(MaterialTheme.colorScheme.background),
        ) {
            if (!ready) {
                if (error != null) {
                    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tr(R.string.couldn_t_open_the_vault), fontSize = 20.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(error ?: "", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { vault.retry() }) { Text(tr(R.string.try_again)) }
                    }
                }
            } else {
                when (tab) {
                    0 -> GalleryScreen(vault, hz, chrome, app.prefs, refresh)
                    2 -> SearchHub(vault, hz, chrome, app.prefs, refresh) { tab = 0 }
                    1 -> CompositionLocalProvider(LocalCanTag provides false) { FilesScreen(vault, hz, chrome, app.prefs, refresh) }
                    else -> MenuScreen(app, dark, accent, onAccent, hz, onToggleTheme, refresh, chrome, chrome.menuHome)
                }
            }
        }
        if (ready && !chrome.immersive) {
            // Ao rolar para baixo a barra encolhe: sobra só a aba atual (bolinha) à esquerda e o botão de upload à direita.
            // Rolar para cima, tocar na bolinha ou abrir outra tela expande de novo.
            val hasSel by remember { derivedStateOf { SelSlot.content != null } }
            val expanded = chrome.visible || chrome.searchOpen || chrome.selectionDownload != null || hasSel
            // Envio ou download ativo: o botão de transferência (com o anel de progresso) ocupa o lugar do botão Você.
            // (derivedStateOf: só recompõe quando passa a ter/deixa de ter transferência, não a cada avanço do progresso.)
            val trList by vault.transfers.collectAsState()
            val transferBusy by remember { derivedStateOf { trList.any { it.state == TState.Active || it.state == TState.Preparing } } }
            // Encolhida, a barra chega mais perto das bordas (como no MeeTube): menos margem dos lados e de baixo.
            val edgeH by animateDpAsState(if (expanded) glass.edgeSpacing else 10.dp, tween(180), label = "edgeH")
            val edgeB by animateDpAsState(if (expanded) BarBottomGap else 6.dp, tween(180), label = "edgeB")
            val widthFrac by animateFloatAsState(if (expanded) glass.size.coerceIn(0.7f, 1f) else 1f, tween(180), label = "barW")
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = edgeH)
                    .padding(bottom = edgeB)
                    .fillMaxWidth(widthFrac),
                verticalAlignment = if (hasSel) Alignment.Bottom else Alignment.CenterVertically,
            ) {
                // Minimizar/restaurar é só uma troca com fade (sem bolha, sem escala, sem mola): a barra completa e a aba
                // atual em círculo se cruzam com transparência, e cada uma mantém o próprio tamanho.
                val show by animateFloatAsState(if (expanded) 1f else 0f, tween(180), label = "navfade")
                BoxWithConstraints(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    val bubble = 52.dp
                    val boxH by animateDpAsState(if (expanded) bubble + 12.dp else bubble, tween(180), label = "navh")
                    if (hasSel) CompositionLocalProvider(LocalSelGlass provides (backdrop to glass)) { SelSlotContent() }
                    else Box(Modifier.fillMaxWidth().height(boxH), contentAlignment = Alignment.CenterStart) {
                        if (show > 0.01f) {
                            LiquidBottomBar(
                                selectedTab = { tab },
                                onTabSelected = { tab = it },
                                onTabReselected = { i ->
                                    // Toque em "Galeria" estando nela: volta ao topo de uma vez.
                                    if (i == 0) { chrome.visible = true; chrome.scrollTop++ }
                                    // Toque em "Arquivos" estando nela: sai de qualquer pasta e volta ao início.
                                    if (i == 1) { chrome.visible = true; chrome.filesHome++ }
                                    // Toque em "Buscar" estando nela (ex.: dentro de uma sub-aba): volta à tela inicial de Buscar.
                                    if (i == 2) { chrome.visible = true; chrome.searchHome++ }
                                    // Toque em "Você" estando nela: sai da subtela (ex.: Aparência) e volta ao menu principal.
                                    if (i == 3) { chrome.visible = true; chrome.menuHome++ }
                                },
                                backdrop = backdrop,
                                tabs = tabs,
                                style = glass,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer { alpha = show },
                            )
                        }
                        if (show < 0.99f) {
                            // Em "Você" a bolinha da esquerda é o botão Galeria (o botão Você fica na direita).
                            val t = tabs[(if (tab == 3) 0 else tab).coerceIn(0, tabs.lastIndex)]
                            Box(Modifier.graphicsLayer { alpha = 1f - show }) {
                                LiquidGlassIconButton(
                                    // Tocar na bolinha: expande a barra e já sobe tudo para o topo (Galeria/Arquivos/Buscar);
                                    // em "Você" ela leva para a Galeria.
                                    onClick = {
                                        chrome.visible = true
                                        when (tab) { 0 -> chrome.scrollTop++; 1 -> chrome.filesHome++; 2 -> chrome.searchHome++; 3 -> tab = 0 }
                                    },
                                    backdrop = backdrop, style = glass, active = false, size = bubble,
                                ) {
                                    val custom = t.custom
                                    if (custom != null) Box(Modifier.offset(y = (-2).dp)) { custom(cs.onSurface) }
                                    else Icon(t.icon, t.label, tint = cs.onSurface, modifier = Modifier.size(27.dp))
                                }
                            }
                        }
                    }
                }
                // Barra encolhida em "Buscar" ou "Você": o botão Você fica no lado direito, a não ser que haja
                // transferência ativa (aí o botão de transferência, desenhado logo abaixo, toma o lugar dele).
                androidx.compose.animation.AnimatedVisibility(
                    !expanded && !hasSel && (tab == 2 || tab == 3) && !transferBusy,
                    enter = fadeIn(tween(180)) + androidx.compose.animation.expandHorizontally(tween(220), expandFrom = Alignment.End),
                    exit = fadeOut(tween(120)) + androidx.compose.animation.shrinkHorizontally(tween(220), shrinkTowards = Alignment.End),
                ) {
                    Box(Modifier.padding(start = 6.dp).size(52.dp), contentAlignment = Alignment.Center) {
                        LiquidGlassIconButton(
                            // Em "Buscar" leva para "Você"; já em "Você", expande a barra e volta ao menu principal.
                            onClick = { if (tab == 3) { chrome.visible = true; chrome.menuHome++ } else tab = 3 },
                            backdrop = backdrop, style = glass, active = false, size = 52.dp,
                        ) {
                            val you = tabs[3]
                            val custom = you.custom
                            if (custom != null) Box(Modifier.offset(y = (-2).dp)) { custom(cs.onSurface) }
                            else Icon(you.icon, you.label, tint = cs.onSurface, modifier = Modifier.size(27.dp))
                        }
                    }
                }
                if (!(hasSel && SelSlot.ownFab)) Box(if (hasSel) Modifier.height(64.dp) else Modifier, contentAlignment = Alignment.Center) {
                    UploadFab(chrome, vault, backdrop, glass, compact = !expanded) { showDownloads = true }
                }
            }
        }
        // Barra de progresso no topo enquanto o cofre carrega de 100 em 100.
        val loadingNow by vault.loading.collectAsState()
        val loaded by vault.loadedCount.collectAsState()
        val frac by vault.loadFraction.collectAsState()
        // Mini menus em liquid glass, por cima da grade e da barra.
        GlassSheetHost(backdrop, glass)
        GlassDialogHost(backdrop, glass)
        GlassMenuHost(backdrop, glass)
        if (ready && loadingNow && !chrome.immersive) {
            Column(Modifier.align(Alignment.TopStart).fillMaxWidth().statusBarsPadding()) {
                val f = frac
                if (f != null) LinearProgressIndicator(progress = { f }, modifier = Modifier.fillMaxWidth().height(3.dp))
                else LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(3.dp))
                if (loaded > 0) Text(tr(R.string.x_items_loaded, loaded), fontSize = 11.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 16.dp, top = 2.dp))
            }
        }
        if (showDownloads) DownloadManagerDialog(vault) { showDownloads = false }
    }
}

private val BarBottomGap = 12.dp


/** Progresso do download que está sendo feito agora (o mais antigo dos ativos): enche e zera a cada arquivo. */
private fun currentProgress(downs: List<Transfer>): Float =
    downs.filter { it.state == TState.Active }.minByOrNull { it.id }?.progress?.coerceIn(0f, 1f) ?: 0f

/** Anel que acompanha a borda do botão e vai se preenchendo com a cor de destaque conforme o progresso. */
@Composable
private fun ProgressRing(progress: Float, size: androidx.compose.ui.unit.Dp, color: Color, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
    Canvas(modifier.size(size)) {
        val sw = 3.5.dp.toPx()
        val inset = sw / 2
        val d = Size(this.size.width - sw, this.size.height - sw)
        drawArc(track, 0f, 360f, false, Offset(inset, inset), d, style = Stroke(sw))
        drawArc(color, -90f, 360f * progress.coerceIn(0f, 1f), false, Offset(inset, inset), d, style = Stroke(sw, cap = StrokeCap.Round))
    }
}

/** Botão de downloads dentro do visualizador (o do topo da tela fica atrás dele): anel de progresso enquanto baixa. */
@Composable
private fun ViewerDownloadsButton(vault: Vault, onOpen: () -> Unit) {
    val list by vault.transfers.collectAsState()
    val downs = list
    val active = downs.filter { it.state == TState.Active || it.state == TState.Preparing }
    val upActive = active.any { it.up }
    val ringColor = if (upActive && active.all { it.up }) TransferGreen else MaterialTheme.colorScheme.primary
    val iconTint = if (active.isEmpty()) Color.White else if (upActive && active.all { it.up }) TransferGreen else MaterialTheme.colorScheme.primary
    var linger by remember { mutableStateOf(false) }
    LaunchedEffect(active.isNotEmpty()) {
        if (active.isNotEmpty()) linger = true else { delay(8000); linger = false }
    }
    if (downs.isEmpty() || (active.isEmpty() && !linger)) return
    val progress = if (active.isEmpty()) 1f else currentProgress(downs)
    val anim by animateFloatAsState(progress, label = "vdlring")
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        IconButton(onClick = onOpen) { Icon(Ic.Download, tr(R.string.download_manager), tint = iconTint) }
        if (active.isNotEmpty()) ProgressRing(anim, 44.dp, ringColor)
        if (active.size > 1) {
            Text(
                "${active.size}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.align(Alignment.TopEnd).clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(horizontal = 5.dp, vertical = 1.dp),
            )
        }
    }
}

/** Tela cheia com tudo que está baixando / já baixado (miniatura, progresso, onde foi salvo, tentar de novo). */
@Composable
private fun DownloadManagerDialog(vault: Vault, onClose: () -> Unit) {
    val list by vault.transfers.collectAsState()
    val downs = list.filter { !it.up }.reversed()
    val cs = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(cs.background).statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
                Text(tr(R.string.download_manager), fontSize = 22.sp, modifier = Modifier.weight(1f))
            }
            TransfersPage(vault)
        }
    }
}

@Composable
private fun UploadFab(chrome: ChromeState, vault: Vault, backdrop: Backdrop, glass: GlassStyle, compact: Boolean = false, onOpenTransfers: () -> Unit) {
    val ctx = LocalContext.current
    // Barra encolhida (rolando): o botão também diminui, como no MeeTube/Twitter.
    val btn by animateDpAsState(if (compact) 52.dp else 64.dp, spring(0.8f, 380f), label = "fabsize")
    val boxPad by animateDpAsState(if (compact) 6.dp else 12.dp, spring(0.8f, 380f), label = "fabpad")
    val box = btn + boxPad
    val ringSize = btn + 6.dp
    val ic = btn * 0.56f
    val plus = btn * 0.23f
    // guarda o último destino para a animação de saída ainda ter o que mostrar
    val last = remember { arrayOfNulls<UploadSpec>(1) }
    chrome.upload?.let { last[0] = it }
    val spec = last[0]
    // Progresso de envio e de download fica todo aqui, no botão.
    val tlist by vault.transfers.collectAsState()
    val totals by vault.transferTotals.collectAsState()
    val upActive = remember(tlist) { tlist.filter { it.up && (it.state == TState.Active || it.state == TState.Preparing) } }
    val dlActive = remember(tlist) { tlist.filter { !it.up && (it.state == TState.Active || it.state == TState.Preparing) } }
    var upBase by remember { mutableIntStateOf(0) }
    LaunchedEffect(upActive.isNotEmpty()) { if (upActive.isNotEmpty()) upBase = vault.transferTotals.value.upDone }
    val uploading = upActive.isNotEmpty()
    val dlRaw = !uploading && dlActive.isNotEmpty()
    // Download que acaba em menos de ~0,8 s (ex.: arquivo que o player já baixou) não pisca a animação de "baixando".
    val downloading by produceState(false, dlRaw) {
        if (dlRaw) { kotlinx.coroutines.delay(800); value = true } else value = false
    }
    val busy = uploading || downloading
    val selDl = chrome.selectionDownload
    // O destino é salvo no estado da Activity: se o Android matar o app enquanto o seletor está aberto
    // (comum em aparelho fraco), o resultado ainda cai na pasta certa ao voltar.
    var pendFolder by rememberSaveable { mutableStateOf("") }
    var pendAsFile by rememberSaveable { mutableStateOf(false) }

    fun handle(uris: List<Uri>) {
        if (uris.isEmpty()) return
        uris.forEach { u -> runCatching { ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) } }
        runCatching { vault.upload(uris, pendFolder, pendAsFile) }
            .onSuccess { Toast.makeText(ctx, tr(R.string.uploading_x_file_s, uris.size), Toast.LENGTH_SHORT).show() }
            .onFailure { Toast.makeText(ctx, it.message ?: tr(R.string.couldn_t_upload), Toast.LENGTH_LONG).show() }
    }
    // "Outro app…": ACTION_GET_CONTENT lista MiXplorer, Solid Explorer etc.
    val otherPicker = rememberLauncherForActivityResult(PickFilesContract()) { handle(it) }

    fun launchSafe(block: () -> Unit) {
        runCatching(block).onFailure {
            Toast.makeText(ctx, tr(R.string.couldn_t_open_this_option_on), Toast.LENGTH_LONG).show()
        }
    }

    androidx.compose.animation.AnimatedVisibility(
        selDl != null || (chrome.upload != null && chrome.uploadVisible && spec != null) || busy,
        enter = fadeIn(tween(180)) + androidx.compose.animation.expandHorizontally(tween(220), expandFrom = Alignment.End),
        exit = fadeOut(tween(120)) + androidx.compose.animation.shrinkHorizontally(tween(220), shrinkTowards = Alignment.End),
    ) {
        val cs = MaterialTheme.colorScheme
        val batchDone = (totals.upDone - upBase).coerceAtLeast(0)
        val batchTotal = batchDone + upActive.size
        val upProgress = if (batchTotal == 0) 0f else ((batchDone + upActive.sumOf { it.progress.toDouble() }.toFloat()) / batchTotal).coerceIn(0f, 1f)
        val progress = if (uploading) upProgress else if (downloading) currentProgress(dlActive) else 0f
        val anim by animateFloatAsState(progress, tween(300), label = "fabring")
        // Tudo dentro de uma caixa quadrada: o anel e o botão compartilham o mesmo centro.
        Box(Modifier.padding(start = if (compact) 0.dp else 6.dp).size(box), contentAlignment = Alignment.Center) {
            if (busy) FabProgressRing(anim, if (uploading) TransferGreen else cs.primary, Modifier.size(ringSize))
            LiquidGlassIconButton(
                onClick = {
                    if (selDl != null) selDl()
                    else if (busy || spec == null || chrome.upload == null) onOpenTransfers()
                    else {
                        pendFolder = spec.folder; pendAsFile = spec.asFile
                        // Mesmo fluxo da Galeria (Arquivos e Galeria): abre direto o seletor de arquivos.
                        launchSafe { otherPicker.launch(spec.mimes.ifEmpty { listOf("*/*") }) }
                    }
                },
                backdrop = backdrop, style = glass, active = false, size = btn,
            ) {
                when {
                    selDl != null -> Icon(Ic.Download, tr(R.string.download_selected), tint = cs.onSurface, modifier = Modifier.size(ic * 0.94f))
                    uploading -> CloudArrow(up = true, tint = cs.onSurface, arrow = TransferGreen)
                    downloading -> CloudArrow(up = false, tint = cs.onSurface, arrow = cs.primary)
                    else -> Box(contentAlignment = Alignment.Center) {
                        Icon(Ic.Cloud, tr(R.string.load), tint = cs.onSurface, modifier = Modifier.size(ic))
                        Icon(Ic.Add, null, tint = cs.background, modifier = Modifier.size(plus).offset(y = 2.dp))
                    }
                }
            }
            val selBadge = selDl != null && chrome.selectionCount > 0
            val badge = when {
                selBadge -> "${chrome.selectionCount}"
                uploading && batchTotal > 1 -> "$batchDone/$batchTotal"
                downloading && dlActive.size > 1 -> "${dlActive.size}"
                else -> null
            }
            if (badge != null) {
                Text(
                    badge, fontSize = if (compact) 9.sp else 11.sp, maxLines = 1, softWrap = false,
                    color = if (selBadge) cs.background else Color.White,
                    // Largura livre: antes o texto "1586/1635" quebrava em 2 linhas dentro da caixa do botão e virava um círculo gigante.
                    // Centralizado no topo, acima da nuvem (antes ficava colado à direita, torto e por cima do ícone).
                    modifier = Modifier.align(Alignment.TopCenter).offset(y = (-4).dp)
                        .wrapContentWidth(Alignment.CenterHorizontally, unbounded = true)
                        .clip(RoundedCornerShape(50)).background(if (selBadge) cs.onSurface else if (uploading) TransferGreen else cs.primary)
                        .padding(horizontal = if (compact) 4.dp else 6.dp, vertical = 1.dp),
                )
            }
        }
    }
}

/** Verde = envio (upload) em andamento; vermelho = download em andamento. */
internal val TransferGreen = Color(0xFF34C759)

/** Nuvem com uma seta por dentro (para cima e verde = enviando; para baixo e vermelha = baixando), balançando devagar. */
@Composable
private fun CloudArrow(up: Boolean, tint: Color, arrow: Color, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "cloudarrow")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(850, easing = LinearEasing), RepeatMode.Reverse), label = "bob")
    Box(modifier.size(38.dp), contentAlignment = Alignment.Center) {
        Icon(Ic.Cloud, null, tint = tint, modifier = Modifier.fillMaxSize())
        Canvas(Modifier.size(14.dp).offset(y = 1.dp)) {
            val w = size.width
            val h = size.height
            val sw = 2.8.dp.toPx()
            val dy = (t - 0.5f) * 2.5.dp.toPx() * (if (up) -1f else 1f)
            val x = w / 2f
            val tipY = (if (up) h * 0.06f else h * 0.94f) + dy
            val tailY = (if (up) h * 0.94f else h * 0.06f) + dy
            val wingY = tipY + (if (up) 1f else -1f) * h * 0.40f
            drawLine(arrow, Offset(x, tailY), Offset(x, tipY), sw, StrokeCap.Round)
            drawLine(arrow, Offset(x, tipY), Offset(x - w * 0.40f, wingY), sw, StrokeCap.Round)
            drawLine(arrow, Offset(x, tipY), Offset(x + w * 0.40f, wingY), sw, StrokeCap.Round)
        }
    }
}

/** Anel de progresso do botão flutuante: faixa de cor que cresce com o progresso e gira em volta do botão (centralizado nele). */
@Composable
private fun FabProgressRing(progress: Float, color: Color, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    val inf = rememberInfiniteTransition(label = "fabring")
    val spin by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "fabspin")
    Canvas(modifier) {
        val sw = 2.5.dp.toPx()
        val inset = sw / 2f
        val d = Size(size.width - sw, size.height - sw)
        drawArc(track, 0f, 360f, false, Offset(inset, inset), d, style = Stroke(sw))
        val sweep = (360f * progress.coerceIn(0f, 1f)).coerceAtLeast(40f)
        drawArc(color, -90f + spin, sweep, false, Offset(inset, inset), d, style = Stroke(sw, cap = StrokeCap.Round))
    }
}

// ======================================================================
// Miniaturas
// ======================================================================

/** msgId:thumbFileId -> caminho da miniatura já resolvida (memória do processo). */
private val thumbPaths = java.util.concurrent.ConcurrentHashMap<String, String>()

@Composable
fun Thumb(item: VaultItem, vault: Vault, modifier: Modifier = Modifier, badges: Boolean = true, knownWidth: Dp? = null) {
    val ctx = LocalContext.current
    val tkey = "${item.msgId}:${item.thumbFileId}"
    // Caminho já conhecido entra de imediato (sem passar por "null" → ícone → imagem), o que fazia piscar ao voltar de uma categoria.
    val path by produceState<String?>(thumbPaths[tkey], tkey) {
        if (value == null) {
            val r = runCatching { vault.thumbPath(item) }.getOrNull()
            if (r != null) thumbPaths[tkey] = r
            value = r
        }
    }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        val p = path
        if (p != null) {
            val req = remember(p) {
                ImageRequest.Builder(ctx).data(File(p)).memoryCacheKey(p).placeholderMemoryCacheKey(p).crossfade(false).build()
            }
            AsyncImage(req, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            if (item.isMedia) Icon(Ic.Image, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(28.dp))
            else FileArt(item, vault, Modifier.fillMaxSize(0.72f))
        }
        if (badges && (item.mime == "image/gif" || item.isVideo)) {
            if (knownWidth != null) Box(Modifier.matchParentSize()) { ThumbBadge(item, knownWidth) }
            else BoxWithConstraints(Modifier.matchParentSize()) { ThumbBadge(item, maxWidth) }
        }
    }
}

/** Selo de duração (vídeo) ou "GIF" no canto da miniatura. */
@Composable
private fun BoxScope.ThumbBadge(item: VaultItem, width: Dp) {
    // Tamanho do selo acompanha a miniatura: na grade máxima (células pequenas) ele encolhe ou some o texto.
    val tiny = width < 60.dp
    val compact = width < 96.dp
    val fs = if (compact) 9.sp else 11.sp
    val pad = if (tiny) 3.dp else if (compact) 4.dp else 6.dp
    Row(
        Modifier.align(Alignment.TopStart).padding(pad).widthIn(max = width - pad * 2)
            .clip(RoundedCornerShape(if (tiny) 5.dp else 8.dp)).background(Color.Black.copy(alpha = 0.55f))
            .padding(horizontal = if (tiny) 3.dp else if (compact) 4.dp else 6.dp, vertical = if (tiny) 1.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (item.isVideo) {
            Icon(Ic.Play, null, tint = Color.White, modifier = Modifier.size(if (tiny) 9.dp else if (compact) 11.dp else 14.dp))
            if (!tiny) {
                Spacer(Modifier.width(3.dp))
                Text(fmtDuration(item.duration), color = Color.White, fontSize = fs, maxLines = 1, softWrap = false)
            }
        } else {
            Text("GIF", color = Color.White, fontSize = if (tiny) 8.sp else fs, maxLines = 1, softWrap = false)
        }
    }
}

// ======================================================================
// Galeria
// ======================================================================

/**
 * Resolve, uma por vez, as miniaturas pequenas do Telegram ao redor do que está na tela.
 * Arquivos sem miniatura própria ficam de fora, para não baixar nada grande antes da hora.
 */
@Composable
private fun PrefetchThumbs(state: LazyGridState, rows: List<GRow>, vault: Vault) {
    LaunchedEffect(state, rows) {
        androidx.compose.runtime.snapshotFlow { state.firstVisibleItemIndex }.collectLatest { first ->
            val shown = state.layoutInfo.visibleItemsInfo.size.coerceAtLeast(12)
            val ahead = (first + shown)..(first + shown * 3)
            val behind = (first - shown) until first
            for (i in ahead + behind) {
                val items = when (val r = rows.getOrNull(i)) {
                    is GCell -> listOf(r.item)
                    is GMosaic -> r.items
                    else -> emptyList()
                }
                for (m in items) {
                    if (m.thumbFileId == 0 || m.thumbFileId == m.fileId) continue
                    val key = "${m.msgId}:${m.thumbFileId}"
                    if (thumbPaths.containsKey(key)) continue
                    val path = try { vault.thumbPath(m) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) { null }
                    if (path != null) thumbPaths[key] = path
                }
            }
        }
    }
}

/** Chave do mês (ano*12 + mês) a partir do número do dia. */
private fun monthOfDay(day: Int): Int = java.time.LocalDate.ofEpochDay(day.toLong()).let { it.year * 12 + it.monthValue }

private sealed interface GRow { val key: String }
private data class GHeader(val label: String, val day: Int, val n: Int = 0) : GRow { override val key: String = "h$day-$n" }
private data class GCell(val item: VaultItem) : GRow { override val key: String = "m${item.msgId}" }
/** Linha do Mosaico: fotos lado a lado, cada uma com largura proporcional à sua forma; [denom] = soma das proporções da linha (ou o mínimo, na última). */
private data class GMosaic(val items: List<VaultItem>, val denom: Float) : GRow { override val key: String = "z${items.first().msgId}" }

/** Uma linha do Mosaico (fotos lado a lado, largura proporcional à forma), usada na Galeria e nos resultados da Buscar. */
@Composable
private fun MosaicRowView(
    r: GMosaic, vault: Vault, isSelected: (VaultItem) -> Boolean, selecting: Boolean,
    onClick: (VaultItem) -> Unit, onLong: (VaultItem) -> Unit,
) {
    Row(Modifier.fillMaxWidth().aspectRatio(r.denom), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        r.items.forEach { m ->
            SelectableCell(m, vault, isSelected(m), selecting, onClick = { onClick(m) }, onLong = { onLong(m) }, mod = Modifier.weight(m.ar).fillMaxHeight())
        }
        val rest = r.denom - r.items.sumOf { it.ar.toDouble() }.toFloat()
        if (rest > 0.01f) Spacer(Modifier.weight(rest))
    }
}

/** Agrupa as células de cada dia em linhas justificadas: cada linha soma ~[cols] "quadrados" de largura. */
private fun toMosaic(rows: List<GRow>, cols: Int): List<GRow> {
    val out = ArrayList<GRow>(rows.size)
    var cur = ArrayList<VaultItem>()
    var sum = 0f
    fun flush(last: Boolean) {
        if (cur.isEmpty()) return
        // Última linha do dia (incompleta) não estica: mantém a altura de uma linha normal.
        out.add(GMosaic(cur, if (last && sum < cols * 0.7f) cols * 0.7f else sum))
        cur = ArrayList(); sum = 0f
    }
    for (r in rows) {
        when (r) {
            is GHeader -> { flush(true); out.add(r) }
            is GCell -> {
                cur.add(r.item); sum += r.item.ar
                if (sum >= cols.toFloat() || cur.size >= cols * 2) flush(false)
            }
            is GMosaic -> {}
        }
    }
    flush(true)
    return out
}

/** Botão flutuante que aparece ao rolar a Galeria: mostra o dia que está no topo e abre a tela de meses. */
@Composable
private fun DateJumpButton(hz: HazeState, state: LazyGridState, rows: List<GRow>, extra: Int, enabled: Boolean, modifier: Modifier, backdrop: com.kyant.backdrop.Backdrop?, onClick: () -> Unit) {
    var show by remember { mutableStateOf(false) }
    val scrolling = state.isScrollInProgress
    LaunchedEffect(scrolling) { if (scrolling) show = true else { delay(2500); show = false } }
    val day by remember(state, rows, extra) {
        androidx.compose.runtime.derivedStateOf {
            val i = state.firstVisibleItemIndex - extra
            if (i < 0) null else when (val r = rows.getOrNull(i)) {
                is GHeader -> r.day
                is GCell -> dayKey(r.item.date)
                is GMosaic -> dayKey(r.items.first().date)
                null -> null
            }
        }
    }
    val d = day
    var last by remember { mutableStateOf("") }
    if (d != null) last = dayLabel(d)
    val cs = MaterialTheme.colorScheme
    AnimatedVisibility(enabled && show && d != null, modifier, enter = fadeIn(), exit = fadeOut()) {
        Row(
            Modifier.height(44.dp).videoGlass(backdrop, Pill)
                .clickable(onClick = onClick).padding(start = 18.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(last, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
            Spacer(Modifier.width(8.dp))
            androidx.compose.foundation.Canvas(Modifier.size(14.dp)) {
                val stroke = 2.dp.toPx()
                val mid = Offset(size.width / 2f, size.height * 0.68f)
                drawLine(Color.White, Offset(size.width * 0.15f, size.height * 0.35f), mid, stroke, androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(Color.White, mid, Offset(size.width * 0.85f, size.height * 0.35f), stroke, androidx.compose.ui.graphics.StrokeCap.Round)
            }
        }
    }
}

/** "Hoje", "Ontem", o dia da semana (últimos 7 dias) ou a data. */
private fun dayLabel(day: Int): String {
    val diff = dayKey((System.currentTimeMillis() / 1000L).toInt()) - day
    val date = java.time.LocalDate.ofEpochDay(day.toLong())
    return when {
        diff == 0 -> tr(R.string.today)
        diff == 1 -> tr(R.string.yesterday)
        diff in 2..6 -> date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE", java.util.Locale.getDefault()))
        else -> date.format(java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM))
    }
}

/** Tela de meses: por ano, um cartão por mês com mosaico 2×2. Tocar leva a Galeria até o mês. */
@Composable
private fun MonthsScreen(media: List<VaultItem>, vault: Vault, onClose: () -> Unit, onPick: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val years by produceState(emptyList<Pair<Int, List<Pair<Int, List<VaultItem>>>>>(), media) {
        value = withContext(Dispatchers.Default) {
            media.groupBy { monthOfDay(dayKey(it.date)) }.toList().sortedByDescending { it.first }.groupBy { (it.first - 1) / 12 }.toList()
        }
    }
    val now = remember { monthOfDay(dayKey((System.currentTimeMillis() / 1000L).toInt())) }
    fun count(n: Int) = if (n == 1) tr(R.string.s_1_item) else "$n " + tr(R.string.items)
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(cs.background).padding(top = top)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(cs.surfaceContainerHigh).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
                    Icon(Ic.Close, tr(R.string.close), tint = cs.onSurface)
                }
                Spacer(Modifier.width(16.dp))
                Text(tr(R.string.months), fontSize = 22.sp, color = cs.onSurface)
            }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottom + 24.dp)) {
                years.forEach { (year, months) ->
                    item(key = "y$year") {
                        Row(Modifier.padding(start = 4.dp, top = 12.dp, bottom = 14.dp)) {
                            Text("$year", fontSize = 24.sp, color = cs.onSurface, modifier = Modifier.alignByBaseline())
                            Spacer(Modifier.width(10.dp))
                            Text(count(months.sumOf { it.second.size }), fontSize = 14.sp, color = cs.onSurfaceVariant, modifier = Modifier.alignByBaseline())
                        }
                    }
                    items(months.chunked(2), key = { "m" + it.first().first }) { pair ->
                        Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            pair.forEach { (month, list) ->
                                Column(Modifier.weight(1f).clickable { onPick(month) }) {
                                    Column(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(26.dp)).background(cs.surfaceContainer), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        for (r in 0..1) Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            for (c in 0..1) {
                                                val x = list.getOrNull(r * 2 + c)
                                                if (x != null) Thumb(x, vault, Modifier.weight(1f).fillMaxHeight(), badges = false)
                                                else Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                    Text(
                                        java.time.Month.of((month - 1) % 12 + 1).getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.getDefault()),
                                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface, modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                                    )
                                    Text(
                                        (if (month == now) tr(R.string.this_month) + " · " else "") + count(list.size),
                                        fontSize = 13.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp),
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Cabeçalho de dia com o botão "selecionar tudo". O círculo fica na mesma coluna dos círculos das fotos
 * (centro a 18 dp da borda). Toque seleciona o dia; segurar seleciona o mês.
 */
@Composable
private fun DayHeader(label: String, selecting: Boolean, checked: Boolean, onToggle: () -> Unit, onMonth: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth()
            .combinedClickable(onClick = { if (selecting) onToggle() }, onLongClick = onMonth)
            .padding(start = 16.dp, end = 1.dp, top = 14.dp, bottom = 6.dp)
            // Altura fixa (a do círculo de seleção): o cabeçalho não cresce ao selecionar e a grade não pula.
            .heightIn(min = 34.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 18.sp, modifier = Modifier.weight(1f))
        if (selecting) Box(Modifier.size(34.dp).clip(CircleShape).clickable(onClick = onToggle), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(24.dp).then(if (checked) Modifier.clip(CircleShape).background(cs.primary).glassRim(CircleShape) else Modifier.glassCard(CircleShape)),
                contentAlignment = Alignment.Center,
            ) { if (checked) Icon(Ic.Check, null, tint = cs.onPrimary, modifier = Modifier.size(16.dp)) }
        }
    }
}

private data class GCat(val id: String, val label: String, val items: List<VaultItem>, val sub: String = "")

private fun storySub(total: Int, shown: Int): String = when {
    total > shown -> tr(R.string.x_recent_from_x_items, shown, total)
    total == 1 -> tr(R.string.s_1_item)
    else -> "$total " + tr(R.string.items)
}

private fun storyCard(id: String, label: String, items: List<VaultItem>) =
    items.take(STORY_MAX).let { GCat(id, label, it, storySub(items.size, it.size)) }

/** Cartões do topo da Galeria, na ordem e com os tipos escolhidos em Aparência → Cartões de história. */
private fun buildStoryCards(types: List<StoryType>, all: List<VaultItem>, places: List<Place>, createdAlbums: Set<String>): List<GCat> {
    val newest = compareByDescending<VaultItem> { it.sentAt }.thenByDescending { it.msgId }
    val media = all.filter { it.showInGallery && it.folder.isEmpty() }
    val byOrigin = media.filter { it.origin.isNotBlank() }.groupBy { it.origin.trim().lowercase() }.values
        .map { it.sortedWith(newest) }.sortedByDescending { it.first().sentAt }
    fun album(g: List<VaultItem>) = isUserAlbum(g.first().origin, g, createdAlbums)
    fun single(id: String, label: String, items: List<VaultItem>) =
        if (items.isEmpty()) emptyList() else listOf(storyCard(id, label, items))
    // Um único cartão de Favoritos.
    val favorites = if (StoryType.Favorites !in types) emptyList() else single("fav", tr(R.string.favorites), media.filter { it.fav }.sortedWith(newest))
    val placeCards = if (StoryType.Places !in types) emptyList() else places.take(STORY_CARDS).map { storyCard("p:" + it.name, it.name, it.items.sortedWith(newest)) }

    // Vagas que sobram: álbuns e pastas com atividade mais recente. Quem ficou mais parado sai.
    var free = STORY_CARDS - favorites.size - minOf(1, placeCards.size)
    val albumCards = ArrayList<GCat>()
    val folderCards = ArrayList<GCat>()
    for (g in byOrigin) { // já vem do mais recente para o mais antigo
        if (free <= 0) break
        val name = g.first().origin.trim()
        // Álbum e pasta são separados: álbum desligado não volta como cartão de pasta.
        val userAlbum = album(g)
        if (userAlbum && StoryType.Albums in types) albumCards.add(storyCard("a:$name", name, g))
        else if (!userAlbum && StoryType.Folders in types) folderCards.add(storyCard("o:" + name.lowercase(), name, g))
        else continue
        free--
    }
    val shownPlaces = placeCards.take(minOf(1, placeCards.size) + maxOf(0, free))

    return types.flatMap { type ->
        when (type) {
            StoryType.Albums -> albumCards
            StoryType.Places -> shownPlaces
            StoryType.Favorites -> favorites
            StoryType.Folders -> folderCards
        }
    }.take(STORY_CARDS)
}

private const val STORY_CARDS = 6

private var galleryLastCats: List<GCat> = emptyList()

private class MonthGroup(val start: Int, val label: String, val count: Int, val cover: VaultItem?)

/** Agrupa as linhas da galeria por mês (para o balão da alça de rolagem rápida). */
private fun buildMonths(rows: List<GRow>): List<MonthGroup> {
    val out = ArrayList<MonthGroup>()
    var key = Int.MIN_VALUE
    var startIdx = 0
    var cnt = 0
    var cover: VaultItem? = null
    var label = ""
    for ((i, r) in rows.withIndex()) {
        when (r) {
            is GHeader -> {
                val ld = java.time.LocalDate.ofEpochDay(r.day.toLong())
                val k = ld.year * 12 + ld.monthValue
                if (k != key) {
                    if (key != Int.MIN_VALUE) out.add(MonthGroup(startIdx, label, cnt, cover))
                    key = k; startIdx = i; cnt = 0; cover = null
                    label = fmtMonthYear(r.day)
                }
            }
            is GCell -> { cnt++; if (cover == null) cover = r.item }
            is GMosaic -> { cnt += r.items.size; if (cover == null) cover = r.items.first() }
        }
    }
    if (key != Int.MIN_VALUE) out.add(MonthGroup(startIdx, label, cnt, cover))
    return out
}

private fun List<MonthGroup>.at(i: Int): ScrubInfo? {
    if (isEmpty()) return null
    var lo = 0
    var hi = lastIndex
    while (lo < hi) {
        val mid = (lo + hi + 1) / 2
        if (this[mid].start <= i) lo = mid else hi = mid - 1
    }
    val g = this[lo]
    return ScrubInfo(g.label, if (g.count == 1) tr(R.string.s_1_item) else tr(R.string.x_items, g.count), g.cover)
}

// ---------- busca por data ("7 de dezembro", "dez 2026", "07/12/2026", "2026") ----------

private val MONTHS_PT = listOf("janeiro", "fevereiro", "marco", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro")

/** Dia, mês (1..12) e ano que o texto pede; null quando o texto não parece uma data. */
private fun dateSpec(q: String): Triple<Int?, Int?, Int?>? {
    val t = java.text.Normalizer.normalize(q.trim().lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").replace(Regex("\\bde\\b"), " ").replace(".", " ").replace(Regex("\\s+"), " ").trim()
    if (t.isEmpty()) return null
    Regex("^(\\d{1,2})[/\\-](\\d{1,2})(?:[/\\-](\\d{2,4}))?$").find(t)?.let { m ->
        val d = m.groupValues[1].toInt(); val mo = m.groupValues[2].toInt()
        val y = m.groupValues[3].takeIf { it.isNotEmpty() }?.toInt()?.let { if (it < 100) 2000 + it else it }
        return if (d in 1..31 && mo in 1..12) Triple(d, mo, y) else null
    }
    Regex("^(?:(\\d{1,2}) )?([a-z]{3,9})(?: (\\d{4}))?$").find(t)?.let { m ->
        val name = m.groupValues[2]
        val idx = MONTHS_PT.indexOfFirst { it == name || (name.length >= 3 && it.startsWith(name)) }
        if (idx < 0) return null
        val d = m.groupValues[1].takeIf { it.isNotEmpty() }?.toInt()
        if (d != null && d !in 1..31) return null
        return Triple(d, idx + 1, m.groupValues[3].takeIf { it.isNotEmpty() }?.toInt())
    }
    Regex("^(19|20)\\d{2}$").find(t)?.let { return Triple(null, null, t.toInt()) }
    return null
}

private fun dateMatches(spec: Triple<Int?, Int?, Int?>, epochSec: Int): Boolean {
    val c = java.util.Calendar.getInstance().apply { timeInMillis = epochSec * 1000L }
    return (spec.first == null || c.get(java.util.Calendar.DAY_OF_MONTH) == spec.first) &&
        (spec.second == null || c.get(java.util.Calendar.MONTH) + 1 == spec.second) &&
        (spec.third == null || c.get(java.util.Calendar.YEAR) == spec.third)
}

// ---------- seleção múltipla / ações em lote ----------

private class GalleryData(
    val rows: List<GRow>, val media: List<VaultItem>,
    val idsByDay: Map<Int, List<Long>>, val idsByMonth: Map<Int, List<Long>>, val indexOf: Map<Long, Int>,
)
/** O que a grade mostra: linhas (já em Mosaico, se ligado) e meses, sempre da mesma [data]. */
private class GalleryView(val data: GalleryData, val rows: List<GRow>, val months: List<MonthGroup>)
private var galleryLastView: GalleryView? = null
private val galleryLastRows = arrayOf(GalleryData(emptyList(), emptyList(), emptyMap(), emptyMap(), emptyMap()))
private var lastHub: HubData? = null

@Composable
private fun SelectableCell(item: VaultItem, vault: Vault, selected: Boolean, selecting: Boolean, onClick: () -> Unit, onLong: () -> Unit, mod: Modifier = Modifier.aspectRatio(1f), width: Dp? = null) {
    val cs = MaterialTheme.colorScheme
    Box(mod.combinedClickable(onClick = onClick, onLongClick = onLong)) {
        Thumb(item, vault, Modifier.fillMaxSize().then(if (selected) Modifier.padding(10.dp).clip(RoundedCornerShape(10.dp)) else Modifier), knownWidth = width)
        if (item.fav) Icon(
            Ic.Heart, tr(R.string.favorite), tint = Color(0xFFFF6B8A),
            modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).size(26.dp),
        )
        if (selecting) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(24.dp).clip(CircleShape)
                    .background(if (selected) cs.primary else Color.Black.copy(alpha = 0.35f))
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) { if (selected) Icon(Ic.Check, null, tint = cs.onPrimary, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
internal fun SelectionBar(
    hz: HazeState, count: Int, onClose: () -> Unit, onAll: () -> Unit,
    onMove: () -> Unit, onDelete: (() -> Unit)?, modifier: Modifier, onTag: (() -> Unit)? = null,
    onFav: (() -> Unit)? = null, favActive: Boolean = false,
    totalSize: Long = -1L, onSimilar: (() -> Unit)? = null, onNone: (() -> Unit)? = null,
    onCopy: (() -> Unit)? = null, onRename: (() -> Unit)? = null, onInfo: (() -> Unit)? = null,
    onCover: (() -> Unit)? = null, unit: String = tr(R.string.item), units: String = tr(R.string.items), onRestore: (() -> Unit)? = null,
    onVault: (() -> Unit)? = null, onAlbum: (() -> Unit)? = null, onToAlbum: (() -> Unit)? = null,
    vault: Vault? = null, items: (() -> List<VaultItem>)? = null, hideAlbum: Boolean = false,
) {
    val ctx = LocalContext.current
    var copying by remember { mutableStateOf(false) }
    var albuming by remember { mutableStateOf(false) }
    // Galeria e Buscar: "Mover" é para álbum. A aba Arquivos (tem onCopy) continua movendo entre pastas.
    val toAlbum = items != null && vault != null && onRestore == null && onCopy == null && unit == tr(R.string.item)
    val acts = ArrayList<SelAction>()
    if (items != null && vault != null) acts += SelAction(Ic.Share, tr(R.string.share)) { shareMany(ctx.applicationContext, vault, items()) }
    if (onFav != null) acts += SelAction(if (favActive) Ic.Heart else Ic.HeartOutline, tr(R.string.favorite), onClick = onFav)
    else if (items != null && vault != null && onRestore == null && unit == tr(R.string.item)) {
        // Favorito da Galeria é o campo "fav" (o da aba Arquivos é "fileFav").
        val l = items()
        val all = l.isNotEmpty() && l.all { it.fav }
        acts += SelAction(if (all) Ic.Heart else Ic.HeartOutline, tr(R.string.favorite)) {
            val chosen = items()
            val app = ctx.applicationContext
            onClose()
            MainScope().launch {
                var fail = 0
                chosen.filter { it.fav == all }.forEach { x -> try { vault.setFav(x, !all) } catch (e: Throwable) { fail++ } }
                val msg = if (fail > 0) tr(R.string.couldn_t_update_x_item_s, fail) else if (all) tr(R.string.removed_from_favorites) else tr(R.string.added_to_favorites)
                Toast.makeText(app, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }
    if (onCopy != null) acts += SelAction(Ic.CopyO, tr(R.string.copy), onClick = onCopy)
    else if (items != null && vault != null && onRestore == null && unit == tr(R.string.item)) acts += SelAction(Ic.CopyO, tr(R.string.copy)) { copying = true }
    if (onRestore != null) acts += SelAction(Ic.History, tr(R.string.restore), onClick = onRestore)
    else if (toAlbum && hideAlbum) { /* Tipos de mídia / Documentos: sem "Álbum" (nem criar álbum) */ }
    else if (toAlbum) acts += SelAction(Ic.ToAlbum, tr(R.string.album)) { albuming = true }
    else acts += SelAction(if (unit == tr(R.string.album_2)) Ic.ToAlbum else Ic.FolderO, tr(R.string.move), onClick = onMove)
    if (onDelete != null) acts += SelAction(Ic.DeleteO, tr(R.string.trash), danger = true, onClick = onDelete)
    if (onVault != null) acts += SelAction(Ic.Lock, tr(R.string.vault), onClick = onVault)
    // Álbuns: sem mini-menu acima da contagem; renomear vira botão da própria barra.
    if (onRename != null && unit == tr(R.string.album_2)) acts += SelAction(Ic.EditO, tr(R.string.rename), onClick = onRename)
    val extras = ArrayList<Pair<String, () -> Unit>>()
    if (onSimilar != null) extras += tr(R.string.select_identical) to onSimilar
    if (onRename != null && unit != tr(R.string.album_2)) extras += tr(R.string.rename) to onRename
    if (onInfo != null) extras += tr(R.string.details) to onInfo
    if (onTag != null) extras += tr(R.string.tag) to onTag
    if (onCover != null) extras += tr(R.string.change_cover) to onCover
    SelectionHost(hz, count, onClose, onAll, acts, extras)
    if (albuming && vault != null && items != null) {
        val prefs = (ctx.applicationContext as VaultApp).prefs
        val all by vault.items.collectAsState()
        val albums = remember(all, prefs.createdAlbums) {
            all.filter { it.showInGallery && it.folder.isEmpty() && it.origin.isNotEmpty() }.groupBy { it.origin }
                .filter { (name, inside) -> isUserAlbum(name, inside, prefs.createdAlbums) }
                .keys.sortedBy { it.lowercase() }
        }
        var novo by remember { mutableStateOf("") }
        fun send(name: String) {
            val l = items()
            albuming = false
            onClose()
            prefs.createdAlbums = prefs.createdAlbums + albumKey(name)
            vault.setOrigin(l, name)
        }
        GlassAlertDialog(
            onDismissRequest = { albuming = false },
            title = { Text(tr(R.string.move_to_album)) },
            text = {
                Column {
                    LazyColumn(Modifier.heightIn(max = 240.dp)) {
                        items(albums, key = { it }) { name ->
                            Text(name, fontSize = 16.sp, modifier = Modifier.fillMaxWidth().clickable { send(name) }.padding(vertical = 12.dp))
                        }
                    }
                    OutlinedTextField(novo, { novo = it }, singleLine = true, label = { Text(tr(R.string.or_a_new_album)) })
                }
            },
            confirmButton = { TextButton(enabled = novo.isNotBlank(), onClick = { send(novo) }) { Text(tr(R.string.move_to_new)) } },
            dismissButton = { TextButton(onClick = { albuming = false }) { Text(tr(R.string.cancel)) } },
        )
    }
    if (copying && vault != null && items != null) {
        val all by vault.items.collectAsState()
        MoveDialog(tr(R.string.copy_to), allFolderPaths(all), onDismiss = { copying = false }) { dest ->
            copying = false
            val l = items()
            onClose()
            val app = ctx.applicationContext
            Toast.makeText(app, tr(R.string.copying), Toast.LENGTH_SHORT).show()
            MainScope().launch {
                var fail = 0
                l.forEach { f -> try { vault.copyTo(f, dest) } catch (e: Throwable) { fail++ } }
                Toast.makeText(app, if (fail == 0) tr(R.string.copied) else tr(R.string.x_couldn_t_be_copied, fail), Toast.LENGTH_SHORT).show()
            }
        }
    }
}

internal fun shareMany(ctx: android.content.Context, vault: Vault, list: List<VaultItem>) {
    if (list.isEmpty()) return
    Toast.makeText(ctx, tr(R.string.preparing_to_share), Toast.LENGTH_SHORT).show()
    MainScope().launch {
        try {
            val uris = ArrayList<Uri>()
            list.forEach { uris += FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", vault.fetch(it)) }
            sendUris(ctx, uris, list.map { it.mime }.distinct().singleOrNull()?.ifBlank { null } ?: "*/*")
        } catch (e: Throwable) {
            Toast.makeText(ctx, e.message ?: tr(R.string.error_sharing), Toast.LENGTH_LONG).show()
        }
    }
}

private fun sendUris(ctx: android.content.Context, uris: ArrayList<Uri>, type: String) {
    val send = Intent(Intent.ACTION_SEND_MULTIPLE).setType(type).putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
    val clip = android.content.ClipData.newRawUri("", uris.first())
    uris.drop(1).forEach { clip.addItem(android.content.ClipData.Item(it)) }
    send.clipData = clip
    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    ctx.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
}

/** Exclusão com duas confirmações seguidas. [what] é o texto do alvo, ex.: "3 itens". */
@Composable
internal fun ConfirmDeleteDialog(what: String, permanent: Boolean = false, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    val cs = MaterialTheme.colorScheme
    if (!permanent) {
        GlassAlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(tr(R.string.move_x_to_the_trash, what)) },
            text = { Text(tr(R.string.stays_in_the_trash_search_tab)) },
            confirmButton = { TextButton(onClick = onConfirm) { Text(tr(R.string.move_to_trash), color = cs.error) } },
            dismissButton = { TextButton(onClick = onDismiss) { Text(tr(R.string.cancel)) } },
        )
        return
    }
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (step == 0) tr(R.string.delete_x, what) else tr(R.string.are_you_sure)) },
        text = {
            Text(
                if (step == 0) tr(R.string.it_will_be_erased_from_your)
                else tr(R.string.last_confirmation_deleting_x_is_permanent, what),
            )
        },
        confirmButton = {
            TextButton(onClick = { if (step == 0) step = 1 else onConfirm() }) {
                Text(if (step == 0) tr(R.string.continue_label) else tr(R.string.delete_permanently_2), color = if (step == 0) cs.primary else cs.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(R.string.cancel)) } },
    )
}

private fun downloadMany(ctx: android.content.Context, vault: Vault, list: List<VaultItem>) {
    Toast.makeText(ctx, tr(R.string.downloading_x_file_s_tap_the, list.size), Toast.LENGTH_SHORT).show()
    vault.downloadToDevice(list)
}

private fun moveMany(scope: kotlinx.coroutines.CoroutineScope, ctx: android.content.Context, vault: Vault, list: List<VaultItem>, dest: String) {
    Toast.makeText(ctx, tr(R.string.moving_x_item_s, list.size), Toast.LENGTH_SHORT).show()
    scope.launch {
        var failed = 0
        for (m in list) { try { vault.move(m, dest) } catch (_: Throwable) { failed++ } }
        Toast.makeText(ctx, if (failed == 0) tr(R.string.moved) else tr(R.string.x_item_s_couldn_t_be, failed), Toast.LENGTH_LONG).show()
    }
}

private fun deleteMany(scope: kotlinx.coroutines.CoroutineScope, ctx: android.content.Context, vault: Vault, list: List<VaultItem>) {
    scope.launch {
        try { vault.moveToTrash(list) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_deleting), Toast.LENGTH_LONG).show() }
    }
}

/** msgId -> capa em alta já pronta (memória do processo). */
private val coverPaths = java.util.concurrent.ConcurrentHashMap<Long, String>()

/** Capa dos cartões do topo: mostra a miniatura na hora e troca pela versão em alta qualidade quando ficar pronta. */
@Composable
private fun CoverImage(item: VaultItem, vault: Vault, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val hi by produceState<String?>(coverPaths[item.msgId], item.msgId) {
        if (value == null) {
            val r = runCatching { vault.coverPath(item) }.getOrNull()
            if (r != null) coverPaths[item.msgId] = r
            value = r
        }
    }
    var thumbGone by remember(item.msgId) { mutableStateOf(false) }
    LaunchedEffect(hi) { if (hi != null) { delay(450); thumbGone = true } }
    Box(modifier) {
        if (!thumbGone) Thumb(item, vault, Modifier.fillMaxSize(), badges = false)
        hi?.let { p ->
            val req = remember(p) { ImageRequest.Builder(ctx).data(File(p)).memoryCacheKey(p).crossfade(200).build() }
            AsyncImage(req, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

/**
 * Faixa do topo da Galeria: até 6 pastas do celular, cada uma com as últimas fotos enviadas, no formato do
 * carrossel de "Lembranças": cartões altos e arredondados, com ícone no canto, título e contagem sobre
 * um degradê. Rola com inércia e encaixa no cartão mais próximo.
 */
@Composable
private fun CategoryRow(cats: List<GCat>, vault: Vault, onPick: (String) -> Unit) {
    // Lista horizontal com "snap" por velocidade (e não o pager do Material3): ao puxar rápido e soltar, a lista desliza
    // passando por cada card de forma contínua e só então encaixa no mais próximo, sem teletransportar nem pular cards.
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val snap = androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior(listState)
    // Aquece as próximas capas de cada categoria (miniatura e capa em alta): ao excluir a capa atual, ou quando entra
    // um item novo, a imagem seguinte já está pronta e aparece na hora. (A chave só muda se os 3 primeiros mudarem.)
    val warmKey = cats.take(8).map { c -> c.id to c.items.take(3).map { it.msgId } }
    LaunchedEffect(warmKey) {
        withContext(Dispatchers.Default) {
            for (c in cats.take(8)) {
                c.items.take(3).forEachIndexed { i, x ->
                    if (x.isVideo && x.thumbFileId == 0) return@forEachIndexed // sem miniatura: exigiria baixar o vídeo
                    runCatching { vault.thumbPath(x) }
                    if (i < 2) runCatching { vault.coverPath(x) }
                }
            }
        }
    }
    if (cats.isEmpty()) return
    androidx.compose.foundation.lazy.LazyRow(
        state = listState,
        flingBehavior = snap,
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).height(190.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(cats, key = { it.id }) { c ->
        // Prefere um item que já tem miniatura do Telegram (carrega na hora, sem gerar nada).
        val cover = remember(c.items) {
            val newest = c.items.firstOrNull()
            val real = c.items.firstOrNull { it.thumbFileId != 0 && it.thumbFileId != it.fileId }
            // Item novo ainda sem miniatura do Telegram: se for imagem/GIF pequeno já vale como capa (a miniatura sai do
            // próprio arquivo, rápido). Vídeo sem miniatura espera a do Telegram (a lista a atualiza logo após o envio).
            if (newest != null && newest !== real && newest.thumbFileId != 0 && newest.isImage && newest.size in 1L..4_000_000L) newest
            else real ?: newest
        }
        val ic = Ic.Folder
        Box(
            Modifier.width(176.dp).height(190.dp).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable { onPick(c.id) },
        ) {
            Box(Modifier.fillMaxSize()) {
                if (cover != null) CoverImage(cover, vault, Modifier.fillMaxSize())
            }
            Box(
                Modifier.align(Alignment.TopStart).padding(5.dp).size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Círculo escuro simples: o vidro líquido (desfoque + lente) em cada cartão pesava ao rolar a faixa.
                Box(
                    Modifier.size(34.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.42f)).border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(ic, null, tint = Color.White, modifier = Modifier.size(19.dp))
                }
            }
            // Nome sem vidro: só um degradê escuro na base para o texto ficar legível sobre qualquer capa.
            Box(
                Modifier.align(Alignment.BottomStart).fillMaxWidth().height(96.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)))),
            )
            Column(
                Modifier.align(Alignment.BottomStart).padding(start = 14.dp, end = 12.dp, bottom = 14.dp).widthIn(max = 156.dp),
            ) {
                Text(c.label, fontSize = 17.sp, fontWeight = FontWeight.Medium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(c.sub.ifEmpty { if (c.items.size == 1) tr(R.string.s_1_item) else "${c.items.size} " + tr(R.string.items) }, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
      }
    }
}

@Composable
fun GalleryScreen(vault: Vault, hz: HazeState, chrome: ChromeState, prefs: Prefs, onRefresh: () -> Unit) {
    val gridState = rememberLazyGridState()
    val chromeConn = remember(chrome) { chrome.connection() }
    // Toque em "Galeria" já estando nela: sobe de uma vez (sem animação).
    val topSignal = chrome.scrollTop
    var topHandled by remember { mutableIntStateOf(topSignal) }
    LaunchedEffect(topSignal) { if (topSignal != topHandled) { topHandled = topSignal; gridState.scrollToItem(0) } }
    val all by vault.items.collectAsState()
    val loading by vault.loading.collectAsState()
    val query = chrome.query
    var viewer by remember { mutableStateOf<Int?>(null) }
    var story by remember { mutableStateOf<GCat?>(null) }
    var monthsOpen by remember { mutableStateOf(false) }
    // Visualizador ou tela de pesquisa aberta: some a barra/botão de vidro (e para de desenhá-los por baixo).
    SideEffect { chrome.immersive = viewer != null || story != null }
    DisposableEffect(Unit) { onDispose { chrome.immersive = false } }
    var cols by remember { mutableIntStateOf(prefs.galleryCols.coerceIn(2, 7)) }
    LaunchedEffect(cols) { prefs.galleryCols = cols }
    var cat by rememberSaveable { mutableStateOf("") }
    BackHandler(enabled = cat.isNotEmpty()) { cat = "" }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var selected by remember { mutableStateOf(setOf<Long>()) }
    var moving by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var tagging by remember { mutableStateOf(false) }
    var albumNaming by remember { mutableStateOf(false) }
    var albumPicking by remember { mutableStateOf(false) }
    val selecting = selected.isNotEmpty()
    SideEffect { chrome.selecting = selecting }
    DisposableEffect(Unit) { onDispose { chrome.selecting = false } }
    BackHandler(enabled = selecting) { selected = emptySet() }
    fun toggle(id: Long) { selected = if (id in selected) selected - id else selected + id }
    val pull = rememberPullToRefreshState()
    val gridBackdrop = rememberLayerBackdrop() // a grade é o "fundo" que o vidro da bolha de data refrata

    // Cards do topo da Galeria: até 6 pastas do celular (pasta de origem), cada uma com as últimas fotos enviadas dela.
    // Ao tocar, abre a tela de slides com essas fotos.
    // Calculado fora da thread principal (agrupar milhares de itens a cada mudança da lista travava a rolagem).
    // O último resultado fica guardado: voltar para a aba já mostra os cards, sem a grade "pular".
    var cats by remember { mutableStateOf(galleryLastCats) }
    val storyTypes = storyOrder(prefs).filter { it.name !in prefs.storyOff }
    // Locais só são calculados (nome da cidade) quando o cartão está ligado.
    val wantPlaces = prefs.storyCards && StoryType.Places in storyTypes
    val places = rememberPlaces(remember(all, wantPlaces) { if (wantPlaces) all.filter { it.showInGallery && it.folder.isEmpty() && it.geo.isNotBlank() } else emptyList() })
    LaunchedEffect(all, prefs.storyCards, storyTypes, places, prefs.createdAlbums) {
        if (!prefs.storyCards) return@LaunchedEffect   // cards desligados: nem calcula
        cats = withContext(Dispatchers.Default) {
            buildStoryCards(storyTypes, all, places, prefs.createdAlbums)
        }.also { galleryLastCats = it }
    }

    // Linhas já calculadas por categoria/pesquisa ficam guardadas: voltar de Favoritos/Vídeos/GIFs mostra a home na hora,
    // sem passar por uma lista vazia/antiga (era isso que fazia as imagens piscarem).
    val rowsCache = remember(all) { mutableStateMapOf<String, GalleryData>() }
    val rowsKey = cat + "\u0001" + query.trim()
    // Guardado fora da composição: ao voltar para a aba (ela é recriada), a grade já aparece cheia em vez de passar por "Nenhuma mídia".
    val lastRows = galleryLastRows
    LaunchedEffect(rowsCache, rowsKey) {
        if (rowsCache[rowsKey] == null) {
            val built = withContext(Dispatchers.Default) {
                val q = query.trim()
                val pool = if (cat.isEmpty()) all.filter { it.showInGallery && it.folder.isEmpty() } else cats.firstOrNull { it.id == cat }?.items.orEmpty()
                val media = pool.filter {
                    q.isEmpty() || it.name.contains(q, true) || it.folder.contains(q, true) || it.labels.contains(q, true) || it.origin.contains(q, true)
                }
                val out = ArrayList<GRow>(media.size + 64)
                var last = Int.MIN_VALUE
                for (m in media) {
                    val d = dayKey(m.date)
                    if (d != last) { out.add(GHeader(fmtDay(m.date), d, out.size)); last = d }
                    out.add(GCell(m))
                }
                // Ids por dia e por mês (seleção) e posição de cada foto, no mesmo passo.
                GalleryData(
                    out, media,
                    media.groupBy({ dayKey(it.date) }, { it.msgId }),
                    media.groupBy({ monthOfDay(dayKey(it.date)) }, { it.msgId }),
                    media.withIndex().associate { it.value.msgId to it.index },
                )
            }
            if (rowsCache.size > 16) rowsCache.clear()
            rowsCache[rowsKey] = built
        }
    }
    val gallery: GalleryData = rowsCache[rowsKey]?.also { lastRows[0] = it } ?: lastRows[0]
    val mosaic = prefs.galleryMosaic
    // Mosaico: as mesmas células, reagrupadas em linhas justificadas (a pinça muda a densidade, sem sair do modo).
    val built by produceState(galleryLastView, gallery, mosaic, cols) {
        val data = gallery; val useMosaic = mosaic; val n = cols
        value = withContext(Dispatchers.Default) {
            val shown = if (useMosaic) toMosaic(data.rows, n) else data.rows
            GalleryView(data, shown, buildMonths(shown))
        }
        galleryLastView = value
    }
    val shownRows = built?.rows ?: emptyList()
    val months = built?.months ?: emptyList()
    // Fotos e índices vêm da mesma versão que a grade está mostrando.
    val shownData = built?.data ?: gallery
    val media = shownData.media
    val idsByDay = shownData.idsByDay
    val idsByMonth = shownData.idsByMonth
    val indexOf = shownData.indexOf
    val selItems = remember(media, selected) { selected.mapNotNull { id -> indexOf[id] }.sorted().map { media[it] } }
    val selTotal = remember(selItems) { selItems.sumOf { it.size } }
    val mediaCount = remember(all) { all.count { it.showInGallery && it.folder.isEmpty() } }
    SideEffect { chrome.searchCount = if (query.isBlank()) mediaCount else media.size }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // O indicador só some quando isRefreshing volta a false. Se o recarregamento não começa (cofre ainda não pronto,
    // já carregando) ou termina rápido demais para a tela notar, ele ficava preso. Aqui ele é liberado sempre.
    var pulled by remember { mutableStateOf(false) }
    LaunchedEffect(pulled) { if (pulled) { delay(800); pulled = false } }
    val refreshing = loading || pulled
    PullToRefreshBox(
        isRefreshing = refreshing, onRefresh = { pulled = true; onRefresh() }, state = pull, modifier = Modifier.fillMaxSize(),
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pull, isRefreshing = refreshing,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = top + 8.dp),
            )
        },
    ) {
        // Adianta o caminho das miniaturas logo abaixo (e um pouco acima) da tela, para já chegarem prontas.
        PrefetchThumbs(gridState, shownRows, vault)
        val cellW = (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp - 2.dp * (cols - 1)) / cols
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            state = gridState,
            modifier = Modifier.fillMaxSize().then(if (LocalLite.current) Modifier else Modifier.layerBackdrop(gridBackdrop)).nestedScroll(chromeConn).vaultHazeSource(hz).pinchColumns({ cols }) { cols = it },
            contentPadding = PaddingValues(top = top + 12.dp, bottom = bottom + 170.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(Modifier.height(if (chrome.dlButton) 68.dp else 4.dp)) // o botão de downloads flutua no canto superior
            }
            if (cat.isEmpty() && query.isBlank()) {
                if (prefs.storyCards) item(span = { GridItemSpan(maxLineSpan) }) { CategoryRow(cats, vault) { id -> story = cats.firstOrNull { it.id == id } } }
            } else if (cat.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { cat = "" }) { Icon(Ic.Back, null, tint = MaterialTheme.colorScheme.onSurface) }
                        Text(cats.firstOrNull { it.id == cat }?.label ?: "", fontSize = 20.sp)
                    }
                }
            }
            items(
                shownRows,
                key = { it.key },
                span = { r -> if (r is GCell) GridItemSpan(1) else GridItemSpan(maxLineSpan) },
                contentType = { it::class },
            ) { r ->
                when (r) {
                    is GHeader -> {
                        val dayIds = idsByDay[r.day].orEmpty()
                        val monthIds = idsByMonth[monthOfDay(r.day)].orEmpty()
                        val daySel = dayIds.isNotEmpty() && selected.containsAll(dayIds)
                        DayHeader(
                            r.label, selecting, daySel,
                            onToggle = { selected = if (daySel) selected - dayIds.toSet() else selected + dayIds },
                            onMonth = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selected = selected + monthIds },
                        )
                    }
                    is GCell -> SelectableCell(
                        r.item, vault, r.item.msgId in selected, selecting,
                        onClick = { if (selecting) toggle(r.item.msgId) else viewer = indexOf[r.item.msgId] },
                        onLong = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); toggle(r.item.msgId) },
                        width = cellW,
                    )
                    is GMosaic -> MosaicRowView(
                        r, vault, { it.msgId in selected }, selecting,
                        onClick = { m -> if (selecting) toggle(m.msgId) else viewer = indexOf[m.msgId] },
                        onLong = { m -> haptic.performHapticFeedback(HapticFeedbackType.LongPress); toggle(m.msgId) },
                    )
                }
            }
            if (shownRows.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        if (loading) tr(R.string.loading) else tr(R.string.no_media_yet_tap_load),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(32.dp),
                    )
                }
            }
        }
        GridScrollbar(gridState, top + 12.dp, bottom + 170.dp, vault, backdrop = if (LocalLite.current) null else gridBackdrop) { idx ->
            val extra = (if (cat.isEmpty() && query.isNotBlank()) 0 else 1) + 1 // +1: a barra de pesquisa do topo
            val i = (idx - extra).coerceIn(0, (shownRows.size - 1).coerceAtLeast(0))
            months.at(i)
        }
        val extraTop = if (cat.isEmpty() && query.isNotBlank()) 1 else 2
        DateJumpButton(hz, gridState, shownRows, extraTop, !selecting, Modifier.align(Alignment.TopCenter).padding(top = top + 8.dp), if (LocalLite.current) null else gridBackdrop) { monthsOpen = true }
        AnimatedVisibility(
            selecting, Modifier.align(Alignment.TopCenter),
            enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut(),
        ) {
            SelectionBar(
                hz, selected.size,
                onClose = { selected = emptySet() },
                onAll = { selected = media.map { it.msgId }.toSet() },
 vault = vault, items = { selItems },
                totalSize = selTotal,
                onSimilar = { val ks = selItems.map { similarKey(it) }.toSet(); selected = media.filter { similarKey(it) in ks }.map { it.msgId }.toSet() },
                onNone = { selected = emptySet() },
                onVault = { vault.setSecret(selItems, emptyList(), true); selected = emptySet(); Toast.makeText(ctx, tr(R.string.moving_to_vault), Toast.LENGTH_SHORT).show() },
                onMove = { moving = true },
                onDelete = { deleting = true },
                onTag = { tagging = true },
                onAlbum = { albumNaming = true },
                onToAlbum = { albumPicking = true },
                modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        SideEffect {
            chrome.selectionCount = selected.size
            chrome.selectionDownload = if (selecting) ({ downloadMany(ctx, vault, selItems); selected = emptySet() }) else null
        }
        DisposableEffect(Unit) { onDispose { chrome.selectionDownload = null; chrome.selectionCount = 0 } }
        RegisterUpload(chrome, UploadSpec(listOf("image/*", "video/*"), "", false), selecting || !chrome.searchOpen)
    }
    viewer?.let { MediaViewer(media, it, vault) { viewer = null } }
    if (monthsOpen) MonthsScreen(media, vault, onClose = { monthsOpen = false }) { month ->
        monthsOpen = false
        val i = shownRows.indexOfFirst { it is GHeader && monthOfDay(it.day) == month }
        val extra = if (cat.isEmpty() && query.isNotBlank()) 1 else 2
        if (i >= 0) scope.launch { gridState.scrollToItem(i + extra) }
    }
    story?.let { st ->
        StoryViewer(
            st.id, st.label, st.sub.ifEmpty { "${st.items.size}" }, st.items, vault,
            onSwipe = { dir -> cats.getOrNull(cats.indexOfFirst { it.id == st.id } + dir)?.let { story = it } },
        ) { story = null }
    }
    if (tagging) TagSheet(selItems, vault) { tagging = false; selected = emptySet() }
    if (albumPicking) {
        val albums = remember(all, prefs.createdAlbums) {
            all.filter { it.showInGallery && it.folder.isEmpty() && it.origin.isNotEmpty() }.groupBy { it.origin }
                .filter { (name, items) -> isUserAlbum(name, items, prefs.createdAlbums) }
                .toList().sortedBy { it.first.lowercase() }
        }
        GlassAlertDialog(
            onDismissRequest = { albumPicking = false },
            title = { Text(tr(R.string.move_to_album)) },
            text = {
                if (albums.isEmpty()) Text(tr(R.string.no_albums_yet))
                else LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(albums, key = { it.first }) { (name, inside) ->
                        Text(
                            "$name  ·  ${inside.size}", fontSize = 16.sp,
                            modifier = Modifier.fillMaxWidth().clickable {
                                vault.setOrigin(selItems, name); albumPicking = false; selected = emptySet()
                            }.padding(vertical = 12.dp),
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { albumPicking = false }) { Text(tr(R.string.cancel)) } },
        )
    }
    if (albumNaming) {
        var nome by remember { mutableStateOf("") }
        GlassAlertDialog(
            onDismissRequest = { albumNaming = false },
            title = { Text(tr(R.string.create_album)) },
            text = {
                Column {
                    Text(
                        tr(R.string.x_item_s_will_go_into, selItems.size),
                        fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(nome, { nome = it }, singleLine = true, label = { Text(tr(R.string.album_name)) })
                }
            },
            confirmButton = {
                TextButton(enabled = nome.isNotBlank(), onClick = {
                    val l = selItems
                    albumNaming = false
                    selected = emptySet()
                    prefs.createdAlbums = prefs.createdAlbums + albumKey(nome)
                    vault.setOrigin(l, nome)
                }) { Text(tr(R.string.create)) }
            },
            dismissButton = { TextButton(onClick = { albumNaming = false }) { Text(tr(R.string.cancel)) } },
        )
    }
    if (moving) {
        MoveDialog(tr(R.string.move_x_item_s_to, selItems.size), allFolderPaths(all), onDismiss = { moving = false }) { dest ->
            moving = false
            val l = selItems
            selected = emptySet()
            moveMany(scope, ctx, vault, l, dest)
        }
    }
    if (deleting) {
        ConfirmDeleteDialog(
            if (selItems.size == 1) tr(R.string.s_1_item) else tr(R.string.x_items, selItems.size),
            onConfirm = { deleting = false; val l = selItems; selected = emptySet(); deleteMany(scope, ctx, vault, l) },
            onDismiss = { deleting = false },
        )
    }
}

/** Gesto de pinça com dois dedos: afastar = menos colunas (fotos maiores), juntar = mais colunas. */
/** Pinça na aba Arquivos: na lista, afastar os dedos mantém a lista e juntar vira grade; na grade ajusta as colunas (2 → lista). */
internal fun Modifier.pinchFiles(grid: () -> Boolean, zoom: () -> Int, setZoom: (Int) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var scale = 1f
        do {
            val ev = awaitPointerEvent(PointerEventPass.Initial)
            if (ev.changes.count { it.pressed } >= 2) {
                scale *= ev.calculateZoom()
                val z = zoom()
                // Só muda o tamanho dentro do estilo atual. Lista: 0..3 (afastar aumenta). Grade: colunas 2..7 (afastar diminui as colunas).
                if (!grid()) {
                    if (scale > 1.3f && z < 3) { setZoom(z + 1); scale = 1f }
                    else if (scale < 0.75f && z > 0) { setZoom(z - 1); scale = 1f }
                } else {
                    if (scale > 1.3f && z > 2) { setZoom(z - 1); scale = 1f }
                    else if (scale < 0.75f && z < 7) { setZoom(z + 1); scale = 1f }
                }
                ev.changes.forEach { it.consume() }
            }
        } while (ev.changes.any { it.pressed })
    }
}

private fun Modifier.pinchColumns(get: () -> Int, enabled: () -> Boolean = { true }, set: (Int) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var scale = 1f
        do {
            val ev = awaitPointerEvent(PointerEventPass.Initial)
            if (enabled() && ev.changes.count { it.pressed } >= 2) {
                scale *= ev.calculateZoom()
                val c = get()
                if (scale > 1.3f && c > 2) { set(c - 1); scale = 1f }
                else if (scale < 0.75f && c < 7) { set(c + 1); scale = 1f }
                ev.changes.forEach { it.consume() }
            }
        } while (ev.changes.any { it.pressed })
    }
}

/**
 * Abre ou compartilha um arquivo já baixado. Concede a permissão de leitura também por ClipData
 * (necessário para o seletor de compartilhamento) e transforma "nenhum app encontrado" em mensagem,
 * em vez de deixar a exceção derrubar o app.
 */
private fun openOrShare(ctx: android.content.Context, f: File, mime: String, share: Boolean) {
    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", f)
    val type = mime.ifBlank { "*/*" }
    val clip = android.content.ClipData.newRawUri("", uri)
    val base = if (share) {
        Intent(Intent.ACTION_SEND).setType(type).putExtra(Intent.EXTRA_STREAM, uri)
    } else {
        Intent(Intent.ACTION_VIEW).setDataAndType(uri, type)
    }
    base.clipData = clip
    base.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    val out = if (share) Intent.createChooser(base, null).apply { clipData = clip; addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) } else base
    if (ctx !is android.app.Activity) out.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        ctx.startActivity(out)
    } catch (e: android.content.ActivityNotFoundException) {
        throw IllegalStateException(tr(R.string.no_installed_app_can_open_this))
    } catch (e: SecurityException) {
        throw IllegalStateException(tr(R.string.no_permission_to_open_the_file))
    }
}

// ======================================================================
// Visualizador em tela cheia (galeria)
// ======================================================================

@Composable
internal fun MediaViewer(items: List<VaultItem>, start: Int, vault: Vault, trash: Boolean = false, showStrip: Boolean = true, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(initialPage = start.coerceIn(0, (items.size - 1).coerceAtLeast(0))) { items.size }
    val strip = rememberLazyListState(initialFirstVisibleItemIndex = pager.currentPage)
    var busy by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    var showDl by remember { mutableStateOf(false) }
    val liveAll by vault.items.collectAsState()
    val cur = items.getOrNull(pager.currentPage)?.let { c -> liveAll.firstOrNull { it.msgId == c.msgId } ?: c }
    // Dimensões e data em que a foto foi tirada (EXIF), lidas do arquivo completo já baixado.
    val meta by produceState<ImgMeta?>(null, cur?.msgId) {
        value = null
        val m = cur
        if (m != null && m.isImage) {
            value = runCatching {
                val f = vault.fullFile(m)
                withContext(Dispatchers.IO) { readImgMeta(f) }
            }.getOrNull()
        }
    }

    LaunchedEffect(items.isEmpty()) { if (items.isEmpty()) onClose() }
    // A miniatura da foto aberta fica sempre no meio da fileira (o espaço lateral é metade da largura, então vale até nas pontas).
    // Se o usuário está rolando a própria fileira, ela não é puxada de volta: é a fileira que comanda a foto aberta.
    val stripDragged by strip.interactionSource.collectIsDraggedAsState()
    var stripUser by remember { mutableStateOf(false) }
    LaunchedEffect(stripDragged) { if (stripDragged) stripUser = true }
    LaunchedEffect(pager.currentPage) { if (!stripUser) strip.animateScrollToItem(pager.currentPage) }
    // Durante o toque/arrasto (e o embalo) na fileira, a foto aberta acompanha a miniatura que está no centro.
    LaunchedEffect(strip) {
        snapshotFlow {
            if (!stripUser) -1 else {
                val info = strip.layoutInfo
                val c = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                info.visibleItemsInfo.minByOrNull { Math.abs(it.offset + it.size / 2f - c) }?.index ?: -1
            }
        }.distinctUntilChanged().collectLatest { idx -> if (idx >= 0 && idx != pager.currentPage) pager.scrollToPage(idx) }
    }
    // Quando a fileira para, ela se encaixa com a foto aberta no meio.
    LaunchedEffect(strip) {
        snapshotFlow { strip.isScrollInProgress }.collect { moving ->
            if (!moving && stripUser) { stripUser = false; strip.animateScrollToItem(pager.currentPage) }
        }
    }

    fun launchExternal(item: VaultItem, share: Boolean) {
        busy = true
        scope.launch {
            try {
                val f = vault.fetch(item)
                openOrShare(ctx, f, item.mime, share)
            } catch (e: Throwable) {
                Toast.makeText(ctx, e.message ?: tr(R.string.error), Toast.LENGTH_LONG).show()
            }
            busy = false
        }
    }

    val parentTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val parentBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // Os insets somem quando as barras do sistema são escondidas; guardamos o maior valor visto.
        val topNow = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottomNow = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        var top by remember { mutableStateOf(parentTop) }
        var bottom by remember { mutableStateOf(parentBottom) }
        if (topNow > top) top = topNow
        if (bottomNow > bottom) bottom = bottomNow
        // Toque na foto: esconde (ou mostra) toda a interface e as barras do sistema.
        var chrome by remember { mutableStateOf(true) }
        val view = androidx.compose.ui.platform.LocalView.current
        val dialogWindow = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
            ?: (view as? androidx.compose.ui.window.DialogWindowProvider)?.window
        LaunchedEffect(chrome, dialogWindow) {
            val w = dialogWindow ?: return@LaunchedEffect
            val c = androidx.core.view.WindowCompat.getInsetsController(w, view)
            c.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (chrome) c.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            else c.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        }
        // Fundo: a própria foto (miniatura) ampliada e bem desfocada, com uma película escura leve.
        // No modo leve fica preto liso (sem desfoque).
        val lite = LocalLite.current
        val padTop by animateDpAsState(if (chrome) top + 56.dp else 0.dp, tween(200), label = "gtop")
        val padBottom by animateDpAsState(if (chrome) bottom + (if (showStrip) 150.dp else 76.dp) else 0.dp, tween(200), label = "gbottom")
        val infoBackdrop = rememberLayerBackdrop()
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().then(if (lite) Modifier else Modifier.layerBackdrop(infoBackdrop))) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                if (!lite) ViewerBlurBackdrop(cur, vault)
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (lite) 0f else 0.30f)))
            }
            // A foto ocupa a tela inteira (inclusive com zoom); o cabeçalho e os botões ficam por cima dela.
            CompositionLocalProvider(LocalViewerPad provides PaddingValues(top = padTop, bottom = padBottom)) {
            HorizontalPager(
                pager,
                Modifier.fillMaxSize(),
                key = { items.getOrNull(it)?.msgId ?: -it.toLong() },
            ) { page ->
                val m = items.getOrNull(page)
                if (m != null) ViewerPage(
                    m, vault, active = page == pager.settledPage, hold = page != pager.currentPage,
                    chrome = chrome, controlsBottom = 0.dp, onTap = { chrome = !chrome },
                )
            }
            }
            }

            val shownMs = meta?.takenMs ?: ((cur?.date ?: 0) * 1000L)
            AnimatedVisibility(chrome, Modifier.align(Alignment.TopStart), enter = fadeIn(), exit = fadeOut()) {
            // Topo: voltar à esquerda e informações à direita, em cápsulas escuras translúcidas; data e hora centralizadas.
            Box(Modifier.fillMaxWidth().padding(top = top).height(56.dp).padding(horizontal = 10.dp)) {
                val capsule = Modifier.height(44.dp).videoGlass(if (lite) null else infoBackdrop, Pill)
                Row(capsule.align(Alignment.CenterStart).widthIn(min = 56.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) { Icon(Ic.Back, tr(R.string.back), tint = Color.White) }
                }
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(fmtLongDay(shownMs), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(fmtTime(shownMs), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, maxLines = 1)
                }
                Row(capsule.align(Alignment.CenterEnd).widthIn(min = 56.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    ViewerDownloadsButton(vault) { showDl = true }
                    IconButton(enabled = cur != null, onClick = { showInfo = true }) { Icon(Ic.Info, tr(R.string.details), tint = Color.White) }
                }
            }
            }

            AnimatedVisibility(chrome, Modifier.align(Alignment.BottomCenter), enter = fadeIn(), exit = fadeOut()) {
            Column(Modifier.fillMaxWidth().padding(bottom = bottom + 8.dp)) {
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (showStrip) {
                    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().height(72.dp)) {
                        val side = ((maxWidth - 48.dp) / 2).coerceAtLeast(0.dp)
                        LazyRow(
                            state = strip,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = side),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            itemsIndexed(items) { i, m ->
                                val shape = RoundedCornerShape(6.dp)
                                // Sem borda, cor ou escurecimento: só a escala. Ela depende da distância até o centro da fileira,
                                // então cresce e diminui de forma contínua enquanto a fileira rola (lido na fase de desenho, sem recompor).
                                Thumb(
                                    m, vault,
                                    Modifier.size(48.dp)
                                        .graphicsLayer {
                                            val info = strip.layoutInfo
                                            val ii = info.visibleItemsInfo.firstOrNull { x -> x.index == i }
                                            if (ii != null) {
                                                val c = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                                                val d = Math.abs(ii.offset + ii.size / 2f - c)
                                                val t = (1f - d / (ii.size * 1.2f)).coerceIn(0f, 1f)
                                                val sc = 1f + 0.3f * t
                                                scaleX = sc
                                                scaleY = sc
                                            }
                                        }
                                        .clip(shape)
                                        .clickable { scope.launch { pager.scrollToPage(i) } },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp)) // respiro entre as miniaturas e os botões
                }
                // Ações em cápsula segmentada: pontas bem arredondadas e cantos internos pequenos, com um vão fino entre elas.
                val fav = cur?.fav == true
                val canAct = cur != null && !busy
                ViewerActionBar(
                    if (lite) null else infoBackdrop,
                    if (trash) listOf(
                        ViewerAct(Ic.History, tr(R.string.restore), canAct) { cur?.let { vault.restoreFromTrash(listOf(it)) } },
                        ViewerAct(Ic.Delete, tr(R.string.delete_permanently), canAct) { confirm = true },
                    ) else listOf(
                        ViewerAct(Ic.Share, tr(R.string.share), canAct) { cur?.let { launchExternal(it, true) } },
                        ViewerAct(Ic.Download, tr(R.string.download), canAct) {
                            cur?.let { m ->
                                Toast.makeText(ctx, tr(R.string.downloading_follow_it_in_the_downloads), Toast.LENGTH_SHORT).show()
                                vault.downloadToDevice(listOf(m))
                            }
                        },
                        ViewerAct(if (fav) Ic.Heart else Ic.HeartOutline, if (fav) tr(R.string.unfavorite) else tr(R.string.favorite_2), canAct, if (fav) Color(0xFFFF6B8A) else Color.White) {
                            cur?.let { m -> scope.launch { try { vault.setFav(m, !m.fav) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error), Toast.LENGTH_LONG).show() } } }
                        },
                        ViewerAct(Ic.OpenNew, tr(R.string.open_in_another_app), canAct) { cur?.let { launchExternal(it, false) } },
                        ViewerAct(Ic.Delete, tr(R.string.delete), canAct) { confirm = true },
                    ),
                )
            }
            }
            if (showInfo && cur != null) CompositionLocalProvider(LocalInfoBackdrop provides if (lite) null else infoBackdrop) {
                CompositionLocalProvider(LocalCanTag provides (!trash && LocalCanTag.current)) { InfoSheet(cur, meta, vault) { showInfo = false } }
            }
        }
    }

    if (showDl) DownloadManagerDialog(vault) { showDl = false }

    val del = cur
    if (confirm && del != null) {
        ConfirmDeleteDialog(
            "\"${del.name}\"",
            permanent = trash,
            onConfirm = {
                confirm = false
                scope.launch {
                    try { if (trash) vault.deleteForever(listOf(del)) else vault.moveToTrash(listOf(del)) }
                    catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_deleting), Toast.LENGTH_LONG).show() }
                }
            },
            onDismiss = { confirm = false },
        )
    }
}

private class ViewerAct(val icon: ImageVector, val label: String, val enabled: Boolean, val tint: Color = Color.White, val onClick: () -> Unit)

/** Barra de ações do visualizador: segmentos escuros translúcidos lado a lado (pontas arredondadas, cantos internos pequenos). */
@Composable
private fun ViewerActionBar(backdrop: com.kyant.backdrop.Backdrop?, acts: List<ViewerAct>) {
    Row(Modifier.fillMaxWidth().height(52.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            acts.forEachIndexed { i, a ->
                val outer = 26.dp
                val inner = 7.dp
                val shape = RoundedCornerShape(
                    topStart = if (i == 0) outer else inner, bottomStart = if (i == 0) outer else inner,
                    topEnd = if (i == acts.lastIndex) outer else inner, bottomEnd = if (i == acts.lastIndex) outer else inner,
                )
                Box(
                    Modifier.size(width = 52.dp, height = 48.dp).videoGlass(backdrop, shape)
                        .clickable(enabled = a.enabled, onClick = a.onClick),
                    contentAlignment = Alignment.Center,
                ) { Icon(a.icon, a.label, tint = a.tint.copy(alpha = if (a.enabled) 1f else 0.4f), modifier = Modifier.size(22.dp)) }
            }
        }
    }
}

/** Capa da foto atual, ampliada e desfocada, usada de fundo quando o desfoque da janela não está disponível. */
@Composable
private fun ViewerBlurBackdrop(item: VaultItem?, vault: Vault) {
    if (item == null) return
    val path by produceState<String?>(thumbPaths["${item.msgId}:${item.thumbFileId}"], item.msgId, item.thumbFileId) {
        value = runCatching { vault.thumbPath(item) }.getOrNull()
    }
    // Compose blur só existe no Android 12+; antes disso a miniatura ampliada já fica naturalmente suave.
    androidx.compose.animation.Crossfade(path, animationSpec = tween(250), label = "viewerbg") { p ->
        if (p != null) {
            AsyncImage(
                File(p), null,
                Modifier.fillMaxSize().then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(48.dp, BlurredEdgeTreatment.Unbounded) else Modifier
                ),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun ViewerPage(item: VaultItem, vault: Vault, active: Boolean, hold: Boolean, chrome: Boolean, controlsBottom: Dp, onTap: () -> Unit) {
    val ctx = LocalContext.current
    val lite = LocalLite.current
    val maxPx = remember(lite) { viewerMaxPx(ctx, lite) }
    val thumb by produceState<String?>(thumbPaths["${item.msgId}:${item.thumbFileId}"], item.msgId, item.thumbFileId) {
        value = runCatching { vault.thumbPath(item) }.getOrNull()
    }
    val full by produceState<File?>(null, item.msgId) {
        value = if (item.isVideo) null else runCatching { vault.fullFile(item) }.getOrNull()
    }
    Box(Modifier.fillMaxSize().pointerInput(item.isVideo) { if (item.isVideo) detectTapGestures(onTap = { onTap() }) }, contentAlignment = Alignment.Center) {
        val t = thumb
        val f = full
        if (item.isVideo) {
            if (active) androidx.compose.runtime.key(item.msgId) { InlineVideo(item, vault, t, hold, chrome, controlsBottom, onTap) }
            else if (t != null) AsyncImage(File(t), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } else {
            // Pinça para dar zoom, arrastar quando ampliado e toque duplo para ampliar/voltar.
            ZoomBox(Modifier.fillMaxSize(), doubleTap = true, onTap = onTap) {
                if (t != null) AsyncImage(File(t), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                if (f != null) {
                    // Resolução maior que a tela para o zoom continuar nítido (limitada para não estourar a memória).
                    val req = remember(f, maxPx, lite) {
                        ImageRequest.Builder(ctx).data(f).size(coil.size.Size(maxPx, maxPx)).scale(coil.size.Scale.FIT)
                            .apply { if (lite) bitmapConfig(android.graphics.Bitmap.Config.RGB_565) }
                            .build()
                    }
                    AsyncImage(req, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                }
            }
            if (f == null) CircularProgressIndicator(Modifier.size(32.dp), color = Color.White, strokeWidth = 3.dp)
        }
    }
}

/** Vídeo dentro do slide: começa sozinho e é liberado quando a página deixa de ser a atual. */
@Composable
private fun InlineVideo(item: VaultItem, vault: Vault, thumb: String?, hold: Boolean, chrome: Boolean, controlsBottom: Dp, onTap: () -> Unit) {
    val stream = rememberStreamUri(item)
    val result by produceState<Result<File>?>(null, item.msgId) { if (stream == null) value = runCatching { vault.fullFile(item) } }
    var rendered by remember { mutableStateOf(false) }
    var playErr by remember { mutableStateOf<String?>(null) }
    val dl by produceState(0f, item.fileId) { vault.fileProgress(item.fileId, item.size).collect { value = it } }
    val f = result?.getOrNull()
    val error = playErr ?: result?.exceptionOrNull()?.let { it.message ?: tr(R.string.couldn_t_open_the_video) }
    // Vídeo que já está no aparelho abre em instantes: o anel de "Baixando/Preparando" só aparece se a espera passar de ~0,5 s.
    val showRing by produceState(false, item.msgId) { kotlinx.coroutines.delay(500); value = true }
    Box(Modifier.fillMaxSize()) {
        val src = stream ?: f?.let { Uri.fromFile(it) }
        if (src != null) VideoPlayback(
            src, item.date * 1000L, 0.dp, controlsBottom, onClose = {}, onRendered = { rendered = true }, onError = { playErr = it },
            actions = {}, embedded = true, chrome = chrome, hold = hold, onTap = onTap,
        )
        if (!rendered || error != null) {
            if (thumb != null) AsyncImage(File(thumb), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            when {
                error != null -> Text(error, color = Color.White, modifier = Modifier.align(Alignment.Center).padding(32.dp))
                !showRing -> {}
                src == null -> DownloadRing(dl, tr(R.string.downloading_from_telegram), Modifier.align(Alignment.Center))
                else -> DownloadRing(null, tr(R.string.preparing_video), Modifier.align(Alignment.Center))
            }
        }
    }
}

/** Quantas fotos recentes entram em cada card/slide. */
private const val STORY_MAX = 20

/** Tempo de cada foto na tela de slides. */
private const val STORY_MS = 4000

/**
 * Tela de slides ("story"): título da pasta e contagem no topo, uma barrinha por foto, voltar e pausar.
 * Anda sozinha; toque à direita avança, à esquerda volta, segurar pausa, arrastar para o lado troca de card.
 */
@Composable
private fun StoryViewer(
    cardId: String, title: String, subtitle: String, items: List<VaultItem>, vault: Vault,
    onSwipe: (Int) -> Unit, onClose: () -> Unit,
) {
    val n = items.size
    if (n == 0) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    val parentTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var index by remember(cardId) { mutableIntStateOf(0) }
    var paused by remember(cardId) { mutableStateOf(false) }
    var holding by remember { mutableStateOf(false) }
    val loaded = remember { mutableStateMapOf<Long, Boolean>() }
    val prog = remember(cardId) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val cur = items[index.coerceIn(0, n - 1)]
    // Versão atual do item (o favorito muda enquanto a tela está aberta).
    val liveAll by vault.items.collectAsState()
    val live = remember(liveAll, cur.msgId) { liveAll.firstOrNull { it.msgId == cur.msgId } ?: cur }
    val ctx = LocalContext.current
    var sharing by remember { mutableStateOf(false) }

    // A barrinha da foto atual enche em STORY_MS, mas só corre com a foto já na tela e sem pausa nem dedo segurando.
    LaunchedEffect(cardId, index) {
        prog.snapTo(0f)
        if (cur.isVideo) return@LaunchedEffect // no vídeo a barrinha segue o player
        snapshotFlow { !paused && !holding && loaded[cur.msgId] == true }.collectLatest { go ->
            if (go) {
                prog.animateTo(1f, tween(((1f - prog.value) * STORY_MS).toInt().coerceAtLeast(1), easing = LinearEasing))
                if (index < n - 1) index++ else paused = true
            }
        }
    }
    val streaming = (ctx.applicationContext as VaultApp).prefs.streamMedia
    // Deixa as próximas fotos prontas para a troca não mostrar tela vazia.
    LaunchedEffect(cardId, index) {
        val ahead = listOfNotNull(items.getOrNull(index + 1), items.getOrNull(index + 2))
        coroutineScope { ahead.forEach { x -> launch { runCatching { vault.thumbPath(x) } } } }
        // Um download por vez: o viewSem tem 2 vagas e uma precisa sobrar para a foto que está na tela.
        ahead.forEachIndexed { k, x ->
            // Vídeo: só o próximo, se for pequeno e sem transmissão instantânea.
            if (!x.isVideo || (k == 0 && x.size < 30_000_000L && !streaming)) runCatching { vault.fullFile(x) }
        }
    }

    fun next() { if (index < n - 1) index++ else onClose() }
    fun prev() { if (index > 0) index-- else scope.launch { prog.snapTo(0f) } }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val topNow = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        var top by remember { mutableStateOf(parentTop) }
        if (topNow > top) top = topNow
        val lite = LocalLite.current
        // A foto/vídeo atrás é o que o vidro dos botões refrata (mesmo vidro da barra do player).
        val storyBackdrop = rememberLayerBackdrop()
        val gb = if (lite) null else storyBackdrop
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Box(Modifier.fillMaxSize().then(if (lite) Modifier else Modifier.layerBackdrop(storyBackdrop))) {
            if (!lite) ViewerBlurBackdrop(cur, vault)
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (lite) 0f else 0.30f)))
            if (cur.isVideo) key(cur.msgId) {
                StoryVideo(
                    cur, vault, playing = !paused && !holding,
                    onProgress = { f -> scope.launch { prog.snapTo(f) } },
                    onEnd = { if (index < n - 1) index++ else paused = true },
                )
            } else key(cur.msgId) { StoryPage(cur, vault) { loaded[cur.msgId] = true } }   // sem key, a foto anterior ficava por cima da nova
            }
            // Gestos: toque (esquerda volta, resto avança) e segurar para pausar. Fica por baixo dos botões do topo.
            Box(
                Modifier.fillMaxSize().pointerInput(cardId) {
                    // Arrastar para a esquerda: próximo card; para a direita: card anterior.
                    var drag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { drag = 0f },
                        onDragEnd = { if (abs(drag) > 60.dp.toPx()) onSwipe(if (drag < 0) 1 else -1) },
                    ) { change, amount -> change.consume(); drag += amount }
                }.pointerInput(cardId, n) {
                    detectTapGestures(
                        onPress = { holding = true; tryAwaitRelease(); holding = false },
                        onTap = { o -> if (o.x < size.width / 3f) prev() else next() },
                    )
                },
            )
            Column(Modifier.fillMaxWidth().padding(top = top + 8.dp, start = 10.dp, end = 10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(n) { i ->
                        // O andamento é lido só no desenho: a animação repinta a barrinha sem recompor a tela.
                        Box(
                            Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.3f))
                                .drawBehind {
                                    val f = if (i < index) 1f else if (i == index) prog.value else 0f
                                    if (f > 0f) drawRect(Color.White, size = size.copy(width = size.width * f))
                                },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp).videoGlass(gb, CircleShape).clickable(onClick = onClose),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Ic.Back, tr(R.string.back), tint = Color.White, modifier = Modifier.size(22.dp)) }
                    Column(Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subtitle, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp, maxLines = 1)
                    }
                    Box(
                        Modifier.size(42.dp).videoGlass(gb, CircleShape).clickable {
                            // No fim da última foto, tocar em reproduzir recomeça do início.
                            if (paused && index == n - 1 && prog.value >= 1f) index = 0
                            paused = !paused
                        },
                        contentAlignment = Alignment.Center,
                    ) { Icon(if (paused) Ic.Play else Ic.Pause, if (paused) tr(R.string.play) else tr(R.string.pause), tint = Color.White, modifier = Modifier.size(22.dp)) }
                }
            }
            // Embaixo: compartilhar e favoritar, com o contador.
            Column(
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier.size(42.dp).videoGlass(gb, CircleShape)
                            .clickable(enabled = !sharing) {
                                paused = true
                                sharing = true
                                val item = live
                                scope.launch {
                                    try { openOrShare(ctx, vault.fetch(item), item.mime, true) }
                                    catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error), Toast.LENGTH_LONG).show() }
                                    sharing = false
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (sharing) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Icon(Ic.Share, tr(R.string.share), tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Box(
                        Modifier.size(42.dp).videoGlass(gb, CircleShape)
                            .clickable {
                                val item = live
                                scope.launch {
                                    try { vault.setFav(item, !item.fav) }
                                    catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error), Toast.LENGTH_LONG).show() }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (live.fav) Ic.Heart else Ic.HeartOutline, if (live.fav) tr(R.string.unfavorite) else tr(R.string.favorite_2),
                            tint = if (live.fav) Color(0xFFFF6B8A) else Color.White, modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "${index + 1} / $n", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.videoGlass(gb, Pill).padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
        }
    }
}

/** Vídeo dentro da tela de slides: a capa aparece enquanto baixa; a barrinha acompanha a reprodução. */
@Composable
private fun StoryVideo(item: VaultItem, vault: Vault, playing: Boolean, onProgress: (Float) -> Unit, onEnd: () -> Unit) {
    val ctx = LocalContext.current
    val thumb by produceState<String?>(thumbPaths["${item.msgId}:${item.thumbFileId}"], item.msgId) {
        value = runCatching { vault.thumbPath(item) }.getOrNull()
    }
    val stream = rememberStreamUri(item)
    val result by produceState<Result<File>?>(null, item.msgId) { if (stream == null) value = runCatching { vault.fullFile(item) } }
    var rendered by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val progress by rememberUpdatedState(onProgress)
    val end by rememberUpdatedState(onEnd)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val f = result?.getOrNull()
        // Sai do app (pausa/parada): corta o som e libera o player; ao voltar, cria outro.
        val owner = LocalLifecycleOwner.current
        var resumed by remember { mutableStateOf(owner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) }
        var live by remember { mutableStateOf<ExoPlayer?>(null) }
        DisposableEffect(owner) {
            val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
                if (e == androidx.lifecycle.Lifecycle.Event.ON_PAUSE || e == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                    live?.run { pause(); release() }
                    live = null
                    resumed = false
                    rendered = false
                } else if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) resumed = true
            }
            owner.lifecycle.addObserver(obs)
            onDispose { owner.lifecycle.removeObserver(obs) }
        }
        val src = stream ?: f?.let { Uri.fromFile(it) }
        if (src != null && resumed) {
            val player = remember(src) {
                playerBuilder(ctx).build().apply {
                    addListener(object : androidx.media3.common.Player.Listener {
                        override fun onRenderedFirstFrame() { rendered = true }
                        override fun onPlayerError(error: androidx.media3.common.PlaybackException) { failed = true }
                    })
                    setMediaItem(MediaItem.fromUri(src))
                    prepare()
                }
            }
            DisposableEffect(player) {
                live = player
                onDispose { player.pause(); player.release(); if (live === player) live = null }
            }
            LaunchedEffect(player, playing) {
                if (playing && player.playbackState == androidx.media3.common.Player.STATE_ENDED) player.seekTo(0)
                player.playWhenReady = playing
            }
            LaunchedEffect(player) {
                var sent = false
                while (true) {
                    val d = player.duration
                    if (d > 0) progress((player.currentPosition.toFloat() / d).coerceIn(0f, 1f))
                    val over = player.playbackState == androidx.media3.common.Player.STATE_ENDED
                    if (over && !sent) end()
                    sent = over
                    delay(50)
                }
            }
            AndroidView(factory = { c -> (android.view.LayoutInflater.from(c).inflate(R.layout.player_texture, null) as PlayerView).apply { this.player = player; plainSubtitles() } }, modifier = Modifier.fillMaxSize(), update = { it.player = player })
        }
        val t = thumb
        if (!rendered && t != null) AsyncImage(File(t), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        if (failed || result?.isFailure == true) Text(tr(R.string.couldn_t_play_this_video), color = Color.White)
        else if (!rendered) CircularProgressIndicator(Modifier.size(32.dp), color = Color.White, strokeWidth = 3.dp)
    }
}

/** Uma foto da tela de slides: miniatura na hora e, por cima, o arquivo completo quando chega. */
@Composable
private fun StoryPage(item: VaultItem, vault: Vault, onReady: () -> Unit) {
    val ctx = LocalContext.current
    val lite = LocalLite.current
    val maxPx = remember(lite) { viewerMaxPx(ctx, lite) }
    val thumb by produceState<String?>(thumbPaths["${item.msgId}:${item.thumbFileId}"], item.msgId, item.thumbFileId) {
        value = runCatching { vault.thumbPath(item) }.getOrNull()
    }
    val full by produceState<File?>(null, item.msgId) { value = runCatching { vault.fullFile(item) }.getOrNull() }
    LaunchedEffect(thumb, full) { if (thumb != null || full != null) onReady() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val t = thumb
        val f = full
        if (t != null) AsyncImage(File(t), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        if (f != null) {
            val req = remember(f, maxPx, lite) {
                ImageRequest.Builder(ctx).data(f).size(coil.size.Size(maxPx, maxPx)).scale(coil.size.Scale.FIT)
                    .apply { if (lite) bitmapConfig(android.graphics.Bitmap.Config.RGB_565) }
                    .build()
            }
            AsyncImage(req, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } else if (t == null) {
            CircularProgressIndicator(Modifier.size(32.dp), color = Color.White, strokeWidth = 3.dp)
        }
    }
}

private class ImgMeta(val w: Int, val h: Int, val takenMs: Long?)

/** Lê dimensões e a data em que a foto foi tirada (EXIF) sem decodificar a imagem inteira. */
private fun readImgMeta(f: File): ImgMeta {
    val o = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeFile(f.absolutePath, o)
    var w = o.outWidth
    var h = o.outHeight
    if (w <= 0 || h <= 0) Heif.bounds(f)?.let { (bw, bh) -> w = bw; h = bh } // HEIC: BitmapFactory não lê as dimensões
    var taken: Long? = null
    runCatching {
        val ex = android.media.ExifInterface(f.absolutePath)
        val raw = ex.getAttribute(android.media.ExifInterface.TAG_DATETIME_ORIGINAL)
            ?: ex.getAttribute(android.media.ExifInterface.TAG_DATETIME_DIGITIZED)
            ?: ex.getAttribute(android.media.ExifInterface.TAG_DATETIME)
        if (raw != null) {
            val ms = java.text.SimpleDateFormat("yyyy:MM:dd HH:mm:ss", java.util.Locale.US).parse(raw.trim())?.time
            if (ms != null && ms > 631152000000L) taken = ms // ignora datas zeradas/inválidas (antes de 1990)
        }
    }
    return ImgMeta(w, h, taken)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InfoSheet(item0: VaultItem, meta: ImgMeta?, vault: Vault, onDismiss: () -> Unit) {
    val all by vault.items.collectAsState()
    val item = all.firstOrNull { it.msgId == item0.msgId } ?: item0
    var tagging by remember { mutableStateOf(false) }
    val canTag = LocalCanTag.current
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    if (tagging) TagSheet(listOf(item), vault) { tagging = false }
    // As duas datas: a de criação (EXIF/vídeo/`t=`) e a do envio ao cofre.
    val createdMs = meta?.takenMs ?: if (item.date != item.sentAt) item.date * 1000L else null
    val shownMs = createdMs ?: (item.sentAt * 1000L)
    InfoBottomSheet(shownMs, onDismiss) {
        InfoCard {
            InfoHead(if (item.isVideo) Ic.Play else Ic.Image, typeLabel(item.mime, item.name))
            val parts = ArrayList<String>()
            if (meta != null && meta.w > 0 && meta.h > 0) {
                parts.add("${meta.w} × ${meta.h}")
                val mp = meta.w.toLong() * meta.h / 1_000_000.0
                if (mp >= 0.1) parts.add("${"%.1f".format(mp)} MP")
            }
            parts.add(fmtSize(item.size))
            if (item.isVideo && item.duration > 0) parts.add(fmtDuration(item.duration))
            InfoLine(parts.joinToString("  ·  "))
        }
        if (item.geo.isNotEmpty()) InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Ic.Place, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(22.dp))
                Text(item.geo.replace(",", ", "), fontSize = 15.sp, modifier = Modifier.weight(1f).padding(horizontal = 12.dp))
                TextButton(onClick = {
                    val q = Uri.parse("geo:${item.geo}?q=${item.geo}")
                    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, q).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        .onFailure { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${item.geo}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
                }) { Text(tr(R.string.open_map)) }
            }
        }
        InfoCard {
            Text(item.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            InfoLine("Heaven Cloud" + if (item.folder.isNotEmpty()) "  ·  " + item.folder.trim('/') else "")
            if (item.origin.isNotBlank()) InfoChip(tr(R.string.from_x, item.origin))
            InfoLine(tr(R.string.uploaded) + fmtFullDateTime(item.sentAt * 1000L))
        }
        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr(R.string.tags), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                if (canTag) TextButton(onClick = { tagging = true }) { Text(tr(R.string.edit)) }
            }
            val ls = splitLabels(item.labels)
            if (ls.isEmpty()) InfoLine(tr(R.string.no_tags_yet))
            else androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ls.forEach { t -> AssistChip(onClick = { if (canTag) tagging = true }, label = { Text(t) }) }
            }
        }
    }
}

private fun splitLabels(raw: String): List<String> = raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }

/**
 * Editor de etiquetas manuais. Com 1 item: edita a lista (remove/adiciona). Com vários: só acrescenta às que já têm.
 * Grava na legenda hv1 (l=), então vale em todos os aparelhos e entra na pesquisa.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagSheet(items: List<VaultItem>, vault: Vault, onDismiss: () -> Unit) {
    val single = items.size == 1
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val all by vault.items.collectAsState()
    var tags by remember { mutableStateOf(if (single) splitLabels(items[0].labels) else emptyList()) }
    var text by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    fun add(t: String) { val v = t.trim().lowercase().replace(",", " ").trim(); if (v.isNotEmpty() && v !in tags) tags = tags + v; text = "" }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
            Text(if (single) tr(R.string.tags) else tr(R.string.tag_x_items, items.size), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            if (!single) Text(tr(R.string.the_tags_below_will_be_added), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            if (tags.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { t -> InputChip(selected = true, onClick = { tags = tags - t }, label = { Text(t) }, trailingIcon = { Icon(Ic.Close, tr(R.string.remove_2), Modifier.size(16.dp)) }) }
                }
                Spacer(Modifier.height(10.dp))
            }
            OutlinedTextField(
                text, { text = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(tr(R.string.new_tag_character_outfit_theme)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add(text) }),
                trailingIcon = { if (text.isNotBlank()) TextButton(onClick = { add(text) }) { Text(tr(R.string.add)) } },
            )
            Spacer(Modifier.height(18.dp))
            Button(
                enabled = !saving, modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (text.isNotBlank()) add(text)
                    saving = true
                    scope.launch {
                        var failed = 0
                        for (it in items) {
                            val merged = if (single) tags else (splitLabels(it.labels) + tags).distinct()
                            try { vault.setLabels(it, merged) } catch (_: Throwable) { failed++ }
                        }
                        if (failed > 0) Toast.makeText(ctx, tr(R.string.x_item_s_couldn_t_be_2, failed), Toast.LENGTH_LONG).show()
                        onDismiss()
                    }
                },
            ) { Text(if (saving) tr(R.string.saving) else tr(R.string.save)) }
        }
    }
}

// ======================================================================
// Zoom (fotos e vídeo)
// ======================================================================

/**
 * Pinça para dar zoom (1x–5x) em torno dos dedos, arrasta com um dedo quando ampliado e,
 * com [doubleTap], toque duplo amplia/volta. Com zoom 1x os gestos de um dedo passam para o pager.
 */
@Composable
private fun ZoomBox(
    modifier: Modifier = Modifier, doubleTap: Boolean = false, onTap: (() -> Unit)? = null,
    onDoubleTapAt: ((Offset, androidx.compose.ui.unit.IntSize) -> Unit)? = null, content: @Composable () -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var boxSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    val scope = rememberCoroutineScope()

    fun clampOffset(o: Offset, sc: Float): Offset {
        if (sc <= 1f) return Offset.Zero
        val mx = boxSize.width * (sc - 1f) / 2f
        val my = boxSize.height * (sc - 1f) / 2f
        return Offset(o.x.coerceIn(-mx, mx), o.y.coerceIn(-my, my))
    }

    Box(
        modifier
            .clipToBounds()
            .onSizeChanged { boxSize = it }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    do {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        val pressed = ev.changes.count { it.pressed }
                        if (pressed >= 1 && (pressed >= 2 || scale > 1.01f)) {
                            val z = ev.calculateZoom()
                            val pan = ev.calculatePan()
                            val c = ev.calculateCentroid()
                            val ns = (scale * z).coerceIn(1f, 5f)
                            val rz = ns / scale
                            val center = Offset(size.width / 2f, size.height / 2f)
                            offset = clampOffset(pan + offset * rz + (c - center) * (1f - rz), ns)
                            scale = ns
                            ev.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (ev.changes.any { it.pressed })
                    if (scale < 1.05f) { scale = 1f; offset = Offset.Zero }
                }
            }
            .then(
                if (doubleTap || onTap != null || onDoubleTapAt != null) Modifier.pointerInput(doubleTap, onDoubleTapAt != null) {
                    detectTapGestures(onTap = { onTap?.invoke() }, onDoubleTap = if (!doubleTap) (onDoubleTapAt?.let { cb -> { p: Offset -> cb(p, boxSize) } }) else ({ p: Offset ->
                        scope.launch {
                            val s0 = scale
                            val o0 = offset
                            val s1 = if (s0 > 1.05f) 1f else 2.5f
                            val rz = s1 / s0
                            val center = Offset(boxSize.width / 2f, boxSize.height / 2f)
                            val o1 = clampOffset(o0 * rz + (p - center) * (1f - rz), s1)
                            Animatable(0f).animateTo(1f, tween(220)) {
                                scale = s0 + (s1 - s0) * value
                                offset = o0 + (o1 - o0) * value
                            }
                            scale = s1
                            offset = o1
                        }
                    }))
                } else Modifier,
            ),
    ) {
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = scale; scaleY = scale
                translationX = offset.x; translationY = offset.y
            },
        ) { content() }
    }
}

private fun fmtClock(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) String.format(java.util.Locale.US, "%d:%02d:%02d", h, m, sec) else String.format(java.util.Locale.US, "%02d:%02d", m, sec)
}

/** Player + interface própria: play/pause, ±10 s embaixo, barra de progresso, duplo toque nos lados para ±10 s. */
@Composable
private fun VideoPlayback(
    src: Uri, dateMs: Long, top: Dp, bottom: Dp,
    onClose: () -> Unit, onRendered: () -> Unit, onError: (String) -> Unit,
    actions: @Composable (onMenu: (Boolean) -> Unit) -> Unit,
    // Dentro do slide: sem topo/ações próprios (são os do visualizador); "hold" pausa enquanto a página está saindo.
    embedded: Boolean = false, chrome: Boolean = true, hold: Boolean = false, onTap: () -> Unit = {},
) {
    val ctx = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var buffering by remember { mutableStateOf(true) }
    var ended by remember { mutableStateOf(false) }
    val player = remember(src) {
        playerBuilder(ctx).build().apply {
            addListener(object : androidx.media3.common.Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    // Mostra também o motivo exato (código e causa), para saber por que um arquivo não abre.
                    val why = generateSequence(error.cause) { it.cause }.joinToString("\n") { it.javaClass.name + (it.message?.let { m -> ": $m" } ?: "") }
                    onError((error.message ?: tr(R.string.couldn_t_play_this_video)) + "\n\n" + error.errorCodeName + if (why.isBlank()) "" else "\n" + why.take(600))
                }
                override fun onRenderedFirstFrame() { onRendered() }
                // "Tocando" = o usuário quer reproduzir (inclui carregando); no fim do vídeo volta a mostrar ▶.
                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    isPlaying = playWhenReady && !ended
                }
                override fun onPlaybackStateChanged(state: Int) {
                    buffering = state == androidx.media3.common.Player.STATE_BUFFERING
                    ended = state == androidx.media3.common.Player.STATE_ENDED
                    isPlaying = this@apply.playWhenReady && !ended
                }
            })
            setMediaItem(MediaItem.fromUri(src))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    var resume by remember(player) { mutableStateOf(false) }
    LaunchedEffect(player, hold) {
        if (hold && player.playWhenReady) { resume = true; player.pause() }
        else if (!hold && resume) { resume = false; player.play() }
    }

    var speed by remember(player) { mutableFloatStateOf(1f) }
    var muted by remember(player) { mutableStateOf(false) }
    // App nos recentes ou em segundo plano: pausa (antes o áudio continuava tocando).
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(player, owner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_PAUSE || e == Lifecycle.Event.ON_STOP) { resume = false; player.pause() }
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    var pos by remember { mutableLongStateOf(0L) }
    var dur by remember { mutableLongStateOf(0L) }
    var buf by remember { mutableLongStateOf(0L) }
    var scrub by remember { mutableStateOf<Long?>(null) }
    var controls by remember { mutableStateOf(true) }
    var touch by remember { mutableIntStateOf(0) }

    LaunchedEffect(player) {
        while (true) {
            if (scrub == null) pos = player.currentPosition
            dur = player.duration.let { if (it == androidx.media3.common.C.TIME_UNSET) 0L else it }
            buf = player.bufferedPosition
            kotlinx.coroutines.delay(if (controls) 150L else 500L)
        }
    }
    // Esconde os controles depois de 3 s tocando (parado ou arrastando a barra, ficam à mostra).
    LaunchedEffect(controls, isPlaying, scrub != null, touch, menuOpen) {
        if (controls && isPlaying && scrub == null && !menuOpen) {
            kotlinx.coroutines.delay(3000)
            controls = false
        }
    }

    fun seekTo(ms: Long) {
        val t = ms.coerceIn(0L, if (dur > 0) dur else Long.MAX_VALUE)
        player.seekTo(t)
        pos = t
    }
    fun seekBy(delta: Long) = seekTo(player.currentPosition + delta)
    fun togglePlay() {
        if (ended) { player.seekTo(0); player.play() }
        else if (player.playWhenReady) player.pause() else player.play()
        touch++
    }

    // Feedback do duplo toque (“+10 s” / “−10 s”), somando se o usuário continuar tocando.
    var flashShow by remember { mutableStateOf(false) }
    var flashDir by remember { mutableIntStateOf(1) }
    var flashSec by remember { mutableIntStateOf(10) }
    var flashKey by remember { mutableIntStateOf(0) }
    var flashLast by remember { mutableLongStateOf(0L) }
    LaunchedEffect(flashKey) {
        if (flashKey > 0) { kotlinx.coroutines.delay(700); flashShow = false }
    }
    val onDouble: (Offset, androidx.compose.ui.unit.IntSize) -> Unit = { p, sz ->
        val dir = if (p.x > sz.width / 2f) 1 else -1
        val now = android.os.SystemClock.uptimeMillis()
        flashSec = if (flashShow && dir == flashDir && now - flashLast < 900) flashSec + 10 else 10
        flashDir = dir; flashLast = now; flashShow = true; flashKey++
        seekBy(dir * 10_000L)
    }

    var wasPlaying by remember { mutableStateOf(false) }
    var lastScrubSeek by remember { mutableLongStateOf(0L) }

    Box(Modifier.fillMaxSize()) {
        val lite = LocalLite.current
        val barBackdrop = rememberLayerBackdrop()
        ZoomBox(Modifier.fillMaxSize().then(if (lite) Modifier else Modifier.layerBackdrop(barBackdrop)), onTap = { if (embedded) { onTap(); controls = true } else controls = !controls; touch++ }, onDoubleTapAt = onDouble) {
            AndroidView(
                factory = { c -> (android.view.LayoutInflater.from(c).inflate(R.layout.player_texture, null) as PlayerView).apply { this.player = player; plainSubtitles() } },
                modifier = Modifier.fillMaxSize(),
            )
        }

        AnimatedVisibility(
            flashShow,
            Modifier.align(if (flashDir > 0) Alignment.CenterEnd else Alignment.CenterStart).padding(horizontal = 40.dp),
            enter = fadeIn(tween(80)), exit = fadeOut(tween(250)),
        ) {
            Column(
                Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.5f)).padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SkipIcon(flashDir > 0, Modifier.size(34.dp))
                Text(if (flashDir > 0) "+$flashSec s" else "−$flashSec s", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        AnimatedVisibility(if (embedded) chrome else controls, enter = fadeIn(tween(150)), exit = fadeOut(tween(250))) {
            Box(Modifier.fillMaxSize()) {
                if (!embedded) {
                    // Vídeo levemente escurecido enquanto os controles aparecem.
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.38f)))
                    Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(top + 96.dp)
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent))))
                    Row(
                        Modifier.align(Alignment.TopStart).fillMaxWidth().padding(top = top).height(56.dp).padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.height(44.dp).widthIn(min = 56.dp).videoGlass(if (lite) null else barBackdrop, Pill), contentAlignment = Alignment.Center) {
                            IconButton(onClick = onClose) { Icon(Ic.Back, null, tint = Color.White) }
                        }
                        Column(Modifier.padding(start = 10.dp, end = 16.dp)) {
                            Text(fmtLongDay(dateMs), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(fmtTime(dateMs), color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, maxLines = 1)
                        }
                    }
                }
                // Sem o botão grande do meio: pausar/continuar fica só na barra de baixo. Aqui sobra apenas o aviso de carregamento.
                if (buffering && !ended) CircularProgressIndicator(Modifier.align(Alignment.Center).size(44.dp), color = Color.White, strokeWidth = 3.dp)
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = if (embedded) bottom + LocalViewerPad.current.calculateBottomPadding() else bottom + 12.dp)) {
                    // Ações fixas acima da barra de progresso (mesmo estilo da foto).
                    CompositionLocalProvider(LocalGlassBackdrop provides (if (lite) null else barBackdrop)) { actions { menuOpen = it } }
                    val shown = scrub ?: pos
                    // ⏸  0:06  [━━━━──────]  -0:08  1×  🔊
                    VideoBarCapsule(if (lite) null else barBackdrop) {
                        IconButton(onClick = { togglePlay() }) {
                            Icon(if (isPlaying) Ic.Pause else Ic.Play, if (isPlaying) tr(R.string.pause) else tr(R.string.play), tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Text(fmtBarClock(shown), color = Color.White, fontSize = 14.sp, maxLines = 1)
                        VideoSeekBar(
                            position = pos, duration = dur,
                            onScrubStart = {
                                if (scrub == null) {
                                    wasPlaying = player.playWhenReady
                                    player.pause()
                                    player.setSeekParameters(androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC)
                                }
                                scrub = pos
                            },
                            onScrub = { t ->
                                scrub = t
                                val now = android.os.SystemClock.uptimeMillis()
                                if (now - lastScrubSeek > 120) { lastScrubSeek = now; player.seekTo(t) }
                            },
                            onScrubEnd = { t ->
                                player.setSeekParameters(androidx.media3.exoplayer.SeekParameters.EXACT)
                                seekTo(t)
                                scrub = null
                                if (wasPlaying) player.play()
                                touch++
                            },
                            modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                        )
                        Text(if (dur > 0) "-" + fmtBarClock(dur - shown) else "--:--", color = Color.White, fontSize = 14.sp, maxLines = 1)
                        TracksButton(player) { menuOpen = it; touch++ }
                        Box(
                            Modifier.padding(start = 6.dp).size(40.dp).clip(CircleShape).clickable {
                                speed = when (speed) { 1f -> 1.5f; 1.5f -> 2f; 2f -> 0.5f; else -> 1f }
                                player.setPlaybackSpeed(speed)
                                touch++
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                (if (speed % 1f == 0f) speed.toInt().toString() else speed.toString()) + "×",
                                color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                            )
                        }
                        IconButton(onClick = { muted = !muted; player.volume = if (muted) 0f else 1f; touch++ }) {
                            Icon(if (muted) Ic.VolumeOff else Ic.VolumeUp, if (muted) tr(R.string.unmute) else tr(R.string.mute), tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                    }
                }
                // Enquanto arrasta a barra: tempo grande no centro (acima do botão).
                scrub?.let { t ->
                    Text(
                        fmtClock(t), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.Center).offset(y = (-96).dp).clip(RoundedCornerShape(18.dp)).background(Color.Black.copy(alpha = 0.5f)).padding(horizontal = 22.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

/** Legenda sem a caixa preta: texto branco com contorno. */
private fun PlayerView.plainSubtitles() {
    val view = subtitleView ?: return
    view.setApplyEmbeddedStyles(false)
    view.setStyle(
        androidx.media3.ui.CaptionStyleCompat(
            android.graphics.Color.WHITE, android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT,
            androidx.media3.ui.CaptionStyleCompat.EDGE_TYPE_OUTLINE, android.graphics.Color.BLACK, null,
        )
    )
}

/** Botão de áudio e legenda: só aparece quando o vídeo tem mais de um áudio ou alguma legenda. */
@Composable
private fun TracksButton(player: ExoPlayer, onMenu: (Boolean) -> Unit) {
    var tracks by remember(player) { mutableStateOf(player.currentTracks) }
    DisposableEffect(player) {
        val listener = object : androidx.media3.common.Player.Listener {
            override fun onTracksChanged(t: androidx.media3.common.Tracks) { tracks = t }
        }
        player.addListener(listener)
        tracks = player.currentTracks
        onDispose { player.removeListener(listener) }
    }
    val audios = tracks.groups.filter { it.type == androidx.media3.common.C.TRACK_TYPE_AUDIO && it.isSupported }
    val texts = tracks.groups.filter { it.type == androidx.media3.common.C.TRACK_TYPE_TEXT && it.isSupported }
    if (audios.size < 2 && texts.isEmpty()) return
    var open by remember { mutableStateOf(false) }
    fun show(v: Boolean) { open = v; onMenu(v) }
    fun name(g: androidx.media3.common.Tracks.Group, i: Int): String {
        val f = g.getTrackFormat(0)
        val lang = f.language?.takeIf { it != "und" }?.let { java.util.Locale.forLanguageTag(it).displayLanguage }
        return listOfNotNull(lang, f.label).distinct().joinToString(" · ").ifBlank { "${i + 1}" }
    }
    fun pick(type: Int, g: androidx.media3.common.Tracks.Group?) {
        val b = player.trackSelectionParameters.buildUpon().clearOverridesOfType(type).setTrackTypeDisabled(type, g == null)
        if (g != null) b.setOverrideForType(androidx.media3.common.TrackSelectionOverride(g.mediaTrackGroup, 0))
        player.trackSelectionParameters = b.build()
        show(false)
    }
    Box {
        Box(Modifier.size(40.dp).clip(CircleShape).clickable { show(true) }, contentAlignment = Alignment.Center) {
            Text("CC", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        // Deslocamento grande de propósito: não cabendo, o menu encosta na borda direita da tela.
        DropdownMenu(expanded = open, onDismissRequest = { show(false) }, offset = androidx.compose.ui.unit.DpOffset(600.dp, 0.dp)) {
            if (audios.size > 1) {
                Text(tr(R.string.audio), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                audios.forEachIndexed { i, g ->
                    DropdownMenuItem(text = { Text((if (g.isSelected) "✓ " else "") + name(g, i)) }, onClick = { pick(androidx.media3.common.C.TRACK_TYPE_AUDIO, g) })
                }
            }
            if (texts.isNotEmpty()) {
                Text(tr(R.string.subtitles), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                DropdownMenuItem(
                    text = { Text((if (texts.none { it.isSelected }) "✓ " else "") + tr(R.string.off)) },
                    onClick = { pick(androidx.media3.common.C.TRACK_TYPE_TEXT, null) },
                )
                texts.forEachIndexed { i, g ->
                    DropdownMenuItem(text = { Text((if (g.isSelected) "✓ " else "") + name(g, i)) }, onClick = { pick(androidx.media3.common.C.TRACK_TYPE_TEXT, g) })
                }
            }
        }
    }
}

/** Seta circular com “10” (voltar/avançar 10 s), desenhada em Canvas. */
@Composable
private fun SkipIcon(forward: Boolean, modifier: Modifier = Modifier, tint: Color = Color.White) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = 2.2.dp.toPx()
            val pad = sw / 2 + 3.dp.toPx()
            val tl = Offset(pad, pad + 2.dp.toPx())
            val sz = Size(size.width - 2 * pad, size.width - 2 * pad)
            // Arco de 270° que começa às 12h e abre no quadrante de cima do lado da seta.
            if (forward) drawArc(tint, -90f, -270f, false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
            else drawArc(tint, -90f, 270f, false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
            val cx = size.width / 2f
            val ty = tl.y
            val a = 4.5.dp.toPx()
            val dx = if (forward) a else -a
            val head = Path().apply {
                moveTo(cx + dx, ty)
                lineTo(cx, ty - a)
                lineTo(cx, ty + a)
                close()
            }
            drawPath(head, tint)
        }
        Text("10", color = tint, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp))
    }
}

/**
 * Barra de progresso do player: trilho cinza arredondado, parte tocada em branco e um marcador
 * vertical fino na posição atual. Toque pula direto; arrastar dá prévia do quadro.
 */
@Composable
private fun VideoSeekBar(
    position: Long, duration: Long,
    onScrubStart: () -> Unit, onScrub: (Long) -> Unit, onScrubEnd: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var drag by remember { mutableStateOf<Float?>(null) }
    val dur = duration.coerceAtLeast(1L)
    val frac = (drag ?: (position.toFloat() / dur)).coerceIn(0f, 1f)
    val active = drag != null
    val trackH by animateDpAsState(if (active) 10.dp else 5.dp, tween(120), label = "sbh")
    val inset = 4.dp
    Box(
        modifier.height(40.dp)
            .pointerInput(duration) {
                if (duration <= 0) return@pointerInput
                val pad = inset.toPx()
                detectTapGestures { p ->
                    val fr = ((p.x - pad) / (size.width - 2 * pad)).coerceIn(0f, 1f)
                    onScrubStart()
                    onScrubEnd((fr * duration).toLong())
                }
            }
            .pointerInput(duration) {
                if (duration <= 0) return@pointerInput
                val pad = inset.toPx()
                fun fr(x: Float) = ((x - pad) / (size.width - 2 * pad)).coerceIn(0f, 1f)
                detectHorizontalDragGestures(
                    onDragStart = { o -> drag = fr(o.x); onScrubStart(); onScrub((drag!! * duration).toLong()) },
                    onHorizontalDrag = { ch, _ -> ch.consume(); val x = fr(ch.position.x); drag = x; onScrub((x * duration).toLong()) },
                    onDragEnd = { val x = drag ?: 0f; drag = null; onScrubEnd((x * duration).toLong()) },
                    onDragCancel = { val x = drag ?: 0f; drag = null; onScrubEnd((x * duration).toLong()) },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val pad = inset.toPx()
            val w = size.width - 2 * pad
            val cy = size.height / 2f
            val h = trackH.toPx()
            val r = androidx.compose.ui.geometry.CornerRadius(h / 2f, h / 2f)
            // trilho cinza
            drawRoundRect(Color(0xFF7A7A7A), Offset(pad, cy - h / 2f), Size(w, h), r)
            // parte tocada (branca)
            val px = pad + w * frac
            if (px > pad) drawRoundRect(Color.White, Offset(pad, cy - h / 2f), Size(px - pad, h), r)
        }
    }
}

/**
 * Anel de download: arco que enche conforme o progresso (0..1) com a porcentagem no centro.
 * Com [progress] nulo ou 0 gira sozinho (indeterminado) e o ícone de download pulsa.
 */
@Composable
private fun DownloadRing(progress: Float?, label: String, modifier: Modifier = Modifier) {
    val target = (progress ?: 0f).coerceIn(0f, 1f)
    val anim by animateFloatAsState(target, tween(350), label = "ring")
    val inf = rememberInfiniteTransition(label = "ringspin")
    val spin by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(1100, easing = LinearEasing)), label = "spin")
    val pulse by inf.animateFloat(0.45f, 1f, infiniteRepeatable(tween(850), RepeatMode.Reverse), label = "pulse")
    val accent = MaterialTheme.colorScheme.primary
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val sw = 6.dp.toPx()
                val tl = Offset(sw / 2, sw / 2)
                val sz = Size(size.width - sw, size.height - sw)
                drawArc(Color.White.copy(alpha = 0.14f), 0f, 360f, false, tl, sz, style = Stroke(sw))
                if (target <= 0f) drawArc(accent, spin, 90f, false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
                else drawArc(accent, -90f, 360f * anim, false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
            }
            if (target > 0f) Text("${(anim * 100).toInt()}%", color = Color.White, fontSize = 22.sp)
            else Icon(Ic.Download, null, tint = Color.White.copy(alpha = pulse), modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(label, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

// ======================================================================
// Arquivos (pastas virtuais)
// ======================================================================

/** Quantos arquivos recentes aparecem na tela inicial de Arquivos antes do tr("Ver tudo", "See all"). */
private const val RECENT_FILES = 6

private enum class SortBy {
    Date, Name, Size, Type, Shuffle;
    val label: String get() = when (this) { Date -> tr(R.string.date); Name -> tr(R.string.name); Size -> tr(R.string.size); Type -> tr(R.string.type); Shuffle -> tr(R.string.shuffled) }
}

private class FolderEntry(val name: String, var count: Int = 0, var date: Int = 0, var size: Long = 0L, val path: String = "") {
    /** Filhos diretos (arquivos soltos nesta pasta + subpastas). Data e tamanho continuam somando tudo. */
    val kids = HashSet<String>()
    fun addFile(id: Long) { kids.add("f$id"); count = kids.size }
    fun addSub(name: String) { if (name.isNotEmpty()) { kids.add("d$name"); count = kids.size } }
}


private fun allFolderPaths(items: List<VaultItem>, extra: Set<String> = emptySet()): List<String> {
    val set = LinkedHashSet<String>()
    for (e in extra) {
        var q = ""
        for (seg in e.split('/').filter { it.isNotEmpty() }) { q = "$q/$seg"; set.add(q) }
    }
    for (x in items) {
        if (x.folder.isEmpty()) continue
        var p = ""
        for (seg in x.folder.split('/').filter { it.isNotEmpty() }) { p = "$p/$seg"; set.add(p) }
    }
    return set.sortedBy { it.lowercase() }
}

/** Tipo para "apenas iguais aos selecionados": extensão do nome (ou o MIME quando não há). */
private fun similarKey(f: VaultItem): String = f.name.substringAfterLast('.', "").lowercase().ifEmpty { f.mime }

private fun fileKind(f: VaultItem): String {
    val ext = f.name.substringAfterLast('.', "").lowercase()
    return when {
        f.isVideo -> tr(R.string.video)
        f.isImage -> tr(R.string.image)
        ext in setOf("zip", "rar", "7z", "tar", "gz") -> tr(R.string.archive)
        ext in setOf("xls", "xlsx", "csv", "ods") -> tr(R.string.spreadsheet)
        ext in setOf("mp3", "m4a", "wav", "flac", "ogg", "aac") || f.mime.startsWith("audio/") -> tr(R.string.audio)
        ext in setOf("pdf", "doc", "docx", "txt", "odt", "rtf", "ppt", "pptx") -> tr(R.string.document)
        ext == "apk" -> tr(R.string.app)
        else -> tr(R.string.file)
    }
}

/** Formatador criado uma vez só (java.time é seguro entre threads). */
private val uploadTimeFmt: java.time.format.DateTimeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm")

/** Hora do envio ("20:02") no fuso local do aparelho. */
private fun fmtUploadTime(sec: Int): String =
    java.time.Instant.ofEpochSecond(sec.toLong()).atZone(java.time.ZoneId.systemDefault()).format(uploadTimeFmt)

/** "14 de dez." (e "14 de dez. de 2025" quando não é do ano atual). */
private fun fmtFileDate(sec: Int): String {
    val d = java.util.Date(sec * 1000L)
    val sameYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) == java.util.Calendar.getInstance().apply { time = d }.get(java.util.Calendar.YEAR)
    val loc = java.util.Locale.getDefault()
    var m = java.text.SimpleDateFormat("MMM", loc).format(d)
    if (!m.endsWith(".")) m += "."
    val day = java.text.SimpleDateFormat("dd", loc).format(d)
    return if (sameYear) tr(R.string.date_short, day, m) else tr(R.string.date_short_year, day, m, java.text.SimpleDateFormat("yyyy", loc).format(d))
}

@Composable
internal fun FolderCard(name: String, sub: String, cover: VaultItem?, vault: Vault, modifier: Modifier, fav: Boolean, selected: Boolean, onLong: () -> Unit, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier.height(100.dp).clip(shape).background(if (selected) cs.primary.copy(alpha = 0.22f) else cs.surfaceContainer)
            .border(if (selected) 2.dp else 1.dp, if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.7f), shape)
            .combinedClickable(onClick = onClick, onLongClick = onLong),
    ) {
        if (cover != null) {
            // Capa escolhida pelo usuário: preenche o card; o degradê embaixo garante a leitura do texto.
            Thumb(cover, vault, Modifier.fillMaxSize())
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.7f)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)))),
            )
        } else {
            Icon(Ic.Folder, null, tint = cs.primary, modifier = Modifier.align(Alignment.TopStart).padding(start = 14.dp, top = 14.dp).size(26.dp))
        }
        if (fav) Icon(Ic.Star, tr(R.string.favorite_3), tint = Color(0xFFFFC857), modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(20.dp))
        Column(Modifier.align(Alignment.BottomStart).padding(start = 14.dp, end = 10.dp, bottom = 12.dp)) {
            Text(name, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = if (cover != null) Color.White else cs.onSurface)
            Text(sub, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = if (cover != null) Color.White.copy(alpha = 0.8f) else cs.onSurfaceVariant)
        }
    }
}

/** Corta o nome no meio ("Itoko Onee-Chan…ap 15.zip"): mantém o começo e o final (extensão) visíveis. */
private fun midCut(name: String, max: Int): String {
    if (name.length <= max || max < 10) return name
    val tail = (name.substringAfterLast('.', "").length + 1 + 6).coerceAtMost(max / 2)
    val head = max - tail - 1
    return name.take(head).trimEnd() + "…" + name.takeLast(tail).trimStart()
}

/** Arquivo em grade (nomes longos aparecem em várias linhas); o número de colunas muda com o gesto de pinça. */
@Composable
internal fun CloudFileCard(
    f: VaultItem, vault: Vault, selected: Boolean, selecting: Boolean, cols: Int,
    onLong: () -> Unit, onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val kind = fileKind(f)
    val ext = f.name.substringAfterLast('.', "").uppercase().takeIf { it.isNotEmpty() && it.length <= 5 } ?: kind
    val nameSp = when { cols <= 2 -> 14.sp; cols == 3 -> 13.sp; cols <= 5 -> 11.sp; else -> 10.sp }
    val lines = 2
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (selected) cs.primary.copy(alpha = 0.22f) else cs.surfaceContainer)
            .combinedClickable(onClick = onClick, onLongClick = onLong),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).background(cs.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            if (f.isMedia) Thumb(f, vault, Modifier.fillMaxSize())
            else FileArt(f, vault, Modifier.fillMaxSize(0.55f))
            Box(
                Modifier.align(Alignment.BottomEnd).padding(4.dp).size(if (cols >= 5) 16.dp else 22.dp).clip(CircleShape).background(Color(0xFF26272B)),
                contentAlignment = Alignment.Center,
            ) { Icon(Ic.Cloud, null, tint = cs.primary, modifier = Modifier.size(if (cols >= 5) 10.dp else 14.dp)) }
            if (f.fileFav) Icon(Ic.Star, tr(R.string.favorite), tint = Color(0xFFFFC857), modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(if (cols >= 5) 14.dp else 20.dp))
        }
        Column(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(midCut(f.name, when { cols <= 2 -> 40; cols == 3 -> 30; cols <= 5 -> 22; else -> 16 }), fontSize = nameSp, lineHeight = nameSp * 1.2f, minLines = lines, maxLines = lines, overflow = TextOverflow.Ellipsis)
            if (cols <= 5) Text(ext + " • " + fmtSize(f.size), fontSize = 11.sp, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
internal fun CloudFileRow(
    f: VaultItem, vault: Vault, selected: Boolean, selecting: Boolean, showFolder: Boolean,
    onLong: () -> Unit, compact: Boolean = false, zoom: Int = 1, onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val kind = fileKind(f)
    val ext = f.name.substringAfterLast('.', "").uppercase().takeIf { it.isNotEmpty() && it.length <= 5 } ?: kind
    Column(Modifier.fillMaxWidth().then(if (selected) Modifier.padding(horizontal = 6.dp, vertical = 1.dp).clip(RoundedCornerShape(14.dp)).background(cs.primary.copy(alpha = 0.18f)) else Modifier)) {
        Row(
            Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLong).padding(start = 16.dp, end = 4.dp, top = if (compact) 6.dp else 12.dp, bottom = if (compact) 6.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Bloco do ícone: quadrado escuro arredondado + selo de nuvem no canto (o arquivo está na nuvem).
            Box(Modifier.size((if (compact) 32 else 44).dp + (zoom * 6).dp)) {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(if (compact) 9.dp else 12.dp)).background(cs.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                    if (f.isMedia) Thumb(f, vault, Modifier.fillMaxSize())
                    else FileArt(f, vault, Modifier.fillMaxSize(0.78f))
                }
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 5.dp, y = 5.dp).size(if (compact) 17.dp else 21.dp).clip(CircleShape).background(Color(0xFF26272B)),
                    contentAlignment = Alignment.Center,
                ) { Icon(Ic.Cloud, null, tint = Color(0xFFB9BDC6), modifier = Modifier.size(if (compact) 11.dp else 14.dp)) }
                // Favorito (favorito de arquivo): estrela no canto superior direito. Só indica; favoritar/desfavoritar é segurando a linha.
                if (f.fileFav) {
                    Icon(Ic.Star, tr(R.string.favorite), tint = Color(0xFFFFC857), modifier = Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-8).dp).size(20.dp))
                }
            }
            Spacer(Modifier.width(if (compact) 14.dp else 18.dp))
            Column(Modifier.weight(1f)) {
                Text(midCut(f.name, (if (compact) 44 else 38) - zoom * 3), fontSize = ((if (compact) 13 else 15) + zoom).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                // Data + hora do envio no fuso do aparelho; guardada por item (não reformata a cada quadro).
                val sent = remember(f.date) { fmtFileDate(f.date) + " " + fmtUploadTime(f.date) }
                Text(
                    ext + " • " + fmtSize(f.size) + " • " + sent +
                        (if (f.parts.isNotEmpty()) tr(R.string.in_parts) else "") + (if (showFolder && f.folder.isNotEmpty()) " • ${f.folder}" else ""),
                    fontSize = ((if (compact) 11 else 12) + zoom / 2).sp, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
        }
        HorizontalDivider(Modifier.padding(start = (if (compact) 62 else 76).dp + (zoom * 6).dp), color = cs.outlineVariant.copy(alpha = 0.6f))
    }
}

@Composable
fun FilesScreen(vault: Vault, hz: HazeState, chrome: ChromeState, prefs: Prefs, onRefresh: () -> Unit) {
    val gridState = rememberLazyGridState()
    val chromeConn = remember(chrome) { chrome.connection() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val all by vault.items.collectAsState()
    val loading by vault.loading.collectAsState()
    val covers by vault.folderCovers.collectAsState()
    val byId = remember(all) { all.associateBy { it.msgId } }
    var coverFolder by remember { mutableStateOf<String?>(null) }
    val folderFavs by vault.folderFavs.collectAsState()
    var favView by rememberSaveable { mutableStateOf(false) } // tela "Favoritos" da aba Arquivos
    var pdf by remember { mutableStateOf<VaultItem?>(null) }
    var path by rememberSaveable { mutableStateOf("") }
    var fq by chrome::filesQuery
    // Lembra como o usuário deixou: lista/grade, ordenação e sentido.
    var sort by remember { mutableStateOf(SortBy.values().getOrElse(prefs.filesSort) { SortBy.Date }) }
    var asc by remember { mutableStateOf(prefs.filesAsc) }
    var shuffleSeed by remember { mutableIntStateOf(0) }
    var compact by remember { mutableStateOf(false) }
    var grid by remember { mutableStateOf(false) }
    var lzoom by remember { mutableIntStateOf(1) } // zoom das linhas da lista (0..3) // arquivos em lista ou grade (pinça muda as colunas)
    var flat by rememberSaveable { mutableStateOf(false) }       // mostrar todas as pastas (inclui subpastas)
    var allFolders by rememberSaveable { mutableStateOf(false) } // "Ver todas": cartões em grade em vez de uma fileira
    var allFiles by rememberSaveable { mutableStateOf(false) }   // tr("Ver tudo", "See all"): todos os arquivos da tela inicial, não só os recentes
    var fcols by remember { mutableIntStateOf(3) }
    // Estilo e zoom lembrados por local (cada pasta e a tela de Favoritos têm o seu).
    val viewKey = if (favView && path.isEmpty()) "fav" else "p$path"
    var viewLoaded by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(viewKey) {
        val v = prefs.viewFor(viewKey)
        compact = (v?.get(0) ?: 1) == 0; grid = (v?.get(0) ?: 1) == 2
        lzoom = (v?.get(1) ?: 1).coerceIn(0, 3); fcols = (v?.get(2) ?: 3).coerceIn(2, 7)
        viewLoaded = viewKey
    }
    LaunchedEffect(compact, grid, lzoom, fcols) {
        if (viewLoaded == viewKey) prefs.setViewFor(viewKey, intArrayOf(if (grid) 2 else if (compact) 0 else 1, lzoom, fcols))
    }
    LaunchedEffect(sort, asc) { prefs.filesSort = sort.ordinal; prefs.filesAsc = asc }
    val haptic = LocalHapticFeedback.current
    var sel by remember { mutableStateOf(setOf<Long>()) }
    var deletingSel by remember { mutableStateOf(false) }
    var taggingSel by remember { mutableStateOf(false) }
    // Modo destino (como no MiXplorer): depois de Mover/Copiar, navega livre pelas pastas e confirma no destino atual.
    var paste by remember { mutableStateOf<Pair<Boolean, List<VaultItem>>?>(null) }
    var renameItem by remember { mutableStateOf<VaultItem?>(null) }
    var infoItem by remember { mutableStateOf<VaultItem?>(null) }
    val pull = rememberPullToRefreshState()
    var selected by remember { mutableStateOf<VaultItem?>(null) }
    var menu by remember { mutableStateOf(false) }
    var sortMenu by remember { mutableStateOf(false) }
    var newFolder by remember { mutableStateOf(false) }
    // Pastas (inclusive vazias) vivem no Telegram, num registro hv1 por pasta.
    val extra by vault.publicFolders.collectAsState(emptySet())
    var selFolders by remember { mutableStateOf(setOf<String>()) } // pastas selecionadas (segurar uma pasta)
    var moveItem by remember { mutableStateOf<VaultItem?>(null) }
    var pasteFolders by remember { mutableStateOf<List<String>?>(null) } // pastas esperando o destino (mesmo fluxo de mover arquivos)
    var delItem by remember { mutableStateOf<VaultItem?>(null) }
    var delFolders by remember { mutableStateOf<List<String>?>(null) }
    var renFolder by remember { mutableStateOf<String?>(null) }
    var viewer by remember { mutableStateOf<Pair<List<VaultItem>, Int>?>(null) }
    var player by remember { mutableStateOf<VaultItem?>(null) }

    BackHandler(enabled = fq.isNotEmpty()) { fq = "" }
    BackHandler(enabled = fq.isEmpty() && favView && path.isEmpty()) { favView = false }
    BackHandler(enabled = fq.isEmpty() && path.isNotEmpty()) { path = path.substringBeforeLast('/') }
    var seenHome by remember { mutableIntStateOf(chrome.filesHome) }
    LaunchedEffect(chrome.filesHome) {
        if (chrome.filesHome != seenHome) {
            seenHome = chrome.filesHome
            path = ""; fq = ""; sel = emptySet(); selFolders = emptySet(); favView = false
        }
    }

    val listKey = "$path|$fq|$flat|$favView"
    val listing by produceState(Triple("", emptyList<FolderEntry>(), emptyList<VaultItem>()), all, path, sort, asc, shuffleSeed, extra, fq, flat, favView, folderFavs) {
        value = withContext(Dispatchers.Default) {
            val inFiles = all.filter { it.folder.isNotEmpty() || !it.showInGallery }
            val prefix = if (path.isEmpty()) "/" else "$path/"
            val folders = LinkedHashMap<String, FolderEntry>()
            val files = ArrayList<VaultItem>()
            val tokens = fq.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
            // Cada arquivo soma em todas as pastas acima dele; só é montado se alguma visão precisar.
            val index by lazy {
                val map = HashMap<String, FolderEntry>()
                fun at(p: String) = map.getOrPut(p) { FolderEntry(p.substringAfterLast('/'), path = p) }
                for (x in inFiles) {
                    var p = x.folder
                    var child: String? = null
                    while (p.isNotEmpty()) {
                        val fe = at(p)
                        val c = child
                        if (c == null) fe.addFile(x.msgId) else fe.addSub(c)
                        if (x.sentAt > fe.date) fe.date = x.sentAt
                        fe.size += x.size
                        child = p.substringAfterLast('/')
                        p = p.substringBeforeLast('/', "")
                    }
                }
                for (e in extra) {
                    var p = e
                    while (p.substringBeforeLast('/', "").isNotEmpty()) {
                        at(p.substringBeforeLast('/')).addSub(p.substringAfterLast('/'))
                        p = p.substringBeforeLast('/')
                    }
                }
                map
            }
            fun entry(fp: String): FolderEntry = index[fp] ?: FolderEntry(fp.substringAfterLast('/'), path = fp)
            if (tokens.isEmpty() && favView && path.isEmpty()) {
                // Favoritos de Arquivos: só o que foi favoritado aqui (pastas e arquivos de qualquer nível).
                for (fp in allFolderPaths(all, extra)) if (fp in folderFavs) folders[fp] = entry(fp)
                for (x in inFiles) if (x.fileFav) files.add(x)
            } else if (tokens.isEmpty() && flat) {
                // Todas as pastas (qualquer nível) de uma vez; arquivos soltos só os do nível atual.
                for (x in inFiles) if (x.folder == path) files.add(x)
                for (fp in allFolderPaths(all, extra)) if (path.isEmpty() || fp.startsWith("$path/")) folders[fp] = entry(fp)
            } else if (tokens.isNotEmpty()) {
                // Pesquisa em TODAS as pastas e subpastas: nome do arquivo, caminho da pasta e etiquetas.
                val ds = dateSpec(fq)
                for (x in inFiles) {
                    val hay = (x.name + " " + x.folder + " " + x.labels).lowercase()
                    if ((ds != null && dateMatches(ds, x.date)) || tokens.all { hay.contains(it) }) files.add(x)
                }
                for (fp in allFolderPaths(all, extra)) {
                    val last = fp.substringAfterLast('/').lowercase()
                    if (tokens.all { last.contains(it) }) folders[fp] = entry(fp)
                }
            } else {
            for (x in inFiles) {
                if (x.folder == path) files.add(x)
                else if (x.folder.startsWith(prefix)) {
                    val seg = x.folder.removePrefix(prefix).substringBefore('/')
                    val fe = folders.getOrPut(seg) { FolderEntry(seg) }
                    val rest = x.folder.removePrefix(prefix).substringAfter('/', "")
                    if (rest.isEmpty()) fe.addFile(x.msgId) else fe.addSub(rest.substringBefore('/'))
                    if (x.sentAt > fe.date) fe.date = x.sentAt
                    fe.size += x.size
                }
            }
            for (e in extra) if (e.startsWith(prefix)) {
                val seg = e.removePrefix(prefix).substringBefore('/')
                val fe = folders.getOrPut(seg) { FolderEntry(seg) }
                val rest = e.removePrefix(prefix).substringAfter('/', "")
                if (rest.isNotEmpty()) fe.addSub(rest.substringBefore('/'))
            }
            }
            val cmp: Comparator<VaultItem> = when (sort) {
                SortBy.Date -> compareBy<VaultItem> { it.sentAt }
                SortBy.Name -> compareBy<VaultItem> { it.name.lowercase() }
                SortBy.Size -> compareBy<VaultItem> { it.size }
                SortBy.Type -> compareBy<VaultItem> { it.name.substringAfterLast('.', "").lowercase() }.thenBy { it.name.lowercase() }
                SortBy.Shuffle -> compareBy<VaultItem> { it.date }
            }
            val sorted = if (sort == SortBy.Shuffle) files.shuffled(kotlin.random.Random(shuffleSeed)) else files.sortedWith(if (asc) cmp else cmp.reversed())
            val fcmp: Comparator<FolderEntry> = when (sort) {
                SortBy.Date -> compareBy<FolderEntry> { it.date }
                SortBy.Name -> compareBy<FolderEntry> { it.name.lowercase() }
                SortBy.Size -> compareBy<FolderEntry> { it.size }
                SortBy.Type, SortBy.Shuffle -> compareBy<FolderEntry> { it.name.lowercase() }
            }
            Triple(listKey, if (sort == SortBy.Shuffle) folders.values.shuffled(kotlin.random.Random(shuffleSeed)) else folders.values.sortedWith(if (asc) fcmp else fcmp.reversed()), sorted)
        }
    }
    // Enquanto a lista da pasta nova não fica pronta, não mostra a da pasta anterior (era isso que piscava no fundo).
    val stale = listing.first.substringBefore('|') != path
    val folders = if (stale) emptyList() else listing.second
    val files = if (stale) emptyList() else listing.third
    SideEffect { chrome.filesCount = folders.size + files.size }
    val folderMode = selFolders.isNotEmpty()
    val selecting = sel.isNotEmpty() || folderMode
    val inFav = favView && path.isEmpty() // dentro de uma pasta aberta a partir dos Favoritos a tela volta a ser a normal
    SideEffect { chrome.selecting = selecting }
    DisposableEffect(Unit) { onDispose { chrome.selecting = false } }
    val selItems = remember(files, sel) { files.filter { it.msgId in sel } }
    val selTotal = remember(selItems) { selItems.sumOf { it.size } }
    LaunchedEffect(path) { sel = emptySet(); selFolders = emptySet() }
    BackHandler(enabled = selecting) { sel = emptySet(); selFolders = emptySet() }
    fun toggleSel(id: Long) { sel = if (id in sel) sel - id else sel + id }
    fun toggleFolder(fp: String) { selFolders = if (fp in selFolders) selFolders - fp else selFolders + fp }
    val cs = MaterialTheme.colorScheme
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    fun open(f: VaultItem) {
        if (selecting) { if (!folderMode) toggleSel(f.msgId); return }
        when {
            f.isVideo -> player = f
            f.isImage -> {
                val imgs = files.filter { it.isImage }
                viewer = imgs to imgs.indexOfFirst { it.msgId == f.msgId }.coerceAtLeast(0)
            }
            f.isPdf() -> pdf = f
            else -> selected = f
        }
    }

    // Mesmo tratamento da Galeria: o indicador é liberado mesmo que o recarregamento não comece ou termine rápido demais.
    var pulledF by remember { mutableStateOf(false) }
    LaunchedEffect(pulledF) { if (pulledF) { delay(800); pulledF = false } }
    val refreshingF = loading || pulledF
    PullToRefreshBox(
        isRefreshing = refreshingF, onRefresh = { pulledF = true; onRefresh() }, state = pull, modifier = Modifier.fillMaxSize(),
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pull, isRefreshing = refreshingF,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = top + 8.dp),
            )
        },
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (grid) fcols else 1),
            state = gridState,
            modifier = Modifier.fillMaxSize().nestedScroll(chromeConn).vaultHazeSource(hz).pinchFiles({ grid }, { if (grid) fcols else lzoom }) { z -> if (grid) fcols = z else lzoom = z },
            contentPadding = PaddingValues(top = top + 12.dp, bottom = bottom + 170.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(Modifier.height(if (chrome.dlButton) 68.dp else 4.dp)) // o botão de downloads flutua no canto superior
            }
            // ---------- tela Favoritos: voltar + título ----------
            if (favView && path.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { favView = false }) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
                        Text(tr(R.string.favorites), fontSize = 24.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    }
                }
            }
            // ---------- dentro de uma pasta: voltar + nome ----------
            if (path.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { path = path.substringBeforeLast('/'); fq = "" }) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
                        Text(path.substringAfterLast('/'), fontSize = 24.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        // Somado em segundo plano; o par (pasta, total) evita mostrar o peso da pasta anterior.
                        val folderSize by produceState<Pair<String, Long>?>(null, all, path) {
                            val p = path
                            value = p to withContext(Dispatchers.Default) { all.filter { it.folder == p || it.folder.startsWith("$p/") }.sumOf { it.size } }
                        }
                        Text(folderSize?.takeIf { it.first == path }?.let { fmtSize(it.second) }.orEmpty(), fontSize = 13.sp, color = cs.onSurfaceVariant, maxLines = 1, softWrap = false, modifier = Modifier.padding(start = 10.dp, top = 4.dp))
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val segs = path.split("/").filter { it.isNotEmpty() }
                    val crumbScroll = rememberScrollState()
                    LaunchedEffect(path) { crumbScroll.animateScrollTo(crumbScroll.maxValue) }
                    Row(Modifier.fillMaxWidth().horizontalScroll(crumbScroll).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(tr(R.string.files_2), fontSize = 13.sp, color = cs.primary, maxLines = 1, softWrap = false,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { path = ""; fq = "" }.padding(horizontal = 8.dp, vertical = 6.dp))
                        segs.forEachIndexed { i, seg ->
                            Text("›", fontSize = 13.sp, color = cs.onSurfaceVariant)
                            val last = i == segs.lastIndex
                            Text(seg, fontSize = 13.sp, color = if (last) cs.onSurface else cs.primary, maxLines = 1, softWrap = false,
                                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = !last) { path = "/" + segs.take(i + 1).joinToString("/"); fq = "" }
                                    .padding(horizontal = 8.dp, vertical = 6.dp))
                        }
                    }
                }
            }
            // ---------- busca (com o espaço usado) + ordem ----------
            item(span = { GridItemSpan(maxLineSpan) }) {
                val kb = LocalSoftwareKeyboardController.current
                // Raiz: soma de todos os arquivos. Dentro de uma pasta, o peso fica ao lado do nome dela.
                val used by produceState(lastFilesUsed, all) {
                    value = withContext(Dispatchers.Default) { all.filter { it.folder.isNotEmpty() || !it.showInGallery }.sumOf { it.size } }
                    lastFilesUsed = value
                }
                Column {
                AnimatedVisibility(!selecting) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp).height(56.dp)
                        .clip(Pill).background(cs.surfaceContainer).border(1.dp, cs.outlineVariant.copy(alpha = 0.8f), Pill).padding(start = 18.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Ic.Search, null, tint = cs.onSurfaceVariant)
                    Spacer(Modifier.width(12.dp))
                    BasicTextField(
                        value = fq,
                        onValueChange = { fq = it },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = cs.onSurface, fontSize = 17.sp),
                        cursorBrush = SolidColor(cs.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { kb?.hide() }),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (fq.isEmpty()) Text(tr(R.string.search_files), color = cs.onSurfaceVariant, fontSize = 17.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                inner()
                            }
                        },
                    )
                    if (fq.isNotEmpty()) IconButton(onClick = { fq = "" }, modifier = Modifier.size(36.dp)) { Icon(Ic.Close, tr(R.string.clear), tint = cs.onSurfaceVariant) }
                    Box(Modifier.width(1.dp).height(28.dp).background(cs.outlineVariant))
                    Box {
                        Row(
                            Modifier.clip(Pill).clickable { sortMenu = true }.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (sort == SortBy.Date) tr(R.string.recent) else sort.label, fontSize = 15.sp)
                        }
                        GlassMenu(sortMenu, { sortMenu = false }) {
                            val sortOpts = listOf(
                                Triple("AZ", tr(R.string.name_a_z), SortBy.Name to true), Triple("ZA", tr(R.string.name_z_a), SortBy.Name to false),
                                Triple("", tr(R.string.size_smallest), SortBy.Size to true), Triple("", tr(R.string.size_largest), SortBy.Size to false),
                                Triple("", tr(R.string.date_oldest), SortBy.Date to true), Triple("", tr(R.string.date_newest), SortBy.Date to false),
                            )
                            sortOpts.forEachIndexed { i, (ic, label, v) ->
                                val on = sort == v.first && asc == v.second
                                val tint = if (on) cs.primary else cs.onSurfaceVariant
                                DropdownMenuItem(
                                    modifier = Modifier.height(40.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    leadingIcon = {
                                        Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                                            when (i) {
                                                2 -> Icon(Ic.SortSmall, null, tint = tint, modifier = Modifier.size(20.dp))
                                                3 -> Icon(Ic.SortBig, null, tint = tint, modifier = Modifier.size(20.dp))
                                                4 -> Icon(Ic.History, null, tint = tint, modifier = Modifier.size(20.dp))
                                                5 -> Icon(Ic.Schedule, null, tint = tint, modifier = Modifier.size(20.dp))
                                                else -> Text(ic, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = tint)
                                            }
                                        }
                                    },
                                    text = { Text(label, fontSize = 14.sp, color = if (on) cs.primary else cs.onSurface) },
                                    onClick = { sort = v.first; asc = v.second; sortMenu = false },
                                )
                            }
                        }
                    }
                    Text(if (asc) "↑" else "↓", fontSize = 20.sp, modifier = Modifier.clip(CircleShape).clickable { asc = !asc }.padding(horizontal = 10.dp, vertical = 6.dp))
                    Box {
                        var viewMenu by remember { mutableStateOf(false) }
                        Text(if (grid) "▦" else "☰", fontSize = 20.sp, modifier = Modifier.clip(CircleShape).clickable { viewMenu = true }.padding(horizontal = 10.dp, vertical = 6.dp))
                        GlassMenu(viewMenu, { viewMenu = false }) {
                            DropdownMenuItem(modifier = Modifier.height(40.dp), contentPadding = PaddingValues(horizontal = 14.dp), text = { Text(fontSize = 14.sp, text = (if (!grid && compact) "✓ " else "") + tr(R.string.compact)) }, onClick = { grid = false; compact = true; viewMenu = false })
                            DropdownMenuItem(modifier = Modifier.height(40.dp), contentPadding = PaddingValues(horizontal = 14.dp), text = { Text(fontSize = 14.sp, text = (if (!grid && !compact) "✓ " else "") + tr(R.string.detailed)) }, onClick = { grid = false; compact = false; viewMenu = false })
                            DropdownMenuItem(modifier = Modifier.height(40.dp), contentPadding = PaddingValues(horizontal = 14.dp), text = { Text(fontSize = 14.sp, text = (if (grid) "✓ " else "") + tr(R.string.column_grid)) }, onClick = { grid = true; viewMenu = false })
                        }
                    }
                }
                // O espaço usado fica fora do campo: dentro dele sobrava pouca largura e o "GB" era cortado.
                if (path.isEmpty()) Text(fmtSize(used), fontSize = 12.sp, lineHeight = 14.sp, maxLines = 1, softWrap = false, color = cs.onSurfaceVariant, modifier = Modifier.fillMaxWidth().wrapContentHeight().padding(start = 36.dp, end = 16.dp, top = 0.dp, bottom = 6.dp))
                }
                }
            }
            // ---------- entrada "Favoritos" (só na tela inicial de Arquivos) ----------
            if (path.isEmpty() && !favView && fq.isBlank() && !flat) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val favCount = remember(all, folderFavs, extra) {
                        all.count { it.fileFav && (it.folder.isNotEmpty() || !it.showInGallery) } + allFolderPaths(all, extra).count { it in folderFavs }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clip(RoundedCornerShape(18.dp))
                            .background(cs.surfaceContainer).clickable(enabled = !selecting) { favView = true }.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Ic.Star, null, tint = cs.primary)
                        Spacer(Modifier.width(14.dp))
                        Text(tr(R.string.favorites), fontSize = 17.sp, modifier = Modifier.weight(1f))
                        Text("$favCount", fontSize = 14.sp, color = cs.onSurfaceVariant)
                        Icon(Ic.ChevronRight, null, tint = cs.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                    }
                }
            }
            // ---------- pastas ----------
            if (fq.isBlank() || folders.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 4.dp, top = 0.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (fq.isNotBlank()) tr(R.string.folders_found) else if (inFav) tr(R.string.favorite_folders) else if (flat) tr(R.string.all_folders) else tr(R.string.folders), fontSize = 22.sp, modifier = Modifier.weight(1f))
                        if (loading) CircularProgressIndicator(Modifier.padding(end = 8.dp).size(16.dp), strokeWidth = 2.dp)
                        if (folders.size > 3) TextButton(onClick = { allFolders = !allFolders }) { Text(if (allFolders) tr(R.string.less) else tr(R.string.see_all_x, folders.size), fontSize = 15.sp) }
                        // Nova pasta direto no cabeçalho (atualizar a lista é só puxando para baixo).
                        IconButton(onClick = { newFolder = true }, modifier = Modifier.size(40.dp)) { Icon(Ic.NewFolder, tr(R.string.new_folder), tint = cs.onSurface) }
                    }
                }
            }
            if (folders.isNotEmpty()) {
                fun folderLong(fp: String) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (!selecting || folderMode) toggleFolder(fp)
                }
                fun folderTap(fp: String) {
                    if (selecting) { if (folderMode) toggleFolder(fp) } else { path = fp; fq = "" }
                }
                fun folderCard(fe: FolderEntry): Triple<String, String, VaultItem?> {
                    val fp = fe.path.ifEmpty { "$path/${fe.name}" }
                    return Triple(fp, (if (fe.count == 1) tr(R.string.s_1_item) else tr(R.string.x_items, fe.count)) + " · " + fmtSize(fe.size), covers[fp]?.let { byId[it] })
                }
                if (!allFolders) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(folders, key = { "fr${it.path.ifEmpty { it.name }}" }) { fe ->
                                val (fp, sub, cov) = folderCard(fe)
                                FolderCard(fe.name, sub, cov, vault, Modifier.width(114.dp), fav = fp in folderFavs, selected = fp in selFolders, onLong = { folderLong(fp) }) { folderTap(fp) }
                            }
                        }
                    }
                } else {
                    items(folders.chunked(3), key = { "fg" + it.first().let { f -> f.path.ifEmpty { f.name } } }, span = { GridItemSpan(maxLineSpan) }) { row ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { fe ->
                                val (fp, sub, cov) = folderCard(fe)
                                FolderCard(fe.name, sub, cov, vault, Modifier.weight(1f), fav = fp in folderFavs, selected = fp in selFolders, onLong = { folderLong(fp) }) { folderTap(fp) }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            // ---------- arquivos soltos ----------
            // Na tela inicial só os mais recentes; tr("Ver tudo", "See all") mostra o resto.
            val limited = path.isEmpty() && fq.isBlank() && !flat && !inFav && !allFiles && files.size > RECENT_FILES
            val shownFiles = if (limited) files.take(RECENT_FILES) else files
            if (files.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            when { fq.isNotBlank() -> tr(R.string.files_found); inFav -> tr(R.string.favorite_files); path.isEmpty() && sort == SortBy.Date -> tr(R.string.recent_files); else -> tr(R.string.files) },
                            fontSize = 22.sp, modifier = Modifier.weight(1f),
                        )
                        if (path.isEmpty() && fq.isBlank() && !flat && !inFav && files.size > RECENT_FILES) {
                            TextButton(onClick = { allFiles = !allFiles }) { Text(if (allFiles) tr(R.string.see_less) else tr(R.string.see_all), fontSize = 15.sp) }
                        }
                    }
                }
            }
            items(shownFiles, key = { "i${it.msgId}" }) { f ->
                val isSel = f.msgId in sel
                val longSel = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); if (folderMode) Unit else if (selecting) toggleSel(f.msgId) else sel = setOf(f.msgId) }
                if (grid) Box(Modifier.padding(horizontal = 6.dp, vertical = 5.dp)) { CloudFileCard(f, vault, isSel, selecting, fcols, onLong = longSel) { open(f) } }
                else CloudFileRow(f, vault, isSel, selecting, showFolder = fq.isNotBlank() || flat, onLong = longSel, compact = compact, zoom = lzoom) { open(f) }
            }
            if (folders.isEmpty() && files.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { Text(if (loading || stale) "" else if (fq.isNotBlank()) tr(R.string.nothing_found_for_x, fq.trim()) else if (inFav) tr(R.string.no_favorites_yet_long_press_a) else tr(R.string.empty_folder_tap_load), color = cs.onSurfaceVariant, modifier = Modifier.padding(32.dp)) }
            }
        }
        GridScrollbar(gridState, top + 12.dp, bottom + 170.dp, smooth = true, resetKey = listOf(path, fq, allFiles, allFolders, favView, flat, inFav, sort, asc, grid, fcols))
        AnimatedVisibility(
            folderMode, Modifier.align(Alignment.TopCenter),
            enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut(),
        ) {
            // Segurar pasta: as ações aparecem aqui em cima, igual aos arquivos soltos.
            val chosen = selFolders.toList()
            val allFavF = chosen.isNotEmpty() && chosen.all { it in folderFavs }
            SelectionBar(
                hz, selFolders.size,
                onClose = { selFolders = emptySet() },
                onAll = { selFolders = folders.map { it.path.ifEmpty { "$path/${it.name}" } }.toSet() },
 vault = vault, items = { all.filter { x -> selFolders.any { x.folder == it || x.folder.startsWith("$it/") } } },
                onNone = { selFolders = emptySet() },
                totalSize = folders.filter { it.path.ifEmpty { "$path/${it.name}" } in selFolders }.sumOf { it.size },
                onVault = { vault.setSecret(emptyList(), chosen, true); selFolders = emptySet(); Toast.makeText(ctx, tr(R.string.moving_to_vault), Toast.LENGTH_SHORT).show() },
                onMove = { pasteFolders = chosen; selFolders = emptySet() },
                onDelete = { delFolders = chosen },
                onRename = { if (chosen.size == 1) { renFolder = chosen.first(); selFolders = emptySet() } else Toast.makeText(ctx, tr(R.string.select_only_1_folder_to_rename), Toast.LENGTH_SHORT).show() },
                onCover = { if (chosen.size == 1) { coverFolder = chosen.first(); selFolders = emptySet() } else Toast.makeText(ctx, tr(R.string.select_only_1_folder_to_choose), Toast.LENGTH_SHORT).show() },
                onFav = {
                    chosen.forEach { vault.setFolderFav(it, !allFavF) }
                    Toast.makeText(ctx, if (allFavF) tr(R.string.removed_from_favorites_2) else tr(R.string.folder_s_added_to_favorites), Toast.LENGTH_SHORT).show()
                    selFolders = emptySet()
                },
                favActive = allFavF,
                unit = tr(R.string.folder), units = tr(R.string.folders_2),
                modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        AnimatedVisibility(
            sel.isNotEmpty(), Modifier.align(Alignment.TopCenter),
            enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut(),
        ) {
            SelectionBar(
                hz, sel.size,
                onClose = { sel = emptySet() },
                onAll = { sel = files.map { it.msgId }.toSet() },
 vault = vault, items = { selItems },
                totalSize = selTotal,
                onSimilar = { val ks = selItems.map { similarKey(it) }.toSet(); sel = files.filter { similarKey(it) in ks }.map { it.msgId }.toSet() },
                onNone = { sel = emptySet() },
                onVault = { vault.setSecret(selItems, emptyList(), true); sel = emptySet(); Toast.makeText(ctx, tr(R.string.moving_to_vault), Toast.LENGTH_SHORT).show() },
                onMove = { paste = false to selItems; sel = emptySet() },
                onDelete = { deletingSel = true },
                onCopy = { paste = true to selItems; sel = emptySet() },
                onRename = { if (selItems.size == 1) renameItem = selItems.first() else Toast.makeText(ctx, tr(R.string.select_only_1_file_to_rename), Toast.LENGTH_SHORT).show() },
                onInfo = { if (selItems.size == 1) infoItem = selItems.first() else Toast.makeText(ctx, tr(R.string.items_and_size, selItems.size, fmtSize(selTotal)), Toast.LENGTH_SHORT).show() },
                onFav = {
                    // Todos já favoritos: tira; senão favorita todos os selecionados de uma vez.
                    val l = selItems
                    val allFav = l.isNotEmpty() && l.all { it.fileFav }
                    vault.setFileFavMany(l, !allFav)
                    Toast.makeText(ctx, if (allFav) tr(R.string.removed_from_favorites_3) else tr(R.string.adding_x_item_s_to_favorites, l.size), Toast.LENGTH_SHORT).show()
                    sel = emptySet()
                },
                favActive = selItems.isNotEmpty() && selItems.all { it.fileFav },
                modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        // Copiar/Mover: sem barra no topo; cancelar, destino e confirmar ficam na barra flutuante de baixo.
        run {
            val (isCopy, list) = paste ?: (false to emptyList())
            PasteHost(
                hz, paste != null && !selecting, isCopy, list.size, if (path.isEmpty()) tr(R.string.files_2) else path.substringAfterLast('/'),
                onCancel = { paste = null },
                onConfirm = {
                    val dest = path
                    paste = null
                    if (isCopy) {
                        Toast.makeText(ctx, tr(R.string.copying), Toast.LENGTH_SHORT).show()
                        scope.launch {
                            var fail = 0
                            list.forEach { f -> try { vault.copyTo(f, dest) } catch (e: Throwable) { fail++ } }
                            Toast.makeText(ctx, if (fail == 0) tr(R.string.copied) else tr(R.string.x_couldn_t_be_copied, fail), Toast.LENGTH_SHORT).show()
                        }
                    } else moveMany(scope, ctx, vault, list, dest)
                },
            )
        }
        run {
            val froms = pasteFolders ?: emptyList()
            PasteHost(
                hz, pasteFolders != null && !selecting, false, froms.size, if (path.isEmpty()) tr(R.string.files_2) else path.substringAfterLast('/'),
                onCancel = { pasteFolders = null },
                onConfirm = {
                    val dest = path
                    val bad = froms.any { dest == it || dest.startsWith("$it/") }
                    val same = froms.all { it.substringBeforeLast('/') == dest }
                    if (bad) Toast.makeText(ctx, tr(R.string.you_can_t_move_a_folder), Toast.LENGTH_LONG).show()
                    else if (same) Toast.makeText(ctx, tr(R.string.the_folders_are_already_here), Toast.LENGTH_SHORT).show()
                    else {
                        pasteFolders = null
                        Toast.makeText(ctx, tr(R.string.moving), Toast.LENGTH_SHORT).show()
                        scope.launch {
                            try {
                                var failed = 0
                                froms.forEach { failed += vault.moveFolder(it, dest) }
                                Toast.makeText(ctx, if (failed == 0) (if (froms.size == 1) tr(R.string.folder_moved) else tr(R.string.folders_moved)) else tr(R.string.x_file_s_couldn_t_be, failed), Toast.LENGTH_LONG).show()
                            } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_moving), Toast.LENGTH_LONG).show() }
                        }
                    }
                },
                unit = tr(R.string.folder), units = tr(R.string.folders_2),
            )
        }
        SideEffect {
            chrome.selectionCount = sel.size + selFolders.size
            chrome.selectionDownload = if (sel.isNotEmpty()) ({ downloadMany(ctx, vault, selItems); sel = emptySet() }) else null
        }
        DisposableEffect(Unit) { onDispose { chrome.selectionDownload = null; chrome.selectionCount = 0 } }
        RegisterUpload(chrome, UploadSpec(listOf("*/*"), path, true), !inFav)
    }
    if (taggingSel) TagSheet(selItems, vault) { taggingSel = false; sel = emptySet() }
    if (deletingSel) {
        ConfirmDeleteDialog(
            if (selItems.size == 1) tr(R.string.s_1_item) else tr(R.string.x_items, selItems.size),
            onConfirm = { deletingSel = false; val l = selItems; sel = emptySet(); deleteMany(scope, ctx, vault, l) },
            onDismiss = { deletingSel = false },
        )
    }

    if (newFolder) {
        var name by remember { mutableStateOf("") }
        GlassAlertDialog(
            onDismissRequest = { newFolder = false },
            title = { Text(tr(R.string.new_folder)) },
            text = { OutlinedTextField(name, { name = it.replace("/", "") }, singleLine = true, label = { Text(tr(R.string.name)) }) },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    val np = normalizeFolder("$path/$name"); path = np; newFolder = false
                    scope.launch { try { vault.createFolder(np) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_creating_folder), Toast.LENGTH_LONG).show() } }
                }) { Text(tr(R.string.create)) }
            },
            dismissButton = { TextButton(onClick = { newFolder = false }) { Text(tr(R.string.cancel)) } },
        )
    }
    selected?.let { ItemSheet(it, vault) { selected = null } }
    pdf?.let { PdfViewerDialog(it, vault) { pdf = null } }
    // Vídeo aberto por Arquivos: mesmo visualizador da Galeria, sem a fileira de miniaturas.
    player?.let { v -> MediaViewer(listOfNotNull(byId[v.msgId]), 0, vault, showStrip = false) { player = null } }
    viewer?.let { (list, i) ->
        val byId = all.associateBy { it.msgId }
        MediaViewer(list.mapNotNull { byId[it.msgId] }, i, vault) { viewer = null }
    }

    infoItem?.let { InfoSheet(it, null, vault) { infoItem = null } }
    renameItem?.let { r ->
        RenameFileDialog(r.name, onDismiss = { renameItem = null }) { nm ->
            renameItem = null; sel = emptySet()
            scope.launch { try { vault.rename(r, nm) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_renaming), Toast.LENGTH_LONG).show() } }
        }
    }
    coverFolder?.let { f ->
        CoverPickerDialog(
            folder = f, all = all, hasCover = covers[f] != null, vault = vault,
            onPick = { id -> vault.setFolderCover(f, id); coverFolder = null },
            onDismiss = { coverFolder = null },
        )
    }
    renFolder?.let { f ->
        var nm by remember(f) { mutableStateOf(f.substringAfterLast('/')) }
        GlassAlertDialog(
            onDismissRequest = { renFolder = null },
            title = { Text(tr(R.string.rename_folder)) },
            text = { OutlinedTextField(nm, { nm = it.replace("/", "") }, singleLine = true, label = { Text(tr(R.string.name)) }) },
            confirmButton = {
                TextButton(enabled = nm.isNotBlank(), onClick = {
                    renFolder = null
                    val parent = f.substringBeforeLast('/')
                    scope.launch {
                        try {
                            val failed = vault.renameFolder(f, nm)
                            if (failed > 0) Toast.makeText(ctx, tr(R.string.x_file_s_couldn_t_be_2, failed), Toast.LENGTH_LONG).show()
                        } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_renaming), Toast.LENGTH_LONG).show() }
                    }
                }) { Text(tr(R.string.rename)) }
            },
            dismissButton = { TextButton(onClick = { renFolder = null }) { Text(tr(R.string.cancel)) } },
        )
    }
    moveItem?.let { m ->
        MoveDialog(tr(R.string.move_x_to, m.name), allFolderPaths(all, extra), onDismiss = { moveItem = null }) { dest ->
            moveItem = null
            scope.launch {
                try { vault.move(m, dest); Toast.makeText(ctx, tr(R.string.moved), Toast.LENGTH_SHORT).show() }
                catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_moving), Toast.LENGTH_LONG).show() }
            }
        }
    }
    delItem?.let { d ->
        ConfirmDeleteDialog(
            "\"${d.name}\"",
            onConfirm = {
                delItem = null
                scope.launch { try { vault.moveToTrash(listOf(d)) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_deleting), Toast.LENGTH_LONG).show() } }
            },
            onDismiss = { delItem = null },
        )
    }
    delFolders?.let { ds ->
        val n = all.count { x -> ds.any { x.folder == it || x.folder.startsWith("$it/") } }
        val what = if (ds.size == 1) tr(R.string.the_folder_x_and_x_file, ds.first().substringAfterLast('/'), n) else tr(R.string.x_folders_and_x_file_s, ds.size, n)
        ConfirmDeleteDialog(
            what,
            permanent = true,
            onConfirm = {
                delFolders = null; selFolders = emptySet()
                scope.launch { try { ds.forEach { vault.deleteFolder(it) } } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_deleting), Toast.LENGTH_LONG).show() } }
            },
            onDismiss = { delFolders = null },
        )
    }
}

@Composable
private fun MoveDialog(title: String, folders: List<String>, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    var newName by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var q by remember { mutableStateOf("") }
    val shown = remember(folders, q) { if (q.isBlank()) folders else folders.filter { it.contains(q.trim(), ignoreCase = true) } }
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(searching) { if (searching) runCatching { focus.requestFocus() } }
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 18.sp) },
        text = {
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (searching) {
                        OutlinedTextField(
                            q, { q = it }, singleLine = true, placeholder = { Text(tr(R.string.search_folder)) },
                            modifier = Modifier.weight(1f).focusRequester(focus),
                        )
                    } else {
                        Text(tr(R.string.choose_folder), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    }
                    IconButton(onClick = { searching = !searching; if (!searching) q = "" }) {
                        Icon(if (searching) Ic.Close else Ic.Search, if (searching) tr(R.string.close_search) else tr(R.string.search_folder), tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
                LazyColumn(Modifier.heightIn(max = 260.dp)) {
                    if (q.isBlank()) item { Text("/  (raiz)", color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth().clickable { onPick("") }.padding(vertical = 12.dp)) }
                    if (q.isNotBlank() && shown.isEmpty()) item { Text(tr(R.string.no_folder_found), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp)) }
                    items(shown) { p -> Text(p, modifier = Modifier.fillMaxWidth().clickable { onPick(p) }.padding(vertical = 12.dp)) }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(newName, { newName = it }, singleLine = true, label = { Text(tr(R.string.or_a_new_folder_e_g)) })
            }
        },
        confirmButton = { TextButton(enabled = newName.isNotBlank(), onClick = { onPick(normalizeFolder(newName)) }) { Text(tr(R.string.move_to_new_2)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(R.string.cancel)) } },
    )
}

/** Selo de pasta sobre a miniatura escolhida, para continuar claro que é uma pasta. */
@Composable
private fun FolderBadge(modifier: Modifier = Modifier, small: Boolean = false) {
    Box(modifier.size(if (small) 18.dp else 30.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
        Icon(Ic.Folder, null, tint = Color.White, modifier = Modifier.size(if (small) 11.dp else 18.dp))
    }
}

@Composable
private fun FileRow(
    icon: ImageVector, tint: Color, title: String, sub: String, trailing: String, onLong: (() -> Unit)? = null,
    media: VaultItem? = null, vault: Vault? = null, selected: Boolean = false, selecting: Boolean = false,
    cover: VaultItem? = null, badge: String = "", file: VaultItem? = null, onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().background(if (selected) cs.primary.copy(alpha = 0.18f) else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLong).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selecting) {
            Box(
                Modifier.padding(end = 12.dp).size(24.dp).clip(CircleShape)
                    .background(if (selected) cs.primary else Color.Transparent).border(2.dp, if (selected) cs.primary else cs.onSurfaceVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) { if (selected) Icon(Ic.Check, null, tint = cs.onPrimary, modifier = Modifier.size(16.dp)) }
        }
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(cs.surfaceContainer), contentAlignment = Alignment.Center) {
            if (media != null && vault != null) Thumb(media, vault, Modifier.fillMaxSize())
            else if (cover != null && vault != null) {
                Thumb(cover, vault, Modifier.fillMaxSize())
                FolderBadge(Modifier.align(Alignment.BottomStart).padding(3.dp), small = true)
            }
            else if (file != null && vault != null) FileArt(file, vault, Modifier.size(40.dp))
            else if (icon == Ic.File) FileTypeIcon(title, Modifier.size(40.dp))
            else Icon(icon, null, tint = tint, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(sub, fontSize = 11.sp, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (badge.isNotEmpty()) Text(badge, fontSize = 11.sp, color = cs.primary, maxLines = 1, modifier = Modifier.padding(start = 10.dp))
            }
        }
        if (trailing.isNotEmpty()) Text(trailing, fontSize = 11.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 8.dp))
    }
}

// ======================================================================
// Detalhes do item
// ======================================================================

@Composable
fun ItemSheet(item: VaultItem, vault: Vault, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var showPdf by remember { mutableStateOf(false) }
    var showPlayer by remember { mutableStateOf(false) }
    val canStream = (ctx.applicationContext as VaultApp).prefs.streamMedia && item.parts.isEmpty() && item.isPlayable()
    GlassSheet(onDismiss, bottom = true) {
          if (item.parts.isNotEmpty()) {
            SplitSheetBody(item, vault, onDismiss, onDelete = { confirm = true })
          } else {
            if (item.isMedia) {
                Thumb(item, vault, Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(18.dp)))
                Spacer(Modifier.height(14.dp))
            }
            Text(item.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("${fmtSize(item.size)} · ${fmtDateTime(item.date)}" + if (item.folder.isNotEmpty()) " · ${item.folder}" else "",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            if (busy) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Text(tr(R.string.downloading_from_telegram_follow_it_in), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Button(modifier = Modifier.fillMaxWidth(), onClick = {
                    if (item.isPdf()) { showPdf = true; return@Button }
                    if (canStream) { showPlayer = true; return@Button }
                    busy = true
                    scope.launch {
                        try {
                            val f = vault.fetch(item)
                            openOrShare(ctx, f, item.mime, false)
                        } catch (e: Throwable) {
                            Toast.makeText(ctx, e.message ?: tr(R.string.error_opening), Toast.LENGTH_LONG).show()
                        }
                        busy = false
                    }
                }) { Text(tr(R.string.open)) }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
                    Toast.makeText(ctx, tr(R.string.downloading_follow_it_in_the_downloads), Toast.LENGTH_SHORT).show()
                    vault.downloadToDevice(listOf(item))
                    onDismiss()
                }) { Text(tr(R.string.save_to_device)) }
                Spacer(Modifier.height(8.dp))
                TextButton(modifier = Modifier.fillMaxWidth(), onClick = { confirm = true }) {
                    Text(tr(R.string.delete_from_vault), color = MaterialTheme.colorScheme.error)
                }
            }
          }
    }
    if (showPdf) PdfViewerDialog(item, vault) { showPdf = false }
    if (showPlayer) StreamDialog(item) { showPlayer = false }
    if (confirm) {
        ConfirmDeleteDialog(
            "\"${item.name}\"",
            onConfirm = {
                confirm = false
                scope.launch {
                    try { vault.moveToTrash(listOf(item)); onDismiss() }
                    catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_deleting), Toast.LENGTH_LONG).show() }
                }
            },
            onDismiss = { confirm = false },
        )
    }
}

private fun VaultItem.isAudio() = mime.startsWith("audio/") || name.substringAfterLast('.', "").lowercase() in setOf("mp3", "m4a", "wav", "flac", "ogg", "aac", "opus")

private fun VaultItem.isPlayable() = isAudio() || isVideo || mime.startsWith("video/") || name.substringAfterLast('.', "").lowercase() in setOf("mp4", "mkv", "webm", "mov", "m4v", "3gp")

/** Player em tela cheia para a transmissão de um vídeo ou música aberto pela lista de arquivos. */
@Composable
private fun StreamDialog(item: VaultItem, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val src = rememberStreamUri(item) ?: return@Dialog
        var error by remember { mutableStateOf<String?>(null) }
        val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            VideoPlayback(src, item.date * 1000L, top, bottom, onClose = onClose, onRendered = {}, onError = { error = it }, actions = {})
            if (item.isAudio()) Text(
                item.name, color = Color.White, fontSize = 18.sp, maxLines = 3, overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.TopCenter).padding(top = top + 110.dp, start = 32.dp, end = 32.dp),
            )
            error?.let { Text(it, color = Color.White, modifier = Modifier.align(Alignment.Center).padding(32.dp)) }
        }
    }
}

/** Painel de um arquivo "em pedaços" (acima de 2 GB): baixar tudo junto ou pedaço por pedaço. */
@Composable
private fun SplitSheetBody(item: VaultItem, vault: Vault, onDismiss: () -> Unit, onDelete: () -> Unit) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val tl by vault.transfers.collectAsState()
    val have = item.parts.map { it.idx }.toSet()
    val last = (have.maxOrNull() ?: 0)
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Text(tr(R.string.in_parts_x, fmtSize(item.size)), fontSize = 16.sp, color = cs.primary)
            Text(item.name, fontSize = 26.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        }
        IconButton(onClick = onDismiss) { Icon(Ic.Close, tr(R.string.close), tint = cs.onSurface) }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        tr(R.string.this_file_is_over_2_gb),
        fontSize = 16.sp, color = cs.onSurfaceVariant,
    )
    TextButton(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), onClick = onDelete) { Text(tr(R.string.delete), fontSize = 18.sp, color = cs.primary) }
    Button(
        modifier = Modifier.fillMaxWidth().height(58.dp),
        colors = ButtonDefaults.buttonColors(containerColor = cs.primary.copy(alpha = 0.28f), contentColor = cs.onSurface),
        onClick = {
            Toast.makeText(ctx, tr(R.string.downloading_follow_it_in_the_downloads), Toast.LENGTH_SHORT).show()
            vault.downloadToDevice(listOf(item))
            onDismiss()
        },
    ) { Text(tr(R.string.download_via_manager), fontSize = 18.sp) }
    Spacer(Modifier.height(12.dp))
    for (i in 0..last) {
        val p = item.parts.firstOrNull { it.idx == i }
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(cs.surfaceVariant), contentAlignment = Alignment.Center) {
                FileTypeIcon(item.name, Modifier.size(38.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(tr(R.string.part_x, i + 1), fontSize = 18.sp)
                Text(if (p != null) fmtSize(p.size) else tr(R.string.missing_refresh_the_list), fontSize = 13.sp, color = if (p != null) cs.onSurfaceVariant else cs.error)
            }
            if (p != null) {
                val t = tl.lastOrNull { !it.up && it.item?.msgId == p.msgId && it.item?.parts.isNullOrEmpty() }
                when (t?.state) {
                    TState.Active, TState.Preparing -> CircularProgressIndicator(progress = { (t?.progress ?: 0f).coerceAtLeast(0.05f) }, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                    TState.Done -> Icon(Ic.Check, tr(R.string.downloaded), tint = cs.primary, modifier = Modifier.size(28.dp))
                    else -> IconButton(onClick = {
                        // Cada pedaço vira um arquivo avulso em Download/HeavenCloud (nome do pedaço, ex.: 0Filme.mkv).
                        val piece = item.copy(
                            msgId = p.msgId, fileId = p.fileId, name = p.name, mime = "application/octet-stream", size = p.size,
                            parts = emptyList(), partGid = "", thumbFileId = 0, isVideo = false,
                        )
                        vault.downloadToDevice(listOf(piece))
                    }) { Icon(Ic.Download, tr(R.string.download_part), tint = cs.primary, modifier = Modifier.size(28.dp)) }
                }
            }
        }
    }
}

// ======================================================================
// Sincronização de pastas do celular
// ======================================================================

/** Miniatura de uma foto/vídeo do aparelho (MediaStore). */
@Composable
private fun DeviceThumb(uri: Uri, modifier: Modifier) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val bmp by produceState<android.graphics.Bitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) { runCatching { ctx.contentResolver.loadThumbnail(uri, android.util.Size(240, 240), null) }.getOrNull() }
    }
    Box(modifier.clip(RoundedCornerShape(14.dp)).background(cs.surfaceContainerHigh)) {
        val b = bmp
        if (b != null) androidx.compose.foundation.Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

/** Cartão de pasta do aparelho: mosaico 2×2, círculo de seleção no canto, nome e quantidade (estilo Google Fotos). */
@Composable
private fun BackupFolderCard(al: LocalAlbum, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val covers = remember(al) { al.items.take(4).map { it.uri } }
    Column(modifier.clip(shape).background(cs.surfaceContainer).border(1.dp, cs.outlineVariant.copy(alpha = 0.35f), shape).clickable(onClick = onClick).padding(10.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.05f).clip(RoundedCornerShape(22.dp)).background(cs.surfaceContainerHigh).padding(10.dp)) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0..1) Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0..1) {
                        val u = covers.getOrNull(r * 2 + c)
                        if (u != null) DeviceThumb(u, Modifier.weight(1f).fillMaxHeight())
                        else Spacer(Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
            Box(
                Modifier.align(Alignment.TopStart).size(26.dp).clip(CircleShape)
                    .background(if (selected) Color(0xFFAEC6EA) else Color.Transparent)
                    .border(2.dp, if (selected) Color(0xFFAEC6EA) else cs.onSurfaceVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) { if (selected) Icon(Ic.Check, null, tint = Color(0xFF14243A), modifier = Modifier.size(18.dp)) }
        }
        Spacer(Modifier.height(10.dp))
        Text(al.name, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 6.dp))
        Text(
            if (al.total == 1) tr(R.string.s_1_item) else tr(R.string.x_items, al.total),
            fontSize = 14.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun SyncPage(app: VaultApp) {
    val sync = app.sync
    val prefs = app.prefs
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val enabled by sync.enabled.collectAsState()
    val wifiOnly by sync.wifiOnly.collectAsState()
    // ---- pastas do aparelho (MediaStore) ----
    val perms = remember {
        if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
        else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    fun hasPerm() = perms.all { androidx.core.content.ContextCompat.checkSelfPermission(ctx, it) == android.content.pm.PackageManager.PERMISSION_GRANTED }
    var permOk by remember { mutableStateOf(hasPerm()) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permOk = hasPerm() }
    val albums by produceState<List<LocalAlbum>?>(null, permOk) {
        value = if (!permOk) emptyList() else runCatching { scanLocalAlbums(ctx, app.vault) }.getOrDefault(emptyList())
    }
    var sel by remember { mutableStateOf(prefs.autoBackup) }
    val changed = sel != prefs.autoBackup
    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 16.dp)) {
            item {
                PageHeader()
                SettingsLabel(tr(R.string.sync))
                SettingsCard {
                    SettingsSwitchRow(
                        tr(R.string.automatic_sync),
                        tr(R.string.new_photos_and_videos_in_the),
                        enabled,
                    ) { sync.setEnabled(it) }
                    SettingsDivider()
                    SettingsSwitchRow(
                        tr(R.string.upload_on_wifi_only),
                        tr(R.string.automatic_backup_waits_for_wifi),
                        wifiOnly,
                    ) { sync.setWifiOnly(it) }
                }
                var folderInfo by remember { mutableStateOf(false) }
                Row(verticalAlignment = Alignment.Bottom) {
                    SettingsLabel(tr(R.string.device_folders))
                    InfoDot(folderInfo) { folderInfo = !folderInfo }
                }
                // Nome completo: dentro do LazyColumn a versão de ColumnScope não pode ser usada.
                androidx.compose.animation.AnimatedVisibility(folderInfo) {
                    Text(
                        tr(R.string.these_folders_are_included_automatically_in),
                        fontSize = 13.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    )
                }
            }
            if (!permOk) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr(R.string.allow_access_to_photos_and_videos), color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { permLauncher.launch(perms) }) { Text(tr(R.string.allow_access)) }
                }
            } else if (albums == null) item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                val list = albums.orEmpty()
                items(list.chunked(2), key = { row -> row.first().key }) { row ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { al ->
                            BackupFolderCard(al, al.key in sel, Modifier.weight(1f)) { sel = if (al.key in sel) sel - al.key else sel + al.key }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            modifier = Modifier.fillMaxWidth().height(56.dp), enabled = changed,
            onClick = {
                val before = prefs.autoBackup
                var on = 0
                (albums ?: emptyList()).forEach { al ->
                    val want = al.key in sel
                    if (want) on++
                    if (want != (al.key in before)) sync.setFolderBackup(al.key, want)
                }
                val msg = if (sync.enabled.value) tr(R.string.backup_saved_for_x_folder_s, on)
                else tr(R.string.folders_saved_turn_on_automatic_sync)
                Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
            },
        ) { Text(tr(R.string.save_and_back_up), fontSize = 17.sp) }
    }
}

// ======================================================================
// Aparência
// ======================================================================

@Composable
private fun ChoiceRow(title: String, sub: String? = null, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(vertical = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, fontSize = 14.sp)
            if (sub != null) Text(sub, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Seção "Tema": modo (Branco / Escuro / Automático) e, no mesmo cartão, o Modo AMOLED. */
@Composable
private fun ThemeSection(prefs: Prefs) {
    var showTheme by remember { mutableStateOf(false) }
    val modes = listOf(2 to tr(R.string.light), 1 to tr(R.string.dark), 0 to tr(R.string.automatic))
    SettingsLabel(tr(R.string.theme))
    SettingsCard {
        SettingsValueRow(tr(R.string.theme_mode), modes.firstOrNull { it.first == prefs.theme }?.second ?: modes.last().second) { showTheme = true }
        SettingsSegmented(modes, prefs.theme, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) { prefs.theme = it }
        SettingsDivider()
        val amoledOn = prefs.theme != 2
        SettingsSwitchRow(
            tr(R.string.amoled_mode),
            if (amoledOn) tr(R.string.pure_black_background_in_dark_theme) else tr(R.string.applies_to_dark_theme_only),
            prefs.amoled, enabled = amoledOn,
        ) { prefs.amoled = it }
    }
    if (showTheme) {
        GlassAlertDialog(
            onDismissRequest = { showTheme = false },
            title = { Text(tr(R.string.theme_mode)) },
            text = { Column { modes.forEach { (m, label) -> ChoiceRow(label, selected = prefs.theme == m) { prefs.theme = m; showTheme = false } } } },
            confirmButton = { TextButton(onClick = { showTheme = false }) { Text(tr(R.string.close)) } },
        )
    }
}

/** Opção de fonte com pré-visualização escrita na própria fonte. */
@Composable
private fun FontOption(label: String, sub: String, family: FontFamily?, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, fontSize = 16.sp, fontFamily = family)
            Text(sub, fontSize = 12.sp, color = cs.onSurfaceVariant, fontFamily = family)
        }
    }
}

/** Linhas de Fonte, Liquid Glass e GIFs (ficam dentro do cartão "Personalização"). */
@Composable
private fun LiteAndFontSection(prefs: Prefs) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val liteNow = LocalLite.current
    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val dir = File(ctx.filesDir, "fonts").apply { mkdirs() }
        val tmp = File(dir, "custom.tmp")
        runCatching {
            ctx.contentResolver.openInputStream(uri)!!.use { i -> tmp.outputStream().use { o -> i.copyTo(o) } }
            if (tmp.length() > 25L * 1024 * 1024) error(tr(R.string.file_is_too_big_to_be))
            if (android.graphics.Typeface.Builder(tmp).build() == null) error(tr(R.string.this_file_isn_t_a_valid))
            val dst = File(dir, "custom.ttf")
            if (dst.exists()) dst.delete()
            if (!tmp.renameTo(dst)) error(tr(R.string.couldn_t_save_the_font))
        }.onSuccess {
            prefs.fontRev = prefs.fontRev + 1
            prefs.fontMode = 3
            Toast.makeText(ctx, tr(R.string.font_applied), Toast.LENGTH_SHORT).show()
        }.onFailure {
            runCatching { tmp.delete() }
            Toast.makeText(ctx, it.message ?: tr(R.string.couldn_t_use_this_font), Toast.LENGTH_LONG).show()
        }
    }
    val hasCustom = remember(prefs.fontRev) { File(ctx.filesDir, "fonts/custom.ttf").exists() }
    val customFamily = remember(prefs.fontRev, hasCustom) {
        if (!hasCustom) null else runCatching { android.graphics.Typeface.Builder(File(ctx.filesDir, "fonts/custom.ttf")).build()?.let { FontFamily(it) } }.getOrNull()
    }
    var showFont by remember { mutableStateOf(false) }
    var showGlass by remember { mutableStateOf(false) }

    SettingsValueRow(
        tr(R.string.font),
        when (prefs.fontMode) { 1 -> tr(R.string.serif); 2 -> tr(R.string.monospace); 3 -> if (hasCustom) tr(R.string.custom) else tr(R.string.system_default_2); else -> tr(R.string.system_default_2) },
        sub = if (hasCustom) tr(R.string.custom) else null,
    ) { showFont = true }
    SettingsDivider()
    // Tocar no texto abre as três opções (inclui "Automático"); a chave liga ou desliga direto.
    Row(
        Modifier.fillMaxWidth().clickable { showGlass = true }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            var info by remember { mutableStateOf(false) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Liquid Glass", fontSize = 17.sp)
                InfoDot(info, Modifier.padding(start = 2.dp)) { info = !info }
            }
            AnimatedVisibility(info) {
                Text(
                    when (prefs.liteMode) {
                        1 -> tr(R.string.off_solid_black)
                        2 -> tr(R.string.on)
                        else -> tr(R.string.automatic_now) + if (liteNow) tr(R.string.off) else tr(R.string.on_2)
                    },
                    fontSize = 13.sp, color = cs.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        SettingsSwitch(checked = !liteNow, onCheckedChange = { prefs.liteMode = if (it) 2 else 1 })
    }

    if (showFont) {
        GlassAlertDialog(
            onDismissRequest = { showFont = false },
            title = { Text(tr(R.string.font)) },
            text = {
                Column {
                    FontOption(tr(R.string.serif), "Aa Bb Cc 0123456789", FontFamily.Serif, prefs.fontMode == 1) { prefs.fontMode = 1; showFont = false }
                    FontOption(tr(R.string.monospace), "Aa Bb Cc 0123456789", FontFamily.Monospace, prefs.fontMode == 2) { prefs.fontMode = 2; showFont = false }
                    FontOption(
                        tr(R.string.custom),
                        if (hasCustom) "Aa Bb Cc 0123456789" else tr(R.string.choose_a_ttf_or_otf_file),
                        customFamily, prefs.fontMode == 3 && hasCustom,
                    ) {
                        if (hasCustom) { prefs.fontMode = 3; showFont = false } else fontPicker.launch(arrayOf("*/*"))
                    }
                    if (hasCustom) {
                        TextButton(onClick = { fontPicker.launch(arrayOf("*/*")) }) { Text(tr(R.string.change_font_file)) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFont = false }) { Text(tr(R.string.close)) } },
            dismissButton = { TextButton(onClick = { prefs.fontMode = 0; showFont = false }) { Text(tr(R.string.system_default)) } },
        )
    }

    if (showGlass) {
        GlassAlertDialog(
            onDismissRequest = { showGlass = false },
            title = { Text("Liquid Glass") },
            text = {
                Column {
                    ChoiceRow(tr(R.string.automatic), tr(R.string.active_only_outside_battery_saver), prefs.liteMode == 0) { prefs.liteMode = 0 }
                    ChoiceRow(tr(R.string.on), tr(R.string.glass_and_blur_effect_always_on), prefs.liteMode == 2) { prefs.liteMode = 2 }
                    ChoiceRow(tr(R.string.off_2), tr(R.string.bars_and_buttons_are_solid_black), prefs.liteMode == 1) { prefs.liteMode = 1 }
                }
            },
            confirmButton = { TextButton(onClick = { showGlass = false }) { Text(tr(R.string.close)) } },
        )
    }
}

@Composable
private fun AccentPage(prefs: Prefs, accent: Int, onAccent: (Int) -> Unit) {
    // Tema, cor de destaque, modo leve, fonte e exibição da Galeria.
    var showView by remember { mutableStateOf(false) }
    var showStories by remember { mutableStateOf(false) }
    if (showStories) StoryCardsScreen(prefs) { showStories = false }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = LocalPagePad.current)) {
        PageHeader()
        ThemeSection(prefs)
        SettingsLabel(tr(R.string.accent_color))
        SettingsCard { AccentPicker(accent, onAccent) }
        SettingsLabel(tr(R.string.personalization))
        SettingsCard {
            LiteAndFontSection(prefs)
            SettingsDivider()
            val view = if (prefs.galleryMosaic) tr(R.string.mosaic) else tr(R.string.grid)
            SettingsValueRow(tr(R.string.gallery_view), view, sub = view) { showView = true }
            SettingsDivider()
            SettingsValueRow(tr(R.string.story_cards), tr(if (prefs.storyCards) R.string.on else R.string.off_2), sub = tr(R.string.cards_at_the_top_of_the)) { showStories = true }
        }
        Spacer(Modifier.height(12.dp))
    }
    if (showView) {
        GlassAlertDialog(
            onDismissRequest = { showView = false },
            title = { Text(tr(R.string.gallery_view)) },
            text = {
                Column {
                    ChoiceRow(tr(R.string.grid), tr(R.string.square_thumbnails_all_the_same_size), !prefs.galleryMosaic) { prefs.galleryMosaic = false }
                    ChoiceRow(tr(R.string.mosaic), tr(R.string.rows_that_keep_each_photo_s), prefs.galleryMosaic) { prefs.galleryMosaic = true }
                }
            },
            confirmButton = { TextButton(onClick = { showView = false }) { Text(tr(R.string.close)) } },
        )
    }
}

// ======================================================================
// Menu
// ======================================================================

private enum class MenuPage { Transfers, Storage, Sync, Accent, Security, Experimental, About }

@Composable
fun MenuScreen(app: VaultApp, dark: Boolean, accent: Int, onAccent: (Int) -> Unit, hz: HazeState, onToggleTheme: () -> Unit, onRefresh: () -> Unit, chrome: ChromeState, homeTick: Int = 0) {
    val ctx = LocalContext.current
    val chromeConn = remember(chrome) { chrome.connection() }
    var page by rememberSaveable { mutableStateOf<MenuPage?>(null) }
    BackHandler(enabled = page != null) { page = null }
    var lastHome by rememberSaveable { mutableIntStateOf(homeTick) }
    LaunchedEffect(homeTick) { if (homeTick != lastHome) { lastHome = homeTick; page = null } }
    val cs = MaterialTheme.colorScheme

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var ignoring by remember { mutableStateOf(isIgnoringBattery(ctx)) }
    DisposableEffect(lifecycle) {
        val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) ignoring = isIgnoringBattery(ctx) }
        lifecycle.addObserver(o)
        onDispose { lifecycle.removeObserver(o) }
    }
    var confirmLogout by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Ao abrir ou fechar uma subtela a barra volta expandida; ela encolhe ao rolar.
    LaunchedEffect(page) { chrome.visible = true }
    val p = page
    if (p != null) {
        SubPage(p, app, accent, onAccent, chromeConn, onBack = { page = null })
        return
    }

    val menuLoading by app.vault.loading.collectAsState()
    PullToRefreshBox(isRefreshing = menuLoading, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().nestedScroll(chromeConn).vaultHazeSource(hz).verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 16.dp).padding(bottom = 130.dp)) {
        val all by app.vault.items.collectAsState()
        val name by app.vault.meName.collectAsState()
        val avatar by app.vault.meAvatar.collectAsState()
        val busy by app.vault.loading.collectAsState()
        val transfers by app.vault.transfers.collectAsState()
        val moving = transfers.any { it.state == TState.Active || it.state == TState.Preparing }
        val stats by produceState(lastMenuStats, all) {
            value = withContext(Dispatchers.Default) {
                val g = all.filter { it.showInGallery && it.folder.isEmpty() }
                val ph = g.filter { !it.isVideo }
                val vd = g.filter { it.isVideo }
                val ot = all.filter { !(it.showInGallery && it.folder.isEmpty()) }
                listOf(ph.size to ph.sumOf { it.size }, vd.size to vd.sumOf { it.size }, ot.size to ot.sumOf { it.size })
            }
            lastMenuStats = value
        }
        val totalBytes = stats.sumOf { it.second }
        val nf = remember { java.text.NumberFormat.getIntegerInstance() }

        val outline = cs.outlineVariant.copy(alpha = 0.7f)
        val card = RoundedCornerShape(22.dp)

        // ---------- cabeçalho: avatar, nome e estado ----------
        Box(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Column(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                UserAvatar(name, 88.dp, 34.sp, photo = avatar, ring = false)
                Spacer(Modifier.height(10.dp))
                Text(name.ifBlank { "Heaven Cloud" }, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.clip(Pill).background(cs.surfaceContainer).border(1.dp, outline, Pill).padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Ic.Cloud, null, tint = cs.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(if (busy || moving) tr(R.string.syncing) else tr(R.string.synced), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // ---------- armazenamento + resumo de mídia: um card só; tocar abre tr("Dados e armazenamento", "Data and storage") ----------
        Spacer(Modifier.height(14.dp))
        Column(
            Modifier.fillMaxWidth().clip(card).background(cs.surfaceContainer).border(1.dp, cs.outlineVariant.copy(alpha = 0.35f), card)
                .clickable { page = MenuPage.Storage }.padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Ic.Cloud, null, tint = cs.onSurface, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(tr(R.string.storage), fontSize = 16.sp, maxLines = 1, modifier = Modifier.weight(1f))
                Text("${fmtSize(totalBytes)} usado · ilimitado", fontSize = 12.sp, maxLines = 1, color = cs.onSurfaceVariant)
                Icon(Ic.ChevronRight, null, tint = cs.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(8.dp))
            // Como o espaço é ilimitado, a parte colorida é sempre curta (um quinto da trilha), com folga visual.
            Box(Modifier.fillMaxWidth().height(6.dp).clip(Pill).background(cs.surfaceVariant)) {
                if (totalBytes > 0) {
                    Box(
                        Modifier.fillMaxWidth(0.2f).fillMaxHeight().clip(Pill)
                            .background(Brush.horizontalGradient(listOf(cs.primary, androidx.compose.ui.graphics.lerp(cs.primary, Color.White, 0.35f)))),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                listOf(tr(R.string.photos), tr(R.string.videos), tr(R.string.files)).forEachIndexed { i, label ->
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text(nf.format(stats[i].first), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        Spacer(Modifier.width(4.dp))
                        Text(label, fontSize = 12.sp, color = cs.onSurfaceVariant, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        // ---------- preferências ----------
        SettingsLabel(tr(R.string.app_preferences))
        SettingsCard {
            MenuItem(Ic.Palette, tr(R.string.appearance), tr(R.string.dark_mode_fonts), fullDivider = true) { page = MenuPage.Accent }
            MenuItem(Ic.Sync, tr(R.string.backup_and_sync), tr(R.string.automatic_folder_upload), fullDivider = true) { page = MenuPage.Sync }
            MenuItem(Ic.Download, tr(R.string.transfers), tr(R.string.downloads_and_uploads), fullDivider = true) { page = MenuPage.Transfers }
            MenuItem(Ic.Lock, tr(R.string.security), if (app.prefs.lockEnabled) tr(R.string.lock_enabled) else tr(R.string.fingerprint_or_pattern_lock), fullDivider = true) { page = MenuPage.Security }
            MenuItem(Ic.Science, tr(R.string.experimental), tr(R.string.speed_up_downloads_and_uploads), divider = false) { page = MenuPage.Experimental }
        }

        SettingsLabel(tr(R.string.more))
        SettingsCard {
            if (!ignoring) {
                MenuItem(Ic.Bolt, tr(R.string.background_battery_use), tr(R.string.allow_uploads_to_continue_with_the), fullDivider = true) {
                    runCatching {
                        ctx.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}")))
                    }
                }
            }
            MenuItem(Ic.Info, tr(R.string.about), if (Updates.available != null) tr(R.string.new_version_available) else null, fullDivider = true) { page = MenuPage.About }
            MenuItem(Ic.Power, tr(R.string.sign_out), tr(R.string.hold_to_sign_out), danger = true, divider = false, onLong = { confirmLogout = true }) {
                Toast.makeText(ctx, tr(R.string.hold_to_sign_out), Toast.LENGTH_SHORT).show()
            }
        }
    }
    TopFade(Modifier.align(Alignment.TopCenter))
    }
    if (confirmLogout) {
        GlassAlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text(tr(R.string.sign_out_2)) },
            text = { Text(tr(R.string.your_files_stay_in_telegram_saved)) },
            confirmButton = { TextButton(onClick = { confirmLogout = false; scope.launch { runCatching { app.td.logout() } } }) { Text(tr(R.string.sign_out)) } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text(tr(R.string.cancel)) } },
        )
    }
}

/** Avatar do usuário: foto do perfil do Telegram (ou a inicial do nome), com ou sem o anel degradê. */
@Composable
fun UserAvatar(name: String, size: androidx.compose.ui.unit.Dp, fontSize: androidx.compose.ui.unit.TextUnit, photo: String? = null, ring: Boolean = true, whiteRing: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    val pad = if (whiteRing) 1.75f.dp else if (ring) (size.value / 26f).coerceIn(1.5f, 4f).dp else 0.dp
    Box(
        Modifier.size(size).clip(CircleShape)
            .then(
                if (whiteRing) Modifier.background(Color.White)
                else if (ring) Modifier.background(Brush.sweepGradient(listOf(Color(0xFF4D8DFF), Color(0xFF3CD6D6), Color(0xFF4D8DFF))))
                else Modifier
            )
            .padding(pad).clip(CircleShape).background(cs.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        val ini = name.trim().firstOrNull()?.uppercase()
        if (photo != null) AsyncImage(File(photo), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else if (ini != null) Text(ini, fontSize = fontSize, color = cs.onSurface)
        else Icon(Ic.Person, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(size * 0.55f))
    }
}

private fun isIgnoringBattery(ctx: android.content.Context): Boolean =
    ctx.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(ctx.packageName)

@Composable
private fun MenuItem(icon: ImageVector, title: String, sub: String? = null, danger: Boolean = false, divider: Boolean = true, fullDivider: Boolean = false, onLong: (() -> Unit)? = null, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column {
        Row(
            Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLong).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, tint = if (danger) cs.error else cs.onSurface, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, color = if (danger) cs.error else cs.onSurface)
                if (sub != null) Text(sub, fontSize = 13.sp, lineHeight = 16.sp, color = cs.onSurfaceVariant)
            }
            if (!danger) Icon(Ic.ChevronRight, null, tint = cs.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
        }
        if (divider) HorizontalDivider(Modifier.padding(start = if (fullDivider) 16.dp else 48.dp, end = 16.dp), color = cs.outlineVariant.copy(alpha = 0.45f))
    }
}

@Composable
private fun SubPage(page: MenuPage, app: VaultApp, accent: Int, onAccent: (Int) -> Unit, scrollConn: androidx.compose.ui.input.nestedscroll.NestedScrollConnection, onBack: () -> Unit) {
    val vault = app.vault
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val title = when (page) {
        MenuPage.Transfers -> tr(R.string.transfers)
        MenuPage.Storage -> tr(R.string.data_and_storage)
        MenuPage.Sync -> tr(R.string.sync)
        MenuPage.Accent -> tr(R.string.appearance)
        MenuPage.Security -> tr(R.string.security)
        MenuPage.Experimental -> tr(R.string.experimental)
        MenuPage.About -> tr(R.string.about)
    }
    // O espaço da barra de baixo fica FORA do cartão (aqui), então o cartão acompanha o conteúdo e não sobra vazio dentro dele.
    // Sem faixa preta embaixo: cada tela rola até o fim e ganha o espaço da barra de vidro como folga no fim do próprio conteúdo
    // (LocalPagePad). Só Sincronização, que tem um botão fixo no rodapé, continua reservando esse espaço.
    val barPad = 104.dp
    val outerBottom = if (page == MenuPage.Sync) barPad else 0.dp
    val lite = LocalLite.current
    val glass = remember { GlassStyle() }
    val pageBackdrop = rememberLayerBackdrop()
    CompositionLocalProvider(
        LocalPagePad provides (if (page == MenuPage.Sync || page == MenuPage.Transfers) 0.dp else barPad),
        LocalPageTitle provides title,
    ) {
    Box(Modifier.fillMaxSize().background(cs.background)) {
        // O conteúdo ocupa a tela toda e passa por baixo do botão de voltar e da barra de vidro (que encolhe ao rolar).
        Column(
            Modifier.fillMaxSize().then(if (lite) Modifier else Modifier.layerBackdrop(pageBackdrop)).background(cs.background)
                .nestedScroll(scrollConn).padding(horizontal = 16.dp).padding(bottom = outerBottom),
        ) {
            when (page) {
                MenuPage.Transfers -> TransfersPage(vault, side = 0.dp)
                MenuPage.Storage -> StoragePage(app)
                MenuPage.Sync -> SyncPage(app)
                MenuPage.Accent -> AccentPage(app.prefs, accent, onAccent)
                MenuPage.Security -> SecurityPage(app)
                MenuPage.Experimental -> ExperimentalPage(app.prefs)
                MenuPage.About -> AboutPage(app.prefs)
            }
        }
        TopFade(Modifier.align(Alignment.TopCenter))
        Box(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 12.dp, top = 6.dp)) {
            LiquidGlassIconButton(onClick = onBack, backdrop = pageBackdrop, style = glass, active = false, size = 46.dp) {
                Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface)
            }
        }
    }
    }
}

/** Esmaece o que rola por baixo da barra de status, no topo das configurações. */
@Composable
private fun TopFade(modifier: Modifier) {
    val bg = MaterialTheme.colorScheme.background
    val status = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(modifier.fillMaxWidth().height(status + 24.dp).background(Brush.verticalGradient(0f to bg, 0.6f to bg.copy(alpha = 0.85f), 1f to Color.Transparent)))
}

// ======================================================================
// Experimental
// ======================================================================

@Composable
private fun ExperimentalPage(prefs: Prefs) {
    var speedDl by remember { mutableStateOf(prefs.speedDownload) }
    var speedUl by remember { mutableStateOf(prefs.speedUpload) }
    var stream by remember { mutableStateOf(prefs.streamMedia) }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = LocalPagePad.current)) {
        PageHeader()
        SettingsLabel(tr(R.string.speed))
        SettingsCard {
            SettingsSwitchRow(tr(R.string.speed_up_downloads), tr(R.string.turn_off_if_things_slow_down), speedDl) {
                speedDl = it; prefs.speedDownload = it
            }
            SettingsDivider()
            SettingsSwitchRow(tr(R.string.speed_up_uploads), tr(R.string.turn_off_if_things_slow_down), speedUl) {
                speedUl = it; prefs.speedUpload = it
            }
        }
        SettingsLabel(tr(R.string.playback))
        SettingsCard {
            SettingsSwitchRow(
                tr(R.string.instant_media_streaming),
                tr(R.string.stream_your_cloud_videos_and_music),
                stream,
            ) { stream = it; prefs.streamMedia = it }
        }
    }
}


/**
 * tr("Outro app…", "Another app…"): lista os apps de arquivos instalados (MiXplorer, Solid Explorer, Galeria…) com ACTION_GET_CONTENT.
 * Mantido simples de propósito: misturar GET_CONTENT com OPEN_DOCUMENT no mesmo seletor derrubava o app
 * em alguns aparelhos (tela preta e fecha).
 */
class PickFilesContract : androidx.activity.result.contract.ActivityResultContract<List<String>, List<Uri>>() {
    override fun createIntent(context: android.content.Context, input: List<String>): Intent {
        val base = Intent(Intent.ACTION_GET_CONTENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = if (input.size == 1) input[0] else "*/*"
            if (input.size > 1) putExtra(Intent.EXTRA_MIME_TYPES, input.toTypedArray())
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        return Intent.createChooser(base, tr(R.string.load_from))
    }

    override fun parseResult(resultCode: Int, intent: Intent?): List<Uri> {
        if (resultCode != android.app.Activity.RESULT_OK || intent == null) return emptyList()
        val out = LinkedHashSet<Uri>()
        runCatching {
            intent.clipData?.let { c -> for (i in 0 until c.itemCount) c.getItemAt(i).uri?.let(out::add) }
            intent.data?.let(out::add)
        }
        return out.toList()
    }
}


// ======================================================================
// Miniatura (capa) da pasta
// ======================================================================

@Composable
private fun CoverPickerDialog(folder: String, all: List<VaultItem>, hasCover: Boolean, vault: Vault, onPick: (Long?) -> Unit, onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val inFolder = remember(all, folder) {
        all.filter { it.isMedia && (it.folder == folder || it.folder.startsWith("$folder/")) }.sortedByDescending { it.date }
    }
    val everything = remember(all) { all.filter { it.isMedia }.sortedByDescending { it.date } }
    // Pasta sem foto/vídeo dentro: já abre mostrando todo o cofre, para poder escolher qualquer imagem.
    var wholeVault by remember(folder) { mutableStateOf(inFolder.isEmpty()) }
    var q by remember { mutableStateOf("") }
    val media = remember(wholeVault, q, inFolder, everything) {
        val base = if (wholeVault) everything else inFolder
        val t = q.trim()
        if (t.isEmpty()) base else base.filter { it.name.contains(t, true) || it.folder.contains(t, true) || it.labels.contains(t, true) }
    }
    GlassSheet(onDismiss) {
            Text(tr(R.string.folder_thumbnail), fontSize = 20.sp)
            Text(
                tr(R.string.tap_the_photo_or_video_to, folder.substringAfterLast('/')),
                fontSize = 13.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
            )
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to tr(R.string.this_folder_x, inFolder.size), true to tr(R.string.whole_vault_x, everything.size)).forEach { (whole, label) ->
                    val on = wholeVault == whole
                    Text(
                        label, fontSize = 14.sp, color = if (on) cs.onPrimaryContainer else cs.onSurface,
                        modifier = Modifier.clip(Pill).background(if (on) cs.primaryContainer else cs.surfaceContainer)
                            .clickable { wholeVault = whole }.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            OutlinedTextField(
                q, { q = it }, singleLine = true, label = { Text(tr(R.string.search_by_name_folder_or_tag)) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
            if (media.isEmpty()) {
                Text(
                    if (q.isNotBlank()) tr(R.string.nothing_found) else if (wholeVault) tr(R.string.the_vault_has_no_photos_or) else tr(R.string.this_folder_has_no_photos_or),
                    color = cs.onSurfaceVariant, modifier = Modifier.weight(1f).padding(8.dp),
                )
            } else {
                LazyVerticalGrid(
                    GridCells.Fixed(3), Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(media, key = { it.msgId }) { m ->
                        Thumb(m, vault, Modifier.aspectRatio(1f).clip(RoundedCornerShape(10.dp)).clickable { onPick(m.msgId) })
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                if (hasCover) TextButton(onClick = { onPick(null) }) { Text(tr(R.string.remove_thumbnail)) }
                TextButton(onClick = onDismiss) { Text(tr(R.string.cancel)) }
            }
    }
}

// ======================================================================
// Tela de Buscar (Gerenciar, Álbuns, Tipos de mídia)
// ======================================================================

private class HubGroup(val id: String, val title: String, val items: List<VaultItem>)

/** Nomes de pastas do Android: em itens antigos (sem marca) indicam backup automático, não álbum. */
private val DEVICE_DIRS = setOf(
    "download", "downloads", "camera", "dcim", "pictures", "movies", "documents", "screenshots", "screenrecorder",
    "screen recordings", "screenrecords", "whatsapp images", "whatsapp video", "whatsapp animated gifs", "telegram",
    "instagram", "facebook", "messenger", "twitter", "snapseed", "restored", "bluetooth", "recordings",
    "armazenamento interno", "internal storage",
)

/** Álbum criado pela pessoa (ou antigo, sem marca e sem nome de pasta do Android). */
private fun isUserAlbum(title: String, items: List<VaultItem>, created: Set<String>): Boolean {
    fun norm(n: String) = n.trim().replace(Regex("\\s+"), " ").lowercase()
    val name = norm(title)
    return created.any { norm(it) == name } || items.any { it.manualAlbum } || (name !in DEVICE_DIRS && items.any { !it.backupOrigin })
}

/** Mesma normalização do nome de álbum usada por Vault.setOrigin. */
private fun albumKey(n: String): String = n.replace(Regex("[\\r\\n]+"), " ").trim().take(80)

// Últimos totais calculados: reabrir a aba mostra o valor na hora, sem piscar zero.
private var lastFilesUsed = 0L
private var lastDupExtra = 0
private var lastMenuStats = List(3) { 0 to 0L }
private var lastUserAlbums: List<HubGroup> = emptyList()

private class ResultRows(
    val group: String?, val media: List<VaultItem>, val files: List<VaultItem>,
    val rows: List<GRow>, val positions: Map<Long, Int>,
    val idsByDay: Map<Int, List<Long>>, val idsByMonth: Map<Int, List<Long>>,
)

private fun buildResultRows(group: String?, results: List<VaultItem>, mosaic: Boolean, cols: Int): ResultRows {
    val (media, files) = results.partition { it.isMedia }
    val out = ArrayList<GRow>(media.size + 32)
    var last = Int.MIN_VALUE
    for (m in media) {
        val d = dayKey(m.date)
        if (d != last) { out.add(GHeader(fmtDay(m.date), d, out.size)); last = d }
        out.add(GCell(m))
    }
    val rows = if (mosaic && group != "sc:doc") toMosaic(out, cols) else out
    return ResultRows(
        group, media, files, rows, media.withIndex().associate { it.value.msgId to it.index },
        media.groupBy({ dayKey(it.date) }, { it.msgId }), media.groupBy({ monthOfDay(dayKey(it.date)) }, { it.msgId }),
    )
}

private class HubData(
    val origins: List<HubGroup>,
    val shortcuts: List<HubGroup> = emptyList(),
    val places: HubGroup? = null, // fotos e vídeos com localização
) {
    val byId: Map<String, HubGroup> by lazy { (origins + shortcuts + listOfNotNull(places)).associateBy { it.id } }
}

private fun buildHub(all: List<VaultItem>): HubData {
    val pool = all.filter { it.showInGallery && it.folder.isEmpty() }
    // Álbuns = pastas do aparelho de onde os arquivos foram enviados (Câmera, WhatsApp, Capturas…).
    val origins = pool.filter { it.origin.isNotEmpty() }.groupBy { it.origin }
        .map { (k, v) -> HubGroup("origin:$k", k, v) }.sortedByDescending { it.items.size }
    // Tipos de mídia: olham o cofre todo (inclusive pastas e arquivos), não só a tela inicial da Galeria.
    val shortcuts = listOf(
        HubGroup("sc:video", tr(R.string.videos), all.filter { it.isVideo }),
        HubGroup("sc:gif", "GIFs", all.filter { it.mime == "image/gif" }),
        HubGroup("sc:pdf", "PDFs", all.filter { it.mime == "application/pdf" || it.name.endsWith(".pdf", true) }),
        HubGroup("sc:doc", tr(R.string.documents), all.filter { isDocument(it) }),
        HubGroup("sc:music", tr(R.string.music), all.filter { isAudioFile(it) }),
        HubGroup("sc:fav", tr(R.string.favorites), all.filter { it.fav }),
        HubGroup("sc:photo", tr(R.string.photos), all.filter { it.isImage && it.mime != "image/gif" }),
    )
    // Tipos de mídia: o tipo do último envio vem primeiro (data da mensagem mais recente de cada tipo).
    val byLastUpload = shortcuts.sortedByDescending { g -> g.items.maxOfOrNull { it.sentAt } ?: 0 }
    val places = HubGroup("sc:place", tr(R.string.places), all.filter { it.isMedia && it.mime != "image/gif" && it.geo.isNotBlank() })
    return HubData(origins, byLastUpload, places)
}

private val DOC_MIMES = setOf(
    "application/pdf", "application/rtf", "application/msword", "application/epub+zip",
    "text/plain", "text/csv", "text/markdown", "text/rtf", "text/richtext",
)
private val DOC_EXTS = setOf("pdf", "txt", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp", "rtf", "csv", "md", "epub")

/** Documento = PDF, texto, planilhas, apresentações e afins (não inclui fotos nem vídeos). */
private fun isDocument(x: VaultItem): Boolean {
    if (x.isMedia) return false
    val m = x.mime.lowercase()
    if (m in DOC_MIMES || m.startsWith("application/vnd.ms-") || m.startsWith("application/vnd.openxmlformats-officedocument.") ||
        m.startsWith("application/vnd.oasis.opendocument.")) return true
    return x.name.substringAfterLast('.', "").lowercase() in DOC_EXTS
}

private fun fmtCount(n: Int): String = String.format(java.util.Locale.getDefault(), "%,d", n)

@Composable
private fun SearchHub(vault: Vault, hz: HazeState, chrome: ChromeState, prefs: Prefs, onRefresh: () -> Unit, onClose: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    // Puxar para atualizar, igual às outras abas (o indicador é liberado mesmo se o recarregamento terminar rápido).
    val loadingNow by vault.loading.collectAsState()
    val pullS = rememberPullToRefreshState()
    var pulledS by remember { mutableStateOf(false) }
    LaunchedEffect(pulledS) { if (pulledS) { delay(800); pulledS = false } }
    val refreshingS = loadingNow || pulledS
    val chromeConn = remember(chrome) { chrome.connection() }
    val all by vault.items.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var groupId by rememberSaveable { mutableStateOf<String?>(null) }
    // Pinça para mudar as colunas de mídia/álbuns: mesma preferência e mesmo comportamento da Galeria (Documentos ficam de fora).
    // Cada card (tipo de mídia, pasta do aparelho, álbum…) lembra o seu próprio zoom; sem zoom salvo usa o padrão da Galeria.
    val startCols = remember(groupId) { (groupId?.let { prefs.colsFor("s:$it") } ?: prefs.galleryCols).coerceIn(2, 7) }
    var rcols by remember(groupId) { mutableIntStateOf(startCols) }
    // Seleção dentro de álbum/tipo de mídia: mesma barra e mesmo estilo de Arquivos.
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var rsel by remember { mutableStateOf(setOf<Long>()) }
    var rMoving by remember { mutableStateOf(false) }
    var rDeleting by remember { mutableStateOf(false) }
    var rTagging by remember { mutableStateOf(false) }
    val rSelecting = rsel.isNotEmpty()
    // Seleção de álbuns (tela inicial): mesma barra superior de Galeria/Arquivos.
    var selAlbums by remember { mutableStateOf(setOf<String>()) }
    var albumMoveIds by remember { mutableStateOf(setOf<String>()) }
    val aSelecting = selAlbums.isNotEmpty()
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(groupId, query) { rsel = emptySet(); selAlbums = emptySet() }
    LaunchedEffect(rcols, groupId) { if (groupId != null && rcols != startCols) prefs.setColsFor("s:$groupId", rcols) }
    var viewer by remember { mutableStateOf<Pair<List<VaultItem>, Int>?>(null) } // lista congelada ao abrir: atualizações não recriam o visualizador
    var fileSheet by remember { mutableStateOf<VaultItem?>(null) }
    var trashOpen by rememberSaveable { mutableStateOf(false) }
    val trashed by vault.trashedItems.collectAsState()
    var dupOpen by remember { mutableStateOf(false) }
    var cofreOpen by remember { mutableStateOf(false) } // não é "saveable": sempre pede a senha de novo
    var albumRename by remember { mutableStateOf<HubGroup?>(null) }
    var albumMove by remember { mutableStateOf<HubGroup?>(null) }
    var albumsAll by remember { mutableStateOf(false) }
    var addingAlbum by remember { mutableStateOf(false) }
    var pickingFor by remember { mutableStateOf<String?>(null) }
    val la = rememberLocalAlbums(vault) // pastas do aparelho com fotos/vídeos (backup e "Liberar espaço")
    // A barra de pesquisa não fica na tela inicial: só dentro de um álbum/tipo de mídia, ou quando aberta tocando em "Buscar" de novo.
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var focusTick by remember { mutableIntStateOf(0) }
    // Grupos de arquivos com o mesmo nome (sem diferenciar maiúsculas); em cada grupo o mais antigo vem primeiro.
    val onHome = groupId == null && query.isBlank()
    val dupExtra by produceState(lastDupExtra, all, onHome) {
        if (onHome) {
            value = withContext(Dispatchers.Default) {
                val seen = HashSet<String>(all.size)
                all.count { it.name.isNotBlank() && !seen.add(it.name.trim().lowercase()) }
            }
            lastDupExtra = value
        }
    }
    val dupes by produceState<List<List<VaultItem>>?>(null, all, dupOpen) {
        value = if (!dupOpen) null else withContext(Dispatchers.Default) {
            all.filter { it.name.isNotBlank() }
                .groupBy { it.name.trim().lowercase() }
                .values.filter { it.size > 1 }
                .map { g -> g.sortedWith(compareBy({ it.date }, { it.msgId })) }
                .sortedByDescending { it.size }
        }
    }
    val focus = remember { FocusRequester() }
    val kb = LocalSoftwareKeyboardController.current
    BackHandler { if (groupId != null) groupId = null else if (query.isNotEmpty()) query = "" else if (searchOpen) searchOpen = false else if (albumsAll) albumsAll = false else onClose() }
    // Toque em "Buscar" na barra: dentro de um álbum/tipo de mídia (ou Lixeira, duplicados, "Ver todos") volta à tela
    // inicial de Buscar; já na tela inicial, abre e foca a busca.
    var seenSearchHome by remember { mutableIntStateOf(chrome.searchHome) }
    LaunchedEffect(chrome.searchHome) {
        if (chrome.searchHome != seenSearchHome) {
            seenSearchHome = chrome.searchHome
            if (la.opened != null || groupId != null || trashOpen || dupOpen || albumsAll) {
                la.closeOpened(); groupId = null; query = ""; trashOpen = false; dupOpen = false; cofreOpen = false; albumsAll = false; searchOpen = false
            } else {
                searchOpen = true
                focusTick++
            }
        }
    }
    LaunchedEffect(focusTick) {
        if (focusTick > 0) {
            delay(60) // dá tempo da barra aparecer antes de focar
            runCatching { focus.requestFocus() }
            kb?.show()
        }
    }
    // Ao trocar de sub-aba a barra volta expandida (a nova lista começa no topo).
    LaunchedEffect(groupId, trashOpen, dupOpen) { chrome.visible = true }

    val data by produceState(lastHub ?: HubData(emptyList(), emptyList()), all) {
        value = withContext(Dispatchers.Default) { buildHub(all) }.also { lastHub = it }
    }
    val group = groupId?.let { data.byId[it] }
    val places = rememberPlaces(data.places?.items.orEmpty())
    var placesOpen by remember { mutableStateOf<String?>(null) }
    // "Álbuns": os criados pela pessoa (marcados no Telegram, voltam ao reinstalar). Envio/backup não cria álbum.
    // Itens antigos, sem marca, continuam aparecendo, menos os com nome de pasta padrão do Android.
    val userAlbums by produceState(lastUserAlbums, data, prefs.createdAlbums) {
        val created = prefs.createdAlbums
        value = withContext(Dispatchers.Default) {
            data.origins.filter { isUserAlbum(it.title, it.items, created) }.sortedBy { it.title.lowercase() }
        }
        lastUserAlbums = value
    }
    val searching = query.isNotBlank() || groupId != null
    // O resultado é sempre amarrado à aba (groupId) e à busca atuais: o produceState mantém o valor antigo enquanto
    // recalcula, e era isso que mostrava por um instante as imagens da aba/lista anterior ao tocar em Vídeos, GIFs etc.
    val resKey = groupId to query.trim()
    val computed by produceState<Pair<Pair<String?, String>, List<VaultItem>>?>(null, data, groupId, query) {
        val key = groupId to query.trim()
        val list = withContext(Dispatchers.Default) {
            val q = query.trim()
            // Aba aberta mas o grupo ainda não existe (índice carregando): vazio, nunca "todas as mídias".
            if (groupId != null && group == null) return@withContext emptyList<VaultItem>()
            val pool = group?.items ?: all
            val ds = if (q.isEmpty()) null else dateSpec(q)
            (if (q.isEmpty()) pool else pool.filter {
                (ds != null && dateMatches(ds, it.date)) || it.name.contains(q, true) || it.folder.contains(q, true) || it.labels.contains(q, true) || it.origin.contains(q, true)
            }).sortedByDescending { it.date }
        }
        value = key to list
    }
    val resultsOrNull: List<VaultItem>? = computed?.takeIf { it.first == resKey }?.second

    // Última lista boa, só reaproveitada na MESMA aba e enquanto se digita (evita piscar a cada letra).
    val lastResults = remember { arrayOfNulls<Pair<String?, List<VaultItem>>>(1) }
    // Com o visualizador aberto a lista de trás fica congelada: não recompõe nem remonta a grade.
    val results: List<VaultItem> = if (viewer != null) lastResults[0]?.second ?: emptyList()
    else resultsOrNull?.also { lastResults[0] = groupId to it }
        ?: lastResults[0]?.takeIf { it.first == groupId && query.isNotBlank() }?.second
        ?: emptyList()
    val focusMgr = androidx.compose.ui.platform.LocalFocusManager.current

    if (addingAlbum) {
        var nome by remember { mutableStateOf("") }
        GlassAlertDialog(
            onDismissRequest = { addingAlbum = false },
            title = { Text(tr(R.string.create_album)) },
            text = { OutlinedTextField(nome, { nome = it }, singleLine = true, label = { Text(tr(R.string.album_name)) }) },
            confirmButton = { TextButton(enabled = nome.isNotBlank(), onClick = { pickingFor = albumKey(nome); addingAlbum = false }) { Text(tr(R.string.pick_photos)) } },
            dismissButton = { TextButton(onClick = { addingAlbum = false }) { Text(tr(R.string.cancel)) } },
        )
    }
    pickingFor?.let { nome ->
        val media by produceState(emptyList<VaultItem>(), all) {
            value = withContext(Dispatchers.Default) { all.filter { it.showInGallery && it.folder.isEmpty() }.sortedByDescending { it.date } }
        }
        AlbumPicker(nome, media, vault, onClose = { pickingFor = null }) { chosen ->
            prefs.createdAlbums = prefs.createdAlbums + nome
            vault.setOrigin(chosen, nome)
            pickingFor = null
        }
    }
    albumRename?.let { g ->
        var nome by remember(g.id) { mutableStateOf(g.title) }
        GlassAlertDialog(
            onDismissRequest = { albumRename = null },
            title = { Text(tr(R.string.rename_album), fontSize = 18.sp) },
            text = { OutlinedTextField(nome, { nome = it }, singleLine = true, label = { Text(tr(R.string.new_name)) }) },
            confirmButton = {
                TextButton(enabled = nome.isNotBlank() && nome.trim() != g.title, onClick = { prefs.createdAlbums = prefs.createdAlbums - g.title + albumKey(nome); vault.setOrigin(g.items, nome); albumRename = null; selAlbums = emptySet() }) { Text(tr(R.string.rename)) }
            },
            dismissButton = { TextButton(onClick = { albumRename = null }) { Text(tr(R.string.cancel)) } },
        )
    }
    albumMove?.let { g ->
        var novo by remember(g.id) { mutableStateOf("") }
        GlassAlertDialog(
            onDismissRequest = { albumMove = null },
            title = { Text(tr(R.string.move_everything_from_x_to, g.title), maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 18.sp) },
            text = {
                Column {
                    LazyColumn(Modifier.heightIn(max = 240.dp)) {
                        items(userAlbums.filter { it.id != g.id && it.id !in albumMoveIds }, key = { it.id }) { o ->
                            Text(
                                "${o.title}  ·  ${o.items.size}", fontSize = 16.sp,
                                modifier = Modifier.fillMaxWidth().clickable { prefs.createdAlbums = prefs.createdAlbums - g.title - userAlbums.filter { it.id in albumMoveIds }.map { it.title }.toSet() + o.title; vault.setOrigin(g.items, o.title); albumMove = null; selAlbums = emptySet() }.padding(vertical = 12.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(novo, { novo = it }, singleLine = true, label = { Text(tr(R.string.or_a_new_album)) })
                }
            },
            confirmButton = {
                TextButton(enabled = novo.isNotBlank() && novo.trim() != g.title, onClick = { prefs.createdAlbums = prefs.createdAlbums - userAlbums.filter { it.id in albumMoveIds }.map { it.title }.toSet() + albumKey(novo); vault.setOrigin(g.items, novo); albumMove = null; selAlbums = emptySet() }) { Text(tr(R.string.move_to_new)) }
            },
            dismissButton = { TextButton(onClick = { albumMove = null }) { Text(tr(R.string.cancel)) } },
        )
    }

    Box(Modifier.fillMaxSize().background(cs.background)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
            if (groupId != null || searchOpen || query.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(cs.surfaceContainerHigh)
                        .clickable {
                            if (groupId != null) groupId = null
                            else if (searchOpen || query.isNotEmpty()) { searchOpen = false; query = ""; kb?.hide() }
                            else onClose()
                        },
                    contentAlignment = Alignment.Center,
                ) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
                Spacer(Modifier.width(14.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(color = cs.onSurface, fontSize = 18.sp),
                    cursorBrush = SolidColor(cs.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { kb?.hide() }),
                    modifier = Modifier.weight(1f).focusRequester(focus),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) Text(tr(R.string.search_photos_and_files), color = cs.onSurfaceVariant, fontSize = 18.sp)
                            inner()
                        }
                    },
                )
                if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Ic.Close, tr(R.string.clear), tint = cs.onSurfaceVariant) }
            }
            PullToRefreshBox(
                isRefreshing = refreshingS, onRefresh = { pulledS = true; onRefresh() }, state = pullS, modifier = Modifier.fillMaxSize(),
            ) {
            Column(Modifier.fillMaxSize()) {
            if (!searching) {
                LazyColumn(Modifier.fillMaxSize().nestedScroll(chromeConn).vaultHazeSource(hz), contentPadding = PaddingValues(bottom = 130.dp)) {
                    if (!albumsAll) {
                        item { HubTitle(tr(R.string.manage)) }
                        item {
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(start = 16.dp, end = 16.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ManageCard(Ic.Lock, tr(R.string.vault), tr(R.string.protected_label), 0, Modifier.weight(1f)) {
                                    val act = ctx.findActivity()
                                    if (act == null || !canAuthenticate(ctx)) android.widget.Toast.makeText(ctx, tr(R.string.set_a_screen_lock_on_the), android.widget.Toast.LENGTH_LONG).show()
                                    else authenticate(act, tr(R.string.open_vault)) { ok -> if (ok) cofreOpen = true }
                                }
                                ManageCard(Ic.Star, tr(R.string.favorites), tr(R.string.from_gallery), all.count { it.fav }, Modifier.weight(1f)) { groupId = "sc:fav" }
                            }
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ManageCard(Ic.Delete, tr(R.string.trash), tr(R.string.deleted_items), trashed.size, Modifier.weight(1f)) { trashOpen = true }
                                ManageCard(Ic.File, tr(R.string.duplicates), tr(R.string.free_up_space), dupExtra, Modifier.weight(1f)) { dupOpen = true }
                            }
                        }
                    }
                    // ---------- Álbuns: pastas do aparelho com fotos/vídeos sem backup (e as que já têm, com a nuvem) ----------
                    val localList = la.albums?.sortedByDescending { it.key in prefs.pinnedFolders }
                    item {
                        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(tr(R.string.folders_on_this_device), fontSize = 22.sp)
                                Text(tr(R.string.device_folders_not_backed_up), fontSize = 14.sp, color = cs.onSurfaceVariant)
                            }
                            if (albumsAll) Text(tr(R.string.back), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = cs.onSurfaceVariant, modifier = Modifier.clip(Pill).clickable { albumsAll = false }.padding(8.dp))
                            else if ((localList?.size ?: 0) > 4) Text(tr(R.string.see_all_2), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = cs.onSurfaceVariant, modifier = Modifier.clip(Pill).clickable { albumsAll = true }.padding(8.dp))
                        }
                    }
                    when {
                        !la.permOk -> item {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(20.dp)).background(cs.surfaceContainer).padding(16.dp)) {
                                Text(tr(R.string.to_list_the_device_folders_and), fontSize = 14.sp, color = cs.onSurfaceVariant)
                                Spacer(Modifier.height(12.dp))
                                Button(modifier = Modifier.fillMaxWidth().height(44.dp), onClick = la.requestPerm) { Text(tr(R.string.allow_access)) }
                            }
                        }
                        localList == null -> item {
                            Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(tr(R.string.reading_device_folders), color = cs.onSurfaceVariant)
                            }
                        }
                        localList.isEmpty() -> item {
                            Text(tr(R.string.all_device_folders_are_backed_up), color = cs.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                        }
                        albumsAll -> items(localList.chunked(3), key = { "lf:" + it.first().key }) { trio ->
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                trio.forEach { al -> LocalAlbumTall(al, Modifier.weight(1f).aspectRatio(0.69f), active = al.key in prefs.autoBackup) { la.onTap(al) } }
                                repeat(3 - trio.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                        else -> item {
                            // Carrossel deslizante (estilo Google Fotos): cartões altos com o ícone de backup no canto.
                            val folderRow = androidx.compose.foundation.lazy.rememberLazyListState()
                            // A pasta que subiu para o começo precisa ficar visível.
                            LaunchedEffect(localList.firstOrNull()?.key) { folderRow.scrollToItem(0) }
                            LazyRow(state = folderRow, contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(localList, key = { it.key }) { al ->
                                    LocalAlbumTall(al, Modifier.width(TallCardW).height(TallCardH), active = al.key in prefs.autoBackup) { la.onTap(al) }
                                }
                            }
                        }
                    }
                    // ---------- Álbuns criados (Galeria › selecionar › Criar álbum) e de origem dos envios ----------
                    if (!albumsAll) {
                        item {
                            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 26.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(tr(R.string.albums), fontSize = 22.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    if (!albumsAll) {
                        item {
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(userAlbums, key = { "alb:" + it.id }) { g ->
                                    fun toggleAlbum() { selAlbums = if (g.id in selAlbums) selAlbums - g.id else selAlbums + g.id }
                                    AlbumTall(
                                        g, vault, Modifier.width(TallCardW).height(TallCardH), g.id in selAlbums,
                                        onLong = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); toggleAlbum() },
                                    ) { if (aSelecting) toggleAlbum() else groupId = g.id }
                                }
                                item(key = "alb:add") { AddAlbumCard(Modifier.width(TallCardW).height(TallCardH)) { addingAlbum = true } }
                            }
                        }
                    }
                    // ---------- Lugares: só fotos com localização ----------
                    if (!albumsAll) {
                        item {
                            if (places.isEmpty() && data.places?.items.isNullOrEmpty()) {
                                HubTitle(tr(R.string.places))
                                Text(
                                    tr(R.string.no_photos_or_videos_with_location), color = cs.onSurfaceVariant, fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                                )
                            } else PlacesSection(places, vault) { placesOpen = it }
                        }
                    }
                    if (!albumsAll) {
                        item { HubTitle(tr(R.string.media_types)) }
                        item {
                            LazyRow(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(data.shortcuts.filter { it.items.isNotEmpty() && it.id != "sc:fav" }, key = { it.id }) { g ->
                                    KindChip(
                                        when (g.id) { "sc:video" -> Ic.Play; "sc:pdf", "sc:doc" -> Ic.File; "sc:fav" -> Ic.Star; "sc:music" -> Ic.Music; else -> Ic.Image },
                                        g.title, g.items.size,
                                    ) { groupId = g.id }
                                }
                            }
                        }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (group != null) {
                        Row(
                            Modifier.clip(Pill).background(cs.primary.copy(alpha = 0.2f)).clickable { groupId = null }.padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(group.title, fontSize = 15.sp, color = cs.onSurface)
                            Spacer(Modifier.width(4.dp))
                            Icon(Ic.Close, tr(R.string.remove_filter), tint = cs.onSurface, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(if (results.isEmpty() && resultsOrNull == null) "" else if (results.size == 1) tr(R.string.s_1_item) else tr(R.string.x_items, results.size), color = cs.onSurfaceVariant, fontSize = 14.sp)
                }
                if (results.isEmpty() && resultsOrNull != null) {
                    Text(tr(R.string.nothing_found), color = cs.onSurfaceVariant, modifier = Modifier.padding(32.dp))
                } else {
                    // Separação, datas e Mosaico montados em segundo plano. Tudo sai junto, para a grade e o
                    // visualizador nunca usarem listas de momentos diferentes.
                    val mosaic = prefs.galleryMosaic
                    val built by produceState<ResultRows?>(null, results, mosaic, rcols, groupId) {
                        val list = results; val group = groupId; val cols = rcols
                        value = withContext(Dispatchers.Default) { buildResultRows(group, list, mosaic, cols) }
                    }
                    val view = built?.takeIf { it.group == groupId }
                    val mediaRes = view?.media ?: emptyList()
                    val fileRes = view?.files ?: emptyList()
                    val dated = view?.rows ?: emptyList()
                    val posOf = view?.positions ?: emptyMap()
                    val resGrid = rememberLazyGridState()
                    Box(Modifier.fillMaxSize()) {
                    LazyVerticalGrid(
                        GridCells.Fixed(rcols), Modifier.fillMaxSize().nestedScroll(chromeConn).vaultHazeSource(hz).pinchColumns({ rcols }, { groupId != "sc:doc" }) { rcols = it }, state = resGrid,
                        contentPadding = PaddingValues(bottom = 130.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp), verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items(
                            dated, key = { it.key },
                            span = { r -> if (r is GCell) GridItemSpan(1) else GridItemSpan(maxLineSpan) },
                            contentType = { it::class },
                        ) { r ->
                            when (r) {
                                is GHeader -> {
                                    val dayIds = view?.idsByDay?.get(r.day).orEmpty()
                                    val daySel = dayIds.isNotEmpty() && rsel.containsAll(dayIds)
                                    DayHeader(
                                        r.label, rSelecting, daySel,
                                        onToggle = { rsel = if (daySel) rsel - dayIds.toSet() else rsel + dayIds },
                                        onMonth = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            rsel = rsel + view?.idsByMonth?.get(monthOfDay(r.day)).orEmpty()
                                        },
                                    )
                                }
                                is GCell -> SelectableCell(
                                    r.item, vault, r.item.msgId in rsel, rSelecting,
                                    onClick = {
                                        if (rSelecting) rsel = if (r.item.msgId in rsel) rsel - r.item.msgId else rsel + r.item.msgId
                                        else { kb?.hide(); focusMgr.clearFocus(); viewer = mediaRes to (posOf[r.item.msgId] ?: 0) }
                                    },
                                    onLong = { rsel = if (r.item.msgId in rsel) rsel - r.item.msgId else rsel + r.item.msgId },
                                )
                                is GMosaic -> MosaicRowView(
                                    r, vault, { it.msgId in rsel }, rSelecting,
                                    onClick = { m ->
                                        if (rSelecting) rsel = if (m.msgId in rsel) rsel - m.msgId else rsel + m.msgId
                                        else { kb?.hide(); focusMgr.clearFocus(); viewer = mediaRes to (posOf[m.msgId] ?: 0) }
                                    },
                                    onLong = { m -> rsel = if (m.msgId in rsel) rsel - m.msgId else rsel + m.msgId },
                                )
                            }
                        }
                        if (fileRes.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "files-title") { HubTitle(tr(R.string.files)) }
                            items(fileRes, key = { "f${it.msgId}" }, span = { GridItemSpan(maxLineSpan) }) { f ->
                                FileRow(Ic.File, cs.onSurfaceVariant, f.name, (if (f.folder.isNotEmpty()) f.folder + "  ·  " else "") + fmtDateTime(f.date), fmtSize(f.size),
                                    onLong = { rsel = if (f.msgId in rsel) rsel - f.msgId else rsel + f.msgId },
                                    selected = f.msgId in rsel, selecting = rSelecting, vault = vault, file = f,
                                ) { if (rSelecting) rsel = if (f.msgId in rsel) rsel - f.msgId else rsel + f.msgId else fileSheet = f }
                            }
                        }
                    }
                    // Alça lateral de rolagem rápida, igual à da Galeria; o balão mostra o dia e a posição.
                    GridScrollbar(resGrid, 8.dp, 150.dp, vault) { idx ->
                        val m = (dated.getOrNull(idx) as? GCell)?.item ?: (dated.getOrNull(idx + 1) as? GCell)?.item
                        m?.let { ScrubInfo(fmtDay(it.date), tr(R.string.position_of, (posOf[it.msgId] ?: 0) + 1, mediaRes.size), it) }
                    }
                    }
                }
            }
            }
            }
        }
    }
    val rItems = remember(resultsOrNull, rsel) { (resultsOrNull ?: emptyList()).filter { it.msgId in rsel } }
    val rTotal = remember(rItems) { rItems.sumOf { it.size } }
    BackHandler(enabled = rSelecting) { rsel = emptySet() }
    BackHandler(enabled = aSelecting) { selAlbums = emptySet() }
    SideEffect { chrome.selecting = rSelecting || aSelecting }
    DisposableEffect(Unit) { onDispose { chrome.selecting = false } }
    SideEffect {
        chrome.selectionCount = rsel.size + selAlbums.size
        chrome.selectionDownload = if (rSelecting) ({ downloadMany(ctx, vault, rItems); rsel = emptySet() }) else null
    }
    DisposableEffect(Unit) { onDispose { chrome.selectionDownload = null; chrome.selectionCount = 0 } }
    // zIndex acima da grade: a barra (com o vidro da grade atrás) nunca fica transparente nem escondida.
    Box(Modifier.fillMaxSize().zIndex(10f)) {
        AnimatedVisibility(
            aSelecting, Modifier.align(Alignment.TopCenter).zIndex(10f),
            enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut(),
        ) {
            val chosenAlbums = userAlbums.filter { it.id in selAlbums }
            SelectionBar(
                hz, selAlbums.size,
                onClose = { selAlbums = emptySet() },
                onAll = { selAlbums = userAlbums.map { it.id }.toSet() },
 vault = vault, items = { chosenAlbums.flatMap { it.items } },
                onNone = { selAlbums = emptySet() },
                totalSize = chosenAlbums.sumOf { g -> g.items.sumOf { it.size } },
                onMove = {
                    if (chosenAlbums.isNotEmpty()) {
                        albumMoveIds = chosenAlbums.map { it.id }.toSet()
                        albumMove = if (chosenAlbums.size == 1) chosenAlbums.first() else HubGroup("multi", tr(R.string.x_albums, chosenAlbums.size), chosenAlbums.flatMap { it.items })
                    }
                },
                onDelete = null,
                onVault = { vault.setSecret(chosenAlbums.flatMap { it.items }, emptyList(), true); selAlbums = emptySet(); Toast.makeText(ctx, tr(R.string.moving_to_vault), Toast.LENGTH_SHORT).show() },
                onRename = { if (chosenAlbums.size == 1) albumRename = chosenAlbums.first() else Toast.makeText(ctx, tr(R.string.select_only_1_album_to_rename), Toast.LENGTH_SHORT).show() },
                unit = tr(R.string.album_2), units = tr(R.string.albums_2),
                modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        AnimatedVisibility(
            rSelecting, Modifier.align(Alignment.TopCenter).zIndex(10f),
            enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut(),
        ) {
            SelectionBar(
                hz, rsel.size,
                onClose = { rsel = emptySet() },
                onAll = { rsel = (resultsOrNull ?: emptyList()).map { it.msgId }.toSet() },
 vault = vault, items = { rItems },
                totalSize = rTotal,
                onSimilar = { val l = resultsOrNull ?: emptyList(); val ks = rItems.map { similarKey(it) }.toSet(); rsel = l.filter { similarKey(it) in ks }.map { it.msgId }.toSet() },
                onNone = { rsel = emptySet() },
                onVault = { vault.setSecret(rItems, emptyList(), true); rsel = emptySet(); Toast.makeText(ctx, tr(R.string.moving_to_vault), Toast.LENGTH_SHORT).show() },
                onMove = { rMoving = true },
                onDelete = { rDeleting = true },
                onTag = if (data.origins.any { it.id == groupId }) ({ rTagging = true }) else null,
                hideAlbum = groupId != null && data.origins.none { it.id == groupId },
                modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
    if (rTagging) TagSheet(rItems, vault) { rTagging = false; rsel = emptySet() }
    if (rMoving) {
        MoveDialog(tr(R.string.move_x_item_s_to, rItems.size), allFolderPaths(all), onDismiss = { rMoving = false }) { dest ->
            rMoving = false
            val l = rItems
            rsel = emptySet()
            moveMany(scope, ctx, vault, l, dest)
        }
    }
    if (rDeleting) {
        ConfirmDeleteDialog(
            if (rItems.size == 1) tr(R.string.s_1_item) else tr(R.string.x_items, rItems.size),
            onConfirm = { rDeleting = false; val l = rItems; rsel = emptySet(); deleteMany(scope, ctx, vault, l) },
            onDismiss = { rDeleting = false },
        )
    }
    viewer?.let { (l, i) -> CompositionLocalProvider(LocalCanTag provides data.origins.any { it.id == groupId }) { MediaViewer(l, i, vault) { viewer = null } } }
    fileSheet?.let { ItemSheet(it, vault) { fileSheet = null } }
    placesOpen?.let { PlacesScreen(places, vault, it) { placesOpen = null } }
    la.opened?.let { LocalAlbumScreen(it, la, prefs) }
    if (trashOpen) TrashScreen(vault, hz, prefs) { trashOpen = false }
    if (dupOpen) dupes?.let { found -> DuplicatesScreen(vault, found) { dupOpen = false } }
    if (cofreOpen) CofreScreen(vault, prefs, hz) { cofreOpen = false }
}

/** Tela de duplicados: cada nome em uma linha, com o original e as cópias lado a lado; toque marca para excluir. */
@Composable
private fun DuplicatesScreen(vault: Vault, dupes: List<List<VaultItem>>, onClose: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var sel by remember { mutableStateOf(setOf<Long>()) }
    var busy by remember { mutableStateOf(false) }
    val existing = remember(dupes) { dupes.flatMap { g -> g.map { it.msgId } }.toHashSet() }
    val chosen = sel.filter { it in existing }
    // Em Dialog para cobrir a barra flutuante (o botão de excluir ficava escondido embaixo dela).
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
    Column(Modifier.fillMaxSize().background(cs.background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
            Column(Modifier.weight(1f)) {
                Text(tr(R.string.duplicate_files), fontSize = 20.sp)
                if (dupes.isNotEmpty()) Text(tr(R.string.x_x_x_copies, dupes.size, if (dupes.size == 1) tr(R.string.name_2) else tr(R.string.names), dupes.sumOf { it.size - 1 }), fontSize = 12.sp, color = cs.onSurfaceVariant)
            }
        }
        if (dupes.isEmpty()) {
            Text(tr(R.string.no_files_with_the_same_name), color = cs.onSurfaceVariant, modifier = Modifier.padding(24.dp))
        } else {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { sel = dupes.flatMap { g -> g.drop(1).map { it.msgId } }.toSet() }) { Text(tr(R.string.all_copies), maxLines = 1) }
                FilledTonalButton(onClick = { sel = dupes.map { it.last().msgId }.toSet() }) { Text(tr(R.string.only_the_newest), maxLines = 1) }
                TextButton(onClick = { sel = emptySet() }, enabled = sel.isNotEmpty()) { Text(tr(R.string.clear), maxLines = 1) }
            }
            Text(
                tr(R.string.the_oldest_of_each_name_is),
                fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(dupes, key = { it.first().msgId }) { g ->
                    Column(Modifier.padding(vertical = 8.dp)) {
                        Text("${g.first().name}  ×${g.size}", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 20.dp))
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                            itemsIndexed(g, key = { _, x -> x.msgId }) { idx, x ->
                                val on = x.msgId in sel
                                Column(Modifier.width(104.dp).clip(RoundedCornerShape(12.dp)).clickable { sel = if (on) sel - x.msgId else sel + x.msgId }) {
                                    Box(Modifier.size(104.dp).clip(RoundedCornerShape(12.dp)).background(cs.surfaceContainer)) {
                                        if (x.isMedia) Thumb(x, vault, Modifier.fillMaxSize())
                                        else FileArt(x, vault, Modifier.align(Alignment.Center).size(64.dp))
                                        if (on) Box(Modifier.fillMaxSize().background(cs.error.copy(alpha = 0.28f)))
                                        Box(
                                            Modifier.padding(6.dp).size(22.dp).clip(CircleShape).align(Alignment.TopEnd)
                                                .background(if (on) cs.error else Color.Black.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.Center,
                                        ) { if (on) Icon(Ic.Check, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                                    }
                                    Text(if (idx == 0) tr(R.string.original) else tr(R.string.copy_x, idx), fontSize = 12.sp, color = if (idx == 0) cs.primary else cs.onSurface, modifier = Modifier.padding(top = 4.dp))
                                    Text(fmtDateTime(x.date), fontSize = 11.sp, color = cs.onSurfaceVariant, maxLines = 1)
                                    Text(fmtSize(x.size), fontSize = 11.sp, color = cs.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
            Button(
                enabled = chosen.isNotEmpty() && !busy,
                colors = ButtonDefaults.buttonColors(containerColor = cs.error, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                onClick = {
                    val victims = dupes.flatMap { it }.filter { it.msgId in chosen }
                    busy = true
                    scope.launch {
                        try {
                            vault.moveToTrash(victims)
                            sel = emptySet()
                            Toast.makeText(ctx, tr(R.string.x_x_to_the_trash, victims.size, if (victims.size == 1) tr(R.string.copy_moved) else tr(R.string.copies_moved)), Toast.LENGTH_LONG).show()
                        } catch (e: Throwable) {
                            Toast.makeText(ctx, e.message ?: tr(R.string.error_deleting), Toast.LENGTH_LONG).show()
                        } finally { busy = false }
                    }
                },
            ) { Text(if (chosen.isEmpty()) tr(R.string.select_what_to_delete) else tr(R.string.move_x_to_the_trash_2, chosen.size)) }
        }
    }
    }
}

/** Lixeira: itens apagados (restaurar ou apagar de vez). */
@Composable
private fun TrashScreen(vault: Vault, hz: HazeState, prefs: Prefs, onClose: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val list by vault.trashedItems.collectAsState()
    var pick by remember { mutableStateOf<VaultItem?>(null) }
    var emptying by remember { mutableStateOf(false) }
    var delOne by remember { mutableStateOf<VaultItem?>(null) }
    var viewing by remember { mutableStateOf<Long?>(null) }
    val view = rememberFileView(prefs, "trash", if (prefs.trashGrid) 2 else 1)
    val haptic = LocalHapticFeedback.current
    var tsel by remember { mutableStateOf(setOf<Long>()) }
    var delSel by remember { mutableStateOf(false) }
    val tSelecting = tsel.isNotEmpty()
    val tItems = remember(list, tsel) { list.filter { it.msgId in tsel } }
    val tTotal = remember(tItems) { tItems.sumOf { it.size } }
    fun toggle(id: Long) { tsel = if (id in tsel) tsel - id else tsel + id }
    BackHandler { if (tSelecting) tsel = emptySet() else onClose() }
    Box(Modifier.fillMaxSize().background(cs.background)) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
            Text(tr(R.string.trash), fontSize = 22.sp, modifier = Modifier.weight(1f))
            ViewMenu(view)
            if (list.isNotEmpty()) {
                TextButton(onClick = { vault.restoreFromTrash(list); Toast.makeText(ctx, tr(R.string.everything_restored), Toast.LENGTH_SHORT).show() }) { Text(tr(R.string.restore_all)) }
                TextButton(onClick = { emptying = true }) { Text(tr(R.string.empty), color = cs.error) }
            }
        }
        if (list.isEmpty()) {
            Text(tr(R.string.the_trash_is_empty), color = cs.onSurfaceVariant, modifier = Modifier.padding(32.dp))
        } else {
            LazyVerticalGrid(
                GridCells.Fixed(if (view.grid) view.cols else 1), Modifier.fillMaxSize().pinchFiles({ view.grid }, { view.level }) { view.level = it },
                contentPadding = PaddingValues(bottom = 130.dp),
            ) {
                items(list, key = { it.msgId }) { x ->
                    val on = x.msgId in tsel
                    val long = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); toggle(x.msgId) }
                    val click = { if (tSelecting) toggle(x.msgId) else if (x.isMedia) viewing = x.msgId else pick = x }
                    if (view.grid) Box(Modifier.padding(horizontal = 6.dp, vertical = 5.dp)) { CloudFileCard(x, vault, on, tSelecting, view.cols, onLong = long) { click() } }
                    else CloudFileRow(x, vault, on, tSelecting, showFolder = false, onLong = long, compact = view.compact, zoom = view.zoom) { click() }
                }
            }
        }
    }
    AnimatedVisibility(
        tSelecting, Modifier.align(Alignment.TopCenter),
        enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut(),
    ) {
        SelectionBar(
            hz, tsel.size,
            onClose = { tsel = emptySet() },
            onAll = { tsel = list.map { it.msgId }.toSet() },
 vault = vault, items = { tItems },
            onNone = { tsel = emptySet() },
            totalSize = tTotal,
            onMove = {},
            onVault = { vault.setSecret(tItems, emptyList(), true); tsel = emptySet() },
            onRestore = { val l = tItems; tsel = emptySet(); vault.restoreFromTrash(l) },
            onDelete = { delSel = true },
            modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
    }
    if (delSel) {
        ConfirmDeleteDialog(tr(R.string.x_items_from_the_trash, tItems.size), permanent = true, onConfirm = {
            delSel = false
            val l = tItems
            tsel = emptySet()
            scope.launch { try { vault.deleteForever(l) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_deleting), Toast.LENGTH_LONG).show() } }
        }, onDismiss = { delSel = false })
    }
    viewing?.let { id ->
        val media = list.filter { it.isMedia }
        // O índice inicial só vale na abertura; restaurar/excluir apenas tira o item do slide.
        val startAt = remember(id) { media.indexOfFirst { it.msgId == id }.coerceAtLeast(0) }
        MediaViewer(media, startAt, vault, trash = true) { viewing = null }
    }
    pick?.let { x ->
        GlassAlertDialog(
            onDismissRequest = { pick = null },
            title = { Text(x.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            text = { Text(tr(R.string.restore_puts_the_file_back_where)) },
            confirmButton = { TextButton(onClick = { pick = null; vault.restoreFromTrash(listOf(x)) }) { Text(tr(R.string.restore)) } },
            dismissButton = { TextButton(onClick = { pick = null; delOne = x }) { Text(tr(R.string.delete_permanently), color = cs.error) } },
        )
    }
    delOne?.let { x ->
        ConfirmDeleteDialog("\"${x.name}\"", permanent = true, onConfirm = {
            delOne = null
            scope.launch { try { vault.deleteForever(listOf(x)) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_deleting), Toast.LENGTH_LONG).show() } }
        }, onDismiss = { delOne = null })
    }
    if (emptying) {
        ConfirmDeleteDialog(tr(R.string.x_items_from_the_trash, list.size), permanent = true, onConfirm = {
            emptying = false
            val l = list
            scope.launch { try { vault.deleteForever(l) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr(R.string.error_deleting), Toast.LENGTH_LONG).show() } }
        }, onDismiss = { emptying = false })
    }
}

/** Card de tr("Gerenciar", "Manage") (Lixeira, Duplicados): ícone, título, quantidade à direita e uma linha de apoio. */
@Composable
private fun ManageCard(icon: ImageVector, title: String, sub: String, count: Int, modifier: Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    // Os dois cards (Lixeira e Duplicados) têm exatamente a mesma estrutura: título e apoio em 1 linha cada,
    // e a quantidade num selo à direita. Assim ficam do mesmo tamanho, mesmo com números grandes.
    Row(
        modifier.fillMaxHeight().glassCard(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, fontSize = 12.sp, lineHeight = 15.sp, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (count > 0) {
            Spacer(Modifier.width(8.dp))
            Text(
                fmtCount(count), fontSize = 12.sp, color = cs.onSurface, maxLines = 1, softWrap = false,
                modifier = Modifier.clip(Pill).background(cs.surfaceContainerHigh).padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

/** Card de álbum: mosaico de até 4 fotos à esquerda, nome e quantidade à direita. Segurar seleciona (renomear/mover na barra superior). */
/** Tamanho dos cartões altos do carrossel (proporção ~0,69, como na referência). */
private val TallCardW = 112.dp
private val TallCardH = 162.dp

/** Cartão alto: capa cheia, nome centralizado embaixo e, se houver, ícone de backup no canto (estilo Google Fotos). */
@Composable
private fun TallCard(
    title: String, modifier: Modifier, selected: Boolean = false, subtitle: String? = null,
    badge: ImageVector? = null, badgeDesc: String? = null,
    onLong: () -> Unit = {}, onClick: () -> Unit, cover: @Composable BoxScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier.clip(shape).background(cs.surfaceContainerHigh)
            .then(if (selected) Modifier.border(3.dp, cs.primary, shape) else Modifier.glassRim(shape))
            .combinedClickable(onClick = onClick, onLongClick = onLong),
    ) {
        cover()
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.55f)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)))),
        )
        if (selected) Box(Modifier.matchParentSize().background(cs.primary.copy(alpha = 0.25f)))
        // Selo de backup no mesmo estilo do ícone de fixado: círculo escuro translúcido com ícone branco.
        if (badge != null) Box(
            Modifier.align(Alignment.TopEnd).padding(8.dp).size(26.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center,
        ) { Icon(badge, badgeDesc, tint = Color.White, modifier = Modifier.size(16.dp)) }
        if (selected) Icon(Ic.Check, null, tint = Color.White, modifier = Modifier.align(Alignment.TopStart).padding(8.dp).size(24.dp).clip(CircleShape).background(cs.primary).padding(3.dp))
        Column(Modifier.align(Alignment.BottomCenter).padding(horizontal = 8.dp).padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                title, color = Color.White, fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium,
                maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            if (subtitle != null) Text(subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Cartão tracejado com "+": cria um álbum novo. */
@Composable
private fun AddAlbumCard(modifier: Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val line = cs.outlineVariant
    Box(
        modifier.glassCard(RoundedCornerShape(26.dp)).clickable(onClick = onClick).drawBehind {
            drawRoundRect(
                line, cornerRadius = androidx.compose.ui.geometry.CornerRadius(26.dp.toPx()),
                style = Stroke(2.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))),
            )
        },
        contentAlignment = Alignment.Center,
    ) { Icon(Ic.Add, tr(R.string.create_album), tint = cs.onSurfaceVariant, modifier = Modifier.size(24.dp)) }
}

/** Escolha das fotos/vídeos do álbum novo (um álbum só existe no Telegram se tiver itens). */
@Composable
private fun AlbumPicker(name: String, media: List<VaultItem>, vault: Vault, onClose: () -> Unit, onDone: (List<VaultItem>) -> Unit) {
    val cs = MaterialTheme.colorScheme
    var sel by remember { mutableStateOf(setOf<Long>()) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(cs.background).statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Ic.Close, tr(R.string.cancel), tint = cs.onSurface) }
                Text(name, fontSize = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                TextButton(enabled = sel.isNotEmpty(), onClick = { onDone(media.filter { it.msgId in sel }) }) { Text(tr(R.string.create_x, sel.size)) }
            }
            LazyVerticalGrid(GridCells.Fixed(3), Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(media, key = { it.msgId }) { m ->
                    Box(Modifier.aspectRatio(1f).clickable { sel = if (m.msgId in sel) sel - m.msgId else sel + m.msgId }) {
                        Thumb(m, vault, Modifier.fillMaxSize(), badges = false)
                        if (m.msgId in sel) Box(Modifier.matchParentSize().background(cs.primary.copy(alpha = 0.3f))) {
                            Icon(Ic.Check, null, tint = Color.White, modifier = Modifier.padding(6.dp).size(24.dp).clip(CircleShape).background(cs.primary).padding(3.dp))
                        }
                    }
                }
            }
        }
    }
}

/** Álbum criado / de origem dos envios (já está no cofre): capa do primeiro item. */
@Composable
private fun AlbumTall(g: HubGroup, vault: Vault, modifier: Modifier, selected: Boolean, onLong: () -> Unit, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val cover = remember(g.items) {
        val media = g.items.filter { it.isMedia }
        media.firstOrNull { it.thumbFileId != 0 && it.thumbFileId != it.fileId } ?: media.firstOrNull()
    }
    TallCard(g.title, modifier, selected, onLong = onLong, onClick = onClick) {
        if (cover != null) Thumb(cover, vault, Modifier.fillMaxSize(), badges = false)
        else Icon(Ic.Folder, null, tint = cs.onSurfaceVariant, modifier = Modifier.align(Alignment.Center).size(32.dp))
    }
}

/**
 * Dentro de uma pasta do aparelho: grade com as fotos/vídeos (nuvem nos que já têm backup), seleção por toque longo
 * ou pelo botão "Selecionar" e o ícone de upload para enviar o que foi escolhido (ou a pasta toda, se nada estiver escolhido).
 */
@Composable
private fun LocalAlbumScreen(al: LocalAlbum, la: LocalAlbumsUi, prefs: Prefs) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var selMode by remember { mutableStateOf(false) }
    var sel by remember { mutableStateOf(setOf<String>()) }
    var menu by remember { mutableStateOf(false) }
    var viewerAt by remember { mutableStateOf<Int?>(null) }
    // Mesma preferência de colunas da Galeria e dos Álbuns: pinça para aproximar/afastar.
    var cols by remember { mutableIntStateOf(prefs.galleryCols.coerceIn(2, 7)) }
    LaunchedEffect(cols) { prefs.galleryCols = cols }
    // Vidro do cabeçalho de seleção: a grade é a fonte do desfoque (igual à barra de seleção das outras telas).
    val hz = remember { HazeState() }
    val backedSet = remember(al) { al.backed.map { it.uri.toString() }.toHashSet() }
    val days = remember(al) { al.items.groupBy { dayKey(it.added.toInt()) }.toList() }
    // Linhas justificadas do Mosaico, por dia (a pinça muda as colunas, então muda o agrupamento).
    val mosaicDays = remember(days, cols, prefs.galleryMosaic) {
        if (!prefs.galleryMosaic) emptyMap() else days.associate { (day, list) ->
            val out = ArrayList<Pair<List<LocalMedia>, Float>>()
            var cur = ArrayList<LocalMedia>(); var sum = 0f
            fun flush(last: Boolean) {
                if (cur.isEmpty()) return
                out.add(cur to (if (last && sum < cols * 0.7f) cols * 0.7f else sum)); cur = ArrayList(); sum = 0f
            }
            for (m in list) { cur.add(m); sum += m.ar; if (sum >= cols.toFloat() || cur.size >= cols * 2) flush(false) }
            flush(true)
            day to out.toList()
        }
    }
    val albumGrid = rememberLazyGridState()
    // Posição na grade -> foto (o 1º item é a chave de backup; cada dia tem um cabeçalho), para o balão da alça.
    val scrubAt = remember(days, mosaicDays, prefs.galleryMosaic) {
        val out = ArrayList<Pair<LocalMedia, Int>?>()
        out.add(null)
        var pos = 0
        for ((day, list) in days) {
            out.add(list.first() to pos + 1)
            if (prefs.galleryMosaic) for ((row, _) in mosaicDays[day].orEmpty()) { out.add(row.first() to pos + 1); pos += row.size }
            else for (m in list) { pos++; out.add(m to pos) }
        }
        out
    }
    val chosenPending = remember(al, sel) { al.items.filter { val k = it.uri.toString(); k in sel && k !in backedSet } }
    fun toggle(m: LocalMedia) { val k = m.uri.toString(); sel = if (k in sel) sel - k else sel + k }
    fun leave() { if (selMode) { selMode = false; sel = emptySet() } else la.closeOpened() }
    // Não é Dialog: assim a barra de abas do MainShell continua por cima desta tela.
    BackHandler { leave() }
    run {
        Box(Modifier.fillMaxSize().zIndex(20f).background(cs.background).pointerInput(Unit) { detectTapGestures { } }.statusBarsPadding()) {
            LazyVerticalGrid(
                GridCells.Fixed(cols), Modifier.fillMaxSize().vaultHazeSource(hz).pinchColumns({ cols }) { cols = it }, state = albumGrid,
                contentPadding = PaddingValues(top = 72.dp, bottom = 160.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp), verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                item(key = "backupSwitch", span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth().toggleable(value = al.key in prefs.autoBackup, role = Role.Switch) { la.setBackup(al, it) }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(tr(R.string.backup), fontSize = 18.sp, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                            SettingsSwitch(checked = al.key in prefs.autoBackup, onCheckedChange = null)
                        }
                        HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = cs.outlineVariant)
                    }
                }
                days.forEach { (day, list) ->
                    item(key = "day$day", span = { GridItemSpan(maxLineSpan) }) {
                        val keys = list.map { it.uri.toString() }
                        val daySel = sel.containsAll(keys)
                        DayHeader(
                            fmtDay(list.first().added.toInt()), selMode, daySel,
                            onToggle = { sel = if (daySel) sel - keys.toSet() else sel + keys },
                            onMonth = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                selMode = true
                                sel = sel + al.items.filter { monthOfDay(dayKey(it.added.toInt())) == monthOfDay(day) }.map { it.uri.toString() }
                            },
                        )
                    }
                    if (prefs.galleryMosaic) {
                        // Mosaico: linhas justificadas, cada foto com a largura da sua proporção.
                        items(mosaicDays[day].orEmpty(), key = { "lz" + it.first.first().uri.toString() }, span = { GridItemSpan(maxLineSpan) }) { (row, denom) ->
                            Row(Modifier.fillMaxWidth().aspectRatio(denom), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                row.forEach { m ->
                                    val k = m.uri.toString()
                                    LocalMediaTile(
                                        m, backed = k in backedSet, selected = k in sel, selMode = selMode,
                                        onClick = { if (selMode) toggle(m) else viewerAt = al.items.indexOf(m) },
                                        onLong = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selMode = true; toggle(m) },
                                        mod = Modifier.weight(m.ar).fillMaxHeight(),
                                    )
                                }
                                val rest = denom - row.sumOf { it.ar.toDouble() }.toFloat()
                                if (rest > 0.01f) Spacer(Modifier.weight(rest))
                            }
                        }
                    } else items(list, key = { it.uri.toString() }) { m ->
                        val k = m.uri.toString()
                        LocalMediaTile(
                            m, backed = k in backedSet, selected = k in sel, selMode = selMode,
                            onClick = { if (selMode) toggle(m) else viewerAt = al.items.indexOf(m) },
                            onLong = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selMode = true; toggle(m) },
                        )
                    }
                }
            }
            // Alça lateral de rolagem rápida, igual à da Galeria.
            GridScrollbar(albumGrid, 72.dp, 150.dp) { idx ->
                scrubAt.getOrNull(idx)?.let { (m, n) -> ScrubInfo(fmtDay(m.added.toInt()), tr(R.string.position_of, n, al.items.size), null) }
            }
            // Cabeçalho por cima da grade (zIndex alto): ao selecionar vira a superfície de vidro da barra de seleção,
            // e uma faixa em degradê suaviza a entrada da grade por baixo.
            // Este álbum abre num Dialog (por cima da barra principal), então a barra é desenhada aqui.
            val trashLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
                if (res.resultCode == android.app.Activity.RESULT_OK) { sel = emptySet(); selMode = false; la.rescan() }
            }
            val picked = { al.items.filter { it.uri.toString() in sel } }
            if (selMode) SelectionHost(
                hz, sel.size.coerceAtLeast(1), onClose = { sel = emptySet(); selMode = false },
                onAll = { sel = al.items.map { it.uri.toString() }.toSet() },
                actions = listOfNotNull(
                    SelAction(Ic.Share, tr(R.string.share)) {
                        val u = ArrayList(picked().map { it.uri })
                        if (u.isNotEmpty()) runCatching { sendUris(ctx, u, "*/*") }
                    },
                    SelAction(Ic.DeleteO, tr(R.string.trash), danger = true) {
                        val u = picked().map { it.uri }
                        if (u.isEmpty()) Unit
                        else if (android.os.Build.VERSION.SDK_INT < 30) Toast.makeText(ctx, tr(R.string.available_on_android_11_and_newer), Toast.LENGTH_SHORT).show()
                        else runCatching {
                            val sender = android.provider.MediaStore.createTrashRequest(ctx.contentResolver, u, true).intentSender
                            trashLauncher.launch(androidx.activity.result.IntentSenderRequest.Builder(sender).build())
                        }.onFailure { Toast.makeText(ctx, it.message ?: tr(R.string.couldn_t_delete), Toast.LENGTH_LONG).show() }
                    },
                    if (al.backed.isNotEmpty()) SelAction(Ic.Cloud, tr(R.string.free_up)) { la.askFree(al) } else null,
                    SelAction(Ic.EditO, tr(R.string.rename)) { la.askRename(al) },
                    SelAction(Ic.DeleteO, tr(R.string.delete_folder), danger = true) { la.askDelete(al) },
                ),
                onUpload = {
                    if (chosenPending.isNotEmpty()) { la.uploadMedia(al, chosenPending); sel = emptySet(); selMode = false }
                    else Toast.makeText(ctx, tr(R.string.pick_at_least_one_file_without), Toast.LENGTH_SHORT).show()
                },
            )
            Column(Modifier.align(Alignment.TopCenter).zIndex(10f)) {
                Row(
                    Modifier.fillMaxWidth().height(64.dp).background(cs.background).pointerInput(Unit) { detectTapGestures { } }.padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { leave() }) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
                    Column(Modifier.weight(1f)) {
                        Text(al.name, fontSize = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            if (al.done) tr(R.string.backed_up_x_items, fmtCount(al.total))
                            else tr(R.string.x_not_backed_up_x_items, fmtCount(al.pending.size), fmtCount(al.total)),
                            fontSize = 12.sp, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Box(Modifier.fillMaxWidth().height(14.dp).background(Brush.verticalGradient(listOf(cs.background, Color.Transparent))))
            }
        }
    }
    viewerAt?.let { i ->
        LocalMediaViewer(al.items, i, backedSet, onUpload = { m -> la.uploadMedia(al, listOf(m)) }, onClose = { viewerAt = null })
    }
}

@Composable
private fun LocalMediaTile(m: LocalMedia, backed: Boolean, selected: Boolean, selMode: Boolean, onClick: () -> Unit, onLong: () -> Unit, mod: Modifier = Modifier.aspectRatio(1f)) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val thumb by produceState<android.graphics.Bitmap?>(null, m.uri) {
        value = withContext(Dispatchers.IO) { runCatching { ctx.contentResolver.loadThumbnail(m.uri, android.util.Size(240, 240), null) }.getOrNull() }
    }
    Box(mod.background(cs.surfaceContainer).combinedClickable(onClick = onClick, onLongClick = onLong)) {
        val b = thumb
        if (b != null) {
            androidx.compose.foundation.Image(
                b.asImageBitmap(), null,
                Modifier.fillMaxSize().then(if (selected) Modifier.padding(10.dp).clip(RoundedCornerShape(10.dp)) else Modifier),
                contentScale = ContentScale.Crop,
            )
        }
        if (m.isVideo) Icon(Ic.Play, null, tint = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(6.dp).size(20.dp))
        if (backed) {
            Box(Modifier.align(Alignment.BottomEnd).padding(5.dp).size(20.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                Icon(Ic.Cloud, tr(R.string.backed_up), tint = Color.White, modifier = Modifier.size(13.dp))
            }
        }
        if (selMode) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(24.dp).clip(CircleShape)
                    .background(if (selected) cs.primary else Color.Black.copy(alpha = 0.35f)).border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) { if (selected) Icon(Ic.Check, null, tint = cs.onPrimary, modifier = Modifier.size(16.dp)) }
        }
    }
}

// ======================================================================
// Visualizador das pastas do aparelho: mesmo visual e gestos do visualizador da Galeria (slide, pinça, vídeos, fileira de miniaturas)
// ======================================================================

@Composable
private fun localThumb(uri: Uri, px: Int): android.graphics.Bitmap? {
    val ctx = LocalContext.current
    val b by produceState<android.graphics.Bitmap?>(null, uri, px) {
        value = withContext(Dispatchers.IO) { runCatching { ctx.contentResolver.loadThumbnail(uri, android.util.Size(px, px), null) }.getOrNull() }
    }
    return b
}

private fun shareOrOpenLocal(ctx: android.content.Context, m: LocalMedia, share: Boolean) {
    val mime = ctx.contentResolver.getType(m.uri) ?: if (m.isVideo) "video/*" else "image/*"
    val i = if (share) android.content.Intent.createChooser(
        android.content.Intent(android.content.Intent.ACTION_SEND).setType(mime).putExtra(android.content.Intent.EXTRA_STREAM, m.uri)
            .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION), null,
    ) else android.content.Intent(android.content.Intent.ACTION_VIEW).setDataAndType(m.uri, mime)
        .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching { ctx.startActivity(i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

@Composable
private fun LocalMediaViewer(items: List<LocalMedia>, start: Int, backed: Set<String>, onUpload: (LocalMedia) -> Unit, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(initialPage = start.coerceIn(0, (items.size - 1).coerceAtLeast(0))) { items.size }
    val strip = rememberLazyListState(initialFirstVisibleItemIndex = pager.currentPage)
    var showInfo by remember { mutableStateOf(false) }
    val cur = items.getOrNull(pager.currentPage)
    LaunchedEffect(items.isEmpty()) { if (items.isEmpty()) onClose() }

    // Fileira de miniaturas: mesma lógica do visualizador da Galeria (a miniatura aberta fica no meio e a fileira comanda a foto ao rolar).
    val stripDragged by strip.interactionSource.collectIsDraggedAsState()
    var stripUser by remember { mutableStateOf(false) }
    LaunchedEffect(stripDragged) { if (stripDragged) stripUser = true }
    LaunchedEffect(pager.currentPage) { if (!stripUser) strip.animateScrollToItem(pager.currentPage) }
    LaunchedEffect(strip) {
        snapshotFlow {
            if (!stripUser) -1 else {
                val info = strip.layoutInfo
                val c = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                info.visibleItemsInfo.minByOrNull { Math.abs(it.offset + it.size / 2f - c) }?.index ?: -1
            }
        }.distinctUntilChanged().collectLatest { idx -> if (idx >= 0 && idx != pager.currentPage) pager.scrollToPage(idx) }
    }
    LaunchedEffect(strip) {
        snapshotFlow { strip.isScrollInProgress }.collect { moving ->
            if (!moving && stripUser) { stripUser = false; strip.animateScrollToItem(pager.currentPage) }
        }
    }

    val parentTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val parentBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val topNow = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottomNow = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        var top by remember { mutableStateOf(parentTop) }
        var bottom by remember { mutableStateOf(parentBottom) }
        if (topNow > top) top = topNow
        if (bottomNow > bottom) bottom = bottomNow
        var chrome by remember { mutableStateOf(true) }
        val view = androidx.compose.ui.platform.LocalView.current
        val dialogWindow = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
            ?: (view as? androidx.compose.ui.window.DialogWindowProvider)?.window
        LaunchedEffect(chrome, dialogWindow) {
            val w = dialogWindow ?: return@LaunchedEffect
            val c = androidx.core.view.WindowCompat.getInsetsController(w, view)
            c.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (chrome) c.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            else c.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        }
        val padTop by animateDpAsState(if (chrome) top + 56.dp else 0.dp, tween(200), label = "ltop")
        val padBottom by animateDpAsState(if (chrome) bottom + 150.dp else 0.dp, tween(200), label = "lbottom")
        val lite = LocalLite.current
        val infoBackdrop = rememberLayerBackdrop()
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().then(if (lite) Modifier else Modifier.layerBackdrop(infoBackdrop))) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                if (!lite && cur != null) {
                    val bg = localThumb(cur.uri, 256)
                    androidx.compose.animation.Crossfade(bg, animationSpec = tween(250), label = "lviewerbg") { b ->
                        if (b != null) androidx.compose.foundation.Image(
                            b.asImageBitmap(), null,
                            Modifier.fillMaxSize().then(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(48.dp, BlurredEdgeTreatment.Unbounded) else Modifier),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (lite) 0f else 0.30f)))
            }
            CompositionLocalProvider(LocalViewerPad provides PaddingValues(top = padTop, bottom = padBottom)) {
            HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
                val m = items.getOrNull(page)
                if (m != null) LocalViewerPage(m, active = page == pager.settledPage, hold = page != pager.currentPage, chrome = chrome, onTap = { chrome = !chrome })
            }
            }
            }
            val shownMs = (cur?.added ?: 0L) * 1000L
            AnimatedVisibility(chrome, Modifier.align(Alignment.TopStart), enter = fadeIn(), exit = fadeOut()) {
                Box(Modifier.fillMaxWidth().padding(top = top).height(56.dp).padding(horizontal = 10.dp)) {
                    val capsule = Modifier.height(44.dp).widthIn(min = 56.dp).videoGlass(if (lite) null else infoBackdrop, Pill)
                    Box(capsule.align(Alignment.CenterStart), contentAlignment = Alignment.Center) {
                        IconButton(onClick = onClose) { Icon(Ic.Back, tr(R.string.back), tint = Color.White) }
                    }
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(fmtLongDay(shownMs), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(fmtTime(shownMs), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, maxLines = 1)
                    }
                    Box(capsule.align(Alignment.CenterEnd), contentAlignment = Alignment.Center) {
                        IconButton(enabled = cur != null, onClick = { showInfo = true }) { Icon(Ic.Info, tr(R.string.details), tint = Color.White) }
                    }
                }
            }
            AnimatedVisibility(chrome, Modifier.align(Alignment.BottomCenter), enter = fadeIn(), exit = fadeOut()) {
                Column(Modifier.fillMaxWidth().padding(bottom = bottom + 8.dp)) {
                    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().height(64.dp)) {
                        val side = ((maxWidth - 48.dp) / 2).coerceAtLeast(0.dp)
                        LazyRow(
                            state = strip, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = side),
                            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
                        ) {
                            itemsIndexed(items) { i, m ->
                                val tb = localThumb(m.uri, 120)
                                Box(
                                    Modifier.size(48.dp)
                                        .graphicsLayer {
                                            val info = strip.layoutInfo
                                            val ii = info.visibleItemsInfo.firstOrNull { x -> x.index == i }
                                            if (ii != null) {
                                                val c = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                                                val d = Math.abs(ii.offset + ii.size / 2f - c)
                                                val t = (1f - d / (ii.size * 1.2f)).coerceIn(0f, 1f)
                                                val sc = 1f + 0.3f * t
                                                scaleX = sc; scaleY = sc
                                            }
                                        }
                                        .clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.08f))
                                        .clickable { scope.launch { pager.scrollToPage(i) } },
                                ) {
                                    if (tb != null) androidx.compose.foundation.Image(tb.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    val isBacked = cur != null && cur.uri.toString() in backed
                    val accentColor = MaterialTheme.colorScheme.primary
                    ViewerActionBar(
                        if (lite) null else infoBackdrop,
                        listOf(
                            ViewerAct(if (isBacked) Ic.Cloud else Ic.Upload, tr(R.string.upload), cur != null, if (isBacked) accentColor else Color.White) {
                                if (!isBacked) cur?.let { onUpload(it); Toast.makeText(ctx, tr(R.string.uploading_follow_it_in_transfers), Toast.LENGTH_SHORT).show() }
                            },
                            ViewerAct(Ic.Share, tr(R.string.share), cur != null) { cur?.let { shareOrOpenLocal(ctx, it, true) } },
                            ViewerAct(Ic.OpenNew, tr(R.string.open_in_another_app), cur != null) { cur?.let { shareOrOpenLocal(ctx, it, false) } },
                        ),
                    )
                }
            }
            if (showInfo && cur != null) CompositionLocalProvider(LocalInfoBackdrop provides if (lite) null else infoBackdrop) {
                LocalInfoSheet(cur, cur.uri.toString() in backed) { showInfo = false }
            }
        }
    }
}

@Composable
private fun LocalViewerPage(m: LocalMedia, active: Boolean, hold: Boolean, chrome: Boolean, onTap: () -> Unit) {
    val ctx = LocalContext.current
    val lite = LocalLite.current
    val maxPx = remember(lite) { viewerMaxPx(ctx, lite) }
    val thumb = localThumb(m.uri, 512)
    Box(Modifier.fillMaxSize().pointerInput(m.isVideo) { if (m.isVideo) detectTapGestures(onTap = { onTap() }) }, contentAlignment = Alignment.Center) {
        if (m.isVideo) {
            if (active) androidx.compose.runtime.key(m.uri) { LocalInlineVideo(m, thumb, hold, chrome, onTap) }
            else if (thumb != null) androidx.compose.foundation.Image(thumb.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } else {
            // Pinça para dar zoom, arrastar quando ampliado e toque duplo para ampliar/voltar (igual ao da Galeria).
            ZoomBox(Modifier.fillMaxSize(), doubleTap = true, onTap = onTap) {
                if (thumb != null) androidx.compose.foundation.Image(thumb.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                val req = remember(m.uri, maxPx, lite) {
                    ImageRequest.Builder(ctx).data(m.uri).size(coil.size.Size(maxPx, maxPx)).scale(coil.size.Scale.FIT)
                        .apply { if (lite) bitmapConfig(android.graphics.Bitmap.Config.RGB_565) }
                        .build()
                }
                AsyncImage(req, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            }
        }
    }
}

@Composable
private fun LocalInlineVideo(m: LocalMedia, thumb: android.graphics.Bitmap?, hold: Boolean, chrome: Boolean, onTap: () -> Unit) {
    var rendered by remember { mutableStateOf(false) }
    var playErr by remember { mutableStateOf<String?>(null) }
    Box(Modifier.fillMaxSize()) {
        VideoPlayback(
            m.uri, m.added * 1000L, 0.dp, 0.dp, onClose = {}, onRendered = { rendered = true }, onError = { playErr = it },
            actions = {}, embedded = true, chrome = chrome, hold = hold, onTap = onTap,
        )
        if (!rendered && thumb != null) androidx.compose.foundation.Image(thumb.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        playErr?.let { Text(it, color = Color.White, modifier = Modifier.align(Alignment.Center).padding(32.dp)) }
    }
}

@Composable
private fun LocalInfoSheet(m: LocalMedia, backedUp: Boolean, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val mime = remember(m.uri) { ctx.contentResolver.getType(m.uri) ?: "" }
    InfoBottomSheet(m.added * 1000L, onDismiss) {
        InfoCard {
            InfoHead(if (mime.startsWith("video/")) Ic.Play else Ic.Image, typeLabel(mime, m.name))
            InfoLine(fmtSize(m.size))
        }
        InfoCard {
            Text(m.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            InfoChip(if (backedUp) tr(R.string.already_in_the_vault) else tr(R.string.not_backed_up_yet))
        }
    }
}

/** Álbum = pasta do aparelho. Com a nuvem quando tudo o que há nela já está no cofre; senão mostra quantos arquivos faltam. */
/** Pasta do aparelho: nuvem com check = backup feito ou ligado; nuvem cortada = ainda falta enviar (mostra quantos). */
@Composable
private fun LocalAlbumTall(al: LocalAlbum, modifier: Modifier, active: Boolean = false, onClick: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val prefs = (LocalContext.current.applicationContext as VaultApp).prefs
    val pinned = al.key in prefs.pinnedFolders
    val off = al.key in prefs.backupOff
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val thumb by produceState<android.graphics.Bitmap?>(null, al.cover) {
        val u = al.cover
        value = if (u == null) null else withContext(Dispatchers.IO) {
            runCatching { ctx.contentResolver.loadThumbnail(u, android.util.Size(360, 480), null) }.getOrNull()
        }
    }
    Box(modifier) {
    TallCard(
        al.name, Modifier.fillMaxSize(),
        subtitle = if (al.done || active) null else tr(R.string.x_not_backed_up, fmtCount(al.pending.size)),
        badge = if (active || (al.done && !off)) Ic.CloudDone else Ic.CloudOff,
        badgeDesc = if (al.done && !off) tr(R.string.backed_up) else if (active) tr(R.string.backup_on) else if (off) tr(R.string.backup_off) else tr(R.string.not_backed_up),
        onLong = { menu = true }, onClick = onClick,
    ) {
        val b = thumb
        if (b != null) androidx.compose.foundation.Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Ic.Folder, null, tint = cs.onSurfaceVariant, modifier = Modifier.align(Alignment.Center).size(32.dp))
    }
    if (pinned) Box(
        Modifier.align(Alignment.TopStart).padding(8.dp).size(26.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center,
    ) { Icon(Ic.Pin, tr(R.string.pinned), tint = Color.White, modifier = Modifier.size(16.dp)) }
    GlassMenu(menu, { menu = false }, minWidth = 0.dp, centered = true) {
        Row(
            Modifier.clickable { menu = false; prefs.pinnedFolders = if (pinned) prefs.pinnedFolders - al.key else prefs.pinnedFolders + al.key }
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Ic.Pin, null, tint = cs.onSurface, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (pinned) tr(R.string.unpin) else tr(R.string.pin), fontSize = 14.sp, maxLines = 1)
        }
    }
    }
}

/** Atalho de tipo de mídia: pílula com ícone e nome, e a quantidade num selo no canto. */
@Composable
private fun KindChip(icon: ImageVector, title: String, count: Int, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box {
        Row(
            Modifier.glassCard(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, fontSize = 17.sp, maxLines = 1)
        }
        Text(
            fmtCount(count), fontSize = 11.sp, color = cs.onSurface, maxLines = 1,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-9).dp).clip(Pill).background(cs.surfaceContainerHigh).padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun HubTitle(text: String) {
    Text(text, fontSize = 22.sp, modifier = Modifier.padding(start = 20.dp, top = 26.dp, bottom = 12.dp))
}

