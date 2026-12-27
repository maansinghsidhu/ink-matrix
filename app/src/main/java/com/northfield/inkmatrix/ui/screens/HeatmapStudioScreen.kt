package com.northfield.inkmatrix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.inkmatrix.R
import com.northfield.inkmatrix.domain.ColorStation
import com.northfield.inkmatrix.domain.MatrixCostEngine
import com.northfield.inkmatrix.domain.QuoteBreakdown
import com.northfield.inkmatrix.domain.QuoteInput
import com.northfield.inkmatrix.ui.components.PantoneMatrixCanvas
import com.northfield.inkmatrix.ui.theme.TabularNumericStyle

private data class PantonePreset(
    val name: String,
    val hex: Long,
)

private val PANTONE_PRESETS =
    listOf(
        PantonePreset("PMS 2665 C Violet", 0xFF5B3CC4L),
        PantonePreset("PMS 1788 C Coral", 0xFFF2545BL),
        PantonePreset("PMS 3272 C Teal", 0xFF0F6B5CL),
        PantonePreset("PMS Black C", 0xFF16151DL),
        PantonePreset("PMS 1235 C Gold", 0xFFD97706L),
        PantonePreset("PMS 286 C Cobalt", 0xFF2563EBL),
    )

@Composable
fun HeatmapStudioScreen(
    input: QuoteInput,
    breakdown: QuoteBreakdown,
    selectedStationId: String,
    onSelectStation: (String) -> Unit,
    onDragTierBreak: (Int, Int) -> Unit,
    onAddStation: (String, Long) -> Unit,
    onRemoveStation: (String) -> Unit,
    onToggleFlash: (String) -> Unit,
    onCycleMesh: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.canvas_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                )
                Text(
                    text = stringResource(R.string.canvas_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        item {
            PantoneMatrixCanvas(
                stations = input.colorStations,
                selectedStationId = selectedStationId,
                breakdown = breakdown,
                tierBreaks = input.tierBreaks,
                onSelectStation = onSelectStation,
                onDragTierBreak = onDragTierBreak,
            )
        }

        item {
            StationEditorCard(
                stations = input.colorStations,
                selectedStationId = selectedStationId,
                onSelectStation = onSelectStation,
                onAddStation = onAddStation,
                onRemoveStation = onRemoveStation,
                onToggleFlash = onToggleFlash,
                onCycleMesh = onCycleMesh,
            )
        }

        item {
            TierComparisonTableCard(breakdown = breakdown)
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun StationEditorCard(
    stations: List<ColorStation>,
    selectedStationId: String,
    onSelectStation: (String) -> Unit,
    onAddStation: (String, Long) -> Unit,
    onRemoveStation: (String) -> Unit,
    onToggleFlash: (String) -> Unit,
    onCycleMesh: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.canvas_stations_header, stations.size),
                    style = MaterialTheme.typography.titleMedium,
                )
                Button(
                    onClick = {
                        val nextPreset = PANTONE_PRESETS[stations.size % PANTONE_PRESETS.size]
                        onAddStation(nextPreset.name, nextPreset.hex)
                    },
                    enabled = stations.size < 8,
                    modifier = Modifier.testTag("tag_btn_add_station"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(stringResource(R.string.canvas_add_station))
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PANTONE_PRESETS.forEach { preset ->
                    FilterChip(
                        selected = false,
                        onClick = { onAddStation(preset.name, preset.hex) },
                        label = { Text(preset.name) },
                        leadingIcon = {
                            Box(
                                modifier =
                                    Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.hex)),
                            )
                        },
                    )
                }
            }

            stations.forEach { station ->
                val isSelected = station.id == selectedStationId
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) colors.surfaceContainerHigh else colors.surface)
                            .border(
                                1.dp,
                                if (isSelected) colors.primary else colors.outlineVariant,
                                RoundedCornerShape(12.dp),
                            )
                            .clickable { onSelectStation(station.id) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(station.hexColor)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(station.pantoneName, style = MaterialTheme.typography.titleSmall)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.canvas_mesh_count, station.meshCount),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primary,
                                modifier =
                                    Modifier
                                        .clickable { onCycleMesh(station.id) }
                                        .padding(vertical = 4.dp),
                            )
                            Text(
                                text = stringResource(R.string.canvas_flash_cure),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = station.flashRequired,
                        onCheckedChange = { onToggleFlash(station.id) },
                    )
                    IconButton(
                        onClick = { onRemoveStation(station.id) },
                        enabled = stations.size > 1,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.canvas_remove_station),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TierComparisonTableCard(breakdown: QuoteBreakdown) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.canvas_tier_table_title),
                style = MaterialTheme.typography.titleMedium,
            )
            breakdown.tierComparison.forEach { row ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (row.isCurrentTier) colors.primaryContainer else Color.Transparent)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.canvas_tier_row, row.minQuantity, row.discountPercent),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (row.isCurrentTier) colors.onPrimaryContainer else colors.onSurface,
                    )
                    Text(
                        text =
                            "${MatrixCostEngine.formatCurrency(row.unitPriceCents)}/pc · " +
                                MatrixCostEngine.formatCurrency(row.totalPriceCents),
                        style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize),
                        color = if (row.isCurrentTier) colors.onPrimaryContainer else colors.primary,
                    )
                }
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            }
        }
    }
}
