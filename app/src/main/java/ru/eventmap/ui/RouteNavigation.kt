package ru.eventmap.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import ru.eventmap.domain.Event

/** Открывает направления OpenStreetMap; геолокация запрашивается только по нажатию на маршрут. */
fun openOsmRoute(context: Context, event: Event) {
    val hasLocationPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED

    val currentLocation = if (hasLocationPermission) lastKnownLocation(context) else null
    val destination = "${event.latitude},${event.longitude}"
    val url = if (currentLocation != null) {
        "https://www.openstreetmap.org/directions?engine=fossgis_osrm_car" +
            "&route=${currentLocation.latitude},${currentLocation.longitude};$destination"
    } else {
        Toast.makeText(
            context,
            "Не удалось определить старт. Открыта точка события — задайте начало маршрута в OSM.",
            Toast.LENGTH_LONG,
        ).show()
        "https://www.openstreetmap.org/?mlat=${event.latitude}" +
            "&mlon=${event.longitude}#map=16/${event.latitude}/${event.longitude}"
    }

    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "Не удалось открыть OpenStreetMap", Toast.LENGTH_SHORT).show()
    }
}

@Suppress("MissingPermission")
private fun lastKnownLocation(context: Context): Location? {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    return runCatching {
        manager.allProviders
            .mapNotNull { provider -> manager.getLastKnownLocation(provider) }
            .maxByOrNull { it.time }
    }.getOrNull()
}
