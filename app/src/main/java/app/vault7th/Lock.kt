package app.vault7th

import android.content.Context
import android.content.ContextWrapper
import android.os.SystemClock
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.delay

private const val AUTH = BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL

/** Estado do bloqueio do app. Vive no Application: sobrevive a recriações da tela. */
class AppLock(private val prefs: Prefs) {
    var locked by mutableStateOf(prefs.lockEnabled)
    private var stoppedAt = 0L

    fun onStop() { stoppedAt = SystemClock.elapsedRealtime() }

    fun onStart() {
        if (!prefs.lockEnabled || locked || stoppedAt == 0L) return
        if (SystemClock.elapsedRealtime() - stoppedAt >= prefs.lockDelay * 1000L) locked = true
    }
}

internal fun Context.findActivity(): FragmentActivity? {
    var c: Context? = this
    while (c is ContextWrapper) { if (c is FragmentActivity) return c; c = c.baseContext }
    return null
}

fun canAuthenticate(ctx: Context): Boolean =
    BiometricManager.from(ctx).canAuthenticate(AUTH) == BiometricManager.BIOMETRIC_SUCCESS

/** Pede digital/rosto ou o padrão/PIN/senha que o aparelho já usa. */
fun authenticate(act: FragmentActivity, title: String, onResult: (Boolean) -> Unit) {
    val prompt = BiometricPrompt(act, ContextCompat.getMainExecutor(act), object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onResult(true)
        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) = onResult(false)
    })
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(tr(R.string.device_fingerprint_face_pattern_pin_or))
        .setAllowedAuthenticators(AUTH)
        .build()
    prompt.authenticate(info)
}

/** Tela preta por cima de tudo enquanto o app está bloqueado. */
@Composable
fun LockOverlay(lock: AppLock, prefs: Prefs) {
    val ctx = LocalContext.current
    val act = ctx.findActivity()
    var asking by remember { mutableStateOf(false) }
    fun ask() {
        val a = act ?: return
        if (asking) return
        asking = true
        authenticate(a, tr(R.string.unlock_heaven_cloud)) { ok -> asking = false; if (ok) lock.locked = false }
    }
    LaunchedEffect(lock.locked) {
        if (!lock.locked) return@LaunchedEffect
        if (!canAuthenticate(ctx)) {
            // O usuário tirou a tela de bloqueio do aparelho: não deixa o app trancado para sempre.
            prefs.lockEnabled = false
            lock.locked = false
            return@LaunchedEffect
        }
        delay(250)
        ask()
    }
    BackHandler { act?.moveTaskToBack(true) }
    Column(
        Modifier.fillMaxSize().background(Color.Black)
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } },
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Ic.Lock, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(16.dp))
        Text("Heaven Cloud", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        Text(tr(R.string.locked), fontSize = 14.sp, color = Color.White.copy(alpha = 0.6f))
        Spacer(Modifier.height(28.dp))
        OutlinedButton(onClick = { ask() }) { Text(tr(R.string.unlock)) }
    }
}

@Composable
fun SecurityPage(app: VaultApp) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val act = ctx.findActivity()
    var on by remember { mutableStateOf(app.prefs.lockEnabled) }
    var delaySec by remember { mutableIntStateOf(app.prefs.lockDelay) }
    var secure by remember { mutableStateOf(app.prefs.secureScreen) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = LocalPagePad.current)) {
        PageHeader()
        SettingsLabel(tr(R.string.lock))
        SettingsCard {
        SettingsSwitchRow(tr(R.string.lock_the_app), tr(R.string.asks_for_the_device_fingerprint_face), on) { want ->
            val a = act
            if (a == null) return@SettingsSwitchRow
            if (want) {
                if (!canAuthenticate(ctx)) {
                    Toast.makeText(ctx, tr(R.string.add_a_fingerprint_or_set_a), Toast.LENGTH_LONG).show()
                } else {
                    authenticate(a, tr(R.string.confirm_to_turn_the_lock_on)) { ok -> if (ok) { on = true; app.prefs.lockEnabled = true } }
                }
            } else {
                authenticate(a, tr(R.string.confirm_to_turn_the_lock_off)) { ok ->
                    if (ok) { on = false; app.prefs.lockEnabled = false; app.lock.locked = false }
                }
            }
        }
        if (on) {
            SettingsDivider()
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(tr(R.string.ask_again_after), fontSize = 17.sp)
                Spacer(Modifier.height(10.dp))
                SettingsSegmented(listOf(0 to tr(R.string.always), 60 to tr(R.string.s_1_minute), 300 to tr(R.string.s_5_minutes)), delaySec) { delaySec = it; app.prefs.lockDelay = it }
            }
        }
        }
        SettingsLabel(tr(R.string.privacy))
        SettingsCard {
        SettingsSwitchRow(tr(R.string.hide_in_recent_apps), tr(R.string.hides_content_in_the_recent_apps), secure) { v ->
            secure = v
            app.prefs.secureScreen = v
            act?.window?.let { w ->
                if (v) w.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                else w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
        }
    }
}
