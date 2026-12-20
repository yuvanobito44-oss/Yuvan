package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.VibeComment
import com.example.data.VibeMediaPresets
import com.example.data.VibePost
import com.example.data.VibeStory
import com.example.data.formatTimeAgo
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.VibeButtonGradient
import com.example.ui.theme.VibeCyan
import com.example.ui.theme.VibeMagenta
import com.example.ui.theme.VibeSeenRing
import com.example.ui.theme.VibeStoryGradient
import com.example.ui.theme.VibeViolet
import com.example.ui.theme.VibeWordmarkGradient
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.delay

enum class VibeTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    SEARCH("Search", Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
    CREATE("Create", Icons.Filled.AddBox, Icons.Outlined.AddBox, "nav_create"),
    REELS("Reels", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle, "nav_reels"),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
}

@Composable
fun VibeWordmark(modifier: Modifier = Modifier, fontSizeSp: Float = 26f) {
    Text(
        text = "VIBE",
        modifier = modifier,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp.sp,
            letterSpacing = 3.sp,
            brush = VibeWordmarkGradient,
        ),
    )
}

@Composable
fun VibeTopBar(
    unreadNotifications: Int,
    onOpenNotifications: () -> Unit,
    onOpenMessages: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(VoidBlack.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VibeWordmark(fontSizeSp = 24f)
        Spacer(Modifier.weight(1f))
        Box(contentAlignment = Alignment.Center) {
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("top_notifications_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = InkPrimary,
                    modifier = Modifier.size(25.dp),
                )
            }
            if (unreadNotifications > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 10.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(VibeMagenta)
                        .border(1.5.dp, VoidBlack, CircleShape),
                )
            }
        }
        IconButton(
            onClick = onOpenMessages,
            modifier = Modifier.testTag("top_messages_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = "Direct messages",
                tint = InkPrimary,
                modifier = Modifier.size(23.dp),
            )
        }
    }
}

@Composable
fun VibeBottomBar(
    selectedTab: VibeTab,
    onSelectTab: (VibeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianSurface.copy(alpha = 0.96f))
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VibeTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag(tab.testTag),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = when {
                                isSelected && tab == VibeTab.CREATE -> VibeMagenta
                                isSelected -> InkPrimary
                                else -> InkMuted
                            },
                            modifier = Modifier.size(if (tab == VibeTab.CREATE) 28.dp else 25.dp),
                        )
                        Spacer(Modifier.height(3.dp))
                        AnimatedVisibility(visible = isSelected, enter = fadeIn(), exit = fadeOut()) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(2.5.dp)
                                    .clip(CircleShape)
                                    .background(VibeButtonGradient),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VibeAvatar(
    name: String,
    avatarUrl: String = "",
    avatarPreset: String = "magenta",
    size: Dp = 44.dp,
    showStoryRing: Boolean = false,
    storySeen: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val ringWidth = if (showStoryRing) 2.5.dp else 0.dp
    val ringGap = if (showStoryRing) 2.dp else 0.dp
    val (startColor, endColor) = VibeMediaPresets.colorsForAvatar(avatarPreset)
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "V"

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (showStoryRing) {
                    Modifier
                        .clip(CircleShape)
                        .border(
                            width = ringWidth,
                            brush = if (storySeen) VibeSeenRing else VibeStoryGradient,
                            shape = CircleShape,
                        )
                        .padding(ringWidth + ringGap)
                } else {
                    Modifier
                }
            )
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(startColor, endColor))),
        contentAlignment = Alignment.Center,
    ) {
        if (avatarUrl.isNotBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = "$name avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = initial,
                color = Color.White,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).coerceAtLeast(11f).sp,
            )
        }
    }
}

@Composable
fun VibeMediaImage(
    mediaUri: String,
    mediaPreset: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (mediaUri.isNotBlank()) {
        AsyncImage(
            model = mediaUri,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    } else {
        Image(
            painter = painterResource(id = VibeMediaPresets.drawableForMedia(mediaPreset)),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    }
}

@Composable
fun VerifiedBadge(modifier: Modifier = Modifier, size: Dp = 14.dp) {
    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "Verified creator",
        tint = VibeCyan,
        modifier = modifier.size(size),
    )
}

@Composable
fun FollowPillButton(
    isFollowing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val bgBrush = if (isFollowing) {
        Brush.horizontalGradient(listOf(SurfaceHigh, SurfaceHigh))
    } else {
        VibeButtonGradient
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(bgBrush)
            .then(
                if (isFollowing) Modifier.border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 14.dp else 20.dp, vertical = if (compact) 7.dp else 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (isFollowing) "Following" else "Follow",
            style = MaterialTheme.typography.labelLarge,
            color = if (isFollowing) InkPrimary else Color.White,
            maxLines = 1,
        )
    }
}

@Composable
fun EmptyVibeState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(SurfaceElevated)
                .border(1.dp, BorderHairline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VibeMagenta,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(VibeButtonGradient)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: VibePost,
    comments: List<VibeComment>,
    onDismiss: () -> Unit,
    onSendComment: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = InkPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 560.dp)
                .imePadding()
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            Text(
                text = "Comments (${comments.size})",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                textAlign = TextAlign.Center,
            )
            HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyVibeState(
                        icon = Icons.Outlined.ChatBubbleOutline,
                        title = "No comments yet",
                        subtitle = "Start the conversation on @${post.authorHandle}'s ${if (post.kind.name == "REEL") "reel" else "post"}.",
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(comments, key = { it.id.ifBlank { "${it.authorId}_${it.text.hashCode()}" } }) { comment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                        ) {
                            VibeAvatar(
                                name = comment.authorName,
                                avatarPreset = comment.authorAvatarPreset,
                                size = 36.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = comment.authorHandle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = formatTimeAgo(comment.createdAt),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted,
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = comment.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 300) draft = it },
                    placeholder = { Text("Add a comment…", color = InkMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VibeViolet,
                        unfocusedBorderColor = BorderHairline,
                        focusedContainerColor = SurfaceElevated,
                        unfocusedContainerColor = SurfaceElevated,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary,
                        cursorColor = VibeMagenta,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input"),
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val msg = draft.trim()
                        if (msg.isNotEmpty()) {
                            onSendComment(msg)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (draft.isNotBlank()) VibeButtonGradient else Brush.linearGradient(listOf(SurfaceHigh, SurfaceHigh)))
                        .testTag("send_comment_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send comment",
                        tint = if (draft.isNotBlank()) Color.White else InkMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun StoryViewerDialog(
    stories: List<VibeStory>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onMarkSeen: (String) -> Unit,
    onReply: (VibeStory, String) -> Unit,
) {
    var index by remember { mutableIntStateOf(initialIndex.coerceIn(0, (stories.size - 1).coerceAtLeast(0))) }
    val story = stories.getOrNull(index) ?: return
    var progress by remember(index) { mutableStateOf(0f) }
    var replyText by remember(index) { mutableStateOf("") }
    var isPaused by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 80, easing = LinearEasing),
        label = "storyProgress",
    )

    LaunchedEffect(index, isPaused) {
        onMarkSeen(story.id)
        while (progress < 1f && !isPaused) {
            delay(80L)
            progress += 0.016f // ~5 seconds per story
        }
        if (progress >= 1f && !isPaused) {
            if (index < stories.lastIndex) {
                index++
                progress = 0f
            } else {
                onDismiss()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBlack)
                .pointerInput(index, stories.size) {
                    detectTapGestures(
                        onLongPress = { isPaused = true },
                        onPress = {
                            tryAwaitRelease()
                            isPaused = false
                        },
                        onTap = { offset ->
                            if (offset.x < size.width * 0.35f) {
                                if (index > 0) {
                                    index--
                                    progress = 0f
                                }
                            } else {
                                if (index < stories.lastIndex) {
                                    index++
                                    progress = 0f
                                } else {
                                    onDismiss()
                                }
                            }
                        },
                    )
                },
        ) {
            VibeMediaImage(
                mediaUri = story.mediaUri,
                mediaPreset = story.mediaPreset,
                contentDescription = "${story.authorName} story",
                modifier = Modifier.fillMaxSize(),
            )
            // Top & bottom scrims for crisp readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Brush.verticalGradient(listOf(VoidBlack.copy(alpha = 0.8f), Color.Transparent))),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, VoidBlack.copy(alpha = 0.9f)))),
            )

            // Progress bars + header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val p = when {
                            idx < index -> 1f
                            idx == index -> animatedProgress
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { p },
                            modifier = Modifier
                                .weight(1f)
                                .height(2.5.dp)
                                .clip(CircleShape),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.3f),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VibeAvatar(
                        name = story.authorName,
                        avatarPreset = story.authorAvatarPreset,
                        size = 38.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = story.authorHandle,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = formatTimeAgo(story.createdAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_story_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close story",
                            tint = Color.White,
                        )
                    }
                }
            }

            // Bottom caption + quick reply
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                if (story.caption.isNotBlank()) {
                    Text(
                        text = story.caption,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 14.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text("Send a reply…", color = Color.White.copy(alpha = 0.7f)) },
                        singleLine = true,
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                            focusedContainerColor = VoidBlack.copy(alpha = 0.4f),
                            unfocusedContainerColor = VoidBlack.copy(alpha = 0.35f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = VibeMagenta,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val trimmed = replyText.trim()
                            if (trimmed.isNotEmpty()) {
                                onReply(story, trimmed)
                                replyText = ""
                                onDismiss()
                            }
                        },
                        enabled = replyText.isNotBlank(),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(VibeButtonGradient),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send story reply",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DoubleTapHeartOverlay(visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            initialScale = 0.35f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        ) + fadeIn(tween(120)),
        exit = scaleOut(targetScale = 1.4f, animationSpec = tween(260)) + fadeOut(tween(240)),
        modifier = modifier,
    ) {
        Surface(
            color = Color.Transparent,
            modifier = Modifier.size(96.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(VibeMagenta.copy(alpha = 0.25f)),
                )
                Text(
                    text = "♥",
                    color = VibeMagenta,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
