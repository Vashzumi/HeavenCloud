package app.vault7th

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex

/** Tipos de cartão do topo da Galeria, na ordem padrão. */
internal enum class StoryType(val title: Int, val sub: Int) {
    Albums(R.string.albums, R.string.story_albums_sub),
    Places(R.string.places, R.string.story_places_sub),
    Favorites(R.string.favorites, R.string.story_favorites_sub),
    Folders(R.string.story_folders, R.string.story_folders_sub),
}

private fun icon(t: StoryType): ImageVector = when (t) {
    StoryType.Albums -> Ic.Image
    StoryType.Places -> Ic.Place
    StoryType.Favorites -> Ic.Heart
    StoryType.Folders -> Ic.Folder
}

/** Ordem salva; tipos que faltarem (ex.: novos) entram no fim. */
internal fun storyOrder(prefs: Prefs): List<StoryType> {
    val saved = prefs.storyOrder.split(',').mapNotNull { n -> StoryType.values().firstOrNull { it.name == n } }
    return (saved + StoryType.values()).distinct()
}

/** Aparência → Cartões de história: ligar/desligar, escolher os tipos e arrastar para ordenar. */
@Composable
internal fun StoryCardsScreen(prefs: Prefs, onClose: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var order by remember { mutableStateOf(storyOrder(prefs)) }
    var dragging by remember { mutableStateOf<StoryType?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    var rowHeight by remember { mutableIntStateOf(0) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(
            Modifier.fillMaxSize().background(cs.background).statusBarsPadding()
                .verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 16.dp),
        ) {
            SettingsHeader(tr(R.string.story_cards), onClose)
            Spacer(Modifier.height(8.dp))
            ToggleRow(
                tr(R.string.show_story_cards), tr(R.string.cards_at_the_top_of_the), prefs.storyCards, RoundedCornerShape(24.dp),
            ) { prefs.storyCards = it }
            Text(tr(R.string.card_types_order), fontSize = 17.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 8.dp, top = 28.dp, bottom = 12.dp))
            order.forEachIndexed { i, type ->
                key(type) {
                    val top = if (i == 0) 24.dp else 8.dp
                    val bottom = if (i == order.lastIndex) 24.dp else 8.dp
                    val moving = dragging == type
                    ToggleRow(
                        tr(type.title), tr(type.sub), type.name !in prefs.storyOff, RoundedCornerShape(top, top, bottom, bottom),
                        Modifier.padding(bottom = 3.dp).zIndex(if (moving) 1f else 0f)
                            .graphicsLayer { translationY = if (moving) offset else 0f }
                            .onSizeChanged { rowHeight = it.height },
                        leading = {
                            // Puxador: arrastar muda a posição do cartão.
                            Column(
                                Modifier.size(36.dp).pointerInput(type) {
                                    val end = {
                                        dragging = null
                                        offset = 0f
                                        prefs.storyOrder = order.joinToString(",") { it.name }
                                    }
                                    detectDragGestures(
                                        onDragStart = { dragging = type; offset = 0f },
                                        onDragEnd = end, onDragCancel = end,
                                    ) { change, amount ->
                                        change.consume()
                                        offset += amount.y
                                        val from = order.indexOf(type)
                                        val to = from + if (offset > rowHeight / 2) 1 else if (offset < -rowHeight / 2) -1 else 0
                                        if (to != from && to in order.indices) {
                                            order = order.toMutableList().apply { add(to, removeAt(from)) }
                                            offset -= (to - from) * (rowHeight + 3.dp.toPx())
                                        }
                                    }
                                },
                                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                repeat(2) { Box(Modifier.size(16.dp, 2.dp).clip(CircleShape).background(cs.outline)) }
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(icon(type), null, tint = cs.primary, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(14.dp))
                        },
                    ) { on -> prefs.storyOff = if (on) prefs.storyOff - type.name else prefs.storyOff + type.name }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ToggleRow(
    title: String, sub: String, checked: Boolean, shape: RoundedCornerShape, modifier: Modifier = Modifier,
    leading: @Composable RowScope.() -> Unit = {}, onChange: (Boolean) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().clip(shape).background(cs.surfaceContainer)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(sub, fontSize = 14.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        SettingsSwitch(checked, null)
    }
}
