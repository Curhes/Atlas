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

    fun openDailyWalkingRoute(context: Context, stops: List<ItineraryStop>) {
        val routeStops = stops.filterNot { it.isAccommodationPrompt }
        if (routeStops.isEmpty()) return
        if (routeStops.size == 1) {
            openSingleStop(context, routeStops.first())
            return
        }

        val origin = "${routeStops.first().lat},${routeStops.first().lng}"
        val destination = "${routeStops.last().lat},${routeStops.last().lng}"
        val middle = routeStops.drop(1).dropLast(1).take(9)
        val waypointsParam = if (middle.isNotEmpty()) {
            "&waypoints=" + Uri.encode(middle.joinToString("|") { "${it.lat},${it.lng}" })
        } else {
            ""
        }
        val url = "https://www.google.com/maps/dir/?api=1" +
            "&origin=$origin&destination=$destination$waypointsParam&travelmode=walking"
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
