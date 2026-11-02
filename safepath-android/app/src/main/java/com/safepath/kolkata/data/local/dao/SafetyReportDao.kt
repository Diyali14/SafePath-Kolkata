package com.safepath.kolkata.data.local.dao

import androidx.room.*
import com.safepath.kolkata.data.local.entity.SafetyReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SafetyReportDao {
    @Query("SELECT * FROM safety_reports ORDER BY timestamp DESC")
    fun getAllReportsFlow(): Flow<List<SafetyReportEntity>>

    @Query("SELECT * FROM safety_reports WHERE id = :id LIMIT 1")
    suspend fun getReportById(id: String): SafetyReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: SafetyReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reports: List<SafetyReportEntity>)

    @Query("UPDATE safety_reports SET verificationCount = verificationCount + 1, isUserVerified = 1 WHERE id = :reportId")
    suspend fun verifyReport(reportId: String)

    @Query("DELETE FROM safety_reports WHERE id = :id")
    suspend fun deleteReportById(id: String)

    @Query("DELETE FROM safety_reports")
    suspend fun clearAll()
}
