package com.northfield.inkmatrix.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExportSanitizerTest {
    @Test
    fun escapeCsvCellNeutralizesFormulaInjectionIncludingWhitespacePrefixed() {
        assertThat(ExportSanitizer.escapeCsvCell("=CMD('calc')")).isEqualTo("\"'=CMD('calc')\"")
        assertThat(ExportSanitizer.escapeCsvCell("  +SUM(A1:A2)")).isEqualTo("\"'  +SUM(A1:A2)\"")
        assertThat(ExportSanitizer.escapeCsvCell("-10+20")).isEqualTo("\"'-10+20\"")
        assertThat(ExportSanitizer.escapeCsvCell("@import")).isEqualTo("\"'@import\"")
        assertThat(ExportSanitizer.escapeCsvCell("Normal \"Client\"")).isEqualTo("\"Normal \"\"Client\"\"\"")
    }

    @Test
    fun buildSizeMatrixCsvIncludesActiveSizesAndSanitizedHeader() {
        val input = QuoteInput(jobTitle = "=EvilJob", clientName = "Acme Tees")
        val breakdown = MatrixCostEngine.calculate(input)
        val csv = ExportSanitizer.buildSizeMatrixCsv(input, breakdown)

        assertThat(csv).contains("\"'=EvilJob\"")
        assertThat(csv).contains("\"2XL\"")
        assertThat(csv).doesNotContain("\"XS\"")
    }

    @Test
    fun validateImportPayloadRejectsOversizedByteArray() {
        val huge = ByteArray(ExportSanitizer.MAX_IMPORT_BYTES + 1) { 'a'.code.toByte() }
        val result = ExportSanitizer.validateImportPayload(huge)

        assertThat(result.isFailure).isTrue()
    }
}
