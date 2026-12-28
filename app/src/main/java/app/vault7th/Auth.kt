package app.vault7th

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun Loading(text: String) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AuthScaffold(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Heaven Cloud", fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text(title, fontSize = 30.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        content()
    }
}

@Composable
private fun StepButton(text: String, busy: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled && !busy, modifier = Modifier.fillMaxWidth().height(52.dp)) {
        if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text(text)
    }
}

@Composable
private fun ErrorText(e: String?) {
    if (e != null) {
        Spacer(Modifier.height(10.dp))
        Text(e, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
    }
}

/** Traduz os erros crus do Telegram (PASSWORD_HASH_INVALID etc.) para algo legível. */
private fun friendly(e: Throwable): String {
    val m = e.message.orEmpty()
    return when {
        "PASSWORD_HASH_INVALID" in m -> tr("Senha incorreta. Confira e tente de novo.", "Wrong password. Please try again.")
        "PHONE_NUMBER_INVALID" in m -> tr("Número inválido. Use o formato +5511999999999.", "Invalid number. Use the format +15551234567.")
        "PHONE_CODE_INVALID" in m -> tr("Código incorreto.", "Wrong code.")
        "PHONE_CODE_EXPIRED" in m -> tr("O código expirou. Volte e peça outro.", "The code expired. Go back and request a new one.")
        "PHONE_NUMBER_FLOOD" in m || "FLOOD" in m -> tr("Muitas tentativas. Aguarde um pouco e tente de novo.", "Too many attempts. Wait a while and try again.")
        "PHONE_NUMBER_BANNED" in m -> tr("Este número foi bloqueado pelo Telegram.", "This number was banned by Telegram.")
        else -> m.ifBlank { tr("Erro inesperado", "Unexpected error") }
    }
}

/** Aviso de privacidade mostrado na tela de login. */
@Composable
private fun SecurityNote() {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(cs.surfaceContainer)
            .border(1.dp, cs.primary.copy(alpha = 0.25f), shape).padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Ic.Lock, null, tint = cs.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr("Seguro e privado", "Safe and private"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        listOf(
            tr("O Heaven Cloud conversa direto com o Telegram. Não existe servidor nosso no meio do caminho.", "Heaven Cloud talks directly to Telegram. There is no server of ours in between."),
            tr("Nós não olhamos suas fotos e arquivos. Tudo fica nas suas Mensagens salvas, na nuvem do Telegram.", "We don't look at your photos or files. Everything stays in your Saved Messages, in Telegram's cloud."),
            tr("Não temos acesso à sua conta e não conseguimos apagar nada. Só você, dentro do app, exclui um arquivo.", "We have no access to your account and can't delete anything. Only you, inside the app, delete a file."),
            tr("A organização com IA é opcional: só envia miniaturas se você mesmo ativar.", "AI organizing is optional: thumbnails are only sent if you turn it on."),
        ).forEach {
            Text("•  $it", fontSize = 13.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(vertical = 2.dp))
        }
    }
}

@Composable
fun CredentialsScreen(td: TdService, onBack: (() -> Unit)? = null, onDone: () -> Unit = {}) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var id by remember { mutableStateOf("") }
    var hash by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    AuthScaffold(
        tr("Conectar ao Telegram", "Connect to Telegram"),
        tr("O Heaven Cloud guarda seus arquivos nas Mensagens salvas da sua conta. Crie seu api_id e api_hash (grátis) em my.telegram.org → API development tools.", "Heaven Cloud keeps your files in your Saved Messages. Create your api_id and api_hash (free) at my.telegram.org → API development tools."),
    ) {
        HowToCard()
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://my.telegram.org/apps"))) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(tr("Abrir my.telegram.org", "Open my.telegram.org")) }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(id, { id = it.filter(Char::isDigit) }, label = { Text("api_id") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(hash, { hash = it.trim() }, label = { Text("api_hash") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        ErrorText(err)
        Spacer(Modifier.height(20.dp))
        StepButton(tr("Continuar", "Continue"), false, id.isNotEmpty() && hash.length >= 16) {
            val n = id.toIntOrNull()
            if (n == null) err = tr("api_id inválido", "Invalid api_id") else scope.launch {
                android.widget.Toast.makeText(ctx, tr("Credenciais salvas. Agora digite seu número.", "Credentials saved. Now enter your number."), android.widget.Toast.LENGTH_LONG).show()
                td.setCredentials(n, hash); onDone()
            }
        }
        if (onBack != null) {
            if (BuildConfig.TG_API_ID != 0) {
                TextButton(onClick = { scope.launch { runCatching { td.resetCredentials() }; onDone() } }, modifier = Modifier.fillMaxWidth()) { Text(tr("Usar as credenciais do app", "Use the app's credentials")) }
            }
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(tr("Voltar", "Back")) }
        }
    }
}

@Composable
fun PhoneScreen(td: TdService, onChangeCredentials: () -> Unit) {
    val scope = rememberCoroutineScope()
    var phone by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    AuthScaffold(tr("Seu número", "Your number"), tr("Digite com o código do país, por exemplo +5511999999999. O código chega no app do Telegram.", "Include the country code, e.g. +15551234567. The code arrives in the Telegram app.")) {
        OutlinedTextField(phone, { phone = it }, label = { Text(tr("Telefone", "Phone")) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        ErrorText(err)
        Spacer(Modifier.height(20.dp))
        StepButton(tr("Enviar código", "Send code"), busy, phone.length >= 8) {
            busy = true; err = null
            scope.launch {
                try { td.sendPhone(phone) } catch (e: Throwable) { err = friendly(e) }
                busy = false
            }
        }
        TextButton(onClick = onChangeCredentials, modifier = Modifier.fillMaxWidth()) { Text(tr("Usar minhas próprias credenciais", "Use my own credentials")) }
        Spacer(Modifier.height(12.dp))
        SecurityNote()
    }
}

@Composable
fun CodeScreen(td: TdService) {
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    AuthScaffold(tr("Código de login", "Login code"), tr("Abra o Telegram em outro dispositivo e digite o código recebido.", "Open Telegram on another device and enter the code you received.")) {
        OutlinedTextField(code, { code = it.filter(Char::isDigit) }, label = { Text(tr("Código", "Code")) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        ErrorText(err)
        Spacer(Modifier.height(20.dp))
        StepButton(tr("Entrar", "Sign in"), busy, code.length >= 4) {
            busy = true; err = null
            scope.launch {
                try { td.sendCode(code) } catch (e: Throwable) { err = friendly(e) }
                busy = false
            }
        }
    }
}

@Composable
fun PasswordScreen(td: TdService, hint: String) {
    val scope = rememberCoroutineScope()
    var pw by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    AuthScaffold(tr("Verificação em duas etapas", "Two-step verification"), if (hint.isNotBlank()) tr("Dica: $hint", "Hint: $hint") else tr("Digite a senha da sua conta Telegram.", "Enter your Telegram account password.")) {
        OutlinedTextField(pw, { pw = it }, label = { Text(tr("Senha", "Password")) }, singleLine = true,
            visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { TextButton(onClick = { show = !show }) { Text(if (show) tr("Ocultar", "Hide") else tr("Mostrar", "Show")) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth())
        ErrorText(err)
        Spacer(Modifier.height(20.dp))
        StepButton(tr("Entrar", "Sign in"), busy, pw.isNotEmpty()) {
            busy = true; err = null
            scope.launch {
                try { td.sendPassword(pw) } catch (e: Throwable) { err = friendly(e) }
                busy = false
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(tr("A senha vai direto para o Telegram. O Heaven Cloud não a guarda nem a envia para outro lugar.", "Your password goes straight to Telegram. Heaven Cloud doesn't store it or send it anywhere else."), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun UnsupportedScreen(what: String, onRetry: () -> Unit) {
    AuthScaffold(tr("Passo não suportado", "Unsupported step"), tr("Esta versão ainda não trata: $what", "This version can't handle yet: $what")) {
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text(tr("Tentar de novo", "Try again")) }
    }
}

/** Português em aparelhos em português; inglês nos demais. */
internal fun tr(pt: String, en: String) = if (java.util.Locale.getDefault().language == "pt") pt else en

/** Passo a passo para leigos: abre e fecha ao tocar. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun HowToCard() {
    var open by remember { mutableStateOf(false) }
    androidx.compose.material3.OutlinedCard(onClick = { open = !open }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(tr("Como usar: criar seu api_id e api_hash", "How to get your api_id and api_hash") + if (open) "  ▲" else "  ▼")
            if (open) listOf(
                tr("1. Toque em “Abrir my.telegram.org” e digite seu número com o código do país (+55...).", "1. Tap “Open my.telegram.org” and enter your number with the country code."),
                tr("2. O código chega no seu app do Telegram. Digite no site.", "2. The code arrives in your Telegram app. Enter it on the site."),
                tr("3. Toque em “API development tools”.", "3. Tap “API development tools”."),
                tr("4. Título: Minha Nuvem. Nome curto: letras e números, sem espaço, de 5 a 32 (ex.: minhanuvem123). Plataforma: Android. URL: deixe vazio.", "4. Title: My Cloud. Short name: letters and numbers, no spaces, 5 to 32 (e.g. mycloud123). Platform: Android. URL: leave empty."),
                tr("5. Crie o aplicativo, copie o api_id e o api_hash, cole aqui e toque em Continuar.", "5. Create the app, copy api_id and api_hash, paste them here and tap Continue."),
                tr("Não compartilhe esses dados com ninguém. Só precisa fazer isso uma vez.", "Don't share these values with anyone. You only do this once."),
            ).forEach { Spacer(Modifier.height(8.dp)); Text(it) }
        }
    }
}
