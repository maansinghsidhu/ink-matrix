package com.northfield.inkmatrix.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.inkmatrix.domain.DecorationProcess
import com.northfield.inkmatrix.domain.MatrixCostEngine
import com.northfield.inkmatrix.domain.QuoteBreakdown
import com.northfield.inkmatrix.domain.QuoteInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ProposalPdfExporter(private val context: Context) {
    suspend fun generateProposalPdf(
        input: QuoteInput,
        breakdown: QuoteBreakdown,
    ): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val safeSlug =
                    input.jobTitle
                        .lowercase()
                        .replace(Regex("[^a-z0-9]+"), "-")
                        .trim('-')
                        .ifBlank { "inkmatrix-quote" }
                val outFile = File(exportDir, "$safeSlug-proposal.pdf")

                val doc = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
                val page = doc.startPage(pageInfo)
                drawProposalPage(page.canvas, input, breakdown)
                doc.finishPage(page)

                FileOutputStream(outFile).use { stream ->
                    doc.writeTo(stream)
                }
                doc.close()

                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile,
                )
            }
        }

    suspend fun writeCsvToCache(
        fileName: String,
        csvContent: String,
    ): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val outFile = File(exportDir, fileName)
                outFile.writeText(csvContent, Charsets.UTF_8)
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile,
                )
            }
        }

    private class PdfPaintSet {
        val accent = Paint().apply { color = Color.rgb(91, 60, 196) }
        val coral = Paint().apply { color = Color.rgb(242, 84, 91) }
        val bgStripe = Paint().apply { color = Color.rgb(243, 240, 250) }
        val title =
            Paint().apply {
                color = Color.WHITE
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        val subtitle =
            Paint().apply {
                color = Color.rgb(231, 224, 255)
                textSize = 11f
            }
        val header =
            Paint().apply {
                color = Color.rgb(22, 21, 29)
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        val body =
            Paint().apply {
                color = Color.rgb(42, 39, 54)
                textSize = 11f
            }
        val monoBold =
            Paint().apply {
                color = Color.rgb(22, 21, 29)
                textSize = 12f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
    }

    private fun drawProposalPage(
        canvas: android.graphics.Canvas,
        input: QuoteInput,
        breakdown: QuoteBreakdown,
    ) {
        val paints = PdfPaintSet()
        var y = drawHeaderAndSummary(canvas, paints, input)
        y = drawStationsSection(canvas, paints, input, y)
        drawSizeTableAndTotals(canvas, paints, breakdown, y)
    }

    private fun drawHeaderAndSummary(
        canvas: android.graphics.Canvas,
        paints: PdfPaintSet,
        input: QuoteInput,
    ): Float {
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 88f, paints.accent)
        canvas.drawRect(0f, 84f, PAGE_WIDTH.toFloat(), 88f, paints.coral)
        canvas.drawText("INKMATRIX APPAREL PROPOSAL", 36f, 42f, paints.title)
        canvas.drawText("Prepared for ${input.clientName} · ${input.jobTitle}", 36f, 64f, paints.subtitle)

        var y = 120f
        canvas.drawText("PRODUCTION SUMMARY", 36f, y, paints.header)
        y += 20f
        val processLabel =
            if (input.decorationProcess == DecorationProcess.SCREEN_PRINT) {
                "Screen Print (${input.inkType.name.replace('_', ' ')})"
            } else {
                "Embroidery (${input.stitchCount} stitches @ ${input.machineSpm} SPM)"
            }
        val blankSummary = "Blank: ${input.garmentBlankName}   |   Placement: ${input.placement.name}"
        canvas.drawText(blankSummary, 36f, y, paints.body)
        y += 18f
        canvas.drawText("Process: $processLabel   |   Mode: ${input.pricingMode.name}", 36f, y, paints.body)
        return y + 28f
    }

    private fun drawStationsSection(
        canvas: android.graphics.Canvas,
        paints: PdfPaintSet,
        input: QuoteInput,
        startY: Float,
    ): Float {
        var y = startY
        canvas.drawText("PANTONE / THREAD STATIONS (${input.colorStations.size})", 36f, y, paints.header)
        y += 18f
        input.colorStations.forEach { station ->
            val swatchPaint = Paint().apply { color = station.hexColor.toInt() }
            canvas.drawRect(36f, y - 10f, 52f, y + 4f, swatchPaint)
            val detail =
                if (input.decorationProcess == DecorationProcess.SCREEN_PRINT) {
                    "${station.pantoneName} · ${station.meshCount}T mesh" +
                        if (station.flashRequired) " · Flash" else ""
                } else {
                    station.pantoneName
                }
            canvas.drawText(detail, 60f, y, paints.body)
            y += 18f
        }
        return y + 14f
    }

    private fun drawSizeTableAndTotals(
        canvas: android.graphics.Canvas,
        paints: PdfPaintSet,
        breakdown: QuoteBreakdown,
        startY: Float,
    ) {
        var y = startY
        canvas.drawText("SIZE-RUN MATRIX (${breakdown.totalPieces} PCS)", 36f, y, paints.header)
        y += 14f
        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 22f, paints.bgStripe)
        canvas.drawText("SIZE", 46f, y + 15f, paints.monoBold)
        canvas.drawText("QTY", 140f, y + 15f, paints.monoBold)
        canvas.drawText("BLANK", 230f, y + 15f, paints.monoBold)
        canvas.drawText("2XL+ UPCHARGE", 330f, y + 15f, paints.monoBold)
        canvas.drawText("LINE COST", 470f, y + 15f, paints.monoBold)
        y += 34f

        breakdown.sizeLines.filter { it.quantity > 0 }.forEach { line ->
            canvas.drawText(line.size.shortCode, 46f, y, paints.monoBold)
            canvas.drawText(line.quantity.toString(), 140f, y, paints.body)
            canvas.drawText(MatrixCostEngine.formatCurrency(line.blankUnitCents), 230f, y, paints.body)
            canvas.drawText(MatrixCostEngine.formatCurrency(line.upchargeUnitCents), 330f, y, paints.body)
            canvas.drawText(MatrixCostEngine.formatCurrency(line.lineCostCents), 470f, y, paints.monoBold)
            y += 18f
        }

        y += 20f
        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 74f, paints.bgStripe)
        canvas.drawText(
            "ACTIVE TIER: ${breakdown.activeTier.minQuantity}+ PCS (${breakdown.activeTier.discountPercent}% OFF)",
            48f,
            y + 22f,
            paints.header,
        )
        canvas.drawText(
            "UNIT PRICE: ${MatrixCostEngine.formatCurrency(breakdown.effectiveUnitPriceCents)} / pc",
            48f,
            y + 42f,
            paints.monoBold,
        )
        canvas.drawText(
            "QUOTE TOTAL: ${MatrixCostEngine.formatCurrency(breakdown.quoteTotalCents)}",
            320f,
            y + 42f,
            paints.monoBold,
        )
        canvas.drawText(
            "Estimated Shop Runtime: ${breakdown.productionMinutesTotal} min",
            48f,
            y + 60f,
            paints.body,
        )
    }

    companion object {
        private const val PAGE_WIDTH = 595
        private const val PAGE_HEIGHT = 842
    }
}
