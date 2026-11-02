package com.safepath.kolkata.data.local.dao

import androidx.room.*
import com.safepath.kolkata.data.local.entity.RouteHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RouteHistoryDao {
    @Query("SELECT * FROM route_history ORDER BY timestamp DESC LIMIT 50")
    fun getRecentRoutesFlow(): Flow<List<RouteHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: RouteHistoryEntity)

    @Query("DELETE FROM route_history WHERE id = :id")
    suspend fun deleteRouteById(id: String)

    @Query("DELETE FROM route_history")
    suspend fun clearHistory()
}
