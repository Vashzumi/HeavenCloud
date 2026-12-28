package app.vault7th

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

/**
 * "Modo leve": sem liquid glass / desfoque. As superfícies viram cores sólidas (pretas no tema escuro).
 * No automático desliga só com a economia de bateria do Android (e em Android < 12, sem desfoque em tempo real).
 */
val LocalLite = staticCompositionLocalOf { false }

/** Pouca RAM ou Android sem suporte a desfoque em tempo real. */
fun isWeakDevice(ctx: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val am = ctx.getSystemService(ActivityManager::class.java) ?: return false
    // Só aparelhos realmente limitados (RAM baixa declarada pelo sistema). Antes, memoryClass <= 128 também ligava o modo leve.
    return am.isLowRamDevice
}

/** Maior lado (px) usado ao ampliar uma foto no visualizador. Menor em aparelho fraco para não estourar a memória. */
fun viewerMaxPx(ctx: Context, lite: Boolean): Int = if (lite || isWeakDevice(ctx)) 1600 else 2560

/**
 * Estado do modo leve. [mode]: 0 = automático, 1 = sempre ligado, 2 = sempre desligado.
 * Acompanha a economia de bateria em tempo real (sem precisar reabrir o app).
 */
@Composable
fun rememberLiteMode(mode: Int): State<Boolean> {
    val ctx = LocalContext.current
    val pm = remember { ctx.getSystemService(PowerManager::class.java) }
    val saver = remember { mutableStateOf(runCatching { pm?.isPowerSaveMode == true }.getOrDefault(false)) }
    // Automático: Liquid Glass só some com a economia de bateria (ou em Android < 12, que não tem o desfoque em tempo real).
    val noBlur = remember { Build.VERSION.SDK_INT < Build.VERSION_CODES.S }
    DisposableEffect(ctx) {
        val r = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                saver.value = runCatching { pm?.isPowerSaveMode == true }.getOrDefault(false)
            }
        }
        runCatching {
            ctx.registerReceiver(r, IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED))
        }
        saver.value = runCatching { pm?.isPowerSaveMode == true }.getOrDefault(false)
        onDispose { runCatching { ctx.unregisterReceiver(r) } }
    }
    return remember(mode) {
        object : State<Boolean> {
            override val value: Boolean
                get() = when (mode) { 1 -> true; 2 -> false; else -> saver.value || noBlur }
        }
    }
}

/** Só grava o conteúdo para o desfoque quando o modo leve está desligado. */
@Composable
fun Modifier.vaultHazeSource(hz: HazeState): Modifier = if (LocalLite.current) this else this.hazeSource(hz)

/** Cor sólida das barras/botões no modo leve: preta no tema escuro. */
@Composable
fun liteSurface(): Color {
    val cs = MaterialTheme.colorScheme
    return if (cs.background.luminance() < 0.5f) cs.background else cs.surfaceContainerHigh
}

@Composable
fun liteEdge(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.10f)
