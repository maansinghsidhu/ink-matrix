package com.northfield.inkmatrix.data.local

import com.northfield.inkmatrix.domain.GarmentBlank
import com.northfield.inkmatrix.domain.QuoteBreakdown
import com.northfield.inkmatrix.domain.QuoteInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class QuoteCatalogRepository(
    private val dao: InkMatrixDao,
) {
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun observeSavedQuotes(): Flow<List<SavedQuoteRecord>> =
        dao.observeQuotes().map { entities ->
            entities.mapNotNull { entity ->
                runCatching {
                    val decoded = json.decodeFromString<QuoteInput>(entity.payloadJson)
                    SavedQuoteRecord(
                        entity = entity,
                        input = decoded,
                    )
                }.getOrNull()
            }
        }

    fun observeGarmentBlanks(): Flow<List<GarmentBlank>> =
        dao.observeBlanks().map { entities ->
            entities.map { entity ->
                GarmentBlank(
                    id = entity.id,
                    name = entity.name,
                    styleCode = entity.styleCode,
                    category = entity.category,
                    baseCostCents = entity.baseCostCents,
                    defaultExtendedUpchargeCents = entity.defaultExtendedUpchargeCents,
                    isCustom = entity.isCustom,
                )
            }
        }

    suspend fun ensureDefaultBlanksSeeded() {
        withContext(Dispatchers.IO) {
            if (dao.countBlanks() == 0) {
                dao.upsertBlanks(defaultBlanks())
            }
        }
    }

    suspend fun saveQuote(
        input: QuoteInput,
        breakdown: QuoteBreakdown,
        syncedAtEpochMs: Long? = null,
    ) {
        withContext(Dispatchers.IO) {
            val payload = json.encodeToString(QuoteInput.serializer(), input)
            dao.upsertQuote(
                SavedQuoteEntity(
                    id = input.id,
                    jobTitle = input.jobTitle.ifBlank { "Untitled Run" },
                    clientName = input.clientName.ifBlank { "Walk-In Client" },
                    garmentBlankName = input.garmentBlankName,
                    decorationProcess = input.decorationProcess.name,
                    totalPieces = breakdown.totalPieces,
                    unitPriceCents = breakdown.effectiveUnitPriceCents,
                    quoteTotalCents = breakdown.quoteTotalCents,
                    productionMinutes = breakdown.productionMinutesTotal,
                    payloadJson = payload,
                    updatedAtEpochMs = System.currentTimeMillis(),
                    syncedAtEpochMs = syncedAtEpochMs,
                ),
            )
        }
    }

    suspend fun deleteQuote(id: String) {
        withContext(Dispatchers.IO) {
            dao.deleteQuoteById(id)
        }
    }

    suspend fun saveCustomBlank(blank: GarmentBlank) {
        withContext(Dispatchers.IO) {
            dao.upsertBlank(
                GarmentBlankEntity(
                    id = blank.id,
                    name = blank.name,
                    styleCode = blank.styleCode,
                    category = blank.category,
                    baseCostCents = blank.baseCostCents,
                    defaultExtendedUpchargeCents = blank.defaultExtendedUpchargeCents,
                    isCustom = true,
                ),
            )
        }
    }

    suspend fun deleteCustomBlank(id: String) {
        withContext(Dispatchers.IO) {
            dao.deleteCustomBlank(id)
        }
    }

    suspend fun getAllQuoteInputs(): List<Pair<SavedQuoteEntity, QuoteInput>> =
        withContext(Dispatchers.IO) {
            dao.getAllQuotes().mapNotNull { entity ->
                runCatching {
                    entity to json.decodeFromString<QuoteInput>(entity.payloadJson)
                }.getOrNull()
            }
        }

    private fun defaultBlanks(): List<GarmentBlankEntity> =
        listOf(
            GarmentBlankEntity(
                id = "bc-3001",
                name = "Bella+Canvas 3001 Jersey Tee",
                styleCode = "BC3001",
                category = "Unisex Tee",
                baseCostCents = 445L,
                defaultExtendedUpchargeCents = 200L,
                isCustom = false,
            ),
            GarmentBlankEntity(
                id = "gildan-5000",
                name = "Gildan 5000 Heavy Cotton",
                styleCode = "G500",
                category = "Standard Tee",
                baseCostCents = 310L,
                defaultExtendedUpchargeCents = 200L,
                isCustom = false,
            ),
            GarmentBlankEntity(
                id = "cc-1717",
                name = "Comfort Colors 1717 Garment Dyed",
                styleCode = "CC1717",
                category = "Heavyweight Tee",
                baseCostCents = 695L,
                defaultExtendedUpchargeCents = 250L,
                isCustom = false,
            ),
            GarmentBlankEntity(
                id = "ind-ss4500",
                name = "Independent SS4500 Pullover Hoodie",
                styleCode = "SS4500",
                category = "Fleece Hoodie",
                baseCostCents = 1480L,
                defaultExtendedUpchargeCents = 300L,
                isCustom = false,
            ),
            GarmentBlankEntity(
                id = "rich-112",
                name = "Richardson 112 Trucker Cap",
                styleCode = "R112",
                category = "Headwear",
                baseCostCents = 620L,
                defaultExtendedUpchargeCents = 0L,
                isCustom = false,
            ),
        )
}

data class SavedQuoteRecord(
    val entity: SavedQuoteEntity,
    val input: QuoteInput,
)
