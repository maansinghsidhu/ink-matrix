package com.northfield.inkmatrix.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.inkmatrix.R
import com.northfield.inkmatrix.data.local.SavedQuoteRecord
import com.northfield.inkmatrix.domain.ArtworkSpecAnalysis
import com.northfield.inkmatrix.domain.GarmentBlank
import com.northfield.inkmatrix.domain.MatrixCostEngine
import com.northfield.inkmatrix.ui.theme.TabularNumericStyle

@Composable
fun CatalogAiScreen(
    blanks: List<GarmentBlank>,
    savedQuotes: List<SavedQuoteRecord>,
    aiAnalysis: ArtworkSpecAnalysis?,
    isAnalyzing: Boolean,
    onPickImageUri: (Uri) -> Unit,
    onRunSampleScan: () -> Unit,
    onApplyAiSpecs: () -> Unit,
    onSelectBlank: (GarmentBlank) -> Unit,
    onOpenAddBlank: () -> Unit,
    onLoadQuote: (SavedQuoteRecord) -> Unit,
    onRequestDeleteQuote: (SavedQuoteRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    val photoPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                onPickImageUri(uri)
            }
        }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ArtworkAiCard(
                analysis = aiAnalysis,
                isAnalyzing = isAnalyzing,
                onPickMockup = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                onRunSampleScan = onRunSampleScan,
                onApplyAiSpecs = onApplyAiSpecs,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.catalog_blanks_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.catalog_blanks_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = onOpenAddBlank,
                    modifier = Modifier.testTag("tag_btn_add_blank"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(stringResource(R.string.action_add_blank), maxLines = 1)
                }
            }
        }

        items(blanks, key = { it.id }) { blank ->
            BlankItemCard(blank = blank, onSelect = { onSelectBlank(blank) })
        }

        item {
            Text(
                text = stringResource(R.string.catalog_saved_quotes_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (savedQuotes.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Text(
                        text = stringResource(R.string.catalog_saved_quotes_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        } else {
            items(savedQuotes, key = { it.entity.id }) { record ->
                SavedQuoteCard(
                    record = record,
                    onLoad = { onLoadQuote(record) },
                    onDelete = { onRequestDeleteQuote(record) },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun ArtworkAiCard(
    analysis: ArtworkSpecAnalysis?,
    isAnalyzing: Boolean,
    onPickMockup: () -> Unit,
    onRunSampleScan: () -> Unit,
    onApplyAiSpecs: () -> Unit,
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = colors.primary)
                Text(
                    text = stringResource(R.string.catalog_ai_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = stringResource(R.string.catalog_ai_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onPickMockup,
                    enabled = !isAnalyzing,
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("tag_btn_pick_artwork"),
                ) {
                    Icon(Icons.Outlined.ImageSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(
                        text = stringResource(R.string.action_pick_artwork),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onRunSampleScan,
                    enabled = !isAnalyzing,
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("tag_btn_sample_ai_scan"),
                ) {
                    Text(
                        text = stringResource(R.string.action_run_sample_scan),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (isAnalyzing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(stringResource(R.string.ai_status_analyzing), style = MaterialTheme.typography.bodySmall)
                }
            }

            analysis?.let { spec ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceContainerHigh)
                            .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text =
                                if (spec.isOfflineFallback) {
                                    stringResource(R.string.ai_offline_badge)
                                } else {
                                    stringResource(R.string.ai_live_badge)
                                },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onPrimaryContainer,
                        )
                    }
                    Text(
                        text =
                            stringResource(R.string.ai_result_colors, spec.colorCount) + " · " +
                                stringResource(R.string.ai_result_stitches, spec.estimatedStitches) + " · " +
                                stringResource(R.string.ai_result_size, spec.printWidthInches, spec.printHeightInches),
                        style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize),
                        color = colors.onSurface,
                    )
                    Text(
                        text = spec.recommendedMeshOrStabilizer,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary,
                    )
                    Text(
                        text = spec.placementNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Button(
                        onClick = onApplyAiSpecs,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .testTag("tag_btn_apply_ai_specs"),
                    ) {
                        Text(stringResource(R.string.action_apply_ai_to_quote))
                    }
                }
            }
        }
    }
}

@Composable
private fun BlankItemCard(
    blank: GarmentBlank,
    onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onSelect)
                .testTag("tag_blank_${blank.id}"),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(blank.name, style = MaterialTheme.typography.titleSmall)
                Text("${blank.styleCode} · ${blank.category}", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = MatrixCostEngine.formatCurrency(blank.baseCostCents),
                style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                color = colors.primary,
            )
        }
    }
}

@Composable
private fun SavedQuoteCard(
    record: SavedQuoteRecord,
    onLoad: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onLoad)
                .testTag("tag_saved_quote_${record.entity.id}"),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(record.entity.jobTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                    text =
                        "${record.entity.clientName} · ${record.entity.totalPieces} pcs · " +
                            MatrixCostEngine.formatCurrency(record.entity.quoteTotalCents),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.action_delete),
                )
            }
        }
    }
}
