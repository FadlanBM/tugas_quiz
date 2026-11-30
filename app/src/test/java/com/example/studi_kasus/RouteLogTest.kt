package com.example.studi_kasus

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RouteLogTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun preservesPointsAcrossInstancesAndSkipsIncompleteLine() {
        val file = folder.newFile("route.csv")
        val first = RoutePoint(1000L, -6.2, 106.8)
        val second = RoutePoint(2000L, -6.3, 106.9)
        RouteLog(file).append(first)
        RouteLog(file).append(second)
        file.appendText("3000,-6.4,\n")

        assertEquals(listOf(first, second), RouteLog(file).read())
    }

    @Test fun calculatesTotalDistanceKmForEmptySingleAndMultiplePoints() {
        assertEquals(0.0, totalDistanceKm(emptyList()), 1e-9)
        val p1 = RoutePoint(1000L, -6.175392, 106.827153)
        assertEquals(0.0, totalDistanceKm(listOf(p1)), 1e-9)

        val p2 = RoutePoint(2000L, -6.195022, 106.823015)
        val p3 = RoutePoint(3000L, -6.208763, 106.845599)
        val expected = distanceKm(p1, p2) + distanceKm(p2, p3)
        assertEquals(expected, totalDistanceKm(listOf(p1, p2, p3)), 1e-9)
        assertEquals(2.23, distanceKm(p1, p2), 0.05)

        val file = folder.newFile("distance_route.csv")
        val log = RouteLog(file)
        log.append(p1)
        log.append(p2)
        log.append(p3)
        assertEquals(expected, log.totalDistanceKm(), 1e-9)
    }
}
