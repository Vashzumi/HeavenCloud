package app.vault7th

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Registro de falhas: só quando o app fecha sozinho é criado um .txt em Download/HeavenCloud/Logs,
 * sem o usuário precisar fazer nada. Para enviar a quem está ajudando, é só pegar o arquivo nessa pasta.
 */
object AppLog {
    private const val DIR = "Download/HeavenCloud/Logs"
    private var app: Context? = null

    fun init(ctx: Context) { app = ctx.applicationContext }

    /** Falha fatal: grava na hora (o processo vai morrer logo em seguida). */
    fun crash(thread: String, e: Throwable) {
        write("falha", "Thread: $thread\n" + android.util.Log.getStackTraceString(e).take(8000))
    }

    /**
     * Travamento (app sem resposta) ou queda nativa: o processo morre sem passar pelo [crash], então o motivo é
     * lido do Android na abertura seguinte (Android 11 ou superior).
     */
    fun freezes() {
        val ctx = app ?: return
        if (Build.VERSION.SDK_INT < 30) return
        runCatching {
            val sp = ctx.getSharedPreferences("applog", Context.MODE_PRIVATE)
            val since = sp.getLong("exitSeen", 0L)
            val exits = ctx.getSystemService(android.app.ActivityManager::class.java).getHistoricalProcessExitReasons(ctx.packageName, 0, 5)
            // Na primeira execução só marca o ponto de partida, sem registrar o que é antigo.
            if (since > 0L) exits.filter {
                it.timestamp > since && (it.reason == android.app.ApplicationExitInfo.REASON_ANR || it.reason == android.app.ApplicationExitInfo.REASON_CRASH_NATIVE)
            }.forEach {
                // O rastro da queda nativa é binário; só o do travamento é texto.
                val trace = if (it.reason != android.app.ApplicationExitInfo.REASON_ANR) ""
                else it.traceInputStream?.bufferedReader()?.use { r -> r.readText().take(8000) }.orEmpty()
                write("travamento", "${it.description.orEmpty()}\n$trace")
            }
            sp.edit().putLong("exitSeen", System.currentTimeMillis()).apply()
        }
    }

    /** Erro comum (envio, download etc.): só vai para o log do sistema, sem criar arquivo. */
    fun error(what: String, detail: String) {
        android.util.Log.w("HeavenCloud", "$what\n$detail")
    }

    /** Os 3 registros mais recentes (para "Enviar log" na aba Sobre), ou null se não houver. */
    fun latestText(ctx: Context): String? {
        val out = StringBuilder()
        runCatching {
            val base = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            ctx.contentResolver.query(
                base, arrayOf(MediaStore.MediaColumns._ID),
                "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?", arrayOf("$DIR%"),
                "${MediaStore.MediaColumns.DATE_ADDED} DESC",
            )?.use { c ->
                var n = 0
                while (n < 3 && c.moveToNext()) {
                    val uri = android.content.ContentUris.withAppendedId(base, c.getLong(0))
                    ctx.contentResolver.openInputStream(uri)?.use { out.append(it.bufferedReader().readText().take(8000)).append("\n----\n") }
                    n++
                }
            }
        }
        return out.toString().ifBlank { null }
    }

    private fun write(kind: String, text: String) {
        val ctx = app ?: return
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val name = "HeavenCloud-$kind-$stamp.txt"
        val body = buildString {
            append("Heaven Cloud 1.2.1\n")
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
