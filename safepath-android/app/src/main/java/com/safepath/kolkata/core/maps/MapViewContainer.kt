package com.safepath.kolkata.core.maps

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.safepath.kolkata.core.designsystem.*
import com.safepath.kolkata.domain.model.LatLng as ModelLatLng
import com.safepath.kolkata.domain.model.SafetyReport
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

@Composable
fun SafePathMap(
    modifier: Modifier = Modifier,
    centerLocation: ModelLatLng? = null,
    zoomLevel: Double = MapLibreConfig.DEFAULT_ZOOM,
    sourceLocation: ModelLatLng? = null,
    destinationLocation: ModelLatLng? = null,
    currentLocation: ModelLatLng? = null,
    routePolyline: List<ModelLatLng>? = null,
    reports: List<SafetyReport>? = null,
    onMapClick: ((ModelLatLng) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var mapInstance by remember { mutableStateOf<MapLibreMap?>(null) }
    var isMapLoaded by remember { mutableStateOf(false) }
    var mapError by remember { mutableStateOf<String?>(null) }

    val mapView = remember {
        MapView(context).apply {
            getMapAsync { map ->
                mapInstance = map
                map.uiSettings.apply {
                    isAttributionEnabled = true
                    isLogoEnabled = false
                    isCompassEnabled = true
                    isRotateGesturesEnabled = true
                    isScrollGesturesEnabled = true
                    isZoomGesturesEnabled = true
                }

                map.setStyle(
                    Style.Builder().fromUri(MapLibreConfig.DEFAULT_STYLE_URL)
                ) {
                    isMapLoaded = true
                    // Position camera at initial center
                    val center = centerLocation?.let { LatLng(it.latitude, it.longitude) }
                        ?: MapLibreConfig.KOLKATA_CENTER
                    map.cameraPosition = CameraPosition.Builder()
                        .target(center)
                        .zoom(zoomLevel)
                        .build()
                }

                if (onMapClick != null) {
                    map.addOnMapClickListener { point ->
                        onMapClick(ModelLatLng(point.latitude, point.longitude))
                        true
                    }
                }
            }
        }
    }

    // Lifecycle observer for MapView
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                mapView.onDestroy()
            } catch (ignored: Exception) { }
        }
    }

    // Reactively update markers and polylines when inputs change
    LaunchedEffect(mapInstance, isMapLoaded, currentLocation, sourceLocation, destinationLocation, routePolyline, reports) {
        val map = mapInstance ?: return@LaunchedEffect
        if (!isMapLoaded) return@LaunchedEffect

        try {
            map.clear()

            // 1. Add Current Location Marker
            currentLocation?.let {
                map.addMarker(
                    MarkerOptions()
                        .position(LatLng(it.latitude, it.longitude))
                        .title("Your Current Location")
                        .snippet("Live GPS Position")
                )
            }

            // 2. Add Source Marker
            sourceLocation?.let {
                map.addMarker(
                    MarkerOptions()
                        .position(LatLng(it.latitude, it.longitude))
                        .title("Start Location")
                )
            }

            // 3. Add Destination Marker
            destinationLocation?.let {
                map.addMarker(
                    MarkerOptions()
                        .position(LatLng(it.latitude, it.longitude))
                        .title("Destination")
                )
            }

            // 4. Add Safety Reports Markers
            reports?.forEach { report ->
                map.addMarker(
                    MarkerOptions()
                        .position(LatLng(report.latitude, report.longitude))
                        .title(report.category.displayName)
                        .snippet(report.description.take(40) + "...")
                )
            }

            // 5. Add Route Polyline
            if (!routePolyline.isNullOrEmpty()) {
                val polyPoints = routePolyline.map { LatLng(it.latitude, it.longitude) }
                map.addPolyline(
                    PolylineOptions()
                        .addAll(polyPoints)
                        .color(AndroidColor.parseColor("#D93655")) // SafePath Primary Crimson
                        .width(5f)
                )

                // Adjust camera to fit route bounds
                if (polyPoints.size > 1) {
                    val builder = org.maplibre.android.geometry.LatLngBounds.Builder()
                    polyPoints.forEach { builder.include(it) }
                    try {
                        map.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 120))
                    } catch (ignored: Exception) { }
                }
            } else if (centerLocation != null) {
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(centerLocation.latitude, centerLocation.longitude),
                        zoomLevel
                    )
                )
            }
        } catch (e: Exception) {
            mapError = e.localizedMessage
        }
    }

    Box(modifier = modifier.fillMaxSize().background(PrimaryBackground)) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )

        // Loading Overlay while map style initializes
        if (!isMapLoaded && mapError == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryBackground.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = PrimaryRed,
                        modifier = Modifier.size(36.dp),
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Loading Kolkata Vector Map...",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                    )
                }
            }
        }

        // Attribution Badge at Bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(PrimaryBackground.copy(alpha = 0.7f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = MapLibreConfig.OSM_ATTRIBUTION,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = MutedText)
            )
        }
    }
}
