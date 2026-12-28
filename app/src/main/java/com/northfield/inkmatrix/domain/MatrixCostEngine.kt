package com.northfield.inkmatrix.domain

import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.roundToLong

object MatrixCostEngine {
    private const val MIN_MACHINE_SPM = 300
    private const val MAX_MACHINE_SPM = 1400
    private const val TRIM_MINUTES_PER_COLOR_CHANGE = 0.35
    private const val BASE_SCREEN_INK_CENTS = 65.0
    private const val EXTRA_COLOR_INK_CENTS = 42.0
    private const val EMBROIDERY_BASE_THREAD_CENTS = 45L
    private const val EMBROIDERY_STITCH_BLOCK = 2500L
    private const val EMBROIDERY_BLOCK_THREAD_CENTS = 18L
    private const val SCREEN_PREP_MIN_PER_STATION = 12.0
    private const val EMBROIDERY_PREP_MINUTES = 10.0
    private const val CONTRACT_DISCOUNT_MULTIPLIER = 0.84

    fun calculate(input: QuoteInput): QuoteBreakdown {
        val normalizedTiers = sanitizeTiers(input.tierBreaks)
        val sizeLines = buildSizeLines(input)
        val totalPieces = sizeLines.sumOf { it.quantity }
        val youthCount = sizeLines.filter { it.size.isYouth }.sumOf { it.quantity }
        val extendedCount = sizeLines.filter { it.size.isExtendedSize }.sumOf { it.quantity }
        val standardCount = totalPieces - youthCount - extendedCount

        if (totalPieces == 0) {
            return emptyBreakdown(
                sizeLines = sizeLines,
                firstTier = normalizedTiers.first(),
                tiers = normalizedTiers,
                input = input,
            )
        }

        val blankSubtotalCents = sizeLines.sumOf { it.blankUnitCents * it.quantity }
        val extendedUpchargeTotalCents = sizeLines.sumOf { it.upchargeUnitCents * it.quantity }
        val stationCount = input.colorStations.size.coerceIn(1, 10)
        val processCosts = computeProcessCosts(input, totalPieces, stationCount)
        val totalShopCostCents =
            blankSubtotalCents +
                extendedUpchargeTotalCents +
                processCosts.setupAndReclaimCents +
                processCosts.processVariableCents +
                processCosts.flashCureTotalCents +
                processCosts.digitizingTotalCents

        val activeTier = resolveTier(totalPieces, normalizedTiers)
        val pricing =
            computePricingForRun(
                input = input,
                totalPieces = totalPieces,
                totalShopCostCents = totalShopCostCents,
                setupCents = processCosts.setupAndReclaimCents + processCosts.digitizingTotalCents,
                tier = activeTier,
            )

        val effectiveUnit =
            if (input.pricingMode == PricingMode.CONTRACT) {
                pricing.contractUnitCents
            } else {
                pricing.retailUnitCents
            }
        val quoteTotalCents = effectiveUnit * totalPieces
        val profitTotalCents = quoteTotalCents - totalShopCostCents
        val realizedMargin =
            if (quoteTotalCents > 0L) {
                (profitTotalCents.toDouble() / quoteTotalCents.toDouble()) * 100.0
            } else {
                0.0
            }

        val nextNudge = computeNextTierNudge(input, totalPieces, normalizedTiers, activeTier)
        val tierComparison =
            buildTierComparison(
                input = input,
                tiers = normalizedTiers,
                activeTier = activeTier,
            )

        return QuoteBreakdown(
            totalPieces = totalPieces,
            youthCount = youthCount,
            standardCount = standardCount,
            extendedSizeCount = extendedCount,
            blankSubtotalCents = blankSubtotalCents,
            extendedUpchargeTotalCents = extendedUpchargeTotalCents,
            setupAndReclaimCents = processCosts.setupAndReclaimCents,
            inkOrStitchProcessCents = processCosts.processVariableCents,
            flashCureTotalCents = processCosts.flashCureTotalCents,
            digitizingTotalCents = processCosts.digitizingTotalCents,
            totalShopCostCents = totalShopCostCents,
            activeTier = activeTier,
            breakEvenUnitCents = pricing.breakEvenUnitCents,
            retailUnitPriceCents = pricing.retailUnitCents,
            contractUnitPriceCents = pricing.contractUnitCents,
            effectiveUnitPriceCents = effectiveUnit,
            quoteTotalCents = quoteTotalCents,
            profitTotalCents = profitTotalCents,
            realizedMarginPercent = realizedMargin,
            productionMinutesTotal = processCosts.productionMinutesTotal,
            sizeLines = sizeLines,
            nextTierNudge = nextNudge,
            tierComparison = tierComparison,
        )
    }

    fun sanitizeTiers(tiers: List<TierBreak>): List<TierBreak> {
        if (tiers.isEmpty()) return defaultTierBreaks()
        val sorted = tiers.sortedBy { it.minQuantity }
        val result = mutableListOf<TierBreak>()
        var lastQty = 0
        for (tier in sorted) {
            val qty = maxOf(lastQty + 1, tier.minQuantity.coerceAtLeast(1))
            val disc = tier.discountPercent.coerceIn(0, 65)
            result.add(TierBreak(minQuantity = qty, discountPercent = disc))
            lastQty = qty
        }
        if (result.first().minQuantity > 1) {
            result[0] = result[0].copy(minQuantity = 1)
        }
        return result
    }

    private fun buildSizeLines(input: QuoteInput): List<SizeLineSummary> {
        val baseBlank = input.blankUnitCostCents.coerceAtLeast(0L)
        val baseExt = input.extendedUpchargeCents.coerceAtLeast(0L)
        return GarmentSize.entries.map { size ->
            val qty = (input.sizeQuantities[size] ?: 0).coerceAtLeast(0)
            val upcharge =
                if (size.isExtendedSize && baseExt > 0L) {
                    baseExt + (size.extendedStep * 100L)
                } else {
                    0L
                }
            SizeLineSummary(
                size = size,
                quantity = qty,
                blankUnitCents = baseBlank,
                upchargeUnitCents = upcharge,
                lineCostCents = (baseBlank + upcharge) * qty,
            )
        }
    }

    private data class ProcessCosts(
        val setupAndReclaimCents: Long,
        val processVariableCents: Long,
        val flashCureTotalCents: Long,
        val digitizingTotalCents: Long,
        val productionMinutesTotal: Int,
    )

    private fun computeProcessCosts(
        input: QuoteInput,
        totalPieces: Int,
        stationCount: Int,
    ): ProcessCosts {
        return when (input.decorationProcess) {
            DecorationProcess.SCREEN_PRINT -> {
                val setupPerScreen = input.setupFeePerScreenCents.coerceAtLeast(0L)
                val reclaimPerScreen = input.reclaimFeePerScreenCents.coerceAtLeast(0L)
                val setupAndReclaim = (setupPerScreen + reclaimPerScreen) * stationCount
                val rawInkPerPiece =
                    (BASE_SCREEN_INK_CENTS + (stationCount - 1) * EXTRA_COLOR_INK_CENTS) *
                        input.inkType.costMultiplier *
                        input.placement.areaMultiplier
                val processVariable = (rawInkPerPiece.roundToLong() * totalPieces).coerceAtLeast(0L)
                val flashStations =
                    input.colorStations.count { it.flashRequired }.let { count ->
                        if (count == 0 && input.inkType.defaultFlashRecommended) 1 else count
                    }
                val flashPerPiece =
                    if (flashStations > 0) {
                        input.flashCureFeePerPieceCents.coerceAtLeast(0L) * flashStations
                    } else {
                        0L
                    }
                val flashTotal = flashPerPiece * totalPieces
                val minutes =
                    ceil(
                        stationCount * SCREEN_PREP_MIN_PER_STATION +
                            totalPieces * (0.35 + stationCount * 0.08),
                    ).toInt()
                ProcessCosts(
                    setupAndReclaimCents = setupAndReclaim,
                    processVariableCents = processVariable,
                    flashCureTotalCents = flashTotal,
                    digitizingTotalCents = 0L,
                    productionMinutesTotal = minutes,
                )
            }

            DecorationProcess.EMBROIDERY -> {
                val digitizing = input.digitizingFeeCents.coerceAtLeast(0L)
                val spm = input.machineSpm.coerceIn(MIN_MACHINE_SPM, MAX_MACHINE_SPM)
                val stitches = input.stitchCount.coerceIn(500, 120_000)
                val trimMinutes = (stationCount - 1) * TRIM_MINUTES_PER_COLOR_CHANGE
                val hoopMin = input.hoopingMinutesPerPiece.coerceIn(0.25, 15.0)
                val minPerPiece = (stitches.toDouble() / spm.toDouble()) + trimMinutes + hoopMin
                val hourlyRate = input.shopHourlyRateCents.coerceAtLeast(1500L)
                val laborPerPiece = ((minPerPiece / 60.0) * hourlyRate).roundToLong()
                val threadPerPiece =
                    EMBROIDERY_BASE_THREAD_CENTS +
                        (stitches / EMBROIDERY_STITCH_BLOCK) * EMBROIDERY_BLOCK_THREAD_CENTS
                val processVariable = (laborPerPiece + threadPerPiece) * totalPieces
                val totalMin = ceil(EMBROIDERY_PREP_MINUTES + totalPieces * minPerPiece).toInt()
                ProcessCosts(
                    setupAndReclaimCents = 0L,
                    processVariableCents = processVariable,
                    flashCureTotalCents = 0L,
                    digitizingTotalCents = digitizing,
                    productionMinutesTotal = totalMin,
                )
            }
        }
    }

    private data class PricingSnapshot(
        val breakEvenUnitCents: Long,
        val retailUnitCents: Long,
        val contractUnitCents: Long,
    )

    private fun computePricingForRun(
        input: QuoteInput,
        totalPieces: Int,
        totalShopCostCents: Long,
        setupCents: Long,
        tier: TierBreak,
    ): PricingSnapshot {
        val breakEvenUnit = (totalShopCostCents.toDouble() / totalPieces.toDouble()).roundToLong()
        val marginRatio = (input.targetMarginPercent.coerceIn(10, 80) / 100.0)
        val grossListTotal = (totalShopCostCents.toDouble() / (1.0 - marginRatio))
        val markupPool = (grossListTotal - totalShopCostCents).coerceAtLeast(0.0)
        val discountFactor = 1.0 - (tier.discountPercent.coerceIn(0, 65) / 100.0)

        // Apply price-break discount to shop markup + amortized setup so blank base cost is protected
        val discountedMarkup = markupPool * discountFactor
        val setupShareSavings = setupCents * (1.0 - discountFactor) * 0.25
        val retailTotal = (totalShopCostCents + discountedMarkup - setupShareSavings).coerceAtLeast(
            totalShopCostCents.toDouble(),
        )
        val retailUnit = (retailTotal / totalPieces.toDouble()).roundToLong().coerceAtLeast(breakEvenUnit)

        val contractMarkup = discountedMarkup * CONTRACT_DISCOUNT_MULTIPLIER
        val contractTotal = (totalShopCostCents + contractMarkup).coerceAtLeast(totalShopCostCents.toDouble())
        val contractUnit =
            (contractTotal / totalPieces.toDouble())
                .roundToLong()
                .coerceAtLeast(breakEvenUnit)
                .coerceAtMost(retailUnit)

        return PricingSnapshot(
            breakEvenUnitCents = breakEvenUnit,
            retailUnitCents = retailUnit,
            contractUnitCents = contractUnit,
        )
    }

    private fun resolveTier(
        totalPieces: Int,
        tiers: List<TierBreak>,
    ): TierBreak {
        return tiers.lastOrNull { totalPieces >= it.minQuantity } ?: tiers.first()
    }

    private fun computeNextTierNudge(
        input: QuoteInput,
        totalPieces: Int,
        tiers: List<TierBreak>,
        activeTier: TierBreak,
    ): NextTierNudge? {
        val nextTier = tiers.firstOrNull { it.minQuantity > activeTier.minQuantity } ?: return null
        val delta = nextTier.minQuantity - totalPieces
        if (delta <= 0) return null

        val simulatedQuantities = input.sizeQuantities.toMutableMap()
        val currentL = simulatedQuantities[GarmentSize.L] ?: 0
        simulatedQuantities[GarmentSize.L] = currentL + delta
        val simInput = input.copy(sizeQuantities = simulatedQuantities)
        val simLines = buildSizeLines(simInput)
        val simTotal = simLines.sumOf { it.quantity }
        val simBlanks = simLines.sumOf { it.blankUnitCents * it.quantity }
        val simExt = simLines.sumOf { it.upchargeUnitCents * it.quantity }
        val simCosts = computeProcessCosts(simInput, simTotal, simInput.colorStations.size.coerceIn(1, 10))
        val simShopCost =
            simBlanks +
                simExt +
                simCosts.setupAndReclaimCents +
                simCosts.processVariableCents +
                simCosts.flashCureTotalCents +
                simCosts.digitizingTotalCents
        val simPricing =
            computePricingForRun(
                input = simInput,
                totalPieces = simTotal,
                totalShopCostCents = simShopCost,
                setupCents = simCosts.setupAndReclaimCents + simCosts.digitizingTotalCents,
                tier = nextTier,
            )
        val projectedUnit =
            if (input.pricingMode == PricingMode.CONTRACT) {
                simPricing.contractUnitCents
            } else {
                simPricing.retailUnitCents
            }
        return NextTierNudge(
            nextMinQuantity = nextTier.minQuantity,
            piecesNeeded = delta,
            projectedUnitPriceCents = projectedUnit,
            discountPercent = nextTier.discountPercent,
        )
    }

    private fun buildTierComparison(
        input: QuoteInput,
        tiers: List<TierBreak>,
        activeTier: TierBreak,
    ): List<TierComparisonRow> {
        val stationCount = input.colorStations.size.coerceIn(1, 10)
        return tiers.map { tier ->
            val simQty = tier.minQuantity.coerceAtLeast(1)
            val simCost = computeFlatRunCost(input, simQty, stationCount)
            val pricing =
                computePricingForRun(
                    input = input,
                    totalPieces = simQty,
                    totalShopCostCents = simCost.first,
                    setupCents = simCost.second,
                    tier = tier,
                )
            val unit =
                if (input.pricingMode == PricingMode.CONTRACT) {
                    pricing.contractUnitCents
                } else {
                    pricing.retailUnitCents
                }
            TierComparisonRow(
                minQuantity = tier.minQuantity,
                discountPercent = tier.discountPercent,
                unitPriceCents = unit,
                totalPriceCents = unit * simQty,
                isCurrentTier = tier.minQuantity == activeTier.minQuantity,
            )
        }
    }

    private fun computeFlatRunCost(
        input: QuoteInput,
        qty: Int,
        stationCount: Int,
    ): Pair<Long, Long> {
        val blankCost = input.blankUnitCostCents.coerceAtLeast(0L) * qty
        val process = computeProcessCosts(input, qty, stationCount)
        val total =
            blankCost +
                process.setupAndReclaimCents +
                process.processVariableCents +
                process.flashCureTotalCents +
                process.digitizingTotalCents
        val setup = process.setupAndReclaimCents + process.digitizingTotalCents
        return total to setup
    }

    private fun emptyBreakdown(
        sizeLines: List<SizeLineSummary>,
        firstTier: TierBreak,
        tiers: List<TierBreak>,
        input: QuoteInput,
    ): QuoteBreakdown {
        return QuoteBreakdown(
            totalPieces = 0,
            youthCount = 0,
            standardCount = 0,
            extendedSizeCount = 0,
            blankSubtotalCents = 0L,
            extendedUpchargeTotalCents = 0L,
            setupAndReclaimCents = 0L,
            inkOrStitchProcessCents = 0L,
            flashCureTotalCents = 0L,
            digitizingTotalCents = 0L,
            totalShopCostCents = 0L,
            activeTier = firstTier,
            breakEvenUnitCents = 0L,
            retailUnitPriceCents = 0L,
            contractUnitPriceCents = 0L,
            effectiveUnitPriceCents = 0L,
            quoteTotalCents = 0L,
            profitTotalCents = 0L,
            realizedMarginPercent = 0.0,
            productionMinutesTotal = 0,
            sizeLines = sizeLines,
            nextTierNudge = null,
            tierComparison = buildTierComparison(input, tiers, firstTier),
        )
    }

    fun formatCurrency(cents: Long): String {
        val negative = cents < 0L
        val absCents = kotlin.math.abs(cents)
        val dollars = absCents / 100L
        val remainder = absCents % 100L
        val formatted = "$$dollars.${remainder.toString().padStart(2, '0')}"
        return if (negative) "-$formatted" else formatted
    }

    fun formatPercent(value: Double): String {
        return "${value.roundToInt()}%"
    }
}
