package app.vault7th

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/** PDF inteiro (não dividido em partes) que o leitor interno consegue abrir. */
fun VaultItem.isPdf(): Boolean = parts.isEmpty() && (mime == "application/pdf" || name.endsWith(".pdf", ignoreCase = true))

/**
 * Leitor de PDF leve: usa o PdfRenderer do próprio Android (nada extra no APK). Só as páginas visíveis são
 * desenhadas, uma de cada vez, e a memória delas é liberada ao sair da tela.
 */
private class PdfDoc(file: File) {
    private val pfd: ParcelFileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer: PdfRenderer = try { PdfRenderer(pfd) } catch (e: Throwable) { runCatching { pfd.close() }; throw e }
    private val mutex = Mutex() // o PdfRenderer só deixa uma página aberta por vez
    @Volatile private var closed = false
    val pageCount: Int = renderer.pageCount

    /** Altura/largura da primeira página: reserva o espaço das outras enquanto ainda não foram desenhadas. */
    val ratio: Float = run {
        val page = renderer.openPage(0)
        try { page.height.toFloat() / page.width.toFloat() } finally { page.close() }
    }

    suspend fun render(index: Int, widthPx: Int): Bitmap? = mutex.withLock {
        if (closed) return@withLock null
        withContext(Dispatchers.IO) {
            val page = renderer.openPage(index)
            try {
                val w = widthPx.coerceIn(200, 3000)
                val h = (w * page.height.toFloat() / page.width.toFloat()).toInt().coerceAtLeast(1)
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(android.graphics.Color.WHITE) // o PDF vem com fundo transparente
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bmp
            } finally {
                page.close()
            }
        }
    }

    fun close() {
        CoroutineScope(Dispatchers.IO).launch {
            mutex.withLock {
                closed = true
                runCatching { renderer.close() }
                runCatching { pfd.close() }
            }
        }
    }
}

@Composable
fun PdfViewerDialog(item: VaultItem, vault: Vault, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        PdfViewerContent(item, vault, onClose)
    }
}

@Composable
private fun PdfViewerContent(item: VaultItem, vault: Vault, onClose: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var error by remember { mutableStateOf<String?>(null) }
    var current by remember { mutableIntStateOf(0) }
    val file by produceState<File?>(null, item.msgId) {
        value = try {
            vault.fetch(item)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            error = e.message ?: tr(R.string.couldn_t_download_the_pdf)
            null
        }
    }
    val doc by produceState<PdfDoc?>(null, file) {
        val f = file ?: return@produceState
        val d = withContext(Dispatchers.IO) {
            try {
                PdfDoc(f)
            } catch (e: Throwable) {
                error = if (e is SecurityException) tr(R.string.this_pdf_is_password_protected) else tr(R.string.couldn_t_open_this_pdf)
                null
            }
        }
        value = d
        awaitDispose { d?.close() }
    }

    Box(Modifier.fillMaxSize().background(cs.background)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
                Text(item.name, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                doc?.let { Text("${current + 1} / ${it.pageCount}", fontSize = 14.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(horizontal = 12.dp)) }
            }
            val d = doc
            when {
                error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(error ?: "", color = cs.error, modifier = Modifier.padding(32.dp))
                }
                d == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(Modifier.size(32.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(tr(R.string.downloading_pdf), color = cs.onSurfaceVariant, fontSize = 14.sp)
                    }
                }
                else -> PdfPages(d) { current = it }
            }
        }
    }
}

/** Pinça com dois dedos: guarda o fator enquanto os dedos estão na tela e só fixa ao soltar (aí as páginas são redesenhadas nítidas). */
private fun Modifier.pdfPinch(onLive: (Float) -> Unit, onEnd: (Float) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var total = 1f
        var pinching = false
        do {
            val ev = awaitPointerEvent(PointerEventPass.Initial)
            if (ev.changes.count { it.pressed } >= 2) {
                pinching = true
                total *= ev.calculateZoom()
                onLive(total)
                ev.changes.forEach { it.consume() } // durante a pinça a lista não rola
            }
        } while (ev.changes.any { it.pressed })
        if (pinching) onEnd(total)
    }
}

@Composable
private fun PdfPages(doc: PdfDoc, onPage: (Int) -> Unit) {
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewW = constraints.maxWidth
        var zoom by remember { mutableFloatStateOf(1f) } // zoom já aplicado às páginas (1 a 4)
        var live by remember { mutableFloatStateOf(1f) } // prévia durante a pinça
        val pageW = (viewW * zoom).toInt()
        val listState = rememberLazyListState()
        LaunchedEffect(listState) { snapshotFlow { listState.firstVisibleItemIndex }.collect { onPage(it) } }
        Box(
            Modifier.fillMaxSize()
                .pdfPinch(
                    onLive = { live = it.coerceIn(1f / zoom, 4f / zoom) },
                    onEnd = { f -> zoom = (zoom * f).coerceIn(1f, 4f); live = 1f },
                )
                .pointerInput(Unit) { detectTapGestures(onDoubleTap = { zoom = if (zoom > 1.05f) 1f else 2f }) },
        ) {
            Box(Modifier.fillMaxSize().horizontalScroll(rememberScrollState())) {
                LazyColumn(
                    Modifier.width(with(density) { pageW.toDp() }).fillMaxHeight().graphicsLayer { scaleX = live; scaleY = live },
                    state = listState,
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(doc.pageCount, key = { it }) { i -> PdfPage(doc, i, pageW) }
                }
            }
        }
    }
}

@Composable
private fun PdfPage(doc: PdfDoc, index: Int, widthPx: Int) {
    // Mantém a imagem anterior enquanto redesenha (ao dar zoom) para a página não piscar em branco.
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(index, widthPx) {
        val b = doc.render(index, widthPx)
        if (b != null) bmp = b
    }
    val b = bmp
    val ratio = if (b != null) b.height.toFloat() / b.width.toFloat() else doc.ratio
    Box(Modifier.fillMaxWidth().aspectRatio(1f / ratio).background(androidx.compose.ui.graphics.Color.White)) {
        if (b != null) Image(b.asImageBitmap(), tr(R.string.page_x, index + 1), Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
    }
}
