package app.vault7th

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import app.vault7th.glass.GlassStyle
import app.vault7th.glass.glassTint
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

private class DialogSpec(
    val dismiss: () -> Unit, val title: (@Composable () -> Unit)?, val text: (@Composable () -> Unit)?,
    val confirm: @Composable () -> Unit, val cancel: (@Composable () -> Unit)?,
    val compact: Boolean = false,
)

private class DialogEntry { var spec by mutableStateOf<DialogSpec?>(null) }

private object DialogStack {
    var hosts = 0
    val entries = mutableStateListOf<DialogEntry>()
}

private val DialogShape = RoundedCornerShape(32.dp)

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

/**
 * AlertDialog em liquid glass. Na janela principal é desenhado pelo MainShell (só assim o vidro enxerga o fundo).
 * Por cima de outra janela (visualizador, folha de opções, login) usa o diálogo do sistema, translúcido e arredondado.
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
) {
    val view = LocalView.current
    val ctx = LocalContext.current
    val inHost = remember {
        DialogStack.hosts > 0 && view.hasWindowFocus() && ctx.activity()?.window?.decorView === view.rootView
    }
    if (!inHost) {
        AlertDialog(
            onDismissRequest = onDismissRequest, confirmButton = confirmButton, dismissButton = dismissButton,
            title = title, text = text, shape = DialogShape,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
        )
        return
    }
    val entry = remember { DialogEntry() }
    SideEffect {
        entry.spec = DialogSpec(onDismissRequest, title, text, confirmButton, dismissButton, compact)
        if (entry !in DialogStack.entries) DialogStack.entries.add(entry)
    }
    DisposableEffect(Unit) { onDispose { DialogStack.entries.remove(entry) } }
}

@Composable
fun GlassDialogHost(backdrop: Backdrop, style: GlassStyle) {
    DisposableEffect(Unit) { DialogStack.hosts++; onDispose { DialogStack.hosts-- } }
    val entry = DialogStack.entries.lastOrNull() ?: return
    val spec = entry.spec ?: return
    key(entry) {
        BackHandler { entry.spec?.dismiss?.invoke() }
        val cs = MaterialTheme.colorScheme
        val tint = glassTint(style, cs.background.luminance() < 0.5f).let { it.copy(alpha = (it.alpha + 0.25f).coerceAtMost(0.92f)) }
        val glassMod = if (LocalLite.current) Modifier.clip(DialogShape).background(cs.surfaceContainerHigh)
        else Modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { DialogShape },
            effects = { vibrancy(); blur(style.blur.toPx() * 3f); lens(20.dp.toPx(), 32.dp.toPx()) },
            onDrawSurface = { drawRect(tint) },
        )
        BoxWithConstraints(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f))
                .pointerInput(Unit) { detectTapGestures { entry.spec?.dismiss?.invoke() } }.systemBarsPadding().imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier.fillMaxWidth(if (spec.compact) 0.76f else 0.84f).widthIn(max = if (spec.compact) 340.dp else 420.dp).heightIn(max = maxHeight * 0.85f).then(glassMod).clip(DialogShape)
                    .pointerInput(Unit) { detectTapGestures { } }.padding(if (spec.compact) 16.dp else 22.dp),
            ) {
                CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
                    spec.title?.let {
                        ProvideTextStyle(if (spec.compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall, it)
                        Spacer(Modifier.height(if (spec.compact) 10.dp else 14.dp))
                    }
                    spec.text?.let {
                        Box(Modifier.weight(1f, fill = false)) {
                            CompositionLocalProvider(LocalContentColor provides cs.onSurfaceVariant) {
                                ProvideTextStyle(MaterialTheme.typography.bodyMedium, it)
                            }
                        }
                        Spacer(Modifier.height(if (spec.compact) 6.dp else 16.dp))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                        spec.cancel?.invoke()
                        spec.confirm()
                    }
                }
            }
        }
    }
}
