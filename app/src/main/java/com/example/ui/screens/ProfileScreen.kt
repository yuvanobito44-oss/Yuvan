package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MediaKind
import com.example.data.MediaStorageHelper
import com.example.data.UserProfile
import com.example.data.VibeMediaPresets
import com.example.data.VibePost
import com.example.data.formatCount
import com.example.ui.components.EmptyVibeState
import com.example.ui.components.FollowPillButton
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.VibeAvatar
import com.example.ui.components.VibeMediaImage
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.VibeButtonGradient
import com.example.ui.theme.VibeCyan
import com.example.ui.theme.VibeMagenta
import com.example.ui.theme.VibeViolet
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.launch

private enum class ProfileTab(val icon: ImageVector, val label: String) {
    POSTS(Icons.Filled.GridOn, "Posts"),
    REELS(Icons.Filled.PlayCircleOutline, "Reels"),
    SAVED(Icons.Filled.Bookmark, "Saved"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    isOwnProfile: Boolean,
    isFollowing: Boolean,
    userPosts: List<VibePost>,
    savedPosts: List<VibePost>,
    isSubmitting: Boolean,
    onBack: (() -> Unit)? = null,
    onToggleFollow: () -> Unit,
    onMessageUser: () -> Unit,
    onOpenPost: (VibePost) -> Unit,
    onSaveProfile: (displayName: String, username: String, bio: String, avatarPreset: String, avatarUrl: String?, onDone: () -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    var selectedTab by remember { mutableStateOf(ProfileTab.POSTS) }
    var showEditSheet by remember { mutableStateOf(false) }

    val displayedPosts = when (selectedTab) {
        ProfileTab.POSTS -> userPosts
        ProfileTab.REELS -> userPosts.filter { it.kind == MediaKind.REEL }
        ProfileTab.SAVED -> savedPosts
    }

    val availableTabs = if (isOwnProfile) ProfileTab.entries else listOf(ProfileTab.POSTS, ProfileTab.REELS)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
            .then(if (onBack != null) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier),
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("profile_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                }
            }
            Text(
                text = "@${profile.username}",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                maxLines = 1,
                modifier = Modifier.padding(start = if (onBack == null) 6.dp else 0.dp),
            )
            if (profile.verified) {
                Spacer(Modifier.width(6.dp))
                VerifiedBadge(size = 16.dp)
            }
            Spacer(Modifier.weight(1f))
            if (isOwnProfile) {
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = InkSecondary,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            item(key = "profile_header") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        VibeAvatar(
                            name = profile.displayName,
                            avatarUrl = profile.avatarUrl,
                            avatarPreset = profile.avatarPreset,
                            size = 86.dp,
                            showStoryRing = true,
                        )
                        Spacer(Modifier.width(18.dp))
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            StatBlock(
                                value = formatCount(maxOf(profile.postsCount, userPosts.size.toLong())),
                                label = "Posts",
                            )
                            StatBlock(
                                value = formatCount(profile.followersCount),
                                label = "Followers",
                            )
                            StatBlock(
                                value = formatCount(profile.followingCount),
                                label = "Following",
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    if (profile.bio.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = profile.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    if (isOwnProfile) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceElevated)
                                    .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
                                    .clickable { showEditSheet = true }
                                    .padding(vertical = 10.dp)
                                    .testTag("edit_profile_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("Edit profile", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FollowPillButton(
                                isFollowing = isFollowing,
                                onClick = onToggleFollow,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_follow_button"),
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceElevated)
                                    .border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
                                    .clickable(onClick = onMessageUser)
                                    .padding(vertical = 10.dp)
                                    .testTag("profile_message_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("Message", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                            }
                        }
                    }
                }
            }

            item(key = "profile_tabs") {
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)
                Row(modifier = Modifier.fillMaxWidth()) {
                    availableTabs.forEach { tab ->
                        val active = tab == selectedTab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { selectedTab = tab }
                                .padding(top = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (active) InkPrimary else InkMuted,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .height(2.dp)
                                    .background(
                                        if (active) VibeButtonGradient
                                        else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                    ),
                            )
                        }
                    }
                }
                HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)
                Spacer(Modifier.height(4.dp))
            }

            if (displayedPosts.isEmpty()) {
                item(key = "empty_grid") {
                    EmptyVibeState(
                        icon = Icons.Outlined.PhotoLibrary,
                        title = when (selectedTab) {
                            ProfileTab.SAVED -> "No saved posts yet"
                            ProfileTab.REELS -> "No reels yet"
                            ProfileTab.POSTS -> "No posts yet"
                        },
                        subtitle = when (selectedTab) {
                            ProfileTab.SAVED -> "Bookmark posts you love and they'll appear right here."
                            else -> "Captured photos and reels will show up in this grid."
                        },
                    )
                }
            } else {
                val rows = displayedPosts.chunked(3)
                items(rows, key = { row -> "grid_${row.joinToString("_") { it.id }}" }) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 1.5.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        row.forEach { post ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(SurfaceHigh)
                                    .clickable { onOpenPost(post) },
                            ) {
                                VibeMediaImage(
                                    mediaUri = post.mediaUri,
                                    mediaPreset = post.mediaPreset,
                                    contentDescription = post.caption.ifBlank { "Profile post" },
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (post.kind == MediaKind.REEL) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Reel",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(18.dp),
                                    )
                                }
                            }
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet) {
        EditProfileSheet(
            profile = profile,
            isSubmitting = isSubmitting,
            onDismiss = { showEditSheet = false },
            onSave = { name, handle, bio, preset, avatarUrl ->
                onSaveProfile(name, handle, bio, preset, avatarUrl) {
                    showEditSheet = false
                }
            },
            onNotify = onNotify,
        )
    }
}

@Composable
private fun StatBlock(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(
    profile: UserProfile,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (displayName: String, username: String, bio: String, avatarPreset: String, avatarUrl: String?) -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var displayName by remember { mutableStateOf(profile.displayName) }
    var username by remember { mutableStateOf(profile.username) }
    var bio by remember { mutableStateOf(profile.bio) }
    var avatarPreset by remember { mutableStateOf(profile.avatarPreset.ifBlank { "magenta" }) }
    var avatarUrl by remember { mutableStateOf(profile.avatarUrl) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                MediaStorageHelper.persistPickedImage(context, uri)
                    .onSuccess { localPath ->
                        avatarUrl = localPath
                        onNotify("Profile photo updated")
                    }
                    .onFailure { onNotify("Couldn't load photo.") }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        contentColor = InkPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Edit profile", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .clickable {
                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center,
            ) {
                VibeAvatar(
                    name = displayName.ifBlank { profile.displayName },
                    avatarUrl = avatarUrl,
                    avatarPreset = avatarPreset,
                    size = 82.dp,
                    showStoryRing = true,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Tap avatar to pick a photo",
                style = MaterialTheme.typography.bodySmall,
                color = VibeCyan,
            )
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                VibeMediaPresets.avatarKeys.forEach { preset ->
                    val (c1, c2) = VibeMediaPresets.colorsForAvatar(preset)
                    val selected = avatarPreset == preset
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(30.dp)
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

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = displayName,
                onValueChange = { if (it.length <= 50) displayName = it },
                label = { Text("Display name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibeViolet,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { if (it.length <= 30) username = it.replace(" ", "") },
                label = { Text("Username") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibeViolet,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 220) bio = it },
                label = { Text("Bio") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibeViolet,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(VibeButtonGradient)
                    .clickable(enabled = !isSubmitting) {
                        onSave(displayName, username, bio, avatarPreset, avatarUrl.ifBlank { null })
                    }
                    .testTag("save_profile_button"),
                contentAlignment = Alignment.Center,
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Text("Save changes", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
