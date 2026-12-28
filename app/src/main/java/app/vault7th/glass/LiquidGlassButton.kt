package app.vault7th.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.lerp
import app.vault7th.LocalLite
import app.vault7th.Pill
import app.vault7th.liteEdge
import app.vault7th.liteSurface
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

/** Botão em pílula de liquid glass (usado no "Carregar"): estica e brilha sob o dedo. */
@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassStyle(),
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalLite.current) {
        // Modo leve: botão sólido, sem desfoque nem refração.
        Row(
            modifier
                .clip(Pill)
                .background(liteSurface())
                .border(1.dp, liteEdge(), Pill)
                .clickable(role = Role.Button, onClick = onClick)
                .height(56.dp)
                .padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
        return
    }
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) { InteractiveHighlight(animationScope = animationScope) }
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val tint = glassTint(style, dark)

    Row(
        modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { Pill },
                effects = {
                    vibrancy()
                    blur(style.blur.toPx())
                    lens(style.lensRefraction.toPx() * 0.75f, style.lensRefraction.toPx() * 1.5f)
                },
                layerBlock = {
                    val width = size.width
                    val height = size.height
                    val progress = interactiveHighlight.pressProgress
                    val scale = lerp(1f, 1f + 4f.dp.toPx() / size.height, progress)

                    val maxOffset = size.minDimension
                    val initialDerivative = 0.05f
                    val offset = interactiveHighlight.offset
                    translationX = maxOffset * tanh(initialDerivative * offset.x / maxOffset)
                    translationY = maxOffset * tanh(initialDerivative * offset.y / maxOffset)

                    val maxDragScale = 4f.dp.toPx() / size.height
                    val offsetAngle = atan2(offset.y, offset.x)
                    scaleX = scale + maxDragScale * abs(cos(offsetAngle) * offset.x / size.maxDimension) *
                        (width / height).fastCoerceAtMost(1f)
                    scaleY = scale + maxDragScale * abs(sin(offsetAngle) * offset.y / size.maxDimension) *
                        (height / width).fastCoerceAtMost(1f)
                },
                onDrawSurface = { drawRect(tint) },
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .then(interactiveHighlight.modifier)
            .then(interactiveHighlight.gestureModifier)
            .height(56.dp)
            .padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * Botão redondo de liquid glass (a lupa ao lado da barra, como no iOS 26).
 * [active] pinta o vidro com a cor de destaque; [size] é o diâmetro.
 */
@Composable
fun LiquidGlassIconButton(
    onClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassStyle(),
    active: Boolean = false,
    size: androidx.compose.ui.unit.Dp = 64.dp,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    if (LocalLite.current) {
        androidx.compose.foundation.layout.Box(
            modifier
                .size(size)
                .clip(Pill)
                .background(liteSurface())
                .background(if (active) cs.primary.copy(alpha = 0.20f) else androidx.compose.ui.graphics.Color.Transparent)
                .border(1.dp, liteEdge(), Pill)
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) { content() }
        return
    }
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) { InteractiveHighlight(animationScope = animationScope) }
    val dark = cs.background.luminance() < 0.5f
    val tint = glassTint(style, dark)
    val accent = cs.primary

    androidx.compose.foundation.layout.Box(
        modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { Pill },
                effects = {
                    vibrancy()
                    blur(style.blur.toPx())
                    lens(style.lensRefraction.toPx() * 0.75f, style.lensRefraction.toPx() * 1.5f)
                },
                layerBlock = {
                    val progress = interactiveHighlight.pressProgress
                    val scale = lerp(1f, 1f + 6f.dp.toPx() / this.size.height, progress)
                    scaleX = scale
                    scaleY = scale
                },
                onDrawSurface = {
                    drawRect(tint)
                    if (active) drawRect(accent.copy(alpha = 0.22f))
                },
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .then(interactiveHighlight.modifier)
            .then(interactiveHighlight.gestureModifier)
            .size(size),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Painel de liquid glass em pílula (campo de pesquisa fixo no topo): mesmo vidro da barra flutuante. */
@Composable
fun LiquidGlassPanel(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassStyle(),
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalLite.current) {
        Row(
            modifier.clip(Pill).background(liteSurface()).border(1.dp, liteEdge(), Pill),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
        return
    }
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val tint = glassTint(style, dark)
    Row(
        modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { Pill },
            effects = {
                vibrancy()
                blur(style.blur.toPx())
                lens(20f.dp.toPx(), 20f.dp.toPx())
            },
            onDrawSurface = { drawRect(tint) },
        ),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
