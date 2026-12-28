package com.northfield.inkmatrix.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.ConcurrentHashMap

@Entity(tableName = "saved_quotes")
data class SavedQuoteEntity(
    @PrimaryKey val id: String,
    val jobTitle: String,
    val clientName: String,
    val garmentBlankName: String,
    val decorationProcess: String,
    val totalPieces: Int,
    val unitPriceCents: Long,
    val quoteTotalCents: Long,
    val productionMinutes: Int,
    val payloadJson: String,
    val updatedAtEpochMs: Long,
    val syncedAtEpochMs: Long? = null,
)

@Entity(tableName = "garment_blanks")
data class GarmentBlankEntity(
    @PrimaryKey val id: String,
    val name: String,
    val styleCode: String,
    val category: String,
    val baseCostCents: Long,
    val defaultExtendedUpchargeCents: Long,
    val isCustom: Boolean,
)

@Dao
interface InkMatrixDao {
    @Query("SELECT * FROM saved_quotes ORDER BY updatedAtEpochMs DESC")
    fun observeQuotes(): Flow<List<SavedQuoteEntity>>

    @Query("SELECT * FROM saved_quotes ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllQuotes(): List<SavedQuoteEntity>

    @Upsert
    suspend fun upsertQuote(quote: SavedQuoteEntity)

    @Query("DELETE FROM saved_quotes WHERE id = :id")
    suspend fun deleteQuoteById(id: String)

    @Query("SELECT * FROM garment_blanks ORDER BY isCustom DESC, name ASC")
    fun observeBlanks(): Flow<List<GarmentBlankEntity>>

    @Query("SELECT COUNT(*) FROM garment_blanks")
    suspend fun countBlanks(): Int

    @Upsert
    suspend fun upsertBlank(blank: GarmentBlankEntity)

    @Upsert
    suspend fun upsertBlanks(blanks: List<GarmentBlankEntity>)

    @Query("DELETE FROM garment_blanks WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomBlank(id: String)
}

@Database(
    entities = [SavedQuoteEntity::class, GarmentBlankEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class InkMatrixDatabase : RoomDatabase() {
    abstract fun dao(): InkMatrixDao

    companion object {
        private val instances = ConcurrentHashMap<String, InkMatrixDatabase>()

        fun getInstance(context: Context): InkMatrixDatabase {
            val appContext = context.applicationContext
            val key = appContext.getDatabasePath("ink_matrix.db").absolutePath
            return instances.getOrPut(key) {
                Room.databaseBuilder(
                    appContext,
                    InkMatrixDatabase::class.java,
                    "ink_matrix.db",
                ).build()
            }
        }
    }
}
