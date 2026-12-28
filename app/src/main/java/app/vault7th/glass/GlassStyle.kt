package app.vault7th.glass

import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Parâmetros do liquid glass. Os padrões são os mesmos valores da tela
 * "Barra de navegação" do Meetube (tamanho 95%, espaçamento 16 dp, transparência 49%,
 * desfoque 5 dp, lente 100% / zoom 100% / refração 16 dp / frost 6%).
 */
@Immutable
data class GlassStyle(
    /** Largura da barra em relação à tela (0.7..1). */
    val size: Float = 0.95f,
    /** Distância das bordas da tela. */
    val edgeSpacing: Dp = 16.dp,
    /** 0 = vidro bem opaco, 1 = totalmente transparente. */
    val transparency: Float = 0.49f,
    /** Desfoque do fundo atrás da barra. */
    val blur: Dp = 5.dp,
    /** Tamanho da lente de seleção (0.7..1). */
    val lensSize: Float = 1f,
    /** Aumento da lente quando você segura/arrasta (1 = padrão). */
    val lensZoom: Float = 1f,
    /** Intensidade da refração da lente. */
    val lensRefraction: Dp = 16.dp,
    /** "Gelo" (desfoque leve) dentro da lente, 0..1. */
    val lensFrost: Float = 0.06f,
)

/** Cor da película de vidro por cima do desfoque. */
fun glassTint(style: GlassStyle, dark: Boolean): Color {
    val base = if (dark) Color(0xFF121212) else Color(0xFFFAFAFA)
    var a = ((1f - style.transparency) * 0.8f).coerceIn(0.04f, 0.9f)
    // Abaixo do Android 13 não há refração (e abaixo do 12 nem desfoque): fica mais opaco para continuar legível.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) a = (a + 0.35f).coerceAtMost(0.88f)
    else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) a = (a + 0.12f).coerceAtMost(0.88f)
    return base.copy(alpha = a)
}
