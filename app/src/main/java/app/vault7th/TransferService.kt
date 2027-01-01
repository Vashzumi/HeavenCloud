package app.vault7th

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.app.ServiceCompat

/** Mantém o app vivo em segundo plano enquanto há envios/downloads ativos. */
class TransferService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    private fun goForeground() {
        runCatching {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel("transfers") == null) {
                nm.createNotificationChannel(NotificationChannel("transfers", tr(R.string.transfers), NotificationManager.IMPORTANCE_LOW))
            }
        }
        val n: Notification = NotificationCompat.Builder(this, "transfers")
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setContentTitle("Heaven Cloud")
            .setContentText(tr(R.string.transferring_files))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
        try {
            ServiceCompat.startForeground(this, 1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } catch (_: Throwable) {
            stopSelf()
        }
    }

    // startForeground já em onCreate: se o serviço for parado antes do onStartCommand, o Android
    // não derruba o app com "did not then call Service.startForeground()".
    override fun onCreate() {
        super.onCreate()
        goForeground()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        goForeground()
        return START_NOT_STICKY
    }
}

/** Avisos na barra do celular: um ao iniciar e outro ao concluir os downloads (separados da notificação fixa do serviço). */
object DownloadNotify {
    private const val CH = "downloads"
    private const val ID_START = 2
    private const val ID_DONE = 3

    private fun ensure(ctx: Context) {
        runCatching {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CH) == null) {
                nm.createNotificationChannel(NotificationChannel(CH, "Downloads", NotificationManager.IMPORTANCE_DEFAULT))
            }
        }
    }

    private fun post(ctx: Context, id: Int, icon: Int, title: String, text: String, ongoing: Boolean, progress: Int? = null) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        runCatching {
            ensure(ctx)
            val open = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)?.let {
                PendingIntent.getActivity(ctx, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            }
            val n = NotificationCompat.Builder(ctx, CH)
                .setSmallIcon(icon)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(!ongoing)
                .setOnlyAlertOnce(true)
                .apply { if (ongoing) setOngoing(true); if (progress != null) setProgress(100, progress, false) else if (ongoing) setProgress(0, 0, true) }
                .build()
            NotificationManagerCompat.from(ctx).notify(id, n)
        }
    }

    fun started(ctx: Context, count: Int, firstName: String) {
        NotificationManagerCompat.from(ctx).cancel(ID_DONE)
        post(
            ctx, ID_START, android.R.drawable.stat_sys_download, tr(R.string.download_started),
            if (count == 1) firstName else tr(R.string.downloading_x_files, count), ongoing = true,
        )
    }

    /** Barra de progresso na notificação enquanto baixa ([pct] 0..100). */
    fun progress(ctx: Context, active: Int, pct: Int) {
        post(ctx, ID_START, android.R.drawable.stat_sys_download, tr(R.string.downloading_from_heaven_cloud),
            (if (active == 1) tr(R.string.one_file) else tr(R.string.n_files, active)) + " · $pct%", ongoing = true, progress = pct.coerceIn(0, 100))
    }


    fun finished(ctx: Context, ok: Int, total: Int, firstName: String) {
        NotificationManagerCompat.from(ctx).cancel(ID_START)
        val text = when {
            ok == total && total == 1 -> tr(R.string.x_saved_to_download_heavencloud, firstName)
            ok == total -> tr(R.string.x_files_saved_to_download_heavencloud, ok)
            else -> tr(R.string.x_saved_x_didn_t_finish, ok, total - ok)
        }
        post(ctx, ID_DONE, android.R.drawable.stat_sys_download_done, tr(R.string.download_complete), text, ongoing = false)
    }
}

/** Avisos de envio, iguais aos de download. Não dependem do serviço, que o Android bloqueia com o app fechado. */
object UploadNotify {
    private const val CH = "uploads"
    private const val ID_PROGRESS = 4
    private const val ID_DONE = 5

    private fun post(ctx: Context, id: Int, icon: Int, title: String, text: String, progress: Int? = null) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        runCatching {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CH) == null) {
                nm.createNotificationChannel(NotificationChannel(CH, tr(R.string.uploads), NotificationManager.IMPORTANCE_DEFAULT))
            }
            val open = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)?.let {
                PendingIntent.getActivity(ctx, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            }
            val n = NotificationCompat.Builder(ctx, CH)
                .setSmallIcon(icon)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                // Se o Android encerrar o app no meio, o aviso de progresso some sozinho em vez de ficar parado.
                .apply { if (progress != null) { setProgress(100, progress, false); setTimeoutAfter(10 * 60_000L) } }
                .build()
            NotificationManagerCompat.from(ctx).notify(id, n)
        }
    }

    fun progress(ctx: Context, active: Int, pct: Int) {
        NotificationManagerCompat.from(ctx).cancel(ID_DONE)
        post(ctx, ID_PROGRESS, android.R.drawable.stat_sys_upload, tr(R.string.uploading_to_heaven_cloud),
            (if (active == 1) tr(R.string.one_file) else tr(R.string.n_files, active)) + " · $pct%", progress = pct.coerceIn(0, 100))
    }

    fun finished(ctx: Context, ok: Int, failed: Int, firstName: String) {
        NotificationManagerCompat.from(ctx).cancel(ID_PROGRESS)
        if (ok == 0 && failed == 0) return // tudo cancelado
        val text = when {
            failed > 0 -> "$ok enviado(s), $failed falharam"
            ok == 1 && firstName.isNotEmpty() -> "$firstName enviado"
            else -> tr(R.string.x_files_uploaded, ok)
        }
        post(ctx, ID_DONE, android.R.drawable.stat_sys_upload_done, if (ok == 0) tr(R.string.upload_not_completed) else tr(R.string.upload_complete), text)
    }
}
