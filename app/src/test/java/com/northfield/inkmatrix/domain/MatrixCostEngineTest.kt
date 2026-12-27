package com.northfield.inkmatrix.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MatrixCostEngineTest {
    @Test
    fun zeroPieceRunReturnsZeroTotalsWithoutDivisionByZero() {
        val input =
            QuoteInput(
                sizeQuantities = GarmentSize.entries.associateWith { 0 },
            )
        val result = MatrixCostEngine.calculate(input)

        assertThat(result.totalPieces).isEqualTo(0)
        assertThat(result.quoteTotalCents).isEqualTo(0L)
        assertThat(result.effectiveUnitPriceCents).isEqualTo(0L)
        assertThat(result.breakEvenUnitCents).isEqualTo(0L)
        assertThat(result.productionMinutesTotal).isEqualTo(0)
    }

    @Test
    fun extendedSizes2XlThrough5XlApplyGraduatedUpcharges() {
        val input =
            QuoteInput(
                blankUnitCostCents = 500L,
                extendedUpchargeCents = 200L,
                sizeQuantities =
                    mapOf(
                        GarmentSize.L to 10,
                        GarmentSize.XXL to 2,
                        GarmentSize.XXXL to 1,
                        GarmentSize.XXXXXL to 1,
                    ),
            )
        val result = MatrixCostEngine.calculate(input)

        assertThat(result.totalPieces).isEqualTo(14)
        assertThat(result.extendedSizeCount).isEqualTo(4)
        // 2XL: 2*200 = 400, 3XL: 1*300 = 300, 5XL: 1*500 = 500 -> total 1200 cents
        assertThat(result.extendedUpchargeTotalCents).isEqualTo(1200L)
        assertThat(result.blankSubtotalCents).isEqualTo(7000L)
    }

    @Test
    fun screenPrintComputesSetupReclaimAndFlashFees() {
        val input =
            QuoteInput(
                decorationProcess = DecorationProcess.SCREEN_PRINT,
                setupFeePerScreenCents = 2500L,
                reclaimFeePerScreenCents = 1000L,
                flashCureFeePerPieceCents = 40L,
                colorStations =
                    listOf(
                        ColorStation("1", "PMS Black", 0xFF000000, 156, flashRequired = true),
                        ColorStation("2", "PMS Red", 0xFFFF0000, 200, flashRequired = false),
                    ),
                sizeQuantities = mapOf(GarmentSize.M to 24),
            )
        val result = MatrixCostEngine.calculate(input)

        assertThat(result.setupAndReclaimCents).isEqualTo(7000L)
        assertThat(result.flashCureTotalCents).isEqualTo(960L)
        assertThat(result.activeTier.minQuantity).isEqualTo(24)
        assertThat(result.activeTier.discountPercent).isEqualTo(15)
        assertThat(result.retailUnitPriceCents).isAtLeast(result.breakEvenUnitCents)
        assertThat(result.contractUnitPriceCents).isAtMost(result.retailUnitPriceCents)
    }

    @Test
    fun embroideryComputesDigitizingAndStitchRuntime() {
        val input =
            QuoteInput(
                decorationProcess = DecorationProcess.EMBROIDERY,
                stitchCount = 12000,
                machineSpm = 600,
                hoopingMinutesPerPiece = 2.0,
                digitizingFeeCents = 4000L,
                colorStations = defaultColorStations(),
                sizeQuantities = mapOf(GarmentSize.L to 12),
            )
        val result = MatrixCostEngine.calculate(input)

        assertThat(result.digitizingTotalCents).isEqualTo(4000L)
        assertThat(result.setupAndReclaimCents).isEqualTo(0L)
        assertThat(result.inkOrStitchProcessCents).isGreaterThan(0L)
        assertThat(result.productionMinutesTotal).isGreaterThan(250)
    }

    @Test
    fun higherQuantityTierLowersUnitPriceAndProvidesNextTierNudge() {
        val smallInput = QuoteInput(sizeQuantities = mapOf(GarmentSize.L to 20))
        val largeInput = QuoteInput(sizeQuantities = mapOf(GarmentSize.L to 72))

        val small = MatrixCostEngine.calculate(smallInput)
        val large = MatrixCostEngine.calculate(largeInput)

        assertThat(small.nextTierNudge).isNotNull()
        assertThat(small.nextTierNudge?.piecesNeeded).isEqualTo(4)
        assertThat(large.effectiveUnitPriceCents).isLessThan(small.effectiveUnitPriceCents)
    }

    @Test
    fun sanitizeTiersEnforcesAscendingUniqueThresholds() {
        val messy =
            listOf(
                TierBreak(minQuantity = 24, discountPercent = 15),
                TierBreak(minQuantity = 24, discountPercent = 20),
                TierBreak(minQuantity = 5, discountPercent = 5),
            )
        val cleaned = MatrixCostEngine.sanitizeTiers(messy)

        assertThat(cleaned.first().minQuantity).isEqualTo(1)
        assertThat(cleaned.zipWithNext().all { (a, b) -> b.minQuantity > a.minQuantity }).isTrue()
    }
}
