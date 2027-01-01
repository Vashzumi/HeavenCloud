package app.vault7th

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaDataSource
import android.media.MediaMetadataRetriever
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.io.File
import java.io.RandomAccessFile

/**
 * Capa das músicas: lida de dentro do próprio arquivo. Só o trecho necessário é baixado
 * (no FLAC e no MP3 a capa fica no começo), e a imagem fica guardada no aparelho.
 */
private val AUDIO_EXT = setOf("mp3", "flac", "m4a", "aac", "ogg", "opus", "wav")
private val coverSem = Semaphore(2)

/** Máximo baixado por música só para achar a capa. */
private const val COVER_BUDGET = 8L * 1024 * 1024
private const val COVER_CHUNK = 256L * 1024

internal fun isAudioFile(item: VaultItem): Boolean =
    item.mime.startsWith("audio/") || item.name.substringAfterLast('.', "").lowercase() in AUDIO_EXT

/** Capa da música, se houver; senão o ícone com a extensão. */
@Composable
internal fun FileArt(item: VaultItem, vault: Vault, iconModifier: Modifier) {
    val ctx = LocalContext.current
    val cover by produceState<File?>(null, item.msgId) {
        value = if (isAudioFile(item) && item.parts.isEmpty() && item.fileId != 0) {
            runCatching { coverFile(ctx.applicationContext as VaultApp, vault, item) }.getOrNull()
        } else null
    }
    val c = cover
    if (c != null) AsyncImage(c, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    else FileTypeIcon(item.name, iconModifier)
}

private suspend fun coverFile(app: VaultApp, vault: Vault, item: VaultItem): File? {
    val dir = File(app.cacheDir, "covers2")
    val jpg = File(dir, "${item.msgId}.jpg")
    val none = File(dir, "${item.msgId}.none")
    return withContext(Dispatchers.IO) {
        if (jpg.exists() && jpg.length() > 0) return@withContext jpg
        if (none.exists()) return@withContext null
        coverSem.withPermit {
            dir.mkdirs()
            val before = app.td.call(TdApi.GetFile(item.fileId))
            val complete = before.local.isDownloadingCompleted
            // Alguém já está baixando este arquivo: não mexe no download; tenta de novo depois.
            if (!complete && before.local.isDownloadingActive) return@withPermit null
            val source = CoverSource(app, item.fileId, item.size)
            var picture: ByteArray? = null
            var readOk = false
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(source)
                picture = retriever.embeddedPicture
                readOk = true
            } catch (e: RuntimeException) {
                // Arquivo que o Android não entende, ou falha de rede (vista em source.failed).
            } finally {
                runCatching { retriever.release() }
                source.close()
            }
            val saved = picture?.let { save(it, jpg) } ?: false
            // O pedaço baixado só para a capa não fica ocupando espaço.
            if (!complete && before.local.downloadedSize.toLong() == 0L && !vault.fileInUse(item.fileId)) {
                runCatching { app.td.call(TdApi.DeleteFile(item.fileId)) }
            }
            if (saved) jpg else {
                if (!source.failed && (readOk || source.downloaded > 0)) runCatching { none.createNewFile() }
                null
            }
        }
    }
}

private fun save(bytes: ByteArray, out: File): Boolean = runCatching {
    val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, size)
    var sample = 1
    while (maxOf(size.outWidth, size.outHeight) / (sample * 2) >= 320) sample *= 2
    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
        ?: return@runCatching false
    val tmp = File(out.path + ".tmp")
    tmp.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
    bmp.recycle()
    tmp.renameTo(out)
}.getOrDefault(false)

/** Entrega ao leitor de metadados só os trechos que ele pedir. */
private class CoverSource(private val app: VaultApp, private val fileId: Int, private val total: Long) : MediaDataSource() {
    var downloaded = 0L
        private set
    var failed = false
        private set

    override fun getSize(): Long = total

    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
        if (position >= total) return -1
        if (size == 0) return 0
        val want = minOf(size.toLong(), total - position)
        return try {
            var f = runBlocking { app.td.call(TdApi.GetFile(fileId)) }
            if (available(f, position) < want) {
                if (downloaded >= COVER_BUDGET) return -1
                val ask = minOf(maxOf(want, COVER_CHUNK), total - position)
                f = runBlocking {
                    app.td.call(TdApi.DownloadFile().apply {
                        this.fileId = this@CoverSource.fileId
                        priority = 1
                        this.offset = position
                        limit = ask
                        synchronous = true
                    })
                }
                downloaded += ask
            }
            val n = minOf(want, available(f, position)).toInt()
            if (n <= 0) {
                failed = true
                return -1
            }
            RandomAccessFile(f.local.path, "r").use {
                it.seek(position)
                it.read(buffer, offset, n)
            }
        } catch (e: Exception) {
            failed = true
            -1
        }
    }

    private fun available(f: TdApi.File, position: Long): Long {
        val l = f.local
        if (l.path.isNullOrEmpty()) return 0
        if (l.isDownloadingCompleted) return total - position
        val start = l.downloadOffset.toLong()
        val end = start + l.downloadedPrefixSize.toLong()
        return if (position >= start && position < end) end - position else 0
    }

    override fun close() {}
}
