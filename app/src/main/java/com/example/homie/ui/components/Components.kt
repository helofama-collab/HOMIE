package com.example.homie.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.domain.SpanishFormat
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/** Icono vectorial propio, teñido con [tint]. */
@Composable
fun HomieIcon(
    @DrawableRes id: Int,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    contentDescription: String? = null,
) {
    Icon(
        painter = painterResource(id),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint,
    )
}

/**
 * Chip seleccionable de la pantalla de requisitos: elegido = relleno azul marino con texto blanco;
 * sin elegir = blanco con borde fino. [single] = se comporta como botón de opción (fianza, fecha);
 * si no, como casilla (zonas, «Vivo con», «Necesito»).
 */
@Composable
fun SelectChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    single: Boolean = false,
) {
    val c = HomieTheme.colors
    val shape = CircleShape
    val interaction = if (single) {
        Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    } else {
        Modifier.toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
    }
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (selected) c.ink else c.card)
            .then(if (selected) Modifier else Modifier.border(1.5.dp, c.outline, shape))
            .then(interaction)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = HomieText.chip, color = if (selected) c.onInk else c.ink)
    }
}

/** Chip con borde discontinuo para añadir algo («+ Zona»). */
@Composable
fun DashedAddChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = HomieTheme.colors
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .drawBehind {
                drawRoundRect(
                    color = c.textSecondary.copy(alpha = 0.55f),
                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
                    cornerRadius = CornerRadius(size.height / 2),
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HomieIcon(R.drawable.ic_plus, tint = c.textSecondary, size = 16.dp)
        Spacer(Modifier.width(6.dp))
        Text(text = text, style = HomieText.chip, color = c.textSecondary)
    }
}

/** Chip beige de resumen de requisitos (fila superior de los resultados). */
@Composable
fun SummaryChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = HomieTheme.colors
    Box(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(CircleShape)
            .background(c.sand)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = HomieText.chip, color = c.ink, maxLines = 1)
    }
}

enum class TagKind { GREEN, BLUE, NEUTRAL }

/** Etiqueta pequeña de las tarjetas («Admite perros» en verde, «Propietario verificado» en azul). */
@Composable
fun Tag(text: String, kind: TagKind, modifier: Modifier = Modifier) {
    val c = HomieTheme.colors
    val (bg, fg) = when (kind) {
        TagKind.GREEN -> c.tagGreen to c.onTagGreen
        TagKind.BLUE -> c.tagBlue to c.onTagBlue
        TagKind.NEUTRAL -> c.sand to c.ink
    }
    Text(
        text = text,
        style = HomieText.tag,
        color = fg,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

/** Píldora amarilla «Encaja al 98 %» (o solo «98 %» si [short]). */
@Composable
fun MatchBadge(score: Int, modifier: Modifier = Modifier, short: Boolean = false) {
    val c = HomieTheme.colors
    val percent = SpanishFormat.percent(score)
    Text(
        text = if (short) percent else stringResource(R.string.match_badge, percent),
        style = HomieText.badge,
        color = c.onHighlight,
        modifier = modifier
            .clip(CircleShape)
            .background(c.highlight)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    )
}

/** Corazón de guardar: círculo blanco con el corazón vacío (azul marino) o lleno (rojo teja). */
@Composable
fun FavoriteButton(
    saved: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val c = HomieTheme.colors
    val label = stringResource(if (saved) R.string.cd_unsave else R.string.cd_save)
    Box(
        modifier = modifier
            .size(size)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .toggleable(value = saved, role = Role.Switch, onValueChange = { onToggle() })
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        HomieIcon(
            id = if (saved) R.drawable.ic_heart_filled else R.drawable.ic_heart,
            tint = if (saved) c.accent else Color(0xFF14243E),
            size = size * 0.58f,
        )
    }
}

/** Botón principal rojo teja de ancho completo («Ver las 23 viviendas que encajan», «Escribir a Carmen»). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = HomieTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .then(if (enabled) Modifier.shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = c.accent, spotColor = c.accent) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.accent,
            contentColor = c.onAccent,
            disabledContainerColor = c.track,
            disabledContentColor = c.textSecondary,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Text(text = text, style = HomieText.button, textAlign = TextAlign.Center)
    }
}

/** Botón secundario con borde (acciones de menos peso). */
@Composable
fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = HomieTheme.colors
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, c.outline, RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = HomieText.bodyStrong, color = c.ink, textAlign = TextAlign.Center)
    }
}

/** Botón cuadrado beige con icono (mapa y filtros de los resultados). */
@Composable
fun SquareIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    val c = HomieTheme.colors
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) c.ink else c.sand)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        HomieIcon(icon, tint = if (selected) c.onInk else c.ink)
    }
}

/** Botón redondo blanco con icono (volver, sobre la foto de la ficha). */
@Composable
fun RoundIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        HomieIcon(icon, tint = Color(0xFF14243E), size = size * 0.6f)
    }
}

/** Avatar redondo con iniciales («CR»). */
@Composable
fun Avatar(name: String, modifier: Modifier = Modifier, size: Dp = 52.dp) {
    val c = HomieTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(c.avatar),
        contentAlignment = Alignment.Center,
    ) {
        CapFontScale {
            Text(text = SpanishFormat.initials(name), style = HomieText.statValue, color = c.onAvatar)
        }
    }
}

/** Selector de dos opciones con fondo beige y la opción elegida en una píldora blanca (Alquilar / Comprar). */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = HomieTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(c.sand)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { i, label ->
            val selected = i == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .then(if (selected) Modifier.shadow(3.dp, RoundedCornerShape(14.dp)) else Modifier)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) c.card else Color.Transparent)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(i) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = HomieText.bodyLarge,
                    color = if (selected) c.ink else c.textSecondary,
                )
            }
        }
    }
}

/** Fila de una tabla de datos: etiqueta a la izquierda y valor a la derecha (accesibilidad, condiciones). */
@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    val c = HomieTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .semantics(mergeDescendants = true) { stateDescription = value },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = HomieText.body, color = c.textSecondary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(value, style = HomieText.bodyStrong, color = c.ink, textAlign = TextAlign.End)
    }
}

/** Estado vacío con la mascota: «Aún no has guardado ninguna vivienda»... */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val c = HomieTheme.colors
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        androidx.compose.foundation.Image(
            painter = painterResource(R.drawable.homie_mascot),
            contentDescription = null,
            modifier = Modifier.height(120.dp),
        )
        Spacer(Modifier.height(20.dp))
        Text(title, style = HomieText.cardTitle, color = c.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(body, style = HomieText.body, color = c.textSecondary, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(24.dp))
            action()
        }
    }
}

/** Precio con «al mes» pequeño detrás («850 €  al mes»). [big] = el de la ficha. */
@Composable
fun PriceText(price: String, perMonth: Boolean, modifier: Modifier = Modifier, big: Boolean = false) {
    val c = HomieTheme.colors
    val suffix = stringResource(R.string.per_month)
    Text(
        text = buildAnnotatedString {
            append(price)
            if (perMonth) {
                withStyle(
                    SpanStyle(
                        fontFamily = HomieText.body.fontFamily,
                        fontWeight = HomieText.body.fontWeight,
                        fontSize = HomieText.body.fontSize,
                        color = c.textSecondary,
                    ),
                ) { append("  $suffix") }
            }
        },
        style = if (big) HomieText.priceLarge else HomieText.price,
        color = c.ink,
        modifier = modifier,
    )
}
