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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.parkrunner.app.data.BadgeItem
import com.parkrunner.app.data.BadgeKind
import com.parkrunner.app.data.Park
import com.parkrunner.app.data.ParkMath
import com.parkrunner.app.data.RunnerProfile
import com.parkrunner.app.data.StateLeaderboardEntry
import com.parkrunner.app.ui.components.BrandHeaderBar
import com.parkrunner.app.ui.components.ParkRunnerProgressBar
import com.parkrunner.app.ui.components.RunnerAvatar
import com.parkrunner.app.ui.components.SecondaryActionButton
import com.parkrunner.app.ui.components.SegmentedTwoTabBar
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
import com.parkrunner.app.ui.theme.SuccessGreen
import com.parkrunner.app.ui.theme.SuccessSoftBg
import java.text.NumberFormat
import java.util.Locale

/**
 * Screen 14: badges_park_leaderboard
 */
@Composable
fun BadgesParkLeaderboardScreen(
    profile: RunnerProfile,
    badges: List<BadgeItem>,
    parks: List<Park>,
    selectedParkId: String,
    initialTab: Int = 0,
    onSelectLeaderboardPark: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLevelProgression: () -> Unit,
    onOpenLockedPark: (String) -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val numFmt = NumberFormat.getNumberInstance(Locale.US)
    val initials = profile.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")

    val selectedPark = parks.firstOrNull { it.id == selectedParkId } ?: parks.first()
    val featuredTrial = selectedPark.trials.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        // Runner Summary Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ForestPrimary
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    RunnerAvatar(initials = initials, size = 46.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(profile.fullName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Spacer(Modifier.width(8.dp))
                            StatusPill(
                                text = "Lvl ${profile.level}",
                                bgColor = AmberAccent,
                                contentColor = Color.White
                            )
                        }
                        Text(
                            "${profile.levelTitle} · ${profile.district} · ${profile.courseRecordsOwned} CRs",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestOnPrimaryContainer
                        )
                    }
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Settings, "Settings", tint = Color.White)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Level Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLevelProgression() },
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ForestPrimary,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            if (profile.isMaxLevel) "MAX" else "L${profile.level}",
                                            style = MonoSmallStyle,
                                            color = AmberSoftBg
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "Level ${profile.level} · ${profile.levelTitle}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LightOnSurface
                                    )
                                    Text(
                                        "Parks & badges level you up",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LightOnSurfaceVariant
                                    )
                                }
                            }
                            Icon(Icons.Filled.ChevronRight, "Open level progression", tint = ForestPrimary)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${numFmt.format(profile.xp)} / ${numFmt.format(profile.nextLevelXp)} XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForestPrimary
                            )
                            Text(
                                "${profile.stateParksVisited} / ${profile.stateTotalParks} ${profile.state} parks",
                                style = MaterialTheme.typography.labelSmall,
                                color = LightOnSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        ParkRunnerProgressBar(progress = profile.xpProgressFraction, fillColor = ForestPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "All ${profile.stateTotalParks} = Max Lvl",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberOnSecondaryContainer
                        )
                    }
                }
            }

            // Quick Stats Row
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTileCard("Parks", "${profile.districtParksVisited} / ${profile.districtTotalParks}", Modifier.weight(1f))
                    StatTileCard("Badges", "${profile.badgesEarned} earned", Modifier.weight(1f))
                    StatTileCard("Trial wins", "${profile.courseRecordsOwned}", Modifier.weight(1f))
                }
            }

            // Segmented Tabs
            item {
                SegmentedTwoTabBar(
                    leftLabel = "Badges",
                    rightLabel = "Leaderboard",
                    selectedIndex = activeTab,
                    onSelect = { activeTab = it }
                )
            }

            if (activeTab == 0) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Park passport", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                        Text("Visit new parks to unlock", style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                    }
                }

                // 2-column grid of badges
                val rows = badges.chunked(2)
                items(rows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { badge ->
                            BadgePassportCard(
                                badge = badge,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (badge.isLocked && badge.parkId != null) {
                                        onOpenLockedPark(badge.parkId)
                                    }
                                }
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                // Park selector pills
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        parks.filter { it.id == "cedar_ridge" || it.id == "quarry_crest" }.forEach { park ->
                            val selected = park.id == selectedParkId
                            val label = if (park.isDiscovered) park.name.replace(" Park", "").replace(" Trail", "") else "??? (Locked)"
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLeaderboardPark(park.id) },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                leadingIcon = if (!park.isDiscovered) {
                                    { Icon(Icons.Filled.Lock, null, modifier = Modifier.size(14.dp)) }
                                } else null,
                                shape = RoundedCornerShape(999.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestPrimary,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                        }
                    }
                }

                if (selectedPark.isDiscovered && featuredTrial != null) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${selectedPark.name} · ${featuredTrial.name}",
                                style = MaterialTheme.typography.titleSmall,
                                color = LightOnSurface
                            )
                            Text("${featuredTrial.totalRunners} runners", style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = LightSurfaceLowest,
                            border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
                        ) {
                            Column {
                                featuredTrial.leaderboard.forEachIndexed { idx, entry ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (entry.isCurrentUser) LightSurfaceVariant.copy(alpha = 0.65f) else Color.Transparent)
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Text(
                                                "#${entry.rank}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (entry.rank == 1) AmberAccent else ForestPrimary,
                                                modifier = Modifier.width(32.dp)
                                            )
                                            Column {
                                                Text(
                                                    entry.runnerName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.SemiBold,
                                                    color = LightOnSurface
                                                )
                                                Text(
                                                    "${entry.paceDisplay} · ${entry.dateDisplay}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = LightOnSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            ParkMath.formatTime(entry.timeSeconds),
                                            style = MonoSmallStyle,
                                            color = ForestPrimary
                                        )
                                    }
                                    if (idx < featuredTrial.leaderboard.lastIndex) {
                                        HorizontalDivider(thickness = 1.dp, color = LightOutlineVariant.copy(alpha = 0.35f))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = LightSurfaceLowest,
                            border = BorderStroke(1.dp, Color(0xFFB5BEC4))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFE6EAEE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Lock, null, tint = Color(0xFF5A656B))
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("Visit to reveal leaderboard", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Run inside this undiscovered park to unlock its name, current owner, and timed-trial standings.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightOnSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(14.dp))
                                SecondaryActionButton(
                                    text = "View locked park",
                                    onClick = { onOpenLockedPark(selectedPark.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgePassportCard(
    badge: BadgeItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val (icon, bgTint, iconTint) = when (badge.kind) {
        BadgeKind.CROWN -> Triple(Icons.Filled.EmojiEvents, AmberSoftBg, AmberOnSecondaryContainer)
        BadgeKind.MILESTONE -> Triple(Icons.Filled.Explore, LightSurfaceVariant, ForestPrimary)
        BadgeKind.LOCKED -> Triple(Icons.Filled.Lock, Color(0xFFE6EAEE), Color(0xFF5A656B))
        BadgeKind.LEGEND -> Triple(Icons.Filled.MilitaryTech, AmberSoftBg, AmberOnSecondaryContainer)
        BadgeKind.DISCOVERY -> Triple(Icons.Filled.Park, SuccessSoftBg, SuccessGreen)
    }

    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = LightSurfaceLowest,
        border = BorderStroke(1.dp, if (badge.isLocked) Color(0xFFB5BEC4) else LightOutlineVariant.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
                }
                Text(badge.tag, style = MaterialTheme.typography.labelSmall, color = LightOnSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            Text(badge.title, style = MaterialTheme.typography.titleSmall, color = LightOnSurface, fontWeight = FontWeight.Bold)
            Text(badge.subtitle, style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
        }
    }
}

/**
 * Screen 15: state_friends_leaderboard
 */
@Composable
fun StateFriendsLeaderboardScreen(
    profile: RunnerProfile,
    stateEntries: List<StateLeaderboardEntry>,
    friendsEntries: List<StateLeaderboardEntry>,
    onOpenLevelProgression: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val numFmt = NumberFormat.getNumberInstance(Locale.US)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        BrandHeaderBar(
            title = "Leaderboard",
            subtitle = "${profile.state} · ${profile.stateTotalParks} parks statewide",
            badgeText = "#${profile.stateRank} State",
            leadingIcon = Icons.Filled.Leaderboard,
            onBadgeClick = onOpenLevelProgression
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTileCard("State rank", "#${profile.stateRank}", Modifier.weight(1f))
                    StatTileCard("Friends", "#${profile.friendsRank} of ${profile.friendsCount}", Modifier.weight(1f))
                    StatTileCard("Your parks", "${profile.stateParksVisited}/${profile.stateTotalParks}", Modifier.weight(1f))
                }
            }

            item {
                SegmentedTwoTabBar(
                    leftLabel = "Statewide",
                    rightLabel = "Friends (${profile.friendsCount})",
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }

            if (selectedTab == 0) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${profile.state} rankings", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                        Text("Ranked by parks & XP", style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                    }
                }
                items(stateEntries.take(3)) { entry ->
                    StateRankRowCard(entry, numFmt)
                }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = LightSurfaceContainer
                    ) {
                        Text(
                            text = "···  Ranks #4 – #41 · Top 3% in ${profile.state}",
                            style = MaterialTheme.typography.labelMedium,
                            color = LightOnSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
                items(stateEntries.drop(3)) { entry ->
                    StateRankRowCard(entry, numFmt)
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Friends in ${profile.state}", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                        Text("${profile.friendsCount} active friends", style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                    }
                }
                items(friendsEntries) { entry ->
                    StateRankRowCard(entry, numFmt)
                }
            }
        }
    }
}

@Composable
private fun StateRankRowCard(entry: StateLeaderboardEntry, numFmt: NumberFormat) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (entry.isCurrentUser) LightSurfaceVariant else LightSurfaceLowest,
        border = BorderStroke(
            width = if (entry.isCurrentUser) 1.5.dp else 1.dp,
            color = if (entry.isCurrentUser) ForestPrimary else LightOutlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(
                    "#${entry.rank}",
                    style = MaterialTheme.typography.titleMedium,
                    color = when (entry.rank) {
                        1 -> AmberAccent
                        2 -> Color(0xFF5A656B)
                        3 -> Color(0xFFB46522)
                        else -> ForestPrimary
                    },
                    modifier = Modifier.width(38.dp)
                )
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            entry.runnerName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = LightOnSurface
                        )
                        Spacer(Modifier.width(6.dp))
                        if (entry.isMaxLevel) {
                            StatusPill("Max Lvl", AmberSoftBg, AmberOnSecondaryContainer)
                        } else if (entry.isFriend && !entry.isCurrentUser) {
                            StatusPill("Friend", SuccessSoftBg, SuccessGreen)
                        }
                    }
                    Text(
                        "${entry.parksVisited} / ${entry.totalStateParks} parks · ${entry.courseRecords} CRs · ${entry.levelLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LightOnSurfaceVariant
                    )
                }
            }
            Text(
                "${numFmt.format(entry.xp)} XP",
                style = MonoSmallStyle,
                color = ForestPrimary
            )
        }
    }
}
