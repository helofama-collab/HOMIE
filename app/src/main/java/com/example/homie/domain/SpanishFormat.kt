package com.example.homie.domain

/**
 * Formato de números en español, escrito a mano: los mockups agrupan los miles también en números
 * de 4 cifras («1.500 €»), cosa que el formato nativo de Android para «es» NO hace.
 */
object SpanishFormat {

    /** Espacio duro: el símbolo «€» o «%» nunca se queda solo en la línea siguiente. */
    const val NBSP = ' '

    /** 1500 → «1.500»; 250000 → «250.000»; -1200 → «-1.200». */
    fun thousands(value: Int): String {
        val digits = kotlin.math.abs(value.toLong()).toString()
        val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
        return if (value < 0) "-$grouped" else grouped
    }

    /** 900 → «900 €»; 1500 → «1.500 €». */
    fun euros(value: Int): String = "${thousands(value)}$NBSP€"

    /** 4.99 → «4,99 €». */
    fun eurosWithCents(cents: Int): String =
        "${thousands(cents / 100)},${(cents % 100).toString().padStart(2, '0')}$NBSP€"

    /** 98 → «98 %» (en español, con espacio antes del signo). */
    fun percent(value: Int): String = "$value$NBSP%"

    /** Iniciales para el avatar: «Carmen R.» → «CR»; «Inmobiliaria Atlántico» → «IA». */
    fun initials(name: String): String =
        name.split(' ', '.')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}
