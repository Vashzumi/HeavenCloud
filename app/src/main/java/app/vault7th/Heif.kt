package app.vault7th

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.BitmapDrawable
import android.media.MediaMetadataRetriever
import com.radzivon.bartoshyk.avif.coder.HeifCoder
import coil.ImageLoader
import coil.decode.DecodeResult
import coil.decode.Decoder
import coil.fetch.SourceResult
import coil.request.Options
import coil.size.pxOrElse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Suporte robusto a HEIF/HEIC (fotos do iPhone).
 *
 * O BitmapFactory (usado pelo Coil por padrão) falha ou devolve imagem girada/vazia em vários aparelhos
 * com arquivos HEIC. Aqui a decodificação tenta, em ordem: ImageDecoder (aplica a rotação e lê fotos em
 * grade), BitmapFactory e, por último, o MediaMetadataRetriever (usa o decodificador de vídeo HEVC).
 */
object Heif {
    private val BRANDS = setOf("heic", "heix", "hevc", "hevx", "heim", "heis", "heif", "mif1", "msf1")

    /** Reconhece pela extensão ou pelo cabeçalho "ftyp" (o cache do Telegram pode vir sem extensão). */
    fun looksHeif(f: File): Boolean {
        val n = f.name.lowercase()
        if (n.endsWith(".heic") || n.endsWith(".heif") || n.endsWith(".hif")) return true
        return runCatching {
            f.inputStream().use { s ->
                val b = ByteArray(12)
                if (s.read(b) < 12) false
                else String(b, 4, 4, Charsets.ISO_8859_1) == "ftyp" &&
                    String(b, 8, 4, Charsets.ISO_8859_1).lowercase() in BRANDS
            }
        }.getOrDefault(false)
    }

    /** Decodifica reduzindo para no máximo [maxSide] px no lado maior. */
    fun decode(f: File, maxSide: Int): Bitmap? =
        viaImageDecoder(f, maxSide) ?: viaFactory(f, maxSide) ?: viaRetriever(f, maxSide) ?: viaLibrary(f, maxSide)

    /** Largura e altura sem depender do BitmapFactory (que devolve -1 em HEIC em alguns aparelhos). */
    fun bounds(f: File): Pair<Int, Int>? {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching { BitmapFactory.decodeFile(f.absolutePath, o) }
        if (o.outWidth > 0 && o.outHeight > 0) return o.outWidth to o.outHeight
        return runCatching {
            val r = MediaMetadataRetriever()
            try {
                r.setDataSource(f.absolutePath)
                val w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_IMAGE_WIDTH)?.toIntOrNull()
                val h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_IMAGE_HEIGHT)?.toIntOrNull()
                if (w != null && h != null && w > 0 && h > 0) w to h else null
            } finally {
                runCatching { r.release() }
            }
        }.getOrNull()
    }

    private fun viaImageDecoder(f: File, maxSide: Int): Bitmap? = runCatching {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(f)) { dec, info, _ ->
            dec.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val w = info.size.width
            val h = info.size.height
            val k = maxSide.toFloat() / maxOf(w, h)
            if (k < 1f) dec.setTargetSize((w * k).toInt().coerceAtLeast(1), (h * k).toInt().coerceAtLeast(1))
        }
    }.getOrNull()

    private fun viaFactory(f: File, maxSide: Int): Bitmap? = runCatching {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.absolutePath, o)
        if (o.outWidth <= 0 || o.outHeight <= 0) return@runCatching null
        var sample = 1
        while (maxOf(o.outWidth, o.outHeight) / (sample * 2) >= maxSide) sample *= 2
        BitmapFactory.decodeFile(f.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
    }.getOrNull()

    /** Decodificador próprio (libheif): funciona mesmo em aparelhos sem suporte a HEVC/HEIF no sistema. */
    private fun viaLibrary(f: File, maxSide: Int): Bitmap? = runCatching {
        val raw = HeifCoder().decode(f.readBytes())
        val k = maxSide.toFloat() / maxOf(raw.width, raw.height)
        if (k >= 1f) raw
        else Bitmap.createScaledBitmap(raw, (raw.width * k).toInt().coerceAtLeast(1), (raw.height * k).toInt().coerceAtLeast(1), true)
            .also { if (it !== raw) raw.recycle() }
    }.getOrNull()

    private fun viaRetriever(f: File, maxSide: Int): Bitmap? = runCatching {
        val r = MediaMetadataRetriever()
        try {
            r.setDataSource(f.absolutePath)
            val raw = r.primaryImage ?: r.getFrameAtTime(0L) ?: return@runCatching null
            val k = maxSide.toFloat() / maxOf(raw.width, raw.height)
            if (k >= 1f) raw
            else Bitmap.createScaledBitmap(raw, (raw.width * k).toInt().coerceAtLeast(1), (raw.height * k).toInt().coerceAtLeast(1), true)
                .also { if (it !== raw) raw.recycle() }
        } finally {
            runCatching { r.release() }
        }
    }.getOrNull()
}

/** Decodificador do Coil para HEIF/HEIC estático (o animado continua com o ImageDecoderDecoder). */
class HeifDecoder(private val src: SourceResult, private val options: Options) : Decoder {
    override suspend fun decode(): DecodeResult? = withContext(Dispatchers.IO) {
        val file = src.source.fileOrNull()?.toFile() ?: return@withContext null
        val w = options.size.width.pxOrElse { 2048 }
        val h = options.size.height.pxOrElse { 2048 }
        val bmp = Heif.decode(file, maxOf(w, h).coerceIn(64, 4096)) ?: return@withContext null
        DecodeResult(BitmapDrawable(options.context.resources, bmp), true)
    }

    class Factory : Decoder.Factory {
        override fun create(result: SourceResult, options: Options, imageLoader: ImageLoader): Decoder? {
            val f = result.source.fileOrNull()?.toFile() ?: return null
            return if (Heif.looksHeif(f)) HeifDecoder(result, options) else null
        }
    }
}
