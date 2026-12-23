package com.tuaatlas.travel.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.tuaatlas.travel.model.ItineraryStop

object GoogleMapsExporter {

    fun openSingleStop(context: Context, stop: ItineraryStop) {
        val query = Uri.encode("${stop.title}, ${stop.city}")
        val url = "https://www.google.com/maps/search/?api=1&query=${stop.lat},${stop.lng}($query)"
        launchMapsUrl(context, url)
    }

    fun openSingleLocation(context: Context, name: String, city: String, lat: Double, lng: Double) {
        val query = Uri.encode("$name, $city")
        val url = "https://www.google.com/maps/search/?api=1&query=$lat,$lng($query)"
        launchMapsUrl(context, url)
    }

    /**
     * Uses path-based multi-stop directions URL (/maps/dir/stop1/stop2/stop3/.../data=!4m2!4m1!3e2)
     * so Android's Google Maps app loads ALL stops (up to 10) in walking mode instead of dropping waypoints.
     */
    fun openDailyWalkingRoute(context: Context, stops: List<ItineraryStop>) {
        val routeStops = stops
            .filterNot { it.isAccommodationPrompt }
            .take(10)

        if (routeStops.isEmpty()) return
        if (routeStops.size == 1) {
            openSingleStop(context, routeStops.first())
            return
        }

        val pathSegments = routeStops.joinToString("/") { stop ->
            "${stop.lat},${stop.lng}"
        }
        val first = routeStops.first()
        // !3e2 selects walking directions in Google Maps
        val url = "https://www.google.com/maps/dir/$pathSegments/@${first.lat},${first.lng},14z/data=!4m2!4m1!3e2"
        launchMapsUrl(context, url)
    }

    private fun launchMapsUrl(context: Context, url: String) {
        val uri = Uri.parse(url)
        val mapsIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (mapsIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(mapsIntent)
        } else {
            context.startActivity(fallbackIntent)
        }
    }
}
