package com.example.studi_kasus

import java.io.File

data class RoutePoint(val time: Long, val latitude: Double, val longitude: Double)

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
}
