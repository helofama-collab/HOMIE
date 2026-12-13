package com.example.homie.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SpanishFormatTest {

    private val nb = SpanishFormat.NBSP

    @Test fun milesConPunto() {
        assertEquals("0", SpanishFormat.thousands(0))
        assertEquals("900", SpanishFormat.thousands(900))
        assertEquals("1.500", SpanishFormat.thousands(1_500))
        assertEquals("250.000", SpanishFormat.thousands(250_000))
        assertEquals("1.000.000", SpanishFormat.thousands(1_000_000))
        assertEquals("-1.200", SpanishFormat.thousands(-1_200))
    }

    @Test fun euros() {
        assertEquals("900${nb}€", SpanishFormat.euros(900))
        assertEquals("1.500${nb}€", SpanishFormat.euros(1_500))
        assertEquals("4,99${nb}€", SpanishFormat.eurosWithCents(499))
        assertEquals("29,00${nb}€", SpanishFormat.eurosWithCents(2_900))
    }

    @Test fun porcentajeConEspacio() {
        assertEquals("98${nb}%", SpanishFormat.percent(98))
    }

    @Test fun iniciales() {
        assertEquals("CR", SpanishFormat.initials("Carmen R."))
        assertEquals("IA", SpanishFormat.initials("Inmobiliaria Atlántico"))
        assertEquals("L", SpanishFormat.initials("Laura"))
    }
}
