package com.northfield.inkmatrix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.northfield.inkmatrix.domain.MatrixCostEngine
import com.northfield.inkmatrix.domain.QuoteBreakdown
import com.northfield.inkmatrix.domain.QuoteInput
import com.northfield.inkmatrix.ui.theme.TabularNumericStyle

@Composable
fun TopSwatchHeader(
    quoteInput: QuoteInput,
    breakdown: QuoteBreakdown,
    isProActive: Boolean,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Pantone Registration Mark
            Box(
                modifier =
                    Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(colors.secondaryContainer),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quoteInput.jobTitle.ifBlank { stringResource(R.string.app_name) },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        stringResource(
                            R.string.header_total_pieces,
                            breakdown.totalPieces,
                        ) + " · " +
                            stringResource(
                                R.string.header_unit_price,
                                MatrixCostEngine.formatCurrency(breakdown.effectiveUnitPriceCents),
                            ),
                    style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                    color = colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isProActive) colors.primaryContainer else colors.surfaceContainerHigh,
                        )
                        .border(
                            1.dp,
                            if (isProActive) colors.primary else colors.outlineVariant,
                            RoundedCornerShape(50),
                        )
                        .clickable { onOpenPaywall() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("tag_pro_badge"),
            ) {
                Text(
                    text =
                        if (isProActive) {
                            stringResource(R.string.header_pro_badge)
                        } else {
                            stringResource(R.string.header_free_badge)
                        },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isProActive) colors.onPrimaryContainer else colors.onSurface,
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier =
                    Modifier
                        .size(48.dp)
                        .testTag("tag_btn_settings"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.action_settings),
                    tint = colors.onSurface,
                )
            }
        }
    }
}
