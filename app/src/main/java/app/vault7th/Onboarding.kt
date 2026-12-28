package app.vault7th

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private class OnbPage(val icon: ImageVector, val kicker: String, val title: String, val text: String)

/**
 * Apresentação de 3 telas, com o botão tr("Continuar", "Continue"), mostrada só no primeiro acesso e antes do login.
 * Na última tela o botão leva direto para a tela de login.
 */
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        OnbPage(
            Ic.Cloud, tr("1 de 3", "1 of 3"), tr("Sua nuvem no Telegram", "Your cloud on Telegram"),
            tr("Fotos, vídeos e arquivos ficam guardados nas suas Mensagens Salvas. O espaço não tem limite e você não paga nada por isso.", "Photos, videos and files are kept in your Saved Messages. There is no storage limit and you pay nothing for it."),
        ),
        OnbPage(
            Ic.Lock, tr("2 de 3", "2 of 3"), tr("Nada fica com a gente", "We keep nothing"),
            tr("O Heaven Cloud não tem armazenamento nem servidor próprio. Tudo continua nos servidores do Telegram, dentro da sua conta.", "Heaven Cloud has no storage or server of its own. Everything stays on Telegram's servers, inside your account."),
        ),
        OnbPage(
            Ic.Phone, tr("3 de 3", "3 of 3"), tr("Hora de entrar", "Time to sign in"),
            tr("Faça login com o número do seu Telegram e a senha da verificação em duas etapas, se você tiver uma.", "Sign in with your Telegram number and your two-step verification password, if you have one."),
        ),
    )
    val cs = MaterialTheme.colorScheme
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == pages.lastIndex

    Column(Modifier.fillMaxSize().background(cs.background).systemBarsPadding()) {
        HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { i ->
            val p = pages[i]
            Column(
                Modifier.fillMaxSize().padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center,
            ) {
                // Ícone dentro de um bloco arredondado na cor de destaque.
                Box(
                    Modifier.size(112.dp).clip(RoundedCornerShape(32.dp)).background(cs.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) { Icon(p.icon, null, tint = cs.onPrimaryContainer, modifier = Modifier.size(56.dp)) }
                Spacer(Modifier.height(36.dp))
                Text(p.kicker, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = cs.primary)
                Spacer(Modifier.height(8.dp))
                Text(p.title, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, color = cs.onBackground, textAlign = TextAlign.Start)
                Spacer(Modifier.height(14.dp))
                Text(p.text, fontSize = 17.sp, lineHeight = 25.sp, color = cs.onSurfaceVariant, textAlign = TextAlign.Start)
            }
        }

        // Indicador de página
        Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            repeat(pages.size) { i ->
                val on = i == pager.currentPage
                val c by animateColorAsState(if (on) cs.primary else cs.onBackground.copy(alpha = 0.25f), label = "dot")
                Box(Modifier.padding(horizontal = 4.dp).size(width = if (on) 24.dp else 8.dp, height = 8.dp).clip(CircleShape).background(c))
            }
        }

        // Continuar (largura total)
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp).height(56.dp)
                .clip(RoundedCornerShape(28.dp)).background(cs.primary)
                .clickable { if (last) onFinish() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
            contentAlignment = Alignment.Center,
        ) {
            Text(tr("Continuar", "Continue"), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = cs.onPrimary)
        }
    }
}
