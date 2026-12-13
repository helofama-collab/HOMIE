package com.example.homie.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/** Máximo del tamaño de letra del sistema que se respeta en los elementos de hueco fijo. */
const val MAX_FIXED_SLOT_FONT_SCALE = 1.3f

/**
 * Hace que el texto de [content] deje de crecer cuando la letra del sistema pasa de [max] veces su tamaño.
 *
 * Es SOLO para elementos de hueco fijo: las etiquetas de la barra inferior, las iniciales del avatar o los
 * precios del mapa. El texto corrido NO usa esto: escala del todo y las pantallas tienen scroll,
 * así que nada queda cortado (WCAG 2.2: texto ampliable).
 */
@Composable
fun CapFontScale(max: Float = MAX_FIXED_SLOT_FONT_SCALE, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, fontScale = minOf(density.fontScale, max)),
        content = content,
    )
}
