@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package app.vault7th

import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.runtime.produceState
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private fun isActive(t: Transfer) = t.state == TState.Active || t.state == TState.Preparing

private fun fmtSpeed(bps: Long): String = fmtSize(bps) + "/s"

private fun fmtClock(totalSec: Long): String {
    val s = totalSec.coerceAtLeast(0)
    val h = s / 3600; val m = (s % 3600) / 60; val sec = s % 60
    return if (h > 0) "${h}h ${m}min" else if (m > 0) "${m}min ${sec}s" else "${sec}s"
}

/** Abre/compartilha a cópia que já foi salva em Download/HeavenCloud (sem baixar de novo). Devolve false se ela sumiu. */
private fun openSaved(ctx: Context, t: Transfer, share: Boolean): Boolean {
    val uri = t.uri?.let { Uri.parse(it) } ?: return false
    val exists = runCatching { ctx.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false }.getOrDefault(false)
    if (!exists) return false
    val mime = t.item?.mime?.ifBlank { null } ?: ctx.contentResolver.getType(uri) ?: "*/*"
    val clip = ClipData.newRawUri("", uri)
    val base = if (share) Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM, uri)
    else Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime)
    base.clipData = clip
    base.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    val out = if (share) Intent.createChooser(base, null).apply { clipData = clip; addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) } else base
    if (ctx !is android.app.Activity) out.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        ctx.startActivity(out)
    } catch (_: Throwable) {
        Toast.makeText(ctx, tr(R.string.no_app_found_to_open_this), Toast.LENGTH_LONG).show()
    }
    return true
}

/**
 * Gestor de transferências: resumo (quantos baixados / em andamento / enviados / falhas), filtros,
 * lista com miniatura, tamanho, progresso e local salvo, e ações por item. Usado no Menu e no botão do topo.
 */
@Composable
fun TransfersPage(vault: Vault, side: Dp = 16.dp) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val list by vault.transfers.collectAsState()
    var filter by rememberSaveable { mutableIntStateOf(0) } // 0 todos · 1 downloads · 2 envios
    var sheet by remember { mutableStateOf<Transfer?>(null) }

    // Contagens feitas uma vez por mudança da lista (e sem entradas repetidas: chave repetida derruba o LazyColumn).
    val totals by vault.transferTotals.collectAsState()
    val uniq = remember(list) { list.distinctBy { it.id } }
    val downs = remember(uniq) { uniq.filter { !it.up } }
    val ups = remember(uniq) { uniq.filter { it.up } }
    val running = remember(uniq) { uniq.count { isActive(it) } }
    val failedDownloads = remember(downs) { downs.filter { it.state == TState.Failed && it.item != null } }
    val failed = remember(uniq) { uniq.count { it.state == TState.Failed } }
    // "Limpar concluídas" só existe enquanto há algo para limpar (concluído ou falho); some ao limpar e volta quando surgir outro.
    val hasFinished = remember(uniq) { uniq.any { it.state == TState.Done || it.state == TState.Failed } }
    val dlDone = totals.dlDone     // da sessão inteira, mesmo que a lista já tenha descartado os antigos
    val upDone = totals.upDone
    val dlBytes = totals.dlBytes
    val leftBytes = remember(uniq) { uniq.filter { isActive(it) }.sumOf { x -> (tsize(x) * (1f - x.progress)).toLong().coerceAtLeast(0) } }
    // Ordem: baixando agora, depois a fila (na ordem em que vão rodar), depois falhas e concluídas (mais recentes primeiro).
    val shown = remember(uniq, filter) {
        val base = when (filter) { 1 -> downs; 2 -> ups; else -> uniq }
        fun rank(x: Transfer): Int = when (x.state) {
            TState.Active -> 0
            TState.Preparing -> 1
            TState.Failed -> 2
            TState.Done -> 3
        }
        base.sortedWith(compareBy<Transfer> { rank(it) }.thenBy { if (it.state == TState.Active || it.state == TState.Preparing) it.id else -it.id })
    }
    // Relógio de 1 s só enquanto houver transferência ativa (tempo gasto até agora).
    val now by produceState(System.currentTimeMillis(), running > 0) {
        while (running > 0) { value = System.currentTimeMillis(); delay(1000) }
    }

    val paused by vault.dlPaused.collectAsState()
    val hasDl = downs.any { isActive(it) }
    val hasAny = hasDl || ups.any { isActive(it) }
    // Ativos agora ficam no topo da lista (a ordenação já os põe primeiro) e rolam junto com ela.
    val activeNow = remember(shown) { shown.filter { it.state == TState.Active } }
    val rest = remember(shown) { shown.filter { it.state != TState.Active } }

    // Uma única lista rolável para a página inteira: antes os itens "em andamento" ficavam fixos acima
    // de uma LazyColumn separada, e com muitos arquivos eles ocupavam a tela toda e nada rolava.
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 130.dp)) {
        item(key = "header") { PageHeader() }
        // ---------- resumo ----------
        item(key = "summary") {
            Box(Modifier.padding(horizontal = side)) { SettingsLabel(tr(R.string.summary)) }
            SettingsCard(Modifier.padding(horizontal = side)) {
                Column(Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Stat("$dlDone", "baixados", if (dlBytes > 0) fmtSize(dlBytes) else " ", Modifier.weight(1f), if (hasDl) cs.primary else cs.onSurface)
                        Stat("$running", if (paused) tr(R.string.queued_paused) else tr(R.string.in_progress), if (leftBytes > 0) tr(R.string.x_left, fmtSize(leftBytes)) else " ", Modifier.weight(1f), cs.onSurface)
                        Stat("$upDone", "enviados", " ", Modifier.weight(1f), if (ups.any { isActive(it) }) TransferGreen else cs.onSurface)
                    }
                    if (failed > 0) {
                        Spacer(Modifier.height(10.dp))
                        Text("$failed falharam", fontSize = 13.sp, color = cs.error, modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                }
            }
        }

        // ---------- filtros ----------
        item(key = "filters") {
            SettingsSegmented(
                listOf(0 to tr(R.string.all_x, uniq.size), 1 to tr(R.string.downloads_x, downs.size), 2 to tr(R.string.uploads_x, ups.size)),
                filter, Modifier.padding(start = side, end = side, top = 12.dp, bottom = 4.dp),
            ) { filter = it }
        }

        // ---------- ações ----------
        if (hasAny) {
            item(key = "bulk") {
                Column {
                    Row(Modifier.fillMaxWidth().padding(horizontal = side, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(modifier = Modifier.weight(1f), onClick = { vault.setDownloadsPaused(!paused) }) {
                            Text(if (paused) tr(R.string.resume_all) else tr(R.string.pause_all), maxLines = 1)
                        }
                        OutlinedButton(modifier = Modifier.weight(1f), onClick = { vault.setDownloadsPaused(false); vault.cancelDownloads(); vault.cancelUploads() }) {
                            Text(tr(R.string.cancel_all), maxLines = 1)
                        }
                    }
                    if (paused) Text(
                        tr(R.string.paused_transfers_in_progress_will_finish),
                        fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                    )
                }
            }
        }
        if (activeNow.isNotEmpty() || failedDownloads.isNotEmpty() || hasFinished) item(key = "clear") {
            // "Em andamento agora" e "Limpar concluídas" na mesma linha.
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (activeNow.isNotEmpty()) {
                    val upN = activeNow.count { it.up }
                    val headerText = when { upN == activeNow.size -> tr(R.string.uploading_now); upN == 0 -> tr(R.string.downloading_now); else -> tr(R.string.in_progress_now) }
                    Text(headerText, fontSize = 14.sp, color = if (upN == activeNow.size) TransferGreen else cs.primary, maxLines = 1)
                } else if (failedDownloads.isNotEmpty()) {
                    TextButton(onClick = { vault.retryDownloads(failedDownloads) }, contentPadding = PaddingValues(0.dp)) { Text(tr(R.string.retry_failed)) }
                }
                Spacer(Modifier.weight(1f))
                if (activeNow.isNotEmpty() && failedDownloads.isNotEmpty()) TextButton(onClick = { vault.retryDownloads(failedDownloads) }) { Text(tr(R.string.retry_failed)) }
                if (hasFinished) TextButton(onClick = { vault.clearFinishedTransfers() }) { Text(tr(R.string.clear_completed)) }
            }
        }

        if (shown.isEmpty()) {
            item(key = "empty") {
                Box(Modifier.fillParentMaxWidth().padding(vertical = 64.dp, horizontal = 24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        when (filter) { 1 -> tr(R.string.no_downloads_yet); 2 -> tr(R.string.no_uploads_yet); else -> tr(R.string.no_transfers) },
                        color = cs.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }

        // ---------- em andamento agora ----------
        if (activeNow.isNotEmpty()) {
            items(activeNow, key = { "a${it.id}" }) { t -> SettingsCard(Modifier.padding(horizontal = side, vertical = 4.dp)) { TransferRow(t, vault, now) { sheet = it } } }
            item(key = "activeDivider") { Spacer(Modifier.height(8.dp)) }
        }

        // ---------- fila, falhas e concluídas ----------
        items(rest, key = { it.id }) { t -> SettingsCard(Modifier.padding(horizontal = side, vertical = 4.dp)) { TransferRow(t, vault, now) { sheet = it } } }
    }

    // ---------- ações do item baixado ----------
    sheet?.let { t ->
        ModalBottomSheet(onDismissRequest = { sheet = null }, containerColor = cs.surfaceContainer) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                Text(t.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                t.path?.let { Text("/storage/emulated/0/$it", fontSize = 12.sp, color = cs.onSurfaceVariant) }
                Spacer(Modifier.height(14.dp))
                fun open(share: Boolean) {
                    sheet = null
                    if (!openSaved(ctx, t, share)) {
                        Toast.makeText(ctx, tr(R.string.the_saved_file_wasn_t_found), Toast.LENGTH_LONG).show()
                    }
                }
                Button(modifier = Modifier.fillMaxWidth().height(50.dp), onClick = { open(false) }) { Text(tr(R.string.open)) }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(modifier = Modifier.fillMaxWidth().height(50.dp), onClick = { open(true) }) { Text(tr(R.string.share_file)) }
                if (t.item != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(modifier = Modifier.fillMaxWidth().height(50.dp), onClick = { sheet = null; vault.retryDownload(t) }) { Text(tr(R.string.download_again)) }
                }
                TextButton(modifier = Modifier.fillMaxWidth(), onClick = { vault.removeTransfer(t.id); sheet = null }) { Text(tr(R.string.remove_from_list)) }
            }
        }
    }
}

/** Tamanho do arquivo da transferência: do item (downloads) ou o gravado no envio. */
private fun tsize(t: Transfer): Long = t.item?.size?.takeIf { it > 0 } ?: t.size

@Composable
private fun TransferRow(t: Transfer, vault: Vault, now: Long, onSheet: (Transfer) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val it0 = t.item
    Row(
        Modifier.fillMaxWidth()
            .clickable(enabled = !t.up && (t.state == TState.Done || t.state == TState.Failed)) {
                if (t.state == TState.Failed) { if (it0 != null) vault.retryDownload(t) } else onSheet(t)
            }
            .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(cs.surfaceVariant), contentAlignment = Alignment.Center) {
            if (it0 != null && (it0.thumbFileId != 0 || it0.isVideo || it0.isImage)) Thumb(it0, vault, Modifier.fillMaxSize())
            else UriThumb(t.src ?: t.uri, fallback = { FileTypeIcon(t.name, Modifier.size(44.dp)) })
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text((if (t.up) "↑ " else "") + t.name, fontSize = 15.sp, lineHeight = 19.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Start)
            val sz = if (tsize(t) > 0) fmtSize(tsize(t)) + "  ·  " else ""
            when (t.state) {
                TState.Preparing -> Text(sz + (if (t.up) tr(R.string.preparing) else tr(R.string.queued)), fontSize = 13.sp, color = cs.onSurfaceVariant)
                TState.Active -> {
                    val total = tsize(t)
                    val left = if (!t.up && total > 0) fmtSize((total * (1f - t.progress)).toLong().coerceAtLeast(0)) else ""
                    Text(sz + (if (t.up) tr(R.string.uploading) else tr(R.string.downloading)) + "${(t.progress * 100).toInt()}%" + (if (left.isNotEmpty()) tr(R.string.x_left_2, left) else ""), fontSize = 13.sp, color = cs.onSurfaceVariant)
                    // Sem cronômetro (nem velocidade) enquanto o item ainda espera a vez: só quem está mesmo transferindo mostra tempo.
                    val moving = t.progress > 0f || t.speedBps > 0
                    if (moving) {
                        val spd = if (t.speedBps > 0) fmtSpeed(t.speedBps) else "calculando…"
                        val eta = if (t.etaSec >= 0) tr(R.string.done_in_x, fmtClock(t.etaSec)) else tr(R.string.estimating_time)
                        val spent = if (!t.up && t.startedAt > 0) "gasto ${fmtClock((now - t.startedAt) / 1000)}" else ""
                        Text(listOf(spd, eta, spent).filter { it.isNotEmpty() }.joinToString("  ·  "), fontSize = 12.sp, color = cs.onSurfaceVariant)
                    } else Text(if (t.up) tr(R.string.waiting_its_turn) else tr(R.string.waiting_its_turn_elapsed), fontSize = 12.sp, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { t.progress }, modifier = Modifier.fillMaxWidth(), color = if (t.up) TransferGreen else cs.primary)
                }
                TState.Done -> {
                    val took = if (t.startedAt > 0 && t.doneAt >= t.startedAt) tr(R.string.took_time, fmtClock((t.doneAt - t.startedAt) / 1000)) else ""
                    Text(sz + (if (t.up) tr(R.string.uploaded_2) else tr(R.string.saved_on_device)) + took, fontSize = 13.sp, color = if (t.up) TransferGreen else cs.primary)
                    t.path?.let { Text("/storage/emulated/0/$it", fontSize = 12.sp, color = cs.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                }
                TState.Failed -> {
                    Text(tr(R.string.failed_x, t.error ?: ""), fontSize = 13.sp, color = cs.error, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    if (it0 != null) Text(tr(R.string.tap_to_try_again), fontSize = 12.sp, color = cs.primary)
                }
            }
        }
        IconButton(onClick = { vault.removeTransfer(t.id) }) {
            Icon(Ic.Delete, if (isActive(t) && !t.up) tr(R.string.cancel) else tr(R.string.remove_from_list), tint = cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun Stat(big: String, label: String, sub: String, modifier: Modifier, color: androidx.compose.ui.graphics.Color) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(big, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = color)
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (sub.isNotBlank()) Text(sub, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f), maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

/** Miniatura de um arquivo local (envios ou baixados) pelo provedor do sistema; sem miniatura, mostra o [fallback]. */
@Composable
private fun UriThumb(uri: String?, fallback: @Composable () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val bmp by produceState<android.graphics.Bitmap?>(null, uri) {
        value = if (uri == null || android.os.Build.VERSION.SDK_INT < 29) null else withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { ctx.contentResolver.loadThumbnail(android.net.Uri.parse(uri), android.util.Size(192, 192), null) }.getOrNull()
        }
    }
    val b = bmp
    if (b != null) androidx.compose.foundation.Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
    else fallback()
}
