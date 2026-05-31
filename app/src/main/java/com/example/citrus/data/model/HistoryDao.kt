package com.example.citrus.data.model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryEntity)

    @Query("SELECT * FROM scan_history ORDER BY date DESC")
    fun getAllHistory(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM scan_history WHERE id = :id")
    suspend fun getHistoryById(id: Int): HistoryEntity?

    @Transaction
    @Query("SELECT * FROM scan_history ORDER BY date DESC")
    fun getAllHistoryWithDisease(): Flow<List<HistoryWithDisease>>

    @Transaction
    @Query("SELECT * FROM scan_history WHERE id = :id")
    fun getHistoryWithDiseaseById(id: Int): Flow<HistoryWithDisease?>

    @Query("DELETE FROM scan_history")
    suspend fun deleteAllHistory()

    @Delete
    suspend fun deleteHistory(history: HistoryEntity)

    // Disease Table Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDisease(disease: DiseaseEntity)

    @Query("SELECT * FROM diseases WHERE id = :id")
    suspend fun getDiseaseById(id: String): DiseaseEntity?
}

data class HistoryWithDisease(
    @Embedded val history: HistoryEntity,
    @Relation(
        parentColumn = "diseaseId",
        entityColumn = "id"
    )
    val disease: DiseaseEntity?
)
