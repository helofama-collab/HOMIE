package com.example.homie.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

/**
 * Tema de Homie. Sigue el modo claro/oscuro del sistema.
 *
 * No se usa el color dinámico de Android 12+ a propósito: pisaría los colores de la marca.
 */
@Composable
fun HomieTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val c = if (darkTheme) DarkHomieColors else LightHomieColors

    // Los componentes de Material 3 (diálogos, interruptores, campo de texto...) leen este esquema;
    // los componentes propios leen HomieTheme.colors.
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = c.accent, onPrimary = c.onAccent,
            secondary = c.ink, onSecondary = c.onInk,
            background = c.background, onBackground = c.ink,
            surface = c.card, onSurface = c.ink,
            surfaceVariant = c.sand, onSurfaceVariant = c.textSecondary,
            surfaceContainer = c.card, surfaceContainerHigh = c.card, surfaceContainerHighest = c.sand,
            outline = c.outline, outlineVariant = c.divider,
            error = Color(0xFFFFB4AB),
        )
    } else {
        lightColorScheme(
            primary = c.accent, onPrimary = c.onAccent,
            secondary = c.ink, onSecondary = c.onInk,
            background = c.background, onBackground = c.ink,
            surface = c.card, onSurface = c.ink,
            surfaceVariant = c.sand, onSurfaceVariant = c.textSecondary,
            surfaceContainer = c.card, surfaceContainerHigh = c.card, surfaceContainerHighest = c.sand,
            outline = c.outline, outlineVariant = c.divider,
            error = Color(0xFFB3261E),
        )
    }

    CompositionLocalProvider(LocalHomieColors provides c) {
        MaterialTheme(colorScheme = scheme, typography = HomieTypography, content = content)
    }
}

/** Acceso corto: `HomieTheme.colors.accent`. */
object HomieTheme {
    val colors: HomieColors
        @Composable get() = LocalHomieColors.current
}
