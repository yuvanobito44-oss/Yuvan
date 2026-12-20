package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MediaStorageHelper
import com.example.data.UserProfile
import com.example.data.VibeMediaPresets
import com.example.ui.components.VibeAvatar
import com.example.ui.components.VibeWordmark
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.VibeButtonGradient
import com.example.ui.theme.VibeCyan
import com.example.ui.theme.VibeError
import com.example.ui.theme.VibeViolet
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.launch

@Composable
fun OnboardingProfileScreen(
    initialProfile: UserProfile,
    isSubmitting: Boolean,
    onComplete: (displayName: String, username: String, bio: String, avatarPreset: String, avatarUrl: String?) -> Unit,
    onSkip: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var displayName by remember(initialProfile.displayName) { mutableStateOf(initialProfile.displayName) }
    var username by remember(initialProfile.username) { mutableStateOf(initialProfile.username) }
    var bio by remember(initialProfile.bio) { mutableStateOf(initialProfile.bio) }
    var avatarPreset by remember(initialProfile.avatarPreset) {
        mutableStateOf(initialProfile.avatarPreset.ifBlank { "magenta" })
    }
    var avatarUrl by remember(initialProfile.avatarUrl) { mutableStateOf(initialProfile.avatarUrl) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.persistPickedImage(context, uri)
                    .onSuccess { localPath ->
                        avatarUrl = localPath
                        onNotify("Profile photo selected")
                    }
                    .onFailure { onNotify("Couldn't read that photo.") }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VibeWordmark(fontSizeSp = 22f)
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("onboarding_skip_button"),
                ) {
                    Text("Skip", color = InkSecondary)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "Finish setting up your profile",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Choose how you appear on Stories, Reels, and the Home Feed.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .clickable {
                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    .testTag("onboarding_avatar_picker"),
                contentAlignment = Alignment.Center,
            ) {
                VibeAvatar(
                    name = displayName.ifBlank { "V" },
                    avatarUrl = avatarUrl,
                    avatarPreset = avatarPreset,
                    size = 96.dp,
                    showStoryRing = true,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Tap to choose a profile photo",
                style = MaterialTheme.typography.bodySmall,
                color = VibeCyan,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                VibeMediaPresets.avatarKeys.forEach { preset ->
                    val (c1, c2) = VibeMediaPresets.colorsForAvatar(preset)
                    val selected = avatarPreset == preset && avatarUrl.isBlank()
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(c1, c2)))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Color.White else BorderHairline,
                                shape = CircleShape,
                            )
                            .clickable {
                                avatarPreset = preset
                                avatarUrl = ""
                            },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            OutlinedTextField(
                value = displayName,
                onValueChange = { if (it.length <= 50) displayName = it },
                label = { Text("Display name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibeViolet,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_display_name"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = username,
                onValueChange = {
                    if (it.length <= 30) {
                        username = it.lowercase().replace(Regex("[^a-z0-9._]"), "")
                    }
                },
                label = { Text("Username") },
                prefix = { Text("@", color = InkMuted) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibeViolet,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_username"),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 220) bio = it },
                label = { Text("Bio") },
                placeholder = { Text("Tell people what you shoot or create…", color = InkMuted) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibeViolet,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_bio"),
            )

            if (validationError != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = VibeError,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(26.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(VibeButtonGradient)
                    .clickable(enabled = !isSubmitting) {
                        val cleanName = displayName.trim()
                        val cleanHandle = username.trim()
                        when {
                            cleanName.isBlank() -> validationError = "Please enter a display name."
                            cleanHandle.length < 2 -> validationError = "Username must be at least 2 characters."
                            else -> {
                                validationError = null
                                onComplete(
                                    cleanName,
                                    cleanHandle,
                                    bio.trim(),
                                    avatarPreset,
                                    avatarUrl.ifBlank { null },
                                )
                            }
                        }
                    }
                    .testTag("onboarding_enter_button"),
                contentAlignment = Alignment.Center,
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Text(
                        text = "Enter VIBE",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
