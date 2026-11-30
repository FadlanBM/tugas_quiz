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
}
