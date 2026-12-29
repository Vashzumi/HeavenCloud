package app.vault7th

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Borda clara nas pontas, como um vidro. */
private val rim = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.30f)))

/** Cápsula escura da barra de vídeo. */
@Composable
fun VideoBarCapsule(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(60.dp).clip(CircleShape)
            .background(Color(0xE6101010)).border(1.dp, rim, CircleShape).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically, content = content,
    )
}

fun fmtBarClock(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return if (s >= 3600) String.format(Locale.US, "%d:%02d:%02d", s / 3600, s % 3600 / 60, s % 60)
    else String.format(Locale.US, "%d:%02d", s / 60, s % 60)
}

/** Card flutuante que sobe de baixo, com a alça no topo e a data em destaque. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoBottomSheet(dateMs: Long, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(36.dp)
    ModalBottomSheet(
        onDismissRequest = onDismiss, containerColor = Color.Transparent, dragHandle = null, tonalElevation = 0.dp,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        val cs = MaterialTheme.colorScheme
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp).padding(bottom = 8.dp)
                .clip(shape).background(cs.surfaceContainer.copy(alpha = 0.94f)).border(1.dp, rim, shape),
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp).width(36.dp).height(5.dp).clip(CircleShape).background(cs.onSurfaceVariant.copy(alpha = 0.6f)))
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(Modifier.padding(horizontal = 4.dp).padding(bottom = 6.dp)) {
                    Text(
                        SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", Locale("pt", "BR")).format(Date(dateMs)),
                        color = cs.onSurface, fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold,
                    )
                    Text(fmtTime(dateMs), color = cs.onSurfaceVariant, fontSize = 15.sp)
                }
                content()
            }
        }
    }
}

@Composable
fun InfoCard(content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(cs.surfaceContainerHigh).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides cs.onSurface) { content() }
    }
}

@Composable
fun InfoHead(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun InfoLine(text: String) = Text(text, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
fun InfoChip(text: String) = Text(
    text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)).padding(horizontal = 12.dp, vertical = 8.dp),
)

/** "image/jpeg" -> "JPEG"; sem tipo conhecido, usa a extensão. */
fun typeLabel(mime: String, name: String): String =
    mime.substringAfter('/', "").ifBlank { name.substringAfterLast('.', "") }.removePrefix("x-").uppercase().ifBlank { "Arquivo" }
