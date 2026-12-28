package com.northfield.bandkey.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.bandkey.domain.SchematicKind
import com.northfield.bandkey.domain.SchematicSpec
import com.northfield.bandkey.ui.theme.TacticalAmber
import com.northfield.bandkey.ui.theme.TacticalCobalt

@Composable
fun SchematicDiagramCanvas(
    spec: SchematicSpec,
    highlightedNodeIndex: Int = -1,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
    val traceColor = MaterialTheme.colorScheme.onSurface
    val accentPrimary = TacticalAmber
    val accentSecondary = TacticalCobalt

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .semantics { contentDescription = spec.title },
    ) {
        drawOscilloscopeGrid(gridColor)

        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (spec.kind) {
            SchematicKind.SERIES_RLC_FILTER -> drawSeriesRlc(w, h, traceColor, accentPrimary, accentSecondary, highlightedNodeIndex, stroke)
            SchematicKind.NPN_COMMON_EMITTER -> drawCommonEmitter(w, h, traceColor, accentPrimary, accentSecondary, highlightedNodeIndex, stroke)
            SchematicKind.PI_MATCH_NETWORK -> drawPiMatch(w, h, traceColor, accentPrimary, accentSecondary, highlightedNodeIndex, stroke)
            SchematicKind.HALF_WAVE_DIPOLE_BALUN -> drawDipoleBalun(w, h, traceColor, accentPrimary, accentSecondary, highlightedNodeIndex, stroke)
            SchematicKind.DIODE_BRIDGE_RECTIFIER -> drawDiodeBridge(w, h, traceColor, accentPrimary, accentSecondary, highlightedNodeIndex, stroke)
            SchematicKind.RESISTIVE_VOLTAGE_DIVIDER -> drawVoltageDivider(w, h, traceColor, accentPrimary, accentSecondary, highlightedNodeIndex, stroke)
            SchematicKind.LOW_PASS_LC_FILTER -> drawLowPassFilter(w, h, traceColor, accentPrimary, accentSecondary, highlightedNodeIndex, stroke)
            SchematicKind.SWR_DIRECTIONAL_COUPLER -> drawSwrCoupler(w, h, traceColor, accentPrimary, accentSecondary, highlightedNodeIndex, stroke)
        }
    }
}

private fun DrawScope.drawOscilloscopeGrid(gridColor: Color) {
    val cols = 8
    val rows = 4
    for (i in 1 until cols) {
        val x = size.width * (i.toFloat() / cols)
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    }
    for (j in 1 until rows) {
        val y = size.height * (j.toFloat() / rows)
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    }
}

private fun DrawScope.drawResistorHorizontal(start: Offset, length: Float, color: Color, stroke: Stroke) {
    val path = Path().apply {
        moveTo(start.x, start.y)
        val seg = length / 6f
        lineTo(start.x + seg * 0.5f, start.y - 12f)
        lineTo(start.x + seg * 1.5f, start.y + 12f)
        lineTo(start.x + seg * 2.5f, start.y - 12f)
        lineTo(start.x + seg * 3.5f, start.y + 12f)
        lineTo(start.x + seg * 4.5f, start.y - 12f)
        lineTo(start.x + seg * 5.5f, start.y + 12f)
        lineTo(start.x + length, start.y)
    }
    drawPath(path, color = color, style = stroke)
}

private fun DrawScope.drawInductorHorizontal(start: Offset, length: Float, color: Color, stroke: Stroke) {
    val loops = 4
    val step = length / loops
    for (i in 0 until loops) {
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(start.x + i * step, start.y - step * 0.55f),
            size = Size(step, step * 1.1f),
            style = stroke,
        )
    }
}

private fun DrawScope.drawCapacitorHorizontal(center: Offset, gap: Float, color: Color, stroke: Stroke) {
    val halfGap = gap / 2f
    drawLine(color, Offset(center.x - halfGap, center.y - 16f), Offset(center.x - halfGap, center.y + 16f), strokeWidth = stroke.width)
    drawLine(color, Offset(center.x + halfGap, center.y - 16f), Offset(center.x + halfGap, center.y + 16f), strokeWidth = stroke.width)
}

private fun DrawScope.drawGround(top: Offset, color: Color, strokeWidth: Float) {
    drawLine(color, top, Offset(top.x, top.y + 12f), strokeWidth)
    drawLine(color, Offset(top.x - 14f, top.y + 12f), Offset(top.x + 14f, top.y + 12f), strokeWidth)
    drawLine(color, Offset(top.x - 9f, top.y + 18f), Offset(top.x + 9f, top.y + 18f), strokeWidth)
    drawLine(color, Offset(top.x - 4f, top.y + 24f), Offset(top.x + 4f, top.y + 24f), strokeWidth)
}

private fun DrawScope.drawSeriesRlc(
    w: Float,
    h: Float,
    trace: Color,
    amber: Color,
    cobalt: Color,
    hi: Int,
    stroke: Stroke,
) {
    val topY = h * 0.34f
    val botY = h * 0.74f
    val x0 = w * 0.14f
    val xEnd = w * 0.86f
    drawCircle(cobalt, radius = 16f, center = Offset(x0, (topY + botY) / 2f), style = stroke)
    drawLine(trace, Offset(x0, (topY + botY) / 2f - 16f), Offset(x0, topY), stroke.width)
    drawLine(trace, Offset(x0, (topY + botY) / 2f + 16f), Offset(x0, botY), stroke.width)
    drawLine(trace, Offset(x0, topY), Offset(w * 0.24f, topY), stroke.width)
    drawResistorHorizontal(Offset(w * 0.24f, topY), w * 0.14f, if (hi == 0) amber else trace, stroke)
    drawLine(trace, Offset(w * 0.38f, topY), Offset(w * 0.45f, topY), stroke.width)
    drawInductorHorizontal(Offset(w * 0.45f, topY), w * 0.17f, if (hi == 1) amber else cobalt, stroke)
    drawLine(trace, Offset(w * 0.62f, topY), Offset(w * 0.72f, topY), stroke.width)
    drawCapacitorHorizontal(Offset(w * 0.74f, topY), 10f, if (hi == 2) amber else trace, stroke)
    drawLine(trace, Offset(w * 0.74f + 5f, topY), Offset(xEnd, topY), stroke.width)
    drawLine(trace, Offset(xEnd, topY), Offset(xEnd, botY), stroke.width)
    drawLine(trace, Offset(x0, botY), Offset(xEnd, botY), stroke.width)
}

private fun DrawScope.drawCommonEmitter(
    w: Float,
    h: Float,
    trace: Color,
    amber: Color,
    cobalt: Color,
    hi: Int,
    stroke: Stroke,
) {
    val cx = w * 0.52f
    val cy = h * 0.50f
    drawCircle(if (hi == 0) amber else cobalt, radius = 24f, center = Offset(cx, cy), style = stroke)
    drawLine(trace, Offset(cx - 8f, cy - 12f), Offset(cx - 8f, cy + 12f), stroke.width + 1f)
    drawLine(trace, Offset(w * 0.16f, cy), Offset(cx - 8f, cy), stroke.width)
    drawLine(trace, Offset(cx - 8f, cy - 6f), Offset(cx + 12f, cy - 22f), stroke.width)
    drawLine(trace, Offset(cx - 8f, cy + 6f), Offset(cx + 12f, cy + 22f), stroke.width)
    drawLine(trace, Offset(cx + 12f, cy - 22f), Offset(cx + 12f, h * 0.16f), stroke.width)
    drawLine(trace, Offset(cx + 12f, cy + 22f), Offset(cx + 12f, h * 0.74f), stroke.width)
    drawGround(Offset(cx + 12f, h * 0.74f), trace, stroke.width)
    val rbColor = if (hi == 1) amber else trace
    drawResistorHorizontal(Offset(w * 0.16f, h * 0.28f), w * 0.14f, rbColor, stroke)
    drawLine(rbColor, Offset(w * 0.30f, h * 0.28f), Offset(w * 0.30f, cy), stroke.width)
    val ceColor = if (hi == 2) amber else cobalt
    drawCapacitorHorizontal(Offset(cx + 48f, cy + 14f), 10f, ceColor, stroke)
    drawLine(ceColor, Offset(cx + 12f, cy + 22f), Offset(cx + 43f, cy + 14f), stroke.width)
    drawGround(Offset(cx + 53f, cy + 24f), ceColor, stroke.width)
}

private fun DrawScope.drawPiMatch(
    w: Float,
    h: Float,
    trace: Color,
    amber: Color,
    cobalt: Color,
    hi: Int,
    stroke: Stroke,
) {
    val topY = h * 0.32f
    val botY = h * 0.76f
    drawLine(trace, Offset(w * 0.12f, topY), Offset(w * 0.40f, topY), stroke.width)
    drawInductorHorizontal(Offset(w * 0.40f, topY), w * 0.22f, if (hi == 1) amber else cobalt, stroke)
    drawLine(trace, Offset(w * 0.62f, topY), Offset(w * 0.88f, topY), stroke.width)
    drawLine(trace, Offset(w * 0.12f, botY), Offset(w * 0.88f, botY), stroke.width)

    val c1Color = if (hi == 0) amber else trace
    val c2Color = if (hi == 2) amber else trace
    listOf(w * 0.30f to c1Color, w * 0.72f to c2Color).forEach { (cx, col) ->
        drawLine(col, Offset(cx, topY), Offset(cx, h * 0.48f), stroke.width)
        drawLine(col, Offset(cx - 14f, h * 0.48f), Offset(cx + 14f, h * 0.48f), stroke.width)
        drawLine(col, Offset(cx - 14f, h * 0.58f), Offset(cx + 14f, h * 0.58f), stroke.width)
        drawLine(col, Offset(cx, h * 0.58f), Offset(cx, botY), stroke.width)
    }
}

private fun DrawScope.drawDipoleBalun(
    w: Float,
    h: Float,
    trace: Color,
    amber: Color,
    cobalt: Color,
    hi: Int,
    stroke: Stroke,
) {
    val topY = h * 0.30f
    val cx = w * 0.50f
    drawLine(if (hi == 1) amber else cobalt, Offset(w * 0.12f, topY), Offset(cx - 18f, topY), stroke.width + 1.5f)
    drawLine(if (hi == 2) amber else cobalt, Offset(cx + 18f, topY), Offset(w * 0.88f, topY), stroke.width + 1.5f)
    drawCircle(if (hi == 0) amber else trace, radius = 16f, center = Offset(cx, topY + 18f), style = stroke)
    drawLine(trace, Offset(cx, topY + 34f), Offset(cx, h * 0.84f), stroke.width)
    drawCircle(amber, radius = 4f, center = Offset(cx - 18f, topY))
    drawCircle(amber, radius = 4f, center = Offset(cx + 18f, topY))
}

private fun DrawScope.drawDiodeBridge(
    w: Float,
    h: Float,
    trace: Color,
    amber: Color,
    cobalt: Color,
    hi: Int,
    stroke: Stroke,
) {
    val cx = w * 0.38f
    val cy = h * 0.50f
    val d = 34f
    val bridgeColor = if (hi == 0) amber else cobalt
    val path = Path().apply {
        moveTo(cx, cy - d)
        lineTo(cx + d, cy)
        lineTo(cx, cy + d)
        lineTo(cx - d, cy)
        close()
    }
    drawPath(path, color = bridgeColor, style = stroke)
    drawLine(trace, Offset(w * 0.14f, cy), Offset(cx - d, cy), stroke.width)
    drawLine(trace, Offset(cx + d, cy), Offset(w * 0.84f, cy), stroke.width)

    val capX = w * 0.62f
    val capColor = if (hi == 1) amber else trace
    drawLine(capColor, Offset(capX, cy), Offset(capX, cy + 16f), stroke.width)
    drawLine(capColor, Offset(capX - 12f, cy + 16f), Offset(capX + 12f, cy + 16f), stroke.width)
    drawLine(capColor, Offset(capX - 12f, cy + 26f), Offset(capX + 12f, cy + 26f), stroke.width)
    drawGround(Offset(capX, cy + 26f), capColor, stroke.width)

    drawResistorHorizontal(Offset(w * 0.70f, cy), w * 0.12f, if (hi == 2) amber else trace, stroke)
}

private fun DrawScope.drawVoltageDivider(
    w: Float,
    h: Float,
    trace: Color,
    amber: Color,
    cobalt: Color,
    hi: Int,
    stroke: Stroke,
) {
    val x = w * 0.42f
    drawLine(trace, Offset(w * 0.16f, h * 0.24f), Offset(x, h * 0.24f), stroke.width)
    drawLine(if (hi == 0) amber else cobalt, Offset(x, h * 0.24f), Offset(x, h * 0.46f), stroke.width + 1f)
    drawCircle(if (hi == 2) amber else cobalt, radius = 6f, center = Offset(x, h * 0.50f))
    drawLine(trace, Offset(x, h * 0.50f), Offset(w * 0.78f, h * 0.50f), stroke.width)
    drawLine(if (hi == 1) amber else trace, Offset(x, h * 0.54f), Offset(x, h * 0.76f), stroke.width + 1f)
    drawGround(Offset(x, h * 0.76f), trace, stroke.width)
}

private fun DrawScope.drawLowPassFilter(
    w: Float,
    h: Float,
    trace: Color,
    amber: Color,
    cobalt: Color,
    hi: Int,
    stroke: Stroke,
) {
    val topY = h * 0.32f
    val botY = h * 0.76f
    drawLine(trace, Offset(w * 0.14f, topY), Offset(w * 0.40f, topY), stroke.width)
    drawInductorHorizontal(Offset(w * 0.40f, topY), w * 0.22f, if (hi == 0) amber else cobalt, stroke)
    drawLine(trace, Offset(w * 0.62f, topY), Offset(w * 0.86f, topY), stroke.width)
    drawLine(trace, Offset(w * 0.14f, botY), Offset(w * 0.86f, botY), stroke.width)
    listOf(w * 0.30f to (hi == 1), w * 0.72f to (hi == 2)).forEach { (cx, active) ->
        val c = if (active) amber else trace
        drawLine(c, Offset(cx, topY), Offset(cx, h * 0.48f), stroke.width)
        drawLine(c, Offset(cx - 12f, h * 0.48f), Offset(cx + 12f, h * 0.48f), stroke.width)
        drawLine(c, Offset(cx - 12f, h * 0.58f), Offset(cx + 12f, h * 0.58f), stroke.width)
        drawLine(c, Offset(cx, h * 0.58f), Offset(cx, botY), stroke.width)
    }
}

private fun DrawScope.drawSwrCoupler(
    w: Float,
    h: Float,
    trace: Color,
    amber: Color,
    cobalt: Color,
    hi: Int,
    stroke: Stroke,
) {
    val midY = h * 0.42f
    drawLine(trace, Offset(w * 0.12f, midY), Offset(w * 0.88f, midY), stroke.width + 1f)
    drawCircle(if (hi == 0) amber else cobalt, radius = 20f, center = Offset(w * 0.50f, midY), style = stroke)
    drawLine(if (hi == 1) amber else trace, Offset(w * 0.34f, midY + 20f), Offset(w * 0.34f, h * 0.78f), stroke.width)
    drawCircle(if (hi == 1) amber else cobalt, radius = 6f, center = Offset(w * 0.34f, h * 0.78f))
    drawLine(if (hi == 2) amber else trace, Offset(w * 0.66f, midY + 20f), Offset(w * 0.66f, h * 0.78f), stroke.width)
    drawCircle(if (hi == 2) amber else cobalt, radius = 6f, center = Offset(w * 0.66f, h * 0.78f))
}
