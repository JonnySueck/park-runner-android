package com.parkrunner.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.parkrunner.app.data.ParkFilter
import com.parkrunner.app.data.ParkRunnerViewModel
import com.parkrunner.app.ui.components.BottomNavTab
import com.parkrunner.app.ui.components.ParkRunnerBottomBar
import com.parkrunner.app.ui.screens.AccountSettingsScreen
import com.parkrunner.app.ui.screens.ActiveRunTrialTrackerScreen
import com.parkrunner.app.ui.screens.BadgesParkLeaderboardScreen
import com.parkrunner.app.ui.screens.CourseRecordOwnershipCelebrationScreen
import com.parkrunner.app.ui.screens.ForgotPasswordScreen
import com.parkrunner.app.ui.screens.LogInScreen
import com.parkrunner.app.ui.screens.MaxLevelStateLegendCelebrationScreen
import com.parkrunner.app.ui.screens.NearbyParksExploreScreen
import com.parkrunner.app.ui.screens.ParkDetailTimedTrialsScreen
import com.parkrunner.app.ui.screens.ParkDiscoveryCelebrationScreen
import com.parkrunner.app.ui.screens.ProfileLevelProgressionScreen
import com.parkrunner.app.ui.screens.ResetPasswordScreen
import com.parkrunner.app.ui.screens.SignUpScreen
import com.parkrunner.app.ui.screens.StateFriendsLeaderboardScreen
import com.parkrunner.app.ui.screens.UndiscoveredParkLockedScreen
import com.parkrunner.app.ui.screens.WelcomeAuthHubScreen
import com.parkrunner.app.ui.screens.WelcomeDiscoverParksScreen
import com.parkrunner.app.ui.screens.WelcomeTimedTrialsScreen
import com.parkrunner.app.ui.theme.LightBackground

object Routes {
    // Onboarding & Auth (7 screens)
    const val WELCOME_DISCOVER = "welcome_discover"
    const val WELCOME_TRIALS = "welcome_trials"
    const val WELCOME_AUTH_HUB = "welcome_auth_hub"
    const val SIGN_UP = "sign_up"
    const val LOG_IN = "log_in"
    const val FORGOT_PASSWORD = "forgot_password"
    const val RESET_PASSWORD = "reset_password"

    // Main app (11 screens)
    const val EXPLORE = "explore"
    const val UNDISCOVERED_PARK = "undiscovered_park"
    const val PARK_DISCOVERY = "park_discovery"
    const val PARK_DETAIL = "park_detail"
    const val ACTIVE_RUN = "active_run"
    const val COURSE_RECORD_CELEBRATION = "course_record_celebration"
    const val BADGES = "badges"
    const val RANKS = "ranks"
    const val LEVEL_PROGRESSION = "level_progression"
    const val MAX_LEVEL_CELEBRATION = "max_level_celebration"
    const val SETTINGS = "settings"

    val routesWithBottomBar = setOf(
        EXPLORE,
        UNDISCOVERED_PARK,
        PARK_DISCOVERY,
        PARK_DETAIL,
        ACTIVE_RUN,
        COURSE_RECORD_CELEBRATION,
        BADGES,
        RANKS,
        LEVEL_PROGRESSION,
        MAX_LEVEL_CELEBRATION,
        SETTINGS
    )
}

@Composable
fun ParkRunnerApp(
    viewModel: ParkRunnerViewModel,
    onRequestLocationPermission: () -> Unit
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.WELCOME_DISCOVER
    var badgesInitialTab by remember { mutableIntStateOf(0) }

    val selectedTab = when (currentRoute) {
        Routes.EXPLORE, Routes.UNDISCOVERED_PARK, Routes.PARK_DISCOVERY, Routes.PARK_DETAIL -> BottomNavTab.EXPLORE
        Routes.ACTIVE_RUN, Routes.COURSE_RECORD_CELEBRATION -> BottomNavTab.RUN
        Routes.RANKS -> BottomNavTab.RANKS
        Routes.BADGES, Routes.LEVEL_PROGRESSION, Routes.MAX_LEVEL_CELEBRATION, Routes.SETTINGS -> BottomNavTab.BADGES
        else -> BottomNavTab.EXPLORE
    }

    val navigateToMain: () -> Unit = {
        onRequestLocationPermission()
        navController.navigate(Routes.EXPLORE) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    Scaffold(
        containerColor = LightBackground,
        bottomBar = {
            if (currentRoute in Routes.routesWithBottomBar) {
                ParkRunnerBottomBar(
                    selectedTab = selectedTab,
                    onSelectTab = { tab ->
                        when (tab) {
                            BottomNavTab.EXPLORE -> navController.navigate(Routes.EXPLORE) {
                                popUpTo(Routes.EXPLORE) { inclusive = false }
                                launchSingleTop = true
                            }
                            BottomNavTab.RUN -> {
                                if (state.activeRun == null) {
                                    val runPark = state.parks.firstOrNull { it.isDiscovered } ?: state.parks.first()
                                    viewModel.startTrial(runPark.id)
                                }
                                navController.navigate(Routes.ACTIVE_RUN) { launchSingleTop = true }
                            }
                            BottomNavTab.RANKS -> navController.navigate(Routes.RANKS) { launchSingleTop = true }
                            BottomNavTab.BADGES -> {
                                badgesInitialTab = 0
                                navController.navigate(Routes.BADGES) { launchSingleTop = true }
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.WELCOME_DISCOVER
            ) {
                // 1. welcome_discover_parks
                composable(Routes.WELCOME_DISCOVER) {
                    WelcomeDiscoverParksScreen(
                        onNext = { navController.navigate(Routes.WELCOME_TRIALS) },
                        onLogIn = { navController.navigate(Routes.LOG_IN) }
                    )
                }

                // 2. welcome_timed_trials
                composable(Routes.WELCOME_TRIALS) {
                    WelcomeTimedTrialsScreen(
                        onNext = { navController.navigate(Routes.WELCOME_AUTH_HUB) },
                        onLogIn = { navController.navigate(Routes.LOG_IN) }
                    )
                }

                // 3. welcome_sign_up_or_log_in
                composable(Routes.WELCOME_AUTH_HUB) {
                    WelcomeAuthHubScreen(
                        onCreateAccount = { navController.navigate(Routes.SIGN_UP) },
                        onLogIn = { navController.navigate(Routes.LOG_IN) },
                        onQuickContinue = { email ->
                            viewModel.logIn(email)
                            navigateToMain()
                        }
                    )
                }

                // 4. sign_up
                composable(Routes.SIGN_UP) {
                    SignUpScreen(
                        onBack = { navController.popBackStack() },
                        onCreateAccount = { username, email, stateName ->
                            viewModel.signUp(username, email, stateName)
                            navigateToMain()
                        },
                        onGoToLogIn = { navController.navigate(Routes.LOG_IN) }
                    )
                }

                // 5. log_in
                composable(Routes.LOG_IN) {
                    LogInScreen(
                        stateName = state.profile.state,
                        onBack = { navController.popBackStack() },
                        onLogIn = { emailOrUser ->
                            viewModel.logIn(emailOrUser)
                            navigateToMain()
                        },
                        onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                        onGoToSignUp = { navController.navigate(Routes.SIGN_UP) }
                    )
                }

                // 6. forgot_password
                composable(Routes.FORGOT_PASSWORD) {
                    ForgotPasswordScreen(
                        initialEmail = state.resetEmail,
                        onBack = { navController.popBackStack() },
                        onSendLink = { email -> viewModel.setResetEmail(email) },
                        onOpenResetLink = { navController.navigate(Routes.RESET_PASSWORD) },
                        onReturnToLogIn = { navController.navigate(Routes.LOG_IN) }
                    )
                }

                // 7. reset_password
                composable(Routes.RESET_PASSWORD) {
                    ResetPasswordScreen(
                        email = state.resetEmail,
                        onBack = { navController.popBackStack() },
                        onPasswordUpdated = {
                            navController.navigate(Routes.LOG_IN) {
                                popUpTo(Routes.WELCOME_AUTH_HUB) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // 8. nearby_parks_explore
                composable(Routes.EXPLORE) {
                    NearbyParksExploreScreen(
                        profile = state.profile,
                        allParks = state.parks,
                        filteredParks = state.filteredParks,
                        selectedFilter = state.selectedFilter,
                        isLiveGps = state.isLiveGps,
                        distanceForPark = { park -> viewModel.distanceToParkKm(park) },
                        onSelectFilter = { viewModel.setFilter(it) },
                        onOpenPark = { park ->
                            viewModel.selectPark(park.id)
                            if (park.isDiscovered) {
                                navController.navigate(Routes.PARK_DETAIL)
                            } else {
                                navController.navigate(Routes.UNDISCOVERED_PARK)
                            }
                        },
                        onRequestLocation = onRequestLocationPermission,
                        onOpenLevelProgression = { navController.navigate(Routes.LEVEL_PROGRESSION) }
                    )
                }

                // 9. undiscovered_park_locked
                composable(Routes.UNDISCOVERED_PARK) {
                    val park = state.selectedPark
                    UndiscoveredParkLockedScreen(
                        park = park,
                        distanceKm = viewModel.distanceToParkKm(park),
                        onBack = { navController.popBackStack() },
                        onStartRunToDiscover = {
                            viewModel.discoverPark(park.id)
                            navController.navigate(Routes.PARK_DISCOVERY) {
                                popUpTo(Routes.EXPLORE) { inclusive = false }
                            }
                        }
                    )
                }

                // 10. park_discovery_celebration
                composable(Routes.PARK_DISCOVERY) {
                    val park = state.parks.firstOrNull { it.id == state.lastDiscoveredParkId } ?: state.selectedPark
                    ParkDiscoveryCelebrationScreen(
                        park = park,
                        profile = state.profile,
                        onStartTrial = {
                            viewModel.startTrial(park.id)
                            navController.navigate(Routes.ACTIVE_RUN)
                        },
                        onOpenParkDetails = {
                            viewModel.selectPark(park.id)
                            navController.navigate(Routes.PARK_DETAIL)
                        },
                        onViewBadges = {
                            badgesInitialTab = 0
                            navController.navigate(Routes.BADGES)
                        }
                    )
                }

                // 11. park_detail_timed_trials
                composable(Routes.PARK_DETAIL) {
                    val park = state.selectedPark
                    ParkDetailTimedTrialsScreen(
                        park = park,
                        distanceKm = viewModel.distanceToParkKm(park),
                        onBack = { navController.popBackStack() },
                        onToggleBookmark = { viewModel.toggleBookmark(park.id) },
                        onStartTrial = { trialId ->
                            viewModel.startTrial(park.id, trialId)
                            navController.navigate(Routes.ACTIVE_RUN)
                        },
                        onViewFullStandings = {
                            viewModel.selectLeaderboardPark(park.id)
                            badgesInitialTab = 1
                            navController.navigate(Routes.BADGES)
                        }
                    )
                }

                // 12. active_run_trial_tracker
                composable(Routes.ACTIVE_RUN) {
                    val run = state.activeRun
                    if (run != null) {
                        ActiveRunTrialTrackerScreen(
                            activeRun = run,
                            onTogglePause = { viewModel.toggleRunPause() },
                            onFinishTrial = {
                                val summary = viewModel.finishActiveTrial(beatCourseRecordOverride = true)
                                if (summary != null) {
                                    navController.navigate(Routes.COURSE_RECORD_CELEBRATION) {
                                        popUpTo(Routes.ACTIVE_RUN) { inclusive = true }
                                    }
                                }
                            }
                        )
                    } else {
                        val fallbackPark = state.parks.firstOrNull { it.isDiscovered } ?: state.parks.first()
                        viewModel.startTrial(fallbackPark.id)
                    }
                }

                // 13. course_record_ownership_celebration
                composable(Routes.COURSE_RECORD_CELEBRATION) {
                    val result = state.lastTrialResult
                    if (result != null) {
                        CourseRecordOwnershipCelebrationScreen(
                            result = result,
                            profile = state.profile,
                            onViewLeaderboard = {
                                viewModel.selectLeaderboardPark(result.parkId)
                                badgesInitialTab = 1
                                navController.navigate(Routes.BADGES)
                            },
                            onBackToMap = {
                                navController.navigate(Routes.EXPLORE) {
                                    popUpTo(Routes.EXPLORE) { inclusive = true }
                                }
                            },
                            onOpenParkDetails = {
                                viewModel.selectPark(result.parkId)
                                navController.navigate(Routes.PARK_DETAIL)
                            }
                        )
                    }
                }

                // 14. badges_park_leaderboard
                composable(Routes.BADGES) {
                    BadgesParkLeaderboardScreen(
                        profile = state.profile,
                        badges = state.badges,
                        parks = state.parks,
                        selectedParkId = state.selectedLeaderboardParkId,
                        initialTab = badgesInitialTab,
                        onSelectLeaderboardPark = { viewModel.selectLeaderboardPark(it) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenLevelProgression = { navController.navigate(Routes.LEVEL_PROGRESSION) },
                        onOpenLockedPark = { parkId ->
                            viewModel.selectPark(parkId)
                            val park = state.parks.firstOrNull { it.id == parkId }
                            if (park != null && !park.isDiscovered) {
                                navController.navigate(Routes.UNDISCOVERED_PARK)
                            } else {
                                navController.navigate(Routes.PARK_DETAIL)
                            }
                        }
                    )
                }

                // 15. state_friends_leaderboard
                composable(Routes.RANKS) {
                    StateFriendsLeaderboardScreen(
                        profile = state.profile,
                        stateEntries = state.stateLeaderboard,
                        friendsEntries = state.friendsLeaderboard,
                        onOpenLevelProgression = { navController.navigate(Routes.LEVEL_PROGRESSION) }
                    )
                }

                // 16. profile_level_progression
                composable(Routes.LEVEL_PROGRESSION) {
                    ProfileLevelProgressionScreen(
                        profile = state.profile,
                        onBack = { navController.popBackStack() },
                        onPreviewMaxLevel = { navController.navigate(Routes.MAX_LEVEL_CELEBRATION) },
                        onExploreUnvisited = {
                            viewModel.setFilter(ParkFilter.NOT_VISITED)
                            navController.navigate(Routes.EXPLORE) {
                                popUpTo(Routes.EXPLORE) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // 17. max_level_state_legend_celebration
                composable(Routes.MAX_LEVEL_CELEBRATION) {
                    MaxLevelStateLegendCelebrationScreen(
                        profile = state.profile,
                        onViewStateLeaderboard = { navController.navigate(Routes.RANKS) },
                        onViewBadges = {
                            badgesInitialTab = 0
                            navController.navigate(Routes.BADGES)
                        },
                        onExploreMap = {
                            navController.navigate(Routes.EXPLORE) {
                                popUpTo(Routes.EXPLORE) { inclusive = true }
                            }
                        }
                    )
                }

                // 18. account_settings
                composable(Routes.SETTINGS) {
                    AccountSettingsScreen(
                        profile = state.profile,
                        socialConnections = state.socialConnections,
                        onBack = { navController.popBackStack() },
                        onViewLevel = { navController.navigate(Routes.LEVEL_PROGRESSION) },
                        onToggleSocial = { viewModel.toggleSocial(it) },
                        onLogOut = {
                            viewModel.logOut()
                            navController.navigate(Routes.WELCOME_AUTH_HUB) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onDeleteAccount = {
                            viewModel.deleteAccount()
                            navController.navigate(Routes.WELCOME_DISCOVER) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}
