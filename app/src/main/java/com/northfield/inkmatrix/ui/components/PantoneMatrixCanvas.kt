package com.northfield.inkmatrix.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.inkmatrix.R
import com.northfield.inkmatrix.domain.ColorStation
import com.northfield.inkmatrix.domain.QuoteBreakdown
import com.northfield.inkmatrix.domain.TierBreak
import com.northfield.inkmatrix.ui.theme.CoralSwatchAccent
import com.northfield.inkmatrix.ui.theme.SpaceMonoNumericFamily
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PantoneMatrixCanvas(
    stations: List<ColorStation>,
    selectedStationId: String,
    breakdown: QuoteBreakdown,
    tierBreaks: List<TierBreak>,
    onSelectStation: (String) -> Unit,
    onDragTierBreak: (tierIndex: Int, newMinQuantity: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val colors = MaterialTheme.colorScheme
    val maxQty = remember(breakdown.sizeLines) {
        breakdown.sizeLines.maxOfOrNull { it.quantity }?.coerceAtLeast(1) ?: 1
    }
    var draggedTierIndex by remember { mutableStateOf<Int?>(null) }
    var lastHapticSnap by remember { mutableIntStateOf(-1) }

    val labelStyle =
        TextStyle(
            fontFamily = SpaceMonoNumericFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
            fontFeatureSettings = "tnum",
        )

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surfaceContainerLow)
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(16.dp))
                .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.canvas_stations_header, stations.size),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(R.string.canvas_tier_drag_hint),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
        }

        Canvas(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .testTag("tag_pantone_canvas")
                    .pointerInput(stations, tierBreaks) {
                        detectTapGestures { offset ->
                            val stationZoneBottom = size.height * 0.34f
                            if (offset.y <= stationZoneBottom && stations.isNotEmpty()) {
                                val cardW = size.width / stations.size.toFloat()
                                val tappedIdx = (offset.x / cardW).toInt().coerceIn(0, stations.lastIndex)
                                onSelectStation(stations[tappedIdx].id)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    }
                    .pointerInput(tierBreaks) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                val trackTop = size.height * 0.72f
                                if (offset.y >= trackTop) {
                                    val pad = 28f
                                    val trackW = (size.width - pad * 2f).coerceAtLeast(1f)
                                    val best =
                                        tierBreaks.withIndex()
                                            .drop(1)
                                            .minByOrNull { (_, tier) ->
                                                val markerX = pad + (tier.minQuantity.coerceIn(1, 320) / 320f) * trackW
                                                abs(markerX - offset.x)
                                            }
                                    draggedTierIndex = best?.index
                                }
                            },
                            onDragEnd = {
                                draggedTierIndex = null
                                lastHapticSnap = -1
                            },
                            onDragCancel = {
                                draggedTierIndex = null
                                lastHapticSnap = -1
                            },
                            onHorizontalDrag = { change, _ ->
                                val idx = draggedTierIndex ?: return@detectHorizontalDragGestures
                                change.consume()
                                val pad = 28f
                                val trackW = (size.width - pad * 2f).coerceAtLeast(1f)
                                val ratio = ((change.position.x - pad) / trackW).coerceIn(0f, 1f)
                                val qty = (ratio * 320f).roundToInt().coerceIn(4, 320)
                                val snapBucket = qty / 4
                                if (snapBucket != lastHapticSnap) {
                                    lastHapticSnap = snapBucket
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onDragTierBreak(idx, qty)
                            },
                        )
                    },
        ) {
            drawPantoneStationsBand(
                stations = stations,
                selectedId = selectedStationId,
                top = 4f,
                height = size.height * 0.31f,
                borderColor = colors.outlineVariant,
                selectedStroke = colors.primary,
                textMeasurer = textMeasurer,
                labelStyle = labelStyle,
            )

            drawHeatmapMatrixBand(
                breakdown = breakdown,
                maxQty = maxQty,
                top = size.height * 0.39f,
                height = size.height * 0.31f,
                primaryColor = colors.primary,
                trackBg = colors.surfaceContainerHigh,
                textMeasurer = textMeasurer,
                labelStyle = labelStyle,
            )

            drawTierMarkerTrack(
                tierBreaks = tierBreaks,
                totalPieces = breakdown.totalPieces,
                top = size.height * 0.77f,
                height = size.height * 0.21f,
                primaryColor = colors.primary,
                secondaryColor = colors.secondary,
                trackColor = colors.surfaceContainerHigh,
                textMeasurer = textMeasurer,
                labelStyle = labelStyle,
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPantoneStationsBand(
    stations: List<ColorStation>,
    selectedId: String,
    top: Float,
    height: Float,
    borderColor: Color,
    selectedStroke: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    if (stations.isEmpty()) return
    val gap = 8f
    val cardW = ((size.width - gap * (stations.size - 1)) / stations.size.toFloat()).coerceAtLeast(16f)
    stations.forEachIndexed { idx, station ->
        val left = idx * (cardW + gap)
        val isSelected = station.id == selectedId
        val swatchColor = Color(station.hexColor)
        drawRoundRect(
            color = swatchColor,
            topLeft = Offset(left, top),
            size = Size(cardW, height * 0.62f),
            cornerRadius = CornerRadius(10f, 10f),
        )
        // Registration crosshair in top-right corner of swatch
        val cx = left + cardW - 14f
        val cy = top + 14f
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = 5f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f),
        )
        drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - 8f, cy), Offset(cx + 8f, cy), 1.5f)
        drawLine(Color.White.copy(alpha = 0.85f), Offset(cx, cy - 8f), Offset(cx, cy + 8f), 1.5f)

        drawRoundRect(
            color = if (isSelected) selectedStroke else borderColor,
            topLeft = Offset(left, top),
            size = Size(cardW, height),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = if (isSelected) 3.5f else 1.2f),
        )
        val caption = "${station.meshCount}T" + if (station.flashRequired) "⚡" else ""
        drawText(
            textMeasurer = textMeasurer,
            text = caption,
            topLeft = Offset(left + 6f, top + height * 0.68f),
            style = labelStyle,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHeatmapMatrixBand(
    breakdown: QuoteBreakdown,
    maxQty: Int,
    top: Float,
    height: Float,
    primaryColor: Color,
    trackBg: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val lines = breakdown.sizeLines
    if (lines.isEmpty()) return
    val gap = 4f
    val colW = ((size.width - gap * (lines.size - 1)) / lines.size.toFloat()).coerceAtLeast(8f)
    val barAreaH = height * 0.68f

    lines.forEachIndexed { idx, line ->
        val left = idx * (colW + gap)
        drawRoundRect(
            color = trackBg,
            topLeft = Offset(left, top),
            size = Size(colW, barAreaH),
            cornerRadius = CornerRadius(6f, 6f),
        )
        val ratio = (line.quantity.toFloat() / maxQty.toFloat()).coerceIn(0f, 1f)
        if (line.quantity > 0) {
            val fillH = (barAreaH * ratio).coerceAtLeast(6f)
            val fillColor =
                if (line.size.isExtendedSize) {
                    CoralSwatchAccent.copy(alpha = 0.55f + 0.45f * ratio)
                } else {
                    primaryColor.copy(alpha = 0.45f + 0.55f * ratio)
                }
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(left, top + barAreaH - fillH),
                size = Size(colW, fillH),
                cornerRadius = CornerRadius(6f, 6f),
            )
        }
        drawText(
            textMeasurer = textMeasurer,
            text = line.size.shortCode,
            topLeft = Offset(left + 2f, top + barAreaH + 4f),
            style = labelStyle.copy(fontSize = 9.sp),
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTierMarkerTrack(
    tierBreaks: List<TierBreak>,
    totalPieces: Int,
    top: Float,
    height: Float,
    primaryColor: Color,
    secondaryColor: Color,
    trackColor: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val pad = 28f
    val trackW = (size.width - pad * 2f).coerceAtLeast(1f)
    val trackY = top + height * 0.42f

    drawRoundRect(
        color = trackColor,
        topLeft = Offset(pad, trackY - 5f),
        size = Size(trackW, 10f),
        cornerRadius = CornerRadius(5f, 5f),
    )

    val activeRatio = (totalPieces.coerceIn(0, 320) / 320f)
    drawRoundRect(
        color = primaryColor,
        topLeft = Offset(pad, trackY - 5f),
        size = Size(trackW * activeRatio, 10f),
        cornerRadius = CornerRadius(5f, 5f),
    )

    tierBreaks.forEachIndexed { idx, tier ->
        val x = pad + (tier.minQuantity.coerceIn(1, 320) / 320f) * trackW
        val isReached = totalPieces >= tier.minQuantity
        drawCircle(
            color = if (isReached) secondaryColor else primaryColor,
            radius = if (idx == 0) 6f else 9f,
            center = Offset(x, trackY),
        )
        if (idx % 2 == 1 || idx == tierBreaks.lastIndex) {
            drawText(
                textMeasurer = textMeasurer,
                text = "${tier.minQuantity}",
                topLeft = Offset((x - 10f).coerceIn(0f, size.width - 28f), trackY + 12f),
                style = labelStyle.copy(fontSize = 9.sp),
            )
        }
    }
}
