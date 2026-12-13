package com.example.homie.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MatcherTest {

    private val today = LocalDate.of(2026, 12, 11)
    private val feb1 = LocalDate.of(2027, 2, 1)

    private fun listing(
        price: Int = 850,
        zone: Zone = Zone.LAS_PALMAS,
        operation: Operation = Operation.RENT,
        floor: Int = 3,
        elevator: Boolean = true,
        dogs: Boolean = true,
        maxDogKg: Int? = null,
        cats: Boolean = true,
        bedrooms: Int = 2,
        adapted: Boolean = false,
        deposit: Int = 1,
        available: LocalDate = feb1,
    ) = Listing(
        id = "x", operation = operation, type = PropertyType.FLAT, zone = zone, neighborhood = "Guanarteme",
        price = price, bedrooms = bedrooms, bathrooms = 1, areaM2 = 70, floor = floor, energy = 'C',
        elevator = elevator, adaptedBathroom = adapted, parking = false, doorWidthCm = 80,
        dogsAllowed = dogs, maxDogKg = maxDogKg, catsAllowed = cats, depositMonths = deposit,
        availableFrom = available, publisher = Publisher.OWNER, contactName = "Carmen R.", responseHours = 2,
        lat = 0.0, lon = 0.0, art = ArtStyle.COAST_ORANGE, description = "",
    )

    private val laura = Requirements(moveIn = feb1)

    // ── Filtro duro ─────────────────────────────────────────────────────────────

    @Test fun encajaConLosRequisitosDelMockup() {
        assertNotNull(Matcher.evaluate(listing(), laura, today))
    }

    @Test fun conPerroNuncaVesUnPisoQueNoAdmitePerros() {
        assertNull(Matcher.evaluate(listing(dogs = false), laura, today))
    }

    @Test fun conGatoHaceFaltaQueAdmitaGatos() {
        val req = laura.copy(livesWith = setOf(LivesWith.CAT))
        assertNull(Matcher.evaluate(listing(cats = false), req, today))
        assertNotNull(Matcher.evaluate(listing(cats = true, dogs = false), req, today))
    }

    @Test fun conNinosHacenFaltaAlMenosDosHabitaciones() {
        val req = laura.copy(livesWith = setOf(LivesWith.KIDS))
        assertNull(Matcher.evaluate(listing(bedrooms = 1), req, today))
        assertNotNull(Matcher.evaluate(listing(bedrooms = 2), req, today))
    }

    @Test fun porEncimaDelPresupuestoNoEncaja() {
        assertNull(Matcher.evaluate(listing(price = 901), laura, today))
        assertNotNull(Matcher.evaluate(listing(price = 900), laura, today))
    }

    @Test fun fueraDeLasZonasElegidasNoEncaja() {
        assertNull(Matcher.evaluate(listing(zone = Zone.ARUCAS), laura, today))
    }

    @Test fun sinZonasElegidasValeCualquierZona() {
        assertNotNull(Matcher.evaluate(listing(zone = Zone.ARONA), laura.copy(zones = emptyList()), today))
    }

    @Test fun ascensorSeCumpleConAscensorOPlantaBaja() {
        assertNull(Matcher.evaluate(listing(elevator = false, floor = 2), laura, today))
        val bajo = Matcher.evaluate(listing(elevator = false, floor = 0), laura, today)
        assertNotNull(bajo)
        assertTrue(MatchReason.GroundFloor in bajo!!.reasons)
    }

    @Test fun plantaBajaExigePlantaBaja() {
        val req = laura.copy(needs = setOf(Need.GROUND_FLOOR))
        assertNull(Matcher.evaluate(listing(floor = 1), req, today))
        assertNotNull(Matcher.evaluate(listing(floor = 0), req, today))
    }

    @Test fun banoAdaptadoExigeBanoAdaptado() {
        val req = laura.copy(needs = setOf(Need.ADAPTED_BATH))
        assertNull(Matcher.evaluate(listing(adapted = false), req, today))
        assertNotNull(Matcher.evaluate(listing(adapted = true), req, today))
    }

    @Test fun fianza() {
        assertNull(Matcher.evaluate(listing(deposit = 2), laura, today))
        assertNotNull(Matcher.evaluate(listing(deposit = 2), laura.copy(deposit = DepositLimit.TWO), today))
        assertNotNull(Matcher.evaluate(listing(deposit = 4), laura.copy(deposit = DepositLimit.MORE), today))
    }

    @Test fun alquilerYCompraNoSeMezclan() {
        assertNull(Matcher.evaluate(listing(operation = Operation.BUY), laura, today))
    }

    @Test fun alComprarLasMascotasYLaFianzaNoCuentan() {
        val req = laura.copy(operation = Operation.BUY, maxBudget = 200_000)
        val match = Matcher.evaluate(listing(operation = Operation.BUY, price = 185_000, dogs = false, deposit = 0), req, today)
        assertNotNull(match)
        assertTrue(match!!.reasons.none { it is MatchReason.DogsAllowed || it is MatchReason.Deposit })
    }

    // ── Motivos («Por qué encaja contigo») ──────────────────────────────────────

    @Test fun motivosEnElOrdenDelMockup() {
        val match = Matcher.evaluate(listing(maxDogKg = 20), laura, today)!!
        assertEquals(
            listOf(
                MatchReason.WithinBudget(900, Operation.RENT),
                MatchReason.DogsAllowed(20),
                MatchReason.HasElevator,
                MatchReason.Deposit(1),
                MatchReason.AvailableFrom(feb1),
            ),
            match.reasons,
        )
    }

    @Test fun siYaEstaLibreDiceDisponibleYa() {
        val match = Matcher.evaluate(listing(available = today.minusDays(3)), laura, today)!!
        assertTrue(MatchReason.AvailableNow in match.reasons)
    }

    // ── Afinidad ────────────────────────────────────────────────────────────────

    @Test fun penalizacionPorPrecio() {
        assertEquals(0, Matcher.pricePenalty(600, 900))
        assertEquals(0, Matcher.pricePenalty(675, 900))
        assertEquals(1, Matcher.pricePenalty(790, 900))
        assertEquals(2, Matcher.pricePenalty(850, 900))
        assertEquals(3, Matcher.pricePenalty(900, 900))
    }

    @Test fun penalizacionPorEspera() {
        assertEquals(0, Matcher.waitPenalty(feb1, feb1, today))
        assertEquals(0, Matcher.waitPenalty(feb1.minusDays(10), feb1, today))
        assertEquals(1, Matcher.waitPenalty(feb1.plusDays(1), feb1, today))
        assertEquals(5, Matcher.waitPenalty(feb1.plusDays(30), feb1, today))
        assertEquals(6, Matcher.waitPenalty(feb1.plusDays(300), feb1, today))
    }

    @Test fun loAntesPosibleCuentaDesdeHoy() {
        assertEquals(0, Matcher.waitPenalty(today, null, today))
        assertEquals(1, Matcher.waitPenalty(today.plusDays(7), null, today))
    }

    @Test fun losPorcentajesDelMockup() {
        assertEquals(98, Matcher.score(listing(price = 850), laura, today))
        assertEquals(94, Matcher.score(listing(price = 790, available = feb1.plusDays(30)), laura, today))
    }

    @Test fun ordenaPorAfinidadYLuegoPorPrecio() {
        val a = listing(price = 880).copy(id = "a")
        val b = listing(price = 850).copy(id = "b")
        val c = listing(price = 600).copy(id = "c")
        assertEquals(listOf("c", "b", "a"), Matcher.match(listOf(a, b, c), laura, today).map { it.listing.id })
    }

    // ── Sugerencia cuando no encaja nada ────────────────────────────────────────

    @Test fun sugierePresupuestoRedondeadoAlPasoDelControl() {
        val caro = listing(price = 980)
        assertEquals(1_000, Matcher.budgetSuggestion(listOf(caro), laura))
    }

    @Test fun noSugierePresupuestoSiElProblemaEsOtro() {
        assertNull(Matcher.budgetSuggestion(listOf(listing(price = 980, dogs = false)), laura))
    }

    @Test fun fechaDeEntradaPorDefecto() {
        assertEquals(feb1, Matcher.defaultMoveIn(today))
        assertEquals(LocalDate.of(2027, 3, 1), Matcher.defaultMoveIn(LocalDate.of(2027, 1, 31)))
    }

    @Test fun rangoDePresupuestoRedondeaAlPaso() {
        assertEquals(900, BudgetRange.RENT.clamp(910))
        assertEquals(950, BudgetRange.RENT.clamp(930))
        assertEquals(400, BudgetRange.RENT.clamp(100))
        assertEquals(1_500, BudgetRange.RENT.clamp(9_000))
    }
}
