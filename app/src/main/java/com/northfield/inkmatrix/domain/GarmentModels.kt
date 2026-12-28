package com.northfield.inkmatrix.domain

import kotlinx.serialization.Serializable

@Serializable
enum class GarmentSize(
    val shortCode: String,
    val isYouth: Boolean = false,
    val isExtendedSize: Boolean = false,
    val extendedStep: Int = 0,
) {
    YOUTH_S("YS", isYouth = true),
    YOUTH_M("YM", isYouth = true),
    YOUTH_L("YL", isYouth = true),
    XS("XS"),
    S("S"),
    M("M"),
    L("L"),
    XL("XL"),
    XXL("2XL", isExtendedSize = true, extendedStep = 0),
    XXXL("3XL", isExtendedSize = true, extendedStep = 1),
    XXXXL("4XL", isExtendedSize = true, extendedStep = 2),
    XXXXXL("5XL", isExtendedSize = true, extendedStep = 3),
}

@Serializable
enum class DecorationProcess {
    SCREEN_PRINT,
    EMBROIDERY,
}

@Serializable
enum class InkType(
    val costMultiplier: Double,
    val defaultFlashRecommended: Boolean,
) {
    PLASTISOL(costMultiplier = 1.0, defaultFlashRecommended = false),
    WATER_BASED(costMultiplier = 1.18, defaultFlashRecommended = false),
    DISCHARGE(costMultiplier = 1.32, defaultFlashRecommended = true),
    PUFF_SPECIALTY(costMultiplier = 1.48, defaultFlashRecommended = true),
}

@Serializable
enum class PrintPlacement(
    val areaMultiplier: Double,
    val defaultWidthInches: Double,
    val defaultHeightInches: Double,
) {
    LEFT_CHEST(areaMultiplier = 0.65, defaultWidthInches = 4.0, defaultHeightInches = 4.0),
    FULL_FRONT(areaMultiplier = 1.0, defaultWidthInches = 11.5, defaultHeightInches = 13.0),
    FULL_BACK(areaMultiplier = 1.15, defaultWidthInches = 12.5, defaultHeightInches = 15.0),
    SLEEVE(areaMultiplier = 0.58, defaultWidthInches = 3.5, defaultHeightInches = 10.0),
    CAP_FRONT(areaMultiplier = 0.72, defaultWidthInches = 4.5, defaultHeightInches = 2.25),
}

@Serializable
enum class PricingMode {
    RETAIL,
    CONTRACT,
}

@Serializable
data class ColorStation(
    val id: String,
    val pantoneName: String,
    val hexColor: Long,
    val meshCount: Int = 156,
    val flashRequired: Boolean = false,
)

@Serializable
data class TierBreak(
    val minQuantity: Int,
    val discountPercent: Int,
)

@Serializable
data class GarmentBlank(
    val id: String,
    val name: String,
    val styleCode: String,
    val category: String,
    val baseCostCents: Long,
    val defaultExtendedUpchargeCents: Long = 200L,
    val isCustom: Boolean = false,
)

@Serializable
data class ArtworkSpecAnalysis(
    val colorCount: Int,
    val recommendedStations: List<String>,
    val estimatedStitches: Int,
    val printWidthInches: Double,
    val printHeightInches: Double,
    val recommendedMeshOrStabilizer: String,
    val placementNotes: String,
    val confidenceLabel: String,
    val isOfflineFallback: Boolean,
)

@Serializable
data class QuoteInput(
    val id: String = "active-draft",
    val jobTitle: String = "Fall Merch Drop",
    val clientName: String = "Northside Roasters",
    val garmentBlankName: String = "Bella+Canvas 3001",
    val blankUnitCostCents: Long = 445L,
    val extendedUpchargeCents: Long = 200L,
    val decorationProcess: DecorationProcess = DecorationProcess.SCREEN_PRINT,
    val inkType: InkType = InkType.PLASTISOL,
    val placement: PrintPlacement = PrintPlacement.FULL_FRONT,
    val pricingMode: PricingMode = PricingMode.RETAIL,
    val colorStations: List<ColorStation> = defaultColorStations(),
    val stitchCount: Int = 7500,
    val machineSpm: Int = 750,
    val hoopingMinutesPerPiece: Double = 1.5,
    val shopHourlyRateCents: Long = 4800L,
    val setupFeePerScreenCents: Long = 2500L,
    val reclaimFeePerScreenCents: Long = 1000L,
    val flashCureFeePerPieceCents: Long = 40L,
    val digitizingFeeCents: Long = 3500L,
    val targetMarginPercent: Int = 45,
    val sizeQuantities: Map<GarmentSize, Int> = defaultSampleRun(),
    val tierBreaks: List<TierBreak> = defaultTierBreaks(),
)

data class SizeLineSummary(
    val size: GarmentSize,
    val quantity: Int,
    val blankUnitCents: Long,
    val upchargeUnitCents: Long,
    val lineCostCents: Long,
)

data class NextTierNudge(
    val nextMinQuantity: Int,
    val piecesNeeded: Int,
    val projectedUnitPriceCents: Long,
    val discountPercent: Int,
)

data class TierComparisonRow(
    val minQuantity: Int,
    val discountPercent: Int,
    val unitPriceCents: Long,
    val totalPriceCents: Long,
    val isCurrentTier: Boolean,
)

data class QuoteBreakdown(
    val totalPieces: Int,
    val youthCount: Int,
    val standardCount: Int,
    val extendedSizeCount: Int,
    val blankSubtotalCents: Long,
    val extendedUpchargeTotalCents: Long,
    val setupAndReclaimCents: Long,
    val inkOrStitchProcessCents: Long,
    val flashCureTotalCents: Long,
    val digitizingTotalCents: Long,
    val totalShopCostCents: Long,
    val activeTier: TierBreak,
    val breakEvenUnitCents: Long,
    val retailUnitPriceCents: Long,
    val contractUnitPriceCents: Long,
    val effectiveUnitPriceCents: Long,
    val quoteTotalCents: Long,
    val profitTotalCents: Long,
    val realizedMarginPercent: Double,
    val productionMinutesTotal: Int,
    val sizeLines: List<SizeLineSummary>,
    val nextTierNudge: NextTierNudge?,
    val tierComparison: List<TierComparisonRow>,
)

fun defaultColorStations(): List<ColorStation> =
    listOf(
        ColorStation(
            id = "st-1",
            pantoneName = "PMS 2665 C Violet",
            hexColor = 0xFF5B3CC4,
            meshCount = 156,
            flashRequired = true,
        ),
        ColorStation(
            id = "st-2",
            pantoneName = "PMS 1788 C Coral",
            hexColor = 0xFFF2545B,
            meshCount = 200,
            flashRequired = false,
        ),
    )

fun defaultSampleRun(): Map<GarmentSize, Int> =
    mapOf(
        GarmentSize.S to 6,
        GarmentSize.M to 12,
        GarmentSize.L to 14,
        GarmentSize.XL to 8,
        GarmentSize.XXL to 4,
    )

fun defaultTierBreaks(): List<TierBreak> =
    listOf(
        TierBreak(minQuantity = 1, discountPercent = 0),
        TierBreak(minQuantity = 12, discountPercent = 8),
        TierBreak(minQuantity = 24, discountPercent = 15),
        TierBreak(minQuantity = 48, discountPercent = 22),
        TierBreak(minQuantity = 72, discountPercent = 28),
        TierBreak(minQuantity = 144, discountPercent = 35),
        TierBreak(minQuantity = 288, discountPercent = 42),
    )
