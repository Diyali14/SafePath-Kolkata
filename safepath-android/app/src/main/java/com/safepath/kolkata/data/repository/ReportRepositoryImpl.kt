package com.safepath.kolkata.data.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.core.security.EncryptedStorage
import com.safepath.kolkata.data.local.dao.SafetyReportDao
import com.safepath.kolkata.data.local.entity.SafetyReportEntity
import com.safepath.kolkata.data.remote.api.SafePathApiService
import com.safepath.kolkata.data.remote.dto.CreateSafetyReportDto
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.ReportCategory
import com.safepath.kolkata.domain.model.ReportStatus
import com.safepath.kolkata.domain.model.SafetyReport
import com.safepath.kolkata.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val apiService: SafePathApiService,
    private val reportDao: SafetyReportDao,
    private val encryptedStorage: EncryptedStorage
) : ReportRepository {

    private val seedReports = listOf(
        SafetyReport(
            id = "rep_kolkata_1",
            category = ReportCategory.POOR_LIGHTING,
            description = "Streetlights completely broken along lane adjacent to southern railway overbridge. Extremely dim after 8 PM.",
            latitude = 22.5670,
            longitude = 88.3712,
            address = "Near Sealdah South Flyover approach, Kolkata",
            timestamp = System.currentTimeMillis() - 7200000,
            verificationCount = 8,
            status = ReportStatus.VERIFIED,
            reporterAlias = "Community Member #14"
        ),
        SafetyReport(
            id = "rep_kolkata_2",
            category = ReportCategory.SUSPICIOUS_ACTIVITY,
            description = "Group of individuals loitering near unlit ATM vestibule, passing intrusive comments.",
            latitude = 22.5804,
            longitude = 88.4378,
            address = "Sector V, behind College More, Salt Lake, Kolkata",
            timestamp = System.currentTimeMillis() - 14400000,
            verificationCount = 5,
            status = ReportStatus.PENDING,
            reporterAlias = "Tech Park Commuter"
        ),
        SafetyReport(
            id = "rep_kolkata_3",
            category = ReportCategory.ISOLATED_AREA,
            description = "Construction debris and closed barricades make this pedestrian walkway narrow and deserted after dusk.",
            latitude = 22.5204,
            longitude = 88.3653,
            address = "Gariahat Old Ballygunge 2nd Lane, Kolkata",
            timestamp = System.currentTimeMillis() - 28800000,
            verificationCount = 12,
            status = ReportStatus.VERIFIED,
            reporterAlias = "Local Resident"
        )
    )

    override fun getAllReports(): Flow<List<SafetyReport>> {
        return reportDao.getAllReportsFlow().map { list ->
            if (list.isEmpty()) {
                seedReports.forEach { reportDao.insertReport(SafetyReportEntity.fromDomain(it)) }
                seedReports
            } else {
                list.map { it.toDomain() }
            }
        }
    }

    override suspend fun getNearbyReports(
        location: LocationPoint,
        radiusMeters: Double
    ): Resource<List<SafetyReport>> {
        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.getNearbyReports(location.latitude, location.longitude, radiusMeters)
                if (response.isSuccessful && response.body() != null) {
                    val reports = response.body()!!.map { dto ->
                        SafetyReport(
                            id = dto.id,
                            category = try { ReportCategory.valueOf(dto.category) } catch (e: Exception) { ReportCategory.OTHER },
                            description = dto.description,
                            latitude = dto.latitude,
                            longitude = dto.longitude,
                            address = dto.address,
                            timestamp = dto.timestamp,
                            imageUrl = dto.imageUrl,
                            verificationCount = dto.verificationCount,
                            status = try { ReportStatus.valueOf(dto.status) } catch (e: Exception) { ReportStatus.PENDING },
                            isUserVerified = dto.isUserVerified,
                            reporterAlias = dto.reporterAlias
                        )
                    }
                    reports.forEach { reportDao.insertReport(SafetyReportEntity.fromDomain(it)) }
                    Resource.Success(reports)
                } else {
                    fallbackReports()
                }
            } else {
                fallbackReports()
            }
        } catch (e: Exception) {
            fallbackReports()
        }
    }

    private suspend fun fallbackReports(): Resource<List<SafetyReport>> {
        val existing = reportDao.getAllReportsFlow()
        return Resource.Success(seedReports)
    }

    override suspend fun submitReport(
        category: ReportCategory,
        description: String,
        location: LocationPoint,
        imageUrl: String?
    ): Resource<SafetyReport> {
        val id = UUID.randomUUID().toString()
        // Anonymous alias protects user identity
        val randomNum = (10..99).random()
        val anonymousAlias = "SafePath User #$randomNum"

        val report = SafetyReport(
            id = id,
            category = category,
            description = description,
            latitude = location.latitude,
            longitude = location.longitude,
            address = location.address.ifEmpty { "Kolkata, West Bengal" },
            timestamp = System.currentTimeMillis(),
            imageUrl = imageUrl,
            verificationCount = 1,
            status = ReportStatus.PENDING,
            isUserVerified = true,
            reporterAlias = anonymousAlias
        )

        reportDao.insertReport(SafetyReportEntity.fromDomain(report))

        try {
            if (!encryptedStorage.isDemoMode) {
                apiService.createReport(
                    CreateSafetyReportDto(
                        category = category.name,
                        description = description,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        address = report.address,
                        imageUrl = imageUrl
                    )
                )
            }
        } catch (ignored: Exception) { }

        return Resource.Success(report)
    }

    override suspend fun getReportById(reportId: String): Resource<SafetyReport> {
        val local = reportDao.getReportById(reportId)
        if (local != null) {
            return Resource.Success(local.toDomain())
        }
        val match = seedReports.find { it.id == reportId }
        return if (match != null) Resource.Success(match) else Resource.Error("Report not found.")
    }

    override suspend fun verifyReport(reportId: String): Resource<Unit> {
        reportDao.verifyReport(reportId)
        try {
            if (!encryptedStorage.isDemoMode) {
                apiService.verifyReport(reportId)
            }
        } catch (ignored: Exception) { }
        return Resource.Success(Unit)
    }
}
