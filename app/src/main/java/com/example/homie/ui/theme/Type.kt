package com.example.homie.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Tipografía base de Material 3 (fuente del sistema). */
val HomieTypography = Typography()

/**
 * Estilos de texto de Homie (apartado 1.4 del proyecto):
 * - Títulos, precios y «Por qué encaja contigo»: serif de trazo muy grueso, del estilo de Cooper Black.
 *   Cooper Black es una fuente comercial, así que se usa la serif del sistema en su peso más grueso.
 * - Resto de la app: sin serifa, sencilla y muy legible en pantallas pequeñas y para personas con baja visión.
 *
 * Todo en sp: crece con el tamaño de letra del sistema (accesibilidad WCAG 2.2 AA).
 * El color se pone en cada uso (cambia entre modo claro y oscuro).
 */
object HomieText {
    private val serif = FontFamily.Serif
    private val sans = FontFamily.Default

    /** «Hola, Laura» y «23 viviendas encajan contigo». */
    val display = TextStyle(fontFamily = serif, fontWeight = FontWeight.Black, fontSize = 28.sp, lineHeight = 32.sp)

    /** Precio grande de la ficha («850 €»). */
    val priceLarge = TextStyle(fontFamily = serif, fontWeight = FontWeight.Black, fontSize = 28.sp, lineHeight = 32.sp)

    /** Precio de las tarjetas. */
    val price = TextStyle(fontFamily = serif, fontWeight = FontWeight.Black, fontSize = 23.sp, lineHeight = 28.sp)

    /** «Por qué encaja contigo» y títulos de las secciones de la ficha. */
    val cardTitle = TextStyle(fontFamily = serif, fontWeight = FontWeight.Black, fontSize = 19.sp, lineHeight = 24.sp)

    /** «¿Dónde quieres vivir?», «Presupuesto máximo»... */
    val sectionLabel = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp)

    val body = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp)
    val bodyLarge = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp)
    val bodySmall = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp)
    val bodyStrong = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp)

    /** Texto de los chips («Las Palmas de G.C.», «Un perro»). */
    val chip = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 20.sp)

    /** Etiquetas verdes y azules de las tarjetas. */
    val tag = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 18.sp)

    /** «Encaja al 98 %». */
    val badge = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp)

    val button = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 22.sp)

    /** Número de las cifras de la ficha («2», «70 m²»). */
    val statValue = TextStyle(fontFamily = sans, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp)
    val statLabel = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp)

    val navLabel = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
}
