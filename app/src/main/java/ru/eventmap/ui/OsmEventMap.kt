package ru.eventmap.ui

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import ru.eventmap.domain.Event

/** Координаты WGS84. */
data class GeoPosition(val latitude: Double, val longitude: Double)

data class MapFocusRequest(val event: Event, val token: Long)

private class MapRenderCache {
    var events: List<Event>? = null
    var focusToken: Long? = null
}

@Composable
fun OsmEventMap(
    events: List<Event>,
    initialCenter: GeoPosition,
    focusRequest: MapFocusRequest?,
    onCenterChanged: (GeoPosition) -> Unit,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestCenterCallback = rememberUpdatedState(onCenterChanged)
    val latestEventCallback = rememberUpdatedState(onEventClick)

    val mapView = remember(context) {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(12.0)
            controller.setCenter(GeoPoint(initialCenter.latitude, initialCenter.longitude))

            addMapListener(object : MapListener {
                override fun onScroll(event: ScrollEvent?): Boolean {
                    emitCenter(latestCenterCallback.value)
                    return false
                }

                override fun onZoom(event: ZoomEvent?): Boolean {
                    emitCenter(latestCenterCallback.value)
                    return false
                }

                private fun emitCenter(callback: (GeoPosition) -> Unit) {
                    val center = mapCenter
                    callback(GeoPosition(center.latitude, center.longitude))
                }
            })
        }
    }

    DisposableEffect(mapView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onDetach()
        }
    }

    val renderCache = remember(mapView) { MapRenderCache() }
    AndroidView(
        factory = { mapView },
        modifier = modifier.fillMaxSize(),
        update = { view ->
            if (renderCache.events != events) {
                view.overlays.filterIsInstance<Marker>().forEach { marker -> view.overlays.remove(marker) }
                events.forEach { event ->
                    val marker = Marker(view).apply {
                        position = GeoPoint(event.latitude, event.longitude)
                        title = event.title
                        snippet = event.venue.ifBlank { event.title }
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            latestEventCallback.value(event)
                            true
                        }
                    }
                    view.overlays.add(marker)
                }
                renderCache.events = events.toList()
            }

            if (focusRequest != null && focusRequest.token != renderCache.focusToken) {
                view.controller.setZoom(15.0)
                view.controller.animateTo(
                    GeoPoint(focusRequest.event.latitude, focusRequest.event.longitude),
                )
                renderCache.focusToken = focusRequest.token
            }
            view.invalidate()
        },
    )
}
