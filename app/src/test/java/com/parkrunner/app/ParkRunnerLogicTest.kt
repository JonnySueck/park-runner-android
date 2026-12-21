package com.parkrunner.app

import com.parkrunner.app.data.ParkDataRepository
import com.parkrunner.app.data.ParkMath
import com.parkrunner.app.data.RunnerProfile
import com.parkrunner.app.data.calculateLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParkRunnerLogicTest {

    @Test
    fun formatTime_formatsMinutesSecondsTenths() {
        assertEquals("03:34.2", ParkMath.formatTime(214.2))
        assertEquals("02:14.8", ParkMath.formatTime(134.8))
        assertEquals("00:00.0", ParkMath.formatTime(-5.0))
    }

    @Test
    fun formatPace_formatsMinPerKm() {
        assertEquals("03:29", ParkMath.formatPace(209.4))
        assertEquals("03:48", ParkMath.formatPace(228.2))
    }

    @Test
    fun formatDelta_includesSignAndTenths() {
        assertEquals("-0:06.8", ParkMath.formatDelta(-6.8))
        assertEquals("+0:04.2", ParkMath.formatDelta(4.2))
    }

    @Test
    fun maxLevel_onlyReachedWhenAllStateParksVisited() {
        val midProfile = RunnerProfile(xp = 15000, stateParksVisited = 119, stateTotalParks = 120)
        assertFalse(midProfile.isMaxLevel)
        assertTrue(midProfile.level < 50)

        val legendProfile = RunnerProfile(xp = 2400, stateParksVisited = 120, stateTotalParks = 120)
        assertTrue(legendProfile.isMaxLevel)
        assertEquals(50, legendProfile.level)
        assertEquals("State Legend", legendProfile.levelTitle)
    }

    @Test
    fun calculateLevel_matchesProgressionTiers() {
        assertEquals(1, calculateLevel(0, 1, 120))
        assertEquals(5, calculateLevel(1200, 15, 120))
        assertEquals(8, calculateLevel(2450, 44, 120))
        assertEquals(12, calculateLevel(4500, 65, 120))
        assertEquals(20, calculateLevel(8500, 95, 120))
        assertEquals(50, calculateLevel(9000, 120, 120))
    }

    @Test
    fun haversineKm_calculatesReasonableDistance() {
        val d = ParkMath.haversineKm(45.5231, -122.6765, 45.5256, -122.6788)
        assertTrue("Expected ~0.33 km, got $d", d in 0.25..0.45)
    }

    @Test
    fun stateList_containsAllFiftyStatesAndOregon120() {
        assertEquals(50, ParkDataRepository.usStates.size)
        assertEquals(120, ParkDataRepository.stateParkCount("Oregon"))
    }
}
