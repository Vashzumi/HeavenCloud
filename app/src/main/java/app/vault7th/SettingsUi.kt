package app.vault7th

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
        ) { Icon(Ic.Back, tr("Voltar", "Back"), tint = cs.onSurface) }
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

/** Chave no estilo das configurações: trilho cheio e bolinha escura, do mesmo tamanho ligada ou desligada. */
@Composable
fun SettingsSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, enabled: Boolean = true) {
    val cs = MaterialTheme.colorScheme
    val off = cs.onSurfaceVariant.copy(alpha = 0.45f)
    Switch(
        checked = checked, onCheckedChange = onCheckedChange, enabled = enabled,
        thumbContent = { Spacer(Modifier.size(16.dp)) },
        colors = SwitchDefaults.colors(
            checkedThumbColor = cs.surfaceContainer, checkedTrackColor = cs.primary, checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = cs.surfaceContainer, uncheckedTrackColor = off, uncheckedBorderColor = Color.Transparent,
        ),
    )
}

/** Linha com título, explicação e chave. Tocar em qualquer lugar da linha alterna. */
@Composable
fun SettingsSwitchRow(title: String, sub: String? = null, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).alpha(if (enabled) 1f else 0.5f)) {
            Text(title, fontSize = 17.sp)
            if (sub != null) Text(sub, fontSize = 13.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant)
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
