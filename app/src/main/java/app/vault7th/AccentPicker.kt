package app.vault7th

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** [argb] 0 = cor padrão do app. [top]/[bottom] formam o degradê da bolinha. */
private class AccentOption(val label: Int, val argb: Int, val top: Color, val bottom: Color)

private fun option(label: Int, main: Long, from: Long, to: Long) =
    AccentOption(label, Color(main).toArgb(), Color(from), Color(to))

private val ACCENTS = listOf(
    AccentOption(R.string.accent_default, 0, Color(0xFF8B5CF6), Color(0xFFC4A8FF)),
    option(R.string.accent_ember, 0xFFFF3D63, 0xFFFF4545, 0xFFFF2A8A),
    option(R.string.accent_sakura, 0xFFFF4F9E, 0xFFFF2F8E, 0xFFFF74BC),
    option(R.string.accent_sunset, 0xFFFF9420, 0xFFFF7F0A, 0xFFFFAA40),
    option(R.string.accent_honey, 0xFFFFCC2E, 0xFFFFC107, 0xFFFFDB5C),
    option(R.string.accent_jade, 0xFF3DDC8C, 0xFF22D47A, 0xFF6BEBA8),
    option(R.string.accent_ocean, 0xFF3D8BFF, 0xFF2F6BFF, 0xFF55B4FF),
)

private val RAINBOW = listOf(Color.Red, Color.Magenta, Color.Blue, Color.Cyan, Color.Green, Color.Yellow, Color.Red)

@Composable
private fun Swatch(label: String, brush: Brush, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.width(76.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(56.dp).clip(CircleShape).background(brush).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
            if (selected) Icon(Ic.Check, tr(R.string.selected), tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, color = cs.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 1)
    }
}

/** Seletor de cor de destaque: fileira de cores prontas e uma personalizada. */
@Composable
fun AccentPicker(accent: Int, onAccent: (Int) -> Unit) {
    var custom by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 16.dp)) {
        Swatch(tr(R.string.custom), Brush.sweepGradient(RAINBOW), ACCENTS.none { it.argb == accent }) { custom = true }
        ACCENTS.forEach { a ->
            Swatch(tr(a.label), Brush.linearGradient(listOf(a.top, a.bottom)), a.argb == accent) { onAccent(a.argb) }
        }
    }
    if (custom) CustomAccentDialog(if (accent == 0) DefaultAccent.toArgb() else accent, onPick = onAccent) { custom = false }
}

@Composable
private fun CustomAccentDialog(start: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val hsv = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(start, it) } }
    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var sat by remember { mutableFloatStateOf(hsv[1].coerceIn(0.2f, 1f)) }
    var value by remember { mutableFloatStateOf(hsv[2].coerceIn(0.5f, 1f)) }
    val color = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(R.string.custom_color)) },
        text = {
            Column {
                Box(Modifier.size(56.dp).clip(CircleShape).background(Color(color)).align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(12.dp))
                Text(tr(R.string.hue), fontSize = 13.sp)
                Box(Modifier.fillMaxWidth().height(10.dp).clip(Pill).background(Brush.horizontalGradient(RAINBOW.reversed())))
                Slider(hue, { hue = it }, valueRange = 0f..360f)
                Text(tr(R.string.saturation), fontSize = 13.sp)
                Slider(sat, { sat = it }, valueRange = 0.2f..1f)
                Text(tr(R.string.brightness), fontSize = 13.sp)
                Slider(value, { value = it }, valueRange = 0.5f..1f)
            }
        },
        confirmButton = { TextButton(onClick = { onPick(color); onDismiss() }) { Text(tr(R.string.apply)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(R.string.cancel)) } },
    )
}
