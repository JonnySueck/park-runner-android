package com.parkrunner.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.parkrunner.app.data.MedalType
import com.parkrunner.app.data.Park
import com.parkrunner.app.data.ParkFilter
import com.parkrunner.app.data.ParkMath
import com.parkrunner.app.data.RunnerProfile
import com.parkrunner.app.ui.components.BrandHeaderBar
import com.parkrunner.app.ui.components.FogLockedParkBanner
import com.parkrunner.app.ui.components.InteractiveParkMapCanvas
import com.parkrunner.app.ui.components.MedalPill
import com.parkrunner.app.ui.components.PrimaryActionButton
import com.parkrunner.app.ui.components.StatusPill
import com.parkrunner.app.ui.components.SubpageTopBar
import com.parkrunner.app.ui.theme.AmberAccent
import com.parkrunner.app.ui.theme.AmberOnSecondaryContainer
import com.parkrunner.app.ui.theme.AmberSoftBg
import com.parkrunner.app.ui.theme.ForestPrimary
import com.parkrunner.app.ui.theme.LightBackground
import com.parkrunner.app.ui.theme.LightOnSurface
import com.parkrunner.app.ui.theme.LightOnSurfaceVariant
import com.parkrunner.app.ui.theme.LightOutlineVariant
import com.parkrunner.app.ui.theme.LightSurfaceContainer
import com.parkrunner.app.ui.theme.LightSurfaceLowest
import com.parkrunner.app.ui.theme.LightSurfaceVariant
import com.parkrunner.app.ui.theme.MonoSmallStyle
import com.parkrunner.app.ui.theme.SuccessGreen
import com.parkrunner.app.ui.theme.SuccessSoftBg
import java.util.Locale

/**
 * Screen 8: nearby_parks_explore
 */
@Composable
fun NearbyParksExploreScreen(
    profile: RunnerProfile,
    allParks: List<Park>,
    filteredParks: List<Park>,
    selectedFilter: ParkFilter,
    isLiveGps: Boolean,
    distanceForPark: (Park) -> Double,
    onSelectFilter: (ParkFilter) -> Unit,
    onOpenPark: (Park) -> Unit,
    onRequestLocation: () -> Unit,
    onOpenLevelProgression: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        BrandHeaderBar(
            title = "Park Runner",
            subtitle = "${profile.district} · ${if (isLiveGps) "GPS active" else "Tap GPS to sync"}",
            badgeText = "${profile.districtParksVisited}/${profile.districtTotalParks} parks",
            onBadgeClick = onOpenLevelProgression
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                InteractiveParkMapCanvas(
                    parks = allParks,
                    onParkClick = onOpenPark,
                    onRecenterClick = onRequestLocation,
                    modifier = Modifier.height(220.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ParkFilter.entries.forEach { filter ->
                        val selected = filter == selectedFilter
                        val label = if (filter == ParkFilter.ALL) "All (${allParks.size})" else filter.label
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = LightSurfaceLowest,
                                labelColor = LightOnSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = LightOutlineVariant,
                                selectedBorderColor = ForestPrimary
                            )
                        )
                    }
                }
            }

            items(filteredParks, key = { it.id }) { park ->
                ParkExploreCard(
                    park = park,
                    distanceKm = distanceForPark(park),
                    onClick = { onOpenPark(park) }
                )
            }
        }
    }
}

@Composable
private fun ParkExploreCard(
    park: Park,
    distanceKm: Double,
    onClick: () -> Unit
) {
    val distLabel = String.format(Locale.US, "%.1f km", distanceKm)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = LightSurfaceLowest,
        border = BorderStroke(
            1.dp,
            if (!park.isDiscovered) Color(0xFFB5BEC4) else LightOutlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    !park.isDiscovered -> Color(0xFFE6EAEE)
                                    park.medal == MedalType.GOLD -> AmberSoftBg
                                    else -> SuccessSoftBg
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                !park.isDiscovered -> Icons.Filled.Lock
                                park.medal == MedalType.GOLD -> Icons.Filled.EmojiEvents
                                else -> Icons.Filled.Park
                            },
                            contentDescription = null,
                            tint = when {
                                !park.isDiscovered -> Color(0xFF5A656B)
                                park.medal == MedalType.GOLD -> AmberOnSecondaryContainer
                                else -> SuccessGreen
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (park.isDiscovered) park.name else "???",
                                style = MaterialTheme.typography.titleMedium,
                                color = LightOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (park.isVisited) {
                                Spacer(Modifier.width(5.dp))
                                Icon(Icons.Filled.Verified, "Visited", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            text = if (park.isDiscovered) "$distLabel · ${park.statusSummary}" else "$distLabel · Visit to reveal",
                            style = MaterialTheme.typography.bodySmall,
                            color = LightOnSurfaceVariant
                        )
                    }
                }
                when {
                    !park.isDiscovered -> StatusPill(
                        text = "New badge",
                        bgColor = AmberSoftBg,
                        contentColor = AmberOnSecondaryContainer,
                        icon = Icons.Filled.EmojiEvents
                    )
                    park.medal == MedalType.GOLD -> MedalPill("Gold #1", isGold = true)
                    park.medal == MedalType.SILVER -> MedalPill("Silver #2", isSilver = true)
                    park.medal == MedalType.BRONZE -> MedalPill("Bronze", isBronze = true)
                    else -> StatusPill(
                        text = "${park.trials.size} trial",
                        bgColor = LightSurfaceContainer,
                        contentColor = LightOnSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = LightOutlineVariant.copy(alpha = 0.4f))
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val trailInfo = if (park.isDiscovered) {
                    "${park.loopDistanceKm} km · ${park.trials.size} ${if (park.trials.size == 1) "trial" else "trials"}"
                } else {
                    "${park.loopDistanceKm} km · CR ${ParkMath.formatTime(park.trials.first().courseRecordSeconds).dropLast(2)}"
                }
                Text(
                    text = trailInfo,
                    style = MaterialTheme.typography.bodySmall,
                    color = LightOnSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Open park",
                        style = MaterialTheme.typography.labelLarge,
                        color = ForestPrimary
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = ForestPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/**
 * Screen 9: undiscovered_park_locked
 */
@Composable
fun UndiscoveredParkLockedScreen(
    park: Park,
    distanceKm: Double,
    onBack: () -> Unit,
    onStartRunToDiscover: () -> Unit
) {
    val distLabel = String.format(Locale.US, "%.1f km", distanceKm)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        SubpageTopBar(
            title = "???",
            subtitle = "Explore",
            onBack = onBack,
            trailing = {
                Box(modifier = Modifier.padding(end = 12.dp)) {
                    Icon(Icons.Filled.Lock, "Locked", tint = Color(0xFF5A656B))
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FogLockedParkBanner()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("???", style = MaterialTheme.typography.headlineLarge, color = LightOnSurface)
                    Text("$distLabel away · Visit to reveal", style = MaterialTheme.typography.bodyMedium, color = LightOnSurfaceVariant)
                }
                StatusPill(
                    text = "Undiscovered",
                    bgColor = Color(0xFFE6EAEE),
                    contentColor = Color(0xFF4A504F),
                    icon = Icons.Filled.Lock
                )
            }

            // Locked stats trio
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTileCard("Loop distance", "??? km", Modifier.weight(1f))
                StatTileCard("Elevation", "??? m", Modifier.weight(1f))
                StatTileCard("Timed trials", "Locked", Modifier.weight(1f))
            }

            // Callout card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = LightSurfaceVariant
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Explore, null, tint = ForestPrimary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Visit to reveal this park", style = MaterialTheme.typography.titleMedium, color = ForestPrimary)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Run within $distLabel to enter the park boundary, unlock its discovery badge, and reveal timed trials.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LightOnSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryActionButton(
                        text = "Start run to discover",
                        onClick = onStartRunToDiscover,
                        leadingIcon = Icons.Filled.DirectionsRun
                    )
                }
            }

            // Locked timed trials section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Timed trials", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                Text("Visit to reveal", style = MaterialTheme.typography.labelMedium, color = LightOnSurfaceVariant)
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = LightSurfaceLowest,
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Lock, null, tint = Color(0xFF5A656B))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("??? Timed Trial", style = MaterialTheme.typography.titleSmall, color = LightOnSurface)
                            Text("Course record & distance hidden", style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                        }
                    }
                    StatusPill("Locked", Color(0xFFE6EAEE), Color(0xFF4A504F))
                }
            }

            // Masked Leaderboard
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Park leaderboard", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                Text("Visit to reveal", style = MaterialTheme.typography.labelMedium, color = LightOnSurfaceVariant)
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = LightSurfaceLowest,
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Discover this park first to view the current owner, course records, and runner standings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LightOnSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    listOf("#1" to "??? (Owner)", "#2" to "???", "#3" to "???").forEach { (r, n) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$r  $n", style = MaterialTheme.typography.bodyMedium, color = LightOnSurfaceVariant)
                            Text("--:--.-", style = MonoSmallStyle, color = LightOutlineVariant)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 11: park_detail_timed_trials
 */
@Composable
fun ParkDetailTimedTrialsScreen(
    park: Park,
    distanceKm: Double,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onStartTrial: (trialId: String) -> Unit,
    onViewFullStandings: () -> Unit
) {
    val distLabel = String.format(Locale.US, "%.1f km away", distanceKm)
    val featuredTrial = park.trials.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        SubpageTopBar(
            title = park.name,
            subtitle = "Explore",
            onBack = onBack,
            trailing = {
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (park.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark park",
                        tint = if (park.isBookmarked) AmberAccent else ForestPrimary
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Park Header Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ForestPrimary
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(park.name, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "$distLabel · ${park.surface}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCCE7E4)
                            )
                        }
                        if (park.isVisited) {
                            StatusPill(
                                text = "Visited",
                                bgColor = SuccessSoftBg,
                                contentColor = SuccessGreen,
                                icon = Icons.Filled.Verified
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Owned by ${park.ownerName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberSoftBg
                    )
                }
            }

            // Metrics row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTileCard("Loop distance", "${park.loopDistanceKm} km", Modifier.weight(1f))
                StatTileCard("Elevation", "+${park.elevationGainM} m", Modifier.weight(1f))
                StatTileCard("Timed trials", "${park.trials.size} active", Modifier.weight(1f))
            }

            // Timed trials section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Timed trials", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                Text("Auto-starts at gate", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
            }

            park.trials.forEach { trial ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = LightSurfaceLowest,
                    border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(trial.name, style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                                Text(
                                    "Course record: ${ParkMath.formatTime(trial.courseRecordSeconds)} by ${trial.courseRecordHolder}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightOnSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(LightSurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Timer, null, tint = ForestPrimary, modifier = Modifier.size(20.dp))
                            }
                        }

                        if (trial.userBestSeconds != null) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = LightSurfaceContainer
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Your best", style = MaterialTheme.typography.labelSmall, color = LightOnSurfaceVariant)
                                        Text(ParkMath.formatTime(trial.userBestSeconds), style = MonoSmallStyle, color = ForestPrimary)
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = LightSurfaceContainer
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Current rank", style = MaterialTheme.typography.labelSmall, color = LightOnSurfaceVariant)
                                        Text("#${trial.userRank ?: "-"} of ${trial.totalRunners}", style = MonoSmallStyle, color = ForestPrimary)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            "${String.format(Locale.US, "%.2f", trial.distanceKm)} km · +${trial.elevationGainM} m",
                            style = MaterialTheme.typography.bodySmall,
                            color = LightOnSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        PrimaryActionButton(
                            text = "Start ${if (trial.distanceKm == 1.0) "1K" else "${trial.distanceKm}K"} trial",
                            onClick = { onStartTrial(trial.id) },
                            leadingIcon = Icons.Filled.DirectionsRun,
                            height = 46.dp
                        )
                    }
                }
            }

            // Leaders preview
            if (featuredTrial != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${featuredTrial.name} leaders", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                    Text(
                        "Full standings",
                        style = MaterialTheme.typography.labelLarge,
                        color = ForestPrimary,
                        modifier = Modifier.clickable { onViewFullStandings() }
                    )
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = LightSurfaceLowest,
                    border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        featuredTrial.leaderboard.take(3).forEachIndexed { idx, entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "#${entry.rank}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (entry.rank == 1) AmberAccent else ForestPrimary,
                                        modifier = Modifier.width(30.dp)
                                    )
                                    Text(entry.runnerName, style = MaterialTheme.typography.bodyMedium, color = LightOnSurface, fontWeight = FontWeight.SemiBold)
                                }
                                Text(ParkMath.formatTime(entry.timeSeconds), style = MonoSmallStyle, color = ForestPrimary)
                            }
                            if (idx < 2) {
                                HorizontalDivider(thickness = 1.dp, color = LightOutlineVariant.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatTileCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = LightSurfaceLowest,
        border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = LightOnSurfaceVariant, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = LightOnSurface, maxLines = 1)
        }
    }
}
