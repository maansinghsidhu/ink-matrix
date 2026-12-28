package com.northfield.inkmatrix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.northfield.inkmatrix.BuildConfig
import com.northfield.inkmatrix.R
import com.northfield.inkmatrix.data.billing.BillingPlanOffer
import com.northfield.inkmatrix.data.billing.BillingUiState
import com.northfield.inkmatrix.data.billing.InkMatrixProducts
import com.northfield.inkmatrix.data.cloud.CloudSyncState
import com.northfield.inkmatrix.data.local.SavedQuoteRecord
import com.northfield.inkmatrix.data.local.ShopPreferences
import com.northfield.inkmatrix.domain.MatrixCostEngine
import com.northfield.inkmatrix.ui.theme.TabularNumericStyle

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun InWindowBottomSheet(
    onDismiss: () -> Unit,
    sheetTag: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .heightIn(max = 760.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .semantics { testTagsAsResourceId = true }
                    .testTag(sheetTag),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = colors.surfaceContainerLow,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.outlineVariant),
                )
                content()
            }
        }
    }
}

@Composable
fun ProPaywallSheet(
    billing: BillingUiState,
    onDismiss: () -> Unit,
    onSelectPlan: (String) -> Unit,
    onRestorePurchases: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    InWindowBottomSheet(onDismiss = onDismiss, sheetTag = "tag_paywall_sheet") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.WorkspacePremium, contentDescription = null, tint = colors.primary)
            Column {
                Text(stringResource(R.string.paywall_title), style = MaterialTheme.typography.headlineSmall)
                Text(
                    stringResource(R.string.paywall_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        PaywallBullet(stringResource(R.string.paywall_feature_ai))
        PaywallBullet(stringResource(R.string.paywall_feature_pdf))
        PaywallBullet(stringResource(R.string.paywall_feature_sync))
        PaywallBullet(stringResource(R.string.paywall_feature_blanks))

        if (billing.hasPendingPurchase) {
            Text(
                text = stringResource(R.string.billing_pending_notice),
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondary,
            )
        }

        billing.offers.forEach { offer ->
            PlanOfferCard(
                offer = offer,
                onClick = { onSelectPlan(offer.productId) },
            )
        }

        billing.statusMessage?.let { msg ->
            Text(msg, style = MaterialTheme.typography.bodySmall, color = colors.secondary)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier.testTag("tag_btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("tag_btn_close_paywall"),
            ) {
                Text(stringResource(R.string.action_close))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun PaywallBullet(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PlanOfferCard(
    offer: BillingPlanOffer,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val titleRes =
        when (offer.productId) {
            InkMatrixProducts.PRO_YEARLY -> R.string.plan_yearly_title
            InkMatrixProducts.PRO_MONTHLY -> R.string.plan_monthly_title
            else -> R.string.plan_lifetime_title
        }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (offer.isBestValue) colors.primaryContainer else colors.surfaceContainerHigh)
                .border(
                    width = if (offer.isBestValue) 2.dp else 1.dp,
                    color = if (offer.isBestValue) colors.primary else colors.outlineVariant,
                    shape = RoundedCornerShape(14.dp),
                )
                .clickable(onClick = onClick)
                .padding(14.dp)
                .testTag("tag_plan_${offer.productId}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            if (offer.isBestValue) {
                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.primary)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.plan_yearly_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onPrimary,
                    )
                }
            }
            Text(stringResource(titleRes), style = MaterialTheme.typography.titleSmall)
        }
        Text(
            text = offer.formattedPrice,
            style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
            color = colors.primary,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SettingsModalSheet(
    preferences: ShopPreferences,
    billing: BillingUiState,
    cloudSync: CloudSyncState,
    onDismiss: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onAdjustHourlyRate: (Long) -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier =
            Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true }
                .testTag("tag_settings_sheet"),
        color = colors.background,
    ) {
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("tag_btn_close_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.action_close),
                        )
                    }
                }
            }

            if (BuildConfig.DEBUG) {
                item {
                    SettingsProPreviewCard(
                        isProPreview = billing.isProPreview,
                        onToggleProPreview = onToggleProPreview,
                    )
                }
            }

            item {
                HorizontalDivider(color = colors.outlineVariant)
                SettingsCloudSyncSection(
                    cloudSync = cloudSync,
                    onSignInGoogle = onSignInGoogle,
                    onSyncNow = onSyncNow,
                    onSignOut = onSignOut,
                )
            }

            item {
                SettingsAppearanceSection(
                    dynamicColorEnabled = preferences.dynamicColorEnabled,
                    onToggleDynamicColor = onToggleDynamicColor,
                )
            }

            item {
                Text(stringResource(R.string.settings_shop_rates_title), style = MaterialTheme.typography.titleMedium)
                StepperParamRow(
                    label = stringResource(R.string.settings_hourly_rate),
                    valueText = MatrixCostEngine.formatCurrency(preferences.shopHourlyRateCents),
                    onDec = { onAdjustHourlyRate(-200L) },
                    onInc = { onAdjustHourlyRate(200L) },
                    tagPrefix = "shop_hourly_rate",
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.settings_privacy_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsProPreviewCard(
    isProPreview: Boolean,
    onToggleProPreview: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = { onToggleProPreview(!isProPreview) },
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = false) {
                    role = Role.Switch
                    toggleableState = ToggleableState(isProPreview)
                }
                .testTag("tag_switch_pro_preview"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.settings_pro_preview_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    stringResource(R.string.settings_pro_preview_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Switch(checked = isProPreview, onCheckedChange = null)
        }
    }
}

@Composable
private fun SettingsAppearanceSection(
    dynamicColorEnabled: Boolean,
    onToggleDynamicColor: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    HorizontalDivider(color = colors.outlineVariant)
    Spacer(modifier = Modifier.height(8.dp))
    Text(stringResource(R.string.settings_appearance_title), style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(6.dp))
    Surface(
        onClick = { onToggleDynamicColor(!dynamicColorEnabled) },
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = false) {
                    role = Role.Switch
                    toggleableState = ToggleableState(dynamicColorEnabled)
                }
                .testTag("tag_switch_dynamic_color"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.settings_dynamic_color),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
            Switch(checked = dynamicColorEnabled, onCheckedChange = null)
        }
    }
}

@Composable
private fun SettingsCloudSyncSection(
    cloudSync: CloudSyncState,
    onSignInGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Text(stringResource(R.string.settings_cloud_title), style = MaterialTheme.typography.titleMedium)
    if (cloudSync.signedInEmail != null) {
        Text(
            text = stringResource(R.string.settings_cloud_signed_in, cloudSync.signedInEmail),
            style = MaterialTheme.typography.bodySmall,
            color = colors.primary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onSyncNow,
                enabled = !cloudSync.isSyncing,
                modifier = Modifier.weight(1f).testTag("tag_btn_sync_now"),
            ) {
                Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(stringResource(R.string.action_sync_now))
            }
            OutlinedButton(onClick = onSignOut) {
                Text(stringResource(R.string.action_google_sign_out))
            }
        }
    } else {
        Text(
            text = stringResource(R.string.settings_cloud_signed_out),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = onSignInGoogle,
            modifier = Modifier.fillMaxWidth().testTag("tag_btn_google_signin"),
        ) {
            Text(stringResource(R.string.action_google_sign_in))
        }
    }
    cloudSync.statusMessage?.let { msg ->
        Text(msg, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}

@Composable
fun AddBlankModalSheet(
    onDismiss: () -> Unit,
    onSave: (name: String, styleCode: String, category: String, costDollars: String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var style by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Heavyweight Tee") }
    var cost by rememberSaveable { mutableStateOf("6.50") }

    InWindowBottomSheet(onDismiss = onDismiss, sheetTag = "tag_add_blank_sheet") {
        Text(stringResource(R.string.action_add_blank), style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.label_garment_blank)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("tag_input_blank_name"),
        )
        OutlinedTextField(
            value = cost,
            onValueChange = { cost = it },
            label = { Text(stringResource(R.string.label_blank_cost)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("tag_input_blank_cost"),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(
                onClick = { onSave(name, style, category, cost) },
                modifier = Modifier.weight(1f).testTag("tag_btn_confirm_add_blank"),
            ) {
                Text(stringResource(R.string.action_apply))
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeleteQuoteConfirmDialog(
    record: SavedQuoteRecord,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.confirm_delete_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Text(
                text = stringResource(R.string.confirm_delete_body, record.entity.jobTitle),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier =
                    Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("tag_btn_confirm_delete"),
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
