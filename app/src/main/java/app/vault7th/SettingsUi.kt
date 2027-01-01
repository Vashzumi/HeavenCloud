package app.vault7th

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Peças comuns das telas de configurações: cabeçalho, seções, cartões, linhas, chave e seletor.

/** Folga no fim do conteúdo rolável das subtelas (espaço da barra de vidro). */
val LocalPagePad = androidx.compose.runtime.compositionLocalOf { 0.dp }

/** Título da subtela de configurações; null fora delas. */
val LocalPageTitle = androidx.compose.runtime.compositionLocalOf<String?> { null }

/** Título grande que rola junto com o conteúdo; o botão de voltar fica flutuando por cima. */
@Composable
fun PageHeader() {
    val title = LocalPageTitle.current ?: return
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(top = 62.dp, bottom = 4.dp)) {
        Text(title, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

private val SettingsShape = RoundedCornerShape(24.dp)

@Composable
private fun settingsOutline() = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)

@Composable
fun SettingsHeader(title: String, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(cs.surfaceContainer)
                .border(1.dp, settingsOutline(), CircleShape).clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
        Spacer(Modifier.width(14.dp))
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, maxLines = 2)
    }
}

@Composable
fun SettingsLabel(text: String) {
    Text(
        text, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, top = 18.dp, bottom = 8.dp),
    )
}

/** Cartão arredondado com borda fina; as linhas vão dentro, separadas por [SettingsDivider]. */
@Composable
fun SettingsCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(SettingsShape).background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, settingsOutline(), SettingsShape),
        content = content,
    )
}

@Composable
fun SettingsDivider() {
    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
}

/** Chave das configurações em liquid glass (ver [LiquidSwitch]). */
@Composable
fun SettingsSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, enabled: Boolean = true) =
    app.vault7th.glass.LiquidSwitch(checked, onCheckedChange, enabled)

/** Botão "i": mostra ou esconde a explicação de uma opção. */
@Composable
fun InfoDot(open: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val color = if (open) cs.primary else cs.onSurfaceVariant
    Box(
        modifier.size(36.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = tr(R.string.show_description), onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(18.dp).border(1.5.dp, color, CircleShape), contentAlignment = Alignment.Center) {
            Text("i", fontSize = 11.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

/** Linha com título e chave; a explicação fica escondida no "i". Tocar no resto da linha alterna. */
@Composable
fun SettingsSwitchRow(title: String, sub: String? = null, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    val cs = MaterialTheme.colorScheme
    var info by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontSize = 17.sp, modifier = Modifier.weight(1f, fill = false).alpha(if (enabled) 1f else 0.5f))
                if (sub != null) InfoDot(info, Modifier.padding(start = 2.dp)) { info = !info }
            }
            AnimatedVisibility(info && sub != null) {
                Text(sub.orEmpty(), fontSize = 13.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        SettingsSwitch(checked, null, enabled)
    }
}

/** Linha que abre uma escolha: título à esquerda, valor atual em destaque e seta à direita. */
@Composable
fun SettingsValueRow(title: String, value: String, sub: String? = null, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontSize = 17.sp)
            if (sub != null) Text(sub, fontSize = 13.sp, color = cs.onSurfaceVariant)
        }
        Text(value, fontSize = 16.sp, color = cs.primary, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End, modifier = Modifier.widthIn(max = 180.dp))
        Spacer(Modifier.width(6.dp))
        Icon(Ic.ChevronRight, null, tint = cs.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
    }
}

/** Seletor segmentado (ex.: Branco / Escuro / Automático). */
@Composable
fun <T> SettingsSegmented(options: List<Pair<T, String>>, selected: T, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val outer = RoundedCornerShape(18.dp)
    Row(modifier.fillMaxWidth().clip(outer).border(1.dp, settingsOutline(), outer).padding(5.dp)) {
        options.forEach { (value, label) ->
            val sel = value == selected
            Box(
                Modifier.weight(1f).heightIn(min = 44.dp).clip(RoundedCornerShape(14.dp))
                    .background(if (sel) cs.surfaceContainerHigh else Color.Transparent)
                    .clickable(role = Role.RadioButton) { onSelect(value) }
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (sel) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.75f),
                )
            }
        }
    }
}
