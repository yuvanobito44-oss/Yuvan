package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.MediaKind
import com.example.data.UserProfile
import com.example.data.VibePost
import com.example.data.VibeStory
import com.example.data.formatCount
import com.example.data.formatTimeAgo
import com.example.ui.components.DoubleTapHeartOverlay
import com.example.ui.components.EmptyVibeState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.VibeAvatar
import com.example.ui.components.VibeMediaImage
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.VibeButtonGradient
import com.example.ui.theme.VibeCyan
import com.example.ui.theme.VibeMagenta
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    currentUser: UserProfile,
    posts: List<VibePost>,
    stories: List<VibeStory>,
    likedIds: Set<String>,
    savedIds: Set<String>,
    seenStoryIds: Set<String>,
    onOpenStory: (Int) -> Unit,
    onCreateStory: () -> Unit,
    onToggleLike: (VibePost) -> Unit,
    onDoubleTapLike: (VibePost) -> Unit,
    onToggleSave: (VibePost) -> Unit,
    onOpenComments: (VibePost) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenReel: (VibePost) -> Unit,
    onDeletePost: (VibePost) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentAlignment = Alignment.TopCenter,
    ) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize()
            .background(VoidBlack)
            .testTag("home_feed_list"),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // Stories rail
        item(key = "stories_strip") {
            StoriesStrip(
                currentUser = currentUser,
                stories = stories,
                seenStoryIds = seenStoryIds,
                onCreateStory = onCreateStory,
                onOpenStory = onOpenStory,
            )
            HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)
        }

        if (posts.isEmpty()) {
            item(key = "empty_feed") {
                EmptyVibeState(
                    icon = Icons.Outlined.PhotoLibrary,
                    title = "Your feed is quiet",
                    subtitle = "Share your first photo or reel to kick off the midnight feed.",
                    actionLabel = "Create post",
                    onAction = onCreateStory,
                )
            }
        } else {
            items(posts, key = { it.id }) { post ->
                FeedPostCard(
                    post = post,
                    isLiked = post.id in likedIds,
                    isSaved = post.id in savedIds,
                    isOwnPost = post.authorId == currentUser.effectiveId && !post.isShowcase,
                    onToggleLike = { onToggleLike(post) },
                    onDoubleTapLike = { onDoubleTapLike(post) },
                    onToggleSave = { onToggleSave(post) },
                    onOpenComments = { onOpenComments(post) },
                    onOpenProfile = { onOpenProfile(post.authorId) },
                    onOpenReel = { onOpenReel(post) },
                    onDelete = { onDeletePost(post) },
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = BorderSubtle, thickness = 0.6.dp)
            }
        }
    }
    }
}

@Composable
private fun StoriesStrip(
    currentUser: UserProfile,
    stories: List<VibeStory>,
    seenStoryIds: Set<String>,
    onCreateStory: () -> Unit,
    onOpenStory: (Int) -> Unit,
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Your Story tile
        item(key = "your_story") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable(onClick = onCreateStory)
                    .testTag("add_story_button"),
            ) {
                Box(modifier = Modifier.size(68.dp)) {
                    VibeAvatar(
                        name = currentUser.displayName,
                        avatarUrl = currentUser.avatarUrl,
                        avatarPreset = currentUser.avatarPreset,
                        size = 64.dp,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(VibeButtonGradient)
                            .border(2.dp, VoidBlack, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add story",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Your story",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        itemsIndexed(stories, key = { _, s -> s.id }) { index, story ->
            val seen = story.id in seenStoryIds
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { onOpenStory(index) }
                    .testTag("story_item_${story.id}"),
            ) {
                VibeAvatar(
                    name = story.authorName,
                    avatarPreset = story.authorAvatarPreset,
                    size = 68.dp,
                    showStoryRing = true,
                    storySeen = seen,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = story.authorName.substringBefore(" "),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (seen) InkMuted else InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun FeedPostCard(
    post: VibePost,
    isLiked: Boolean,
    isSaved: Boolean,
    isOwnPost: Boolean,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenComments: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenReel: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showHeartBurst by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    val likeScale by animateFloatAsState(
        targetValue = if (isLiked) 1.22f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "likeBounce",
    )

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(750L)
            showHeartBurst = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(VoidBlack)
            .padding(top = 12.dp, bottom = 10.dp),
    ) {
        // Post header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenProfile),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VibeAvatar(
                    name = post.authorName,
                    avatarUrl = post.authorAvatarUrl,
                    avatarPreset = post.authorAvatarPreset,
                    size = 40.dp,
                    showStoryRing = true,
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorHandle,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (post.authorId.startsWith("showcase_u_")) {
                            Spacer(Modifier.width(4.dp))
                            VerifiedBadge(size = 13.dp)
                        }
                    }
                    val subtitle = buildString {
                        if (post.location.isNotBlank()) append(post.location)
                        if (post.location.isNotBlank()) append(" • ")
                        append(formatTimeAgo(post.createdAt))
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (isOwnPost) {
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "Post options",
                            tint = InkSecondary,
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = SurfaceElevated,
                    ) {
                        DropdownMenuItem(
                            text = { Text("Delete post", color = VibeMagenta) },
                            leadingIcon = {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = VibeMagenta)
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Full-bleed dark-framed media canvas with double-tap heart burst
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .clip(RoundedCornerShape(20.dp))
                .aspectRatio(if (post.mediaPreset == "studio") 4f / 3f else 4f / 4.6f)
                .background(SurfaceElevated)
                .pointerInput(post.id) {
                    detectTapGestures(
                        onDoubleTap = {
                            showHeartBurst = true
                            onDoubleTapLike()
                        },
                        onTap = {
                            if (post.kind == MediaKind.REEL) onOpenReel()
                        },
                    )
                },
        ) {
            VibeMediaImage(
                mediaUri = post.mediaUri,
                mediaPreset = post.mediaPreset,
                contentDescription = post.caption.ifBlank { "VIBE post" },
                modifier = Modifier.fillMaxSize(),
            )

            // Subtle reel badge + play affordance
            if (post.kind == MediaKind.REEL) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(VoidBlack.copy(alpha = 0.68f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "REEL",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }

            if (post.audioTitle.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(VoidBlack.copy(alpha = 0.78f), VoidBlack.copy(alpha = 0.52f))
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = VibeCyan,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = post.audioTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            DoubleTapHeartOverlay(
                visible = showHeartBurst,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        Spacer(Modifier.height(4.dp))

        // Action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onToggleLike,
                modifier = Modifier.testTag("like_button_${post.id}"),
            ) {
                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isLiked) "Unlike post" else "Like post",
                    tint = if (isLiked) VibeMagenta else InkPrimary,
                    modifier = Modifier
                        .size(25.dp)
                        .scale(likeScale),
                )
            }
            Text(
                text = formatCount(post.likesCount),
                style = MaterialTheme.typography.labelLarge,
                color = InkPrimary,
            )

            Spacer(Modifier.width(6.dp))

            IconButton(
                onClick = onOpenComments,
                modifier = Modifier.testTag("comment_button_${post.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Comments",
                    tint = InkPrimary,
                    modifier = Modifier.size(23.dp),
                )
            }
            Text(
                text = formatCount(post.commentsCount),
                style = MaterialTheme.typography.labelLarge,
                color = InkPrimary,
            )

            IconButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "@${post.authorHandle} on VIBE: ${post.caption}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share post",
                    tint = InkSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(Modifier.weight(1f))

            IconButton(
                onClick = onToggleSave,
                modifier = Modifier.testTag("save_button_${post.id}"),
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isSaved) "Remove bookmark" else "Save post",
                    tint = if (isSaved) VibeCyan else InkPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        // Caption & comments link
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (post.caption.isNotBlank()) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = InkPrimary)) {
                            append(post.authorHandle)
                            append("  ")
                        }
                        withStyle(SpanStyle(color = InkPrimary.copy(alpha = 0.9f))) {
                            append(post.caption)
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (post.commentsCount > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "View all ${post.commentsCount} comment${if (post.commentsCount == 1L) "" else "s"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    modifier = Modifier
                        .clickable(onClick = onOpenComments)
                        .padding(vertical = 4.dp),
                )
            }
        }
    }
}
