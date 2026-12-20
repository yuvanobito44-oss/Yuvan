package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOutUser
import com.example.data.MediaKind
import com.example.data.NotificationKind
import com.example.data.UserProfile
import com.example.data.VibePost
import com.example.data.VibeRepository
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.StoryViewerDialog
import com.example.ui.components.VibeBottomBar
import com.example.ui.components.VibeTab
import com.example.ui.components.VibeTopBar
import com.example.ui.components.VibeWordmark
import com.example.ui.screens.CreateMode
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.FeedPostCard
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesInboxScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.VibeMagenta
import com.example.ui.theme.VoidBlack
import com.google.firebase.firestore.FirebaseFirestore

private sealed interface VibeOverlay {
    data object None : VibeOverlay
    data object Notifications : VibeOverlay
    data object MessagesInbox : VibeOverlay
    data class Chat(val peer: UserProfile) : VibeOverlay
    data class PeerProfile(val userId: String) : VibeOverlay
    data class PostDetail(val postId: String) : VibeOverlay
}

@Composable
fun VibeApp(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: VibeViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                VibeViewModel(VibeRepository(db), currentUserId)
            }
        },
    )

    val isBootstrapping by viewModel.isBootstrapping.collectAsStateWithLifecycle()
    val needsOnboarding by viewModel.needsOnboarding.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allPosts by viewModel.allPosts.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val allStories by viewModel.allStories.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val savedIds by viewModel.savedPostIds.collectAsStateWithLifecycle()
    val followingIds by viewModel.followingIds.collectAsStateWithLifecycle()
    val seenStoryIds by viewModel.seenStoryIds.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val activeCommentsPost by viewModel.activeCommentsPost.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeComments.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var selectedTab by remember { mutableStateOf(VibeTab.HOME) }
    var createInitialMode by remember { mutableStateOf(CreateMode.POST) }
    var initialReelId by remember { mutableStateOf<String?>(null) }
    var storyViewerIndex by remember { mutableStateOf<Int?>(null) }
    var overlay by remember { mutableStateOf<VibeOverlay>(VibeOverlay.None) }

    // Return to Home tab on Back press from other tabs when no overlay is open
    BackHandler(enabled = overlay is VibeOverlay.None && selectedTab != VibeTab.HOME) {
        selectedTab = VibeTab.HOME
    }

    val openProfile: (String) -> Unit = { uid ->
        if (uid == currentUserId) {
            overlay = VibeOverlay.None
            selectedTab = VibeTab.PROFILE
        } else {
            overlay = VibeOverlay.PeerProfile(uid)
        }
    }

    val openChatWithPeer: (UserProfile) -> Unit = { peer ->
        viewModel.openChat(peer)
        overlay = VibeOverlay.Chat(peer)
    }

    val handleSignOut: () -> Unit = {
        viewModel.closeComments()
        viewModel.closeChat()
        signOutUser(credentialManager, scope)
    }

    if (isBootstrapping) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBlack),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                VibeWordmark(fontSizeSp = 38f)
                Spacer(Modifier.height(20.dp))
                CircularProgressIndicator(
                    color = VibeMagenta,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        return
    }

    if (needsOnboarding) {
        com.example.ui.screens.OnboardingProfileScreen(
            initialProfile = currentUser,
            isSubmitting = isSubmitting,
            onComplete = { displayName, username, bio, preset, avatarUrl ->
                viewModel.updateProfile(displayName, username, bio, preset, avatarUrl) {
                    viewModel.skipOnboarding()
                }
            },
            onSkip = { viewModel.skipOnboarding() },
            onNotify = { viewModel.notifyMessage(it) },
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack),
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = VoidBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SurfaceElevated,
                        contentColor = InkPrimary,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
            bottomBar = {
                if (!useNavRail && overlay is VibeOverlay.None) {
                    VibeBottomBar(
                        selectedTab = selectedTab,
                        onSelectTab = { tab ->
                            if (tab == VibeTab.CREATE) createInitialMode = CreateMode.POST
                            if (tab != VibeTab.REELS) initialReelId = null
                            selectedTab = tab
                        },
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail && overlay is VibeOverlay.None) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        contentColor = InkPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        Spacer(Modifier.height(16.dp))
                        VibeTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = {
                                    if (tab == VibeTab.CREATE) createInitialMode = CreateMode.POST
                                    if (tab != VibeTab.REELS) initialReelId = null
                                    selectedTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = VibeMagenta,
                                    selectedTextColor = InkPrimary,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted,
                                    indicatorColor = SurfaceElevated,
                                ),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (val currentOverlay = overlay) {
                        is VibeOverlay.Notifications -> {
                            NotificationsScreen(
                                notifications = notifications,
                                onBack = { overlay = VibeOverlay.None },
                                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                onOpenNotification = { notif ->
                                    viewModel.markNotificationRead(notif)
                                    when (notif.kind) {
                                        NotificationKind.FOLLOW -> openProfile(notif.actorId)
                                        NotificationKind.MESSAGE -> overlay = VibeOverlay.MessagesInbox
                                        NotificationKind.LIKE, NotificationKind.COMMENT -> {
                                            if (notif.targetId.isNotBlank() && allPosts.any { it.id == notif.targetId }) {
                                                overlay = VibeOverlay.PostDetail(notif.targetId)
                                            } else {
                                                openProfile(notif.actorId)
                                            }
                                        }
                                    }
                                },
                            )
                        }

                        is VibeOverlay.MessagesInbox -> {
                            MessagesInboxScreen(
                                currentUserId = currentUserId,
                                conversations = conversations,
                                allUsers = allUsers,
                                onBack = { overlay = VibeOverlay.None },
                                onOpenPeer = openChatWithPeer,
                            )
                        }

                        is VibeOverlay.Chat -> {
                            ChatThreadScreen(
                                currentUserId = currentUserId,
                                peer = currentOverlay.peer,
                                messages = activeMessages,
                                onBack = {
                                    viewModel.closeChat()
                                    overlay = VibeOverlay.MessagesInbox
                                },
                                onSendMessage = { text -> viewModel.sendChatMessage(text) },
                                onOpenPeerProfile = {
                                    viewModel.closeChat()
                                    openProfile(currentOverlay.peer.effectiveId)
                                },
                            )
                        }

                        is VibeOverlay.PeerProfile -> {
                            val peer = viewModel.findUser(currentOverlay.userId)
                                ?: UserProfile(
                                    id = currentOverlay.userId,
                                    userId = currentOverlay.userId,
                                    username = "creator",
                                    displayName = "VIBE Creator",
                                )
                            val peerPosts = allPosts.filter { it.authorId == peer.effectiveId }
                            ProfileScreen(
                                profile = peer,
                                isOwnProfile = false,
                                isFollowing = peer.effectiveId in followingIds,
                                userPosts = peerPosts,
                                savedPosts = emptyList(),
                                isSubmitting = isSubmitting,
                                onBack = { overlay = VibeOverlay.None },
                                onToggleFollow = { viewModel.toggleFollow(peer) },
                                onMessageUser = { openChatWithPeer(peer) },
                                onOpenPost = { post ->
                                    if (post.kind == MediaKind.REEL) {
                                        initialReelId = post.id
                                        overlay = VibeOverlay.None
                                        selectedTab = VibeTab.REELS
                                    } else {
                                        overlay = VibeOverlay.PostDetail(post.id)
                                    }
                                },
                                onSaveProfile = { _, _, _, _, _, done -> done() },
                                onSignOut = handleSignOut,
                                onNotify = { viewModel.notifyMessage(it) },
                            )
                        }

                        is VibeOverlay.PostDetail -> {
                            val post = allPosts.firstOrNull { it.id == currentOverlay.postId }
                            PostDetailOverlay(
                                post = post,
                                currentUserId = currentUserId,
                                isLiked = post?.id in likedIds,
                                isSaved = post?.id in savedIds,
                                onBack = { overlay = VibeOverlay.None },
                                onToggleLike = { if (post != null) viewModel.toggleLike(post) },
                                onDoubleTapLike = { if (post != null) viewModel.ensureLiked(post) },
                                onToggleSave = { if (post != null) viewModel.toggleSave(post) },
                                onOpenComments = { if (post != null) viewModel.openComments(post) },
                                onOpenProfile = { if (post != null) openProfile(post.authorId) },
                                onOpenReel = {
                                    if (post != null) {
                                        initialReelId = post.id
                                        overlay = VibeOverlay.None
                                        selectedTab = VibeTab.REELS
                                    }
                                },
                                onDelete = {
                                    if (post != null) {
                                        viewModel.deletePost(post)
                                        overlay = VibeOverlay.None
                                    }
                                },
                            )
                        }

                        is VibeOverlay.None -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                if (selectedTab == VibeTab.HOME) {
                                    VibeTopBar(
                                        unreadNotifications = unreadCount,
                                        onOpenNotifications = { overlay = VibeOverlay.Notifications },
                                        onOpenMessages = { overlay = VibeOverlay.MessagesInbox },
                                    )
                                }

                                AnimatedContent(
                                    targetState = selectedTab,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "tabTransition",
                                    modifier = Modifier.weight(1f),
                                ) { tab ->
                                    when (tab) {
                                        VibeTab.HOME -> {
                                            HomeScreen(
                                                currentUser = currentUser,
                                                posts = allPosts,
                                                stories = allStories,
                                                likedIds = likedIds,
                                                savedIds = savedIds,
                                                seenStoryIds = seenStoryIds,
                                                onOpenStory = { idx -> storyViewerIndex = idx },
                                                onCreateStory = {
                                                    createInitialMode = CreateMode.STORY
                                                    selectedTab = VibeTab.CREATE
                                                },
                                                onToggleLike = { viewModel.toggleLike(it) },
                                                onDoubleTapLike = { viewModel.ensureLiked(it) },
                                                onToggleSave = { viewModel.toggleSave(it) },
                                                onOpenComments = { viewModel.openComments(it) },
                                                onOpenProfile = openProfile,
                                                onOpenReel = { post ->
                                                    initialReelId = post.id
                                                    selectedTab = VibeTab.REELS
                                                },
                                                onDeletePost = { viewModel.deletePost(it) },
                                            )
                                        }

                                        VibeTab.SEARCH -> {
                                            SearchScreen(
                                                currentUserId = currentUserId,
                                                users = allUsers,
                                                posts = allPosts,
                                                followingIds = followingIds,
                                                onToggleFollow = { viewModel.toggleFollow(it) },
                                                onOpenProfile = openProfile,
                                                onOpenPost = { post ->
                                                    if (post.kind == MediaKind.REEL) {
                                                        initialReelId = post.id
                                                        selectedTab = VibeTab.REELS
                                                    } else {
                                                        overlay = VibeOverlay.PostDetail(post.id)
                                                    }
                                                },
                                            )
                                        }

                                        VibeTab.CREATE -> {
                                            CreatePostScreen(
                                                isSubmitting = isSubmitting,
                                                initialMode = createInitialMode,
                                                onPublishPost = { caption, location, type, preset, uri, audio ->
                                                    viewModel.publishPost(
                                                        caption = caption,
                                                        location = location,
                                                        mediaType = type,
                                                        mediaPreset = preset,
                                                        mediaUri = uri,
                                                        audioTitle = audio,
                                                    ) {
                                                        selectedTab = if (type == MediaKind.REEL) VibeTab.REELS else VibeTab.HOME
                                                    }
                                                },
                                                onPublishStory = { caption, preset, uri ->
                                                    viewModel.publishStory(
                                                        caption = caption,
                                                        mediaPreset = preset,
                                                        mediaUri = uri,
                                                    ) {
                                                        selectedTab = VibeTab.HOME
                                                    }
                                                },
                                                onNotify = { viewModel.notifyMessage(it) },
                                            )
                                        }

                                        VibeTab.REELS -> {
                                            ReelsScreen(
                                                reels = reels,
                                                currentUserId = currentUserId,
                                                likedIds = likedIds,
                                                savedIds = savedIds,
                                                followingIds = followingIds,
                                                onToggleLike = { viewModel.toggleLike(it) },
                                                onDoubleTapLike = { viewModel.ensureLiked(it) },
                                                onToggleSave = { viewModel.toggleSave(it) },
                                                onOpenComments = { viewModel.openComments(it) },
                                                onToggleFollowById = { viewModel.toggleFollow(it) },
                                                onOpenProfile = openProfile,
                                                onCreateReel = {
                                                    createInitialMode = CreateMode.REEL
                                                    selectedTab = VibeTab.CREATE
                                                },
                                                initialPostId = initialReelId,
                                            )
                                        }

                                        VibeTab.PROFILE -> {
                                            val myPosts = allPosts.filter { it.authorId == currentUserId }
                                            val mySaved = allPosts.filter { it.id in savedIds }
                                            ProfileScreen(
                                                profile = currentUser,
                                                isOwnProfile = true,
                                                isFollowing = false,
                                                userPosts = myPosts,
                                                savedPosts = mySaved,
                                                isSubmitting = isSubmitting,
                                                onToggleFollow = {},
                                                onMessageUser = {},
                                                onOpenPost = { post ->
                                                    if (post.kind == MediaKind.REEL) {
                                                        initialReelId = post.id
                                                        selectedTab = VibeTab.REELS
                                                    } else {
                                                        overlay = VibeOverlay.PostDetail(post.id)
                                                    }
                                                },
                                                onSaveProfile = { name, handle, bio, preset, avatarUrl, done ->
                                                    viewModel.updateProfile(name, handle, bio, preset, avatarUrl, done)
                                                },
                                                onSignOut = handleSignOut,
                                                onNotify = { viewModel.notifyMessage(it) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Comments Modal Bottom Sheet
    val commentPost = activeCommentsPost
    if (commentPost != null) {
        CommentsBottomSheet(
            post = commentPost,
            comments = activeComments,
            onDismiss = { viewModel.closeComments() },
            onSendComment = { text -> viewModel.submitComment(text) },
        )
    }

    // Full-screen Story Viewer Dialog
    val storyIdx = storyViewerIndex
    if (storyIdx != null && allStories.isNotEmpty()) {
        StoryViewerDialog(
            stories = allStories,
            initialIndex = storyIdx,
            onDismiss = { storyViewerIndex = null },
            onMarkSeen = { viewModel.markStorySeen(it) },
            onReply = { story, text -> viewModel.sendStoryReply(story, text) },
        )
    }
}

@Composable
private fun PostDetailOverlay(
    post: VibePost?,
    currentUserId: String,
    isLiked: Boolean,
    isSaved: Boolean,
    onBack: () -> Unit,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenComments: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenReel: () -> Unit,
    onDelete: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier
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
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
            }
            Text("Post", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
        }
        HorizontalDivider(color = BorderSubtle, thickness = 0.75.dp)

        if (post == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Post no longer available.", color = InkMuted)
            }
        } else {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                FeedPostCard(
                    post = post,
                    isLiked = isLiked,
                    isSaved = isSaved,
                    isOwnPost = post.authorId == currentUserId && !post.isShowcase,
                    onToggleLike = onToggleLike,
                    onDoubleTapLike = onDoubleTapLike,
                    onToggleSave = onToggleSave,
                    onOpenComments = onOpenComments,
                    onOpenProfile = onOpenProfile,
                    onOpenReel = onOpenReel,
                    onDelete = onDelete,
                )
            }
        }
    }
}
