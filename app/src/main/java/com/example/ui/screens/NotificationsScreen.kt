package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.NotificationKind
import com.example.data.VibeNotification
import com.example.data.formatTimeAgo
import com.example.ui.components.EmptyVibeState
import com.example.ui.components.VibeAvatar
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.VibeCyan
import com.example.ui.theme.VibeMagenta
import com.example.ui.theme.VibeMint
import com.example.ui.theme.VibeViolet
import com.example.ui.theme.VoidBlack

@Composable
fun NotificationsScreen(
    notifications: List<VibeNotification>,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenNotification: (VibeNotification) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val unread = notifications.filter { !it.read }
    val earlier = notifications.filter { it.read }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("notifications_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = InkPrimary,
                )
            }
            Text(
                text = "Activity",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                modifier = Modifier.weight(1f),
            )
            if (unread.isNotEmpty()) {
                TextButton(
                    onClick = onMarkAllRead,
                    modifier = Modifier.testTag("mark_all_read_button"),
                ) {
                    Text("Mark all read", color = VibeCyan)
                }
            }
        }
        HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyVibeState(
                    icon = Icons.Outlined.NotificationsNone,
                    title = "All caught up",
                    subtitle = "Likes, comments, follows, and replies will appear here in real time.",
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (unread.isNotEmpty()) {
                    item(key = "hdr_new") {
                        Text(
                            text = "New",
                            style = MaterialTheme.typography.titleSmall,
                            color = VibeMagenta,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    items(unread, key = { it.id }) { notif ->
                        NotificationRow(notif = notif, onClick = { onOpenNotification(notif) })
                    }
                }
                if (earlier.isNotEmpty()) {
                    item(key = "hdr_earlier") {
                        Text(
                            text = "Earlier",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkMuted,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                    items(earlier, key = { it.id }) { notif ->
                        NotificationRow(notif = notif, onClick = { onOpenNotification(notif) })
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(
    notif: VibeNotification,
    onClick: () -> Unit,
) {
    val (badgeIcon, badgeColor) = when (notif.kind) {
        NotificationKind.LIKE -> Icons.Filled.Favorite to VibeMagenta
        NotificationKind.COMMENT -> Icons.Filled.ChatBubble to VibeCyan
        NotificationKind.FOLLOW -> Icons.Filled.PersonAdd to VibeViolet
        NotificationKind.MESSAGE -> Icons.Filled.Mail to VibeMint
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (!notif.read) SurfaceElevated else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(48.dp)) {
            VibeAvatar(
                name = notif.actorName,
                avatarPreset = when (notif.kind) {
                    NotificationKind.LIKE -> "magenta"
                    NotificationKind.COMMENT -> "cyan"
                    NotificationKind.FOLLOW -> "violet"
                    NotificationKind.MESSAGE -> "mint"
                },
                size = 44.dp,
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(badgeColor)
                    .border(2.dp, VoidBlack, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = InkPrimary)) {
                    append(notif.actorHandle)
                    append(" ")
                }
                withStyle(SpanStyle(color = InkPrimary.copy(alpha = 0.88f))) {
                    append(notif.summary)
                }
                withStyle(SpanStyle(color = InkMuted)) {
                    append("  ")
                    append(formatTimeAgo(notif.createdAt))
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        if (!notif.read) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(VibeMagenta),
            )
        }
    }
}
