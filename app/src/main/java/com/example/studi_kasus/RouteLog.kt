package com.example.studi_kasus

import java.io.File
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class RoutePoint(val time: Long, val latitude: Double, val longitude: Double)

private const val EARTH_RADIUS_KM = 6371.0

/** Calculates the great-circle distance in kilometers between two [RoutePoint]s using the Haversine formula. */
fun distanceKm(from: RoutePoint, to: RoutePoint): Double {
    val dLat = Math.toRadians(to.latitude - from.latitude)
    val dLon = Math.toRadians(to.longitude - from.longitude)
    val lat1 = Math.toRadians(from.latitude)
    val lat2 = Math.toRadians(to.latitude)
    val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return EARTH_RADIUS_KM * c
}

/** Sums the segment distances in kilometers along an ordered list of [RoutePoint]s. */
fun totalDistanceKm(points: List<RoutePoint>): Double =
    points.zipWithNext { a, b -> distanceKm(a, b) }.sum()

class RouteLog(private val file: File) {
    fun read(): List<RoutePoint> = if (!file.exists()) emptyList() else file.useLines { lines ->
        lines.mapNotNull { line ->
            val parts = line.split(',')
            if (parts.size != 3) return@mapNotNull null
            val time = parts[0].toLongOrNull() ?: return@mapNotNull null
            val latitude = parts[1].toDoubleOrNull() ?: return@mapNotNull null
            val longitude = parts[2].toDoubleOrNull() ?: return@mapNotNull null
            if (!latitude.isFinite() || !longitude.isFinite() || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return@mapNotNull null
            RoutePoint(time, latitude, longitude)
        }.toList()
    }

    fun append(point: RoutePoint) {
        file.appendText("${point.time},${point.latitude},${point.longitude}\n")
    }

    fun totalDistanceKm(): Double = totalDistanceKm(read())
}
