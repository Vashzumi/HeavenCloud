package app.vault7th

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Borda clara nas pontas, como um vidro. */
private val rim = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.30f)))

/** Espaço do topo e dos botões no visualizador: vale para a foto em repouso; com zoom ela passa por trás deles. */
val LocalViewerPad = compositionLocalOf { PaddingValues(0.dp) }

/** Conteúdo atrás do card de informações; sem ele (lista de arquivos) o card abre numa folha comum. */
val LocalInfoBackdrop = compositionLocalOf<Backdrop?> { null }

/** Liquid glass sobre foto/vídeo: desfoque, lente nas bordas e película escura. No modo leve fica sólido. */
@Composable
private fun Modifier.liquid(backdrop: Backdrop?, shape: RoundedCornerShape, tint: Brush, solid: Color, blurDp: Float = 10f): Modifier =
    if (backdrop == null || LocalLite.current) clip(shape).background(solid).border(1.dp, rim, shape)
    else drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = { vibrancy(); blur(blurDp.dp.toPx()); lens(16.dp.toPx(), 24.dp.toPx()) },
        onDrawSurface = { drawRect(tint) },
    ).border(1.dp, rim, shape)

/** Liquid glass escuro (o mesmo da barra de vídeo) para botões e cápsulas sobre foto/vídeo; [backdrop] = o conteúdo atrás. */
@Composable
fun Modifier.videoGlass(backdrop: Backdrop?, shape: RoundedCornerShape): Modifier =
    liquid(backdrop, shape, SolidColor(Color.Black.copy(alpha = 0.30f)), Color(0xE6101010))

/** Conteúdo atrás dos botões do player (vídeo), para o vidro das ações do rodapé. */
val LocalGlassBackdrop = compositionLocalOf<Backdrop?> { null }

/** Cápsula fina da barra de vídeo. */
@Composable
fun VideoBarCapsule(backdrop: Backdrop?, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(46.dp)
            .liquid(backdrop, CircleShape, SolidColor(Color.Black.copy(alpha = 0.30f)), Color(0xE6101010)).padding(horizontal = 6.dp),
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
    val backdrop = LocalInfoBackdrop.current
    val cs = MaterialTheme.colorScheme
    val dark = cs.background.luminance() < 0.5f

    @Composable
    fun card(modifier: Modifier, onDrag: Modifier) {
        Column(
            modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp).padding(bottom = 8.dp)
                .liquid(
                    backdrop, shape,
                    // Em cima deixa as cores da foto passarem; embaixo escurece um pouco para o texto ficar legível.
                    Brush.verticalGradient(
                        0f to (if (dark) Color(0xFF1E1E1E).copy(alpha = 0.28f) else Color.White.copy(alpha = 0.45f)),
                        0.5f to (if (dark) Color(0xFF161616).copy(alpha = 0.82f) else Color.White.copy(alpha = 0.82f)),
                        1f to (if (dark) Color(0xFF161616).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.90f)),
                    ),
                    if (dark) Color(0xFF161616) else cs.surfaceContainer, blurDp = 30f,
                )
                .pointerInput(Unit) { detectTapGestures { } },
        ) {
            Box(onDrag.fillMaxWidth().height(24.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.width(36.dp).height(5.dp).clip(CircleShape).background(cs.onSurfaceVariant.copy(alpha = 0.6f)))
            }
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(Modifier.padding(horizontal = 4.dp).padding(bottom = 6.dp)) {
                    Text(
                        SimpleDateFormat(tr(R.string.date_weekday_full), Locale.getDefault()).format(Date(dateMs)),
                        color = cs.onSurface, fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold,
                    )
                    Text(fmtTime(dateMs), color = cs.onSurfaceVariant, fontSize = 15.sp)
                }
                content()
            }
        }
    }

    if (backdrop == null) {
        ModalBottomSheet(
            onDismissRequest = onDismiss, containerColor = Color.Transparent, dragHandle = null, tonalElevation = 0.dp,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) { card(Modifier, Modifier) }
        return
    }
    // Dentro do visualizador: o card fica na mesma janela da foto, para o vidro enxergar o que está atrás.
    BackHandler(onBack = onDismiss)
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    var drag by remember { mutableFloatStateOf(0f) }
    BoxWithConstraints(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onDismiss() } }) {
        AnimatedVisibility(shown, Modifier.align(Alignment.BottomCenter), enter = slideInVertically { it }) {
            card(
                Modifier.heightIn(max = maxHeight * 0.85f).graphicsLayer { translationY = drag },
                Modifier.pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = { if (drag > 80.dp.toPx()) onDismiss() else drag = 0f },
                        onDragCancel = { drag = 0f },
                    ) { change, amount -> change.consume(); drag = (drag + amount).coerceAtLeast(0f) }
                },
            )
        }
    }
}

@Composable
fun InfoCard(content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(if (cs.background.luminance() < 0.5f) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.06f)).padding(16.dp),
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
    mime.substringAfter('/', "").ifBlank { name.substringAfterLast('.', "") }.removePrefix("x-").uppercase().ifBlank { tr(R.string.file) }
