package app.vault7th

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import app.vault7th.glass.GlassStyle
import app.vault7th.glass.glassTint
import androidx.compose.ui.graphics.luminance

/** Fundo e parâmetros do vidro da barra de abas, entregues pelo MainShell. */
val LocalSelGlass = compositionLocalOf<Pair<Backdrop, GlassStyle>?> { null }

/** O mesmo liquid glass da barra normal; no modo leve (ou sem fundo disponível) usa o vidro fosco. */
@Composable
private fun Modifier.liquid(hz: HazeState): Modifier {
    val g = LocalSelGlass.current
    if (g == null || LocalLite.current) return glass(hz, Pill)
    val (backdrop, style) = g
    val tint = glassTint(style, MaterialTheme.colorScheme.background.luminance() < 0.5f)
    return drawBackdrop(
        backdrop = backdrop,
        shape = { Pill },
        effects = { vibrancy(); blur(style.blur.toPx()); lens(24f.dp.toPx(), 24f.dp.toPx()) },
        onDrawSurface = { drawRect(tint) },
    )
}

class SelAction(val icon: ImageVector, val label: String, val danger: Boolean = false, val onClick: () -> Unit)

/** A tela com itens selecionados publica aqui a barra; o MainShell desenha embaixo, ao lado do botão de upload. */
object SelSlot {
    var owner: Any? = null
    /** A barra já traz o próprio botão da direita: o MainShell não desenha o dele. */
    var ownFab by mutableStateOf(false)
    var content by mutableStateOf<(@Composable () -> Unit)?>(null)
}

@Composable
fun SelSlotContent() { SelSlot.content?.invoke() }

@Composable
fun SelectionHost(
    hz: HazeState, count: Int, onClose: () -> Unit, onAll: () -> Unit,
    actions: List<SelAction>, extras: List<Pair<String, () -> Unit>> = emptyList(),
    onUpload: (() -> Unit)? = null,
) {
    if (count <= 0) return
    val token = remember { Any() }
    DisposableEffect(Unit) {
        onDispose { if (SelSlot.owner === token) { SelSlot.owner = null; SelSlot.content = null; SelSlot.ownFab = false } }
    }
    SideEffect {
        SelSlot.owner = token
        SelSlot.ownFab = onUpload != null
        SelSlot.content = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Box(Modifier.weight(1f)) { FloatingSelection(hz, count, onClose, onAll, actions, extras) }
                if (onUpload != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(64.dp).liquid(hz).clickable(onClick = onUpload), contentAlignment = Alignment.Center) {
                        Icon(Ic.Upload, tr("Enviar", "Upload"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun FloatingSelection(
    hz: HazeState, count: Int, onClose: () -> Unit, onAll: () -> Unit,
    actions: List<SelAction>, extras: List<Pair<String, () -> Unit>>, pills: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    var menu by remember { mutableStateOf(false) }
    val eat = Modifier.pointerInput(Unit) { detectTapGestures { } }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (pills) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.height(44.dp).liquid(hz).then(eat).padding(end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Ic.Close, tr("Cancelar seleção", "Cancel selection"), tint = cs.onSurface) }
                Box {
                    Text(
                        if (extras.isEmpty()) "$count" else "$count ▾", fontSize = 17.sp,
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(enabled = extras.isNotEmpty()) { menu = true }.padding(horizontal = 8.dp, vertical = 8.dp),
                    )
                    GlassMenu(menu, { menu = false }, preferUp = true) {
                        extras.forEach { (label, run) -> DropdownMenuItem(text = { Text(label, fontSize = 14.sp) }, onClick = { menu = false; run() }) }
                    }
                }
            }
            Row(Modifier.height(44.dp).liquid(hz).clickable(onClick = onAll).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(20.dp)) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.5.dp.toPx()))
                    drawRoundRect(cs.onSurface, style = Stroke(1.8.dp.toPx(), pathEffect = dash), cornerRadius = CornerRadius(3.dp.toPx()))
                    drawRect(cs.onSurface, topLeft = center - androidx.compose.ui.geometry.Offset(4.dp.toPx(), 4.dp.toPx()), size = androidx.compose.ui.geometry.Size(8.dp.toPx(), 8.dp.toPx()), style = Stroke(1.8.dp.toPx()))
                }
                Spacer(Modifier.width(8.dp))
                Text(tr("Selecionar tudo", "Select all"), fontSize = 15.sp, maxLines = 1)
            }
        }
        BoxWithConstraints {
        val cell = maxOf(70.dp, (maxWidth - 12.dp) / actions.size.coerceAtLeast(1))
        val avail = maxWidth - 12.dp
        Row(
            Modifier.fillMaxWidth().height(64.dp).liquid(hz).then(eat).clip(Pill)
                .horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        // Com poucas ações a fileira centraliza na barra (que já desconta o botão de upload); com muitas, rola.
        Row(Modifier.widthIn(min = avail).fillMaxHeight(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            actions.forEach { a ->
                val tint = if (a.danger) cs.error else cs.onSurface
                Column(
                    Modifier.width(cell).fillMaxHeight().clip(RoundedCornerShape(18.dp)).clickable(onClick = a.onClick).padding(horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    Icon(a.icon, null, tint = tint, modifier = Modifier.size(23.dp))
                    Text(a.label, fontSize = 11.sp, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        }
        }
    }
}

/**
 * Fluxo de destino (Copiar/Mover) na aba Arquivos: tudo na barra flutuante de baixo — cancelar, o que está sendo
 * movido/copiado e para onde, e o botão de confirmar ("Colar aqui" / "Mover aqui").
 */
@Composable
fun PasteHost(
    hz: HazeState, active: Boolean, copy: Boolean, count: Int, where: String,
    onCancel: () -> Unit, onConfirm: () -> Unit, unit: String = "item", units: String = "itens",
) {
    if (!active) return
    val token = remember { Any() }
    DisposableEffect(Unit) {
        onDispose { if (SelSlot.owner === token) { SelSlot.owner = null; SelSlot.content = null; SelSlot.ownFab = false } }
    }
    SideEffect {
        SelSlot.owner = token
        SelSlot.ownFab = false
        SelSlot.content = {
            val cs = MaterialTheme.colorScheme
            Row(
                Modifier.fillMaxWidth().height(64.dp).liquid(hz).pointerInput(Unit) { detectTapGestures { } }.padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onCancel, modifier = Modifier.size(44.dp)) { Icon(Ic.Close, tr("Cancelar", "Cancel"), tint = cs.onSurface) }
                Icon(if (copy) Ic.CopyO else Ic.FolderO, null, tint = cs.primary, modifier = Modifier.padding(horizontal = 6.dp).size(24.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Text(if (count == 1) "1 $unit" else "$count $units", fontSize = 15.sp, lineHeight = 18.sp, maxLines = 1)
                    Text(where, fontSize = 12.sp, lineHeight = 14.sp, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextButton(onClick = onConfirm) {
                    Text(if (copy) tr("Colar aqui", "Paste here") else tr("Mover aqui", "Move here"), color = cs.primary, maxLines = 1)
                }
            }
        }
    }
}
