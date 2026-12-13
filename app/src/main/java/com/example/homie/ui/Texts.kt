package com.example.homie.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.example.homie.R
import com.example.homie.domain.DepositLimit
import com.example.homie.domain.Listing
import com.example.homie.domain.LivesWith
import com.example.homie.domain.MatchReason
import com.example.homie.domain.Need
import com.example.homie.domain.Requirements
import com.example.homie.domain.Operation
import com.example.homie.domain.PropertyType
import com.example.homie.domain.Publisher
import com.example.homie.domain.SpanishFormat
import com.example.homie.ui.components.TagKind
import java.time.LocalDate

/*
 * Textos que se montan a partir de los datos (títulos de las viviendas, motivos del matching, fechas...).
 * Todas las palabras salen de strings.xml; aquí solo se combinan.
 */

/** «1 de febrero». */
@Composable
@ReadOnlyComposable
fun dayMonth(date: LocalDate): String =
    stringResource(R.string.date_day_month, date.dayOfMonth, stringArrayResource(R.array.months_full)[date.monthValue - 1])

/** «Febrero» (chips de la fecha de entrada). */
@Composable
@ReadOnlyComposable
fun monthName(date: LocalDate): String = stringArrayResource(R.array.months_capitalized)[date.monthValue - 1]

/** «Piso de 2 habitaciones», «Estudio», «Casa de 3 habitaciones». */
@Composable
@ReadOnlyComposable
fun listingTitle(l: Listing): String {
    val type = stringResource(
        when (l.type) {
            PropertyType.FLAT -> R.string.type_flat
            PropertyType.PENTHOUSE -> R.string.type_penthouse
            PropertyType.STUDIO -> R.string.type_studio
            PropertyType.HOUSE -> R.string.type_house
        },
    )
    if (l.bedrooms == 0) return type
    return stringResource(R.string.listing_title, type, pluralStringResource(R.plurals.bedrooms, l.bedrooms, l.bedrooms))
}

/** Ubicación corta de las tarjetas: «Guanarteme» (en la capital basta el barrio) o «Jinámar, Telde». */
@Composable
@ReadOnlyComposable
fun shortLocation(l: Listing): String =
    if (l.zone.capital) l.neighborhood else stringResource(R.string.location_with_town, l.neighborhood, l.zone.label)

/** «Piso de 2 habitaciones, Guanarteme» (tarjeta del mockup 2). */
@Composable
@ReadOnlyComposable
fun cardSubtitle(l: Listing): String = stringResource(R.string.listing_card_subtitle, listingTitle(l), shortLocation(l))

/** «Piso de 2 habitaciones en Guanarteme, Las Palmas de G.C.» (ficha del mockup 3). */
@Composable
@ReadOnlyComposable
fun detailSubtitle(l: Listing): String = stringResource(
    R.string.listing_detail_subtitle,
    listingTitle(l),
    stringResource(R.string.location_with_town, l.neighborhood, l.zone.label),
)

/** Precio («850 €»); [perMonth] dice si hay que añadir «al mes». */
fun priceText(l: Listing): String = SpanishFormat.euros(l.price)
fun Listing.isMonthly(): Boolean = operation == Operation.RENT

/** Nombre corto para el botón «Escribir a Carmen» (las inmobiliarias van enteras). */
fun contactShortName(l: Listing): String =
    if (l.publisher == Publisher.OWNER) l.contactName.substringBefore(' ') else l.contactName

/** Etiquetas de las tarjetas, en el orden del mockup: primero las verdes y luego la azul de verificación. */
@Composable
@ReadOnlyComposable
fun listingTags(l: Listing): List<Pair<String, TagKind>> = buildList {
    if (l.operation == Operation.RENT && l.dogsAllowed) add(stringResource(R.string.tag_dogs) to TagKind.GREEN)
    if (l.operation == Operation.RENT && l.catsAllowed && !l.dogsAllowed) add(stringResource(R.string.tag_cats) to TagKind.GREEN)
    when {
        l.elevator -> add(stringResource(R.string.tag_elevator) to TagKind.GREEN)
        l.floor == 0 -> add(stringResource(R.string.tag_ground) to TagKind.GREEN)
    }
    if (l.adaptedBathroom) add(stringResource(R.string.tag_bath) to TagKind.GREEN)
    if (l.parking) add(stringResource(R.string.tag_parking) to TagKind.GREEN)
    add(
        stringResource(if (l.publisher == Publisher.OWNER) R.string.tag_owner_verified else R.string.tag_agency_verified) to TagKind.BLUE,
    )
}

/** Texto de cada motivo de «Por qué encaja contigo». */
@Composable
@ReadOnlyComposable
fun reasonText(r: MatchReason): String = when (r) {
    is MatchReason.WithinBudget -> stringResource(R.string.reason_budget, SpanishFormat.euros(r.budget))
    is MatchReason.DogsAllowed -> r.maxKg?.let { stringResource(R.string.reason_dogs_kg, it) } ?: stringResource(R.string.reason_dogs)
    MatchReason.CatsAllowed -> stringResource(R.string.reason_cats)
    is MatchReason.RoomForKids -> pluralStringResource(R.plurals.reason_kids, r.bedrooms, r.bedrooms)
    MatchReason.HasElevator -> stringResource(R.string.reason_elevator)
    MatchReason.GroundFloor -> stringResource(R.string.reason_ground)
    MatchReason.AdaptedBathroom -> stringResource(R.string.reason_bath)
    is MatchReason.Deposit -> pluralStringResource(R.plurals.reason_deposit, r.months, r.months)
    is MatchReason.AvailableFrom -> stringResource(R.string.reason_available, dayMonth(r.date))
    MatchReason.AvailableNow -> stringResource(R.string.reason_available_now)
}

/**
 * Resumen de los requisitos en chips cortos, en el orden del mockup 2:
 * «Hasta 900 €», «Con perro», «Ascensor», «Fianza de 1 mes»... y después zonas y fecha.
 */
@Composable
@ReadOnlyComposable
fun requirementChips(req: Requirements): List<String> = buildList {
    add(stringResource(R.string.chip_budget, SpanishFormat.euros(req.maxBudget)))
    if (LivesWith.DOG in req.livesWith) add(stringResource(R.string.chip_dog))
    if (LivesWith.CAT in req.livesWith) add(stringResource(R.string.chip_cat))
    if (LivesWith.KIDS in req.livesWith) add(stringResource(R.string.chip_kids))
    if (Need.ELEVATOR in req.needs) add(stringResource(R.string.need_elevator))
    if (Need.GROUND_FLOOR in req.needs) add(stringResource(R.string.need_ground))
    if (Need.ADAPTED_BATH in req.needs) add(stringResource(R.string.need_bath))
    if (req.operation == Operation.RENT) {
        add(
            stringResource(
                when (req.deposit) {
                    DepositLimit.ONE -> R.string.chip_deposit_one
                    DepositLimit.TWO -> R.string.chip_deposit_two
                    DepositLimit.MORE -> R.string.chip_deposit_more
                },
            ),
        )
    }
    if (req.zones.isEmpty()) add(stringResource(R.string.chip_all_zones)) else req.zones.forEach { add(it.label) }
    req.moveIn?.let { add(stringResource(R.string.chip_move_in, dayMonth(it))) }
}

/** «Identidad verificada. Suele responder en 2 horas.» */
@Composable
@ReadOnlyComposable
fun contactLine(l: Listing): String {
    val hours = pluralStringResource(R.plurals.hours, l.responseHours, l.responseHours)
    return stringResource(if (l.publisher == Publisher.OWNER) R.string.contact_owner_line else R.string.contact_agency_line, hours)
}
