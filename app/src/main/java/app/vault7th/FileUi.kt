package app.vault7th

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Cor da faixa e do texto de cada tipo de extensão. */
private fun extColors(ext: String): Pair<Color, Color> {
    val dark = Color(0xFF1B1C1F)
    return when (ext) {
        "APK", "APKS", "XAPK" -> Color(0xFF3DDC84) to dark
        "KT", "KTS" -> Color(0xFF8E4EC6) to Color.White
        "ZIP", "RAR", "7Z", "TAR", "GZ" -> Color(0xFFF59E0B) to dark
        "JSON", "JS" -> Color(0xFFF7D046) to dark
        "PDF" -> Color(0xFFE5484D) to Color.White
        "TXT", "LOG", "MD" -> Color(0xFF64748B) to Color.White
        "TTF", "OTF", "WOFF" -> Color(0xFFE0508F) to Color.White
        "VCF" -> Color(0xFF12A594) to Color.White
        "DOC", "DOCX", "ODT", "RTF" -> Color(0xFF3B82F6) to Color.White
        "XLS", "XLSX", "CSV", "ODS" -> Color(0xFF2F9E55) to Color.White
        "PPT", "PPTX", "ODP" -> Color(0xFFE8663C) to Color.White
        "MP3", "M4A", "WAV", "FLAC", "OGG", "AAC", "OPUS" -> Color(0xFFF08A3C) to dark
        "MP4", "MKV", "WEBM", "MOV", "AVI" -> Color(0xFF4F8DF7) to Color.White
        else -> Color(0xFF8B909C) to Color.White
    }
}

/** Folha com canto dobrado e faixa colorida com a extensão do arquivo. */
@Composable
internal fun FileTypeIcon(name: String, modifier: Modifier = Modifier) {
    val dot = name.lastIndexOf('.')
    val ext = if (dot >= 0) name.substring(dot + 1).uppercase().take(5) else ""
    val measurer = rememberTextMeasurer()
    Canvas(modifier) {
        val s = size.minDimension
        val left = (size.width - s) / 2f
        val top = (size.height - s) / 2f
        val x0 = left + s * 0.16f
        val x1 = left + s * 0.84f
        val y0 = top + s * 0.04f
        val y1 = top + s * 0.96f
        val fold = s * 0.22f
        val r = s * 0.08f
        val page = Path().apply {
            moveTo(x0 + r, y0)
            lineTo(x1 - fold, y0)
            lineTo(x1, y0 + fold)
            lineTo(x1, y1 - r)
            quadraticBezierTo(x1, y1, x1 - r, y1)
            lineTo(x0 + r, y1)
            quadraticBezierTo(x0, y1, x0, y1 - r)
            lineTo(x0, y0 + r)
            quadraticBezierTo(x0, y0, x0 + r, y0)
            close()
        }
        drawPath(page, Color(0xFFE8E9ED))
        val corner = Path().apply {
            moveTo(x1 - fold, y0)
            lineTo(x1 - fold, y0 + fold)
            lineTo(x1, y0 + fold)
            close()
        }
        drawPath(corner, Color(0xFFB9BCC6))
        if (ext.isEmpty()) return@Canvas

        val (band, ink) = extColors(ext)
        val bx = left + s * 0.12f
        val bw = s * 0.76f
        val by = top + s * 0.35f
        val bh = s * 0.30f
        drawRoundRect(band, Offset(bx, by), Size(bw, bh), CornerRadius(s * 0.07f))
        fun style(px: Float) = TextStyle(color = ink, fontSize = px.toSp(), fontWeight = FontWeight.Bold)
        var px = bh * 0.72f
        var text = measurer.measure(ext, style(px), maxLines = 1, softWrap = false)
        val maxW = bw * 0.9f
        if (text.size.width > maxW) {
            px *= maxW / text.size.width
            text = measurer.measure(ext, style(px), maxLines = 1, softWrap = false)
        }
        drawText(text, topLeft = Offset(bx + (bw - text.size.width) / 2f, by + (bh - text.size.height) / 2f))
    }
}

/** Renomear: "Nome" mantém a extensão; "Nome completo" permite mudá-la. */
@Composable
internal fun RenameFileDialog(current: String, onDismiss: () -> Unit, onRename: (String) -> Unit) {
    val dot = current.lastIndexOf('.')
    val ext = if (dot > 0) current.substring(dot) else ""
    val base = current.removeSuffix(ext)
    var full by remember(current) { mutableStateOf(false) }
    var value by remember(current) { mutableStateOf(TextFieldValue(base, TextRange(0, base.length))) }
    val focus = remember { FocusRequester() }
    val result = if (full || value.text.isBlank()) value.text else value.text + ext

    fun mode(toFull: Boolean) {
        if (toFull == full) return
        full = toFull
        val t = if (toFull) value.text + ext else value.text.removeSuffix(ext)
        value = TextFieldValue(t, TextRange(0, t.length))
    }

    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        compact = true,
        title = { Text(tr(R.string.rename)) },
        text = {
            Column {
                Text(tr(R.string.enter_the_name), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                BasicTextField(
                    value, { value = it }, singleLine = true,
                    textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).focusRequester(focus),
                )
                Box(Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.primary))
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(false to tr(R.string.name), true to tr(R.string.full_name)).forEach { (f, label) ->
                        Row(Modifier.clickable { mode(f) }, verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = full == f, onClick = { mode(f) }, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(label, fontSize = 14.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = result.isNotBlank() && result != current, onClick = { onRename(result) }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(R.string.cancel)) } },
    )
}
