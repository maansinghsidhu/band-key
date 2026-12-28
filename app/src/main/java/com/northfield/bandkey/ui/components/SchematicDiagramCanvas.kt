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

private data class CanvasPalette(
    val w: Float,
    val h: Float,
    val trace: Color,
    val amber: Color,
    val cobalt: Color,
    val hi: Int,
    val stroke: Stroke,
)

@Composable
fun SchematicDiagramCanvas(
    spec: SchematicSpec,
    highlightedNodeIndex: Int = -1,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
    val traceColor = MaterialTheme.colorScheme.onSurface
    val borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .semantics { contentDescription = spec.title },
    ) {
        drawOscilloscopeGrid(gridColor)

        val palette = CanvasPalette(
            w = size.width,
            h = size.height,
            trace = traceColor,
            amber = TacticalAmber,
            cobalt = TacticalCobalt,
            hi = highlightedNodeIndex,
            stroke = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        when (spec.kind) {
            SchematicKind.SERIES_RLC_FILTER -> drawSeriesRlc(palette)
            SchematicKind.NPN_COMMON_EMITTER -> drawCommonEmitter(palette)
            SchematicKind.PI_MATCH_NETWORK -> drawPiMatch(palette)
            SchematicKind.HALF_WAVE_DIPOLE_BALUN -> drawDipoleBalun(palette)
            SchematicKind.DIODE_BRIDGE_RECTIFIER -> drawDiodeBridge(palette)
            SchematicKind.RESISTIVE_VOLTAGE_DIVIDER -> drawVoltageDivider(palette)
            SchematicKind.LOW_PASS_LC_FILTER -> drawLowPassFilter(palette)
            SchematicKind.SWR_DIRECTIONAL_COUPLER -> drawSwrCoupler(palette)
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
    val leftX = center.x - halfGap
    val rightX = center.x + halfGap
    drawLine(color, Offset(leftX, center.y - 16f), Offset(leftX, center.y + 16f), strokeWidth = stroke.width)
    drawLine(color, Offset(rightX, center.y - 16f), Offset(rightX, center.y + 16f), strokeWidth = stroke.width)
}

private fun DrawScope.drawGround(top: Offset, color: Color, strokeWidth: Float) {
    drawLine(color, top, Offset(top.x, top.y + 12f), strokeWidth)
    drawLine(color, Offset(top.x - 14f, top.y + 12f), Offset(top.x + 14f, top.y + 12f), strokeWidth)
    drawLine(color, Offset(top.x - 9f, top.y + 18f), Offset(top.x + 9f, top.y + 18f), strokeWidth)
    drawLine(color, Offset(top.x - 4f, top.y + 24f), Offset(top.x + 4f, top.y + 24f), strokeWidth)
}

private fun DrawScope.drawSeriesRlc(p: CanvasPalette) {
    val topY = p.h * 0.34f
    val botY = p.h * 0.74f
    val x0 = p.w * 0.14f
    val xEnd = p.w * 0.86f
    val midY = (topY + botY) / 2f
    drawCircle(p.cobalt, radius = 16f, center = Offset(x0, midY), style = p.stroke)
    drawLine(p.trace, Offset(x0, midY - 16f), Offset(x0, topY), p.stroke.width)
    drawLine(p.trace, Offset(x0, midY + 16f), Offset(x0, botY), p.stroke.width)
    drawLine(p.trace, Offset(x0, topY), Offset(p.w * 0.24f, topY), p.stroke.width)
    drawResistorHorizontal(Offset(p.w * 0.24f, topY), p.w * 0.14f, if (p.hi == 0) p.amber else p.trace, p.stroke)
    drawLine(p.trace, Offset(p.w * 0.38f, topY), Offset(p.w * 0.45f, topY), p.stroke.width)
    drawInductorHorizontal(Offset(p.w * 0.45f, topY), p.w * 0.17f, if (p.hi == 1) p.amber else p.cobalt, p.stroke)
    drawLine(p.trace, Offset(p.w * 0.62f, topY), Offset(p.w * 0.72f, topY), p.stroke.width)
    drawCapacitorHorizontal(Offset(p.w * 0.74f, topY), 10f, if (p.hi == 2) p.amber else p.trace, p.stroke)
    drawLine(p.trace, Offset(p.w * 0.74f + 5f, topY), Offset(xEnd, topY), p.stroke.width)
    drawLine(p.trace, Offset(xEnd, topY), Offset(xEnd, botY), p.stroke.width)
    drawLine(p.trace, Offset(x0, botY), Offset(xEnd, botY), p.stroke.width)
}

private fun DrawScope.drawCommonEmitter(p: CanvasPalette) {
    val cx = p.w * 0.52f
    val cy = p.h * 0.50f
    drawCircle(if (p.hi == 0) p.amber else p.cobalt, radius = 24f, center = Offset(cx, cy), style = p.stroke)
    drawLine(p.trace, Offset(cx - 8f, cy - 12f), Offset(cx - 8f, cy + 12f), p.stroke.width + 1f)
    drawLine(p.trace, Offset(p.w * 0.16f, cy), Offset(cx - 8f, cy), p.stroke.width)
    drawLine(p.trace, Offset(cx - 8f, cy - 6f), Offset(cx + 12f, cy - 22f), p.stroke.width)
    drawLine(p.trace, Offset(cx - 8f, cy + 6f), Offset(cx + 12f, cy + 22f), p.stroke.width)
    drawLine(p.trace, Offset(cx + 12f, cy - 22f), Offset(cx + 12f, p.h * 0.16f), p.stroke.width)
    drawLine(p.trace, Offset(cx + 12f, cy + 22f), Offset(cx + 12f, p.h * 0.74f), p.stroke.width)
    drawGround(Offset(cx + 12f, p.h * 0.74f), p.trace, p.stroke.width)
    val rbColor = if (p.hi == 1) p.amber else p.trace
    drawResistorHorizontal(Offset(p.w * 0.16f, p.h * 0.28f), p.w * 0.14f, rbColor, p.stroke)
    drawLine(rbColor, Offset(p.w * 0.30f, p.h * 0.28f), Offset(p.w * 0.30f, cy), p.stroke.width)
    val ceColor = if (p.hi == 2) p.amber else p.cobalt
    drawCapacitorHorizontal(Offset(cx + 48f, cy + 14f), 10f, ceColor, p.stroke)
    drawLine(ceColor, Offset(cx + 12f, cy + 22f), Offset(cx + 43f, cy + 14f), p.stroke.width)
    drawGround(Offset(cx + 53f, cy + 24f), ceColor, p.stroke.width)
}

private fun DrawScope.drawPiMatch(p: CanvasPalette) {
    val topY = p.h * 0.32f
    val botY = p.h * 0.76f
    drawLine(p.trace, Offset(p.w * 0.12f, topY), Offset(p.w * 0.40f, topY), p.stroke.width)
    drawInductorHorizontal(Offset(p.w * 0.40f, topY), p.w * 0.22f, if (p.hi == 1) p.amber else p.cobalt, p.stroke)
    drawLine(p.trace, Offset(p.w * 0.62f, topY), Offset(p.w * 0.88f, topY), p.stroke.width)
    drawLine(p.trace, Offset(p.w * 0.12f, botY), Offset(p.w * 0.88f, botY), p.stroke.width)

    val c1Color = if (p.hi == 0) p.amber else p.trace
    val c2Color = if (p.hi == 2) p.amber else p.trace
    listOf(p.w * 0.30f to c1Color, p.w * 0.72f to c2Color).forEach { (cx, col) ->
        drawLine(col, Offset(cx, topY), Offset(cx, p.h * 0.48f), p.stroke.width)
        drawLine(col, Offset(cx - 14f, p.h * 0.48f), Offset(cx + 14f, p.h * 0.48f), p.stroke.width)
        drawLine(col, Offset(cx - 14f, p.h * 0.58f), Offset(cx + 14f, p.h * 0.58f), p.stroke.width)
        drawLine(col, Offset(cx, p.h * 0.58f), Offset(cx, botY), p.stroke.width)
    }
}

private fun DrawScope.drawDipoleBalun(p: CanvasPalette) {
    val topY = p.h * 0.30f
    val cx = p.w * 0.50f
    drawLine(
        if (p.hi == 1) p.amber else p.cobalt,
        Offset(p.w * 0.12f, topY),
        Offset(cx - 18f, topY),
        p.stroke.width + 1.5f,
    )
    drawLine(
        if (p.hi == 2) p.amber else p.cobalt,
        Offset(cx + 18f, topY),
        Offset(p.w * 0.88f, topY),
        p.stroke.width + 1.5f,
    )
    drawCircle(if (p.hi == 0) p.amber else p.trace, radius = 16f, center = Offset(cx, topY + 18f), style = p.stroke)
    drawLine(p.trace, Offset(cx, topY + 34f), Offset(cx, p.h * 0.84f), p.stroke.width)
    drawCircle(p.amber, radius = 4f, center = Offset(cx - 18f, topY))
    drawCircle(p.amber, radius = 4f, center = Offset(cx + 18f, topY))
}

private fun DrawScope.drawDiodeBridge(p: CanvasPalette) {
    val cx = p.w * 0.38f
    val cy = p.h * 0.50f
    val d = 34f
    val bridgeColor = if (p.hi == 0) p.amber else p.cobalt
    val path = Path().apply {
        moveTo(cx, cy - d)
        lineTo(cx + d, cy)
        lineTo(cx, cy + d)
        lineTo(cx - d, cy)
        close()
    }
    drawPath(path, color = bridgeColor, style = p.stroke)
    drawLine(p.trace, Offset(p.w * 0.14f, cy), Offset(cx - d, cy), p.stroke.width)
    drawLine(p.trace, Offset(cx + d, cy), Offset(p.w * 0.84f, cy), p.stroke.width)

    val capX = p.w * 0.62f
    val capColor = if (p.hi == 1) p.amber else p.trace
    drawLine(capColor, Offset(capX, cy), Offset(capX, cy + 16f), p.stroke.width)
    drawLine(capColor, Offset(capX - 12f, cy + 16f), Offset(capX + 12f, cy + 16f), p.stroke.width)
    drawLine(capColor, Offset(capX - 12f, cy + 26f), Offset(capX + 12f, cy + 26f), p.stroke.width)
    drawGround(Offset(capX, cy + 26f), capColor, p.stroke.width)

    drawResistorHorizontal(Offset(p.w * 0.70f, cy), p.w * 0.12f, if (p.hi == 2) p.amber else p.trace, p.stroke)
}

private fun DrawScope.drawVoltageDivider(p: CanvasPalette) {
    val x = p.w * 0.42f
    drawLine(p.trace, Offset(p.w * 0.16f, p.h * 0.24f), Offset(x, p.h * 0.24f), p.stroke.width)
    drawLine(if (p.hi == 0) p.amber else p.cobalt, Offset(x, p.h * 0.24f), Offset(x, p.h * 0.46f), p.stroke.width + 1f)
    drawCircle(if (p.hi == 2) p.amber else p.cobalt, radius = 6f, center = Offset(x, p.h * 0.50f))
    drawLine(p.trace, Offset(x, p.h * 0.50f), Offset(p.w * 0.78f, p.h * 0.50f), p.stroke.width)
    drawLine(if (p.hi == 1) p.amber else p.trace, Offset(x, p.h * 0.54f), Offset(x, p.h * 0.76f), p.stroke.width + 1f)
    drawGround(Offset(x, p.h * 0.76f), p.trace, p.stroke.width)
}

private fun DrawScope.drawLowPassFilter(p: CanvasPalette) {
    val topY = p.h * 0.32f
    val botY = p.h * 0.76f
    drawLine(p.trace, Offset(p.w * 0.14f, topY), Offset(p.w * 0.40f, topY), p.stroke.width)
    drawInductorHorizontal(Offset(p.w * 0.40f, topY), p.w * 0.22f, if (p.hi == 0) p.amber else p.cobalt, p.stroke)
    drawLine(p.trace, Offset(p.w * 0.62f, topY), Offset(p.w * 0.86f, topY), p.stroke.width)
    drawLine(p.trace, Offset(p.w * 0.14f, botY), Offset(p.w * 0.86f, botY), p.stroke.width)
    listOf(p.w * 0.30f to (p.hi == 1), p.w * 0.72f to (p.hi == 2)).forEach { (cx, active) ->
        val c = if (active) p.amber else p.trace
        drawLine(c, Offset(cx, topY), Offset(cx, p.h * 0.48f), p.stroke.width)
        drawLine(c, Offset(cx - 12f, p.h * 0.48f), Offset(cx + 12f, p.h * 0.48f), p.stroke.width)
        drawLine(c, Offset(cx - 12f, p.h * 0.58f), Offset(cx + 12f, p.h * 0.58f), p.stroke.width)
        drawLine(c, Offset(cx, p.h * 0.58f), Offset(cx, botY), p.stroke.width)
    }
}

private fun DrawScope.drawSwrCoupler(p: CanvasPalette) {
    val midY = p.h * 0.42f
    drawLine(p.trace, Offset(p.w * 0.12f, midY), Offset(p.w * 0.88f, midY), p.stroke.width + 1f)
    drawCircle(if (p.hi == 0) p.amber else p.cobalt, radius = 20f, center = Offset(p.w * 0.50f, midY), style = p.stroke)
    drawLine(
        if (p.hi == 1) p.amber else p.trace,
        Offset(p.w * 0.34f, midY + 20f),
        Offset(p.w * 0.34f, p.h * 0.78f),
        p.stroke.width,
    )
    drawCircle(if (p.hi == 1) p.amber else p.cobalt, radius = 6f, center = Offset(p.w * 0.34f, p.h * 0.78f))
    drawLine(
        if (p.hi == 2) p.amber else p.trace,
        Offset(p.w * 0.66f, midY + 20f),
        Offset(p.w * 0.66f, p.h * 0.78f),
        p.stroke.width,
    )
    drawCircle(if (p.hi == 2) p.amber else p.cobalt, radius = 6f, center = Offset(p.w * 0.66f, p.h * 0.78f))
}
