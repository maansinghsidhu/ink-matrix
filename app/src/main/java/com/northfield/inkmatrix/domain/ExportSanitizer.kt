package com.northfield.inkmatrix.domain

object ExportSanitizer {
    const val MAX_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_RECORDS = 500

    private val FORMULA_TRIGGERS = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCsvCell(raw: String): String {
        val trimmedStart = raw.trimStart()
        val firstNonSpace: Char? = trimmedStart.firstOrNull()
        val rawFirst: Char? = raw.firstOrNull()
        val needsPrefix =
            (rawFirst != null && rawFirst in FORMULA_TRIGGERS) ||
                (firstNonSpace != null && firstNonSpace in FORMULA_TRIGGERS)
        val safe = if (needsPrefix) "'$raw" else raw
        val escapedQuotes = safe.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun buildSizeMatrixCsv(
        input: QuoteInput,
        breakdown: QuoteBreakdown,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Job,Client,Blank,Process,PricingMode,TotalPieces,ActiveTier,UnitPrice,QuoteTotal")
        sb.appendLine(
            listOf(
                escapeCsvCell(input.jobTitle),
                escapeCsvCell(input.clientName),
                escapeCsvCell(input.garmentBlankName),
                escapeCsvCell(input.decorationProcess.name),
                escapeCsvCell(input.pricingMode.name),
                breakdown.totalPieces.toString(),
                escapeCsvCell("${breakdown.activeTier.minQuantity}+ (${breakdown.activeTier.discountPercent}% off)"),
                escapeCsvCell(MatrixCostEngine.formatCurrency(breakdown.effectiveUnitPriceCents)),
                escapeCsvCell(MatrixCostEngine.formatCurrency(breakdown.quoteTotalCents)),
            ).joinToString(","),
        )
        sb.appendLine()
        sb.appendLine("Size,Quantity,BlankUnit,ExtendedUpcharge,LineCost")
        for (line in breakdown.sizeLines.filter { it.quantity > 0 }) {
            sb.appendLine(
                listOf(
                    escapeCsvCell(line.size.shortCode),
                    line.quantity.toString(),
                    escapeCsvCell(MatrixCostEngine.formatCurrency(line.blankUnitCents)),
                    escapeCsvCell(MatrixCostEngine.formatCurrency(line.upchargeUnitCents)),
                    escapeCsvCell(MatrixCostEngine.formatCurrency(line.lineCostCents)),
                ).joinToString(","),
            )
        }
        return sb.toString()
    }

    fun buildJobTicketText(
        input: QuoteInput,
        breakdown: QuoteBreakdown,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("INKMATRIX PRODUCTION JOB TICKET")
        sb.appendLine("Job: ${input.jobTitle} | Client: ${input.clientName}")
        sb.appendLine("Blank: ${input.garmentBlankName} | Placement: ${input.placement.name}")
        sb.appendLine("Process: ${input.decorationProcess.name} | Mode: ${input.pricingMode.name}")
        sb.appendLine("Stations (${input.colorStations.size}): ${input.colorStations.joinToString { it.pantoneName }}")
        val sizeSummary =
            breakdown.sizeLines
                .filter { it.quantity > 0 }
                .joinToString("  ") { "${it.size.shortCode}:${it.quantity}" }
        sb.appendLine("Size Run (${breakdown.totalPieces} pcs): $sizeSummary")
        sb.appendLine(
            "Unit: ${MatrixCostEngine.formatCurrency(breakdown.effectiveUnitPriceCents)} | " +
                "Total: ${MatrixCostEngine.formatCurrency(breakdown.quoteTotalCents)} | " +
                "Runtime: ${breakdown.productionMinutesTotal} min",
        )
        return sb.toString()
    }

    fun validateImportPayload(bytes: ByteArray): Result<String> {
        if (bytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import exceeds 512 KB limit"))
        }
        val text = bytes.decodeToString()
        val lineCount = text.lineSequence().count()
        if (lineCount > MAX_IMPORT_RECORDS + 10) {
            return Result.failure(IllegalArgumentException("Import exceeds $MAX_IMPORT_RECORDS records"))
        }
        return Result.success(text)
    }
}
