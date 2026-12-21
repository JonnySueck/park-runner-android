package com.parkrunner.app.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ParkRunnerUiState(
    val isAuthenticated: Boolean = false,
    val profile: RunnerProfile = RunnerProfile(),
    val parks: List<Park> = ParkDataRepository.initialParks(),
    val badges: List<BadgeItem> = ParkDataRepository.initialBadges(),
    val socialConnections: List<SocialConnection> = ParkDataRepository.initialSocialConnections(),
    val selectedFilter: ParkFilter = ParkFilter.ALL,
    val selectedParkId: String = "cedar_ridge",
    val selectedLeaderboardParkId: String = "cedar_ridge",
    val userLat: Double = ParkDataRepository.defaultLatitude,
    val userLng: Double = ParkDataRepository.defaultLongitude,
    val isLiveGps: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val activeRun: ActiveRunState? = null,
    val lastTrialResult: TrialResultSummary? = null,
    val lastDiscoveredParkId: String? = null,
    val resetEmail: String = "maya.chen@parkrunner.app"
) {
    val selectedPark: Park
        get() = parks.firstOrNull { it.id == selectedParkId } ?: parks.first()

    val filteredParks: List<Park>
        get() = when (selectedFilter) {
            ParkFilter.ALL -> parks
            ParkFilter.NOT_VISITED -> parks.filter { !it.isVisited }
            ParkFilter.AWARDS -> parks.filter { it.medal != MedalType.NONE || !it.isDiscovered }
        }

    val stateLeaderboard: List<StateLeaderboardEntry>
        get() = ParkDataRepository.stateLeaderboard.map { entry ->
            if (entry.isCurrentUser) {
                entry.copy(
                    runnerName = "${profile.fullName} (You)",
                    levelLabel = if (profile.isMaxLevel) "Max Lvl" else "Lvl ${profile.level}",
                    parksVisited = profile.stateParksVisited,
                    totalStateParks = profile.stateTotalParks,
                    courseRecords = profile.courseRecordsOwned,
                    xp = profile.xp,
                    isMaxLevel = profile.isMaxLevel
                )
            } else {
                entry.copy(totalStateParks = profile.stateTotalParks)
            }
        }

    val friendsLeaderboard: List<StateLeaderboardEntry>
        get() = ParkDataRepository.friendsLeaderboard.map { entry ->
            if (entry.isCurrentUser) {
                entry.copy(
                    runnerName = "${profile.fullName} (You)",
                    levelLabel = if (profile.isMaxLevel) "Max Lvl" else "Lvl ${profile.level}",
                    parksVisited = profile.stateParksVisited,
                    totalStateParks = profile.stateTotalParks,
                    courseRecords = profile.courseRecordsOwned,
                    xp = profile.xp,
                    isMaxLevel = profile.isMaxLevel
                )
            } else {
                entry.copy(totalStateParks = profile.stateTotalParks)
            }
        }
}

class ParkRunnerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ParkRunnerUiState())
    val uiState: StateFlow<ParkRunnerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun setFilter(filter: ParkFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun selectPark(parkId: String) {
        _uiState.update { it.copy(selectedParkId = parkId) }
    }

    fun selectLeaderboardPark(parkId: String) {
        _uiState.update { it.copy(selectedLeaderboardParkId = parkId) }
    }

    fun toggleBookmark(parkId: String) {
        _uiState.update { state ->
            state.copy(
                parks = state.parks.map { park ->
                    if (park.id == parkId) park.copy(isBookmarked = !park.isBookmarked) else park
                }
            )
        }
    }

    fun updateLocation(lat: Double, lng: Double, isLive: Boolean) {
        _uiState.update { state ->
            val updated = state.copy(
                userLat = lat,
                userLng = lng,
                isLiveGps = isLive,
                hasLocationPermission = true
            )
            // Check real-world proximity for unlocking undiscovered parks
            val nearUndiscovered = updated.parks.firstOrNull { !it.isDiscovered &&
                ParkMath.haversineKm(lat, lng, it.latitude, it.longitude) * 1000.0 <= ParkMath.PARK_UNLOCK_RADIUS_METERS
            }
            if (nearUndiscovered != null) {
                discoverParkInternal(updated, nearUndiscovered.id)
            } else {
                updated
            }
        }
    }

    fun setLocationPermission(granted: Boolean) {
        _uiState.update { it.copy(hasLocationPermission = granted) }
    }

    fun distanceToParkKm(park: Park): Double {
        val state = _uiState.value
        if (!state.isLiveGps) return park.baseDistanceKm
        val computed = ParkMath.haversineKm(state.userLat, state.userLng, park.latitude, park.longitude)
        // If user is outside Portland demo area (> 25 km), show curated Cedar District distances
        return if (computed > 25.0) park.baseDistanceKm else computed
    }

    fun signUp(username: String, email: String, stateName: String) {
        val cleanName = username.trim().ifEmpty { "Maya Chen" }
        val cleanEmail = email.trim().ifEmpty { "maya.chen@parkrunner.app" }
        val totalParks = ParkDataRepository.stateParkCount(stateName)
        _uiState.update { s ->
            s.copy(
                isAuthenticated = true,
                profile = s.profile.copy(
                    fullName = cleanName,
                    username = cleanName.replace(" ", ""),
                    email = cleanEmail,
                    state = stateName,
                    stateTotalParks = totalParks
                ),
                resetEmail = cleanEmail
            )
        }
    }

    fun logIn(emailOrUsername: String) {
        val clean = emailOrUsername.trim()
        _uiState.update { s ->
            s.copy(
                isAuthenticated = true,
                profile = if (clean.contains("@")) {
                    s.profile.copy(email = clean)
                } else if (clean.isNotEmpty()) {
                    s.profile.copy(fullName = clean, username = clean.replace(" ", ""))
                } else {
                    s.profile
                }
            )
        }
    }

    fun setResetEmail(email: String) {
        _uiState.update { it.copy(resetEmail = email.trim().ifEmpty { "maya.chen@parkrunner.app" }) }
    }

    fun logOut() {
        stopTimer()
        _uiState.update { it.copy(isAuthenticated = false, activeRun = null) }
    }

    fun deleteAccount() {
        stopTimer()
        _uiState.value = ParkRunnerUiState(isAuthenticated = false)
    }

    fun toggleSocial(platform: SocialPlatform) {
        _uiState.update { state ->
            val updated = state.socialConnections.map { conn ->
                if (conn.platform == platform) {
                    val nowConnected = !conn.isConnected
                    conn.copy(
                        isConnected = nowConnected,
                        friendsCount = if (nowConnected) {
                            when (platform) {
                                SocialPlatform.FACEBOOK -> 9
                                SocialPlatform.TWITTER -> 6
                                SocialPlatform.INSTAGRAM -> 14
                            }
                        } else 0
                    )
                } else conn
            }
            state.copy(
                socialConnections = updated,
                profile = state.profile.copy(
                    friendsCount = updated.sumOf { it.friendsCount }.coerceAtLeast(1)
                )
            )
        }
    }

    fun discoverPark(parkId: String) {
        _uiState.update { state -> discoverParkInternal(state, parkId) }
    }

    private fun discoverParkInternal(state: ParkRunnerUiState, parkId: String): ParkRunnerUiState {
        val park = state.parks.firstOrNull { it.id == parkId } ?: return state
        if (park.isDiscovered) {
            return state.copy(selectedParkId = parkId, lastDiscoveredParkId = parkId)
        }

        val updatedParks = state.parks.map {
            if (it.id == parkId) {
                it.copy(
                    isDiscovered = true,
                    isVisited = true,
                    statusSummary = "Owned by ${it.ownerName}"
                )
            } else it
        }

        val updatedBadges = state.badges.map { badge ->
            if (badge.parkId == parkId) {
                badge.copy(
                    title = park.name.replace(" Trail", ""),
                    subtitle = "First visit · Today",
                    tag = "Today",
                    isEarned = true,
                    isLocked = false,
                    kind = BadgeKind.DISCOVERY
                )
            } else badge
        }

        val p = state.profile
        val updatedProfile = p.copy(
            xp = p.xp + ParkMath.XP_DISCOVER_PARK,
            stateParksVisited = (p.stateParksVisited + 1).coerceAtMost(p.stateTotalParks),
            districtParksVisited = (p.districtParksVisited + 1).coerceAtMost(p.districtTotalParks),
            badgesEarned = p.badgesEarned + 1
        )

        return state.copy(
            parks = updatedParks,
            badges = updatedBadges,
            profile = updatedProfile,
            selectedParkId = parkId,
            lastDiscoveredParkId = parkId
        )
    }

    fun startTrial(parkId: String, trialId: String? = null) {
        val park = _uiState.value.parks.firstOrNull { it.id == parkId } ?: return
        val trial = park.trials.firstOrNull { it.id == trialId } ?: park.trials.firstOrNull() ?: return

        stopTimer()
        _uiState.update {
            it.copy(
                selectedParkId = park.id,
                activeRun = ActiveRunState(
                    parkId = park.id,
                    trialId = trial.id,
                    parkName = park.name,
                    trialName = trial.name,
                    targetDistanceKm = trial.distanceKm,
                    courseRecordSeconds = trial.courseRecordSeconds,
                    courseRecordHolder = trial.courseRecordHolder,
                    userPrSeconds = trial.userBestSeconds,
                    elapsedMs = 134_800L, // Starts at 02:14.8 matching Stitch design preview
                    isRunning = true
                )
            )
        }
        startTimerLoop()
    }

    fun toggleRunPause() {
        val run = _uiState.value.activeRun ?: return
        val nowRunning = !run.isRunning
        _uiState.update { it.copy(activeRun = run.copy(isRunning = nowRunning)) }
        if (nowRunning) startTimerLoop() else stopTimer()
    }

    fun finishActiveTrial(beatCourseRecordOverride: Boolean = true): TrialResultSummary? {
        stopTimer()
        val state = _uiState.value
        val run = state.activeRun ?: return null
        val park = state.parks.firstOrNull { it.id == run.parkId } ?: return null
        val trial = park.trials.firstOrNull { it.id == run.trialId } ?: return null

        // When user taps Finish Trial on the demo tracker before 100% distance,
        // compute a realistic finish (beating CR by 6.8s on Quarry Crest just like the design!).
        val finalSeconds = if (run.distanceCoveredKm >= run.targetDistanceKm - 0.05) {
            run.elapsedSeconds
        } else if (beatCourseRecordOverride) {
            (trial.courseRecordSeconds - 6.8).coerceAtLeast(10.0)
        } else {
            trial.courseRecordSeconds + 11.4
        }

        val isNewCr = finalSeconds < trial.courseRecordSeconds
        val medal = when {
            isNewCr -> MedalType.GOLD
            finalSeconds < trial.courseRecordSeconds + 8.0 -> MedalType.SILVER
            else -> MedalType.BRONZE
        }
        val xpGained = if (isNewCr) ParkMath.XP_COURSE_RECORD else ParkMath.XP_EARN_BADGE
        val previousOwner = trial.courseRecordHolder
        val oldLevel = state.profile.level
        val newXp = state.profile.xp + xpGained
        val newLevel = calculateLevel(newXp, state.profile.stateParksVisited, state.profile.stateTotalParks)
        val newTotalRunners = trial.totalRunners + 1

        val updatedParks = state.parks.map { p ->
            if (p.id != park.id) p else {
                p.copy(
                    ownerName = if (isNewCr) state.profile.fullName else p.ownerName,
                    medal = if (medal == MedalType.GOLD || p.medal == MedalType.NONE) medal else p.medal,
                    statusSummary = if (isNewCr) "Gold #1 Course Record" else p.statusSummary,
                    trials = p.trials.map { t ->
                        if (t.id != trial.id) t else {
                            val newEntry = TrialLeaderEntry(
                                rank = if (isNewCr) 1 else 4,
                                runnerName = "${state.profile.fullName} (You)",
                                paceDisplay = "${ParkMath.formatPace(finalSeconds / t.distanceKm)} /km",
                                dateDisplay = "Today",
                                timeSeconds = finalSeconds,
                                isCurrentUser = true
                            )
                            val mergedBoard = (t.leaderboard.filterNot { it.isCurrentUser } + newEntry)
                                .sortedBy { it.timeSeconds }
                                .mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }

                            t.copy(
                                courseRecordSeconds = if (isNewCr) finalSeconds else t.courseRecordSeconds,
                                courseRecordHolder = if (isNewCr) state.profile.fullName else t.courseRecordHolder,
                                userBestSeconds = minOf(t.userBestSeconds ?: finalSeconds, finalSeconds),
                                userRank = if (isNewCr) 1 else t.userRank ?: 4,
                                totalRunners = newTotalRunners,
                                leaderboard = mergedBoard
                            )
                        }
                    }
                )
            }
        }

        val updatedProfile = state.profile.copy(
            xp = newXp,
            courseRecordsOwned = state.profile.courseRecordsOwned + if (isNewCr) 1 else 0,
            badgesEarned = state.profile.badgesEarned + if (isNewCr) 1 else 0
        )

        val summary = TrialResultSummary(
            parkId = park.id,
            parkName = park.name,
            trialName = trial.name,
            elapsedSeconds = finalSeconds,
            avgPaceSecondsPerKm = finalSeconds / trial.distanceKm,
            previousOwner = previousOwner,
            previousRecordSeconds = trial.courseRecordSeconds,
            deltaVsCrSeconds = finalSeconds - trial.courseRecordSeconds,
            medal = medal,
            isNewCourseRecord = isNewCr,
            xpGained = xpGained,
            totalRunners = newTotalRunners,
            leveledUpTo = if (newLevel > oldLevel) newLevel else null
        )

        _uiState.update {
            it.copy(
                parks = updatedParks,
                profile = updatedProfile,
                activeRun = null,
                lastTrialResult = summary,
                selectedLeaderboardParkId = park.id
            )
        }
        return summary
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(100L)
                val current = _uiState.value.activeRun ?: break
                if (!current.isRunning) break
                _uiState.update { state ->
                    val run = state.activeRun ?: return@update state
                    state.copy(activeRun = run.copy(elapsedMs = run.elapsedMs + 100L))
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}
