package com.safepath.kolkata.domain.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.SafetyZone

interface SafetyRepository {
    suspend fun getSafetyZones(): Resource<List<SafetyZone>>
    suspend fun getZoneAtLocation(location: LocationPoint): SafetyZone?
}
