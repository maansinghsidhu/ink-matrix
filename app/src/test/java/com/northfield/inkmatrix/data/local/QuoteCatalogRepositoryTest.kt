package com.northfield.inkmatrix.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.northfield.inkmatrix.domain.GarmentBlank
import com.northfield.inkmatrix.domain.MatrixCostEngine
import com.northfield.inkmatrix.domain.QuoteInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuoteCatalogRepositoryTest {
    private lateinit var db: InkMatrixDatabase
    private lateinit var repo: QuoteCatalogRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, InkMatrixDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = QuoteCatalogRepository(db.dao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun seedsDefaultBlanksAndPersistsSavedQuotesAndCustomBlanks() =
        runTest {
            repo.ensureDefaultBlanksSeeded()
            val blanks = repo.observeGarmentBlanks().first()
            assertThat(blanks).hasSize(5)

            val input = QuoteInput(id = "q-101", jobTitle = "Hoodie Drop", clientName = "Peak Gym")
            val breakdown = MatrixCostEngine.calculate(input)
            repo.saveQuote(input, breakdown)

            val saved = repo.observeSavedQuotes().first()
            assertThat(saved).hasSize(1)
            assertThat(saved.first().entity.jobTitle).isEqualTo("Hoodie Drop")

            repo.saveCustomBlank(
                GarmentBlank(
                    id = "custom-1",
                    name = "LA Apparel 1801GD",
                    styleCode = "1801GD",
                    category = "Heavy Tee",
                    baseCostCents = 825L,
                    isCustom = true,
                ),
            )
            val updatedBlanks = repo.observeGarmentBlanks().first()
            assertThat(updatedBlanks).hasSize(6)
        }
}
