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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.data.VibeConversation
import com.example.data.VibeMessage
import com.example.data.formatTimeAgo
import com.example.ui.components.EmptyVibeState
import com.example.ui.components.VibeAvatar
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesInboxScreen(
    currentUserId: String,
    conversations: List<VibeConversation>,
    allUsers: List<UserProfile>,
    onBack: () -> Unit,
    onOpenPeer: (UserProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var showNewChatSheet by remember { mutableStateOf(false) }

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
                modifier = Modifier.testTag("messages_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
            }
            Text(
                text = "Messages",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { showNewChatSheet = true },
                modifier = Modifier.testTag("new_message_button"),
            ) {
                Icon(Icons.Filled.Edit, contentDescription = "New message", tint = VibeCyan)
            }
        }
        HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)

        if (conversations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyVibeState(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    title = "No messages yet",
                    subtitle = "Start a private real-time conversation with any creator on VIBE.",
                    actionLabel = "New message",
                    onAction = { showNewChatSheet = true },
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(conversations, key = { it.id }) { conv ->
                    val otherUid = conv.otherUserId(currentUserId)
                    val peer = allUsers.firstOrNull { it.effectiveId == otherUid }
                        ?: UserProfile(
                            id = otherUid,
                            userId = otherUid,
                            username = conv.otherHandle(currentUserId),
                            displayName = conv.otherDisplayName(currentUserId),
                        )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPeer(peer) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        VibeAvatar(
                            name = peer.displayName,
                            avatarUrl = peer.avatarUrl,
                            avatarPreset = peer.avatarPreset,
                            size = 52.dp,
                            showStoryRing = true,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = peer.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = formatTimeAgo(conv.updatedAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (conv.lastSenderId == currentUserId) "You: ${conv.lastMessage}" else conv.lastMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp, modifier = Modifier.padding(start = 80.dp))
                }
            }
        }
    }

    if (showNewChatSheet) {
        val candidates = allUsers.filter { it.effectiveId != currentUserId }
        ModalBottomSheet(
            onDismissRequest = { showNewChatSheet = false },
            containerColor = ObsidianSurface,
            contentColor = InkPrimary,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                Text(
                    text = "New Message",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
                HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)
                LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                    items(candidates, key = { it.effectiveId }) { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showNewChatSheet = false
                                    onOpenPeer(user)
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            VibeAvatar(
                                name = user.displayName,
                                avatarUrl = user.avatarUrl,
                                avatarPreset = user.avatarPreset,
                                size = 44.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(user.displayName, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                                Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatThreadScreen(
    currentUserId: String,
    peer: UserProfile,
    messages: List<VibeMessage>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenPeerProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("chat_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenPeerProfile),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VibeAvatar(
                    name = peer.displayName,
                    avatarUrl = peer.avatarUrl,
                    avatarPreset = peer.avatarPreset,
                    size = 38.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(peer.displayName, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                    Text("@${peer.username}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
            }
        }
        HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (messages.isEmpty()) {
                item(key = "chat_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 64.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            VibeAvatar(
                                name = peer.displayName,
                                avatarUrl = peer.avatarUrl,
                                avatarPreset = peer.avatarPreset,
                                size = 72.dp,
                                showStoryRing = true,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(peer.displayName, style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Say hi to @${peer.username}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                            )
                        }
                    }
                }
            } else {
                items(messages, key = { it.id.ifBlank { "${it.senderId}_${it.text.hashCode()}" } }) { msg ->
                    val isMine = msg.senderId == currentUserId
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
                    ) {
                        Column(
                            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 280.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = if (isMine) 20.dp else 6.dp,
                                            bottomEnd = if (isMine) 6.dp else 20.dp,
                                        )
                                    )
                                    .background(
                                        if (isMine) VibeButtonGradient
                                        else Brush.linearGradient(listOf(SurfaceElevated, SurfaceElevated))
                                    )
                                    .then(
                                        if (!isMine) Modifier.border(
                                            1.dp,
                                            BorderHairline,
                                            RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp),
                                        ) else Modifier
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isMine) Color.White else InkPrimary,
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = formatTimeAgo(msg.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                                modifier = Modifier.padding(horizontal = 4.dp),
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
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 500) draft = it },
                placeholder = { Text("Message @${peer.username}…", color = InkMuted) },
                singleLine = true,
                shape = RoundedCornerShape(26.dp),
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
                    .testTag("chat_message_input"),
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val trimmed = draft.trim()
                    if (trimmed.isNotEmpty()) {
                        onSendMessage(trimmed)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank(),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (draft.isNotBlank()) VibeButtonGradient
                        else Brush.linearGradient(listOf(SurfaceHigh, SurfaceHigh))
                    )
                    .testTag("send_chat_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send message",
                    tint = if (draft.isNotBlank()) Color.White else InkMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
