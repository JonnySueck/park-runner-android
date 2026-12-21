package com.parkrunner.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.parkrunner.app.ui.components.HexCrestBadge
import com.parkrunner.app.ui.components.PrimaryActionButton
import com.parkrunner.app.ui.components.SecondaryActionButton
import com.parkrunner.app.ui.components.StatusPill
import com.parkrunner.app.ui.components.WelcomeMapIllustration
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
import com.parkrunner.app.ui.theme.LightSurfaceLowest
import com.parkrunner.app.ui.theme.LightSurfaceVariant
import com.parkrunner.app.ui.theme.MonoTimerStyle
import com.parkrunner.app.ui.theme.SuccessGreen

@Composable
private fun OnboardingBrandTopBar() {
    Row(
        modifier = Modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(ForestPrimary),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Park, null, tint = ForestOnPrimaryContainer, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = "Park Runner",
            style = MaterialTheme.typography.titleMedium,
            color = ForestPrimary
        )
    }
}

@Composable
private fun StepIndicatorDots(currentStep: Int, totalSteps: Int = 3) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            val active = index == currentStep
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(if (active) 24.dp else 8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (active) ForestPrimary else LightOutlineVariant)
            )
        }
    }
}

/**
 * Screen 1: welcome_discover_parks
 */
@Composable
fun WelcomeDiscoverParksScreen(
    onNext: () -> Unit,
    onLogIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .navigationBarsPadding()
    ) {
        OnboardingBrandTopBar()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            WelcomeMapIllustration()
            Spacer(Modifier.height(28.dp))
            StepIndicatorDots(currentStep = 0)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Explore parks to reveal your map",
                style = MaterialTheme.typography.headlineLarge,
                color = LightOnSurface
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Every neighborhood park starts hidden. Run or walk there in person to unlock it, collect passport badges, and fill your state map.",
                style = MaterialTheme.typography.bodyLarge,
                color = LightOnSurfaceVariant
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryActionButton(
                text = "Next: Timed trials",
                onClick = onNext,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Already exploring? ", style = MaterialTheme.typography.bodyMedium, color = LightOnSurfaceVariant)
                Text(
                    text = "Log in",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestPrimary,
                    modifier = Modifier.clickable { onLogIn() }
                )
            }
        }
    }
}

/**
 * Screen 2: welcome_timed_trials
 */
@Composable
fun WelcomeTimedTrialsScreen(
    onNext: () -> Unit,
    onLogIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .navigationBarsPadding()
    ) {
        OnboardingBrandTopBar()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Timed Trial Hero Preview Card matching Stitch design
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = ForestPrimary
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "Meadow Park · 1K Sprint",
                            bgColor = ForestPrimaryContainer,
                            contentColor = Color.White,
                            icon = Icons.Filled.Timer
                        )
                        Surface(
                            shape = CircleShape,
                            color = AmberSoftBg,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.EmojiEvents, null, tint = AmberOnSecondaryContainer, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = "03:34.2",
                        style = MonoTimerStyle,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Park owned by #1 record holder",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForestOnPrimaryContainer
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrialMedalChip("Gold #1", AmberSoftBg, AmberOnSecondaryContainer, Modifier.weight(1f))
                        TrialMedalChip("Silver #2", Color(0xFFE6E9E7), LightOnSurface, Modifier.weight(1f))
                        TrialMedalChip("Bronze #3", Color(0xFFF5D3B3), Color(0xFF5E2E18), Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            StepIndicatorDots(currentStep = 1)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Race timed trials & own parks",
                style = MaterialTheme.typography.headlineLarge,
                color = LightOnSurface
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Start a timed trial inside any unlocked park to earn Gold, Silver, or Bronze medals—and claim park ownership with the fastest time.",
                style = MaterialTheme.typography.bodyLarge,
                color = LightOnSurfaceVariant
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryActionButton(
                text = "Next: Level up",
                onClick = onNext,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Already exploring? ", style = MaterialTheme.typography.bodyMedium, color = LightOnSurfaceVariant)
                Text(
                    text = "Log in",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestPrimary,
                    modifier = Modifier.clickable { onLogIn() }
                )
            }
        }
    }
}

@Composable
private fun TrialMedalChip(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

/**
 * Screen 3: welcome_sign_up_or_log_in
 */
@Composable
fun WelcomeAuthHubScreen(
    onCreateAccount: () -> Unit,
    onLogIn: () -> Unit,
    onQuickContinue: (String) -> Unit
) {
    var showInlineForm by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .navigationBarsPadding()
    ) {
        OnboardingBrandTopBar()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Progression Flow Hero Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = LightSurfaceLowest,
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HexCrestBadge(SuccessGreen, Color.White, Icons.Filled.Park, size = 62.dp)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = LightOutlineVariant)
                        HexCrestBadge(ForestPrimary, ForestOnPrimaryContainer, Icons.Filled.Timer, size = 62.dp)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = LightOutlineVariant)
                        HexCrestBadge(AmberAccent, AmberSoftBg, Icons.Filled.WorkspacePremium, size = 70.dp)
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Visit all state parks",
                        style = MaterialTheme.typography.titleMedium,
                        color = LightOnSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = LightSurfaceVariant
                    ) {
                        Text(
                            text = "120 / 120 = State Legend",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            StepIndicatorDots(currentStep = 2)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Level up & climb state ranks",
                style = MaterialTheme.typography.headlineLarge,
                color = LightOnSurface
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Compare progress with friends across your state. Sign up or log in to start tracking your parks.",
                style = MaterialTheme.typography.bodyLarge,
                color = LightOnSurfaceVariant
            )

            AnimatedVisibility(visible = showInlineForm) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = LightSurfaceLowest,
                    border = BorderStroke(1.dp, LightOutlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Create your account", style = MaterialTheme.typography.titleMedium, color = LightOnSurface)
                            IconButton(onClick = { showInlineForm = false }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Filled.Close, "Close", tint = LightOnSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ForestPrimary,
                                focusedLabelColor = ForestPrimary
                            )
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ForestPrimary,
                                focusedLabelColor = ForestPrimary
                            )
                        )
                        Spacer(Modifier.height(12.dp))
                        PrimaryActionButton(
                            text = "Continue to Park Runner",
                            onClick = { onQuickContinue(email) }
                        )
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PrimaryActionButton(
                text = "Create account",
                onClick = onCreateAccount
            )
            SecondaryActionButton(
                text = "Log in",
                onClick = onLogIn
            )
            Text(
                text = if (showInlineForm) "Hide quick start" else "Quick demo sign-in",
                style = MaterialTheme.typography.labelMedium,
                color = ForestPrimary,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (showInlineForm) showInlineForm = false else showInlineForm = true
                    }
                    .padding(vertical = 4.dp)
            )
        }
    }
}
