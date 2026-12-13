package com.example.homie.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.domain.Listing
import com.example.homie.domain.Match
import com.example.homie.domain.Operation
import com.example.homie.ui.HomieViewModel
import com.example.homie.ui.Route
import com.example.homie.ui.components.Avatar
import com.example.homie.ui.components.FavoriteButton
import com.example.homie.ui.components.HomieIcon
import com.example.homie.ui.components.HouseIllustration
import com.example.homie.ui.components.InfoRow
import com.example.homie.ui.components.MatchBadge
import com.example.homie.ui.components.PriceText
import com.example.homie.ui.components.PrimaryButton
import com.example.homie.ui.components.RoundIconButton
import com.example.homie.ui.contactLine
import com.example.homie.ui.contactShortName
import com.example.homie.ui.dayMonth
import com.example.homie.ui.detailSubtitle
import com.example.homie.ui.isMonthly
import com.example.homie.ui.priceText
import com.example.homie.ui.reasonText
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/**
 * Mockup 3: la ficha. Explica POR QUÉ encaja contigo (cada requisito cumplido, con su ✓)
 * y permite escribir al propietario verificado sin dar el teléfono.
 * Debajo de lo que enseña el mockup se añaden la descripción, la accesibilidad (dato de primer nivel,
 * apartado 2.2) y las condiciones del anunciante.
 */
@Composable
fun ListingDetailScreen(vm: HomieViewModel, listingId: String) {
    val listing = vm.listing(listingId)
    if (listing == null) {
        LaunchedEffect(Unit) { vm.back() }
        return
    }
    val c = HomieTheme.colors
    val match = vm.matchFor(listingId)
    val saved = listingId in vm.favorites
    val scroll = rememberScrollState()
    val density = LocalDensity.current
    // Cuando la ilustración sale de pantalla, la barra de arriba se vuelve sólida
    // para que el texto no pase por debajo de los botones ni de la barra de estado.
    val solidTop by remember { derivedStateOf { scroll.value > with(density) { (HeroHeight - 100.dp).toPx() } } }

    Column(Modifier.fillMaxSize().background(c.card)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                HouseIllustration(
                    style = listing.art,
                    type = listing.type,
                    modifier = Modifier.fillMaxWidth().height(HeroHeight),
                    roofTop = 0.24f,
                    sun = true,
                )
                // La hoja blanca sube sobre la ilustración con las esquinas redondeadas, como en el mockup.
                Column(
                    Modifier
                        .offset(y = (-30).dp)
                        .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        .background(c.card)
                        .padding(horizontal = 24.dp),
                ) {
                    Spacer(Modifier.height(26.dp))
                    PriceText(priceText(listing), perMonth = listing.isMonthly(), big = true, modifier = Modifier.semantics { heading() })
                    Spacer(Modifier.height(4.dp))
                    Text(detailSubtitle(listing), style = HomieText.bodyLarge, color = c.textSecondary)
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = c.divider)
                    Stats(listing)
                    HorizontalDivider(color = c.divider)
                    Spacer(Modifier.height(22.dp))

                    if (match != null) WhyItFits(match) else NoLongerFits()

                    Spacer(Modifier.height(22.dp))
                    Contact(listing)
                    Spacer(Modifier.height(22.dp))
                    HorizontalDivider(color = c.divider)

                    SectionTitle(stringResource(R.string.detail_about))
                    Text(listing.description, style = HomieText.bodyLarge, color = c.ink)

                    SectionTitle(stringResource(R.string.detail_accessibility))
                    Accessibility(listing)

                    if (listing.operation == Operation.RENT) {
                        SectionTitle(stringResource(R.string.detail_conditions))
                        Conditions(listing, today = vm.today)
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // Botones flotantes sobre la ilustración: volver y guardar.
            Column(Modifier.fillMaxWidth().background(if (solidTop) c.card else Color.Transparent)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    RoundIconButton(R.drawable.ic_chevron_left, stringResource(R.string.cd_back), onClick = vm::back)
                    Spacer(Modifier.weight(1f))
                    FavoriteButton(saved, onToggle = { vm.toggleFavorite(listingId) }, size = 48.dp)
                }
                if (solidTop) HorizontalDivider(color = c.divider)
            }
        }

        // Barra inferior fija: «Escribir a Carmen» y guardar.
        HorizontalDivider(color = c.divider)
        Row(
            Modifier
                .fillMaxWidth()
                .background(c.card)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PrimaryButton(
                text = stringResource(R.string.detail_write, contactShortName(listing)),
                onClick = { vm.open(Route.Chat(listingId)) },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(14.dp))
            val label = stringResource(if (saved) R.string.cd_unsave else R.string.cd_save)
            Box(
                Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, c.outline, RoundedCornerShape(16.dp))
                    .toggleable(value = saved, role = Role.Switch, onValueChange = { vm.toggleFavorite(listingId) })
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                HomieIcon(
                    if (saved) R.drawable.ic_heart_filled else R.drawable.ic_heart,
                    tint = if (saved) c.accent else c.ink,
                )
            }
        }
    }
}

private val HeroHeight = 300.dp

/** «2 habitaciones · 1 baño · 70 m² superficie · C energía». */
@Composable
private fun Stats(l: Listing) {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Stat(l.bedrooms.toString(), pluralStringResource(R.plurals.stat_rooms, l.bedrooms))
        Stat(l.bathrooms.toString(), pluralStringResource(R.plurals.stat_baths, l.bathrooms))
        Stat(stringResource(R.string.area_m2, l.areaM2), stringResource(R.string.stat_area))
        Stat(l.energy.toString(), stringResource(R.string.stat_energy))
    }
}

@Composable
private fun Stat(value: String, label: String) {
    val c = HomieTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(value, style = HomieText.statValue, color = c.ink)
        Text(label, style = HomieText.statLabel, color = c.textSecondary, textAlign = TextAlign.Center)
    }
}

/** La tarjeta beige de «Por qué encaja contigo» con un ✓ verde por requisito cumplido. */
@Composable
private fun WhyItFits(match: Match) {
    val c = HomieTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(c.sand)
            .padding(horizontal = 20.dp, vertical = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.why_title),
                style = HomieText.cardTitle,
                color = c.ink,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            Spacer(Modifier.width(8.dp))
            MatchBadge(match.score, short = true)
        }
        Spacer(Modifier.height(10.dp))
        match.reasons.forEach { reason ->
            Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(26.dp).clip(CircleShape).background(c.check),
                    contentAlignment = Alignment.Center,
                ) {
                    HomieIcon(R.drawable.ic_check, tint = androidx.compose.ui.graphics.Color.White, size = 18.dp)
                }
                Spacer(Modifier.width(14.dp))
                Text(reasonText(reason), style = HomieText.bodyLarge, color = c.ink)
            }
        }
    }
}

@Composable
private fun NoLongerFits() {
    val c = HomieTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(c.sand)
            .padding(20.dp),
    ) {
        Text(stringResource(R.string.why_not_title), style = HomieText.cardTitle, color = c.ink)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.why_not_body), style = HomieText.body, color = c.textSecondary)
    }
}

/** «CR · Carmen R. · Identidad verificada. Suele responder en 2 horas.» */
@Composable
private fun Contact(l: Listing) {
    val c = HomieTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Avatar(l.contactName, size = 56.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(l.contactName, style = HomieText.cardTitle.copy(fontSize = HomieText.bodyLarge.fontSize * 1.1f), color = c.ink)
            Text(contactLine(l), style = HomieText.body, color = c.textSecondary)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val c = HomieTheme.colors
    Spacer(Modifier.height(24.dp))
    Text(text, style = HomieText.cardTitle, color = c.ink, modifier = Modifier.semantics { heading() })
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun Accessibility(l: Listing) {
    val c = HomieTheme.colors
    val yes = stringResource(R.string.yes)
    val no = stringResource(R.string.no)
    Column {
        InfoRow(stringResource(R.string.acc_elevator), if (l.elevator) yes else no)
        HorizontalDivider(color = c.divider)
        InfoRow(
            stringResource(R.string.acc_floor),
            if (l.floor == 0) stringResource(R.string.acc_floor_ground) else stringResource(R.string.acc_floor_n, l.floor),
        )
        HorizontalDivider(color = c.divider)
        InfoRow(stringResource(R.string.acc_doors), stringResource(R.string.acc_doors_cm, l.doorWidthCm))
        HorizontalDivider(color = c.divider)
        InfoRow(stringResource(R.string.acc_bath), if (l.adaptedBathroom) yes else no)
        HorizontalDivider(color = c.divider)
        InfoRow(stringResource(R.string.acc_parking), if (l.parking) yes else no)
    }
}

@Composable
private fun Conditions(l: Listing, today: java.time.LocalDate) {
    val c = HomieTheme.colors
    val yes = stringResource(R.string.yes)
    val no = stringResource(R.string.no)
    Column {
        InfoRow(
            stringResource(R.string.cond_dogs),
            when {
                !l.dogsAllowed -> no
                l.maxDogKg != null -> stringResource(R.string.cond_dogs_kg, l.maxDogKg)
                else -> yes
            },
        )
        HorizontalDivider(color = c.divider)
        InfoRow(stringResource(R.string.cond_cats), if (l.catsAllowed) yes else no)
        HorizontalDivider(color = c.divider)
        InfoRow(stringResource(R.string.cond_deposit), pluralStringResource(R.plurals.months_count, l.depositMonths, l.depositMonths))
        HorizontalDivider(color = c.divider)
        InfoRow(
            stringResource(R.string.cond_available),
            if (l.availableFrom.isAfter(today)) dayMonth(l.availableFrom) else stringResource(R.string.cond_now),
        )
    }
}
