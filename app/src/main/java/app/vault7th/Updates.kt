package app.vault7th

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import coil.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val OWNER = "Vashzumi"
private const val REPO_URL = "https://github.com/$OWNER/HeavenCloud"
private const val LATEST_API = "https://api.github.com/repos/$OWNER/HeavenCloud/releases/latest"

class Release(val tag: String, val name: String, val notes: String, val page: String, val apk: String?, val published: Long)

/**
 * Versão estável = última release do repositório público (pré-lançamentos não contam).
 * É "nova" quando foi publicada depois de este APK ter sido compilado; a folga de 1 hora
 * cobre o tempo entre compilar e publicar a própria versão instalada.
 */
object Updates {
    var latest by mutableStateOf<Release?>(null)
        private set
    var checkedOnOpen = false

    val available: Release? get() = latest?.takeIf { it.published > BuildConfig.BUILD_TIME + 3_600_000L }

    /** Consulta o GitHub. Devolve false se não deu para verificar (sem rede, limite de consultas etc.). */
    suspend fun check(): Boolean {
        val r = withContext(Dispatchers.IO) { runCatching { fetch() }.getOrNull() } ?: return false
        latest = r
        return true
    }

    private fun fetch(): Release {
        val c = URL(LATEST_API).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 10_000
            c.readTimeout = 10_000
            c.setRequestProperty("Accept", "application/vnd.github+json")
            c.setRequestProperty("User-Agent", "HeavenCloud")
            check(c.responseCode == 200)
            val j = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
            val assets = j.optJSONArray("assets")
            // APK do mesmo tipo de processador do aparelho.
            val abi = if (Build.SUPPORTED_ABIS.firstOrNull() == "arm64-v8a") "arm64" else "armv7"
            var apk: String? = null
            for (i in 0 until (assets?.length() ?: 0)) {
                val a = assets!!.getJSONObject(i)
                val n = a.getString("name")
                if (n.endsWith(".apk") && n.contains(abi)) apk = a.getString("browser_download_url")
            }
            val published = java.time.Instant.parse(j.getString("published_at")).toEpochMilli()
            val tag = j.getString("tag_name")
            val name = if (j.isNull("name")) tag else j.getString("name").ifBlank { tag }
            val notes = if (j.isNull("body")) "" else j.getString("body")
            return Release(tag, name, notes, j.getString("html_url"), apk, published)
        } finally {
            c.disconnect()
        }
    }
}

private fun openUrl(ctx: Context, url: String) {
    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun shareText(ctx: Context, text: String, title: String) {
    val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    runCatching { ctx.startActivity(Intent.createChooser(i, title)) }
}

/** Verifica uma vez por abertura do app e, se houver versão estável nova, mostra a janela. */
@Composable
fun UpdatePrompt(prefs: Prefs) {
    var show by remember { mutableStateOf<Release?>(null) }
    LaunchedEffect(Unit) {
        if (!prefs.updateNotify || Updates.checkedOnOpen) return@LaunchedEffect
        Updates.checkedOnOpen = true
        Updates.check()
        val r = Updates.available
        if (r != null && prefs.updatePopup && prefs.updateDismissed != r.tag) show = r
    }
    show?.let { r -> UpdateSheet(r, isNew = true) { prefs.updateDismissed = r.tag; show = null } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpdateSheet(r: Release, isNew: Boolean, onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = cs.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 16.dp)) {
            Text(
                if (isNew) tr(R.string.new_version_available) else tr(R.string.heaven_cloud_is_up_to_date),
                fontSize = 21.sp, fontWeight = FontWeight.Bold,
            )
            Text(if (isNew) r.name else tr(R.string.version) + BuildConfig.VERSION_NAME, fontSize = 14.sp, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            Text(tr(R.string.what_s_new), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            val notes = r.notes.lines().joinToString("\n") { it.replace(Regex("^\\s*[-*] "), "• ").replace("**", "").replace(Regex("^#+ "), "") }.trim()
            Text(
                notes.ifBlank { tr(R.string.see_the_details_on_the_release) },
                fontSize = 14.sp, color = cs.onSurfaceVariant,
                modifier = Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState()),
            )
            TextButton(onClick = { openUrl(ctx, r.page) }, contentPadding = PaddingValues(0.dp)) { Text(tr(R.string.full_release_notes)) }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (isNew) {
                    TextButton(onClick = onDismiss) { Text(tr(R.string.later)) }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { openUrl(ctx, r.apk ?: r.page); onDismiss() }) { Text(tr(R.string.download)) }
                } else Button(onClick = onDismiss) { Text(tr(R.string.done)) }
            }
        }
    }
}

@Composable
private fun RoundAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(60.dp).clip(CircleShape).background(cs.surfaceContainerHigh)
                .border(1.dp, cs.outlineVariant.copy(alpha = 0.6f), CircleShape).clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, label, tint = cs.onSurface, modifier = Modifier.size(24.dp)) }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, color = cs.onSurfaceVariant)
    }
}

@Composable
private fun Terminal() {
    val green = Color(0xFF4ADE80)
    val text = Color(0xFFE6EDF3)
    val dim = Color(0xFF8B949E)
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(Color(0xFF0D1117)).border(1.dp, Color(0xFF30363D), shape).padding(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(0xFFFF5F56, 0xFFFFBD2E, 0xFF27C93F).forEach { Box(Modifier.size(9.dp).clip(CircleShape).background(Color(it))) }
        }
        Spacer(Modifier.height(12.dp))
        @Composable
        fun line(prompt: String, body: String, color: Color) = Row {
            if (prompt.isNotEmpty()) Text("$prompt ", color = green, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            Text(body, color = color, fontSize = 12.sp, lineHeight = 17.sp, fontFamily = FontFamily.Monospace)
        }
        line("$", "heaven --status", text)
        line("", tr(R.string.storage_unlimited_ads_0), text)
        line("", tr(R.string.your_files_in_your_account), dim)
        line("", tr(R.string.thanks_for_using_it), dim)
        line("$", "_", text)
    }
}

@Composable
fun AboutPage(prefs: Prefs) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var notify by remember { mutableStateOf(prefs.updateNotify) }
    var popup by remember { mutableStateOf(prefs.updatePopup) }
    var checking by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<Release?>(null) }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = LocalPagePad.current)) {
        PageHeader()
        SettingsLabel(tr(R.string.creator))
        SettingsCard {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(96.dp).clip(CircleShape).background(cs.surfaceContainerHigh)
                        .border(1.dp, cs.outlineVariant, CircleShape).padding(4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Ic.Person, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(44.dp))
                    AsyncImage("https://github.com/$OWNER.png?size=256", null, Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                }
                Spacer(Modifier.height(12.dp))
                Text(OWNER, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "github.com/$OWNER", fontSize = 13.sp, color = cs.onSurfaceVariant,
                    modifier = Modifier.clip(Pill).background(cs.surfaceContainerHigh).clickable { openUrl(ctx, "https://github.com/$OWNER") }
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                )
                Spacer(Modifier.height(16.dp))
                Terminal()
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    RoundAction(Ic.Star, tr(R.string.star)) { openUrl(ctx, REPO_URL) }
                    RoundAction(Ic.Share, tr(R.string.share)) { shareText(ctx, tr(R.string.heaven_cloud_x, REPO_URL), tr(R.string.share)) }
                    RoundAction(Ic.Bug, tr(R.string.send_log)) {
                        scope.launch {
                            val log = withContext(Dispatchers.IO) { AppLog.latestText(ctx) }
                            if (log == null) Toast.makeText(ctx, tr(R.string.no_errors_logged), Toast.LENGTH_SHORT).show()
                            else shareText(ctx, log, tr(R.string.send_log))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        SettingsCard {
            SettingsValueRow(
                tr(R.string.check_for_updates),
                if (checking) tr(R.string.checking) else if (Updates.available != null) tr(R.string.new_version) else "",
                tr(R.string.heaven_cloud_x_2, BuildConfig.VERSION_NAME),
            ) {
                if (!checking) {
                    checking = true
                    scope.launch {
                        if (Updates.check()) sheet = Updates.latest
                        else Toast.makeText(ctx, tr(R.string.couldn_t_check_right_now), Toast.LENGTH_SHORT).show()
                        checking = false
                    }
                }
            }
            SettingsDivider()
            SettingsSwitchRow(tr(R.string.notify_about_new_versions), tr(R.string.lets_you_know_when_a_new), notify) {
                notify = it; prefs.updateNotify = it; UpdateScheduler.apply(ctx, it)
            }
            SettingsDivider()
            SettingsSwitchRow(tr(R.string.update_pop_up), tr(R.string.shows_a_window_with_what_s), popup, enabled = notify) {
                popup = it; prefs.updatePopup = it
            }
        }

        SettingsLabel(tr(R.string.app_2))
        SettingsCard {
            Column(Modifier.padding(16.dp)) {
                Text(tr(R.string.heaven_cloud_x_stable, BuildConfig.VERSION_NAME), fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    tr(R.string.your_files_live_in_your_telegram),
                    color = cs.onSurfaceVariant,
                )
            }
        }
    }

    sheet?.let { r -> UpdateSheet(r, isNew = Updates.available != null) { sheet = null } }
}

// ======================================================================
// Aviso de versão nova com o app fechado
// ======================================================================

private const val UPDATE_JOB = 7103
private const val UPDATE_CHANNEL = "updates"

object UpdateScheduler {
    /** Liga ou desliga a consulta periódica (a cada 6 horas, só com internet). */
    fun apply(ctx: Context, enabled: Boolean) {
        runCatching {
            val js = ctx.getSystemService(JobScheduler::class.java)
            if (!enabled) js.cancel(UPDATE_JOB)
            else if (js.getPendingJob(UPDATE_JOB) == null) js.schedule(
                JobInfo.Builder(UPDATE_JOB, ComponentName(ctx, UpdateJobService::class.java))
                    .setPeriodic(6 * 60 * 60 * 1000L)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPersisted(true)
                    .build(),
            )
        }.onFailure { AppLog.error("Falha ao agendar o aviso de atualização", it.message ?: "") }
    }
}

class UpdateJobService : JobService() {
    private var job: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val prefs = (application as VaultApp).prefs
        job = CoroutineScope(Dispatchers.Main).launch {
            runCatching {
                if (prefs.updateNotify && Updates.check()) {
                    val r = Updates.available
                    if (r != null && prefs.updateNotified != r.tag && notifyUpdate(this@UpdateJobService, r)) prefs.updateNotified = r.tag
                }
            }
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        job?.cancel()
        return true
    }
}

/** Mostra a notificação; tocar nela abre a página da versão. Devolve false se as notificações estiverem bloqueadas. */
private fun notifyUpdate(ctx: Context, r: Release): Boolean {
    val nm = ctx.getSystemService(NotificationManager::class.java)
    if (!nm.areNotificationsEnabled()) return false
    nm.createNotificationChannel(NotificationChannel(UPDATE_CHANNEL, tr(R.string.updates), NotificationManager.IMPORTANCE_DEFAULT))
    val open = PendingIntent.getActivity(
        ctx, UPDATE_JOB, Intent(Intent.ACTION_VIEW, Uri.parse(r.page)),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    nm.notify(
        UPDATE_JOB,
        NotificationCompat.Builder(ctx, UPDATE_CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(tr(R.string.new_heaven_cloud_version))
            .setContentText(r.name)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build(),
    )
    return true
}
