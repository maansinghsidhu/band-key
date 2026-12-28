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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.bandkey.domain.AntennaType
import com.northfield.bandkey.domain.DipoleCalculationResult
import com.northfield.bandkey.ui.theme.TacticalAmber
import com.northfield.bandkey.ui.theme.TacticalCobalt
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun DipoleGeometryCanvas(
    result: DipoleCalculationResult,
    swr: Double,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
    val traceColor = MaterialTheme.colorScheme.onSurface
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainer

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(156.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceBg)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .semantics { contentDescription = result.antennaType.name },
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        for (i in 1..6) {
            val gx = w * (i / 7f)
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
        }
        for (j in 1..3) {
            val gy = h * (j / 4f)
            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
        }

        val reflection = ((swr - 1.0) / (swr + 1.0)).coerceIn(0.0, 0.9).toFloat()

        when (result.antennaType) {
            AntennaType.HALF_WAVE_DIPOLE -> {
                val topY = h * 0.28f
                val span = w * 0.38f

                // Radiating dipole legs
                drawLine(
                    TacticalAmber,
                    Offset(cx - span, topY),
                    Offset(cx - 14f, topY),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    TacticalAmber,
                    Offset(cx + 14f, topY),
                    Offset(cx + span, topY),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round,
                )

                // Current distribution standing wave envelope along dipole
                val wavePath = Path().apply {
                    val steps = 48
                    for (s in 0..steps) {
                        val t = s.toFloat() / steps
                        val px = (cx - span) + t * (span * 2f)
                        val amp = sin(t * PI).toFloat() * 18f
                        if (s == 0) moveTo(px, topY - amp) else lineTo(px, topY - amp)
                    }
                }
                drawPath(
                    wavePath,
                    color = TacticalCobalt.copy(alpha = 0.85f),
                    style = Stroke(
                        width = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                    ),
                )

                // 1:1 Balun center insulator & coax drop
                drawCircle(traceColor, radius = 10f, center = Offset(cx, topY), style = Stroke(width = 3f))
                drawLine(traceColor, Offset(cx, topY + 10f), Offset(cx, h * 0.90f), strokeWidth = 4f)

                // Standing-wave ripple along coax proportional to SWR
                drawCoaxSwrEnvelope(cx, topY + 14f, h * 0.88f, reflection, TacticalAmber)
            }
            AntennaType.QUARTER_WAVE_VERTICAL -> {
                val baseY = h * 0.72f
                val tipY = h * 0.16f

                // Vertical whip
                drawLine(TacticalAmber, Offset(cx, baseY), Offset(cx, tipY), strokeWidth = 6f, cap = StrokeCap.Round)
                drawCircle(TacticalAmber, radius = 6f, center = Offset(cx, tipY))

                // Sloping counterpoise radials
                drawLine(
                    TacticalCobalt,
                    Offset(cx, baseY),
                    Offset(cx - w * 0.28f, h * 0.88f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    TacticalCobalt,
                    Offset(cx, baseY),
                    Offset(cx + w * 0.28f, h * 0.88f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    TacticalCobalt,
                    Offset(cx, baseY),
                    Offset(cx - w * 0.14f, h * 0.92f),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    TacticalCobalt,
                    Offset(cx, baseY),
                    Offset(cx + w * 0.14f, h * 0.92f),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round,
                )

                drawCircle(traceColor, radius = 7f, center = Offset(cx, baseY))
                drawCoaxSwrEnvelope(cx, baseY + 6f, h * 0.96f, reflection, Color(0xFFD97706))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCoaxSwrEnvelope(
    cx: Float,
    yStart: Float,
    yEnd: Float,
    reflection: Float,
    color: Color,
) {
    if (reflection <= 0.02f) return
    val amp = 4f + reflection * 18f
    val path = Path().apply {
        val steps = 32
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val py = yStart + t * (yEnd - yStart)
            val dx = sin(t * 3f * PI).toFloat() * amp
            if (i == 0) moveTo(cx + dx, py) else lineTo(cx + dx, py)
        }
    }
    drawPath(path, color = color.copy(alpha = 0.75f), style = Stroke(width = 2.2f))
}
