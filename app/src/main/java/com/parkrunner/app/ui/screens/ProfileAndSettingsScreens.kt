package com.parkrunner.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.parkrunner.app.data.ParkDataRepository
import com.parkrunner.app.data.ParkMath
import com.parkrunner.app.data.RunnerProfile
import com.parkrunner.app.data.SocialConnection
import com.parkrunner.app.data.SocialPlatform
import com.parkrunner.app.ui.components.BrandHeaderBar
import com.parkrunner.app.ui.components.ParkRunnerProgressBar
import com.parkrunner.app.ui.components.PrimaryActionButton
import com.parkrunner.app.ui.components.RunnerAvatar
import com.parkrunner.app.ui.components.SecondaryActionButton
import com.parkrunner.app.ui.components.StateLegendCrownGraphic
import com.parkrunner.app.ui.components.StatusPill
import com.parkrunner.app.ui.components.SubpageTopBar
import com.parkrunner.app.ui.theme.AmberAccent
import com.parkrunner.app.ui.theme.AmberOnSecondaryContainer
import com.parkrunner.app.ui.theme.AmberSoftBg
import com.parkrunner.app.ui.theme.ErrorContainer
import com.parkrunner.app.ui.theme.ErrorRed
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
 * Screen 16: profile_level_progression
 */
@Composable
fun ProfileLevelProgressionScreen(
    profile: RunnerProfile,
    onBack: () -> Unit,
    onPreviewMaxLevel: () -> Unit,
    onExploreUnvisited: () -> Unit
) {
    val numFmt = NumberFormat.getNumberInstance(Locale.US)
    val tiers = ParkDataRepository.levelTiers(profile.state, profile.stateTotalParks)
    val xpToNext = (profile.nextLevelXp - profile.xp).coerceAtLeast(0)
    val parksToMax = (profile.stateTotalParks - profile.stateParksVisited).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        SubpageTopBar(
            title = "Level progression",
            subtitle = "${profile.fullName} · ${profile.state}",
            onBack = onBack,
            trailing = {
                Box(modifier = Modifier.padding(end = 12.dp)) {
                    StatusPill(
                        text = "${numFmt.format(profile.xp)} XP",
                        bgColor = LightSurfaceVariant,
                        contentColor = ForestPrimary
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
            // Hero Level Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = ForestPrimary
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ForestPrimaryContainer,
                            border = BorderStroke(1.5.dp, AmberSoftBg),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("L${profile.level}", style = MaterialTheme.typography.titleLarge, color = AmberSoftBg)
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                "Level ${profile.level} · ${profile.levelTitle}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                if (profile.isMaxLevel) "All ${profile.state} parks visited!" else "$xpToNext XP to Level ${profile.level + 1} · $parksToMax parks to Max Level",
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestOnPrimaryContainer
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Next level progress", style = MaterialTheme.typography.labelSmall, color = ForestOnPrimaryContainer)
                        Text("${numFmt.format(profile.xp)} / ${numFmt.format(profile.nextLevelXp)} XP", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    Spacer(Modifier.height(6.dp))
                    ParkRunnerProgressBar(
                        progress = profile.xpProgressFraction,
                        trackColor = ForestPrimaryContainer,
                        fillColor = AmberAccent
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${profile.state} parks visited", style = MaterialTheme.typography.labelSmall, color = ForestOnPrimaryContainer)
                        Text("${profile.stateParksVisited} / ${profile.stateTotalParks} · Max Lvl at ${profile.stateTotalParks}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    Spacer(Modifier.height(6.dp))
                    ParkRunnerProgressBar(
                        progress = profile.stateProgressFraction,
                        trackColor = ForestPrimaryContainer,
                        fillColor = SuccessGreen
                    )
                }
            }

            // How you earn XP
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("How you earn XP", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                Text("Every park counts", style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
            }
            XpSourceCard(Icons.Filled.Park, "Discover a new park", "First GPS visit & passport stamp", "+${ParkMath.XP_DISCOVER_PARK} XP")
            XpSourceCard(Icons.Filled.MilitaryTech, "Earn a park award badge", "Bronze, Silver, or Gold trial finish", "+${ParkMath.XP_EARN_BADGE} XP")
            XpSourceCard(Icons.Filled.EmojiEvents, "Claim park ownership (#1 CR)", "Set the fastest timed trial", "+${ParkMath.XP_COURSE_RECORD} XP")

            // Level tiers timeline
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Level tiers", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                Text("Lvl 1 – 50 MAX", style = MaterialTheme.typography.labelSmall, color = AmberOnSecondaryContainer)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = LightSurfaceLowest,
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
            ) {
                Column {
                    tiers.forEachIndexed { idx, tier ->
                        val isUnlocked = profile.xp >= tier.xpRequired && !tier.isMax
                        val isCurrent = tier.code == "L8" && !profile.isMaxLevel
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    when {
                                        isCurrent -> LightSurfaceVariant.copy(alpha = 0.75f)
                                        tier.isMax -> AmberSoftBg.copy(alpha = 0.3f)
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable(enabled = tier.isMax) { onPreviewMaxLevel() }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                tier.isMax -> AmberAccent
                                                isCurrent -> ForestPrimary
                                                isUnlocked -> SuccessSoftBg
                                                else -> LightSurfaceContainer
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        tier.code,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            tier.isMax || isCurrent -> Color.White
                                            isUnlocked -> SuccessGreen
                                            else -> LightOnSurfaceVariant
                                        }
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(tier.title, style = MaterialTheme.typography.titleSmall, color = LightOnSurface)
                                    Text(tier.description, style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                                }
                            }
                            when {
                                tier.isMax -> StatusPill("Preview", AmberSoftBg, AmberOnSecondaryContainer)
                                isCurrent -> StatusPill("Current", ForestPrimary, Color.White)
                                isUnlocked -> Icon(Icons.Filled.CheckCircle, "Unlocked", tint = SuccessGreen, modifier = Modifier.size(20.dp))
                                else -> Text(
                                    "${numFmt.format((tier.xpRequired - profile.xp).coerceAtLeast(0))} XP left",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightOnSurfaceVariant
                                )
                            }
                        }
                        if (idx < tiers.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = LightOutlineVariant.copy(alpha = 0.35f))
                        }
                    }
                }
            }

            PrimaryActionButton(
                text = "Explore unvisited parks",
                onClick = onExploreUnvisited,
                leadingIcon = Icons.Filled.Explore
            )
        }
    }
}

@Composable
private fun XpSourceCard(icon: ImageVector, title: String, subtitle: String, xpBadge: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = LightSurfaceLowest,
        border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LightSurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = ForestPrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = LightOnSurface)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                }
            }
            Text(xpBadge, style = MonoSmallStyle, color = SuccessGreen)
        }
    }
}

/**
 * Screen 17: max_level_state_legend_celebration
 */
@Composable
fun MaxLevelStateLegendCelebrationScreen(
    profile: RunnerProfile,
    onViewStateLeaderboard: () -> Unit,
    onViewBadges: () -> Unit,
    onExploreMap: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        BrandHeaderBar(
            title = "Max level reached",
            subtitle = "${profile.state} · ${profile.stateTotalParks} / ${profile.stateTotalParks} parks visited",
            badgeText = "Lvl 50 · Max",
            leadingIcon = Icons.Filled.WorkspacePremium,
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
            Spacer(Modifier.height(6.dp))
            StateLegendCrownGraphic()
            StatusPill(
                text = "Max Level · State Legend",
                bgColor = AmberSoftBg,
                contentColor = AmberOnSecondaryContainer,
                icon = Icons.Filled.AutoAwesome
            )
            Text(
                text = "${profile.state} State Legend",
                style = MaterialTheme.typography.headlineLarge,
                color = LightOnSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "You visited all ${profile.stateTotalParks} parks across ${profile.state} to reach Max Level and unlock the permanent State Legend badge!",
                style = MaterialTheme.typography.bodyMedium,
                color = LightOnSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Completion Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ForestPrimary
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${profile.state} Park Completion", style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text("${profile.stateTotalParks} / ${profile.stateTotalParks} (100%)", style = MaterialTheme.typography.labelMedium, color = AmberSoftBg)
                    }
                    Spacer(Modifier.height(10.dp))
                    ParkRunnerProgressBar(
                        progress = 1f,
                        trackColor = ForestPrimaryContainer,
                        fillColor = AmberAccent,
                        height = 10.dp
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTileCard("Parks", "${profile.stateTotalParks}", Modifier.weight(1f))
                StatTileCard("Level", "Max 50", Modifier.weight(1f))
                StatTileCard("Title", "Legend", Modifier.weight(1f))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = AmberSoftBg.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Filled.WorkspacePremium, null, tint = AmberOnSecondaryContainer)
                        Spacer(Modifier.height(6.dp))
                        Text("Gold Crest", style = MaterialTheme.typography.titleSmall, color = AmberOnSecondaryContainer)
                        Text("Permanent profile badge", style = MaterialTheme.typography.bodySmall, color = AmberOnSecondaryContainer)
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = LightSurfaceVariant,
                    border = BorderStroke(1.dp, ForestPrimary.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Filled.Leaderboard, null, tint = ForestPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text("Hall of Fame", style = MaterialTheme.typography.titleSmall, color = ForestPrimary)
                        Text("Max Lvl tag on rankings", style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                    }
                }
            }

            PrimaryActionButton(
                text = "View State Leaderboard",
                onClick = onViewStateLeaderboard,
                leadingIcon = Icons.Filled.Leaderboard
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryActionButton("View badges", onViewBadges, modifier = Modifier.weight(1f))
                SecondaryActionButton("Explore map", onExploreMap, modifier = Modifier.weight(1f))
            }
        }
    }
}

/**
 * Screen 18: account_settings
 */
@Composable
fun AccountSettingsScreen(
    profile: RunnerProfile,
    socialConnections: List<SocialConnection>,
    onBack: () -> Unit,
    onViewLevel: () -> Unit,
    onToggleSocial: (SocialPlatform) -> Unit,
    onLogOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val initials = profile.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        SubpageTopBar(
            title = "Settings",
            subtitle = "Account & friend connections",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Account summary card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = LightSurfaceLowest,
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        RunnerAvatar(initials = initials, size = 48.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(profile.fullName, style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                            Text(profile.email, style = MaterialTheme.typography.bodySmall, color = LightOnSurfaceVariant)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = LightSurfaceVariant,
                        modifier = Modifier.clickable { onViewLevel() }
                    ) {
                        Text(
                            "View level",
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Find friends section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Find friends", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                Text(
                    "Connect a social profile to find friends running nearby parks and compare state rankings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LightOnSurfaceVariant
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = LightSurfaceLowest,
                    border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
                ) {
                    Column {
                        socialConnections.forEachIndexed { idx, conn ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(if (conn.isConnected) SuccessSoftBg else LightSurfaceContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (conn.platform) {
                                                SocialPlatform.FACEBOOK -> Icons.Filled.Public
                                                SocialPlatform.TWITTER -> Icons.Filled.Share
                                                SocialPlatform.INSTAGRAM -> Icons.Filled.MilitaryTech
                                            },
                                            contentDescription = null,
                                            tint = if (conn.isConnected) SuccessGreen else LightOnSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(conn.platform.displayName, style = MaterialTheme.typography.titleSmall, color = LightOnSurface)
                                        Text(
                                            if (conn.isConnected) "Connected · ${conn.friendsCount} friends" else "Not connected",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (conn.isConnected) SuccessGreen else LightOnSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (conn.isConnected) SuccessSoftBg else ForestPrimary,
                                    modifier = Modifier.clickable { onToggleSocial(conn.platform) }
                                ) {
                                    Text(
                                        if (conn.isConnected) "Connected" else "Connect",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (conn.isConnected) SuccessGreen else Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (idx < socialConnections.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = LightOutlineVariant.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }

            // Session section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Session", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLogOut() },
                    shape = RoundedCornerShape(14.dp),
                    color = LightSurfaceLowest,
                    border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.Logout, null, tint = ForestPrimary)
                            Spacer(Modifier.width(12.dp))
                            Text("Log out", style = MaterialTheme.typography.titleSmall, color = LightOnSurface)
                        }
                        Icon(Icons.Filled.ChevronRight, null, tint = LightOnSurfaceVariant)
                    }
                }
            }

            // Danger Zone
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = ErrorContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Delete account", style = MaterialTheme.typography.titleSmall, color = ErrorRed)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Permanently removes your profile, park passport, earned badges, and course records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LightOnSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { showDeleteDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.DeleteForever, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Delete account", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Park Runner account?") },
            text = { Text("This will permanently erase your passport, badges, level progress, and course records.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAccount()
                    }
                ) {
                    Text("Delete", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = ForestPrimary)
                }
            }
        )
    }
}
