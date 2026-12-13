package com.example.homie.data

import com.example.homie.domain.Matcher
import com.example.homie.domain.Operation
import com.example.homie.domain.Requirements
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Comprueba que los datos de ejemplo reproducen EXACTAMENTE los mockups, sea cual sea el día de hoy. */
class SampleListingsTest {

    private fun check(today: LocalDate) {
        val base = Matcher.defaultMoveIn(today)
        val listings = SampleListings.all(base)
        val matches = Matcher.match(listings, Requirements(moveIn = base), today)

        assertEquals("«23 viviendas encajan contigo»", 23, matches.size)

        val first = matches[0]
        assertEquals("gc-guanarteme-1", first.listing.id)
        assertEquals(850, first.listing.price)
        assertEquals(98, first.score)
        assertEquals("Carmen R.", first.listing.contactName)

        val second = matches[1]
        assertEquals("gc-jinamar-1", second.listing.id)
        assertEquals(790, second.listing.price)
        assertEquals(94, second.score)
    }

    @Test fun mockupHoy() = check(LocalDate.of(2026, 12, 11))

    @Test fun mockupOtroDia() = check(LocalDate.of(2027, 6, 30))

    @Test fun idsUnicos() {
        val all = SampleListings.all(LocalDate.of(2027, 2, 1))
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test fun hayViviendasEnVenta() {
        val today = LocalDate.of(2026, 12, 11)
        val base = Matcher.defaultMoveIn(today)
        val req = Requirements(operation = Operation.BUY, maxBudget = 200_000, moveIn = base)
        assertTrue(Matcher.match(SampleListings.all(base), req, today).isNotEmpty())
    }
}
