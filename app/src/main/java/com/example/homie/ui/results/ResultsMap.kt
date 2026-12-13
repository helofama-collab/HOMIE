package com.example.homie.ui.results

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.domain.Match
import com.example.homie.domain.SpanishFormat
import com.example.homie.ui.cardSubtitle
import com.example.homie.ui.components.CapFontScale
import com.example.homie.ui.components.ListingRow
import com.example.homie.ui.components.MatchBadge
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/*
 * Contorno simplificado de las islas (longitud, latitud). Basta para orientarse sin depender de un SDK
 * de mapas ni de Internet; en el producto final se usará un proveedor de mapas (apartado 2.3).
 */
private val GRAN_CANARIA = listOf(
    -15.430 to 28.180, -15.410 to 28.172, -15.404 to 28.150, -15.412 to 28.138, -15.414 to 28.115,
    -15.410 to 28.090, -15.400 to 28.060, -15.388 to 28.030, -15.370 to 28.010, -15.368 to 27.985,
    -15.378 to 27.940, -15.372 to 27.890, -15.386 to 27.855, -15.430 to 27.805, -15.500 to 27.765,
    -15.580 to 27.740, -15.650 to 27.760, -15.720 to 27.780, -15.780 to 27.830, -15.830 to 27.920,
    -15.832 to 28.000, -15.780 to 28.060, -15.712 to 28.100, -15.700 to 28.150, -15.650 to 28.162,
    -15.580 to 28.152, -15.530 to 28.157, -15.478 to 28.146, -15.446 to 28.142, -15.443 to 28.160,
)

private val TENERIFE = listOf(
    -16.130 to 28.580, -16.200 to 28.530, -16.240 to 28.480, -16.300 to 28.420, -16.370 to 28.360,
    -16.420 to 28.290, -16.480 to 28.170, -16.520 to 28.050, -16.620 to 28.000, -16.725 to 28.035,
    -16.790 to 28.100, -16.840 to 28.200, -16.880 to 28.300, -16.920 to 28.360, -16.840 to 28.390,
    -16.720 to 28.400, -16.550 to 28.420, -16.430 to 28.500, -16.330 to 28.570, -16.230 to 28.585,
)

/**
 * Vista de mapa de los resultados: cada vivienda es un globo con su precio.
 * Se puede ampliar con dos dedos y arrastrar; al tocar un precio aparece la vivienda abajo.
 */
@Composable
fun ResultsMap(
    matches: List<Match>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = HomieTheme.colors
    var selectedId by rememberSaveable { mutableStateOf(matches.first().listing.id) }
    val selected = matches.firstOrNull { it.listing.id == selectedId } ?: matches.first()
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    // Encuadre: todas las viviendas con un margen (mínimo ~5 km de lado para no ampliar de más).
    val lats = matches.map { it.listing.lat }
    val lons = matches.map { it.listing.lon }
    val midLat = (lats.min() + lats.max()) / 2
    val midLon = (lons.min() + lons.max()) / 2
    val cosLat = cos(midLat * PI / 180)
    val spanLat = max(lats.max() - lats.min(), 0.05) * 1.35
    val spanLon = max(lons.max() - lons.min(), 0.05) * 1.35 * cosLat

    Column(modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(c.mapSea),
        ) {
            val w = constraints.maxWidth.toFloat()
            val h = constraints.maxHeight.toFloat()
            val baseScale = min(w / spanLon, h / spanLat).toFloat()

            fun project(lat: Double, lon: Double): Offset {
                val s = baseScale * zoom
                return Offset(
                    x = w / 2 + ((lon - midLon) * cosLat).toFloat() * s + pan.x,
                    y = h / 2 - (lat - midLat).toFloat() * s + pan.y,
                )
            }

            Canvas(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, panChange, zoomChange, _ ->
                            zoom = (zoom * zoomChange).coerceIn(0.4f, 8f)
                            pan += panChange
                        }
                    },
            ) {
                listOf(GRAN_CANARIA, TENERIFE).forEach { island ->
                    val path = Path()
                    island.forEachIndexed { i, (lon, lat) ->
                        val p = project(lat, lon)
                        if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                    }
                    path.close()
                    drawPath(path, c.mapLand)
                    drawPath(path, c.outline, style = Stroke(2.dp.toPx()))
                }
            }

            Text(
                text = stringResource(R.string.map_hint),
                style = HomieText.bodySmall,
                color = c.ink,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
                    .clip(CircleShape)
                    .background(c.card.copy(alpha = 0.92f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            )

            // La elegida se dibuja la última para que quede por encima de las demás.
            matches.sortedBy { it.listing.id == selected.listing.id }.forEach { m ->
                val p = project(m.listing.lat, m.listing.lon)
                val description = "${SpanishFormat.euros(m.listing.price)}, ${cardSubtitle(m.listing)}"
                PricePin(
                    text = SpanishFormat.euros(m.listing.price),
                    selected = m.listing.id == selected.listing.id,
                    onClick = { selectedId = m.listing.id },
                    modifier = Modifier
                        .offset { IntOffset(p.x.roundToInt(), p.y.roundToInt()) }
                        // El pico del globo queda justo en la vivienda.
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                            layout(placeable.width, placeable.height) {
                                placeable.place(-placeable.width / 2, -placeable.height)
                            }
                        }
                        .semantics { contentDescription = description },
                )
            }
        }

        ListingRow(
            listing = selected.listing,
            onClick = { onOpen(selected.listing.id) },
            modifier = Modifier.padding(top = 14.dp, bottom = 16.dp),
            trailing = { MatchBadge(selected.score, short = true) },
        )
    }
}

@Composable
private fun PricePin(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = HomieTheme.colors
    val bg = if (selected) c.ink else c.card
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        CapFontScale {
            Text(
                text = text,
                style = HomieText.badge,
                color = if (selected) c.onInk else c.ink,
                modifier = Modifier
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(bg)
                    .border(1.dp, c.outline, CircleShape)
                    .clickable(role = Role.Button, onClick = onClick)
                    .semantics { this.selected = selected }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
        Box(Modifier.size(8.dp).clip(CircleShape).background(bg).border(1.dp, c.outline, CircleShape))
    }
}
