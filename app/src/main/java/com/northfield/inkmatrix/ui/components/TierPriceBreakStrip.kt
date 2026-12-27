package com.northfield.inkmatrix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.inkmatrix.R
import com.northfield.inkmatrix.domain.QuoteBreakdown
import com.northfield.inkmatrix.domain.TierBreak
import com.northfield.inkmatrix.ui.WorkspaceTab
import com.northfield.inkmatrix.ui.theme.TabularNumericStyle

@Composable
fun TierPriceBreakStrip(
    tierBreaks: List<TierBreak>,
    breakdown: QuoteBreakdown,
    activeTab: WorkspaceTab,
    onJumpTier: (Int) -> Unit,
    onSelectTab: (WorkspaceTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surfaceContainerLow,
        tonalElevation = 3.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
        ) {
            HorizontalDivider(color = colors.outlineVariant)
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tierBreaks.drop(1).forEach { tier ->
                    val isCurrent = breakdown.activeTier.minQuantity == tier.minQuantity
                    val isReached = breakdown.totalPieces >= tier.minQuantity
                    Box(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isCurrent -> colors.primary
                                        isReached -> colors.primaryContainer
                                        else -> colors.surfaceContainerHigh
                                    },
                                )
                                .border(
                                    1.dp,
                                    if (isCurrent) colors.primary else colors.outlineVariant,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable { onJumpTier(tier.minQuantity) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("tag_tier_chip_${tier.minQuantity}"),
                    ) {
                        Text(
                            text = "${tier.minQuantity}+ (-${tier.discountPercent}%)",
                            style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                            color =
                                when {
                                    isCurrent -> colors.onPrimary
                                    isReached -> colors.onPrimaryContainer
                                    else -> colors.onSurfaceVariant
                                },
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                StripNavButton(
                    label = stringResource(R.string.nav_matrix),
                    icon = Icons.Outlined.GridOn,
                    selected = activeTab == WorkspaceTab.MATRIX,
                    tag = "tag_tab_matrix",
                    onClick = { onSelectTab(WorkspaceTab.MATRIX) },
                    modifier = Modifier.weight(1f),
                )
                StripNavButton(
                    label = stringResource(R.string.nav_canvas),
                    icon = Icons.Outlined.Palette,
                    selected = activeTab == WorkspaceTab.HEATMAP,
                    tag = "tag_tab_heatmap",
                    onClick = { onSelectTab(WorkspaceTab.HEATMAP) },
                    modifier = Modifier.weight(1f),
                )
                StripNavButton(
                    label = stringResource(R.string.nav_catalog),
                    icon = Icons.Outlined.QrCodeScanner,
                    selected = activeTab == WorkspaceTab.CATALOG_AI,
                    tag = "tag_tab_catalog",
                    onClick = { onSelectTab(WorkspaceTab.CATALOG_AI) },
                    modifier = Modifier.weight(1f),
                )
                StripNavButton(
                    label = stringResource(R.string.nav_export),
                    icon = Icons.Outlined.IosShare,
                    selected = activeTab == WorkspaceTab.EXPORT_PRO,
                    tag = "tag_tab_export",
                    onClick = { onSelectTab(WorkspaceTab.EXPORT_PRO) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StripNavButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier =
            modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) colors.primaryContainer else colors.surfaceContainerLow)
                .clickable(onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 6.dp)
                .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
