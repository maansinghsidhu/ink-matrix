package com.northfield.inkmatrix.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.inkmatrix.data.ai.ArtworkSpecAnalyzer
import com.northfield.inkmatrix.data.billing.BillingEntitlementRepository
import com.northfield.inkmatrix.data.billing.BillingUiState
import com.northfield.inkmatrix.data.cloud.CloudSyncRepository
import com.northfield.inkmatrix.data.cloud.CloudSyncState
import com.northfield.inkmatrix.data.export.ProposalPdfExporter
import com.northfield.inkmatrix.data.local.InkMatrixDatabase
import com.northfield.inkmatrix.data.local.PreferencesRepository
import com.northfield.inkmatrix.data.local.QuoteCatalogRepository
import com.northfield.inkmatrix.data.local.SavedQuoteRecord
import com.northfield.inkmatrix.data.local.ShopPreferences
import com.northfield.inkmatrix.domain.ArtworkSpecAnalysis
import com.northfield.inkmatrix.domain.ColorStation
import com.northfield.inkmatrix.domain.DecorationProcess
import com.northfield.inkmatrix.domain.ExportSanitizer
import com.northfield.inkmatrix.domain.GarmentBlank
import com.northfield.inkmatrix.domain.GarmentSize
import com.northfield.inkmatrix.domain.InkType
import com.northfield.inkmatrix.domain.MatrixCostEngine
import com.northfield.inkmatrix.domain.PricingMode
import com.northfield.inkmatrix.domain.PrintPlacement
import com.northfield.inkmatrix.domain.QuoteBreakdown
import com.northfield.inkmatrix.domain.QuoteInput
import com.northfield.inkmatrix.superpower.QueueWidgetSnapshot
import com.northfield.inkmatrix.superpower.QueueWidgetStorage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.util.UUID

enum class WorkspaceTab {
    MATRIX,
    HEATMAP,
    CATALOG_AI,
    EXPORT_PRO,
}

sealed interface UiEvent {
    data class ShowMessage(val text: String) : UiEvent

    data class SharePlainText(
        val subject: String,
        val body: String,
    ) : UiEvent

    data class ShareFileUri(
        val uri: Uri,
        val mimeType: String,
        val title: String,
    ) : UiEvent
}

data class InkMatrixUiState(
    val activeTab: WorkspaceTab = WorkspaceTab.MATRIX,
    val quoteInput: QuoteInput = QuoteInput(),
    val breakdown: QuoteBreakdown = MatrixCostEngine.calculate(QuoteInput()),
    val selectedStationId: String = "st-1",
    val savedQuotes: List<SavedQuoteRecord> = emptyList(),
    val garmentBlanks: List<GarmentBlank> = emptyList(),
    val preferences: ShopPreferences = ShopPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val aiAnalysis: ArtworkSpecAnalysis? = null,
    val isAnalyzingArtwork: Boolean = false,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showAddBlankSheet: Boolean = false,
    val pendingDeleteQuote: SavedQuoteRecord? = null,
)

class InkMatrixViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    private val database = InkMatrixDatabase.getInstance(appContext)
    private val preferencesRepo = PreferencesRepository(appContext)
    private val catalogRepo = QuoteCatalogRepository(database.dao())
    private val billingRepo = BillingEntitlementRepository(appContext, preferencesRepo)
    private val aiAnalyzer = ArtworkSpecAnalyzer(appContext)
    private val cloudSyncRepo = CloudSyncRepository(appContext, catalogRepo, preferencesRepo)
    private val pdfExporter = ProposalPdfExporter(appContext)

    private val _uiState = MutableStateFlow(InkMatrixUiState())
    val uiState: StateFlow<InkMatrixUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    @Volatile
    private var hasPendingIntentOrEdit = false

    init {
        billingRepo.start()
        cloudSyncRepo.refreshAuthSnapshot()
        observeFlows()
    }

    private fun observeFlows() {
        viewModelScope.launch {
            catalogRepo.ensureDefaultBlanksSeeded()
            val prefs = preferencesRepo.getSnapshot()
            val restored =
                prefs.activeDraftJson?.let { raw ->
                    runCatching { json.decodeFromString<QuoteInput>(raw) }.getOrNull()
                }
            if (restored != null && !hasPendingIntentOrEdit) {
                applyQuoteUpdate(persistDraft = false) { restored }
            } else {
                updateWidgetSnapshot(_uiState.value.quoteInput, _uiState.value.breakdown)
            }
        }
        viewModelScope.launch {
            preferencesRepo.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    val updatedInput =
                        state.quoteInput.copy(shopHourlyRateCents = prefs.shopHourlyRateCents)
                    state.copy(
                        preferences = prefs,
                        quoteInput = updatedInput,
                        breakdown = MatrixCostEngine.calculate(updatedInput),
                    )
                }
            }
        }
        viewModelScope.launch {
            catalogRepo.observeSavedQuotes().collect { quotes ->
                _uiState.update { it.copy(savedQuotes = quotes) }
            }
        }
        viewModelScope.launch {
            catalogRepo.observeGarmentBlanks().collect { blanks ->
                _uiState.update { it.copy(garmentBlanks = blanks) }
            }
        }
        viewModelScope.launch {
            billingRepo.state.collect { billingState ->
                _uiState.update { it.copy(billing = billingState) }
            }
        }
        viewModelScope.launch {
            cloudSyncRepo.state.collect { syncState ->
                _uiState.update { it.copy(cloudSync = syncState) }
            }
        }
    }

    fun selectTab(tab: WorkspaceTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun handleIntentAction(action: String?) {
        when (action) {
            "com.northfield.inkmatrix.ACTION_SCREEN_QUOTE" -> {
                applyQuoteUpdate {
                    it.copy(decorationProcess = DecorationProcess.SCREEN_PRINT)
                }
                selectTab(WorkspaceTab.MATRIX)
            }
            "com.northfield.inkmatrix.ACTION_EMBROIDERY_QUOTE" -> {
                applyQuoteUpdate {
                    it.copy(decorationProcess = DecorationProcess.EMBROIDERY)
                }
                selectTab(WorkspaceTab.MATRIX)
            }
            "com.northfield.inkmatrix.ACTION_ARTWORK_AI" -> {
                selectTab(WorkspaceTab.CATALOG_AI)
            }
            "com.northfield.inkmatrix.ACTION_RUSH_QUOTE" -> {
                startNewRushQuote()
            }
        }
    }

    fun startNewRushQuote() {
        val fresh =
            QuoteInput(
                id = "quote-${UUID.randomUUID().toString().take(8)}",
                jobTitle = "Rush Print Run",
                clientName = "Walk-In",
                shopHourlyRateCents = _uiState.value.preferences.shopHourlyRateCents,
                sizeQuantities =
                    mapOf(
                        GarmentSize.S to 4,
                        GarmentSize.M to 8,
                        GarmentSize.L to 8,
                        GarmentSize.XL to 4,
                    ),
            )
        applyQuoteUpdate { fresh }
        selectTab(WorkspaceTab.MATRIX)
    }

    fun setDecorationProcess(process: DecorationProcess) {
        applyQuoteUpdate { it.copy(decorationProcess = process) }
    }

    fun setPricingMode(mode: PricingMode) {
        applyQuoteUpdate { it.copy(pricingMode = mode) }
    }

    fun setInkType(inkType: InkType) {
        applyQuoteUpdate { it.copy(inkType = inkType) }
    }

    fun setPlacement(placement: PrintPlacement) {
        applyQuoteUpdate { it.copy(placement = placement) }
    }

    fun updateJobTitle(title: String) {
        applyQuoteUpdate { it.copy(jobTitle = title.take(64)) }
    }

    fun updateClientName(client: String) {
        applyQuoteUpdate { it.copy(clientName = client.take(64)) }
    }

    fun adjustBlankCostCents(deltaCents: Long) {
        applyQuoteUpdate {
            it.copy(blankUnitCostCents = (it.blankUnitCostCents + deltaCents).coerceIn(50L, 15000L))
        }
    }

    fun adjustExtendedUpchargeCents(deltaCents: Long) {
        applyQuoteUpdate {
            it.copy(extendedUpchargeCents = (it.extendedUpchargeCents + deltaCents).coerceIn(0L, 2000L))
        }
    }

    fun adjustTargetMargin(deltaPercent: Int) {
        applyQuoteUpdate {
            it.copy(targetMarginPercent = (it.targetMarginPercent + deltaPercent).coerceIn(15, 75))
        }
    }

    fun adjustStitchCount(deltaStitches: Int) {
        applyQuoteUpdate {
            it.copy(stitchCount = (it.stitchCount + deltaStitches).coerceIn(1000, 80000))
        }
    }

    fun adjustMachineSpm(deltaSpm: Int) {
        applyQuoteUpdate {
            it.copy(machineSpm = (it.machineSpm + deltaSpm).coerceIn(400, 1200))
        }
    }

    fun adjustHoopingMinutes(deltaMin: Double) {
        applyQuoteUpdate {
            val next = ((it.hoopingMinutesPerPiece + deltaMin) * 10.0).toInt() / 10.0
            it.copy(hoopingMinutesPerPiece = next.coerceIn(0.5, 10.0))
        }
    }

    fun adjustSetupFeePerScreen(deltaCents: Long) {
        applyQuoteUpdate {
            it.copy(setupFeePerScreenCents = (it.setupFeePerScreenCents + deltaCents).coerceIn(0L, 10000L))
        }
    }

    fun adjustDigitizingFee(deltaCents: Long) {
        applyQuoteUpdate {
            it.copy(digitizingFeeCents = (it.digitizingFeeCents + deltaCents).coerceIn(0L, 25000L))
        }
    }

    fun adjustSizeQuantity(
        size: GarmentSize,
        delta: Int,
    ) {
        applyQuoteUpdate { input ->
            val current = input.sizeQuantities[size] ?: 0
            val next = (current + delta).coerceIn(0, 9999)
            val updated = input.sizeQuantities.toMutableMap()
            updated[size] = next
            input.copy(sizeQuantities = updated)
        }
    }

    fun applyPresetRun(targetTotal: Int) {
        val distribution =
            when {
                targetTotal <= 12 ->
                    mapOf(
                        GarmentSize.S to 2,
                        GarmentSize.M to 4,
                        GarmentSize.L to 4,
                        GarmentSize.XL to 2,
                    )
                targetTotal <= 24 ->
                    mapOf(
                        GarmentSize.S to 4,
                        GarmentSize.M to 7,
                        GarmentSize.L to 7,
                        GarmentSize.XL to 4,
                        GarmentSize.XXL to 2,
                    )
                else ->
                    mapOf(
                        GarmentSize.S to 6,
                        GarmentSize.M to 14,
                        GarmentSize.L to 14,
                        GarmentSize.XL to 8,
                        GarmentSize.XXL to 4,
                        GarmentSize.XXXL to 2,
                    )
            }
        applyQuoteUpdate { it.copy(sizeQuantities = distribution) }
    }

    fun zeroAllSizes() {
        applyQuoteUpdate { input ->
            input.copy(sizeQuantities = GarmentSize.entries.associateWith { 0 })
        }
    }

    fun jumpToTierQuantity(minQuantity: Int) {
        val currentTotal = _uiState.value.breakdown.totalPieces
        if (currentTotal < minQuantity) {
            val delta = minQuantity - currentTotal
            adjustSizeQuantity(GarmentSize.L, delta)
        }
    }

    fun selectStation(stationId: String) {
        _uiState.update { it.copy(selectedStationId = stationId) }
    }

    fun addPantoneStation(
        pantoneName: String,
        hexColor: Long,
        meshCount: Int = 156,
    ) {
        applyQuoteUpdate { input ->
            if (input.colorStations.size >= 8) return@applyQuoteUpdate input
            val nextId = "st-${UUID.randomUUID().toString().take(6)}"
            val nextList =
                input.colorStations +
                    ColorStation(
                        id = nextId,
                        pantoneName = pantoneName,
                        hexColor = hexColor,
                        meshCount = meshCount,
                        flashRequired = input.colorStations.isEmpty(),
                    )
            _uiState.update { it.copy(selectedStationId = nextId) }
            input.copy(colorStations = nextList)
        }
    }

    fun removePantoneStation(stationId: String) {
        applyQuoteUpdate { input ->
            if (input.colorStations.size <= 1) return@applyQuoteUpdate input
            val filtered = input.colorStations.filterNot { it.id == stationId }
            _uiState.update { it.copy(selectedStationId = filtered.first().id) }
            input.copy(colorStations = filtered)
        }
    }

    fun toggleStationFlash(stationId: String) {
        applyQuoteUpdate { input ->
            input.copy(
                colorStations =
                    input.colorStations.map { station ->
                        if (station.id == stationId) {
                            station.copy(flashRequired = !station.flashRequired)
                        } else {
                            station
                        }
                    },
            )
        }
    }

    fun cycleStationMesh(stationId: String) {
        val meshes = listOf(110, 156, 200, 230, 305)
        applyQuoteUpdate { input ->
            input.copy(
                colorStations =
                    input.colorStations.map { station ->
                        if (station.id == stationId) {
                            val idx = meshes.indexOf(station.meshCount)
                            val nextMesh = meshes[(idx + 1) % meshes.size]
                            station.copy(meshCount = nextMesh)
                        } else {
                            station
                        }
                    },
            )
        }
    }

    fun updateTierBreakThreshold(
        tierIndex: Int,
        newMinQuantity: Int,
    ) {
        applyQuoteUpdate { input ->
            val current = input.tierBreaks.toMutableList()
            if (tierIndex !in current.indices || tierIndex == 0) return@applyQuoteUpdate input
            val minBound = current[tierIndex - 1].minQuantity + 2
            val maxBound =
                if (tierIndex < current.lastIndex) {
                    current[tierIndex + 1].minQuantity - 2
                } else {
                    320
                }
            val clamped = newMinQuantity.coerceIn(minBound, maxBound.coerceAtLeast(minBound))
            current[tierIndex] = current[tierIndex].copy(minQuantity = clamped)
            input.copy(tierBreaks = current)
        }
    }

    fun saveActiveQuote() {
        viewModelScope.launch {
            val state = _uiState.value
            val id =
                if (state.quoteInput.id == "active-draft") {
                    "quote-${UUID.randomUUID().toString().take(8)}"
                } else {
                    state.quoteInput.id
                }
            val toSave = state.quoteInput.copy(id = id)
            val breakdown = MatrixCostEngine.calculate(toSave)
            catalogRepo.saveQuote(toSave, breakdown)
            _uiState.update { it.copy(quoteInput = toSave, breakdown = breakdown) }
            _events.emit(UiEvent.ShowMessage("Saved \"${toSave.jobTitle}\""))
        }
    }

    fun loadSavedQuote(record: SavedQuoteRecord) {
        applyQuoteUpdate { record.input }
        selectTab(WorkspaceTab.MATRIX)
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage("Loaded ${record.entity.jobTitle}"))
        }
    }

    fun requestDeleteQuote(record: SavedQuoteRecord) {
        _uiState.update { it.copy(pendingDeleteQuote = record) }
    }

    fun dismissDeleteQuote() {
        _uiState.update { it.copy(pendingDeleteQuote = null) }
    }

    fun confirmDeleteQuote() {
        val target = _uiState.value.pendingDeleteQuote ?: return
        _uiState.update { it.copy(pendingDeleteQuote = null) }
        viewModelScope.launch {
            catalogRepo.deleteQuote(target.entity.id)
        }
    }

    fun selectBlank(blank: GarmentBlank) {
        applyQuoteUpdate {
            it.copy(
                garmentBlankName = blank.name,
                blankUnitCostCents = blank.baseCostCents,
                extendedUpchargeCents = blank.defaultExtendedUpchargeCents,
            )
        }
        selectTab(WorkspaceTab.MATRIX)
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage("Blank: ${blank.name}"))
        }
    }

    fun setShowAddBlankSheet(show: Boolean) {
        if (show && !_uiState.value.billing.isProActive) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        _uiState.update { it.copy(showAddBlankSheet = show) }
    }

    fun addCustomBlank(
        name: String,
        styleCode: String,
        category: String,
        costDollarsText: String,
    ) {
        val costCents =
            ((costDollarsText.toDoubleOrNull() ?: 5.0) * 100.0)
                .toLong()
                .coerceIn(50L, 25000L)
        viewModelScope.launch {
            val blank =
                GarmentBlank(
                    id = "custom-${UUID.randomUUID().toString().take(8)}",
                    name = name.ifBlank { "Custom Blank" },
                    styleCode = styleCode.ifBlank { "CST" },
                    category = category.ifBlank { "Apparel" },
                    baseCostCents = costCents,
                    defaultExtendedUpchargeCents = 200L,
                    isCustom = true,
                )
            catalogRepo.saveCustomBlank(blank)
            _uiState.update { it.copy(showAddBlankSheet = false) }
            selectBlank(blank)
        }
    }

    fun analyzeArtworkUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingArtwork = true) }
            val result = aiAnalyzer.analyzeUri(uri)
            result.onSuccess { analysis ->
                _uiState.update { it.copy(isAnalyzingArtwork = false, aiAnalysis = analysis) }
            }.onFailure { err ->
                _uiState.update { it.copy(isAnalyzingArtwork = false) }
                _events.emit(UiEvent.ShowMessage(err.localizedMessage ?: "Could not inspect image"))
            }
        }
    }

    fun runSampleArtworkScan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingArtwork = true) }
            val analysis = aiAnalyzer.analyzeSampleMockup()
            _uiState.update { it.copy(isAnalyzingArtwork = false, aiAnalysis = analysis) }
        }
    }

    fun applyAiSpecsToQuote() {
        val analysis = _uiState.value.aiAnalysis ?: return
        if (!_uiState.value.billing.isProActive) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        val palette = listOf(0xFF5B3CC4L, 0xFFF2545BL, 0xFF0F6B5CL, 0xFF16151DL, 0xFFD97706L, 0xFF2563EBL)
        val stations =
            analysis.recommendedStations.take(6).mapIndexed { index, label ->
                ColorStation(
                    id = "ai-$index",
                    pantoneName = label,
                    hexColor = palette[index % palette.size],
                    meshCount = if (analysis.colorCount >= 4) 230 else 156,
                    flashRequired = index == 0,
                )
            }
        applyQuoteUpdate { input ->
            input.copy(
                colorStations = stations.ifEmpty { input.colorStations },
                stitchCount = analysis.estimatedStitches,
            )
        }
        selectTab(WorkspaceTab.MATRIX)
        viewModelScope.launch {
            val msg = "Applied ${stations.size} stations & ${analysis.estimatedStitches} stitches"
            _events.emit(UiEvent.ShowMessage(msg))
        }
    }

    fun exportJobTicketText() {
        val state = _uiState.value
        val ticket = ExportSanitizer.buildJobTicketText(state.quoteInput, state.breakdown)
        viewModelScope.launch {
            _events.emit(
                UiEvent.SharePlainText(
                    subject = "${state.quoteInput.jobTitle} — InkMatrix Job Ticket",
                    body = ticket,
                ),
            )
        }
    }

    fun exportMatrixCsv() {
        val state = _uiState.value
        val csv = ExportSanitizer.buildSizeMatrixCsv(state.quoteInput, state.breakdown)
        viewModelScope.launch {
            val slug =
                state.quoteInput.jobTitle
                    .lowercase()
                    .replace(Regex("[^a-z0-9]+"), "-")
                    .trim('-')
                    .ifBlank { "inkmatrix" }
            pdfExporter.writeCsvToCache("$slug-matrix.csv", csv)
                .onSuccess { uri ->
                    _events.emit(
                        UiEvent.ShareFileUri(
                            uri = uri,
                            mimeType = "text/csv",
                            title = "Export Size Matrix CSV",
                        ),
                    )
                }.onFailure { err ->
                    _events.emit(UiEvent.ShowMessage(err.localizedMessage ?: "CSV export failed"))
                }
        }
    }

    fun exportProposalPdf() {
        val state = _uiState.value
        if (!state.billing.isProActive) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        viewModelScope.launch {
            pdfExporter.generateProposalPdf(state.quoteInput, state.breakdown)
                .onSuccess { uri ->
                    _events.emit(
                        UiEvent.ShareFileUri(
                            uri = uri,
                            mimeType = "application/pdf",
                            title = "Share Branded Apparel Proposal",
                        ),
                    )
                }.onFailure { err ->
                    _events.emit(UiEvent.ShowMessage(err.localizedMessage ?: "PDF generation failed"))
                }
        }
    }

    fun setShowPaywallSheet(show: Boolean) {
        _uiState.update { it.copy(showPaywallSheet = show) }
    }

    fun setShowSettingsSheet(show: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = show) }
    }

    fun launchProPurchase(
        activity: Activity,
        productId: String,
    ) {
        billingRepo.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingRepo.restorePurchases()
    }

    fun refreshBillingOnResume() {
        billingRepo.refreshOnResume()
    }

    fun setProPreview(enabled: Boolean) {
        billingRepo.setProPreview(enabled)
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepo.setDynamicColor(enabled)
        }
    }

    fun adjustShopHourlyRate(deltaCents: Long) {
        viewModelScope.launch {
            val next = (_uiState.value.preferences.shopHourlyRateCents + deltaCents).coerceIn(2000L, 18000L)
            preferencesRepo.setShopHourlyRateCents(next)
        }
    }

    fun signInWithGoogle(activity: Activity) {
        if (!_uiState.value.billing.isProActive) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        viewModelScope.launch {
            cloudSyncRepo.signInWithGoogle(activity)
        }
    }

    fun syncQuotesNow() {
        if (!_uiState.value.billing.isProActive) {
            _uiState.update { it.copy(showPaywallSheet = true) }
            return
        }
        viewModelScope.launch {
            cloudSyncRepo.syncQuotesNow()
        }
    }

    fun signOutCloud() {
        cloudSyncRepo.signOut()
    }

    private fun applyQuoteUpdate(
        persistDraft: Boolean = true,
        transform: (QuoteInput) -> QuoteInput,
    ) {
        if (persistDraft) {
            hasPendingIntentOrEdit = true
        }
        _uiState.update { state ->
            val updated = transform(state.quoteInput)
            val breakdown = MatrixCostEngine.calculate(updated)
            updateWidgetSnapshot(updated, breakdown)
            if (persistDraft) {
                viewModelScope.launch {
                    val encoded = json.encodeToString(QuoteInput.serializer(), updated)
                    preferencesRepo.saveActiveDraftJson(encoded)
                }
            }
            state.copy(
                quoteInput = updated,
                breakdown = breakdown,
            )
        }
    }

    private fun updateWidgetSnapshot(
        input: QuoteInput,
        breakdown: QuoteBreakdown,
    ) {
        val processLabel =
            if (input.decorationProcess == DecorationProcess.SCREEN_PRINT) {
                "Screen Print"
            } else {
                "Embroidery"
            }
        QueueWidgetStorage.saveSnapshot(
            appContext,
            QueueWidgetSnapshot(
                jobTitle = input.jobTitle.ifBlank { "InkMatrix Run" },
                totalPieces = breakdown.totalPieces,
                processLabel = processLabel,
                unitPriceFormatted = MatrixCostEngine.formatCurrency(breakdown.effectiveUnitPriceCents),
                runtimeMinutes = breakdown.productionMinutesTotal,
            ),
        )
        viewModelScope.launch {
            QueueWidgetStorage.refreshWidgets(appContext)
        }
    }
}
