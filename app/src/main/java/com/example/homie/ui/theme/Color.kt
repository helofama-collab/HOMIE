package com.example.homie.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Colores de Homie con el nombre del papel que juegan en la interfaz.
 * Los de [LightHomieColors] están MEDIDOS píxel a píxel sobre los mockups del PDF (figura 1);
 * los de [DarkHomieColors] son una adaptación propia que mantiene el mismo reparto de papeles.
 *
 * Identidad de marca (apartado 1.4): azul marino casi negro (confianza), rojo teja (hogar),
 * beige (calidez, la arena de Canarias) y amarillo (optimismo, «¡la encontré!»).
 */
@Immutable
data class HomieColors(
    /** Fondo de las pantallas. */
    val background: Color,
    /** Tarjetas, barra inferior y hoja de la ficha. */
    val card: Color,
    /** Beige de la marca: selector Alquilar/Comprar, «Por qué encaja contigo», botones cuadrados y chips de resumen. */
    val sand: Color,
    /** Azul marino: texto principal, chips elegidos, pista activa del control de presupuesto. */
    val ink: Color,
    /** Texto sobre un chip elegido (relleno de [ink]). */
    val onInk: Color,
    val textSecondary: Color,
    /** Rojo teja: botón principal, pestaña activa, corazón de guardado. */
    val accent: Color,
    val onAccent: Color,
    /** Amarillo: «Encaja al 98 %» y el sol de las ilustraciones. */
    val highlight: Color,
    val onHighlight: Color,
    /** Borde de los chips sin elegir y de las tarjetas. */
    val outline: Color,
    val divider: Color,
    /** Parte no activa del control de presupuesto. */
    val track: Color,
    /** Etiquetas verdes («Admite perros», «Ascensor»). */
    val tagGreen: Color,
    val onTagGreen: Color,
    /** Etiquetas azules («Propietario verificado»). */
    val tagBlue: Color,
    val onTagBlue: Color,
    /** Círculo de los ✓ de «Por qué encaja contigo». */
    val check: Color,
    /** Fondo del avatar con iniciales («CR»). */
    val avatar: Color,
    val onAvatar: Color,
    /** Burbujas del chat. */
    val bubbleMine: Color,
    val onBubbleMine: Color,
    val bubbleTheirs: Color,
    /** Mar del mapa. */
    val mapSea: Color,
    val mapLand: Color,
    val isDark: Boolean,
)

val LightHomieColors = HomieColors(
    background = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    sand = Color(0xFFF5E6D1),
    ink = Color(0xFF14243E),
    onInk = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF656773),
    accent = Color(0xFFE4562E),
    onAccent = Color(0xFFFFFFFF),
    highlight = Color(0xFFF6B126),
    onHighlight = Color(0xFF14243E),
    outline = Color(0xFFE6E2DC),
    divider = Color(0xFFEDE9E3),
    track = Color(0xFFE6DFD5),
    tagGreen = Color(0xFFEAF4EE),
    onTagGreen = Color(0xFF2E8455),
    tagBlue = Color(0xFFEAF1FB),
    onTagBlue = Color(0xFF3B5BA9),
    check = Color(0xFF3E9B70),
    avatar = Color(0xFFC2D2E9),
    onAvatar = Color(0xFF14243E),
    bubbleMine = Color(0xFF14243E),
    onBubbleMine = Color(0xFFFFFFFF),
    bubbleTheirs = Color(0xFFF5E6D1),
    mapSea = Color(0xFFBFDEF0),
    mapLand = Color(0xFFF2E8CF),
    isDark = false,
)

val DarkHomieColors = HomieColors(
    background = Color(0xFF0E1626),
    card = Color(0xFF172236),
    sand = Color(0xFF2B2A2E),
    ink = Color(0xFFF3EDE4),
    onInk = Color(0xFF14243E),
    textSecondary = Color(0xFFA9AFBD),
    accent = Color(0xFFF06A43),
    onAccent = Color(0xFFFFFFFF),
    highlight = Color(0xFFF6B126),
    onHighlight = Color(0xFF14243E),
    outline = Color(0xFF2E3A52),
    divider = Color(0xFF26324A),
    track = Color(0xFF2E3A52),
    tagGreen = Color(0xFF16352A),
    onTagGreen = Color(0xFF85D6AA),
    tagBlue = Color(0xFF1B2C4A),
    onTagBlue = Color(0xFFA5BEF2),
    check = Color(0xFF4FB585),
    avatar = Color(0xFF34486C),
    onAvatar = Color(0xFFF3EDE4),
    bubbleMine = Color(0xFFF3EDE4),
    onBubbleMine = Color(0xFF14243E),
    bubbleTheirs = Color(0xFF2B2A2E),
    mapSea = Color(0xFF1E3B57),
    mapLand = Color(0xFF3A3631),
    isDark = true,
)

/** Colores de las ilustraciones de las viviendas: son «dibujos», así que no cambian con el modo oscuro. */
object ArtColors {
    val stroke = Color(0xFF14243E)
    val window = Color(0xFFD0E3F1)
    val sea = Color(0xFF7FB6D5)
    val palmLeaf = Color(0xFF2E7D5B)
    val palmTrunk = Color(0xFF6B4A2B)
    val sun = Color(0xFFF6B126)
}

val LocalHomieColors = staticCompositionLocalOf { LightHomieColors }
