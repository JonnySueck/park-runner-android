package com.parkrunner.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.parkrunner.app.data.ActiveRunState
import com.parkrunner.app.data.Park
import com.parkrunner.app.data.ParkMath
import com.parkrunner.app.data.RunnerProfile
import com.parkrunner.app.data.TrialResultSummary
import com.parkrunner.app.ui.components.ActiveRunRouteProgress
import com.parkrunner.app.ui.components.BrandHeaderBar
import com.parkrunner.app.ui.components.HexCrestBadge
import com.parkrunner.app.ui.components.ParkRunnerProgressBar
import com.parkrunner.app.ui.components.PrimaryActionButton
import com.parkrunner.app.ui.components.SecondaryActionButton
import com.parkrunner.app.ui.components.StatusPill
import com.parkrunner.app.ui.theme.AmberAccent
import com.parkrunner.app.ui.theme.AmberOnSecondaryContainer
import com.parkrunner.app.ui.theme.AmberSoftBg
import com.parkrunner.app.ui.theme.ForestOnPrimaryContainer
import com.parkrunner.app.ui.theme.ForestPrimary
import com.parkrunner.app.ui.theme.ForestPrimaryContainer
import com.parkrunner.app.ui.theme.LightBackground
import com.parkrunner.app.ui.theme.LightOnSurface
import com.parkrunner.app.ui.theme.LightOnSurfaceVariant
import com.parkrunner.app.ui.theme.LightOutlineVariant
import com.parkrunner.app.ui.theme.LightSurfaceContainer
import com.parkrunner.app.ui.theme.LightSurfaceLowest
import com.parkrunner.app.ui.theme.LightSurfaceVariant
import com.parkrunner.app.ui.theme.MonoSmallStyle
import com.parkrunner.app.ui.theme.MonoStatStyle
import com.parkrunner.app.ui.theme.MonoTimerStyle
import com.parkrunner.app.ui.theme.SuccessGreen
import com.parkrunner.app.ui.theme.SuccessSoftBg
import java.util.Locale

/**
 * Screen 10: park_discovery_celebration
 */
@Composable
fun ParkDiscoveryCelebrationScreen(
    park: Park,
    profile: RunnerProfile,
    onStartTrial: () -> Unit,
    onOpenParkDetails: () -> Unit,
    onViewBadges: () -> Unit
) {
    val firstTrial = park.trials.firstOrNull()
    val crLabel = firstTrial?.let { ParkMath.formatTime(it.courseRecordSeconds) } ?: "03:41.0"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        BrandHeaderBar(
            title = "New park unlocked",
            subtitle = "GPS boundary entered · ${String.format(Locale.US, "%.1f km", park.baseDistanceKm)}",
            badgeText = "${profile.districtParksVisited}/${profile.districtTotalParks} parks",
            leadingIcon = Icons.Filled.Celebration,
            accentBadge = true
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            HexCrestBadge(
                primaryColor = ForestPrimary,
                secondaryColor = AmberAccent,
                icon = Icons.Filled.Park,
                size = 118.dp
            )
            StatusPill(
                text = "Park Discovered · +${ParkMath.XP_DISCOVER_PARK} XP",
                bgColor = SuccessSoftBg,
                contentColor = SuccessGreen,
                icon = Icons.Filled.AutoAwesome
            )
            Text(
                text = park.name,
                style = MaterialTheme.typography.headlineLarge,
                color = LightOnSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "You discovered a new park and earned the ${park.name.replace(" Trail", "")} Explorer badge for your first visit!",
                style = MaterialTheme.typography.bodyMedium,
                color = LightOnSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // District Passport progress
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = LightSurfaceLowest,
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${profile.district} Passport", style = MaterialTheme.typography.titleSmall, color = LightOnSurface)
                        Text(
                            "${profile.districtParksVisited} / ${profile.districtTotalParks} unlocked",
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestPrimary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    ParkRunnerProgressBar(
                        progress = profile.districtParksVisited.toFloat() / profile.districtTotalParks.coerceAtLeast(1),
                        fillColor = SuccessGreen,
                        height = 10.dp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = LightSurfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.MilitaryTech, null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("+1 Badge", style = MaterialTheme.typography.labelMedium, color = LightOnSurface)
                                    Text("First visit · Today", style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = AmberSoftBg.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.EmojiEvents, null, tint = AmberOnSecondaryContainer, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(park.ownerName, style = MaterialTheme.typography.labelMedium, color = AmberOnSecondaryContainer)
                                    Text("CR ${crLabel.dropLast(2)}", style = MaterialTheme.typography.bodySmall, color = AmberOnSecondaryContainer)
                                }
                            }
                        }
                    }
                }
            }

            // Challenge CR card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ForestPrimary
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Challenge the course record?", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Icon(Icons.Filled.Bolt, null, tint = AmberSoftBg)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Beat $crLabel on ${firstTrial?.name ?: "1K Climb"} to claim the park crown from ${park.ownerName}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForestOnPrimaryContainer
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryActionButton(
                        text = "Start 1K timed trial",
                        onClick = onStartTrial,
                        leadingIcon = Icons.Filled.DirectionsRun,
                        containerColor = AmberAccent,
                        contentColor = Color.White
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryActionButton(
                    text = "Park details",
                    onClick = onOpenParkDetails,
                    modifier = Modifier.weight(1f)
                )
                SecondaryActionButton(
                    text = "View badges",
                    onClick = onViewBadges,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Screen 12: active_run_trial_tracker
 */
@Composable
fun ActiveRunTrialTrackerScreen(
    activeRun: ActiveRunState,
    onTogglePause: () -> Unit,
    onFinishTrial: () -> Unit
) {
    val distanceLeft = (activeRun.targetDistanceKm - activeRun.distanceCoveredKm).coerceAtLeast(0.0)
    val percentComplete = (activeRun.progressFraction * 100).toInt().coerceIn(0, 100)
    val deltaText = activeRun.deltaVsPrSeconds?.let {
        "${ParkMath.formatDelta(it)} ${if (it <= 0) "ahead of" else "behind"} your PR (${ParkMath.formatTime(activeRun.userPrSeconds ?: 0.0).dropLast(2)})"
    } ?: "-0:04.2 ahead of target pace"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        BrandHeaderBar(
            title = "Active trial",
            subtitle = "${activeRun.parkName} · GPS locked",
            badgeText = if (activeRun.isRunning) "LIVE" else "PAUSED",
            leadingIcon = Icons.Filled.Timer,
            accentBadge = activeRun.isRunning
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Big Timer Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = ForestPrimary
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StatusPill(
                        text = activeRun.trialName,
                        bgColor = ForestPrimaryContainer,
                        contentColor = Color.White,
                        icon = Icons.Filled.Bolt
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Elapsed trial time",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestOnPrimaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = ParkMath.formatTime(activeRun.elapsedSeconds),
                        style = MonoTimerStyle,
                        color = Color.White
                    )
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SuccessSoftBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.TrendingUp, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = deltaText,
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen
                            )
                        }
                    }
                }
            }

            // Metric Trio
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox(
                    label = "Distance",
                    value = String.format(Locale.US, "%.2f km", activeRun.distanceCoveredKm),
                    sub = "of ${String.format(Locale.US, "%.2f", activeRun.targetDistanceKm)} km",
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Current pace",
                    value = ParkMath.formatPace(activeRun.currentPaceSecondsPerKm),
                    sub = "min / km",
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "CR target",
                    value = ParkMath.formatPace(activeRun.courseRecordSeconds / activeRun.targetDistanceKm),
                    sub = activeRun.courseRecordHolder,
                    modifier = Modifier.weight(1f)
                )
            }

            // Progress route strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = LightSurfaceLowest,
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${String.format(Locale.US, "%.2f", distanceLeft)} km to finish gate",
                            style = MaterialTheme.typography.titleSmall,
                            color = LightOnSurface
                        )
                        Text(
                            "$percentComplete% complete",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestPrimary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    ActiveRunRouteProgress(progressFraction = activeRun.progressFraction)
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryActionButton(
                    text = if (activeRun.isRunning) "Pause run" else "Resume run",
                    onClick = onTogglePause,
                    leadingIcon = if (activeRun.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    modifier = Modifier.weight(1f),
                    height = 54.dp
                )
                PrimaryActionButton(
                    text = "Finish trial",
                    onClick = onFinishTrial,
                    leadingIcon = Icons.Filled.Flag,
                    containerColor = AmberAccent,
                    modifier = Modifier.weight(1f),
                    height = 54.dp
                )
            }
        }
    }
}

@Composable
private fun MetricBox(label: String, value: String, sub: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = LightSurfaceLowest,
        border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = LightOnSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MonoStatStyle, color = ForestPrimary, maxLines = 1)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant, maxLines = 1)
        }
    }
}

/**
 * Screen 13: course_record_ownership_celebration
 */
@Composable
fun CourseRecordOwnershipCelebrationScreen(
    result: TrialResultSummary,
    profile: RunnerProfile,
    onViewLeaderboard: () -> Unit,
    onBackToMap: () -> Unit,
    onOpenParkDetails: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        BrandHeaderBar(
            title = "Trial complete",
            subtitle = "${result.parkName} · ${result.trialName}",
            badgeText = if (result.isNewCourseRecord) "New #1 CR" else result.medal.label,
            leadingIcon = Icons.Filled.EmojiEvents,
            accentBadge = true
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HexCrestBadge(
                primaryColor = AmberAccent,
                secondaryColor = AmberSoftBg,
                icon = Icons.Filled.WorkspacePremium,
                size = 112.dp
            )
            StatusPill(
                text = if (result.isNewCourseRecord) "New Park Owner · +${result.xpGained} XP" else "Medal Earned · +${result.xpGained} XP",
                bgColor = AmberSoftBg,
                contentColor = AmberOnSecondaryContainer,
                icon = Icons.Filled.EmojiEvents
            )
            Text(
                text = ParkMath.formatTime(result.elapsedSeconds),
                style = MonoTimerStyle,
                color = ForestPrimary
            )
            Text(
                text = if (result.isNewCourseRecord) "You claimed ${result.parkName}!" else "Great run on ${result.parkName}!",
                style = MaterialTheme.typography.headlineMedium,
                color = LightOnSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (result.isNewCourseRecord) {
                    "Beat the previous course record by ${String.format(Locale.US, "%.1f", kotlin.math.abs(result.deltaVsCrSeconds))} seconds to earn the Gold #1 medal and take over park ownership."
                } else {
                    "Strong effort! Run faster than ${ParkMath.formatTime(result.previousRecordSeconds)} next time to claim park ownership."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = LightOnSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Ownership transfer banner
            if (result.isNewCourseRecord) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = LightSurfaceLowest,
                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Previous owner", style = MaterialTheme.typography.labelSmall, color = LightOnSurfaceVariant)
                            Text(
                                "${result.previousOwner} · ${ParkMath.formatTime(result.previousRecordSeconds)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LightOnSurface
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = AmberAccent)
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text("New owner", style = MaterialTheme.typography.labelSmall, color = AmberOnSecondaryContainer)
                            Text(
                                profile.fullName,
                                style = MaterialTheme.typography.titleSmall,
                                color = ForestPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Stats trio
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox("Avg pace", ParkMath.formatPace(result.avgPaceSecondsPerKm), "min / km", Modifier.weight(1f))
                MetricBox("Delta", ParkMath.formatDelta(result.deltaVsCrSeconds), "vs CR", Modifier.weight(1f))
                MetricBox("Medal", result.medal.label, "of ${result.totalRunners}", Modifier.weight(1f))
            }

            // Level up card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ForestPrimary
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ForestPrimaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "L${profile.level}",
                                    style = MonoSmallStyle,
                                    color = AmberSoftBg
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                if (result.leveledUpTo != null) "Level Up! · ${profile.levelTitle}" else "Level ${profile.level} · ${profile.levelTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                "${profile.stateParksVisited} / ${profile.stateTotalParks} state parks to Max Level",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestOnPrimaryContainer
                            )
                        }
                    }
                    StatusPill(
                        text = "+${result.xpGained} XP",
                        bgColor = AmberAccent,
                        contentColor = Color.White
                    )
                }
            }

            PrimaryActionButton(
                text = "View updated leaderboard",
                onClick = onViewLeaderboard,
                leadingIcon = Icons.Filled.Leaderboard
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryActionButton(text = "Back to map", onClick = onBackToMap, modifier = Modifier.weight(1f))
                SecondaryActionButton(text = "Park details", onClick = onOpenParkDetails, modifier = Modifier.weight(1f))
            }
        }
    }
}
