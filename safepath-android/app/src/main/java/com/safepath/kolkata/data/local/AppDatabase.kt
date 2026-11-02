package com.safepath.kolkata.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.safepath.kolkata.data.local.dao.EmergencyContactDao
import com.safepath.kolkata.data.local.dao.RouteHistoryDao
import com.safepath.kolkata.data.local.dao.SafetyReportDao
import com.safepath.kolkata.data.local.dao.SavedPlaceDao
import com.safepath.kolkata.data.local.entity.EmergencyContactEntity
import com.safepath.kolkata.data.local.entity.RouteHistoryEntity
import com.safepath.kolkata.data.local.entity.SafetyReportEntity
import com.safepath.kolkata.data.local.entity.SavedPlaceEntity

@Database(
    entities = [
        EmergencyContactEntity::class,
        SavedPlaceEntity::class,
        RouteHistoryEntity::class,
        SafetyReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun savedPlaceDao(): SavedPlaceDao
    abstract fun routeHistoryDao(): RouteHistoryDao
    abstract fun safetyReportDao(): SafetyReportDao

    companion object {
        const val DATABASE_NAME = "safepath_kolkata_db"
    }
}
