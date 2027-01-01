package app.vault7th

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.C
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSourceException
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.runBlocking
import org.drinkless.tdlib.TdApi
import java.io.IOException
import java.io.InterruptedIOException
import java.io.RandomAccessFile

/**
 * Transmissão instantânea: o player lê o arquivo do TDLib enquanto ele ainda está baixando.
 * Endereço: tdstream://file/<fileId>. Ao pular no vídeo, o download passa a começar do ponto pedido.
 */
private const val SCHEME = "tdstream"

/** Endereço de transmissão do item, ou null se a opção estiver desligada ou o arquivo for dividido em pedaços. */
@Composable
fun rememberStreamUri(item: VaultItem): Uri? {
    val app = LocalContext.current.applicationContext as VaultApp
    val uri = remember(item.fileId) {
        if (app.prefs.streamMedia && item.parts.isEmpty() && item.fileId != 0) Uri.parse("$SCHEME://file/${item.fileId}") else null
    }
    if (uri != null) DisposableEffect(item.fileId) {
        app.vault.startStream(item.fileId)
        // Fechou o player: para de gastar dados (a não ser que alguém esteja baixando o mesmo arquivo).
        onDispose { app.vault.endStream(item.fileId) }
    }
    return uri
}

/** ExoPlayer que entende tanto arquivos do aparelho quanto a transmissão do Telegram. */
fun playerBuilder(ctx: Context): ExoPlayer.Builder {
    val td = (ctx.applicationContext as VaultApp).td
    val local = DefaultDataSource.Factory(ctx)
    val factory = DataSource.Factory { SwitchingDataSource(local.createDataSource(), TdDataSource(td)) }
    return ExoPlayer.Builder(ctx).setMediaSourceFactory(DefaultMediaSourceFactory(factory))
}

private class SwitchingDataSource(private val local: DataSource, private val remote: DataSource) : DataSource {
    private var active: DataSource? = null
    override fun addTransferListener(transferListener: TransferListener) {
        local.addTransferListener(transferListener)
        remote.addTransferListener(transferListener)
    }
    override fun open(dataSpec: DataSpec): Long {
        val d = if (dataSpec.uri.scheme == SCHEME) remote else local
        active = d
        return d.open(dataSpec)
    }
    override fun read(buffer: ByteArray, offset: Int, length: Int): Int = active!!.read(buffer, offset, length)
    override fun getUri(): Uri? = active?.uri
    override fun close() {
        val d = active
        active = null
        d?.close()
    }
}

private class TdDataSource(private val td: TdService) : BaseDataSource(true) {
    private var uri: Uri? = null
    private var fileId = 0
    private var position = 0L
    private var remaining = 0L
    private var path = ""
    private var raf: RandomAccessFile? = null
    private var opened = false
    /** Até onde já se sabe que dá para ler sem perguntar de novo ao TDLib. */
    private var readyEnd = 0L

    private fun <T : TdApi.Object> call(fn: TdApi.Function<T>): T = try {
        runBlocking { td.call(fn) }
    } catch (e: InterruptedException) {
        throw InterruptedIOException()
    } catch (e: Exception) {
        throw IOException(e.message ?: tr(R.string.telegram_error), e)
    }

    private fun request(from: Long) {
        call(TdApi.DownloadFile().apply {
            this.fileId = this@TdDataSource.fileId
            priority = 32
            offset = from
            limit = 0
            synchronous = false
        })
    }

    override fun open(dataSpec: DataSpec): Long {
        uri = dataSpec.uri
        fileId = dataSpec.uri.lastPathSegment?.toIntOrNull() ?: throw IOException(tr(R.string.invalid_address))
        transferInitializing(dataSpec)
        val f = call(TdApi.GetFile(fileId))
        val total: Long = if (f.size > 0) f.size.toLong() else f.expectedSize.toLong()
        position = dataSpec.position
        readyEnd = 0L
        if (total <= 0L || position > total) throw DataSourceException(androidx.media3.common.PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE)
        remaining = if (dataSpec.length != C.LENGTH_UNSET.toLong()) dataSpec.length else total - position
        if (!f.local.isDownloadingCompleted) request(position)
        opened = true
        transferStarted(dataSpec)
        return remaining
    }

    /** Quantos bytes já dá para ler a partir de [position]; pede o trecho ao Telegram e espera se preciso. */
    private fun await(): Pair<String, Long> {
        var waited = 0
        var requested = -1L
        while (true) {
            val f = call(TdApi.GetFile(fileId))
            val l = f.local
            val start = l.downloadOffset.toLong()
            val end = start + l.downloadedPrefixSize.toLong()
            if (!l.path.isNullOrEmpty()) {
                if (l.isDownloadingCompleted) return l.path to remaining
                if (position >= start && position < end) return l.path to (end - position)
            }
            // Fora do trecho que está baixando (o usuário pulou) ou download parado: pede de novo daqui.
            val outside = position < start || position > end
            if ((outside && requested != position) || (!l.isDownloadingActive && waited % 100 == 0)) {
                request(position)
                requested = position
            }
            if (waited > 1200) throw IOException(tr(R.string.telegram_didn_t_respond))
            try {
                Thread.sleep(50)
            } catch (e: InterruptedException) {
                throw InterruptedIOException()
            }
            waited++
        }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (remaining <= 0L) return C.RESULT_END_OF_INPUT
        // O leitor de MKV pede poucos bytes por vez, milhares de vezes: só consulta o TDLib quando o trecho conhecido acaba.
        var file = raf
        if (file == null || position >= readyEnd) {
            val (p, available) = await()
            if (file == null || p != path) {
                // O TDLib muda o arquivo de lugar quando o download termina.
                file?.close()
                file = RandomAccessFile(p, "r")
                raf = file
                path = p
            }
            readyEnd = position + available
        }
        file.seek(position)
        val n = file.read(buffer, offset, minOf(length.toLong(), readyEnd - position, remaining).toInt())
        if (n < 0) return C.RESULT_END_OF_INPUT
        position += n
        remaining -= n
        bytesTransferred(n)
        return n
    }

    override fun getUri(): Uri? = uri

    override fun close() {
        uri = null
        runCatching { raf?.close() }
        raf = null
        path = ""
        if (opened) {
            opened = false
            transferEnded()
        }
    }
}

