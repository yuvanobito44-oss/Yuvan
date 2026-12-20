package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.data.VibePost
import com.example.data.formatCount
import com.example.ui.components.DoubleTapHeartOverlay
import com.example.ui.components.EmptyVibeState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.VibeAvatar
import com.example.ui.components.VibeMediaImage
import com.example.ui.theme.VibeButtonGradient
import com.example.ui.theme.VibeCyan
import com.example.ui.theme.VibeMagenta
import com.example.ui.theme.VibeViolet
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.delay

@Composable
fun ReelsScreen(
    reels: List<VibePost>,
    currentUserId: String,
    likedIds: Set<String>,
    savedIds: Set<String>,
    followingIds: Set<String>,
    onToggleLike: (VibePost) -> Unit,
    onDoubleTapLike: (VibePost) -> Unit,
    onToggleSave: (VibePost) -> Unit,
    onOpenComments: (VibePost) -> Unit,
    onToggleFollowById: (UserProfile) -> Unit,
    onOpenProfile: (String) -> Unit,
    onCreateReel: () -> Unit,
    initialPostId: String? = null,
    modifier: Modifier = Modifier,
) {
    if (reels.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(VoidBlack),
            contentAlignment = Alignment.Center,
        ) {
            EmptyVibeState(
                icon = Icons.Outlined.PlayCircleOutline,
                title = "No reels yet",
                subtitle = "Publish your first vertical reel to light up this feed.",
                actionLabel = "Create reel",
                onAction = onCreateReel,
            )
        }
        return
    }

    val startPage = remember(initialPostId, reels) {
        if (initialPostId == null) 0
        else reels.indexOfFirst { it.id == initialPostId }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = startPage, pageCount = { reels.size })

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
            .testTag("reels_pager"),
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val reel = reels[page]
            ReelPage(
                reel = reel,
                isLiked = reel.id in likedIds,
                isSaved = reel.id in savedIds,
                isFollowing = reel.authorId in followingIds,
                isSelf = reel.authorId == currentUserId,
                isActive = pagerState.currentPage == page,
                onToggleLike = { onToggleLike(reel) },
                onDoubleTapLike = { onDoubleTapLike(reel) },
                onToggleSave = { onToggleSave(reel) },
                onOpenComments = { onOpenComments(reel) },
                onFollow = {
                    onToggleFollowById(
                        UserProfile(
                            id = reel.authorId,
                            userId = reel.authorId,
                            username = reel.authorHandle,
                            displayName = reel.authorName,
                            avatarPreset = reel.authorAvatarPreset,
                        )
                    )
                },
                onOpenProfile = { onOpenProfile(reel.authorId) },
            )
        }

        // Top overlay label
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Reels",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${pagerState.currentPage + 1} / ${reels.size}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
private fun ReelPage(
    reel: VibePost,
    isLiked: Boolean,
    isSaved: Boolean,
    isFollowing: Boolean,
    isSelf: Boolean,
    isActive: Boolean,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenComments: () -> Unit,
    onFollow: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val context = LocalContext.current
    var isPlaying by remember(reel.id) { mutableStateOf(true) }
    var showPlayIndicator by remember { mutableStateOf(false) }
    var showHeartBurst by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "reelMotion")
    val zoomScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "kenBurns",
    )
    val discRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "discSpin",
    )

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(750L)
            showHeartBurst = false
        }
    }
    LaunchedEffect(showPlayIndicator) {
        if (showPlayIndicator) {
            delay(650L)
            showPlayIndicator = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(reel.id) {
                detectTapGestures(
                    onDoubleTap = {
                        showHeartBurst = true
                        onDoubleTapLike()
                    },
                    onTap = {
                        isPlaying = !isPlaying
                        showPlayIndicator = true
                    },
                )
            },
    ) {
        // Animated full-bleed motion visual
        VibeMediaImage(
            mediaUri = reel.mediaUri,
            mediaPreset = reel.mediaPreset,
            contentDescription = reel.caption.ifBlank { "VIBE reel" },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val activeScale = if (isActive && isPlaying) zoomScale else 1.0f
                    scaleX = activeScale
                    scaleY = activeScale
                },
        )

        // Atmospheric top & bottom scrims
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(Brush.verticalGradient(listOf(VoidBlack.copy(alpha = 0.65f), Color.Transparent))),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, VoidBlack.copy(alpha = 0.92f)))),
        )

        // Center pause/play indicator
        AnimatedVisibility(
            visible = showPlayIndicator,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(240)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(VoidBlack.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (isPlaying) "Playing" else "Paused",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp),
                )
            }
        }

        DoubleTapHeartOverlay(
            visible = showHeartBurst,
            modifier = Modifier.align(Alignment.Center),
        )

        // Right floating action rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ReelActionStat(
                icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                label = formatCount(reel.likesCount),
                tint = if (isLiked) VibeMagenta else Color.White,
                onClick = onToggleLike,
                tag = "reel_like_${reel.id}",
            )
            ReelActionStat(
                icon = Icons.Outlined.ChatBubbleOutline,
                label = formatCount(reel.commentsCount),
                tint = Color.White,
                onClick = onOpenComments,
                tag = "reel_comment_${reel.id}",
            )
            ReelActionStat(
                icon = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                label = if (isSaved) "Saved" else "Save",
                tint = if (isSaved) VibeCyan else Color.White,
                onClick = onToggleSave,
                tag = "reel_save_${reel.id}",
            )
            IconButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Watch @${reel.authorHandle}'s reel on VIBE: ${reel.caption}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share reel"))
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share reel",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            // Spinning vinyl audio disc
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .rotate(if (isActive && isPlaying) discRotation else 0f)
                    .clip(CircleShape)
                    .background(Brush.sweepGradient(listOf(VoidBlack, VibeViolet, VoidBlack, VibeMagenta, VoidBlack)))
                    .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(VibeCyan),
                )
            }
        }

        // Bottom author info, caption & audio track
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 84.dp, bottom = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.clickable(onClick = onOpenProfile),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VibeAvatar(
                        name = reel.authorName,
                        avatarUrl = reel.authorAvatarUrl,
                        avatarPreset = reel.authorAvatarPreset,
                        size = 40.dp,
                        showStoryRing = true,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "@${reel.authorHandle}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    if (reel.authorId.startsWith("showcase_u_")) {
                        Spacer(Modifier.width(4.dp))
                        VerifiedBadge(size = 14.dp)
                    }
                }
                if (!isSelf) {
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isFollowing) VoidBlack.copy(alpha = 0.55f) else VoidBlack.copy(alpha = 0.25f))
                            .border(
                                1.dp,
                                if (isFollowing) Color.White.copy(alpha = 0.45f) else VibeMagenta,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable(onClick = onFollow)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = if (isFollowing) "Following" else "Follow",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }
            }

            if (reel.caption.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = reel.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.94f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(VoidBlack.copy(alpha = 0.55f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = VibeCyan,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = reel.audioTitle.ifBlank { "Original audio · @${reel.authorHandle}" },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ReelActionStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag(tag),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(30.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
