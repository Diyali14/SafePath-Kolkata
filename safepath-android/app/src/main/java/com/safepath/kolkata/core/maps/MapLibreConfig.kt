package com.safepath.kolkata.core.maps

import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds

object MapLibreConfig {
    // Configurable OSM / Vector tile style URL
    // Supports MapLibre Demotiles, Stadia, Protomaps, or custom tile server
    const val DEFAULT_STYLE_URL = "https://demotiles.maplibre.org/style.json"

    // Kolkata Center (BBD Bagh / Park Street)
    val KOLKATA_CENTER = LatLng(22.5650, 88.3550)

    const val DEFAULT_ZOOM = 13.0
    const val MIN_ZOOM = 9.0
    const val MAX_ZOOM = 19.0

    // Kolkata Metropolitan Bounding Box
    val KOLKATA_BOUNDS: LatLngBounds = LatLngBounds.Builder()
        .include(LatLng(22.4000, 88.2000)) // Southwest
        .include(LatLng(22.7500, 88.5500)) // Northeast
        .build()

    const val OSM_ATTRIBUTION = "© OpenStreetMap contributors | MapLibre Native"
}
