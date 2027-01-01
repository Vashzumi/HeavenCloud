package app.vault7th

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.unit.dp
import app.vault7th.glass.GlassStyle
import app.vault7th.glass.glassTint
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

private class MenuState(val token: Any, val minWidth: androidx.compose.ui.unit.Dp, val anchor: Rect, val dismiss: () -> Unit, val centered: Boolean, val preferUp: Boolean, val content: @Composable () -> Unit)

private object MenuSlot { var current by mutableStateOf<MenuState?>(null) }

/** Substitui o DropdownMenu: o menu é desenhado pelo MainShell (mesma janela), para o liquid glass enxergar o fundo. */
@Composable
fun GlassMenu(
    expanded: Boolean, onDismiss: () -> Unit, minWidth: androidx.compose.ui.unit.Dp = 180.dp,
    /** Centraliza o menu no elemento pai (ex.: popup de "Fixar" no meio do card). */
    centered: Boolean = false,
    /** Abre sempre para cima do ponto de ancoragem (barra de seleção lá embaixo). */
    preferUp: Boolean = false,
    content: @Composable () -> Unit,
) {
    var anchor by remember { mutableStateOf<Rect?>(null) }
    val token = remember { Any() }
    Layout({}, Modifier.onGloballyPositioned {
        val p = it.parentLayoutCoordinates
        anchor = if (centered && p != null) Rect(p.positionInWindow(), androidx.compose.ui.geometry.Size(p.size.width.toFloat(), p.size.height.toFloat()))
        else Rect(it.positionInWindow(), androidx.compose.ui.geometry.Size.Zero)
    }) { _, _ -> layout(0, 0) {} }
    DisposableEffect(expanded) {
        onDispose { if (MenuSlot.current?.token === token) MenuSlot.current = null }
    }
    val a = anchor
    if (expanded && a != null) SideEffect { MenuSlot.current = MenuState(token, minWidth, a, onDismiss, centered, preferUp, content) }
}

@Composable
fun GlassMenuHost(backdrop: Backdrop, style: GlassStyle) {
    val menu = MenuSlot.current ?: return
    BackHandler { menu.dismiss() }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val shape = RoundedCornerShape(22.dp)
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // Um pouco mais opaco que a barra, para o texto continuar legível sobre fotos.
    val tint = glassTint(style, dark).let { it.copy(alpha = (it.alpha + 0.15f).coerceAtMost(0.92f)) }
    val glassMod = if (LocalLite.current) {
        Modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh)
    } else Modifier.drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = { vibrancy(); blur(style.blur.toPx() * 2f); lens(16.dp.toPx(), 24.dp.toPx()) },
        onDrawSurface = { drawRect(tint) },
    )
    Layout(
        content = {
            Box(glassMod.clip(shape).pointerInput(Unit) { detectTapGestures { } }) {
                Column(Modifier.width(IntrinsicSize.Max).widthIn(min = menu.minWidth).verticalScroll(rememberScrollState()).padding(vertical = if (menu.minWidth < 180.dp) 0.dp else 6.dp)) {
                    menu.content()
                }
            }
        },
        modifier = Modifier.fillMaxSize()
            .onGloballyPositioned { origin = it.positionInWindow() }
            .pointerInput(menu.token) { detectTapGestures { menu.dismiss() } },
    ) { measurables, c ->
        val margin = 8.dp.roundToPx()
        val p = measurables.first().measure(Constraints(maxWidth = c.maxWidth - 2 * margin, maxHeight = (c.maxHeight * 0.6f).toInt()))
        layout(c.maxWidth, c.maxHeight) {
            val ax = (menu.anchor.left - origin.x).toInt()
            val ay = (menu.anchor.top - origin.y).toInt()
            if (menu.centered) {
                // Centro exato do card, sem deslocamento do ponto de ancoragem.
                val cx = (menu.anchor.center.x - origin.x).toInt()
                val cy = (menu.anchor.center.y - origin.y).toInt()
                p.place((cx - p.width / 2).coerceIn(margin, (c.maxWidth - p.width - margin).coerceAtLeast(margin)), (cy - p.height / 2).coerceIn(margin, (c.maxHeight - p.height - margin).coerceAtLeast(margin)))
                return@layout
            }
            // Botão do lado esquerdo: o menu encosta na borda. Nos demais, continua junto do toque.
            val x = if (ax < c.maxWidth / 4) margin else ax.coerceIn(margin, (c.maxWidth - p.width - margin).coerceAtLeast(margin))
            // Abre para baixo quando há espaço; senão (barra lá embaixo) abre para cima.
            val below = ay + 44.dp.roundToPx()
            val y = if (!menu.preferUp && below + p.height < c.maxHeight - margin) below else (ay - p.height - margin).coerceAtLeast(margin)
            p.place(x, y)
        }
    }
}

private class SheetState(val token: Any, val bottom: Boolean, val dismiss: () -> Unit, val content: @Composable ColumnScope.() -> Unit)

private object SheetSlot { var current by mutableStateOf<SheetState?>(null) }

/** Janela em liquid glass, desenhada pelo MainShell (no lugar de um Dialog, que não enxerga o fundo). */
@Composable
fun GlassSheet(onDismiss: () -> Unit, bottom: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val token = remember { Any() }
    DisposableEffect(Unit) { onDispose { if (SheetSlot.current?.token === token) SheetSlot.current = null } }
    SideEffect { SheetSlot.current = SheetState(token, bottom, onDismiss, content) }
}

@Composable
fun GlassSheetHost(backdrop: Backdrop, style: GlassStyle) {
    val sheet = SheetSlot.current ?: return
    BackHandler { sheet.dismiss() }
    val shape = if (sheet.bottom) RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp) else RoundedCornerShape(32.dp)
    val cs = MaterialTheme.colorScheme
    val tint = glassTint(style, cs.background.luminance() < 0.5f).let { it.copy(alpha = (it.alpha + 0.25f).coerceAtMost(0.92f)) }
    val glassMod = if (LocalLite.current) Modifier.clip(shape).background(cs.surfaceContainerHigh)
    else Modifier.drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = { vibrancy(); blur(style.blur.toPx() * 3f); lens(20.dp.toPx(), 32.dp.toPx()) },
        onDrawSurface = { drawRect(tint) },
    )
    if (sheet.bottom) {
        BottomGlassCard(sheet, glassMod, shape)
        return
    }
    Box(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.35f))
            .pointerInput(sheet.token) { detectTapGestures { sheet.dismiss() } }.systemBarsPadding().imePadding(),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides cs.onSurface) {
        Column(
            Modifier.fillMaxWidth(0.86f).fillMaxHeight(0.66f).then(glassMod).clip(shape)
                .pointerInput(Unit) { detectTapGestures { } }.padding(16.dp),
            content = sheet.content,
        )
        }
    }
}

/** Cartão preso embaixo: sobe ao abrir; fecha tocando fora, no voltar ou puxando a alça para baixo. */
@Composable
private fun BottomGlassCard(sheet: SheetState, glassMod: Modifier, shape: androidx.compose.ui.graphics.Shape) {
    val cs = MaterialTheme.colorScheme
    val slide = remember(sheet.token) { Animatable(1f) }
    var height by remember(sheet.token) { mutableIntStateOf(3000) }
    var pulled by remember(sheet.token) { mutableFloatStateOf(0f) }
    LaunchedEffect(sheet.token) { slide.animateTo(0f, spring(0.85f, 380f)) }
    val dismiss by rememberUpdatedState(sheet.dismiss)
    Box(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.35f))
            .pointerInput(sheet.token) { detectTapGestures { dismiss() } }.statusBarsPadding(),
        contentAlignment = androidx.compose.ui.Alignment.BottomCenter,
    ) {
        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides cs.onSurface) {
            Column(
                Modifier.fillMaxWidth()
                    .onSizeChanged { height = it.height }
                    .offset { IntOffset(0, (slide.value * height + pulled).roundToInt()) }
                    .then(glassMod).clip(shape)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .navigationBarsPadding().imePadding(),
            ) {
                Box(
                    Modifier.fillMaxWidth().height(30.dp).pointerInput(sheet.token) {
                        detectVerticalDragGestures(
                            onDragEnd = { if (pulled > 90.dp.toPx()) dismiss() else pulled = 0f },
                            onDragCancel = { pulled = 0f },
                        ) { _, dy -> pulled = (pulled + dy).coerceAtLeast(0f) }
                    },
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) { Box(Modifier.size(36.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(cs.onSurfaceVariant.copy(alpha = 0.6f))) }
                Column(
                    Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp).padding(bottom = 20.dp),
                    content = sheet.content,
                )
            }
        }
    }
}
