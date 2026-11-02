package com.safepath.kolkata.domain.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.ReportCategory
import com.safepath.kolkata.domain.model.SafetyReport
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    fun getAllReports(): Flow<List<SafetyReport>>
    suspend fun getNearbyReports(location: LocationPoint, radiusMeters: Double = 5000.0): Resource<List<SafetyReport>>
    suspend fun submitReport(
        category: ReportCategory,
        description: String,
        location: LocationPoint,
        imageUrl: String? = null
    ): Resource<SafetyReport>
    suspend fun getReportById(reportId: String): Resource<SafetyReport>
    suspend fun verifyReport(reportId: String): Resource<Unit>
}
