package com.safepath.kolkata.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.safepath.kolkata.domain.model.ReportCategory
import com.safepath.kolkata.domain.model.ReportStatus
import com.safepath.kolkata.domain.model.SafetyReport

@Entity(tableName = "safety_reports")
data class SafetyReportEntity(
    @PrimaryKey val id: String,
    val category: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val timestamp: Long,
    val imageUrl: String?,
    val verificationCount: Int,
    val status: String,
    val isUserVerified: Boolean,
    val reporterAlias: String
) {
    fun toDomain(): SafetyReport = SafetyReport(
        id = id,
        category = try { ReportCategory.valueOf(category) } catch (e: Exception) { ReportCategory.OTHER },
        description = description,
        latitude = latitude,
        longitude = longitude,
        address = address,
        timestamp = timestamp,
        imageUrl = imageUrl,
        verificationCount = verificationCount,
        status = try { ReportStatus.valueOf(status) } catch (e: Exception) { ReportStatus.PENDING },
        isUserVerified = isUserVerified,
        reporterAlias = reporterAlias
    )

    companion object {
        fun fromDomain(report: SafetyReport): SafetyReportEntity = SafetyReportEntity(
            id = report.id,
            category = report.category.name,
            description = report.description,
            latitude = report.latitude,
            longitude = report.longitude,
            address = report.address,
            timestamp = report.timestamp,
            imageUrl = report.imageUrl,
            verificationCount = report.verificationCount,
            status = report.status.name,
            isUserVerified = report.isUserVerified,
            reporterAlias = report.reporterAlias
        )
    }
}
