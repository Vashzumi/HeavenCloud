@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)

package app.vault7th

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
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.TransformOrigin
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
import androidx.compose.ui.graphics.drawscope.rotate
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
import androidx.compose.ui.unit.DpOffset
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
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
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
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.graphics.toArgb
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
    val alpha by animateFloatAsState(if (show) 1f else 0f, label = "sb")
    val layout = state.layoutInfo
    val total = layout.totalItemsCount
    val vis = layout.visibleItemsInfo
    val visCount = vis.size.coerceAtLeast(1)
    // smooth = lista de uma coluna (ou grade) com itens de alturas bem diferentes (Arquivos): usa a tabela de alturas medidas.
    val cache = remember(resetKey) { HeightCache() }
    val curCache by rememberUpdatedState(cache)
    if (smooth) {
        // Itens da mesma linha dividem a altura da linha, assim a soma até o começo de qualquer linha é exata.
        for ((_, line) in vis.groupBy { it.row }) {
            val rowH = line.maxOf { it.size.height }.toFloat()
            val part = rowH / line.size
            for (x in line) cache.put(x.index, part)
        }
    }
    val viewPx = (layout.viewportSize.height - layout.beforeContentPadding - layout.afterContentPadding).coerceAtLeast(1)
    val maxScroll = if (smooth) (cache.before(total) - viewPx).coerceAtLeast(1f) else 1f
    val maxPos = if (smooth) maxScroll else (total - visCount).coerceAtLeast(1).toFloat()
    val maxIdx = if (smooth) 1 else maxPos.toInt().coerceAtLeast(1)
    val pos = if (smooth) cache.before(state.firstVisibleItemIndex) + state.firstVisibleItemScrollOffset
        else state.firstVisibleItemIndex.toFloat()
    val frac = when {
        smooth && !state.canScrollBackward -> 0f
        smooth && !state.canScrollForward -> 1f
        else -> (pos / maxPos).coerceIn(0f, 1f)
    }
    val handleH = 52.dp
    val thumbH = with(density) { handleH.roundToPx() }
    val range = (trackH - thumbH).coerceAtLeast(1)
    val curFrac by rememberUpdatedState(frac)
    val curRange by rememberUpdatedState(range)
    val curMax by rememberUpdatedState(maxPos)
    val curTotal by rememberUpdatedState(total)
    // Sem nada para rolar (lista curta, ou tudo cabendo na tela) não há alça, nem área de toque.
    val scrollable = state.canScrollForward || state.canScrollBackward
    if (total <= 1 || !scrollable || (alpha < 0.01f && !show)) return

    val shown = if (dragging) dragFrac else frac
    val y = (shown * range).toInt()
    // A caixa externa ocupa a área toda (sem capturar toques) para o balão poder ser largo.
    Box(
        Modifier.align(Alignment.TopEnd).padding(top = topPad, bottom = bottomPad).fillMaxSize()
            .graphicsLayer { this.alpha = alpha }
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
        val touchable = alpha > 0.35f || dragging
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
        title = { Text(tr("O app fechou na última vez", "The app closed unexpectedly")) },
        text = {
            Column {
                Text("Copie este texto e envie para quem está ajudando a corrigir.", fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text(t, fontSize = 10.sp, lineHeight = 12.sp, modifier = Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState()))
            }
        },
        confirmButton = {
            TextButton(onClick = { clip.setText(androidx.compose.ui.text.AnnotatedString(t)); Toast.makeText(ctx, "Copiado", Toast.LENGTH_SHORT).show() }) { Text(tr("Copiar", "Copy")) }
        },
        dismissButton = { TextButton(onClick = { runCatching { file.delete() }; text = null }) { Text(tr("Fechar", "Close")) } },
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
                AuthState.Init -> Loading("Conectando…")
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
            BarTab(Ic.Image, tr("Galeria", "Gallery")), BarTab(Ic.Folder, tr("Arquivos", "Files")),
            BarTab(Ic.Search, tr("Buscar", "Search")),
            BarTab(Ic.Person, tr("Você", "You"), custom = { _ -> Box(Modifier.offset(y = 3.dp)) { UserAvatar(meName, 25.dp, 11.sp, photo = meAvatar, ring = false, whiteRing = false) } }),
        )
    }
    val lite = LocalLite.current
    val cs = MaterialTheme.colorScheme
    val imeOpen = WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0

    // Saiu da Galeria: fecha e limpa a pesquisa.
    LaunchedEffect(tab) {
        if (tab != 0) { chrome.searchOpen = false; chrome.query = "" }
        if (tab != 1) chrome.filesQuery = ""
    }
    // Voltar (gesto) em qualquer aba que não seja a Galeria leva para a Galeria.
    BackHandler(enabled = tab != 0) { tab = 0 }
    val closeSearch = { chrome.searchOpen = false; chrome.query = "" }
    BackHandler(enabled = chrome.searchOpen) { closeSearch() }
    val searchActive = chrome.searchOpen || chrome.query.isNotEmpty()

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
                        Text(tr("Não foi possível abrir o cofre", "Couldn't open the vault"), fontSize = 20.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(error ?: "", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { vault.retry() }) { Text(tr("Tentar de novo", "Try again")) }
                    }
                } else Loading("Abrindo o cofre…")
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
                if (loaded > 0) Text("$loaded itens carregados…", fontSize = 11.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 16.dp, top = 2.dp))
            }
        }
        if (showDownloads) DownloadManagerDialog(vault) { showDownloads = false }
    }
}

private val BarBottomGap = 12.dp
private val BarHeight = 64.dp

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
        IconButton(onClick = onOpen) { Icon(Ic.Download, "Gestor de downloads", tint = iconTint) }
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
                IconButton(onClick = onClose) { Icon(Ic.Back, tr("Voltar", "Back"), tint = cs.onSurface) }
                Text(tr("Gestor de downloads", "Download manager"), fontSize = 22.sp, modifier = Modifier.weight(1f))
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
            .onSuccess { Toast.makeText(ctx, "Enviando ${uris.size} arquivo(s)…", Toast.LENGTH_SHORT).show() }
            .onFailure { Toast.makeText(ctx, it.message ?: "Não foi possível enviar", Toast.LENGTH_LONG).show() }
    }
    // "Outro app…": ACTION_GET_CONTENT lista MiXplorer, Solid Explorer etc.
    val otherPicker = rememberLauncherForActivityResult(PickFilesContract()) { handle(it) }
    // Minigaleria do sistema (seletor de fotos): primeiro passo do envio na aba Arquivos.
    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { handle(it) }

    fun launchSafe(block: () -> Unit) {
        runCatching(block).onFailure {
            Toast.makeText(ctx, "Não foi possível abrir essa opção neste aparelho", Toast.LENGTH_LONG).show()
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
                    selDl != null -> Icon(Ic.Download, "Baixar selecionados", tint = cs.onSurface, modifier = Modifier.size(ic * 0.94f))
                    uploading -> CloudArrow(up = true, tint = cs.onSurface, arrow = TransferGreen)
                    downloading -> CloudArrow(up = false, tint = cs.onSurface, arrow = cs.primary)
                    else -> Box(contentAlignment = Alignment.Center) {
                        Icon(Ic.Cloud, "Carregar", tint = cs.onSurface, modifier = Modifier.size(ic))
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

@Composable
private fun SourceRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = cs.onSurface, modifier = Modifier.size(26.dp))
        Column(Modifier.padding(start = 14.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = cs.onSurfaceVariant)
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

/** Opção "Animar GIFs" (Aparência). */
@Composable
private fun animateGifs(): Boolean = (LocalContext.current.applicationContext as VaultApp).prefs.animateGifs

/** GIF do aparelho animado por cima da miniatura parada (só com a opção ligada). */
@Composable
private fun LocalGif(uri: Uri, name: String?, modifier: Modifier) {
    if (!animateGifs()) return
    val ctx = LocalContext.current
    val gif = remember(uri, name) { name?.endsWith(".gif", true) ?: (ctx.contentResolver.getType(uri) == "image/gif") }
    if (gif) AsyncImage(uri, null, modifier, contentScale = ContentScale.Crop)
}

@Composable
fun Thumb(item: VaultItem, vault: Vault, modifier: Modifier = Modifier, badges: Boolean = true) {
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
            Icon(if (item.isMedia) Ic.Image else Ic.File, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(28.dp))
        }
        if (item.mime == "image/gif" && animateGifs()) {
            val gif by produceState<File?>(null, item.msgId) { value = runCatching { vault.fullFile(item) }.getOrNull() }
            gif?.let { AsyncImage(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        }
        if (badges && (item.mime == "image/gif" || item.isVideo)) {
            BoxWithConstraints(Modifier.matchParentSize()) {
                // Tamanho do selo acompanha a miniatura: na grade máxima (células pequenas) ele encolhe ou some o texto.
                val tiny = maxWidth < 60.dp
                val compact = maxWidth < 96.dp
                val fs = if (compact) 9.sp else 11.sp
                val pad = if (tiny) 3.dp else if (compact) 4.dp else 6.dp
                Row(
                    Modifier.align(Alignment.TopStart).padding(pad).widthIn(max = maxWidth - pad * 2)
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
        }
    }
}

// ======================================================================
// Galeria
// ======================================================================

/** Chave do mês (ano*12 + mês) a partir do número do dia. */
private fun monthOfDay(day: Int): Int = java.time.LocalDate.ofEpochDay(day.toLong()).let { it.year * 12 + it.monthValue }

private sealed interface GRow { val key: String }
private data class GHeader(val label: String, val day: Int, val n: Int = 0) : GRow { override val key get() = "h$day-$n" }
private data class GCell(val item: VaultItem) : GRow { override val key get() = "m${item.msgId}" }
/** Linha do Mosaico: fotos lado a lado, cada uma com largura proporcional à sua forma; [denom] = soma das proporções da linha (ou o mínimo, na última). */
private data class GMosaic(val items: List<VaultItem>, val denom: Float) : GRow { override val key get() = "z${items.first().msgId}" }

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
        diff == 0 -> tr("Hoje", "Today")
        diff == 1 -> tr("Ontem", "Yesterday")
        diff in 2..6 -> date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE", java.util.Locale.getDefault()))
        else -> date.format(java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM))
    }
}

/** Tela de meses: por ano, um cartão por mês com mosaico 2×2. Tocar leva a Galeria até o mês. */
@Composable
private fun MonthsScreen(media: List<VaultItem>, vault: Vault, onClose: () -> Unit, onPick: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val years = remember(media) {
        media.groupBy { monthOfDay(dayKey(it.date)) }.toList().sortedByDescending { it.first }.groupBy { (it.first - 1) / 12 }.toList()
    }
    val now = remember { monthOfDay(dayKey((System.currentTimeMillis() / 1000L).toInt())) }
    fun count(n: Int) = if (n == 1) "1 item" else "$n " + tr("itens", "items")
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(cs.background).padding(top = top)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(cs.surfaceContainerHigh).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
                    Icon(Ic.Close, tr("Fechar", "Close"), tint = cs.onSurface)
                }
                Spacer(Modifier.width(16.dp))
                Text(tr("Meses", "Months"), fontSize = 22.sp, color = cs.onSurface)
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
                                        (if (month == now) tr("Este mês", "This month") + " · " else "") + count(list.size),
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
    return ScrubInfo(g.label, if (g.count == 1) "1 item" else "${g.count} itens", g.cover)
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

private val galleryLastRows = arrayOf<List<GRow>>(emptyList())
private var lastHub: HubData? = null

@Composable
private fun SelectableCell(item: VaultItem, vault: Vault, selected: Boolean, selecting: Boolean, onClick: () -> Unit, onLong: () -> Unit, mod: Modifier = Modifier.aspectRatio(1f)) {
    val cs = MaterialTheme.colorScheme
    Box(mod.combinedClickable(onClick = onClick, onLongClick = onLong)) {
        Thumb(item, vault, Modifier.fillMaxSize().then(if (selected) Modifier.padding(10.dp).clip(RoundedCornerShape(10.dp)) else Modifier))
        if (item.fav) Icon(
            Ic.Heart, "Favorito", tint = Color(0xFFFF6B8A),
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
    onCover: (() -> Unit)? = null, unit: String = "item", units: String = "itens", onRestore: (() -> Unit)? = null,
    onVault: (() -> Unit)? = null, onAlbum: (() -> Unit)? = null, onToAlbum: (() -> Unit)? = null,
    vault: Vault? = null, items: (() -> List<VaultItem>)? = null, hideAlbum: Boolean = false,
) {
    val ctx = LocalContext.current
    var copying by remember { mutableStateOf(false) }
    var albuming by remember { mutableStateOf(false) }
    // Galeria e Buscar: "Mover" é para álbum. A aba Arquivos (tem onCopy) continua movendo entre pastas.
    val toAlbum = items != null && vault != null && onRestore == null && onCopy == null && unit == "item"
    val acts = ArrayList<SelAction>()
    if (items != null && vault != null) acts += SelAction(Ic.Share, tr("Compartilhar", "Share")) { shareMany(ctx.applicationContext, vault, items()) }
    if (onFav != null) acts += SelAction(if (favActive) Ic.Heart else Ic.HeartOutline, tr("Favorito", "Favorite"), onClick = onFav)
    else if (items != null && vault != null && onRestore == null && unit == "item") {
        // Favorito da Galeria é o campo "fav" (o da aba Arquivos é "fileFav").
        val l = items()
        val all = l.isNotEmpty() && l.all { it.fav }
        acts += SelAction(if (all) Ic.Heart else Ic.HeartOutline, tr("Favorito", "Favorite")) {
            val chosen = items()
            val app = ctx.applicationContext
            onClose()
            MainScope().launch {
                var fail = 0
                chosen.filter { it.fav == all }.forEach { x -> try { vault.setFav(x, !all) } catch (e: Throwable) { fail++ } }
                val msg = if (fail > 0) "Não foi possível atualizar $fail item(ns)" else if (all) tr("Removido dos favoritos", "Removed from favorites") else tr("Adicionado aos favoritos", "Added to favorites")
                Toast.makeText(app, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }
    if (onCopy != null) acts += SelAction(Ic.CopyO, tr("Copiar", "Copy"), onClick = onCopy)
    else if (items != null && vault != null && onRestore == null && unit == "item") acts += SelAction(Ic.CopyO, tr("Copiar", "Copy")) { copying = true }
    if (onRestore != null) acts += SelAction(Ic.History, tr("Restaurar", "Restore"), onClick = onRestore)
    else if (toAlbum && hideAlbum) { /* Tipos de mídia / Documentos: sem "Álbum" (nem criar álbum) */ }
    else if (toAlbum) acts += SelAction(Ic.ToAlbum, tr("Álbum", "Album")) { albuming = true }
    else acts += SelAction(if (unit == "álbum") Ic.ToAlbum else Ic.FolderO, tr("Mover", "Move"), onClick = onMove)
    if (onDelete != null) acts += SelAction(Ic.DeleteO, tr("Lixeira", "Trash"), danger = true, onClick = onDelete)
    if (onVault != null) acts += SelAction(Ic.Lock, tr("Cofre", "Vault"), onClick = onVault)
    // Álbuns: sem mini-menu acima da contagem; renomear vira botão da própria barra.
    if (onRename != null && unit == "álbum") acts += SelAction(Ic.EditO, tr("Renomear", "Rename"), onClick = onRename)
    val extras = ArrayList<Pair<String, () -> Unit>>()
    if (onSimilar != null) extras += tr("Selecionar iguais", "Select identical") to onSimilar
    if (onRename != null && unit != "álbum") extras += tr("Renomear", "Rename") to onRename
    if (onInfo != null) extras += tr("Informações", "Details") to onInfo
    if (onTag != null) extras += tr("Etiquetar", "Tag") to onTag
    if (onCover != null) extras += tr("Trocar miniatura", "Change cover") to onCover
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
            title = { Text(tr("Mover para álbum", "Move to album")) },
            text = {
                Column {
                    LazyColumn(Modifier.heightIn(max = 240.dp)) {
                        items(albums, key = { it }) { name ->
                            Text(name, fontSize = 16.sp, modifier = Modifier.fillMaxWidth().clickable { send(name) }.padding(vertical = 12.dp))
                        }
                    }
                    OutlinedTextField(novo, { novo = it }, singleLine = true, label = { Text(tr("Ou um álbum novo", "Or a new album")) })
                }
            },
            confirmButton = { TextButton(enabled = novo.isNotBlank(), onClick = { send(novo) }) { Text(tr("Mover para novo", "Move to new")) } },
            dismissButton = { TextButton(onClick = { albuming = false }) { Text(tr("Cancelar", "Cancel")) } },
        )
    }
    if (copying && vault != null && items != null) {
        val all by vault.items.collectAsState()
        MoveDialog(tr("Copiar para", "Copy to"), allFolderPaths(all), onDismiss = { copying = false }) { dest ->
            copying = false
            val l = items()
            onClose()
            val app = ctx.applicationContext
            Toast.makeText(app, tr("Copiando…", "Copying…"), Toast.LENGTH_SHORT).show()
            MainScope().launch {
                var fail = 0
                l.forEach { f -> try { vault.copyTo(f, dest) } catch (e: Throwable) { fail++ } }
                Toast.makeText(app, if (fail == 0) tr("Copiado", "Copied") else "$fail não puderam ser copiados", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

internal fun shareMany(ctx: android.content.Context, vault: Vault, list: List<VaultItem>) {
    if (list.isEmpty()) return
    Toast.makeText(ctx, tr("Preparando para compartilhar…", "Preparing to share…"), Toast.LENGTH_SHORT).show()
    MainScope().launch {
        try {
            val uris = ArrayList<Uri>()
            list.forEach { uris += FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", vault.fetch(it)) }
            sendUris(ctx, uris, list.map { it.mime }.distinct().singleOrNull()?.ifBlank { null } ?: "*/*")
        } catch (e: Throwable) {
            Toast.makeText(ctx, e.message ?: tr("Erro ao compartilhar", "Error sharing"), Toast.LENGTH_LONG).show()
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
            title = { Text("Mover $what para a Lixeira?") },
            text = { Text("Fica na Lixeira (aba Buscar) até você excluir de vez, e dá para restaurar.") },
            confirmButton = { TextButton(onClick = onConfirm) { Text(tr("Mover para a Lixeira", "Move to Trash"), color = cs.error) } },
            dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancelar", "Cancel")) } },
        )
        return
    }
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (step == 0) "Excluir $what?" else "Tem certeza?") },
        text = {
            Text(
                if (step == 0) "Será apagado das suas Mensagens salvas no Telegram."
                else "Última confirmação: excluir $what é definitivo e não pode ser desfeito.",
            )
        },
        confirmButton = {
            TextButton(onClick = { if (step == 0) step = 1 else onConfirm() }) {
                Text(if (step == 0) "Continuar" else "Excluir definitivamente", color = if (step == 0) cs.primary else cs.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancelar", "Cancel")) } },
    )
}

private fun downloadMany(ctx: android.content.Context, vault: Vault, list: List<VaultItem>) {
    Toast.makeText(ctx, "Baixando ${list.size} arquivo(s)… toque no botão de downloads no topo", Toast.LENGTH_SHORT).show()
    vault.downloadToDevice(list)
}

private fun moveMany(scope: kotlinx.coroutines.CoroutineScope, ctx: android.content.Context, vault: Vault, list: List<VaultItem>, dest: String) {
    Toast.makeText(ctx, "Movendo ${list.size} item(ns)…", Toast.LENGTH_SHORT).show()
    scope.launch {
        var failed = 0
        for (m in list) { try { vault.move(m, dest) } catch (_: Throwable) { failed++ } }
        Toast.makeText(ctx, if (failed == 0) "Movido" else "$failed item(ns) não puderam ser movidos", Toast.LENGTH_LONG).show()
    }
}

private fun deleteMany(scope: kotlinx.coroutines.CoroutineScope, ctx: android.content.Context, vault: Vault, list: List<VaultItem>) {
    scope.launch {
        try { vault.moveToTrash(list) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show() }
    }
}

/** Quanto do cartão está visível na faixa (0 = fora, 1 = inteiro). Lido na fase de desenho: não recompõe. */
private fun catVisible(state: LazyListState, key: Any): Float {
    val li = state.layoutInfo
    val info = li.visibleItemsInfo.firstOrNull { it.key == key } ?: return 1f
    val s = info.offset.toFloat()
    val vis = minOf(s + info.size, li.viewportEndOffset.toFloat()) - maxOf(s, li.viewportStartOffset.toFloat())
    return (vis / info.size).coerceIn(0f, 1f)
}

/** Posição do cartão em relação ao centro da faixa (-0,6 a 0,6): usada no efeito de paralaxe da imagem. */
private fun catParallax(state: LazyListState, key: Any): Float {
    val li = state.layoutInfo
    val info = li.visibleItemsInfo.firstOrNull { it.key == key } ?: return 0f
    val center = info.offset + info.size / 2f
    val vc = (li.viewportStartOffset + li.viewportEndOffset) / 2f
    val span = (li.viewportEndOffset - li.viewportStartOffset).toFloat().coerceAtLeast(1f)
    return ((center - vc) / span).coerceIn(-0.6f, 0.6f)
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
    Box(modifier) {
        Thumb(item, vault, Modifier.fillMaxSize(), badges = false)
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
        val lite = LocalLite.current
        // A capa é o "fundo" que o vidro do ícone e do título refrata (o vidro fica fora da camada gravada).
        val cardBackdrop = rememberLayerBackdrop()
        val gb = if (lite) null else cardBackdrop
        Box(
            Modifier.width(176.dp).height(190.dp).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable { onPick(c.id) },
        ) {
            Box(Modifier.fillMaxSize().then(if (lite) Modifier else Modifier.layerBackdrop(cardBackdrop))) {
                if (cover != null) CoverImage(cover, vault, Modifier.fillMaxSize())
            }
            Box(
                Modifier.align(Alignment.TopStart).padding(12.dp).size(34.dp).videoGlass(gb, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(ic, null, tint = Color.White, modifier = Modifier.size(19.dp)) }
            // Nome sem vidro: só um degradê escuro na base para o texto ficar legível sobre qualquer capa.
            Box(
                Modifier.align(Alignment.BottomStart).fillMaxWidth().height(96.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)))),
            )
            Column(
                Modifier.align(Alignment.BottomStart).padding(start = 14.dp, end = 12.dp, bottom = 14.dp).widthIn(max = 156.dp),
            ) {
                Text(c.label, fontSize = 17.sp, fontWeight = FontWeight.Medium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(c.sub.ifEmpty { if (c.items.size == 1) "1 item" else "${c.items.size} " + tr("itens", "items") }, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    val cats = remember(all) {
        all.filter { it.showInGallery && it.folder.isEmpty() && it.origin.isNotBlank() }   // fotos, GIFs e vídeos
            .groupBy { it.origin.trim().lowercase() }
            .values
            .map { g -> g.sortedWith(compareByDescending<VaultItem> { it.sentAt }.thenByDescending { it.msgId }) }   // enviadas por último primeiro (data de envio)
            .sortedByDescending { it.first().sentAt }           // pastas com envio mais recente primeiro
            .take(6)
            .map { g ->
                val shown = g.take(STORY_MAX)
                val sub = when {
                    g.size > shown.size -> tr("${shown.size} recentes de ${g.size} itens", "${shown.size} recent from ${g.size} items")
                    g.size == 1 -> "1 item"
                    else -> "${g.size} " + tr("itens", "items")
                }
                val label = g.first().origin.trim()
                GCat("o:" + label.lowercase(), label, shown, sub)
            }
    }

    // Linhas já calculadas por categoria/pesquisa ficam guardadas: voltar de Favoritos/Vídeos/GIFs mostra a home na hora,
    // sem passar por uma lista vazia/antiga (era isso que fazia as imagens piscarem).
    val rowsCache = remember(all) { mutableStateMapOf<String, List<GRow>>() }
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
                out as List<GRow>
            }
            if (rowsCache.size > 16) rowsCache.clear()
            rowsCache[rowsKey] = built
        }
    }
    val rows: List<GRow> = rowsCache[rowsKey]?.also { lastRows[0] = it } ?: lastRows[0]
    val mosaic = prefs.galleryMosaic
    // Mosaico: as mesmas células, reagrupadas em linhas justificadas (a pinça muda a densidade, sem sair do modo).
    val shownRows = remember(rows, mosaic, cols) { if (mosaic) toMosaic(rows, cols) else rows }
    val months = remember(shownRows) { buildMonths(shownRows) }
    val media = remember(rows) { rows.filterIsInstance<GCell>().map { it.item } }
    // Ids por dia e por mês: seleção de "baixar tudo do dia / do mês".
    val idsByDay = remember(media) { media.groupBy({ dayKey(it.date) }, { it.msgId }) }
    val idsByMonth = remember(media) { media.groupBy({ monthOfDay(dayKey(it.date)) }, { it.msgId }) }
    val indexOf = remember(media) { media.withIndex().associate { it.value.msgId to it.index } }
    val selItems = remember(media, selected) { media.filter { it.msgId in selected } }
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
                item(span = { GridItemSpan(maxLineSpan) }) { CategoryRow(cats, vault) { id -> story = cats.firstOrNull { it.id == id } } }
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
                        if (loading) "Carregando…" else "Nenhuma mídia ainda. Toque em Carregar.",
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
                onVault = { vault.setSecret(selItems, emptyList(), true); selected = emptySet(); Toast.makeText(ctx, tr("Movendo para o Cofre…", "Moving to Vault…"), Toast.LENGTH_SHORT).show() },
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
            title = { Text(tr("Mover para álbum", "Move to album")) },
            text = {
                if (albums.isEmpty()) Text(tr("Nenhum álbum criado ainda.", "No albums yet."))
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
            confirmButton = { TextButton(onClick = { albumPicking = false }) { Text(tr("Cancelar", "Cancel")) } },
        )
    }
    if (albumNaming) {
        var nome by remember { mutableStateOf("") }
        GlassAlertDialog(
            onDismissRequest = { albumNaming = false },
            title = { Text(tr("Criar álbum", "Create album")) },
            text = {
                Column {
                    Text(
                        tr("${selItems.size} item(ns) vão para o novo álbum, que aparece na aba Buscar.", "${selItems.size} item(s) will go into the new album, which shows up in the Search tab."),
                        fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(nome, { nome = it }, singleLine = true, label = { Text(tr("Nome do álbum", "Album name")) })
                }
            },
            confirmButton = {
                TextButton(enabled = nome.isNotBlank(), onClick = {
                    val l = selItems
                    albumNaming = false
                    selected = emptySet()
                    prefs.createdAlbums = prefs.createdAlbums + albumKey(nome)
                    vault.setOrigin(l, nome)
                }) { Text(tr("Criar", "Create")) }
            },
            dismissButton = { TextButton(onClick = { albumNaming = false }) { Text(tr("Cancelar", "Cancel")) } },
        )
    }
    if (moving) {
        MoveDialog("Mover ${selItems.size} item(ns) para", allFolderPaths(all), onDismiss = { moving = false }) { dest ->
            moving = false
            val l = selItems
            selected = emptySet()
            moveMany(scope, ctx, vault, l, dest)
        }
    }
    if (deleting) {
        ConfirmDeleteDialog(
            if (selItems.size == 1) "1 item" else "${selItems.size} itens",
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
        throw IllegalStateException("Nenhum app instalado consegue abrir este tipo de arquivo")
    } catch (e: SecurityException) {
        throw IllegalStateException("Sem permissão para abrir o arquivo")
    }
}

// ======================================================================
// Visualizador em tela cheia (galeria)
// ======================================================================

@Composable
internal fun MediaViewer(items: List<VaultItem>, start: Int, vault: Vault, trash: Boolean = false, onClose: () -> Unit) {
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
                Toast.makeText(ctx, e.message ?: "Erro", Toast.LENGTH_LONG).show()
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
        val padBottom by animateDpAsState(if (chrome) bottom + 150.dp else 0.dp, tween(200), label = "gbottom")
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
                    IconButton(onClick = onClose) { Icon(Ic.Back, tr("Voltar", "Back"), tint = Color.White) }
                }
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(fmtLongDay(shownMs), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(fmtTime(shownMs), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, maxLines = 1)
                }
                Row(capsule.align(Alignment.CenterEnd).widthIn(min = 56.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    ViewerDownloadsButton(vault) { showDl = true }
                    IconButton(enabled = cur != null, onClick = { showInfo = true }) { Icon(Ic.Info, tr("Informações", "Details"), tint = Color.White) }
                }
            }
            }

            AnimatedVisibility(chrome, Modifier.align(Alignment.BottomCenter), enter = fadeIn(), exit = fadeOut()) {
            Column(Modifier.fillMaxWidth().padding(bottom = bottom + 8.dp)) {
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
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
                // Ações em cápsula segmentada: pontas bem arredondadas e cantos internos pequenos, com um vão fino entre elas.
                val fav = cur?.fav == true
                val canAct = cur != null && !busy
                ViewerActionBar(
                    if (lite) null else infoBackdrop,
                    if (trash) listOf(
                        ViewerAct(Ic.History, tr("Restaurar", "Restore"), canAct) { cur?.let { vault.restoreFromTrash(listOf(it)) } },
                        ViewerAct(Ic.Delete, tr("Excluir de vez", "Delete permanently"), canAct) { confirm = true },
                    ) else listOf(
                        ViewerAct(Ic.Share, tr("Compartilhar", "Share"), canAct) { cur?.let { launchExternal(it, true) } },
                        ViewerAct(Ic.Download, tr("Baixar", "Download"), canAct) {
                            cur?.let { m ->
                                Toast.makeText(ctx, tr("Baixando… acompanhe no botão de downloads", "Downloading… follow it in the downloads button"), Toast.LENGTH_SHORT).show()
                                vault.downloadToDevice(listOf(m))
                            }
                        },
                        ViewerAct(if (fav) Ic.Heart else Ic.HeartOutline, if (fav) tr("Remover dos favoritos", "Unfavorite") else tr("Favoritar", "Favorite"), canAct, if (fav) Color(0xFFFF6B8A) else Color.White) {
                            cur?.let { m -> scope.launch { try { vault.setFav(m, !m.fav) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro", "Error"), Toast.LENGTH_LONG).show() } } }
                        },
                        ViewerAct(Ic.OpenNew, tr("Abrir em outro app", "Open in another app"), canAct) { cur?.let { launchExternal(it, false) } },
                        ViewerAct(Ic.Delete, tr("Excluir", "Delete"), canAct) { confirm = true },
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
                    catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show() }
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
    val result by produceState<Result<File>?>(null, item.msgId) { value = runCatching { vault.fullFile(item) } }
    var rendered by remember { mutableStateOf(false) }
    var playErr by remember { mutableStateOf<String?>(null) }
    val dl by produceState(0f, item.fileId) { vault.fileProgress(item.fileId, item.size).collect { value = it } }
    val f = result?.getOrNull()
    val error = playErr ?: result?.exceptionOrNull()?.let { it.message ?: "Não foi possível abrir o vídeo" }
    // Vídeo que já está no aparelho abre em instantes: o anel de "Baixando/Preparando" só aparece se a espera passar de ~0,5 s.
    val showRing by produceState(false, item.msgId) { kotlinx.coroutines.delay(500); value = true }
    Box(Modifier.fillMaxSize()) {
        if (f != null) VideoPlayback(
            Uri.fromFile(f), item.date * 1000L, 0.dp, controlsBottom, onClose = {}, onRendered = { rendered = true }, onError = { playErr = it },
            actions = {}, embedded = true, chrome = chrome, hold = hold, onTap = onTap,
        )
        if (!rendered || error != null) {
            if (thumb != null) AsyncImage(File(thumb), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            when {
                error != null -> Text(error, color = Color.White, modifier = Modifier.align(Alignment.Center).padding(32.dp))
                !showRing -> {}
                f == null -> DownloadRing(dl, "Baixando do Telegram…", Modifier.align(Alignment.Center))
                else -> DownloadRing(null, "Preparando vídeo…", Modifier.align(Alignment.Center))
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
    // Deixa as próximas fotos prontas para a troca não mostrar tela vazia.
    LaunchedEffect(cardId, index) {
        for (k in 1..2) {
            val x = items.getOrNull(index + k) ?: continue
            runCatching { vault.thumbPath(x) }
            if (k == 1 && (!x.isVideo || x.size < 30_000_000L)) runCatching { vault.fullFile(x) }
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
            } else StoryPage(cur, vault) { loaded[cur.msgId] = true }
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
                        Box(Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.3f))) {
                            val f = if (i < index) 1f else if (i == index) prog.value else 0f
                            Box(Modifier.fillMaxHeight().fillMaxWidth(f).background(Color.White))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp).videoGlass(gb, CircleShape).clickable(onClick = onClose),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Ic.Back, tr("Voltar", "Back"), tint = Color.White, modifier = Modifier.size(22.dp)) }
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
                    ) { Icon(if (paused) Ic.Play else Ic.Pause, if (paused) tr("Reproduzir", "Play") else tr("Pausar", "Pause"), tint = Color.White, modifier = Modifier.size(22.dp)) }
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
                                    catch (e: Throwable) { Toast.makeText(ctx, e.message ?: "Erro", Toast.LENGTH_LONG).show() }
                                    sharing = false
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (sharing) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Icon(Ic.Share, tr("Compartilhar", "Share"), tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Box(
                        Modifier.size(42.dp).videoGlass(gb, CircleShape)
                            .clickable {
                                val item = live
                                scope.launch {
                                    try { vault.setFav(item, !item.fav) }
                                    catch (e: Throwable) { Toast.makeText(ctx, e.message ?: "Erro", Toast.LENGTH_LONG).show() }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (live.fav) Ic.Heart else Ic.HeartOutline, if (live.fav) tr("Remover dos favoritos", "Unfavorite") else tr("Favoritar", "Favorite"),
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
    val result by produceState<Result<File>?>(null, item.msgId) { value = runCatching { vault.fullFile(item) } }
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
        if (f != null && resumed) {
            val player = remember(f) {
                ExoPlayer.Builder(ctx).build().apply {
                    addListener(object : androidx.media3.common.Player.Listener {
                        override fun onRenderedFirstFrame() { rendered = true }
                        override fun onPlayerError(error: androidx.media3.common.PlaybackException) { failed = true }
                    })
                    setMediaItem(MediaItem.fromUri(Uri.fromFile(f)))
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
            AndroidView(factory = { c -> PlayerView(c).apply { this.player = player; useController = false } }, modifier = Modifier.fillMaxSize(), update = { it.player = player })
        }
        val t = thumb
        if (!rendered && t != null) AsyncImage(File(t), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        if (failed || result?.isFailure == true) Text(tr("Não foi possível reproduzir este vídeo", "Couldn't play this video"), color = Color.White)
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
                }) { Text(tr("Abrir no mapa", "Open map")) }
            }
        }
        InfoCard {
            Text(item.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            InfoLine("Heaven Cloud" + if (item.folder.isNotEmpty()) "  ·  " + item.folder.trim('/') else "")
            if (item.origin.isNotBlank()) InfoChip(tr("De ${item.origin}", "From ${item.origin}"))
            InfoLine(tr("Enviada em ", "Uploaded ") + fmtFullDateTime(item.sentAt * 1000L))
        }
        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Etiquetas", "Tags"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                if (canTag) TextButton(onClick = { tagging = true }) { Text(tr("Editar", "Edit")) }
            }
            val ls = splitLabels(item.labels)
            if (ls.isEmpty()) InfoLine(tr("Nenhuma etiqueta ainda.", "No tags yet."))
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
            Text(if (single) "Etiquetas" else "Etiquetar ${items.size} itens", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            if (!single) Text("As etiquetas abaixo serão acrescentadas às que cada item já tem.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            if (tags.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { t -> InputChip(selected = true, onClick = { tags = tags - t }, label = { Text(t) }, trailingIcon = { Icon(Ic.Close, "Remover", Modifier.size(16.dp)) }) }
                }
                Spacer(Modifier.height(10.dp))
            }
            OutlinedTextField(
                text, { text = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(tr("Nova etiqueta (personagem, roupa, tema…)", "New tag (character, outfit, theme…)")) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add(text) }),
                trailingIcon = { if (text.isNotBlank()) TextButton(onClick = { add(text) }) { Text("Add") } },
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
                        if (failed > 0) Toast.makeText(ctx, "$failed item(ns) não puderam ser etiquetados", Toast.LENGTH_LONG).show()
                        onDismiss()
                    }
                },
            ) { Text(if (saving) "Salvando…" else "Salvar") }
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

@Composable
private fun VideoPlayerDialog(item: VaultItem, vault: Vault, onClose: () -> Unit) {
    val lite = LocalLite.current
    val result by produceState<Result<File>?>(null, item.msgId) { value = runCatching { vault.fullFile(item) } }
    var playErr by remember { mutableStateOf<String?>(null) }
    var rendered by remember(item.msgId) { mutableStateOf(false) }
    val dl by produceState(0f, item.fileId) { vault.fileProgress(item.fileId, item.size).collect { value = it } }
    // Vídeo já no aparelho: não mostra o anel de "Baixando" nos primeiros ~0,5 s.
    val showRing by produceState(false, item.msgId) { kotlinx.coroutines.delay(500); value = true }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmDel by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            val r = result
            val f = r?.getOrNull()
            if (f != null) {
                VideoPlayback(
                    Uri.fromFile(f), item.date * 1000L, top, bottom, onClose, onRendered = { rendered = true }, onError = { playErr = it },
                    actions = { onMenu -> VideoActions(item, vault, onDelete = { confirmDel = true }, onMenu = onMenu) },
                )
            }
            // Baixando / preparando: fundo desfocado com a capa do vídeo (em vez de tela preta) e o anel de progresso.
            val ready = f != null && rendered && playErr == null
            AnimatedVisibility(!ready, enter = fadeIn(tween(150)), exit = fadeOut(tween(350))) {
                Box(Modifier.fillMaxSize().background(Color.Black)) {
                    // Sempre desfocado (no modo leve também): é só uma imagem, não custa bateria.
                    ViewerBlurBackdrop(item, vault)
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
                    when {
                        playErr != null -> Text(playErr!!, color = Color.White, modifier = Modifier.align(Alignment.Center).padding(32.dp))
                        !showRing && playErr == null -> {}
                        r == null -> DownloadRing(
                            dl,
                            "Baixando do Telegram…" + if (item.size > 0 && dl > 0f) "\n${fmtSize((item.size * dl).toLong())} de ${fmtSize(item.size)}" else "",
                            Modifier.align(Alignment.Center),
                        )
                        f != null -> DownloadRing(null, "Preparando vídeo…", Modifier.align(Alignment.Center))
                        else -> Text(r?.exceptionOrNull()?.message ?: "Não foi possível abrir o vídeo", color = Color.White, modifier = Modifier.align(Alignment.Center).padding(32.dp))
                    }
                    IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopStart).padding(top = top, start = 4.dp)) {
                        Icon(Ic.Back, null, tint = Color.White)
                    }
                    Text(
                        fmtLongDay(item.date * 1000L) + "  ·  " + fmtTime(item.date * 1000L), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = top + 16.dp),
                    )
                    // Mesmas ações do visualizador, também enquanto baixa/prepara.
                    VideoActions(item, vault, onDelete = { confirmDel = true }, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottom + 12.dp))
                }
            }
            if (confirmDel) {
                ConfirmDeleteDialog(
                    "\"${item.name}\"",
                    onConfirm = {
                        confirmDel = false
                        scope.launch {
                            try { vault.moveToTrash(listOf(item)); onClose() }
                            catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show() }
                        }
                    },
                    onDismiss = { confirmDel = false },
                )
            }
        }
    }
}

/** Ações fixas na tela (baixar, favoritar, compartilhar, abrir, excluir), como no visualizador de fotos. */
@Composable
private fun VideoActions(item: VaultItem, vault: Vault, onDelete: () -> Unit, modifier: Modifier = Modifier, onMenu: (Boolean) -> Unit = {}) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val all by vault.items.collectAsState()
    val live = remember(all, item.msgId) { all.firstOrNull { it.msgId == item.msgId } } ?: item
    var busy by remember { mutableStateOf(false) }
    fun external(share: Boolean) {
        busy = true
        scope.launch {
            try {
                val f = vault.fetch(live)
                openOrShare(ctx, f, live.mime, share)
            } catch (e: Throwable) {
                Toast.makeText(ctx, e.message ?: "Erro", Toast.LENGTH_LONG).show()
            }
            busy = false
        }
    }
    val glassBackdrop = LocalGlassBackdrop.current
    Box(modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.Center) {
    Row(Modifier.height(48.dp).videoGlass(glassBackdrop, Pill).padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(enabled = !busy, onClick = {
            Toast.makeText(ctx, "Baixando… acompanhe no botão de downloads", Toast.LENGTH_SHORT).show()
            vault.downloadToDevice(listOf(live))
        }) { Icon(Ic.Download, "Salvar no aparelho", tint = Color.White) }
        IconButton(enabled = !busy, onClick = {
            scope.launch { try { vault.setFav(live, !live.fav) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: "Erro", Toast.LENGTH_LONG).show() } }
        }) { Icon(if (live.fav) Ic.Heart else Ic.HeartOutline, if (live.fav) "Remover dos favoritos" else tr("Favoritar", "Favorite"), tint = if (live.fav) Color(0xFFFF6B8A) else Color.White) }
        IconButton(enabled = !busy, onClick = onDelete) { Icon(Ic.Delete, tr("Excluir", "Delete"), tint = Color.White) }
        IconButton(enabled = !busy, onClick = { external(true) }) { Icon(Ic.Share, tr("Compartilhar", "Share"), tint = Color.White) }
        IconButton(enabled = !busy, onClick = { external(false) }) { Icon(Ic.OpenNew, "Abrir em outro app", tint = Color.White) }
    }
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
        ExoPlayer.Builder(ctx).build().apply {
            addListener(object : androidx.media3.common.Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    onError(error.message ?: "Não foi possível reproduzir este vídeo")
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
                factory = { c -> (android.view.LayoutInflater.from(c).inflate(R.layout.player_texture, null) as PlayerView).apply { this.player = player } },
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
                            Icon(if (isPlaying) Ic.Pause else Ic.Play, if (isPlaying) tr("Pausar", "Pause") else tr("Reproduzir", "Play"), tint = Color.White, modifier = Modifier.size(24.dp))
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
                            Icon(if (muted) Ic.VolumeOff else Ic.VolumeUp, if (muted) tr("Ativar som", "Unmute") else tr("Silenciar", "Mute"), tint = Color.White, modifier = Modifier.size(21.dp))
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

private enum class SortBy(val label: String) { Date("Data"), Name("Nome"), Size("Tamanho"), Type("Tipo"), Shuffle("Embaralhado") }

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
        f.isVideo -> "Vídeo"
        f.isImage -> "Imagem"
        ext in setOf("zip", "rar", "7z", "tar", "gz") -> "Compactado"
        ext in setOf("xls", "xlsx", "csv", "ods") -> "Planilha"
        ext in setOf("mp3", "m4a", "wav", "flac", "ogg", "aac") || f.mime.startsWith("audio/") -> "Áudio"
        ext in setOf("pdf", "doc", "docx", "txt", "odt", "rtf", "ppt", "pptx") -> "Documento"
        ext == "apk" -> "App"
        else -> "Arquivo"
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
    val loc = java.util.Locale("pt", "BR")
    var m = java.text.SimpleDateFormat("MMM", loc).format(d)
    if (!m.endsWith(".")) m += "."
    val day = java.text.SimpleDateFormat("dd", loc).format(d)
    return if (sameYear) "$day de $m" else "$day de $m de ${java.text.SimpleDateFormat("yyyy", loc).format(d)}"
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
        if (fav) Icon(Ic.Star, "Favorita", tint = Color(0xFFFFC857), modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(20.dp))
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
            else Icon(if (f.isVideo) Ic.Play else Ic.File, null, tint = cs.onSurfaceVariant, modifier = Modifier.fillMaxSize(0.38f))
            Box(
                Modifier.align(Alignment.BottomEnd).padding(5.dp).size(if (cols >= 5) 16.dp else 22.dp).clip(CircleShape).background(Color(0xFF26272B)),
                contentAlignment = Alignment.Center,
            ) { Icon(Ic.Cloud, null, tint = cs.primary, modifier = Modifier.size(if (cols >= 5) 10.dp else 14.dp)) }
            if (f.fileFav) Icon(Ic.Star, "Favorito", tint = Color(0xFFFFC857), modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(if (cols >= 5) 14.dp else 20.dp))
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
    val tint = when {
        ext == "PDF" -> Color(0xFFE5534B)
        f.isVideo -> Color(0xFF4F8DF7)
        kind == "Compactado" -> Color(0xFFB4B8C2)
        kind == "Planilha" -> Color(0xFF3DAA5C)
        kind == "Áudio" -> Color(0xFFF08A3C)
        kind == "Documento" -> Color(0xFF5AA0FF)
        else -> cs.onSurfaceVariant
    }
    Column(Modifier.fillMaxWidth().then(if (selected) Modifier.padding(horizontal = 6.dp, vertical = 1.dp).clip(RoundedCornerShape(14.dp)).background(cs.primary.copy(alpha = 0.18f)) else Modifier)) {
        Row(
            Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLong).padding(start = 16.dp, end = 4.dp, top = if (compact) 6.dp else 12.dp, bottom = if (compact) 6.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Bloco do ícone: quadrado escuro arredondado + selo de nuvem no canto (o arquivo está na nuvem).
            Box(Modifier.size((if (compact) 32 else 44).dp + (zoom * 6).dp)) {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(if (compact) 9.dp else 12.dp)).background(cs.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                    if (f.isMedia) Thumb(f, vault, Modifier.fillMaxSize())
                    else Icon(if (f.isVideo) Ic.Play else Ic.File, null, tint = tint, modifier = Modifier.size(28.dp))
                }
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 5.dp, y = 5.dp).size(22.dp).clip(CircleShape).background(Color(0xFF26272B)),
                    contentAlignment = Alignment.Center,
                ) { Icon(Ic.Cloud, null, tint = Color(0xFFB9BDC6), modifier = Modifier.size(14.dp)) }
                // Favorito (favorito de arquivo): estrela no canto superior direito. Só indica; favoritar/desfavoritar é segurando a linha.
                if (f.fileFav) {
                    Icon(Ic.Star, "Favorito", tint = Color(0xFFFFC857), modifier = Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-8).dp).size(20.dp))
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
                        (if (f.parts.isNotEmpty()) " • em pedaços" else "") + (if (showFolder && f.folder.isNotEmpty()) " • ${f.folder}" else ""),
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
            fun entry(fp: String): FolderEntry {
                val fe = FolderEntry(fp.substringAfterLast('/'), path = fp)
                for (x in inFiles) if (x.folder == fp || x.folder.startsWith("$fp/")) {
                    if (x.folder == fp) fe.addFile(x.msgId)
                    else fe.addSub(x.folder.removePrefix("$fp/").substringBefore('/'))
                    if (x.sentAt > fe.date) fe.date = x.sentAt
                    fe.size += x.size
                }
                for (e in extra) if (e.startsWith("$fp/")) fe.addSub(e.removePrefix("$fp/").substringBefore('/'))
                return fe
            }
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
                    if (tokens.all { last.contains(it) }) {
                        val fe = FolderEntry(fp.substringAfterLast('/'), path = fp)
                        for (x in inFiles) if (x.folder == fp || x.folder.startsWith("$fp/")) {
                            if (x.folder == fp) fe.addFile(x.msgId)
                            else fe.addSub(x.folder.removePrefix("$fp/").substringBefore('/'))
                            if (x.sentAt > fe.date) fe.date = x.sentAt
                            fe.size += x.size
                        }
                        for (e in extra) if (e.startsWith("$fp/")) fe.addSub(e.removePrefix("$fp/").substringBefore('/'))
                        folders[fp] = fe
                    }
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
                        IconButton(onClick = { favView = false }) { Icon(Ic.Back, tr("Voltar", "Back"), tint = cs.onSurface) }
                        Text(tr("Favoritos", "Favorites"), fontSize = 24.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    }
                }
            }
            // ---------- dentro de uma pasta: voltar + nome ----------
            if (path.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { path = path.substringBeforeLast('/'); fq = "" }) { Icon(Ic.Back, tr("Voltar", "Back"), tint = cs.onSurface) }
                        Text(path.substringAfterLast('/'), fontSize = 24.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val segs = path.split("/").filter { it.isNotEmpty() }
                    val crumbScroll = rememberScrollState()
                    LaunchedEffect(path) { crumbScroll.animateScrollTo(crumbScroll.maxValue) }
                    Row(Modifier.fillMaxWidth().horizontalScroll(crumbScroll).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("arquivos", "files"), fontSize = 13.sp, color = cs.primary, maxLines = 1, softWrap = false,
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
                // Raiz: soma de todos os arquivos. Dentro de pasta/subpasta: só o peso da pasta aberta (inclui as subpastas dela); recalcula ao entrar/sair.
                val used = remember(all, path) {
                    if (path.isEmpty()) all.filter { it.folder.isNotEmpty() || !it.showInGallery }.sumOf { it.size }
                    else all.filter { it.folder == path || it.folder.startsWith("$path/") }.sumOf { it.size }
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
                                if (fq.isEmpty()) Text(tr("Buscar em arquivos", "Search files"), color = cs.onSurfaceVariant, fontSize = 17.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                inner()
                            }
                        },
                    )
                    if (fq.isNotEmpty()) IconButton(onClick = { fq = "" }, modifier = Modifier.size(36.dp)) { Icon(Ic.Close, "Limpar", tint = cs.onSurfaceVariant) }
                    Box(Modifier.width(1.dp).height(28.dp).background(cs.outlineVariant))
                    Box {
                        Row(
                            Modifier.clip(Pill).clickable { sortMenu = true }.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (sort == SortBy.Date) "Recentes" else sort.label, fontSize = 15.sp)
                        }
                        GlassMenu(sortMenu, { sortMenu = false }) {
                            val sortOpts = listOf(
                                Triple("AZ", tr("Nome (A - Z)", "Name (A - Z)"), SortBy.Name to true), Triple("ZA", tr("Nome (Z - A)", "Name (Z - A)"), SortBy.Name to false),
                                Triple("", tr("Tamanho (Menor)", "Size (smallest)"), SortBy.Size to true), Triple("", tr("Tamanho (Maior)", "Size (largest)"), SortBy.Size to false),
                                Triple("", tr("Data (Mais antigo)", "Date (oldest)"), SortBy.Date to true), Triple("", tr("Data (Mais recente)", "Date (newest)"), SortBy.Date to false),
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
                            DropdownMenuItem(modifier = Modifier.height(40.dp), contentPadding = PaddingValues(horizontal = 14.dp), text = { Text(fontSize = 14.sp, text = (if (!grid && compact) "✓ " else "") + "Compacto") }, onClick = { grid = false; compact = true; viewMenu = false })
                            DropdownMenuItem(modifier = Modifier.height(40.dp), contentPadding = PaddingValues(horizontal = 14.dp), text = { Text(fontSize = 14.sp, text = (if (!grid && !compact) "✓ " else "") + "Detalhado") }, onClick = { grid = false; compact = false; viewMenu = false })
                            DropdownMenuItem(modifier = Modifier.height(40.dp), contentPadding = PaddingValues(horizontal = 14.dp), text = { Text(fontSize = 14.sp, text = (if (grid) "✓ " else "") + "Grade em colunas") }, onClick = { grid = true; viewMenu = false })
                        }
                    }
                }
                // O espaço usado fica fora do campo: dentro dele sobrava pouca largura e o "GB" era cortado.
                Text("${fmtSize(used)} em arquivos", fontSize = 12.sp, lineHeight = 14.sp, maxLines = 1, softWrap = false, color = cs.onSurfaceVariant, modifier = Modifier.fillMaxWidth().wrapContentHeight().padding(start = 36.dp, end = 16.dp, top = 0.dp, bottom = 6.dp))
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
                        Text(tr("Favoritos", "Favorites"), fontSize = 17.sp, modifier = Modifier.weight(1f))
                        Text("$favCount", fontSize = 14.sp, color = cs.onSurfaceVariant)
                        Icon(Ic.ChevronRight, null, tint = cs.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                    }
                }
            }
            // ---------- pastas ----------
            if (fq.isBlank() || folders.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 4.dp, top = 0.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (fq.isNotBlank()) tr("Pastas encontradas", "Folders found") else if (inFav) tr("Pastas favoritas", "Favorite folders") else if (flat) tr("Todas as pastas", "All folders") else tr("Pastas", "Folders"), fontSize = 22.sp, modifier = Modifier.weight(1f))
                        if (loading) CircularProgressIndicator(Modifier.padding(end = 8.dp).size(16.dp), strokeWidth = 2.dp)
                        if (folders.size > 3) TextButton(onClick = { allFolders = !allFolders }) { Text(if (allFolders) tr("Menos", "Less") else "Ver todas (${folders.size})", fontSize = 15.sp) }
                        // Nova pasta direto no cabeçalho (atualizar a lista é só puxando para baixo).
                        IconButton(onClick = { newFolder = true }, modifier = Modifier.size(40.dp)) { Icon(Ic.NewFolder, tr("Nova pasta", "New folder"), tint = cs.onSurface) }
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
                    return Triple(fp, (if (fe.count == 1) "1 item" else "${fe.count} itens") + " · " + fmtSize(fe.size), covers[fp]?.let { byId[it] })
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
                            when { fq.isNotBlank() -> "Arquivos encontrados"; inFav -> "Arquivos favoritos"; path.isEmpty() && sort == SortBy.Date -> "Arquivos recentes"; else -> "Arquivos" },
                            fontSize = 22.sp, modifier = Modifier.weight(1f),
                        )
                        if (path.isEmpty() && fq.isBlank() && !flat && !inFav && files.size > RECENT_FILES) {
                            TextButton(onClick = { allFiles = !allFiles }) { Text(if (allFiles) tr("Ver menos", "See less") else tr("Ver tudo", "See all"), fontSize = 15.sp) }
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
                item(span = { GridItemSpan(maxLineSpan) }) { Text(if (loading || stale) "" else if (fq.isNotBlank()) "Nada encontrado para “${fq.trim()}”." else if (inFav) "Nenhum favorito ainda. Segure um arquivo ou pasta e escolha Favoritar." else "Pasta vazia. Toque em Carregar.", color = cs.onSurfaceVariant, modifier = Modifier.padding(32.dp)) }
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
                onVault = { vault.setSecret(emptyList(), chosen, true); selFolders = emptySet(); Toast.makeText(ctx, tr("Movendo para o Cofre…", "Moving to Vault…"), Toast.LENGTH_SHORT).show() },
                onMove = { pasteFolders = chosen; selFolders = emptySet() },
                onDelete = { delFolders = chosen },
                onRename = { if (chosen.size == 1) { renFolder = chosen.first(); selFolders = emptySet() } else Toast.makeText(ctx, "Selecione apenas 1 pasta para renomear", Toast.LENGTH_SHORT).show() },
                onCover = { if (chosen.size == 1) { coverFolder = chosen.first(); selFolders = emptySet() } else Toast.makeText(ctx, "Selecione apenas 1 pasta para escolher a miniatura", Toast.LENGTH_SHORT).show() },
                onFav = {
                    chosen.forEach { vault.setFolderFav(it, !allFavF) }
                    Toast.makeText(ctx, if (allFavF) tr("Removidas dos favoritos", "Removed from favorites") else "Pasta(s) favoritada(s)", Toast.LENGTH_SHORT).show()
                    selFolders = emptySet()
                },
                favActive = allFavF,
                unit = "pasta", units = "pastas",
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
                onVault = { vault.setSecret(selItems, emptyList(), true); sel = emptySet(); Toast.makeText(ctx, tr("Movendo para o Cofre…", "Moving to Vault…"), Toast.LENGTH_SHORT).show() },
                onMove = { paste = false to selItems; sel = emptySet() },
                onDelete = { deletingSel = true },
                onCopy = { paste = true to selItems; sel = emptySet() },
                onRename = { if (selItems.size == 1) renameItem = selItems.first() else Toast.makeText(ctx, "Selecione apenas 1 arquivo para renomear", Toast.LENGTH_SHORT).show() },
                onInfo = { if (selItems.size == 1) infoItem = selItems.first() else Toast.makeText(ctx, "${selItems.size} itens · ${fmtSize(selTotal)}", Toast.LENGTH_SHORT).show() },
                onFav = {
                    // Todos já favoritos: tira; senão favorita todos os selecionados de uma vez.
                    val l = selItems
                    val allFav = l.isNotEmpty() && l.all { it.fileFav }
                    vault.setFileFavMany(l, !allFav)
                    Toast.makeText(ctx, if (allFav) tr("Removidos dos favoritos", "Removed from favorites") else "Favoritando ${l.size} item(ns)…", Toast.LENGTH_SHORT).show()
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
                hz, paste != null && !selecting, isCopy, list.size, if (path.isEmpty()) tr("arquivos", "files") else path.substringAfterLast('/'),
                onCancel = { paste = null },
                onConfirm = {
                    val dest = path
                    paste = null
                    if (isCopy) {
                        Toast.makeText(ctx, tr("Copiando…", "Copying…"), Toast.LENGTH_SHORT).show()
                        scope.launch {
                            var fail = 0
                            list.forEach { f -> try { vault.copyTo(f, dest) } catch (e: Throwable) { fail++ } }
                            Toast.makeText(ctx, if (fail == 0) tr("Copiado", "Copied") else tr("$fail não puderam ser copiados", "$fail couldn't be copied"), Toast.LENGTH_SHORT).show()
                        }
                    } else moveMany(scope, ctx, vault, list, dest)
                },
            )
        }
        run {
            val froms = pasteFolders ?: emptyList()
            PasteHost(
                hz, pasteFolders != null && !selecting, false, froms.size, if (path.isEmpty()) tr("arquivos", "files") else path.substringAfterLast('/'),
                onCancel = { pasteFolders = null },
                onConfirm = {
                    val dest = path
                    val bad = froms.any { dest == it || dest.startsWith("$it/") }
                    val same = froms.all { it.substringBeforeLast('/') == dest }
                    if (bad) Toast.makeText(ctx, tr("Não dá para mover uma pasta para dentro dela mesma", "You can't move a folder into itself"), Toast.LENGTH_LONG).show()
                    else if (same) Toast.makeText(ctx, tr("As pastas já estão aqui", "The folders are already here"), Toast.LENGTH_SHORT).show()
                    else {
                        pasteFolders = null
                        Toast.makeText(ctx, tr("Movendo…", "Moving…"), Toast.LENGTH_SHORT).show()
                        scope.launch {
                            try {
                                var failed = 0
                                froms.forEach { failed += vault.moveFolder(it, dest) }
                                Toast.makeText(ctx, if (failed == 0) (if (froms.size == 1) tr("Pasta movida", "Folder moved") else tr("Pastas movidas", "Folders moved")) else tr("$failed arquivo(s) não puderam ser movidos", "$failed file(s) couldn't be moved"), Toast.LENGTH_LONG).show()
                            } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao mover", "Error moving"), Toast.LENGTH_LONG).show() }
                        }
                    }
                },
                unit = tr("pasta", "folder"), units = tr("pastas", "folders"),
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
            if (selItems.size == 1) "1 item" else "${selItems.size} itens",
            onConfirm = { deletingSel = false; val l = selItems; sel = emptySet(); deleteMany(scope, ctx, vault, l) },
            onDismiss = { deletingSel = false },
        )
    }

    if (newFolder) {
        var name by remember { mutableStateOf("") }
        GlassAlertDialog(
            onDismissRequest = { newFolder = false },
            title = { Text(tr("Nova pasta", "New folder")) },
            text = { OutlinedTextField(name, { name = it.replace("/", "") }, singleLine = true, label = { Text(tr("Nome", "Name")) }) },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    val np = normalizeFolder("$path/$name"); path = np; newFolder = false
                    scope.launch { try { vault.createFolder(np) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao criar a pasta", "Error creating folder"), Toast.LENGTH_LONG).show() } }
                }) { Text(tr("Criar", "Create")) }
            },
            dismissButton = { TextButton(onClick = { newFolder = false }) { Text(tr("Cancelar", "Cancel")) } },
        )
    }
    selected?.let { ItemSheet(it, vault) { selected = null } }
    pdf?.let { PdfViewerDialog(it, vault) { pdf = null } }
    player?.let { VideoPlayerDialog(it, vault) { player = null } }
    viewer?.let { (list, i) ->
        val byId = all.associateBy { it.msgId }
        MediaViewer(list.mapNotNull { byId[it.msgId] }, i, vault) { viewer = null }
    }

    infoItem?.let { InfoSheet(it, null, vault) { infoItem = null } }
    renameItem?.let { r ->
        var nm by remember(r) { mutableStateOf(r.name) }
        GlassAlertDialog(
            onDismissRequest = { renameItem = null },
            title = { Text(tr("Renomear", "Rename")) },
            text = { OutlinedTextField(nm, { nm = it }, singleLine = true, label = { Text(tr("Nome", "Name")) }) },
            confirmButton = {
                TextButton(enabled = nm.isNotBlank() && nm != r.name, onClick = {
                    renameItem = null; sel = emptySet()
                    scope.launch { try { vault.rename(r, nm) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao renomear", "Error renaming"), Toast.LENGTH_LONG).show() } }
                }) { Text(tr("Renomear", "Rename")) }
            },
            dismissButton = { TextButton(onClick = { renameItem = null }) { Text(tr("Cancelar", "Cancel")) } },
        )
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
            title = { Text(tr("Renomear pasta", "Rename folder")) },
            text = { OutlinedTextField(nm, { nm = it.replace("/", "") }, singleLine = true, label = { Text(tr("Nome", "Name")) }) },
            confirmButton = {
                TextButton(enabled = nm.isNotBlank(), onClick = {
                    renFolder = null
                    val parent = f.substringBeforeLast('/')
                    val renamed = normalizeFolder("$parent/${nm.replace("/", "-").trim()}")
                    scope.launch {
                        try {
                            val failed = vault.renameFolder(f, nm)
                            if (failed > 0) Toast.makeText(ctx, "$failed arquivo(s) não puderam ser atualizados", Toast.LENGTH_LONG).show()
                        } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao renomear", "Error renaming"), Toast.LENGTH_LONG).show() }
                    }
                }) { Text(tr("Renomear", "Rename")) }
            },
            dismissButton = { TextButton(onClick = { renFolder = null }) { Text(tr("Cancelar", "Cancel")) } },
        )
    }
    moveItem?.let { m ->
        MoveDialog("Mover \"${m.name}\" para", allFolderPaths(all, extra), onDismiss = { moveItem = null }) { dest ->
            moveItem = null
            scope.launch {
                try { vault.move(m, dest); Toast.makeText(ctx, tr("Movido", "Moved"), Toast.LENGTH_SHORT).show() }
                catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao mover", "Error moving"), Toast.LENGTH_LONG).show() }
            }
        }
    }
    delItem?.let { d ->
        ConfirmDeleteDialog(
            "\"${d.name}\"",
            onConfirm = {
                delItem = null
                scope.launch { try { vault.moveToTrash(listOf(d)) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show() } }
            },
            onDismiss = { delItem = null },
        )
    }
    delFolders?.let { ds ->
        val n = all.count { x -> ds.any { x.folder == it || x.folder.startsWith("$it/") } }
        val what = if (ds.size == 1) "a pasta \"${ds.first().substringAfterLast('/')}\" e $n arquivo(s)" else "${ds.size} pastas e $n arquivo(s)"
        ConfirmDeleteDialog(
            what,
            permanent = true,
            onConfirm = {
                delFolders = null; selFolders = emptySet()
                scope.launch { try { ds.forEach { vault.deleteFolder(it) } } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show() } }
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
                            q, { q = it }, singleLine = true, placeholder = { Text(tr("Buscar pasta", "Search folder")) },
                            modifier = Modifier.weight(1f).focusRequester(focus),
                        )
                    } else {
                        Text(tr("Escolha a pasta", "Choose folder"), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    }
                    IconButton(onClick = { searching = !searching; if (!searching) q = "" }) {
                        Icon(if (searching) Ic.Close else Ic.Search, if (searching) "Fechar busca" else "Buscar pasta", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
                LazyColumn(Modifier.heightIn(max = 260.dp)) {
                    if (q.isBlank()) item { Text("/  (raiz)", color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth().clickable { onPick("") }.padding(vertical = 12.dp)) }
                    if (q.isNotBlank() && shown.isEmpty()) item { Text(tr("Nenhuma pasta encontrada", "No folder found"), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp)) }
                    items(shown) { p -> Text(p, modifier = Modifier.fillMaxWidth().clickable { onPick(p) }.padding(vertical = 12.dp)) }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(newName, { newName = it }, singleLine = true, label = { Text(tr("Ou nova pasta (ex.: /Filmes/2026)", "Or a new folder (e.g. /Movies/2026)")) })
            }
        },
        confirmButton = { TextButton(enabled = newName.isNotBlank(), onClick = { onPick(normalizeFolder(newName)) }) { Text(tr("Mover para nova", "Move to new")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancelar", "Cancel")) } },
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
    cover: VaultItem? = null, badge: String = "", onClick: () -> Unit,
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
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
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
                Text("Baixando do Telegram… acompanhe no botão de downloads", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Button(modifier = Modifier.fillMaxWidth(), onClick = {
                    if (item.isPdf()) { showPdf = true; return@Button }
                    busy = true
                    scope.launch {
                        try {
                            val f = vault.fetch(item)
                            openOrShare(ctx, f, item.mime, false)
                        } catch (e: Throwable) {
                            Toast.makeText(ctx, e.message ?: "Erro ao abrir", Toast.LENGTH_LONG).show()
                        }
                        busy = false
                    }
                }) { Text("Abrir") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
                    Toast.makeText(ctx, "Baixando… acompanhe no botão de downloads", Toast.LENGTH_SHORT).show()
                    vault.downloadToDevice(listOf(item))
                    onDismiss()
                }) { Text(tr("Salvar no aparelho", "Save to device")) }
                Spacer(Modifier.height(8.dp))
                TextButton(modifier = Modifier.fillMaxWidth(), onClick = { confirm = true }) {
                    Text(tr("Excluir do cofre", "Delete from vault"), color = MaterialTheme.colorScheme.error)
                }
            }
          }
        }
    }
    if (showPdf) PdfViewerDialog(item, vault) { showPdf = false }
    if (confirm) {
        ConfirmDeleteDialog(
            "\"${item.name}\"",
            onConfirm = {
                confirm = false
                scope.launch {
                    try { vault.moveToTrash(listOf(item)); onDismiss() }
                    catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show() }
                }
            },
            onDismiss = { confirm = false },
        )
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
            Text("em pedaços ${fmtSize(item.size)}", fontSize = 16.sp, color = cs.primary)
            Text(item.name, fontSize = 26.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        }
        IconButton(onClick = onDismiss) { Icon(Ic.Close, "Fechar", tint = cs.onSurface) }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        "Este arquivo passa de 2 GB e está guardado em pedaços. \"Download via gerenciador\" baixa todos e junta num arquivo só; ou baixe cada pedaço abaixo.",
        fontSize = 16.sp, color = cs.onSurfaceVariant,
    )
    TextButton(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), onClick = onDelete) { Text(tr("Excluir", "Delete"), fontSize = 18.sp, color = cs.primary) }
    Button(
        modifier = Modifier.fillMaxWidth().height(58.dp),
        colors = ButtonDefaults.buttonColors(containerColor = cs.primary.copy(alpha = 0.28f), contentColor = cs.onSurface),
        onClick = {
            Toast.makeText(ctx, "Baixando… acompanhe no botão de downloads", Toast.LENGTH_SHORT).show()
            vault.downloadToDevice(listOf(item))
            onDismiss()
        },
    ) { Text(tr("Download via gerenciador", "Download via manager"), fontSize = 18.sp) }
    Spacer(Modifier.height(12.dp))
    for (i in 0..last) {
        val p = item.parts.firstOrNull { it.idx == i }
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(cs.surfaceVariant), contentAlignment = Alignment.Center) {
                Icon(Ic.File, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("pedaço #${i + 1}", fontSize = 18.sp)
                Text(if (p != null) fmtSize(p.size) else "faltando — atualize a lista", fontSize = 13.sp, color = if (p != null) cs.onSurfaceVariant else cs.error)
            }
            if (p != null) {
                val t = tl.lastOrNull { !it.up && it.item?.msgId == p.msgId && it.item?.parts.isNullOrEmpty() }
                when (t?.state) {
                    TState.Active, TState.Preparing -> CircularProgressIndicator(progress = { (t?.progress ?: 0f).coerceAtLeast(0.05f) }, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                    TState.Done -> Icon(Ic.Check, "Baixado", tint = cs.primary, modifier = Modifier.size(28.dp))
                    else -> IconButton(onClick = {
                        // Cada pedaço vira um arquivo avulso em Download/HeavenCloud (nome do pedaço, ex.: 0Filme.mkv).
                        val piece = item.copy(
                            msgId = p.msgId, fileId = p.fileId, name = p.name, mime = "application/octet-stream", size = p.size,
                            parts = emptyList(), partGid = "", thumbFileId = 0, isVideo = false,
                        )
                        vault.downloadToDevice(listOf(piece))
                    }) { Icon(Ic.Download, "Baixar pedaço", tint = cs.primary, modifier = Modifier.size(28.dp)) }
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
        LocalGif(uri, null, Modifier.fillMaxSize())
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
            if (al.total == 1) tr("1 item", "1 item") else tr("${al.total} itens", "${al.total} items"),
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
                SettingsLabel(tr("Sincronização", "Sync"))
                SettingsCard {
                    SettingsSwitchRow(
                        tr("Sincronização automática", "Automatic sync"),
                        tr("Fotos e vídeos novos das pastas abaixo são enviados sozinhos para a Galeria.", "New photos and videos in the folders below are uploaded to the Gallery automatically."),
                        enabled,
                    ) { sync.setEnabled(it) }
                }
                SettingsLabel(tr("Pastas do aparelho", "Device folders"))
                Text(
                    tr("Estas pastas serão incluídas automaticamente no backup para a Galeria. As fotos e vídeos novos delas são enviados sozinhos.", "These folders are included automatically in the backup to the Gallery. New photos and videos in them are uploaded on their own."),
                    fontSize = 13.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                )
            }
            if (!permOk) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr("Permita o acesso às fotos e vídeos para escolher as pastas do aparelho.", "Allow access to photos and videos to choose device folders."), color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { permLauncher.launch(perms) }) { Text(tr("Permitir acesso", "Allow access")) }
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
                val msg = if (sync.enabled.value) tr("Backup salvo para $on pasta(s)", "Backup saved for $on folder(s)")
                else tr("Pastas salvas. Ligue a sincronização automática para enviar.", "Folders saved. Turn on automatic sync to upload.")
                Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
            },
        ) { Text(tr("Salvar e fazer backup", "Save and back up"), fontSize = 17.sp) }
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
    val modes = listOf(2 to tr("Branco", "Light"), 1 to tr("Escuro", "Dark"), 0 to tr("Automático", "Automatic"))
    SettingsLabel(tr("Tema", "Theme"))
    SettingsCard {
        SettingsValueRow(tr("Modo de Tema", "Theme mode"), modes.firstOrNull { it.first == prefs.theme }?.second ?: modes.last().second) { showTheme = true }
        SettingsSegmented(modes, prefs.theme, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) { prefs.theme = it }
        SettingsDivider()
        val amoledOn = prefs.theme != 2
        SettingsSwitchRow(
            tr("Modo AMOLED", "AMOLED mode"),
            if (amoledOn) "Fundo preto puro no tema escuro (economiza bateria em tela OLED)" else "Vale só para o tema escuro",
            prefs.amoled, enabled = amoledOn,
        ) { prefs.amoled = it }
    }
    if (showTheme) {
        GlassAlertDialog(
            onDismissRequest = { showTheme = false },
            title = { Text(tr("Modo de Tema", "Theme mode")) },
            text = { Column { modes.forEach { (m, label) -> ChoiceRow(label, selected = prefs.theme == m) { prefs.theme = m; showTheme = false } } } },
            confirmButton = { TextButton(onClick = { showTheme = false }) { Text(tr("Fechar", "Close")) } },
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
            if (tmp.length() > 25L * 1024 * 1024) error("Arquivo grande demais para ser uma fonte")
            if (android.graphics.Typeface.Builder(tmp).build() == null) error("Esse arquivo não é uma fonte válida (use .ttf ou .otf)")
            val dst = File(dir, "custom.ttf")
            if (dst.exists()) dst.delete()
            if (!tmp.renameTo(dst)) error("Não foi possível guardar a fonte")
        }.onSuccess {
            prefs.fontRev = prefs.fontRev + 1
            prefs.fontMode = 3
            Toast.makeText(ctx, "Fonte aplicada", Toast.LENGTH_SHORT).show()
        }.onFailure {
            runCatching { tmp.delete() }
            Toast.makeText(ctx, it.message ?: "Não foi possível usar essa fonte", Toast.LENGTH_LONG).show()
        }
    }
    val hasCustom = remember(prefs.fontRev) { File(ctx.filesDir, "fonts/custom.ttf").exists() }
    val customFamily = remember(prefs.fontRev, hasCustom) {
        if (!hasCustom) null else runCatching { android.graphics.Typeface.Builder(File(ctx.filesDir, "fonts/custom.ttf")).build()?.let { FontFamily(it) } }.getOrNull()
    }
    var showFont by remember { mutableStateOf(false) }
    var showGlass by remember { mutableStateOf(false) }

    SettingsValueRow(
        "Fonte",
        when (prefs.fontMode) { 1 -> "Serifada"; 2 -> "Monoespaçada"; 3 -> if (hasCustom) "Personalizada" else "Padrão do Sistema"; else -> "Padrão do Sistema" },
        sub = if (hasCustom) "Personalizada" else null,
    ) { showFont = true }
    SettingsDivider()
    // Tocar no texto abre as três opções (inclui "Automático"); a chave liga ou desliga direto.
    Row(
        Modifier.fillMaxWidth().clickable { showGlass = true }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Liquid Glass", fontSize = 17.sp)
            Text(
                when (prefs.liteMode) {
                    1 -> "Desativado · preto sólido"
                    2 -> "Ativado"
                    else -> "Automático · agora " + if (liteNow) "desativado" else "ativo"
                },
                fontSize = 13.sp, color = cs.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        SettingsSwitch(checked = !liteNow, onCheckedChange = { prefs.liteMode = if (it) 2 else 1 })
    }
    SettingsDivider()
    SettingsSwitchRow(
        tr("Animar GIFs", "Animate GIFs"),
        tr("Reproduz os GIFs em todo o app. Desative para reduzir o atraso e o uso de dados.", "Play GIFs across the app. Turn off to reduce lag and data use."),
        prefs.animateGifs,
    ) { prefs.animateGifs = it }

    if (showFont) {
        GlassAlertDialog(
            onDismissRequest = { showFont = false },
            title = { Text(tr("Fonte", "Font")) },
            text = {
                Column {
                    FontOption("Serifada", "Aa Bb Cc 0123456789", FontFamily.Serif, prefs.fontMode == 1) { prefs.fontMode = 1; showFont = false }
                    FontOption("Monoespaçada", "Aa Bb Cc 0123456789", FontFamily.Monospace, prefs.fontMode == 2) { prefs.fontMode = 2; showFont = false }
                    FontOption(
                        "Personalizada",
                        if (hasCustom) "Aa Bb Cc 0123456789" else "Escolher um arquivo .ttf ou .otf",
                        customFamily, prefs.fontMode == 3 && hasCustom,
                    ) {
                        if (hasCustom) { prefs.fontMode = 3; showFont = false } else fontPicker.launch(arrayOf("*/*"))
                    }
                    if (hasCustom) {
                        TextButton(onClick = { fontPicker.launch(arrayOf("*/*")) }) { Text(tr("Trocar arquivo de fonte", "Change font file")) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFont = false }) { Text(tr("Fechar", "Close")) } },
            dismissButton = { TextButton(onClick = { prefs.fontMode = 0; showFont = false }) { Text(tr("Padrão do sistema", "System default")) } },
        )
    }

    if (showGlass) {
        GlassAlertDialog(
            onDismissRequest = { showGlass = false },
            title = { Text("Liquid Glass") },
            text = {
                Column {
                    ChoiceRow("Automático", "Ativo apenas fora da economia de bateria", prefs.liteMode == 0) { prefs.liteMode = 0 }
                    ChoiceRow("Ativado", "Efeito de vidro e desfoque sempre ligados", prefs.liteMode == 2) { prefs.liteMode = 2 }
                    ChoiceRow("Desativado", "Barras e botões ficam em preto sólido, sem desfoque", prefs.liteMode == 1) { prefs.liteMode = 1 }
                }
            },
            confirmButton = { TextButton(onClick = { showGlass = false }) { Text(tr("Fechar", "Close")) } },
        )
    }
}

@Composable
private fun AccentPage(prefs: Prefs) {
    // A cor de destaque é fixa (azul-aço frio, #7DD3FC): aqui ficam o modo leve, a fonte e a exibição da Galeria.
    var showView by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        ThemeSection(prefs)
        SettingsLabel(tr("Personalização", "Personalization"))
        SettingsCard {
            LiteAndFontSection(prefs)
            SettingsDivider()
            val view = if (prefs.galleryMosaic) tr("Mosaico", "Mosaic") else tr("Grade", "Grid")
            SettingsValueRow(tr("Exibição da Galeria", "Gallery view"), view, sub = view) { showView = true }
        }
        Spacer(Modifier.height(12.dp))
    }
    if (showView) {
        GlassAlertDialog(
            onDismissRequest = { showView = false },
            title = { Text(tr("Exibição da Galeria", "Gallery view")) },
            text = {
                Column {
                    ChoiceRow(tr("Grade", "Grid"), tr("Miniaturas quadradas, todas do mesmo tamanho", "Square thumbnails, all the same size"), !prefs.galleryMosaic) { prefs.galleryMosaic = false }
                    ChoiceRow(tr("Mosaico", "Mosaic"), tr("Linhas com a proporção de cada foto (retrato, paisagem); a pinça ajusta a densidade", "Rows that keep each photo's shape; pinch adjusts density"), prefs.galleryMosaic) { prefs.galleryMosaic = true }
                }
            },
            confirmButton = { TextButton(onClick = { showView = false }) { Text(tr("Fechar", "Close")) } },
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

    // Ao abrir ou fechar uma subtela a barra volta expandida (ela só encolhe rolando o menu principal).
    LaunchedEffect(page) { chrome.visible = true }
    val p = page
    if (p != null) {
        SubPage(p, app, accent, onAccent, onBack = { page = null })
        return
    }

    val menuLoading by app.vault.loading.collectAsState()
    PullToRefreshBox(isRefreshing = menuLoading, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().nestedScroll(chromeConn).vaultHazeSource(hz).statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 130.dp)) {
        val trTotals by app.vault.transferTotals.collectAsState()
        val nDone = trTotals.dlDone
        val all by app.vault.items.collectAsState()
        val name by app.vault.meName.collectAsState()
        val avatar by app.vault.meAvatar.collectAsState()
        val busy by app.vault.loading.collectAsState()
        val transfers by app.vault.transfers.collectAsState()
        val moving = transfers.any { it.state == TState.Active || it.state == TState.Preparing }
        val stats = remember(all) {
            val g = all.filter { it.showInGallery && it.folder.isEmpty() }
            val ph = g.filter { !it.isVideo }
            val vd = g.filter { it.isVideo }
            val ot = all.filter { !(it.showInGallery && it.folder.isEmpty()) }
            listOf(ph.size to ph.sumOf { it.size }, vd.size to vd.sumOf { it.size }, ot.size to ot.sumOf { it.size })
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
                    Text(if (busy || moving) tr("Sincronizando...", "Syncing...") else tr("Sincronizado", "Synced"), fontSize = 15.sp, fontWeight = FontWeight.Medium)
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
                Text(tr("Armazenamento", "Storage"), fontSize = 16.sp, maxLines = 1, modifier = Modifier.weight(1f))
                Text("${fmtSize(totalBytes)} usado · ilimitado", fontSize = 12.sp, maxLines = 1, color = cs.onSurfaceVariant)
                Icon(Ic.ChevronRight, null, tint = cs.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(8.dp))
            // Como o espaço é ilimitado, a parte colorida é sempre curta (um quinto da trilha), com folga visual.
            Box(Modifier.fillMaxWidth().height(6.dp).clip(Pill).background(cs.surfaceVariant)) {
                if (totalBytes > 0) {
                    Box(
                        Modifier.fillMaxWidth(0.2f).fillMaxHeight().clip(Pill)
                            .background(Brush.horizontalGradient(listOf(Color(0xFF4D8DFF), Color(0xFF3CD6D6)))),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                listOf(tr("Fotos", "Photos"), tr("Vídeos", "Videos"), tr("Arquivos", "Files")).forEachIndexed { i, label ->
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text(nf.format(stats[i].first), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        Spacer(Modifier.width(4.dp))
                        Text(label, fontSize = 12.sp, color = cs.onSurfaceVariant, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        // ---------- preferências ----------
        SettingsLabel(tr("Preferências do App", "App preferences"))
        SettingsCard {
            MenuItem(Ic.Palette, tr("Aparência", "Appearance"), tr("Modo escuro, fontes", "Dark mode, fonts"), fullDivider = true) { page = MenuPage.Accent }
            MenuItem(Ic.Sync, tr("Backup e sincronização", "Backup and sync"), tr("Envio automático de pastas", "Automatic folder upload"), fullDivider = true) { page = MenuPage.Sync }
            MenuItem(Ic.Download, tr("Transferências", "Transfers"), tr("Downloads e envios", "Downloads and uploads"), fullDivider = true) { page = MenuPage.Transfers }
            MenuItem(Ic.Lock, tr("Segurança", "Security"), if (app.prefs.lockEnabled) tr("Bloqueio ativo", "Lock enabled") else tr("Bloqueio com digital ou padrão", "Fingerprint or pattern lock"), fullDivider = true) { page = MenuPage.Security }
            MenuItem(Ic.Science, tr("Experimental", "Experimental"), tr("Acelerar download e upload", "Speed up downloads and uploads"), divider = false) { page = MenuPage.Experimental }
        }

        SettingsLabel(tr("Mais", "More"))
        SettingsCard {
            if (!ignoring) {
                MenuItem(Ic.Bolt, tr("Bateria em segundo plano", "Background battery use"), tr("Permitir para os envios continuarem com a tela apagada", "Allow uploads to continue with the screen off"), fullDivider = true) {
                    runCatching {
                        ctx.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}")))
                    }
                }
            }
            MenuItem(Ic.Info, tr("Sobre", "About"), fullDivider = true) { page = MenuPage.About }
            MenuItem(Ic.Power, tr("Sair", "Sign out"), tr("Segure para sair da conta", "Hold to sign out"), danger = true, divider = false, onLong = { confirmLogout = true }) {
                Toast.makeText(ctx, tr("Segure para sair da conta", "Hold to sign out"), Toast.LENGTH_SHORT).show()
            }
        }
    }
    }
    if (confirmLogout) {
        GlassAlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text(tr("Sair da conta?", "Sign out?")) },
            text = { Text("Seus arquivos continuam nas Mensagens salvas do Telegram. Ao entrar de novo, tudo reaparece.") },
            confirmButton = { TextButton(onClick = { confirmLogout = false; scope.launch { runCatching { app.td.logout() } } }) { Text(tr("Sair", "Sign out")) } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text(tr("Cancelar", "Cancel")) } },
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
private fun SubPage(page: MenuPage, app: VaultApp, accent: Int, onAccent: (Int) -> Unit, onBack: () -> Unit) {
    val vault = app.vault
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val title = when (page) {
        MenuPage.Transfers -> tr("Transferências", "Transfers")
        MenuPage.Storage -> tr("Dados e armazenamento", "Data and storage")
        MenuPage.Sync -> tr("Sincronização", "Sync")
        MenuPage.Accent -> tr("Aparência", "Appearance")
        MenuPage.Security -> tr("Segurança", "Security")
        MenuPage.Experimental -> tr("Experimental", "Experimental")
        MenuPage.About -> tr("Sobre", "About")
    }
    // O espaço da barra de baixo fica FORA do cartão (aqui), então o cartão acompanha o conteúdo e não sobra vazio dentro dele.
    Column(Modifier.fillMaxSize().background(cs.background).statusBarsPadding().padding(horizontal = 16.dp).padding(bottom = if (page == MenuPage.Transfers) 0.dp else 104.dp)) {
        SettingsHeader(title, onBack)
        // Cada tela monta seus próprios cartões; Transferências e Sincronização ocupam a altura toda.
        val cardMod = if (page == MenuPage.Transfers) Modifier.fillMaxSize()
        else if (page == MenuPage.Sync) Modifier.fillMaxWidth().weight(1f)
        else Modifier.fillMaxWidth().weight(1f, fill = false)
        Column(cardMod) {
        when (page) {
            MenuPage.Transfers -> TransfersPage(vault, side = 0.dp)
            MenuPage.Storage -> StoragePage(app)
            MenuPage.Sync -> SyncPage(app)
            MenuPage.Accent -> AccentPage(app.prefs)
            MenuPage.Security -> SecurityPage(app)
            MenuPage.Experimental -> ExperimentalPage(app.prefs)
            MenuPage.About -> Column(Modifier.verticalScroll(rememberScrollState())) {
                SettingsLabel(tr("Aplicativo", "App"))
                SettingsCard { Column(Modifier.padding(16.dp)) {
                Text("Heaven Cloud 1.1 estável", fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Seus arquivos ficam nas Mensagens salvas da sua conta do Telegram. As pastas são virtuais: ficam guardadas na legenda de cada arquivo (ex.: /Filmes). " +
                        "Se você mexer nas Mensagens salvas pelo Telegram, use Atualizar lista aqui.",
                    color = cs.onSurfaceVariant,
                )
                } }
            }
        }
        }
    }
}

// ======================================================================
// Experimental
// ======================================================================

@Composable
private fun ExperimentalPage(prefs: Prefs) {
    var speedDl by remember { mutableStateOf(prefs.speedDownload) }
    var speedUl by remember { mutableStateOf(prefs.speedUpload) }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        SettingsLabel(tr("Velocidade", "Speed"))
        SettingsCard {
            SettingsSwitchRow(tr("Acelerar download", "Speed up downloads"), tr("Se causar lentidão, desative.", "Turn off if things slow down."), speedDl) {
                speedDl = it; prefs.speedDownload = it
            }
            SettingsDivider()
            SettingsSwitchRow(tr("Acelerar upload", "Speed up uploads"), tr("Se causar lentidão, desative.", "Turn off if things slow down."), speedUl) {
                speedUl = it; prefs.speedUpload = it
            }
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
        return Intent.createChooser(base, tr("Carregar de…", "Load from…"))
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
            Text(tr("Miniatura da pasta", "Folder thumbnail"), fontSize = 20.sp)
            Text(
                "Toque na foto ou vídeo que vai aparecer no ícone de “${folder.substringAfterLast('/')}”.",
                fontSize = 13.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
            )
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to "Desta pasta (${inFolder.size})", true to "Todo o cofre (${everything.size})").forEach { (whole, label) ->
                    val on = wholeVault == whole
                    Text(
                        label, fontSize = 14.sp, color = if (on) cs.onPrimaryContainer else cs.onSurface,
                        modifier = Modifier.clip(Pill).background(if (on) cs.primaryContainer else cs.surfaceContainer)
                            .clickable { wholeVault = whole }.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
            OutlinedTextField(
                q, { q = it }, singleLine = true, label = { Text(tr("Pesquisar por nome, pasta ou etiqueta", "Search by name, folder or tag")) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
            if (media.isEmpty()) {
                Text(
                    if (q.isNotBlank()) "Nada encontrado." else if (wholeVault) "O cofre ainda não tem fotos nem vídeos." else "Esta pasta ainda não tem fotos nem vídeos. Toque em “Todo o cofre” para escolher qualquer imagem.",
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
                if (hasCover) TextButton(onClick = { onPick(null) }) { Text(tr("Remover miniatura", "Remove thumbnail")) }
                TextButton(onClick = onDismiss) { Text(tr("Cancelar", "Cancel")) }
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
    "armazenamento interno",
)

/** Álbum criado pela pessoa (ou antigo, sem marca e sem nome de pasta do Android). */
private fun isUserAlbum(title: String, items: List<VaultItem>, created: Set<String>): Boolean {
    fun norm(n: String) = n.trim().replace(Regex("\\s+"), " ").lowercase()
    val name = norm(title)
    return created.any { norm(it) == name } || items.any { it.manualAlbum } || (name !in DEVICE_DIRS && items.any { !it.backupOrigin })
}

/** Mesma normalização do nome de álbum usada por Vault.setOrigin. */
private fun albumKey(n: String): String = n.replace(Regex("[\\r\\n]+"), " ").trim().take(80)

private class HubData(
    val origins: List<HubGroup>,
    val shortcuts: List<HubGroup> = emptyList(),
) {
    val byId: Map<String, HubGroup> by lazy { (origins + shortcuts).associateBy { it.id } }
}

private fun buildHub(all: List<VaultItem>): HubData {
    val pool = all.filter { it.showInGallery && it.folder.isEmpty() }
    // Álbuns = pastas do aparelho de onde os arquivos foram enviados (Câmera, WhatsApp, Capturas…).
    val origins = pool.filter { it.origin.isNotEmpty() }.groupBy { it.origin }
        .map { (k, v) -> HubGroup("origin:$k", k, v) }.sortedByDescending { it.items.size }
    // Tipos de mídia: olham o cofre todo (inclusive pastas e arquivos), não só a tela inicial da Galeria.
    val shortcuts = listOf(
        HubGroup("sc:video", tr("Vídeos", "Videos"), all.filter { it.isVideo }),
        HubGroup("sc:gif", "GIFs", all.filter { it.mime == "image/gif" }),
        HubGroup("sc:pdf", "PDFs", all.filter { it.mime == "application/pdf" || it.name.endsWith(".pdf", true) }),
        HubGroup("sc:doc", tr("Documentos", "Documents"), all.filter { isDocument(it) }),
        HubGroup("sc:fav", tr("Favoritos", "Favorites"), all.filter { it.fav }),
        HubGroup("sc:photo", tr("Fotos", "Photos"), all.filter { it.isImage && it.mime != "image/gif" }),
    )
    // Tipos de mídia: o tipo do último envio vem primeiro (data da mensagem mais recente de cada tipo).
    val byLastUpload = shortcuts.sortedByDescending { g -> g.items.maxOfOrNull { it.sentAt } ?: 0 }
    return HubData(origins, byLastUpload)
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

private fun fmtCount(n: Int): String = String.format(java.util.Locale("pt", "BR"), "%,d", n)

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
    val dupes by produceState(emptyList<List<VaultItem>>(), all) {
        value = withContext(Dispatchers.Default) {
            all.filter { it.name.isNotBlank() }
                .groupBy { it.name.trim().lowercase() }
                .values.filter { it.size > 1 }
                .map { g -> g.sortedWith(compareBy({ it.date }, { it.msgId })) }
                .sortedByDescending { it.size }
        }
    }
    val dupExtra = dupes.sumOf { it.size - 1 }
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
    // "Álbuns": os criados pela pessoa (marcados no Telegram, voltam ao reinstalar). Envio/backup não cria álbum.
    // Itens antigos, sem marca, continuam aparecendo, menos os com nome de pasta padrão do Android.
    val userAlbums = remember(data, prefs.createdAlbums) {
        data.origins.filter { isUserAlbum(it.title, it.items, prefs.createdAlbums) }.sortedBy { it.title.lowercase() }
    }
    val searching = query.isNotBlank() || groupId != null
    // O resultado é sempre amarrado à aba (groupId) e à busca atuais: o produceState mantém o valor antigo enquanto
    // recalcula, e era isso que mostrava por um instante as imagens da aba/lista anterior ao tocar em Vídeos, GIFs etc.
    val resKey = groupId to query.trim()
    // Abrir uma aba sem texto de busca é instantâneo (só ordena a lista do grupo), sem esperar a thread de fundo.
    val quick: List<VaultItem>? = if (query.isBlank() && group != null) remember(group) { group.items.sortedByDescending { it.date } } else null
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
    val resultsOrNull: List<VaultItem>? = quick ?: computed?.takeIf { it.first == resKey }?.second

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
            title = { Text(tr("Criar álbum", "Create album")) },
            text = { OutlinedTextField(nome, { nome = it }, singleLine = true, label = { Text(tr("Nome do álbum", "Album name")) }) },
            confirmButton = { TextButton(enabled = nome.isNotBlank(), onClick = { pickingFor = albumKey(nome); addingAlbum = false }) { Text(tr("Escolher fotos", "Pick photos")) } },
            dismissButton = { TextButton(onClick = { addingAlbum = false }) { Text(tr("Cancelar", "Cancel")) } },
        )
    }
    pickingFor?.let { nome ->
        val media = remember(all) { all.filter { it.showInGallery && it.folder.isEmpty() }.sortedByDescending { it.date } }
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
            title = { Text(tr("Renomear álbum", "Rename album"), fontSize = 18.sp) },
            text = { OutlinedTextField(nome, { nome = it }, singleLine = true, label = { Text(tr("Novo nome", "New name")) }) },
            confirmButton = {
                TextButton(enabled = nome.isNotBlank() && nome.trim() != g.title, onClick = { prefs.createdAlbums = prefs.createdAlbums - g.title + albumKey(nome); vault.setOrigin(g.items, nome); albumRename = null; selAlbums = emptySet() }) { Text(tr("Renomear", "Rename")) }
            },
            dismissButton = { TextButton(onClick = { albumRename = null }) { Text(tr("Cancelar", "Cancel")) } },
        )
    }
    albumMove?.let { g ->
        var novo by remember(g.id) { mutableStateOf("") }
        GlassAlertDialog(
            onDismissRequest = { albumMove = null },
            title = { Text("Mover tudo de \"${g.title}\" para…", maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 18.sp) },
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
                    OutlinedTextField(novo, { novo = it }, singleLine = true, label = { Text(tr("Ou um álbum novo", "Or a new album")) })
                }
            },
            confirmButton = {
                TextButton(enabled = novo.isNotBlank() && novo.trim() != g.title, onClick = { prefs.createdAlbums = prefs.createdAlbums - userAlbums.filter { it.id in albumMoveIds }.map { it.title }.toSet() + albumKey(novo); vault.setOrigin(g.items, novo); albumMove = null; selAlbums = emptySet() }) { Text(tr("Mover para novo", "Move to new")) }
            },
            dismissButton = { TextButton(onClick = { albumMove = null }) { Text(tr("Cancelar", "Cancel")) } },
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
                ) { Icon(Ic.Back, tr("Voltar", "Back"), tint = cs.onSurface) }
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
                            if (query.isEmpty()) Text(tr("Buscar em fotos e arquivos", "Search photos and files"), color = cs.onSurfaceVariant, fontSize = 18.sp)
                            inner()
                        }
                    },
                )
                if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Ic.Close, "Limpar", tint = cs.onSurfaceVariant) }
            }
            PullToRefreshBox(
                isRefreshing = refreshingS, onRefresh = { pulledS = true; onRefresh() }, state = pullS, modifier = Modifier.fillMaxSize(),
            ) {
            Column(Modifier.fillMaxSize()) {
            if (!searching) {
                LazyColumn(Modifier.fillMaxSize().nestedScroll(chromeConn).vaultHazeSource(hz), contentPadding = PaddingValues(bottom = 130.dp)) {
                    if (!albumsAll) {
                        item { HubTitle(tr("Gerenciar", "Manage")) }
                        item {
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(start = 16.dp, end = 16.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ManageCard(Ic.Lock, tr("Cofre", "Vault"), tr("Protegido", "Protected"), 0, Modifier.weight(1f)) {
                                    val act = ctx.findActivity()
                                    if (act == null || !canAuthenticate(ctx)) android.widget.Toast.makeText(ctx, "Defina um bloqueio de tela no aparelho para usar o Cofre", android.widget.Toast.LENGTH_LONG).show()
                                    else authenticate(act, tr("Abrir Cofre", "Open Vault")) { ok -> if (ok) cofreOpen = true }
                                }
                                ManageCard(Ic.Star, tr("Favoritos", "Favorites"), tr("Da Galeria", "From Gallery"), all.count { it.fav }, Modifier.weight(1f)) { groupId = "sc:fav" }
                            }
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ManageCard(Ic.Delete, tr("Lixeira", "Trash"), tr("Itens excluídos", "Deleted items"), trashed.size, Modifier.weight(1f)) { trashOpen = true }
                                ManageCard(Ic.File, tr("Duplicados", "Duplicates"), tr("Liberar espaço", "Free up space"), dupExtra, Modifier.weight(1f)) { dupOpen = true }
                            }
                        }
                    }
                    // ---------- Álbuns: pastas do aparelho com fotos/vídeos sem backup (e as que já têm, com a nuvem) ----------
                    val localList = la.albums?.sortedByDescending { it.key in prefs.pinnedFolders }
                    item {
                        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(tr("Pastas deste dispositivo", "Folders on this device"), fontSize = 22.sp)
                                Text(tr("Pastas do aparelho · sem backup", "Device folders · not backed up"), fontSize = 14.sp, color = cs.onSurfaceVariant)
                            }
                            if (albumsAll) Text(tr("Voltar", "Back"), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = cs.onSurfaceVariant, modifier = Modifier.clip(Pill).clickable { albumsAll = false }.padding(8.dp))
                            else if ((localList?.size ?: 0) > 4) Text(tr("Ver todos", "See all"), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = cs.onSurfaceVariant, modifier = Modifier.clip(Pill).clickable { albumsAll = true }.padding(8.dp))
                        }
                    }
                    when {
                        !la.permOk -> item {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(20.dp)).background(cs.surfaceContainer).padding(16.dp)) {
                                Text(tr("Para listar as pastas do aparelho e ver o que ainda não tem backup, o Heaven Cloud precisa ler sua galeria.", "To list the device folders and see what isn't backed up yet, Heaven Cloud needs to read your gallery."), fontSize = 14.sp, color = cs.onSurfaceVariant)
                                Spacer(Modifier.height(12.dp))
                                Button(modifier = Modifier.fillMaxWidth().height(44.dp), onClick = la.requestPerm) { Text(tr("Permitir acesso", "Allow access")) }
                            }
                        }
                        localList == null -> item {
                            Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(tr("Lendo as pastas do aparelho…", "Reading device folders…"), color = cs.onSurfaceVariant)
                            }
                        }
                        localList.isEmpty() -> item {
                            Text(tr("Todas as pastas do aparelho já têm backup.", "All device folders are backed up."), color = cs.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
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
                                Text(tr("Álbuns", "Albums"), fontSize = 22.sp, modifier = Modifier.weight(1f))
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
                    if (!albumsAll) {
                        item { HubTitle(tr("Tipos de mídia", "Media types")) }
                        item {
                            LazyRow(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(data.shortcuts.filter { it.items.isNotEmpty() && it.id != "sc:fav" }, key = { it.id }) { g ->
                                    KindChip(
                                        when (g.id) { "sc:video" -> Ic.Play; "sc:pdf", "sc:doc" -> Ic.File; "sc:fav" -> Ic.Star; else -> Ic.Image },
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
                            Icon(Ic.Close, tr("Remover filtro", "Remove filter"), tint = cs.onSurface, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(if (results.size == 1) "1 item" else "${results.size} itens", color = cs.onSurfaceVariant, fontSize = 14.sp)
                }
                if (results.isEmpty() && resultsOrNull != null) {
                    Text(tr("Nada encontrado.", "Nothing found."), color = cs.onSurfaceVariant, modifier = Modifier.padding(32.dp))
                } else {
                    val mediaRes = remember(results) { results.filter { it.isMedia } }
                    val fileRes = remember(results) { results.filter { !it.isMedia } }
                    val datedBase = remember(mediaRes) {
                        val out = ArrayList<GRow>(mediaRes.size + 32)
                        var last = Int.MIN_VALUE
                        for (m in mediaRes) {
                            val d = dayKey(m.date)
                            if (d != last) { out.add(GHeader(fmtDay(m.date), d, out.size)); last = d }
                            out.add(GCell(m))
                        }
                        out
                    }
                    val dated = remember(datedBase, prefs.galleryMosaic, rcols, groupId) { if (prefs.galleryMosaic && groupId != "sc:doc") toMosaic(datedBase, rcols) else datedBase }
                    val posOf = remember(mediaRes) { mediaRes.withIndex().associate { it.value.msgId to it.index } }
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
                                    val dayIds = mediaRes.filter { dayKey(it.date) == r.day }.map { it.msgId }
                                    val daySel = dayIds.isNotEmpty() && rsel.containsAll(dayIds)
                                    DayHeader(
                                        r.label, rSelecting, daySel,
                                        onToggle = { rsel = if (daySel) rsel - dayIds.toSet() else rsel + dayIds },
                                        onMonth = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            rsel = rsel + mediaRes.filter { monthOfDay(dayKey(it.date)) == monthOfDay(r.day) }.map { it.msgId }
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
                            item(span = { GridItemSpan(maxLineSpan) }, key = "files-title") { HubTitle(tr("Arquivos", "Files")) }
                            items(fileRes, key = { "f${it.msgId}" }, span = { GridItemSpan(maxLineSpan) }) { f ->
                                FileRow(Ic.File, cs.onSurfaceVariant, f.name, (if (f.folder.isNotEmpty()) f.folder + "  ·  " else "") + fmtDateTime(f.date), fmtSize(f.size),
                                    onLong = { rsel = if (f.msgId in rsel) rsel - f.msgId else rsel + f.msgId },
                                    selected = f.msgId in rsel, selecting = rSelecting,
                                ) { if (rSelecting) rsel = if (f.msgId in rsel) rsel - f.msgId else rsel + f.msgId else fileSheet = f }
                            }
                        }
                    }
                    // Alça lateral de rolagem rápida, igual à da Galeria; o balão mostra o dia e a posição.
                    GridScrollbar(resGrid, 8.dp, 150.dp, vault) { idx ->
                        val m = (dated.getOrNull(idx) as? GCell)?.item ?: (dated.getOrNull(idx + 1) as? GCell)?.item
                        m?.let { ScrubInfo(fmtDay(it.date), "${(posOf[it.msgId] ?: 0) + 1} de ${mediaRes.size}", it) }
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
                        albumMove = if (chosenAlbums.size == 1) chosenAlbums.first() else HubGroup("multi", "${chosenAlbums.size} álbuns", chosenAlbums.flatMap { it.items })
                    }
                },
                onDelete = null,
                onVault = { vault.setSecret(chosenAlbums.flatMap { it.items }, emptyList(), true); selAlbums = emptySet(); Toast.makeText(ctx, tr("Movendo para o Cofre…", "Moving to Vault…"), Toast.LENGTH_SHORT).show() },
                onRename = { if (chosenAlbums.size == 1) albumRename = chosenAlbums.first() else Toast.makeText(ctx, "Selecione apenas 1 álbum para renomear", Toast.LENGTH_SHORT).show() },
                unit = "álbum", units = "álbuns",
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
                onVault = { vault.setSecret(rItems, emptyList(), true); rsel = emptySet(); Toast.makeText(ctx, tr("Movendo para o Cofre…", "Moving to Vault…"), Toast.LENGTH_SHORT).show() },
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
        MoveDialog("Mover ${rItems.size} item(ns) para", allFolderPaths(all), onDismiss = { rMoving = false }) { dest ->
            rMoving = false
            val l = rItems
            rsel = emptySet()
            moveMany(scope, ctx, vault, l, dest)
        }
    }
    if (rDeleting) {
        ConfirmDeleteDialog(
            if (rItems.size == 1) "1 item" else "${rItems.size} itens",
            onConfirm = { rDeleting = false; val l = rItems; rsel = emptySet(); deleteMany(scope, ctx, vault, l) },
            onDismiss = { rDeleting = false },
        )
    }
    viewer?.let { (l, i) -> CompositionLocalProvider(LocalCanTag provides data.origins.any { it.id == groupId }) { MediaViewer(l, i, vault) { viewer = null } } }
    fileSheet?.let { ItemSheet(it, vault) { fileSheet = null } }
    la.opened?.let { LocalAlbumScreen(it, la, prefs) }
    if (trashOpen) TrashScreen(vault, hz, prefs) { trashOpen = false }
    if (dupOpen) DuplicatesScreen(vault, dupes) { dupOpen = false }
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
            IconButton(onClick = onClose) { Icon(Ic.Back, tr("Voltar", "Back"), tint = cs.onSurface) }
            Column(Modifier.weight(1f)) {
                Text(tr("Arquivos duplicados", "Duplicate files"), fontSize = 20.sp)
                if (dupes.isNotEmpty()) Text("${dupes.size} ${if (dupes.size == 1) "nome" else "nomes"} · ${dupes.sumOf { it.size - 1 }} cópias", fontSize = 12.sp, color = cs.onSurfaceVariant)
            }
        }
        if (dupes.isEmpty()) {
            Text(tr("Nenhum arquivo com o mesmo nome foi encontrado.", "No files with the same name were found."), color = cs.onSurfaceVariant, modifier = Modifier.padding(24.dp))
        } else {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { sel = dupes.flatMap { g -> g.drop(1).map { it.msgId } }.toSet() }) { Text(tr("Todas as cópias", "All copies"), maxLines = 1) }
                FilledTonalButton(onClick = { sel = dupes.map { it.last().msgId }.toSet() }) { Text(tr("Só a mais recente", "Only the newest"), maxLines = 1) }
                TextButton(onClick = { sel = emptySet() }, enabled = sel.isNotEmpty()) { Text(tr("Limpar", "Clear"), maxLines = 1) }
            }
            Text(
                "O mais antigo de cada nome é o original. Toque numa miniatura para marcar ou desmarcar.",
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
                                        else Icon(Ic.File, null, tint = cs.onSurfaceVariant, modifier = Modifier.align(Alignment.Center).size(40.dp))
                                        if (on) Box(Modifier.fillMaxSize().background(cs.error.copy(alpha = 0.28f)))
                                        Box(
                                            Modifier.padding(6.dp).size(22.dp).clip(CircleShape).align(Alignment.TopEnd)
                                                .background(if (on) cs.error else Color.Black.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.Center,
                                        ) { if (on) Icon(Ic.Check, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                                    }
                                    Text(if (idx == 0) "Original" else "Cópia $idx", fontSize = 12.sp, color = if (idx == 0) cs.primary else cs.onSurface, modifier = Modifier.padding(top = 4.dp))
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
                            Toast.makeText(ctx, "${victims.size} ${if (victims.size == 1) "cópia movida" else "cópias movidas"} para a Lixeira", Toast.LENGTH_LONG).show()
                        } catch (e: Throwable) {
                            Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show()
                        } finally { busy = false }
                    }
                },
            ) { Text(if (chosen.isEmpty()) tr("Marque o que excluir", "Select what to delete") else "Mover ${chosen.size} para a Lixeira") }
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
            IconButton(onClick = onClose) { Icon(Ic.Back, tr("Voltar", "Back"), tint = cs.onSurface) }
            Text(tr("Lixeira", "Trash"), fontSize = 22.sp, modifier = Modifier.weight(1f))
            ViewMenu(view)
            if (list.isNotEmpty()) {
                TextButton(onClick = { vault.restoreFromTrash(list); Toast.makeText(ctx, tr("Tudo restaurado", "Everything restored"), Toast.LENGTH_SHORT).show() }) { Text(tr("Restaurar tudo", "Restore all")) }
                TextButton(onClick = { emptying = true }) { Text(tr("Esvaziar", "Empty"), color = cs.error) }
            }
        }
        if (list.isEmpty()) {
            Text(tr("A Lixeira está vazia.", "The Trash is empty."), color = cs.onSurfaceVariant, modifier = Modifier.padding(32.dp))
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
        ConfirmDeleteDialog("${tItems.size} itens da Lixeira", permanent = true, onConfirm = {
            delSel = false
            val l = tItems
            tsel = emptySet()
            scope.launch { try { vault.deleteForever(l) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show() } }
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
            text = { Text(tr("Restaurar volta o arquivo para o lugar de antes.", "Restore puts the file back where it was.")) },
            confirmButton = { TextButton(onClick = { pick = null; vault.restoreFromTrash(listOf(x)) }) { Text(tr("Restaurar", "Restore")) } },
            dismissButton = { TextButton(onClick = { pick = null; delOne = x }) { Text(tr("Excluir de vez", "Delete permanently"), color = cs.error) } },
        )
    }
    delOne?.let { x ->
        ConfirmDeleteDialog("\"${x.name}\"", permanent = true, onConfirm = {
            delOne = null
            scope.launch { try { vault.deleteForever(listOf(x)) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show() } }
        }, onDismiss = { delOne = null })
    }
    if (emptying) {
        ConfirmDeleteDialog("${list.size} itens da Lixeira", permanent = true, onConfirm = {
            emptying = false
            val l = list
            scope.launch { try { vault.deleteForever(l) } catch (e: Throwable) { Toast.makeText(ctx, e.message ?: tr("Erro ao excluir", "Error deleting"), Toast.LENGTH_LONG).show() } }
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
    ) { Icon(Ic.Add, tr("Criar álbum", "Create album"), tint = cs.onSurfaceVariant, modifier = Modifier.size(24.dp)) }
}

/** Escolha das fotos/vídeos do álbum novo (um álbum só existe no Telegram se tiver itens). */
@Composable
private fun AlbumPicker(name: String, media: List<VaultItem>, vault: Vault, onClose: () -> Unit, onDone: (List<VaultItem>) -> Unit) {
    val cs = MaterialTheme.colorScheme
    var sel by remember { mutableStateOf(setOf<Long>()) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(cs.background).statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Ic.Close, tr("Cancelar", "Cancel"), tint = cs.onSurface) }
                Text(name, fontSize = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                TextButton(enabled = sel.isNotEmpty(), onClick = { onDone(media.filter { it.msgId in sel }) }) { Text(tr("Criar (${sel.size})", "Create (${sel.size})")) }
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
                            Text("Backup", fontSize = 18.sp, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                            Switch(checked = al.key in prefs.autoBackup, onCheckedChange = null)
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
                scrubAt.getOrNull(idx)?.let { (m, n) -> ScrubInfo(fmtDay(m.added.toInt()), "$n de ${al.items.size}", null) }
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
                    SelAction(Ic.Share, tr("Compartilhar", "Share")) {
                        val u = ArrayList(picked().map { it.uri })
                        if (u.isNotEmpty()) runCatching { sendUris(ctx, u, "*/*") }
                    },
                    SelAction(Ic.DeleteO, tr("Lixeira", "Trash"), danger = true) {
                        val u = picked().map { it.uri }
                        if (u.isEmpty()) Unit
                        else if (android.os.Build.VERSION.SDK_INT < 30) Toast.makeText(ctx, "Disponível a partir do Android 11", Toast.LENGTH_SHORT).show()
                        else runCatching {
                            val sender = android.provider.MediaStore.createTrashRequest(ctx.contentResolver, u, true).intentSender
                            trashLauncher.launch(androidx.activity.result.IntentSenderRequest.Builder(sender).build())
                        }.onFailure { Toast.makeText(ctx, it.message ?: "Não foi possível excluir", Toast.LENGTH_LONG).show() }
                    },
                    if (al.backed.isNotEmpty()) SelAction(Ic.Cloud, tr("Liberar", "Free up")) { la.askFree(al) } else null,
                    SelAction(Ic.EditO, tr("Renomear", "Rename")) { la.askRename(al) },
                    SelAction(Ic.DeleteO, tr("Excluir pasta", "Delete folder"), danger = true) { la.askDelete(al) },
                ),
                onUpload = {
                    if (chosenPending.isNotEmpty()) { la.uploadMedia(al, chosenPending); sel = emptySet(); selMode = false }
                    else Toast.makeText(ctx, tr("Escolha ao menos um arquivo sem backup.", "Pick at least one file without backup."), Toast.LENGTH_SHORT).show()
                },
            )
            Column(Modifier.align(Alignment.TopCenter).zIndex(10f)) {
                Row(
                    Modifier.fillMaxWidth().height(64.dp).background(cs.background).pointerInput(Unit) { detectTapGestures { } }.padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { leave() }) { Icon(Ic.Back, tr("Voltar", "Back"), tint = cs.onSurface) }
                    Column(Modifier.weight(1f)) {
                        Text(al.name, fontSize = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            if (al.done) tr("Backup feito · ${fmtCount(al.total)} itens", "Backed up · ${fmtCount(al.total)} items")
                            else tr("${fmtCount(al.pending.size)} sem backup · ${fmtCount(al.total)} itens", "${fmtCount(al.pending.size)} not backed up · ${fmtCount(al.total)} items"),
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
        LocalGif(m.uri, m.name, Modifier.fillMaxSize().then(if (selected) Modifier.padding(10.dp).clip(RoundedCornerShape(10.dp)) else Modifier))
        if (m.isVideo) Icon(Ic.Play, null, tint = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(6.dp).size(20.dp))
        if (backed) {
            Box(Modifier.align(Alignment.BottomEnd).padding(5.dp).size(20.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                Icon(Ic.Cloud, tr("Backup feito", "Backed up"), tint = Color.White, modifier = Modifier.size(13.dp))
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
                        IconButton(onClick = onClose) { Icon(Ic.Back, tr("Voltar", "Back"), tint = Color.White) }
                    }
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(fmtLongDay(shownMs), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(fmtTime(shownMs), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, maxLines = 1)
                    }
                    Box(capsule.align(Alignment.CenterEnd), contentAlignment = Alignment.Center) {
                        IconButton(enabled = cur != null, onClick = { showInfo = true }) { Icon(Ic.Info, tr("Informações", "Details"), tint = Color.White) }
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
                                    LocalGif(m.uri, m.name, Modifier.fillMaxSize())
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
                            ViewerAct(if (isBacked) Ic.Cloud else Ic.Upload, tr("Enviar", "Upload"), cur != null, if (isBacked) accentColor else Color.White) {
                                if (!isBacked) cur?.let { onUpload(it); Toast.makeText(ctx, tr("Enviando… acompanhe em Transferências", "Uploading… follow it in Transfers"), Toast.LENGTH_SHORT).show() }
                            },
                            ViewerAct(Ic.Share, tr("Compartilhar", "Share"), cur != null) { cur?.let { shareOrOpenLocal(ctx, it, true) } },
                            ViewerAct(Ic.OpenNew, tr("Abrir em outro app", "Open in another app"), cur != null) { cur?.let { shareOrOpenLocal(ctx, it, false) } },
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
            InfoChip(if (backedUp) tr("Já está no cofre", "Already in the vault") else tr("Ainda sem backup", "Not backed up yet"))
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
        subtitle = if (al.done || active) null else tr("${fmtCount(al.pending.size)} sem backup", "${fmtCount(al.pending.size)} not backed up"),
        badge = if (active || (al.done && !off)) Ic.CloudDone else Ic.CloudOff,
        badgeDesc = if (al.done && !off) tr("Backup feito", "Backed up") else if (active) tr("Backup ativo", "Backup on") else if (off) tr("Backup desligado", "Backup off") else tr("Sem backup", "Not backed up"),
        onLong = { menu = true }, onClick = onClick,
    ) {
        val b = thumb
        if (b != null) androidx.compose.foundation.Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Ic.Folder, null, tint = cs.onSurfaceVariant, modifier = Modifier.align(Alignment.Center).size(32.dp))
        al.cover?.let { LocalGif(it, null, Modifier.fillMaxSize()) }
    }
    if (pinned) Box(
        Modifier.align(Alignment.TopStart).padding(8.dp).size(26.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center,
    ) { Icon(Ic.Pin, tr("Fixada", "Pinned"), tint = Color.White, modifier = Modifier.size(16.dp)) }
    GlassMenu(menu, { menu = false }, minWidth = 0.dp, centered = true) {
        Row(
            Modifier.clickable { menu = false; prefs.pinnedFolders = if (pinned) prefs.pinnedFolders - al.key else prefs.pinnedFolders + al.key }
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Ic.Pin, null, tint = cs.onSurface, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (pinned) tr("Desafixar", "Unpin") else tr("Fixar", "Pin"), fontSize = 14.sp, maxLines = 1)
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

