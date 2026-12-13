package com.example.homie.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Un motivo por el que la vivienda encaja. La interfaz lo convierte en texto («Tiene ascensor»). */
sealed interface MatchReason {
    data class WithinBudget(val budget: Int, val operation: Operation) : MatchReason
    data class DogsAllowed(val maxKg: Int?) : MatchReason
    data object CatsAllowed : MatchReason
    data class RoomForKids(val bedrooms: Int) : MatchReason
    data object HasElevator : MatchReason
    data object GroundFloor : MatchReason
    data object AdaptedBathroom : MatchReason
    data class Deposit(val months: Int) : MatchReason
    data class AvailableFrom(val date: LocalDate) : MatchReason
    data object AvailableNow : MatchReason
}

/** Resultado del matching de UNA vivienda: porcentaje de afinidad y por qué encaja. */
data class Match(
    val listing: Listing,
    val score: Int,
    val reasons: List<MatchReason>,
)

/**
 * El «sistema de matching» de Homie (apartados 1.2 y 2.3 del proyecto).
 *
 * Funciona en dos pasos:
 * 1. **Filtro duro**: una vivienda que incumple CUALQUIER requisito no se muestra nunca
 *    («si tienes perro, nunca verás un piso que no admite perros»).
 * 2. **Afinidad (50–100 %)**: entre las que encajan, se ordena por lo bien que encajan.
 *    Parte de 100 y resta puntos por:
 *    - **Precio**: cuanto más cerca del máximo, menos margen. 0 puntos hasta el 75 % del presupuesto,
 *      luego `redondeo((precio/presupuesto − 0,75) × 10)` → como mucho 3 puntos.
 *    - **Espera**: si la vivienda queda libre DESPUÉS de la fecha en la que quieres entrar,
 *      1 punto por cada semana (o parte) de espera, como mucho 6.
 *
 * Matching justo (apartado 2.2): solo se usan los criterios que la persona declara (presupuesto, zona,
 * convivientes, accesibilidad, fianza y fecha). Nunca se puntúa a la persona ni se usan datos sensibles.
 */
object Matcher {

    const val MIN_SCORE = 50

    fun match(listings: List<Listing>, req: Requirements, today: LocalDate): List<Match> =
        listings
            .mapNotNull { evaluate(it, req, today) }
            .sortedWith(compareByDescending<Match> { it.score }.thenBy { it.listing.price }.thenBy { it.listing.id })

    /** Devuelve null si la vivienda NO encaja (incumple algún requisito). */
    fun evaluate(listing: Listing, req: Requirements, today: LocalDate): Match? {
        if (!passesAllButBudget(listing, req)) return null
        if (listing.price > req.maxBudget) return null

        val reasons = buildList {
            add(MatchReason.WithinBudget(req.maxBudget, req.operation))
            // Al comprar, la vivienda será tuya: las mascotas no dependen de ningún propietario.
            if (req.operation == Operation.RENT) {
                if (LivesWith.DOG in req.livesWith) add(MatchReason.DogsAllowed(listing.maxDogKg))
                if (LivesWith.CAT in req.livesWith) add(MatchReason.CatsAllowed)
            }
            if (LivesWith.KIDS in req.livesWith) add(MatchReason.RoomForKids(listing.bedrooms))
            if (Need.ELEVATOR in req.needs || Need.GROUND_FLOOR in req.needs) {
                add(if (listing.elevator && Need.GROUND_FLOOR !in req.needs) MatchReason.HasElevator else MatchReason.GroundFloor)
            }
            if (Need.ADAPTED_BATH in req.needs) add(MatchReason.AdaptedBathroom)
            if (req.operation == Operation.RENT) add(MatchReason.Deposit(listing.depositMonths))
            add(if (listing.availableFrom.isAfter(today)) MatchReason.AvailableFrom(listing.availableFrom) else MatchReason.AvailableNow)
        }
        return Match(listing, score(listing, req, today), reasons)
    }

    /** Porcentaje de afinidad (solo tiene sentido para viviendas que ya encajan). */
    fun score(listing: Listing, req: Requirements, today: LocalDate): Int =
        (100 - pricePenalty(listing.price, req.maxBudget) - waitPenalty(listing.availableFrom, req.moveIn, today))
            .coerceIn(MIN_SCORE, 100)

    fun pricePenalty(price: Int, budget: Int): Int {
        if (budget <= 0) return 3
        val ratio = price.toDouble() / budget
        if (ratio <= 0.75) return 0
        return ((ratio - 0.75) * 10).roundToInt().coerceIn(0, 3)
    }

    fun waitPenalty(availableFrom: LocalDate, moveIn: LocalDate?, today: LocalDate): Int {
        val wanted = maxOf(moveIn ?: today, today)
        val daysLate = ChronoUnit.DAYS.between(wanted, availableFrom)
        if (daysLate <= 0) return 0
        return ceil(daysLate / 7.0).toInt().coerceAtMost(6)
    }

    /**
     * Si no encaja ninguna vivienda (o muy pocas), sugiere el presupuesto mínimo con el que encajaría al menos
     * una vivienda más, sin tocar el resto de requisitos. null si subir el presupuesto no ayuda.
     */
    fun budgetSuggestion(listings: List<Listing>, req: Requirements): Int? {
        val range = BudgetRange.forOperation(req.operation)
        return listings
            .filter { passesAllButBudget(it, req) && it.price > req.maxBudget }
            .minOfOrNull { it.price }
            ?.let { price -> (range.min..range.max step range.step).firstOrNull { it >= price } }
    }

    private fun passesAllButBudget(l: Listing, req: Requirements): Boolean {
        if (l.operation != req.operation) return false
        if (req.zones.isNotEmpty() && l.zone !in req.zones) return false
        if (req.operation == Operation.RENT) {
            if (LivesWith.DOG in req.livesWith && !l.dogsAllowed) return false
            if (LivesWith.CAT in req.livesWith && !l.catsAllowed) return false
            val maxDeposit = req.deposit.maxMonths
            if (maxDeposit != null && l.depositMonths > maxDeposit) return false
        }
        if (LivesWith.KIDS in req.livesWith && l.bedrooms < 2) return false
        if (Need.ELEVATOR in req.needs && !l.stepFree) return false
        if (Need.GROUND_FLOOR in req.needs && l.floor != 0) return false
        if (Need.ADAPTED_BATH in req.needs && !l.adaptedBathroom) return false
        return true
    }

    /** Fecha por defecto para «¿Cuándo quieres entrar?»: el día 1 del mes siguiente al próximo (11 dic → 1 feb). */
    fun defaultMoveIn(today: LocalDate): LocalDate = today.withDayOfMonth(1).plusMonths(2)
}
