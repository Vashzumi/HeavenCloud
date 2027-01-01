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
        "PASSWORD_HASH_INVALID" in m -> tr(R.string.wrong_password_please_try_again)
        "PHONE_NUMBER_INVALID" in m -> tr(R.string.invalid_number_use_the_format_15551234567)
        "PHONE_CODE_INVALID" in m -> tr(R.string.wrong_code)
        "PHONE_CODE_EXPIRED" in m -> tr(R.string.the_code_expired_go_back_and)
        "PHONE_NUMBER_FLOOD" in m || "FLOOD" in m -> tr(R.string.too_many_attempts_wait_a_while)
        "PHONE_NUMBER_BANNED" in m -> tr(R.string.this_number_was_banned_by_telegram)
        else -> m.ifBlank { tr(R.string.unexpected_error) }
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
            Text(tr(R.string.safe_and_private), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        listOf(
            tr(R.string.heaven_cloud_talks_directly_to_telegram),
            tr(R.string.we_don_t_look_at_your),
            tr(R.string.we_have_no_access_to_your),
            tr(R.string.ai_organizing_is_optional_thumbnails_are),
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
        tr(R.string.connect_to_telegram),
        tr(R.string.heaven_cloud_keeps_your_files_in),
    ) {
        HowToCard()
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://my.telegram.org/apps"))) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(tr(R.string.open_my_telegram_org)) }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(id, { id = it.filter(Char::isDigit) }, label = { Text("api_id") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(hash, { hash = it.trim() }, label = { Text("api_hash") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        ErrorText(err)
        Spacer(Modifier.height(20.dp))
        StepButton(tr(R.string.continue_label), false, id.isNotEmpty() && hash.length >= 16) {
            val n = id.toIntOrNull()
            if (n == null) err = tr(R.string.invalid_api_id) else scope.launch {
                android.widget.Toast.makeText(ctx, tr(R.string.credentials_saved_now_enter_your_number), android.widget.Toast.LENGTH_LONG).show()
                td.setCredentials(n, hash); onDone()
            }
        }
        if (onBack != null) {
            if (BuildConfig.TG_API_ID != 0) {
                TextButton(onClick = { scope.launch { runCatching { td.resetCredentials() }; onDone() } }, modifier = Modifier.fillMaxWidth()) { Text(tr(R.string.use_the_app_s_credentials)) }
            }
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(tr(R.string.back)) }
        }
    }
}

@Composable
fun PhoneScreen(td: TdService, onChangeCredentials: () -> Unit) {
    val scope = rememberCoroutineScope()
    var phone by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    AuthScaffold(tr(R.string.your_number), tr(R.string.include_the_country_code_e_g)) {
        OutlinedTextField(phone, { phone = it }, label = { Text(tr(R.string.phone)) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        ErrorText(err)
        Spacer(Modifier.height(20.dp))
        StepButton(tr(R.string.send_code), busy, phone.length >= 8) {
            busy = true; err = null
            scope.launch {
                try { td.sendPhone(phone) } catch (e: Throwable) { err = friendly(e) }
                busy = false
            }
        }
        TextButton(onClick = onChangeCredentials, modifier = Modifier.fillMaxWidth()) { Text(tr(R.string.use_my_own_credentials)) }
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
    AuthScaffold(tr(R.string.login_code), tr(R.string.open_telegram_on_another_device_and)) {
        OutlinedTextField(code, { code = it.filter(Char::isDigit) }, label = { Text(tr(R.string.code)) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        ErrorText(err)
        Spacer(Modifier.height(20.dp))
        StepButton(tr(R.string.sign_in), busy, code.length >= 4) {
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
    AuthScaffold(tr(R.string.two_step_verification), if (hint.isNotBlank()) tr(R.string.hint_x, hint) else tr(R.string.enter_your_telegram_account_password)) {
        OutlinedTextField(pw, { pw = it }, label = { Text(tr(R.string.password)) }, singleLine = true,
            visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { TextButton(onClick = { show = !show }) { Text(if (show) tr(R.string.hide) else tr(R.string.show)) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth())
        ErrorText(err)
        Spacer(Modifier.height(20.dp))
        StepButton(tr(R.string.sign_in), busy, pw.isNotEmpty()) {
            busy = true; err = null
            scope.launch {
                try { td.sendPassword(pw) } catch (e: Throwable) { err = friendly(e) }
                busy = false
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(tr(R.string.your_password_goes_straight_to_telegram), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun UnsupportedScreen(what: String, onRetry: () -> Unit) {
    AuthScaffold(tr(R.string.unsupported_step), tr(R.string.this_version_can_t_handle_yet, what)) {
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text(tr(R.string.try_again)) }
    }
}


/** Passo a passo para leigos: abre e fecha ao tocar. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun HowToCard() {
    var open by remember { mutableStateOf(false) }
    androidx.compose.material3.OutlinedCard(onClick = { open = !open }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(tr(R.string.how_to_get_your_api_id) + if (open) "  ▲" else "  ▼")
            if (open) listOf(
                tr(R.string.s_1_tap_open_my_telegram_org),
                tr(R.string.s_2_the_code_arrives_in_your),
                tr(R.string.s_3_tap_api_development_tools),
                tr(R.string.s_4_title_my_cloud_short_name),
                tr(R.string.s_5_create_the_app_copy_api),
                tr(R.string.don_t_share_these_values_with),
            ).forEach { Spacer(Modifier.height(8.dp)); Text(it) }
        }
    }
}
