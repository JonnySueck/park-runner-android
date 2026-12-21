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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.parkrunner.app.data.ParkDataRepository
import com.parkrunner.app.ui.components.PrimaryActionButton
import com.parkrunner.app.ui.components.SecondaryActionButton
import com.parkrunner.app.ui.components.SubpageTopBar
import com.parkrunner.app.ui.theme.ErrorRed
import com.parkrunner.app.ui.theme.ForestPrimary
import com.parkrunner.app.ui.theme.LightBackground
import com.parkrunner.app.ui.theme.LightOnSurface
import com.parkrunner.app.ui.theme.LightOnSurfaceVariant
import com.parkrunner.app.ui.theme.LightOutlineVariant
import com.parkrunner.app.ui.theme.LightSurfaceLowest
import com.parkrunner.app.ui.theme.SuccessGreen
import com.parkrunner.app.ui.theme.SuccessSoftBg

/**
 * Screen 4: sign_up
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    onCreateAccount: (username: String, email: String, state: String) -> Unit,
    onGoToLogIn: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf("Oregon") }
    var stateExpanded by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var showMismatch by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .navigationBarsPadding()
    ) {
        SubpageTopBar(title = "Park Runner", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "Create your account",
                style = MaterialTheme.typography.headlineLarge,
                color = LightOnSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Choose your runner handle and home state to track parks and state rankings.",
                style = MaterialTheme.typography.bodyMedium,
                color = LightOnSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestPrimary,
                focusedLabelColor = ForestPrimary,
                unfocusedContainerColor = LightSurfaceLowest,
                focusedContainerColor = LightSurfaceLowest
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                placeholder = { Text("MayaChen") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                placeholder = { Text("maya.chen@parkrunner.app") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors
            )
            Spacer(Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = stateExpanded,
                onExpandedChange = { stateExpanded = !stateExpanded }
            ) {
                OutlinedTextField(
                    value = selectedState,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("State") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors
                )
                ExposedDropdownMenu(
                    expanded = stateExpanded,
                    onDismissRequest = { stateExpanded = false }
                ) {
                    ParkDataRepository.usStates.forEach { stateName ->
                        DropdownMenuItem(
                            text = { Text("$stateName (${ParkDataRepository.stateParkCount(stateName)} parks)") },
                            onClick = {
                                selectedState = stateName
                                stateExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    showMismatch = false
                },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Toggle password")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    showMismatch = false
                },
                label = { Text("Confirm password") },
                singleLine = true,
                isError = showMismatch,
                visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showConfirm = !showConfirm }) {
                        Icon(if (showConfirm) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Toggle password")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors
            )
            if (showMismatch) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Passwords do not match.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRed
                )
            }

            Spacer(Modifier.height(24.dp))
            PrimaryActionButton(
                text = "Create account",
                onClick = {
                    if (password.isNotEmpty() && confirmPassword.isNotEmpty() && password != confirmPassword) {
                        showMismatch = true
                    } else {
                        onCreateAccount(username, email, selectedState)
                    }
                }
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Already have an account? ", style = MaterialTheme.typography.bodyMedium, color = LightOnSurfaceVariant)
                Text(
                    text = "Log in",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestPrimary,
                    modifier = Modifier.clickable { onGoToLogIn() }
                )
            }
        }
    }
}

/**
 * Screen 5: log_in
 */
@Composable
fun LogInScreen(
    stateName: String,
    onBack: () -> Unit,
    onLogIn: (String) -> Unit,
    onForgotPassword: () -> Unit,
    onGoToSignUp: () -> Unit
) {
    var emailOrUser by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .navigationBarsPadding()
    ) {
        SubpageTopBar(title = "Park Runner", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text("Welcome back", style = MaterialTheme.typography.headlineLarge, color = LightOnSurface)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Log in to pick up your park passport, badges, and $stateName leaderboard standing.",
                style = MaterialTheme.typography.bodyMedium,
                color = LightOnSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestPrimary,
                focusedLabelColor = ForestPrimary,
                unfocusedContainerColor = LightSurfaceLowest,
                focusedContainerColor = LightSurfaceLowest
            )

            OutlinedTextField(
                value = emailOrUser,
                onValueChange = { emailOrUser = it },
                label = { Text("Email or username") },
                placeholder = { Text("maya.chen@parkrunner.app") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Toggle password")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Forgot password?",
                style = MaterialTheme.typography.labelLarge,
                color = ForestPrimary,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { onForgotPassword() }
                    .padding(vertical = 4.dp)
            )
            Spacer(Modifier.height(22.dp))
            PrimaryActionButton(
                text = "Log in",
                onClick = { onLogIn(emailOrUser) }
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Don't have an account? ", style = MaterialTheme.typography.bodyMedium, color = LightOnSurfaceVariant)
                Text(
                    text = "Sign up",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestPrimary,
                    modifier = Modifier.clickable { onGoToSignUp() }
                )
            }
        }
    }
}

/**
 * Screen 6: forgot_password
 */
@Composable
fun ForgotPasswordScreen(
    initialEmail: String,
    onBack: () -> Unit,
    onSendLink: (String) -> Unit,
    onOpenResetLink: () -> Unit,
    onReturnToLogIn: () -> Unit
) {
    var email by remember { mutableStateOf(initialEmail) }
    var sent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .navigationBarsPadding()
    ) {
        SubpageTopBar(title = "Park Runner", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            if (!sent) {
                Text("Reset your password", style = MaterialTheme.typography.headlineLarge, color = LightOnSurface)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Enter the email tied to your Park Runner account and we will send a reset link.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LightOnSurfaceVariant
                )
                Spacer(Modifier.height(22.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestPrimary,
                        focusedLabelColor = ForestPrimary,
                        unfocusedContainerColor = LightSurfaceLowest,
                        focusedContainerColor = LightSurfaceLowest
                    )
                )
                Spacer(Modifier.height(20.dp))
                PrimaryActionButton(
                    text = "Send reset link",
                    onClick = {
                        onSendLink(email)
                        sent = true
                    }
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = LightSurfaceLowest,
                    border = BorderStroke(1.dp, LightOutlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(SuccessSoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.MarkEmailRead, null, tint = SuccessGreen, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Check your inbox", style = MaterialTheme.typography.headlineMedium, color = LightOnSurface)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "We sent a password reset link to ${email.ifBlank { initialEmail }}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightOnSurfaceVariant
                        )
                        Spacer(Modifier.height(20.dp))
                        PrimaryActionButton(
                            text = "Open reset link",
                            onClick = onOpenResetLink
                        )
                        Spacer(Modifier.height(10.dp))
                        SecondaryActionButton(
                            text = "Return to log in",
                            onClick = onReturnToLogIn
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Use a different email",
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestPrimary,
                            modifier = Modifier.clickable { sent = false }
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Remembered your password? ", style = MaterialTheme.typography.bodyMedium, color = LightOnSurfaceVariant)
                Text(
                    text = "Log in",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestPrimary,
                    modifier = Modifier.clickable { onReturnToLogIn() }
                )
            }
        }
    }
}

/**
 * Screen 7: reset_password
 */
@Composable
fun ResetPasswordScreen(
    email: String,
    onBack: () -> Unit,
    onPasswordUpdated: () -> Unit
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var updated by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .navigationBarsPadding()
    ) {
        SubpageTopBar(title = "Park Runner", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            if (!updated) {
                Text("Set a new password", style = MaterialTheme.typography.headlineLarge, color = LightOnSurface)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Choose a strong password for $email to get back on the trails.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LightOnSurfaceVariant
                )
                Spacer(Modifier.height(22.dp))
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestPrimary,
                    focusedLabelColor = ForestPrimary,
                    unfocusedContainerColor = LightSurfaceLowest,
                    focusedContainerColor = LightSurfaceLowest
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorMsg = null
                    },
                    label = { Text("New password") },
                    supportingText = { Text("Use at least 8 characters.") },
                    singleLine = true,
                    visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showNew = !showNew }) {
                            Icon(if (showNew) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Toggle password")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMsg = null
                    },
                    label = { Text("Confirm new password") },
                    singleLine = true,
                    isError = errorMsg != null,
                    visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showConfirm = !showConfirm }) {
                            Icon(if (showConfirm) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Toggle password")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors
                )
                if (errorMsg != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                }
                Spacer(Modifier.height(20.dp))
                PrimaryActionButton(
                    text = "Update password",
                    onClick = {
                        when {
                            newPassword.length < 8 -> errorMsg = "Use at least 8 characters."
                            newPassword != confirmPassword -> errorMsg = "Passwords do not match. Please re-enter them."
                            else -> updated = true
                        }
                    }
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = LightSurfaceLowest,
                    border = BorderStroke(1.dp, LightOutlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(SuccessSoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(32.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Password updated", style = MaterialTheme.typography.headlineMedium, color = LightOnSurface)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Your Park Runner password has been changed. You can now log in with your new credentials.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightOnSurfaceVariant
                        )
                        Spacer(Modifier.height(20.dp))
                        PrimaryActionButton(
                            text = "Log in now",
                            onClick = onPasswordUpdated
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Back to ", style = MaterialTheme.typography.bodyMedium, color = LightOnSurfaceVariant)
                Text(
                    text = "Log in",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onPasswordUpdated() }
                )
            }
        }
    }
}
