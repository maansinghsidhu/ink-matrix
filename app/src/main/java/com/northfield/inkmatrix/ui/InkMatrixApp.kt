package com.northfield.inkmatrix.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.inkmatrix.ui.components.TierPriceBreakStrip
import com.northfield.inkmatrix.ui.components.TopSwatchHeader
import com.northfield.inkmatrix.ui.screens.AddBlankModalSheet
import com.northfield.inkmatrix.ui.screens.CatalogAiScreen
import com.northfield.inkmatrix.ui.screens.DeleteQuoteConfirmDialog
import com.northfield.inkmatrix.ui.screens.ExportProScreen
import com.northfield.inkmatrix.ui.screens.HeatmapStudioScreen
import com.northfield.inkmatrix.ui.screens.MatrixQuoteScreen
import com.northfield.inkmatrix.ui.screens.ProPaywallSheet
import com.northfield.inkmatrix.ui.screens.SettingsModalSheet
import com.northfield.inkmatrix.ui.theme.InkMatrixTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun InkMatrixApp(
    viewModel: InkMatrixViewModel,
    onSharePlainText: (subject: String, body: String) -> Unit,
    onShareFileUri: (uri: Uri, mimeType: String, title: String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
                is UiEvent.SharePlainText -> onSharePlainText(event.subject, event.body)
                is UiEvent.ShareFileUri -> onShareFileUri(event.uri, event.mimeType, event.title)
            }
        }
    }

    BackHandler(enabled = state.showSettingsSheet || state.showPaywallSheet || state.showAddBlankSheet) {
        when {
            state.showPaywallSheet -> viewModel.setShowPaywallSheet(false)
            state.showAddBlankSheet -> viewModel.setShowAddBlankSheet(false)
            else -> viewModel.setShowSettingsSheet(false)
        }
    }

    BackHandler(
        enabled =
            !state.showSettingsSheet &&
                !state.showPaywallSheet &&
                !state.showAddBlankSheet &&
                state.activeTab != WorkspaceTab.MATRIX,
    ) {
        viewModel.selectTab(WorkspaceTab.MATRIX)
    }

    InkMatrixTheme(dynamicColor = state.preferences.dynamicColorEnabled) {
        Box(modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopSwatchHeader(
                        quoteInput = state.quoteInput,
                        breakdown = state.breakdown,
                        isProActive = state.billing.isProActive,
                        onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
                        onOpenSettings = { viewModel.setShowSettingsSheet(true) },
                    )
                },
                bottomBar = {
                    TierPriceBreakStrip(
                        tierBreaks = state.quoteInput.tierBreaks,
                        breakdown = state.breakdown,
                        activeTab = state.activeTab,
                        onJumpTier = viewModel::jumpToTierQuantity,
                        onSelectTab = viewModel::selectTab,
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                ) {
                    InkMatrixScreenContent(state = state, viewModel = viewModel)
                }
            }

            InkMatrixActiveModals(state = state, viewModel = viewModel)
        }
    }
}

@Composable
private fun InkMatrixScreenContent(
    state: InkMatrixUiState,
    viewModel: InkMatrixViewModel,
) {
    when (state.activeTab) {
        WorkspaceTab.MATRIX ->
            MatrixQuoteScreen(
                input = state.quoteInput,
                breakdown = state.breakdown,
                onSelectProcess = viewModel::setDecorationProcess,
                onSelectPricingMode = viewModel::setPricingMode,
                onUpdateJobTitle = viewModel::updateJobTitle,
                onUpdateClientName = viewModel::updateClientName,
                onAdjustSize = viewModel::adjustSizeQuantity,
                onPresetRun = viewModel::applyPresetRun,
                onZeroAllSizes = viewModel::zeroAllSizes,
                onSaveQuote = viewModel::saveActiveQuote,
                onNewRushQuote = viewModel::startNewRushQuote,
                onSelectInkType = viewModel::setInkType,
                onSelectPlacement = viewModel::setPlacement,
                onAdjustBlankCost = viewModel::adjustBlankCostCents,
                onAdjustExtendedUpcharge = viewModel::adjustExtendedUpchargeCents,
                onAdjustTargetMargin = viewModel::adjustTargetMargin,
                onAdjustSetupFee = viewModel::adjustSetupFeePerScreen,
                onAdjustStitchCount = viewModel::adjustStitchCount,
                onAdjustMachineSpm = viewModel::adjustMachineSpm,
                onAdjustHoopingMin = viewModel::adjustHoopingMinutes,
                onAdjustDigitizingFee = viewModel::adjustDigitizingFee,
            )

        WorkspaceTab.HEATMAP ->
            HeatmapStudioScreen(
                input = state.quoteInput,
                breakdown = state.breakdown,
                selectedStationId = state.selectedStationId,
                onSelectStation = viewModel::selectStation,
                onDragTierBreak = viewModel::updateTierBreakThreshold,
                onAddStation = { name, hex -> viewModel.addPantoneStation(name, hex) },
                onRemoveStation = viewModel::removePantoneStation,
                onToggleFlash = viewModel::toggleStationFlash,
                onCycleMesh = viewModel::cycleStationMesh,
            )

        WorkspaceTab.CATALOG_AI ->
            CatalogAiScreen(
                blanks = state.garmentBlanks,
                savedQuotes = state.savedQuotes,
                aiAnalysis = state.aiAnalysis,
                isAnalyzing = state.isAnalyzingArtwork,
                onPickImageUri = viewModel::analyzeArtworkUri,
                onRunSampleScan = viewModel::runSampleArtworkScan,
                onApplyAiSpecs = viewModel::applyAiSpecsToQuote,
                onSelectBlank = viewModel::selectBlank,
                onOpenAddBlank = { viewModel.setShowAddBlankSheet(true) },
                onLoadQuote = viewModel::loadSavedQuote,
                onRequestDeleteQuote = viewModel::requestDeleteQuote,
            )

        WorkspaceTab.EXPORT_PRO ->
            ExportProScreen(
                input = state.quoteInput,
                breakdown = state.breakdown,
                isProActive = state.billing.isProActive,
                onExportJobTicket = viewModel::exportJobTicketText,
                onExportCsv = viewModel::exportMatrixCsv,
                onExportPdf = viewModel::exportProposalPdf,
                onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
            )
    }
}

@Composable
private fun InkMatrixActiveModals(
    state: InkMatrixUiState,
    viewModel: InkMatrixViewModel,
) {
    val activity = LocalActivity.current

    if (state.showSettingsSheet) {
        SettingsModalSheet(
            preferences = state.preferences,
            billing = state.billing,
            cloudSync = state.cloudSync,
            onDismiss = { viewModel.setShowSettingsSheet(false) },
            onToggleDynamicColor = viewModel::setDynamicColor,
            onAdjustHourlyRate = viewModel::adjustShopHourlyRate,
            onToggleProPreview = viewModel::setProPreview,
            onSignInGoogle = {
                if (activity != null) {
                    viewModel.signInWithGoogle(activity)
                }
            },
            onSyncNow = viewModel::syncQuotesNow,
            onSignOut = viewModel::signOutCloud,
        )
    }

    if (state.showPaywallSheet) {
        ProPaywallSheet(
            billing = state.billing,
            onDismiss = { viewModel.setShowPaywallSheet(false) },
            onSelectPlan = { productId ->
                if (activity != null) {
                    viewModel.launchProPurchase(activity, productId)
                }
            },
            onRestorePurchases = viewModel::restorePurchases,
        )
    }

    if (state.showAddBlankSheet) {
        AddBlankModalSheet(
            onDismiss = { viewModel.setShowAddBlankSheet(false) },
            onSave = viewModel::addCustomBlank,
        )
    }

    state.pendingDeleteQuote?.let { pending ->
        DeleteQuoteConfirmDialog(
            record = pending,
            onDismiss = viewModel::dismissDeleteQuote,
            onConfirm = viewModel::confirmDeleteQuote,
        )
    }
}
