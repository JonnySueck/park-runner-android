package com.parkrunner.app.data

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class MedalType(val label: String) {
    GOLD("Gold #1"),
    SILVER("Silver #2"),
    BRONZE("Bronze"),
    NONE("No medal")
}

enum class ParkFilter(val label: String) {
    ALL("All"),
    NOT_VISITED("Not visited"),
    AWARDS("Awards")
}

enum class SocialPlatform(val displayName: String) {
    FACEBOOK("Facebook"),
    TWITTER("Twitter"),
    INSTAGRAM("Instagram")
}

data class TimedTrial(
    val id: String,
    val name: String,
    val distanceKm: Double,
    val elevationGainM: Int,
    val courseRecordSeconds: Double,
    val courseRecordHolder: String,
    val userBestSeconds: Double? = null,
    val userRank: Int? = null,
    val totalRunners: Int = 48,
    val leaderboard: List<TrialLeaderEntry> = emptyList()
)

data class TrialLeaderEntry(
    val rank: Int,
    val runnerName: String,
    val paceDisplay: String,
    val dateDisplay: String,
    val timeSeconds: Double,
    val isCurrentUser: Boolean = false
)

data class Park(
    val id: String,
    val name: String,
    val district: String,
    val surface: String,
    val loopDistanceKm: Double,
    val elevationGainM: Int,
    val baseDistanceKm: Double,
    val latitude: Double,
    val longitude: Double,
    // Relative map coordinates (0f..1f) for stylized park map canvas
    val mapX: Float,
    val mapY: Float,
    val isDiscovered: Boolean,
    val isVisited: Boolean,
    val isBookmarked: Boolean = false,
    val ownerName: String,
    val medal: MedalType = MedalType.NONE,
    val statusSummary: String,
    val trials: List<TimedTrial>
)

data class BadgeItem(
    val id: String,
    val parkId: String? = null,
    val title: String,
    val subtitle: String,
    val tag: String,
    val isEarned: Boolean,
    val isLocked: Boolean = false,
    val kind: BadgeKind = BadgeKind.DISCOVERY
)

enum class BadgeKind {
    DISCOVERY,
    CROWN,
    MILESTONE,
    LOCKED,
    LEGEND
}

data class StateLeaderboardEntry(
    val rank: Int,
    val runnerName: String,
    val levelLabel: String,
    val parksVisited: Int,
    val totalStateParks: Int,
    val courseRecords: Int,
    val xp: Int,
    val isFriend: Boolean = false,
    val isCurrentUser: Boolean = false,
    val isMaxLevel: Boolean = false
)

data class LevelTier(
    val code: String,
    val title: String,
    val xpRequired: Int,
    val parksRequired: Int,
    val description: String,
    val isMax: Boolean = false
)

data class SocialConnection(
    val platform: SocialPlatform,
    val isConnected: Boolean,
    val friendsCount: Int = 0
)

data class RunnerProfile(
    val fullName: String = "Maya Chen",
    val username: String = "MayaChen",
    val email: String = "maya.chen@parkrunner.app",
    val state: String = "Oregon",
    val district: String = "Cedar District",
    val xp: Int = 2450,
    val stateParksVisited: Int = 44,
    val stateTotalParks: Int = 120,
    val districtParksVisited: Int = 7,
    val districtTotalParks: Int = 12,
    val badgesEarned: Int = 9,
    val courseRecordsOwned: Int = 3,
    val stateRank: Int = 42,
    val stateTotalRunners: Int = 1480,
    val friendsRank: Int = 2,
    val friendsCount: Int = 14
) {
    val isMaxLevel: Boolean
        get() = stateParksVisited >= stateTotalParks

    val level: Int
        get() = if (isMaxLevel) 50 else calculateLevel(xp, stateParksVisited, stateTotalParks)

    val levelTitle: String
        get() = when {
            isMaxLevel -> "State Legend"
            level >= 20 -> "Summit Guide"
            level >= 12 -> "Ridge Runner"
            level >= 8 -> "Trailblazer"
            level >= 5 -> "Pathseeker"
            else -> "Trailhead"
        }

    val nextLevelXp: Int
        get() = when {
            isMaxLevel -> xp
            level < 5 -> 1200
            level < 8 -> 2400
            level < 9 -> 2800
            level < 12 -> 4500
            level < 20 -> 8500
            else -> 14000
        }

    val xpProgressFraction: Float
        get() = if (isMaxLevel) 1f else (xp.toFloat() / nextLevelXp.coerceAtLeast(1)).coerceIn(0f, 1f)

    val stateProgressFraction: Float
        get() = (stateParksVisited.toFloat() / stateTotalParks.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class ActiveRunState(
    val parkId: String,
    val trialId: String,
    val parkName: String,
    val trialName: String,
    val targetDistanceKm: Double,
    val courseRecordSeconds: Double,
    val courseRecordHolder: String,
    val userPrSeconds: Double?,
    val elapsedMs: Long = 0L,
    val isRunning: Boolean = false
) {
    val elapsedSeconds: Double
        get() = elapsedMs / 1000.0

    val simulatedPaceSecPerKm: Double
        get() = (courseRecordSeconds / targetDistanceKm) * 0.96

    val distanceCoveredKm: Double
        get() = (elapsedSeconds / simulatedPaceSecPerKm).coerceAtMost(targetDistanceKm)

    val progressFraction: Float
        get() = (distanceCoveredKm / targetDistanceKm).toFloat().coerceIn(0f, 1f)

    val currentPaceSecondsPerKm: Double
        get() = if (distanceCoveredKm > 0.01) elapsedSeconds / distanceCoveredKm else courseRecordSeconds / targetDistanceKm

    val deltaVsPrSeconds: Double?
        get() {
            val pr = userPrSeconds ?: return null
            val expectedElapsedAtDist = pr * progressFraction
            return elapsedSeconds - expectedElapsedAtDist
        }
}

data class TrialResultSummary(
    val parkId: String,
    val parkName: String,
    val trialName: String,
    val elapsedSeconds: Double,
    val avgPaceSecondsPerKm: Double,
    val previousOwner: String,
    val previousRecordSeconds: Double,
    val deltaVsCrSeconds: Double,
    val medal: MedalType,
    val isNewCourseRecord: Boolean,
    val xpGained: Int,
    val totalRunners: Int,
    val leveledUpTo: Int? = null
)

object ParkMath {
    const val XP_DISCOVER_PARK = 250
    const val XP_EARN_BADGE = 150
    const val XP_COURSE_RECORD = 400
    const val PARK_UNLOCK_RADIUS_METERS = 250.0

    fun formatTime(totalSeconds: Double): String {
        val totalTenths = (totalSeconds.coerceAtLeast(0.0) * 10.0).roundToInt()
        val minutes = totalTenths / 600
        val seconds = (totalTenths % 600) / 10
        val tenths = totalTenths % 10
        return String.format("%02d:%02d.%d", minutes, seconds, tenths)
    }

    fun formatPace(secondsPerKm: Double): String {
        val totalSecs = secondsPerKm.coerceAtLeast(0.0).roundToInt()
        val minutes = totalSecs / 60
        val seconds = totalSecs % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    fun formatDelta(deltaSeconds: Double): String {
        val sign = if (deltaSeconds < 0) "-" else "+"
        val totalTenths = (kotlin.math.abs(deltaSeconds) * 10.0).roundToInt()
        val minutes = totalTenths / 600
        val seconds = (totalTenths % 600) / 10
        val tenths = totalTenths % 10
        return String.format("%s%d:%02d.%d", sign, minutes, seconds, tenths)
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}

fun calculateLevel(xp: Int, visitedParks: Int, totalStateParks: Int): Int {
    if (visitedParks >= totalStateParks) return 50
    return when {
        xp >= 8500 -> 20 + ((xp - 8500) / 800).coerceAtMost(29)
        xp >= 4500 -> 12 + ((xp - 4500) / 500).coerceAtMost(7)
        xp >= 2800 -> 9 + ((xp - 2800) / 566).coerceAtMost(2)
        xp >= 2400 -> 8
        xp >= 1200 -> 5 + ((xp - 1200) / 400).coerceAtMost(2)
        else -> 1 + (xp / 300).coerceAtMost(3)
    }
}
