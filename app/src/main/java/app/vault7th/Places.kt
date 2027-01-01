package app.vault7th

import android.content.Context
import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/** Fotos de uma mesma cidade. */
internal class Place(val name: String, val lat: Double, val lon: Double, val items: List<VaultItem>)

private fun coords(geo: String): Pair<Double, Double>? {
    val p = geo.split(',')
    val a = p.getOrNull(0)?.trim()?.toDoubleOrNull() ?: return null
    val b = p.getOrNull(1)?.trim()?.toDoubleOrNull() ?: return null
    return a to b
}

/** Nome da cidade pelo serviço do Android; o resultado fica guardado para não perguntar de novo. */
@Suppress("DEPRECATION")
private fun cityName(ctx: Context, lat: Double, lon: Double): String {
    val key = String.format(Locale.US, "%.2f,%.2f", lat, lon)
    val cache = ctx.getSharedPreferences("places", Context.MODE_PRIVATE)
    cache.getString(key, null)?.let { return it }
    val found = runCatching {
        Geocoder(ctx, Locale.getDefault()).getFromLocation(lat, lon, 1)?.firstOrNull()?.let { it.locality ?: it.subAdminArea ?: it.adminArea }
    }.getOrNull()
    if (found != null) cache.edit().putString(key, found).apply()
    return found ?: key
}

@Composable
internal fun rememberPlaces(items: List<VaultItem>): List<Place> {
    val ctx = LocalContext.current.applicationContext
    val places by produceState(emptyList<Place>(), items) {
        value = withContext(Dispatchers.IO) {
            items.mapNotNull { x -> coords(x.geo)?.let { x to it } }
                .groupBy { (_, c) -> cityName(ctx, c.first, c.second) }
                .map { (name, l) -> Place(name, l.map { it.second.first }.average(), l.map { it.second.second }.average(), l.map { it.first }.sortedByDescending { it.date }) }
                .sortedByDescending { it.items.size }
        }
    }
    return places
}

// ---------------- seção na aba Buscar ----------------

/** Título e um card por cidade. [onOpen] recebe "list" ou "p:cidade". */
@Composable
internal fun PlacesSection(places: List<Place>, vault: Vault, onOpen: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 26.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(tr(R.string.places), fontSize = 22.sp, modifier = Modifier.weight(1f))
            if (places.isNotEmpty()) Text(tr(R.string.see_all), fontSize = 15.sp, color = cs.primary, modifier = Modifier.clip(CircleShape).clickable { onOpen("list") }.padding(8.dp))
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            items(places.take(8), key = { it.name }) { p ->
                Column(
                    Modifier.size(120.dp, 150.dp).clip(RoundedCornerShape(22.dp)).background(cs.surfaceContainer).clickable { onOpen("p:" + p.name) }.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.size(100.dp).clip(RoundedCornerShape(16.dp))) { Thumb(p.items.first(), vault, Modifier.fillMaxSize(), badges = false) }
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text(p.name, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

// ---------------- telas ----------------

/** "Ver tudo": as cidades em grade; tocar numa abre as fotos dela. */
@Composable
internal fun PlacesScreen(places: List<Place>, vault: Vault, first: String, onClose: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var page by remember { mutableStateOf(first) }
    var viewer by remember { mutableStateOf<Pair<List<VaultItem>, Int>?>(null) }
    val place = places.firstOrNull { "p:" + it.name == page }
    val back = { if (page != first) page = first else onClose() }
    Dialog(onDismissRequest = back, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(cs.background).statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = back) { Icon(Ic.Back, tr(R.string.back), tint = cs.onSurface) }
                Spacer(Modifier.width(6.dp))
                Text(place?.name ?: tr(R.string.places), fontSize = 22.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (place == null) Text("${places.size}", fontSize = 14.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 10.dp, top = 4.dp))
            }
            if (place != null) {
                LazyVerticalGrid(GridCells.Fixed(3), Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    itemsIndexed(place.items, key = { _, x -> x.msgId }) { i, x ->
                        Box(Modifier.aspectRatio(1f).clickable { viewer = place.items to i }) { Thumb(x, vault, Modifier.fillMaxSize()) }
                    }
                }
            } else {
                LazyVerticalGrid(
                    GridCells.Fixed(2), Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(places, key = { it.name }) { p ->
                        Column(Modifier.clickable { page = "p:" + p.name }) {
                            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(24.dp))) { Thumb(p.items.first(), vault, Modifier.fillMaxSize(), badges = false) }
                            Spacer(Modifier.height(8.dp))
                            Text(p.name, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 4.dp))
                            Text(if (p.items.size == 1) tr(R.string.s_1_item) else "${p.items.size} " + tr(R.string.items), fontSize = 13.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        }
    }
    viewer?.let { (l, i) -> MediaViewer(l, i, vault) { viewer = null } }
}
