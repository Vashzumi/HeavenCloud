package app.vault7th

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Registro de falhas e erros: cada ocorrência vira um .txt em Download/HeavenCloud/Logs,
 * sem o usuário precisar fazer nada. Para enviar a quem está ajudando, é só pegar o arquivo nessa pasta.
 */
object AppLog {
    private const val DIR = "Download/HeavenCloud/Logs"
    private var app: Context? = null
    private val io = Executors.newSingleThreadExecutor()
    private val recent = ConcurrentHashMap<String, Long>()
    private val count = AtomicInteger(0)

    fun init(ctx: Context) { app = ctx.applicationContext }

    /** Falha fatal: grava na hora (o processo vai morrer logo em seguida). */
    fun crash(thread: String, e: Throwable) {
        write("falha", "Thread: $thread\n" + android.util.Log.getStackTraceString(e).take(8000))
    }

    /** Erro que o usuário viu (envio, download etc.). */
    fun error(what: String, detail: String) = enqueue("erro", "$what\n$detail")

    private fun enqueue(kind: String, text: String) {
        // Mesmo erro repetido só vale uma vez a cada 5 minutos, e no máximo 40 arquivos por abertura do app.
        val key = kind + text.take(120)
        val now = System.currentTimeMillis()
        val last = recent[key]
        if (last != null && now - last < 300_000) return
        if (count.get() >= 40) return
        recent[key] = now
        count.incrementAndGet()
        io.execute { write(kind, text) }
    }

    private fun write(kind: String, text: String) {
        val ctx = app ?: return
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val name = "HeavenCloud-$kind-$stamp.txt"
        val body = buildString {
            append("Heaven Cloud 1.1\n")
            append("Quando: ").append(SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())).append('\n')
            append("Aparelho: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append(" · Android ").append(Build.VERSION.RELEASE).append('\n')
            append("Tipo: ").append(kind).append("\n\n").append(text).append('\n')
        }
        runCatching {
            val cv = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(MediaStore.MediaColumns.RELATIVE_PATH, DIR)
            }
            val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv) ?: throw IllegalStateException("sem uri")
            ctx.contentResolver.openOutputStream(uri)?.use { it.write(body.toByteArray()) }
        }.onFailure {
            // Sem acesso à pasta pública: guarda dentro do app (a janela de "última falha" ainda mostra o texto).
            runCatching { File(ctx.filesDir, "last_crash.txt").takeIf { kind == "falha" }?.writeText(body) }
        }
    }
}
