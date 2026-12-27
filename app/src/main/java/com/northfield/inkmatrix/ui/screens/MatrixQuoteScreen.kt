package com.northfield.inkmatrix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.northfield.inkmatrix.domain.DecorationProcess
import com.northfield.inkmatrix.domain.GarmentSize
import com.northfield.inkmatrix.domain.InkType
import com.northfield.inkmatrix.domain.MatrixCostEngine
import com.northfield.inkmatrix.domain.PricingMode
import com.northfield.inkmatrix.domain.PrintPlacement
import com.northfield.inkmatrix.domain.QuoteBreakdown
import com.northfield.inkmatrix.domain.QuoteInput
import com.northfield.inkmatrix.domain.SizeLineSummary
import com.northfield.inkmatrix.ui.theme.TabularNumericStyle

@Composable
fun MatrixQuoteScreen(
    input: QuoteInput,
    breakdown: QuoteBreakdown,
    onSelectProcess: (DecorationProcess) -> Unit,
    onSelectPricingMode: (PricingMode) -> Unit,
    onUpdateJobTitle: (String) -> Unit,
    onUpdateClientName: (String) -> Unit,
    onAdjustSize: (GarmentSize, Int) -> Unit,
    onPresetRun: (Int) -> Unit,
    onZeroAllSizes: () -> Unit,
    onSaveQuote: () -> Unit,
    onNewRushQuote: () -> Unit,
    onSelectInkType: (InkType) -> Unit,
    onSelectPlacement: (PrintPlacement) -> Unit,
    onAdjustBlankCost: (Long) -> Unit,
    onAdjustExtendedUpcharge: (Long) -> Unit,
    onAdjustTargetMargin: (Int) -> Unit,
    onAdjustSetupFee: (Long) -> Unit,
    onAdjustStitchCount: (Int) -> Unit,
    onAdjustMachineSpm: (Int) -> Unit,
    onAdjustHoopingMin: (Double) -> Unit,
    onAdjustDigitizingFee: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ProcessAndPricingSelectors(
                process = input.decorationProcess,
                pricingMode = input.pricingMode,
                onSelectProcess = onSelectProcess,
                onSelectPricingMode = onSelectPricingMode,
            )
        }

        item {
            LiveQuoteBreakdownCard(
                breakdown = breakdown,
                onSaveQuote = onSaveQuote,
                onNewRushQuote = onNewRushQuote,
            )
        }

        item {
            SizeRunMatrixSection(
                breakdown = breakdown,
                onAdjustSize = onAdjustSize,
                onPresetRun = onPresetRun,
                onZeroAllSizes = onZeroAllSizes,
            )
        }

        item {
            JobAndProcessParametersCard(
                input = input,
                onUpdateJobTitle = onUpdateJobTitle,
                onUpdateClientName = onUpdateClientName,
                onSelectInkType = onSelectInkType,
                onSelectPlacement = onSelectPlacement,
                onAdjustBlankCost = onAdjustBlankCost,
                onAdjustExtendedUpcharge = onAdjustExtendedUpcharge,
                onAdjustTargetMargin = onAdjustTargetMargin,
                onAdjustSetupFee = onAdjustSetupFee,
                onAdjustStitchCount = onAdjustStitchCount,
                onAdjustMachineSpm = onAdjustMachineSpm,
                onAdjustHoopingMin = onAdjustHoopingMin,
                onAdjustDigitizingFee = onAdjustDigitizingFee,
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun ProcessAndPricingSelectors(
    process: DecorationProcess,
    pricingMode: PricingMode,
    onSelectProcess: (DecorationProcess) -> Unit,
    onSelectPricingMode: (PricingMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = process == DecorationProcess.SCREEN_PRINT,
                onClick = { onSelectProcess(DecorationProcess.SCREEN_PRINT) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("tag_process_screen_print"),
            ) {
                Text(
                    text = stringResource(R.string.process_screen_print),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SegmentedButton(
                selected = process == DecorationProcess.EMBROIDERY,
                onClick = { onSelectProcess(DecorationProcess.EMBROIDERY) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("tag_process_embroidery"),
            ) {
                Text(
                    text = stringResource(R.string.process_embroidery),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = pricingMode == PricingMode.RETAIL,
                onClick = { onSelectPricingMode(PricingMode.RETAIL) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("tag_pricing_retail"),
            ) {
                Text(
                    text = stringResource(R.string.pricing_retail),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SegmentedButton(
                selected = pricingMode == PricingMode.CONTRACT,
                onClick = { onSelectPricingMode(PricingMode.CONTRACT) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("tag_pricing_contract"),
            ) {
                Text(
                    text = stringResource(R.string.pricing_contract),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LiveQuoteBreakdownCard(
    breakdown: QuoteBreakdown,
    onSaveQuote: () -> Unit,
    onNewRushQuote: () -> Unit,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.section_cost_summary),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text =
                            stringResource(
                                R.string.metric_active_tier,
                                breakdown.activeTier.minQuantity,
                                breakdown.activeTier.discountPercent,
                            ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary,
                    )
                }
                Text(
                    text = MatrixCostEngine.formatCurrency(breakdown.quoteTotalCents),
                    style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.headlineMedium.fontSize),
                    color = colors.primary,
                    modifier = Modifier.testTag("tag_metric_quote_total"),
                )
            }

            if (breakdown.totalPieces == 0) {
                Text(
                    text = stringResource(R.string.metric_empty_run_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricPill(
                        label = stringResource(R.string.metric_per_piece),
                        value = MatrixCostEngine.formatCurrency(breakdown.effectiveUnitPriceCents),
                        tag = "tag_metric_unit_price",
                        modifier = Modifier.weight(1f),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_break_even),
                        value = MatrixCostEngine.formatCurrency(breakdown.breakEvenUnitCents),
                        tag = "tag_metric_break_even",
                        modifier = Modifier.weight(1f),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_runtime),
                        value = "${breakdown.productionMinutesTotal}m",
                        tag = "tag_metric_runtime",
                        modifier = Modifier.weight(1f),
                    )
                }

                breakdown.nextTierNudge?.let { nudge ->
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text =
                                stringResource(
                                    R.string.metric_next_tier_nudge,
                                    nudge.piecesNeeded,
                                    nudge.nextMinQuantity,
                                    MatrixCostEngine.formatCurrency(nudge.projectedUnitPriceCents),
                                ),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onPrimaryContainer,
                        )
                    }
                }

                HorizontalDivider(color = colors.outlineVariant)
                CostDetailRow(
                    label = stringResource(R.string.metric_blank_cost),
                    value =
                        MatrixCostEngine.formatCurrency(
                            breakdown.blankSubtotalCents + breakdown.extendedUpchargeTotalCents,
                        ),
                )
                CostDetailRow(
                    label = stringResource(R.string.metric_setup_fees),
                    value =
                        MatrixCostEngine.formatCurrency(
                            breakdown.setupAndReclaimCents + breakdown.digitizingTotalCents,
                        ),
                )
                CostDetailRow(
                    label = stringResource(R.string.metric_process_fees),
                    value =
                        MatrixCostEngine.formatCurrency(
                            breakdown.inkOrStitchProcessCents + breakdown.flashCureTotalCents,
                        ),
                )
                CostDetailRow(
                    label = stringResource(R.string.metric_profit),
                    value =
                        "${MatrixCostEngine.formatCurrency(breakdown.profitTotalCents)} " +
                            "(${MatrixCostEngine.formatPercent(breakdown.realizedMarginPercent)})",
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onSaveQuote,
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("tag_btn_save_quote"),
                ) {
                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.action_save_quote), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onNewRushQuote,
                    modifier =
                        Modifier
                            .weight(1f)
                            .testTag("tag_btn_new_quote"),
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.action_new_quote), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceContainerHigh)
                .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
            color = colors.onSurface,
            modifier = Modifier.testTag(tag),
            maxLines = 1,
        )
    }
}

@Composable
private fun CostDetailRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SizeRunMatrixSection(
    breakdown: QuoteBreakdown,
    onAdjustSize: (GarmentSize, Int) -> Unit,
    onPresetRun: (Int) -> Unit,
    onZeroAllSizes: () -> Unit,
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
            Text(
                text = stringResource(R.string.section_size_matrix),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = false,
                    onClick = { onPresetRun(12) },
                    label = { Text(stringResource(R.string.quick_fill_12)) },
                    modifier = Modifier.testTag("tag_quick_fill_12"),
                )
                FilterChip(
                    selected = false,
                    onClick = { onPresetRun(24) },
                    label = { Text(stringResource(R.string.quick_fill_24)) },
                    modifier = Modifier.testTag("tag_quick_fill_24"),
                )
                FilterChip(
                    selected = false,
                    onClick = { onPresetRun(48) },
                    label = { Text(stringResource(R.string.quick_fill_48)) },
                    modifier = Modifier.testTag("tag_quick_fill_48"),
                )
                FilterChip(
                    selected = false,
                    onClick = onZeroAllSizes,
                    label = { Text(stringResource(R.string.quick_fill_clear)) },
                    modifier = Modifier.testTag("tag_quick_fill_clear"),
                )
            }

            SizeGroupBlock(
                title = stringResource(R.string.label_standard_group),
                lines = breakdown.sizeLines.filter { !it.size.isYouth && !it.size.isExtendedSize },
                onAdjustSize = onAdjustSize,
            )
            SizeGroupBlock(
                title = stringResource(R.string.label_extended_group),
                lines = breakdown.sizeLines.filter { it.size.isExtendedSize },
                onAdjustSize = onAdjustSize,
            )
            SizeGroupBlock(
                title = stringResource(R.string.label_youth_group),
                lines = breakdown.sizeLines.filter { it.size.isYouth },
                onAdjustSize = onAdjustSize,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SizeGroupBlock(
    title: String,
    lines: List<SizeLineSummary>,
    onAdjustSize: (GarmentSize, Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 2,
        ) {
            lines.forEach { line ->
                SizeStepperCell(
                    line = line,
                    onAdjustSize = onAdjustSize,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SizeStepperCell(
    line: SizeLineSummary,
    onAdjustSize: (GarmentSize, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val isActive = line.quantity > 0
    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isActive) colors.surfaceContainerHigh else colors.surface)
                .border(
                    1.dp,
                    if (isActive) colors.primary else colors.outlineVariant,
                    RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = { onAdjustSize(line.size, -1) },
            modifier =
                Modifier
                    .size(48.dp)
                    .testTag("tag_dec_${line.size.shortCode}"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Remove,
                contentDescription = stringResource(R.string.cd_decrement_size, line.size.shortCode),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = line.size.shortCode,
                style = MaterialTheme.typography.labelLarge,
                color = if (line.size.isExtendedSize) colors.secondary else colors.onSurface,
            )
            Text(
                text = line.quantity.toString(),
                style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                color = colors.primary,
                modifier = Modifier.testTag("tag_qty_${line.size.shortCode}"),
            )
        }

        IconButton(
            onClick = { onAdjustSize(line.size, 1) },
            modifier =
                Modifier
                    .size(48.dp)
                    .testTag("tag_inc_${line.size.shortCode}"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = stringResource(R.string.cd_increment_size, line.size.shortCode),
            )
        }
    }
}

@Composable
private fun JobAndProcessParametersCard(
    input: QuoteInput,
    onUpdateJobTitle: (String) -> Unit,
    onUpdateClientName: (String) -> Unit,
    onSelectInkType: (InkType) -> Unit,
    onSelectPlacement: (PrintPlacement) -> Unit,
    onAdjustBlankCost: (Long) -> Unit,
    onAdjustExtendedUpcharge: (Long) -> Unit,
    onAdjustTargetMargin: (Int) -> Unit,
    onAdjustSetupFee: (Long) -> Unit,
    onAdjustStitchCount: (Int) -> Unit,
    onAdjustMachineSpm: (Int) -> Unit,
    onAdjustHoopingMin: (Double) -> Unit,
    onAdjustDigitizingFee: (Long) -> Unit,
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
            Text(
                text = stringResource(R.string.section_job_details),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            OutlinedTextField(
                value = input.jobTitle,
                onValueChange = onUpdateJobTitle,
                label = { Text(stringResource(R.string.label_job_title)) },
                singleLine = true,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("tag_input_job_title"),
            )
            OutlinedTextField(
                value = input.clientName,
                onValueChange = onUpdateClientName,
                label = { Text(stringResource(R.string.label_client_name)) },
                singleLine = true,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("tag_input_client_name"),
            )

            Text(
                text = "${stringResource(R.string.label_garment_blank)}: ${input.garmentBlankName}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )

            StepperParamRow(
                label = stringResource(R.string.label_blank_cost),
                valueText = MatrixCostEngine.formatCurrency(input.blankUnitCostCents),
                onDec = { onAdjustBlankCost(-50L) },
                onInc = { onAdjustBlankCost(50L) },
                tagPrefix = "blank_cost",
            )
            StepperParamRow(
                label = stringResource(R.string.label_upcharge_2xl),
                valueText = MatrixCostEngine.formatCurrency(input.extendedUpchargeCents),
                onDec = { onAdjustExtendedUpcharge(-50L) },
                onInc = { onAdjustExtendedUpcharge(50L) },
                tagPrefix = "upcharge_2xl",
            )
            StepperParamRow(
                label = stringResource(R.string.label_target_margin),
                valueText = "${input.targetMarginPercent}%",
                onDec = { onAdjustTargetMargin(-5) },
                onInc = { onAdjustTargetMargin(5) },
                tagPrefix = "margin",
            )

            PlacementSelectorRow(selected = input.placement, onSelect = onSelectPlacement)

            if (input.decorationProcess == DecorationProcess.SCREEN_PRINT) {
                InkSelectorRow(selected = input.inkType, onSelect = onSelectInkType)
                StepperParamRow(
                    label = stringResource(R.string.label_setup_per_screen),
                    valueText = MatrixCostEngine.formatCurrency(input.setupFeePerScreenCents),
                    onDec = { onAdjustSetupFee(-500L) },
                    onInc = { onAdjustSetupFee(500L) },
                    tagPrefix = "setup_screen",
                )
            } else {
                StepperParamRow(
                    label = stringResource(R.string.label_stitch_count),
                    valueText = "${input.stitchCount}",
                    onDec = { onAdjustStitchCount(-1000) },
                    onInc = { onAdjustStitchCount(1000) },
                    tagPrefix = "stitch_count",
                )
                StepperParamRow(
                    label = stringResource(R.string.label_machine_spm),
                    valueText = "${input.machineSpm}",
                    onDec = { onAdjustMachineSpm(-50) },
                    onInc = { onAdjustMachineSpm(50) },
                    tagPrefix = "machine_spm",
                )
                StepperParamRow(
                    label = stringResource(R.string.label_hooping_min),
                    valueText = "${input.hoopingMinutesPerPiece}",
                    onDec = { onAdjustHoopingMin(-0.5) },
                    onInc = { onAdjustHoopingMin(0.5) },
                    tagPrefix = "hooping",
                )
                StepperParamRow(
                    label = stringResource(R.string.label_digitizing_fee),
                    valueText = MatrixCostEngine.formatCurrency(input.digitizingFeeCents),
                    onDec = { onAdjustDigitizingFee(-500L) },
                    onInc = { onAdjustDigitizingFee(500L) },
                    tagPrefix = "digitizing",
                )
            }
        }
    }
}

@Composable
fun StepperParamRow(
    label: String,
    valueText: String,
    onDec: () -> Unit,
    onInc: () -> Unit,
    tagPrefix: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDec,
                modifier =
                    Modifier
                        .size(48.dp)
                        .testTag("tag_dec_$tagPrefix"),
            ) {
                Icon(Icons.Outlined.Remove, contentDescription = label)
            }
            Text(
                text = valueText,
                style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.titleSmall.fontSize),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("tag_val_$tagPrefix"),
            )
            IconButton(
                onClick = onInc,
                modifier =
                    Modifier
                        .size(48.dp)
                        .testTag("tag_inc_$tagPrefix"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = label)
            }
        }
    }
}

@Composable
private fun PlacementSelectorRow(
    selected: PrintPlacement,
    onSelect: (PrintPlacement) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.label_placement), style = MaterialTheme.typography.labelLarge)
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PrintPlacement.entries.forEach { placement ->
                val labelRes =
                    when (placement) {
                        PrintPlacement.LEFT_CHEST -> R.string.placement_left_chest
                        PrintPlacement.FULL_FRONT -> R.string.placement_full_front
                        PrintPlacement.FULL_BACK -> R.string.placement_full_back
                        PrintPlacement.SLEEVE -> R.string.placement_sleeve
                        PrintPlacement.CAP_FRONT -> R.string.placement_cap_front
                    }
                FilterChip(
                    selected = selected == placement,
                    onClick = { onSelect(placement) },
                    label = { Text(stringResource(labelRes)) },
                )
            }
        }
    }
}

@Composable
private fun InkSelectorRow(
    selected: InkType,
    onSelect: (InkType) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.label_ink_type), style = MaterialTheme.typography.labelLarge)
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            InkType.entries.forEach { ink ->
                val labelRes =
                    when (ink) {
                        InkType.PLASTISOL -> R.string.ink_plastisol
                        InkType.WATER_BASED -> R.string.ink_water_based
                        InkType.DISCHARGE -> R.string.ink_discharge
                        InkType.PUFF_SPECIALTY -> R.string.ink_puff
                    }
                FilterChip(
                    selected = selected == ink,
                    onClick = { onSelect(ink) },
                    label = { Text(stringResource(labelRes)) },
                )
            }
        }
    }
}
