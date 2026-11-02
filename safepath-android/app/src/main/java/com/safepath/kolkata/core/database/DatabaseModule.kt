package com.safepath.kolkata.core.database

import android.content.Context
import androidx.room.Room
import com.safepath.kolkata.core.security.KeystoreManager
import com.safepath.kolkata.data.local.AppDatabase
import com.safepath.kolkata.data.local.dao.EmergencyContactDao
import com.safepath.kolkata.data.local.dao.RouteHistoryDao
import com.safepath.kolkata.data.local.dao.SafetyReportDao
import com.safepath.kolkata.data.local.dao.SavedPlaceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideKeystoreManager(): KeystoreManager = KeystoreManager()

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideEmergencyContactDao(db: AppDatabase): EmergencyContactDao = db.emergencyContactDao()

    @Provides
    fun provideSavedPlaceDao(db: AppDatabase): SavedPlaceDao = db.savedPlaceDao()

    @Provides
    fun provideRouteHistoryDao(db: AppDatabase): RouteHistoryDao = db.routeHistoryDao()

    @Provides
    fun provideSafetyReportDao(db: AppDatabase): SafetyReportDao = db.safetyReportDao()
}
