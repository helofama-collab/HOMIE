package com.example.homie.domain

import java.time.LocalDate

/*
 * Modelo de datos de Homie. Es Kotlin puro (sin android.*), así que se prueba con tests unitarios normales.
 * Los nombres de lugares son DATOS (no textos de la interfaz), por eso pueden vivir aquí.
 */

/** ¿Alquilar o comprar? (selector superior de la pantalla de requisitos). */
enum class Operation { RENT, BUY }

enum class Island(val label: String) {
    GRAN_CANARIA("Gran Canaria"),
    TENERIFE("Tenerife"),
}

/**
 * Municipios donde Homie tiene viviendas (piloto en Las Palmas de G.C. y Santa Cruz de Tenerife, apartado 6.2).
 * [capital]: en las tarjetas basta con el barrio («Guanarteme»); en el resto se añade el municipio («Jinámar, Telde»).
 */
enum class Zone(val label: String, val island: Island, val capital: Boolean = false) {
    LAS_PALMAS("Las Palmas de G.C.", Island.GRAN_CANARIA, capital = true),
    TELDE("Telde", Island.GRAN_CANARIA),
    ARUCAS("Arucas", Island.GRAN_CANARIA),
    SANTA_LUCIA("Santa Lucía de Tirajana", Island.GRAN_CANARIA),
    AGUIMES("Agüimes", Island.GRAN_CANARIA),
    INGENIO("Ingenio", Island.GRAN_CANARIA),
    SAN_BARTOLOME("San Bartolomé de Tirajana", Island.GRAN_CANARIA),
    GALDAR("Gáldar", Island.GRAN_CANARIA),
    SANTA_CRUZ_TF("Santa Cruz de Tenerife", Island.TENERIFE, capital = true),
    LA_LAGUNA("La Laguna", Island.TENERIFE),
    ARONA("Arona", Island.TENERIFE),
    ;

    companion object {
        /** Las tres zonas que el mockup muestra siempre como chips. */
        val featured = listOf(LAS_PALMAS, TELDE, ARUCAS)
    }
}

/** «Vivo con». */
enum class LivesWith { DOG, CAT, KIDS }

/** «Necesito» (accesibilidad, dato de primer nivel según la RSC del proyecto). */
enum class Need { ELEVATOR, GROUND_FLOOR, ADAPTED_BATH }

/** «Fianza que puedo pagar». [maxMonths] = null significa «sin límite». */
enum class DepositLimit(val maxMonths: Int?) { ONE(1), TWO(2), MORE(null) }

/** ¿Quién publica? Todos están verificados: Homie comprueba la identidad (documento y selfie). */
enum class Publisher { OWNER, AGENCY }

enum class PropertyType { FLAT, PENTHOUSE, STUDIO, HOUSE }

/** Estilo del dibujo de la vivienda (colores y forma). Los usa `ui/components/HouseIllustration.kt`. */
enum class ArtStyle { COAST_ORANGE, MINT_BLUE, SUNSET, NAVY, GARDEN }

data class Listing(
    val id: String,
    val operation: Operation,
    val type: PropertyType,
    val zone: Zone,
    val neighborhood: String,
    /** Alquiler: euros al mes. Compra: precio total en euros. */
    val price: Int,
    val bedrooms: Int,
    val bathrooms: Int,
    val areaM2: Int,
    /** 0 = planta baja. */
    val floor: Int,
    /** Letra de la etiqueta energética (obligatoria en los anuncios, RD 390/2021). */
    val energy: Char,
    val elevator: Boolean,
    val adaptedBathroom: Boolean,
    val parking: Boolean,
    val doorWidthCm: Int,
    val dogsAllowed: Boolean,
    /** Peso máximo del perro que acepta el propietario; null = cualquier tamaño. */
    val maxDogKg: Int? = null,
    val catsAllowed: Boolean,
    /** Meses de fianza (solo alquiler). */
    val depositMonths: Int,
    val availableFrom: LocalDate,
    val publisher: Publisher,
    val contactName: String,
    val responseHours: Int,
    val lat: Double,
    val lon: Double,
    val art: ArtStyle,
    val description: String,
) {
    /** Sin escaleras: planta baja o con ascensor. */
    val stepFree: Boolean get() = floor == 0 || elevator
}

/** Requisitos del usuario: lo que se elige en la primera pantalla (y se guarda en el perfil). */
data class Requirements(
    val operation: Operation = Operation.RENT,
    /** Zonas elegidas, en el orden en que se eligieron. Vacío = cualquier zona. */
    val zones: List<Zone> = listOf(Zone.LAS_PALMAS, Zone.TELDE),
    val maxBudget: Int = BudgetRange.forOperation(Operation.RENT).default,
    val livesWith: Set<LivesWith> = setOf(LivesWith.DOG),
    val needs: Set<Need> = setOf(Need.ELEVATOR),
    val deposit: DepositLimit = DepositLimit.ONE,
    /** Desde cuándo quiere entrar a vivir. null = lo antes posible. */
    val moveIn: LocalDate? = null,
)

/** Límites del control de presupuesto (mockup: 400 € – 1.500 € para alquilar). */
data class BudgetRange(val min: Int, val max: Int, val step: Int, val default: Int) {
    fun clamp(value: Int): Int {
        val snapped = min + Math.round((value - min).toDouble() / step).toInt() * step
        return snapped.coerceIn(min, max)
    }

    companion object {
        val RENT = BudgetRange(min = 400, max = 1_500, step = 50, default = 900)
        val BUY = BudgetRange(min = 60_000, max = 400_000, step = 5_000, default = 200_000)
        fun forOperation(operation: Operation) = if (operation == Operation.RENT) RENT else BUY
    }
}
