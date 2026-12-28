package app.vault7th.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import app.vault7th.LocalLite
import app.vault7th.Pill
import app.vault7th.liteEdge
import app.vault7th.liteSurface
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/**
 * [custom] = desenha o ícone por conta própria (ex.: avatar do usuário) em vez do [icon].
 */
class BarTab(val icon: ImageVector, val label: String, val custom: (@Composable (Color) -> Unit)? = null)

private val LocalTabScale = staticCompositionLocalOf { { 1f } }

/**
 * Barra inferior "liquid glass": o fundo é refratado/desfocado de verdade (shader AGSL, Android 13+),
 * e a seleção é uma lente de vidro que dá para arrastar entre as abas.
 * Baseado em Kyant0/AndroidLiquidGlass (Apache-2.0).
 */
@Composable
fun LiquidBottomBar(
    selectedTab: () -> Int,
    onTabSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabs: List<BarTab>,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassStyle(),
    /** Toque na aba que já está selecionada (ex.: Galeria -> voltar ao topo). */
    onTabReselected: (Int) -> Unit = {},
) {
    if (LocalLite.current) {
        LiteBottomBar(selectedTab, onTabSelected, onTabReselected, tabs, modifier)
        return
    }
    val cs = MaterialTheme.colorScheme
    val dark = cs.background.luminance() < 0.5f
    val containerColor = glassTint(style, dark)
    val labelColor = cs.onSurface.copy(alpha = 0.72f)
    val tabsCount = tabs.size
    val tabsBackdrop = rememberLayerBackdrop()
    val getTab by rememberUpdatedState(selectedTab)
    val onSelect by rememberUpdatedState(onTabSelected)
    val onReselect by rememberUpdatedState(onTabReselected)
    val pressedScale = 1.3f * style.lensZoom

    BoxWithConstraints(modifier, contentAlignment = Alignment.CenterStart) {
        val density = LocalDensity.current
        val tabWidth = with(density) { (constraints.maxWidth.toFloat() - 8f.dp.toPx()) / tabsCount }

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / constraints.maxWidth).fastCoerceIn(-1f, 1f)
                with(density) { 4f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction)) }
            }
        }

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val animationScope = rememberCoroutineScope()
        var currentIndex by remember { mutableIntStateOf(getTab()) }
        val dragDist = remember { floatArrayOf(0f) }
        val dragging = remember { booleanArrayOf(false) }
        val haptic = LocalHapticFeedback.current
        val tapSlop = with(density) { 10f.dp.toPx() }
        val drag = remember(animationScope, tabsCount, pressedScale) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = getTab().toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = pressedScale,
                onDragStarted = { dragDist[0] = 0f; dragging[0] = true },
                onDragStopped = {
                    dragging[0] = false
                    val target = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    // Só um toque (sem arrastar) na aba já selecionada = "reselecionar".
                    if (dragDist[0] < tapSlop && target == currentIndex) onReselect(target)
                    currentIndex = target
                    animateToValue(target.toFloat())
                    animationScope.launch { offsetAnimation.animateTo(0f, spring(1f, 300f, 0.5f)) }
                },
                onDrag = { _, dragAmount ->
                    dragDist[0] += abs(dragAmount.x) + abs(dragAmount.y)
                    updateValue(
                        (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).toFloat())
                    )
                    animationScope.launch { offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x) }
                },
            )
        }
        // Mudança vinda de fora (clique na aba, tela trocada…) -> anima a lente até lá.
        LaunchedEffect(Unit) {
            snapshotFlow { getTab() }.collectLatest { currentIndex = it }
        }
        LaunchedEffect(drag) {
            snapshotFlow { currentIndex }.drop(1).collectLatest { index ->
                drag.animateToValue(index.toFloat())
                onSelect(index)
            }
        }
        // Barra reapareceu (restaurada depois de minimizada): começa sem velocidade herdada.
        LaunchedEffect(drag) { drag.settle() }
        // Vibração leve toda vez que a lente, arrastada pelo dedo, passa para cima de outra aba.
        LaunchedEffect(drag) {
            var last = drag.value.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
            snapshotFlow { drag.value.fastRoundToInt().fastCoerceIn(0, tabsCount - 1) }.collectLatest { idx ->
                if (idx != last) {
                    last = idx
                    if (dragging[0]) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
        }

        val interactiveHighlight = remember(animationScope) {
            InteractiveHighlight(
                animationScope = animationScope,
                position = { size, _ ->
                    Offset(
                        if (isLtr) (drag.value + 0.5f) * tabWidth + panelOffset
                        else size.width - (drag.value + 0.5f) * tabWidth + panelOffset,
                        size.height / 2f,
                    )
                },
            )
        }

        // Linha de baixo: abas normais. Linha "escondida": abas brancas e em negrito, vistas só através da lente.
        val tabsContent: @Composable RowScope.() -> Unit = {
            tabs.forEachIndexed { i, t ->
                BarTabItem(t, labelColor, bold = false) { if (i == getTab()) onReselect(i) else currentIndex = i }
            }
        }
        val lensTabsContent: @Composable RowScope.() -> Unit = {
            tabs.forEachIndexed { i, t ->
                BarTabItem(t, Color.White, bold = true) { if (i == getTab()) onReselect(i) else currentIndex = i }
            }
        }

        // 1) A barra de vidro em si (refrata o conteúdo do app que está atrás).
        Row(
            Modifier
                .graphicsLayer { translationX = panelOffset }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Pill },
                    effects = {
                        vibrancy()
                        blur(style.blur.toPx())
                        lens(24f.dp.toPx(), 24f.dp.toPx())
                    },
                    layerBlock = {
                        val progress = drag.pressProgress
                        val scale = lerp(1f, 1f + 16f.dp.toPx() / size.width, progress)
                        scaleX = scale
                        scaleY = scale
                    },
                    onDrawSurface = { drawRect(containerColor) },
                )
                .then(interactiveHighlight.modifier)
                .height(64f.dp)
                .fillMaxWidth()
                .padding(4f.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = { tabsContent() },
        )

        // 2) Cópia invisível das abas pintada com a cor de destaque: só aparece através da lente.
        CompositionLocalProvider(LocalTabScale provides { lerp(1f, 1.2f, drag.pressProgress) }) {
            Row(
                Modifier
                    .clearAndSetSemantics {}
                    .alpha(0f)
                    .layerBackdrop(tabsBackdrop)
                    .graphicsLayer { translationX = panelOffset }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { Pill },
                        effects = {
                            val progress = drag.pressProgress
                            vibrancy()
                            blur(style.blur.toPx())
                            lens(24f.dp.toPx() * progress, 24f.dp.toPx() * progress)
                        },
                        highlight = { Highlight.Default.copy(alpha = drag.pressProgress) },
                        onDrawSurface = { drawRect(containerColor) },
                    )
                    .then(interactiveHighlight.modifier)
                    .height(56f.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 4f.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = { lensTabsContent() },
            )
        }

        // 3) A lente de seleção (arrastável), sempre visível.
        val lensFraction = style.lensSize.coerceIn(0.7f, 1f)
        Box(
            Modifier
                .padding(horizontal = 4f.dp)
                .graphicsLayer {
                    val slack = tabWidth * (1f - lensFraction) / 2f
                    translationX =
                        if (isLtr) drag.value * tabWidth + panelOffset + slack
                        else size.width - (drag.value + 1f) * tabWidth + panelOffset - slack
                }
                .then(interactiveHighlight.gestureModifier)
                .then(drag.modifier)
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
                    shape = { Pill },
                    effects = {
                        // Lente estilo MeeTube, mas suave: o texto das abas continua legível e as franjas de cor ficam discretas.
                        val k = lerp(0.5f, 0.85f, drag.pressProgress)
                        val r = style.lensRefraction.toPx()
                        lens(r * 0.5f * k, r * 0.7f * k, depthEffect = false, chromaticAberration = true)
                    },
                    highlight = { Highlight.Default.copy(alpha = lerp(0.6f, 1f, drag.pressProgress)) },
                    // Sem sombra externa nem interna: elas desenhavam a borda preta em volta da lente ao deslizar.
                    shadow = null,
                    innerShadow = null,
                    layerBlock = {
                        scaleX = drag.scaleX
                        scaleY = drag.scaleY
                        val velocity = drag.velocity / 10f
                        scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawBehind = { drawRect(Color.Red, blendMode = BlendMode.Clear) },
                    onDrawSurface = {
                        val progress = drag.pressProgress
                        drawRect(
                            if (dark) Color.White.copy(0.10f + style.lensFrost) else Color.Black.copy(0.08f + style.lensFrost),
                            alpha = 1f - progress,
                        )
                        drawRect(Color.Black.copy(alpha = 0.03f * progress))
                    },
                )
                .height(56f.dp * lensFraction)
                .width(with(density) { (tabWidth * lensFraction).toDp() })
        )
    }
}

@Composable
private fun RowScope.BarTabItem(tab: BarTab, color: Color, bold: Boolean, onClick: () -> Unit) {
    val scale = LocalTabScale.current
    Column(
        Modifier
            .clip(Pill)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .fillMaxHeight()
            .padding(top = 7.dp) // centraliza ícone + texto na barra (o conteúdo ficava alto)
            .weight(1f)
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
            },
        verticalArrangement = Arrangement.spacedBy(2f.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val custom = tab.custom
        if (custom != null) Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { custom(color) }
        else Icon(tab.icon, tab.label, tint = color, modifier = Modifier.size(24.dp))
        Text(tab.label, fontSize = 11.sp, color = color, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
    }
}

/** Barra sólida (sem desfoque nem lente) para o modo leve / economia de bateria. */
@Composable
private fun LiteBottomBar(
    selectedTab: () -> Int,
    onTabSelected: (Int) -> Unit,
    onTabReselected: (Int) -> Unit,
    tabs: List<BarTab>,
    modifier: Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val sel = selectedTab()
    Row(
        modifier.height(64.dp).clip(Pill).background(liteSurface()).border(1.dp, liteEdge(), Pill).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { i, t ->
            val on = i == sel
            val c = if (on) cs.primary else cs.onSurface.copy(alpha = 0.72f)
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(Pill)
                    .background(if (on) cs.primary.copy(alpha = 0.20f) else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab,
                    ) { if (i == sel) onTabReselected(i) else onTabSelected(i) }
                    .padding(top = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2f.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val custom = t.custom
                if (custom != null) Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { custom(c) }
                else Icon(t.icon, t.label, tint = c, modifier = Modifier.size(24.dp))
                Text(t.label, fontSize = 11.sp, color = c, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
            }
        }
    }
}
