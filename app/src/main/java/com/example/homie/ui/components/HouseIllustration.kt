package com.example.homie.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import com.example.homie.domain.ArtStyle
import com.example.homie.domain.PropertyType
import com.example.homie.ui.theme.ArtColors

/** Colores de cada estilo de ilustración. */
private data class ArtPalette(val sky: Color, val facade: Color, val roof: Color, val annex: Color, val palm: Boolean)

private fun palette(style: ArtStyle) = when (style) {
    // Tarjeta 1 del mockup (Guanarteme): cielo azul, fachada beige, tejado rojo teja y palmera.
    ArtStyle.COAST_ORANGE -> ArtPalette(Color(0xFFBFDEF0), Color(0xFFF2E8CF), Color(0xFFE5582D), Color(0xFFDE6B4C), palm = true)
    // Tarjeta 2 del mockup (Jinámar): cielo verde agua, fachada blanca y tejado azul.
    ArtStyle.MINT_BLUE -> ArtPalette(Color(0xFFCDE8E3), Color(0xFFFFFFFF), Color(0xFF2A5BA7), Color(0xFF436FB0), palm = false)
    ArtStyle.SUNSET -> ArtPalette(Color(0xFFFBE3C4), Color(0xFFFFFFFF), Color(0xFFF6B126), Color(0xFFE5582D), palm = true)
    ArtStyle.NAVY -> ArtPalette(Color(0xFFDCE6F5), Color(0xFFF5E6D1), Color(0xFF14243E), Color(0xFF7FB6D5), palm = false)
    ArtStyle.GARDEN -> ArtPalette(Color(0xFFDDEFD9), Color(0xFFFBEFE2), Color(0xFF3E9B70), Color(0xFFF6B126), palm = true)
}

/**
 * Dibujo plano de la vivienda, como en los mockups (no hay fotos en el prototipo):
 * cielo, franja de mar, edificio con tejado y ventanas, anexo de color y, a veces, una palmera.
 * Las casas ([PropertyType.HOUSE]) se dibujan con tejado a dos aguas.
 *
 * [roofTop]: altura (fracción) a la que empieza el tejado; en la ficha es mayor para dejar sitio a la barra de estado.
 * [sun]: el sol amarillo de la esquina (ficha del mockup 3).
 */
@Composable
fun HouseIllustration(
    style: ArtStyle,
    type: PropertyType,
    modifier: Modifier = Modifier,
    roofTop: Float = 0.13f,
    sun: Boolean = false,
) {
    val p = palette(style)
    Canvas(modifier) {
        clipRect {
            drawRect(p.sky)
            if (sun) drawCircle(ArtColors.sun, radius = size.width * 0.085f, center = Offset(size.width * 0.075f, size.height * 0.3f))
            drawRect(ArtColors.sea, topLeft = Offset(0f, size.height * 0.60f), size = Size(size.width, size.height * 0.11f))
            if (type == PropertyType.HOUSE) drawHouse(p) else drawBlock(p, roofTop)
            if (p.palm) drawPalm()
        }
    }
}

private fun DrawScope.drawBlock(p: ArtPalette, roofTop: Float) {
    val w = size.width
    val h = size.height
    val stroke = (w * 0.006f).coerceIn(2f, 6f)
    val left = w * 0.255f
    val right = w * 0.61f
    val roofY = h * roofTop
    val roofH = h * 0.075f
    val facadeTop = roofY + roofH

    // Anexo (detrás del edificio, a la derecha).
    val annexTop = h * 0.56f
    drawRect(p.annex, topLeft = Offset(right, annexTop), size = Size(w * 0.11f, h - annexTop + stroke))
    drawRect(ArtColors.stroke, topLeft = Offset(right, annexTop), size = Size(w * 0.11f, h - annexTop + stroke), style = Stroke(stroke))

    // Fachada.
    drawRect(p.facade, topLeft = Offset(left, facadeTop), size = Size(right - left, h - facadeTop + stroke))
    drawRect(ArtColors.stroke, topLeft = Offset(left, facadeTop), size = Size(right - left, h - facadeTop + stroke), style = Stroke(stroke))

    // Tejado: una franja algo más ancha que la fachada.
    val roofLeft = left - w * 0.015f
    val roofWidth = right - left + w * 0.045f
    val radius = CornerRadius(stroke, stroke)
    drawRoundRect(p.roof, topLeft = Offset(roofLeft, roofY), size = Size(roofWidth, roofH), cornerRadius = radius)
    drawRoundRect(ArtColors.stroke, topLeft = Offset(roofLeft, roofY), size = Size(roofWidth, roofH), cornerRadius = radius, style = Stroke(stroke))

    // Ventanas: 3 × 3.
    val available = h - facadeTop
    val side = minOf(w * 0.064f, available * 0.2f)
    val colWidth = (right - left) / 3
    for (row in 0 until 3) {
        val y = facadeTop + available * (0.12f + row * 0.31f)
        for (col in 0 until 3) {
            val x = left + colWidth * col + (colWidth - side) / 2
            val r = CornerRadius(side * 0.18f, side * 0.18f)
            drawRoundRect(ArtColors.window, topLeft = Offset(x, y), size = Size(side, side), cornerRadius = r)
            drawRoundRect(ArtColors.stroke, topLeft = Offset(x, y), size = Size(side, side), cornerRadius = r, style = Stroke(stroke * 0.8f))
        }
    }
}

private fun DrawScope.drawHouse(p: ArtPalette) {
    val w = size.width
    val h = size.height
    val stroke = (w * 0.006f).coerceIn(2f, 6f)
    val left = w * 0.28f
    val right = w * 0.64f
    val bodyTop = h * 0.46f

    drawRect(p.facade, topLeft = Offset(left, bodyTop), size = Size(right - left, h - bodyTop + stroke))
    drawRect(ArtColors.stroke, topLeft = Offset(left, bodyTop), size = Size(right - left, h - bodyTop + stroke), style = Stroke(stroke))

    // Chimenea y tejado a dos aguas.
    drawRect(p.annex, topLeft = Offset(w * 0.53f, h * 0.17f), size = Size(w * 0.045f, h * 0.16f))
    drawRect(ArtColors.stroke, topLeft = Offset(w * 0.53f, h * 0.17f), size = Size(w * 0.045f, h * 0.16f), style = Stroke(stroke))
    val roof = Path().apply {
        moveTo(left - w * 0.04f, bodyTop + stroke)
        lineTo((left + right) / 2, h * 0.14f)
        lineTo(right + w * 0.04f, bodyTop + stroke)
        close()
    }
    drawPath(roof, p.roof)
    drawPath(roof, ArtColors.stroke, style = Stroke(stroke))

    // Puerta y dos ventanas.
    val doorW = w * 0.065f
    val doorH = (h - bodyTop) * 0.5f
    drawRoundRect(ArtColors.stroke, topLeft = Offset((left + right) / 2 - doorW / 2, h - doorH), size = Size(doorW, doorH + stroke), cornerRadius = CornerRadius(stroke, stroke))
    val side = minOf(w * 0.06f, (h - bodyTop) * 0.3f)
    listOf(left + (right - left) * 0.2f, right - (right - left) * 0.2f - side).forEach { x ->
        val y = bodyTop + (h - bodyTop) * 0.22f
        drawRoundRect(ArtColors.window, topLeft = Offset(x, y), size = Size(side, side), cornerRadius = CornerRadius(side * 0.18f))
        drawRoundRect(ArtColors.stroke, topLeft = Offset(x, y), size = Size(side, side), cornerRadius = CornerRadius(side * 0.18f), style = Stroke(stroke * 0.8f))
    }
}

private fun DrawScope.drawPalm() {
    val w = size.width
    val h = size.height
    val top = Offset(w * 0.775f, h * 0.17f)
    val trunk = Path().apply {
        moveTo(w * 0.8f, h * 1.02f)
        quadraticTo(w * 0.81f, h * 0.55f, top.x, top.y)
    }
    drawPath(trunk, ArtColors.palmTrunk, style = Stroke(width = w * 0.012f, cap = StrokeCap.Round))

    // Hojas: curvas gruesas que salen de la copa.
    val leaf = Stroke(width = w * 0.02f, cap = StrokeCap.Round)
    val leaves = listOf(
        Offset(w * 0.66f, h * 0.06f) to Offset(w * 0.61f, h * 0.30f),
        Offset(w * 0.70f, h * 0.20f) to Offset(w * 0.665f, h * 0.43f),
        Offset(w * 0.86f, h * 0.02f) to Offset(w * 0.93f, h * 0.24f),
        Offset(w * 0.86f, h * 0.16f) to Offset(w * 0.90f, h * 0.40f),
    )
    leaves.forEach { (control, end) ->
        val path = Path().apply {
            moveTo(top.x, top.y)
            quadraticTo(control.x, control.y, end.x, end.y)
        }
        drawPath(path, ArtColors.palmLeaf, style = leaf)
    }
}
