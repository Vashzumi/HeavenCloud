package app.vault7th

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.ImageDecoderDecoder
import coil.memory.MemoryCache

class VaultApp : Application(), ImageLoaderFactory {
    /** Cache de memória menor e sem animação em aparelho fraco, para o app não ser fechado por falta de RAM. */
    override fun newImageLoader(): ImageLoader {
        val weak = isWeakDevice(this)
        return ImageLoader.Builder(this)
            .components {
                add(ImageDecoderDecoder.Factory()) // GIF/WebP/HEIF animados
                add(HeifDecoder.Factory())          // HEIC/HEIF estático (fotos do iPhone)
            }
            .memoryCache { MemoryCache.Builder(this).maxSizePercent(if (weak) 0.12 else 0.20).build() }
            .crossfade(false)
            .allowRgb565(weak)
            .build()
    }

    lateinit var prefs: Prefs
    lateinit var td: TdService
    lateinit var vault: Vault
    lateinit var sync: SyncManager
    lateinit var lock: AppLock

    override fun onCreate() {
        super.onCreate()
        stringsContext = this
        // Guarda o motivo de uma falha fatal: na próxima abertura o app mostra o texto para o usuário copiar e enviar.
        val old = Thread.getDefaultUncaughtExceptionHandler()
        AppLog.init(this)
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            runCatching { AppLog.crash(t.name, e) }
            runCatching {
                java.io.File(filesDir, "last_crash.txt").writeText(
                    "Thread: ${t.name}\n" + android.util.Log.getStackTraceString(e).take(6000),
                )
            }
            old?.uncaughtException(t, e)
        }
        prefs = Prefs(this)
        lock = AppLock(prefs)
        td = TdService(this, prefs)
        vault = Vault(this, td, prefs)
        // Organização automática foi removida: apaga o que ela deixou (índice e chave de API).
        runCatching { java.io.File(filesDir, "ai_index.json").delete() }
        runCatching { prefs.clearLegacyAi() }
        sync = SyncManager(this, prefs, vault)
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("transfers", tr(R.string.transfers), NotificationManager.IMPORTANCE_LOW))
        td.start()
        sync.refreshSchedule()
        sync.watchNetwork()
        Thread { AppLog.freezes() }.start()
        UpdateScheduler.apply(this, prefs.updateNotify)
    }
}
