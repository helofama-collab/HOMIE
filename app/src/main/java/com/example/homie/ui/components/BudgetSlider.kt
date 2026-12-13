package com.example.homie.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.homie.domain.BudgetRange
import com.example.homie.ui.theme.HomieTheme
import kotlin.math.roundToInt

/**
 * Control de presupuesto del mockup: pista fina beige, parte activa azul marino y un botón blanco con aro azul.
 *
 * Es propio (y no el Slider de Material) para clavar el aspecto del mockup. Se puede arrastrar o tocar en
 * cualquier punto, salta de [BudgetRange.step] en [BudgetRange.step] y es accesible: TalkBack lo anuncia como
 * barra de progreso con su valor ([valueText]) y se ajusta con los gestos de subir/bajar volumen.
 */
@Composable
fun BudgetSlider(
    value: Int,
    range: BudgetRange,
    onValueChange: (Int) -> Unit,
    label: String,
    valueText: String,
    modifier: Modifier = Modifier,
) {
    val c = HomieTheme.colors
    val onChange by rememberUpdatedState(onValueChange)
    val steps = (range.max - range.min) / range.step - 1

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .semantics {
                contentDescription = label
                stateDescription = valueText
                progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), range.min.toFloat()..range.max.toFloat(), steps)
                setProgress { target ->
                    onChange(range.clamp(target.roundToInt()))
                    true
                }
            }
            .pointerInput(range) {
                val thumb = 14.dp.toPx()
                fun valueAt(x: Float): Int {
                    val fraction = ((x - thumb) / (size.width - 2 * thumb)).coerceIn(0f, 1f)
                    return range.clamp((range.min + fraction * (range.max - range.min)).roundToInt())
                }
                detectTapGestures { onChange(valueAt(it.x)) }
            }
            .pointerInput(range) {
                val thumb = 14.dp.toPx()
                fun valueAt(x: Float): Int {
                    val fraction = ((x - thumb) / (size.width - 2 * thumb)).coerceIn(0f, 1f)
                    return range.clamp((range.min + fraction * (range.max - range.min)).roundToInt())
                }
                detectHorizontalDragGestures(onDragStart = { onChange(valueAt(it.x)) }) { change, _ ->
                    change.consume()
                    onChange(valueAt(change.position.x))
                }
            },
    ) {
        val thumbRadius = 13.dp.toPx()
        val trackWidth = 5.dp.toPx()
        val startX = thumbRadius + 1.dp.toPx()
        val endX = size.width - startX
        val y = size.height / 2
        val fraction = (value - range.min).toFloat() / (range.max - range.min)
        val thumbX = startX + (endX - startX) * fraction

        drawLine(c.track, Offset(startX, y), Offset(endX, y), strokeWidth = trackWidth, cap = StrokeCap.Round)
        drawLine(c.ink, Offset(startX, y), Offset(thumbX, y), strokeWidth = trackWidth, cap = StrokeCap.Round)
        drawCircle(Color.Black.copy(alpha = 0.08f), radius = thumbRadius + 1.5.dp.toPx(), center = Offset(thumbX, y + 1.dp.toPx()))
        drawCircle(Color.White, radius = thumbRadius, center = Offset(thumbX, y))
        drawCircle(c.ink, radius = thumbRadius - 1.5.dp.toPx(), center = Offset(thumbX, y), style = Stroke(3.dp.toPx()))
    }
}
