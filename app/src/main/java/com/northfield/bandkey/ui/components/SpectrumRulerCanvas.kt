package com.northfield.bandkey.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.bandkey.domain.BandAllocation
import com.northfield.bandkey.domain.LicenseClass
import com.northfield.bandkey.ui.theme.TacticalAmber
import com.northfield.bandkey.ui.theme.TacticalCobalt
import com.northfield.bandkey.ui.theme.TacticalEmerald

@Composable
fun SpectrumRulerCanvas(
    bands: List<BandAllocation>,
    selectedBand: BandAllocation,
    onSelectBand: (BandAllocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainer
    val selectedOutline = MaterialTheme.colorScheme.onSurface

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceBg)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .pointerInput(bands) {
                detectTapGestures { offset ->
                    if (bands.isEmpty()) return@detectTapGestures
                    val padX = 12f
                    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                    val normalized = ((offset.x - padX) / usableW).coerceIn(0f, 0.9999f)
                    val index = (normalized * bands.size).toInt().coerceIn(0, bands.lastIndex)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectBand(bands[index])
                }
            }
            .semantics { contentDescription = selectedBand.bandName },
    ) {
        val w = size.width
        val h = size.height
        if (bands.isEmpty()) return@Canvas

        // Baseline ruler axis
        drawLine(gridColor, Offset(12f, h * 0.78f), Offset(w - 12f, h * 0.78f), strokeWidth = 2f)

        val padX = 12f
        val usableW = (w - padX * 2).coerceAtLeast(1f)
        val slotW = usableW / bands.size

        bands.forEachIndexed { idx, band ->
            val x = padX + idx * slotW
            val isSelected = band.id == selectedBand.id
            val barColor = when {
                LicenseClass.TECHNICIAN in band.allowedClasses -> TacticalAmber
                LicenseClass.GENERAL in band.allowedClasses -> TacticalCobalt
                else -> TacticalEmerald
            }
            val barTop = if (isSelected) h * 0.16f else h * 0.28f
            val barHeight = (h * 0.72f) - barTop

            drawRoundRect(
                color = barColor.copy(alpha = if (isSelected) 0.95f else 0.52f),
                topLeft = Offset(x + 3f, barTop),
                size = Size((slotW - 6f).coerceAtLeast(6f), barHeight),
                cornerRadius = CornerRadius(6f, 6f),
            )

            if (isSelected) {
                drawRoundRect(
                    color = selectedOutline,
                    topLeft = Offset(x + 2f, barTop - 2f),
                    size = Size((slotW - 4f).coerceAtLeast(8f), barHeight + 4f),
                    cornerRadius = CornerRadius(7f, 7f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
                )
            }

            // Ruler tick mark
            val cx = x + slotW / 2f
            drawLine(gridColor, Offset(cx, h * 0.78f), Offset(cx, h * 0.88f), strokeWidth = 2f)
        }
    }
}
