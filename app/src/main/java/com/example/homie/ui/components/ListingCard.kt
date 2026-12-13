package com.example.homie.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.domain.Listing
import com.example.homie.ui.cardSubtitle
import com.example.homie.ui.isMonthly
import com.example.homie.ui.listingTags
import com.example.homie.ui.priceText
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/**
 * Tarjeta de vivienda del mockup 2: ilustración con «Encaja al 98 %» y el corazón, precio, título y etiquetas.
 * [score] = null cuando la vivienda (guardada antes) ya no encaja con los requisitos actuales.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListingCard(
    listing: Listing,
    score: Int?,
    saved: Boolean,
    onToggleSaved: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = HomieTheme.colors
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.5.dp, c.outline, shape)
            .background(c.card)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(Modifier.fillMaxWidth().height(156.dp)) {
            HouseIllustration(listing.art, listing.type, Modifier.fillMaxSize())
            if (score != null) {
                MatchBadge(score, Modifier.align(Alignment.TopStart).padding(14.dp))
            } else {
                Tag(stringResource(R.string.tag_no_longer_matches), TagKind.NEUTRAL, Modifier.align(Alignment.TopStart).padding(14.dp))
            }
            FavoriteButton(saved, onToggleSaved, Modifier.align(Alignment.TopEnd).padding(12.dp))
        }
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 18.dp)) {
            PriceText(priceText(listing), perMonth = listing.isMonthly())
            Spacer(Modifier.height(2.dp))
            Text(cardSubtitle(listing), style = HomieText.body, color = c.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listingTags(listing).forEach { (text, kind) -> Tag(text, kind) }
            }
        }
    }
}

/** Fila compacta de vivienda (mapa y cabecera del chat): miniatura, precio y ubicación. */
@Composable
fun ListingRow(
    listing: Listing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = HomieTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(c.card)
            .border(1.5.dp, c.outline, RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HouseIllustration(listing.art, listing.type, Modifier.size(width = 76.dp, height = 60.dp).clip(RoundedCornerShape(12.dp)))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            PriceText(priceText(listing), perMonth = listing.isMonthly())
            Text(cardSubtitle(listing), style = HomieText.bodySmall, color = c.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}
