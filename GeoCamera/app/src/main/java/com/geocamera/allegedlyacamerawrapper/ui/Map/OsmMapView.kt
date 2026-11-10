package com.geocamera.allegedlyacamerawrapper.ui.Map

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.ScaleBarOverlay
import org.osmdroid.views.overlay.gestures.RotationGestureOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

data class OsmMarkerData(
    val id: String,
    val position: GeoPoint,
    val title: String? = null,
    val snippet: String? = null,
    val iconResId: Int? = null,
    val iconDrawable: android.graphics.drawable.Drawable? = null,
    val onClick: (() -> Unit)? = null
)

@Composable
fun OsmMapView(
    modifier: Modifier = Modifier,
    center: GeoPoint = GeoPoint(34.74, -92.28),
    zoomLevel: Double = 3.1,
    markers: List<OsmMarkerData> = emptyList(),
    enableMyLocation: Boolean = true,
    followUserLocation: Boolean = true, // Set to true to center camera on person automatically
    onMarkerClick: (id: String) -> Boolean = { true }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val containerWidthPx = with(density) { maxWidth.roundToPx() }

        LaunchedEffect(Unit) {
            Configuration.getInstance().userAgentValue = context.packageName
        }

        // Retain LocationOverlay reference across recompositions
        val locationOverlay = remember {
            if (enableMyLocation) {
                MyLocationNewOverlay(GpsMyLocationProvider(context), MapView(context))
            } else null
        }

        val mapView = remember {
            MapView(context).apply {
                isTilesScaledToDpi = true
                setTileSource(TileSourceFactory.MAPNIK)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.ALWAYS)
                setMultiTouchControls(true)

                // Copyright Overlay
                val copyrightNotice = tileProvider.tileSource.copyrightNotice
                val copyrightOverlay = CopyrightOverlay(context).apply {
                    setCopyrightNotice(copyrightNotice)
                }
                overlays.add(copyrightOverlay)

                // Person / Location Overlay setup
                if (enableMyLocation) {
                    val myLocation = MyLocationNewOverlay(GpsMyLocationProvider(context), this).apply {
                        enableMyLocation()
                        if (followUserLocation) {
                            enableFollowLocation()
                        }
                    }
                    overlays.add(myLocation)
                }

                // Scale Bar
                val scaleBarOverlay = ScaleBarOverlay(this).apply {
                    setCentred(true)
                }
                overlays.add(scaleBarOverlay)

                // Rotation Overlay
                val rotationGestureOverlay = RotationGestureOverlay(this)
                overlays.add(rotationGestureOverlay)
            }
        }

        // Adjust scale bar when layout constraints change
        LaunchedEffect(containerWidthPx) {
            mapView.overlays.filterIsInstance<ScaleBarOverlay>().firstOrNull()?.let { scaleBar ->
                scaleBar.setScaleBarOffset(containerWidthPx / 2, 10)
                mapView.invalidate()
            }
        }

        // Lifecycle management for Map and GPS updates
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                val myLocationOverlay = mapView.overlays.filterIsInstance<MyLocationNewOverlay>().firstOrNull()
                when (event) {
                    Lifecycle.Event.ON_RESUME -> {
                        mapView.onResume()
                        myLocationOverlay?.enableMyLocation()
                        if (followUserLocation) myLocationOverlay?.enableFollowLocation()
                    }
                    Lifecycle.Event.ON_PAUSE -> {
                        myLocationOverlay?.disableMyLocation()
                        mapView.onPause()
                    }
                    else -> {}
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                mapView.overlays.filterIsInstance<MyLocationNewOverlay>().firstOrNull()?.disableMyLocation()
                mapView.onDetach()
            }
        }

        // Smoothly animate to new location when center changes (if not following location)
        LaunchedEffect(center) {
            if (!followUserLocation) {
                mapView.controller.animateTo(center)
            }
        }

        // Update zoom level
        LaunchedEffect(zoomLevel) {
            mapView.controller.setZoom(zoomLevel)
        }

        LaunchedEffect(markers) {
            mapView.overlays.removeAll { it is Marker }

            markers.forEach { markerData ->
                val marker = Marker(mapView).apply {
                    id = markerData.id
                    position = markerData.position
                    title = markerData.title
                    snippet = markerData.snippet

                    // Set custom icon (Drawable or Resource ID)
                    when {
                        markerData.iconDrawable != null -> icon = markerData.iconDrawable
                        markerData.iconResId != null -> {
                            icon = ContextCompat.getDrawable(context, markerData.iconResId)
                        }
                    }

                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                    setOnMarkerClickListener { clickedMarker, _ ->
                        // Show info window popup if title/snippet is set
                        if (!markerData.title.isNullOrEmpty()) {
                            showInfoWindow()
                        }

                        // Trigger individual marker click callback
                        markerData.onClick?.invoke()

                        // Trigger screen-level map click callback
                        clickedMarker?.id?.let { markerId -> onMarkerClick(markerId) }
                        true
                    }
                }
                mapView.overlays.add(marker)
            }
            mapView.invalidate()
        }

        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )
    }
}