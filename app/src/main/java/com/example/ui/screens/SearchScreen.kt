package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MediaKind
import com.example.data.UserProfile
import com.example.data.VibePost
import com.example.data.formatCount
import com.example.ui.components.EmptyVibeState
import com.example.ui.components.FollowPillButton
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.VibeAvatar
import com.example.ui.components.VibeMediaImage
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.VibeButtonGradient
import com.example.ui.theme.VibeViolet
import com.example.ui.theme.VoidBlack

private enum class SearchFilter(val label: String) {
    ALL("Explore"),
    PEOPLE("People"),
    POSTS("Posts"),
}

@Composable
fun SearchScreen(
    currentUserId: String,
    users: List<UserProfile>,
    posts: List<VibePost>,
    followingIds: Set<String>,
    onToggleFollow: (UserProfile) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenPost: (VibePost) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(SearchFilter.ALL) }

    val filteredUsers by remember(users, query, currentUserId) {
        derivedStateOf {
            val q = query.trim().lowercase()
            users.filter { it.effectiveId != currentUserId }
                .filter {
                    q.isEmpty() ||
                        it.username.lowercase().contains(q) ||
                        it.displayName.lowercase().contains(q) ||
                        it.bio.lowercase().contains(q)
                }
        }
    }

    val filteredPosts by remember(posts, query) {
        derivedStateOf {
            val q = query.trim().lowercase()
            posts.filter {
                q.isEmpty() ||
                    it.caption.lowercase().contains(q) ||
                    it.authorHandle.lowercase().contains(q) ||
                    it.location.lowercase().contains(q) ||
                    it.audioTitle.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // Search Header
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "Discover",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search creators, captions, places…", color = InkMuted) },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = InkSecondary)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = InkSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibeViolet,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                    cursorColor = VibeViolet,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input"),
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SearchFilter.entries.forEach { tab ->
                    val selected = tab == filter
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) VibeButtonGradient
                                else androidx.compose.ui.graphics.Brush.linearGradient(listOf(SurfaceElevated, SurfaceElevated))
                            )
                            .then(
                                if (!selected) Modifier.border(1.dp, BorderHairline, RoundedCornerShape(50))
                                else Modifier
                            )
                            .clickable { filter = tab }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else InkSecondary,
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val showPeople = filter == SearchFilter.ALL || filter == SearchFilter.PEOPLE
            val showPosts = filter == SearchFilter.ALL || filter == SearchFilter.POSTS

            if (showPeople && filteredUsers.isNotEmpty()) {
                item(key = "people_header") {
                    Text(
                        text = if (query.isBlank()) "Suggested creators" else "Creators",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
                val visibleUsers = if (filter == SearchFilter.ALL && query.isBlank()) filteredUsers.take(4) else filteredUsers
                items(visibleUsers, key = { "user_${it.effectiveId}" }) { user ->
                    CreatorRow(
                        user = user,
                        isFollowing = user.effectiveId in followingIds,
                        onOpenProfile = { onOpenProfile(user.effectiveId) },
                        onToggleFollow = { onToggleFollow(user) },
                    )
                }
            }

            if (showPosts && filteredPosts.isNotEmpty()) {
                item(key = "posts_header") {
                    Text(
                        text = if (query.isBlank()) "Explore moments" else "Matching posts",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 2.dp),
                    )
                }
                val rows = filteredPosts.chunked(3)
                items(rows, key = { row -> row.joinToString("_") { it.id } }) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        row.forEach { post ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.85f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceHigh)
                                    .clickable { onOpenPost(post) },
                            ) {
                                VibeMediaImage(
                                    mediaUri = post.mediaUri,
                                    mediaPreset = post.mediaPreset,
                                    contentDescription = post.caption.ifBlank { "Explore post" },
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (post.kind == MediaKind.REEL) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(VoidBlack.copy(alpha = 0.68f))
                                            .padding(horizontal = 4.dp, vertical = 2.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "Reel",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            if ((showPeople && filteredUsers.isEmpty() && filter == SearchFilter.PEOPLE) ||
                (showPosts && filteredPosts.isEmpty() && filter == SearchFilter.POSTS) ||
                (filteredUsers.isEmpty() && filteredPosts.isEmpty())
            ) {
                item(key = "empty_search") {
                    EmptyVibeState(
                        icon = Icons.Outlined.Explore,
                        title = "No matches found",
                        subtitle = "Try another handle, keyword, or location.",
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatorRow(
    user: UserProfile,
    isFollowing: Boolean,
    onOpenProfile: () -> Unit,
    onToggleFollow: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenProfile)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VibeAvatar(
            name = user.displayName,
            avatarUrl = user.avatarUrl,
            avatarPreset = user.avatarPreset,
            size = 48.dp,
            showStoryRing = true,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user.username,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (user.verified) {
                    Spacer(Modifier.width(4.dp))
                    VerifiedBadge(size = 13.dp)
                }
            }
            Text(
                text = "${user.displayName} • ${formatCount(user.followersCount)} followers",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        FollowPillButton(
            isFollowing = isFollowing,
            onClick = onToggleFollow,
            compact = true,
            modifier = Modifier.testTag("follow_button_${user.effectiveId}"),
        )
    }
}
