package app.vault7th.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.vault7th.LocalLite
import app.vault7th.Pill
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight

/**
 * Chave "liquid glass": a bolinha é uma cápsula branca que, ao mudar de estado, vira uma lente
 * de vidro maior que o trilho, desliza e volta a ficar branca. No modo leve só desliza.
 * Com [onChange] nulo, quem trata o toque é a linha em volta.
 */
@Composable
fun LiquidSwitch(checked: Boolean, onChange: ((Boolean) -> Unit)?, enabled: Boolean = true) {
    val cs = MaterialTheme.colorScheme
    val dark = cs.background.luminance() < 0.5f
    val lite = LocalLite.current
    val scope = rememberCoroutineScope()
    val drag = remember(scope) {
        DampedDragAnimation(
            animationScope = scope,
            initialValue = if (checked) 1f else 0f,
            valueRange = 0f..1f,
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 1.5f,
            onDragStarted = {},
            onDragStopped = {},
            onDrag = { _, _ -> },
        )
    }
    LaunchedEffect(checked) {
        val target = if (checked) 1f else 0f
        if (drag.targetValue != target) drag.animateToValue(target)
    }
    val trackBackdrop = rememberLayerBackdrop()
    val on = cs.primary
    val off = cs.onSurfaceVariant.copy(alpha = 0.35f)

    Box(
        Modifier
            .then(if (onChange != null) Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange) else Modifier)
            .alpha(if (enabled) 1f else 0.5f)
            .size(56.dp, 32.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .then(if (lite) Modifier else Modifier.layerBackdrop(trackBackdrop))
                .size(56.dp, 28.dp)
                .clip(Pill)
                .drawBehind { drawRect(lerp(off, on, drag.value.coerceIn(0f, 1f))) },
        )
        val thumb = Modifier.offset(x = 3.dp).graphicsLayer { translationX = drag.value * 16.dp.toPx() }
        if (lite) {
            Box(thumb.size(34.dp, 22.dp).clip(Pill).background(Color.White))
        } else {
            Box(
                thumb
                    .drawBackdrop(
                        backdrop = trackBackdrop,
                        shape = { Pill },
                        effects = {
                            val p = drag.pressProgress
                            blur(4.dp.toPx() * (1f - p))
                            lens(8.dp.toPx() * p, 12.dp.toPx() * p, chromaticAberration = true)
                        },
                        highlight = { Highlight.Default.copy(alpha = drag.pressProgress) },
                        shadow = null,
                        innerShadow = null,
                        layerBlock = {
                            scaleX = drag.scaleX
                            scaleY = drag.scaleY
                        },
                        onDrawSurface = {
                            val p = drag.pressProgress.coerceIn(0f, 1f)
                            drawRect(Color.White.copy(alpha = 1f - p * 0.92f))
                            // Contorno do vidro: aparece também no tema claro.
                            drawRoundRect(
                                (if (dark) Color.White else Color.Black).copy(alpha = 0.35f * p),
                                cornerRadius = CornerRadius(size.height / 2f),
                                style = Stroke(1.dp.toPx()),
                            )
                        },
                    )
                    .size(34.dp, 22.dp),
            )
        }
    }
}
