package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SentReportDao {
    @Query("SELECT * FROM sent_reports ORDER BY submittedAtEpochMs DESC LIMIT 30")
    fun observeRecentReports(): Flow<List<SentReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: SentReportEntity)

    @Query("DELETE FROM sent_reports WHERE id = :id")
    suspend fun deleteById(id: Long)
}
