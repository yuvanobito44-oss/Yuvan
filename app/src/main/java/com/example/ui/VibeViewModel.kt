package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MediaKind
import com.example.data.UserProfile
import com.example.data.VibeComment
import com.example.data.VibeConversation
import com.example.data.VibeMessage
import com.example.data.VibeNotification
import com.example.data.VibePost
import com.example.data.VibeRepository
import com.example.data.VibeShowcaseData
import com.example.data.VibeStory
import com.example.data.buildConversationId
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class VibeViewModel(
    private val repository: VibeRepository,
    val currentUserId: String,
) : ViewModel() {

    private val _isBootstrapping = MutableStateFlow(true)
    val isBootstrapping: StateFlow<Boolean> = _isBootstrapping.asStateFlow()

    private val _needsOnboarding = MutableStateFlow(false)
    val needsOnboarding: StateFlow<Boolean> = _needsOnboarding.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError.asStateFlow()

    // Showcase local state overlays so showcase posts/comments/stories/notifications feel alive
    private val _showcaseLikedIds = MutableStateFlow<Set<String>>(emptySet())
    private val _showcaseSavedIds = MutableStateFlow<Set<String>>(emptySet())
    private val _showcaseFollowingIds = MutableStateFlow<Set<String>>(emptySet())
    private val _showcaseReadNotifIds = MutableStateFlow<Set<String>>(emptySet())
    private val _showcaseLocalComments = MutableStateFlow<Map<String, List<VibeComment>>>(
        VibeShowcaseData.commentsByPost
    )
    private val _seenStoryIds = MutableStateFlow<Set<String>>(emptySet())
    val seenStoryIds: StateFlow<Set<String>> = _seenStoryIds.asStateFlow()

    private fun <T> safeFlow(
        label: String,
        flow: kotlinx.coroutines.flow.Flow<T>,
        fallback: T,
    ): StateFlow<T> = flow
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Stream warning [$label]: ${rootError.message}", rootError)
            _snackbarEvents.tryEmit(friendlyFirestoreMessage(rootError, "Unable to sync $label."))
            emit(fallback)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = fallback,
        )

    private val remoteProfile: StateFlow<UserProfile?> = safeFlow(
        label = "profile",
        flow = repository.observeUserProfile(currentUserId),
        fallback = null,
    )

    val currentUserProfile: StateFlow<UserProfile> = remoteProfile
        .combine(_showcaseFollowingIds) { remote, showcaseFollows ->
            val base = remote ?: UserProfile(
                id = currentUserId,
                userId = currentUserId,
                username = "vibeuser",
                displayName = "VIBE Creator",
                bio = "Living in the midnight feed ✨",
                avatarPreset = "magenta",
            )
            base.copy(followingCount = base.followingCount + showcaseFollows.size)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UserProfile(
                id = currentUserId,
                userId = currentUserId,
                username = "vibeuser",
                displayName = "VIBE Creator",
                bio = "Living in the midnight feed ✨",
                avatarPreset = "magenta",
            ),
        )

    private val remoteUsers: StateFlow<List<UserProfile>> = safeFlow(
        label = "users",
        flow = repository.observeDiscoverableUsers(),
        fallback = emptyList(),
    )

    val allUsers: StateFlow<List<UserProfile>> = combine(
        remoteUsers,
        _showcaseFollowingIds,
    ) { remote, showcaseFollows ->
        val remoteIds = remote.map { it.effectiveId }.toSet()
        val combinedShowcase = VibeShowcaseData.creators
            .filterNot { it.effectiveId in remoteIds }
            .map { creator ->
                if (creator.effectiveId in showcaseFollows) {
                    creator.copy(followersCount = creator.followersCount + 1L)
                } else creator
            }
        (remote + combinedShowcase).distinctBy { it.effectiveId }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VibeShowcaseData.creators,
    )

    private val remotePosts: StateFlow<List<VibePost>> = safeFlow(
        label = "feed",
        flow = repository.observePosts(),
        fallback = emptyList(),
    )

    private val remoteLikedIds: StateFlow<Set<String>> = safeFlow(
        label = "likes",
        flow = repository.observeLikedPostIds(currentUserId),
        fallback = emptySet(),
    )

    val likedPostIds: StateFlow<Set<String>> = combine(
        remoteLikedIds,
        _showcaseLikedIds,
    ) { remote, local -> remote + local }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptySet(),
    )

    private val remoteSavedIds: StateFlow<Set<String>> = safeFlow(
        label = "saved",
        flow = repository.observeSavedPostIds(currentUserId),
        fallback = emptySet(),
    )

    val savedPostIds: StateFlow<Set<String>> = combine(
        remoteSavedIds,
        _showcaseSavedIds,
    ) { remote, local -> remote + local }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptySet(),
    )

    val allPosts: StateFlow<List<VibePost>> = combine(
        remotePosts,
        _showcaseLikedIds,
        _showcaseLocalComments,
    ) { remote, showcaseLikes, localComments ->
        val showcaseWithLiveCounts = VibeShowcaseData.posts.map { post ->
            val likeBump = if (post.id in showcaseLikes) 1L else 0L
            val commentCount = localComments[post.id]?.size?.toLong() ?: post.commentsCount
            post.copy(
                likesCount = post.likesCount + likeBump,
                commentsCount = commentCount,
            )
        }
        (remote + showcaseWithLiveCounts)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VibeShowcaseData.posts,
    )

    val reels: StateFlow<List<VibePost>> = allPosts
        .combine(_showcaseLikedIds) { posts, _ ->
            posts.filter { it.kind == MediaKind.REEL }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = VibeShowcaseData.posts.filter { it.kind == MediaKind.REEL },
        )

    private val remoteStories: StateFlow<List<VibeStory>> = safeFlow(
        label = "stories",
        flow = repository.observeStories(),
        fallback = emptyList(),
    )

    val allStories: StateFlow<List<VibeStory>> = remoteStories
        .combine(_seenStoryIds) { remote, _ ->
            (remote + VibeShowcaseData.stories)
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = VibeShowcaseData.stories,
        )

    private val remoteFollowingIds: StateFlow<Set<String>> = safeFlow(
        label = "following",
        flow = repository.observeFollowingIds(currentUserId),
        fallback = emptySet(),
    )

    val followingIds: StateFlow<Set<String>> = combine(
        remoteFollowingIds,
        _showcaseFollowingIds,
    ) { remote, local -> remote + local }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptySet(),
    )

    private val remoteNotifications: StateFlow<List<VibeNotification>> = safeFlow(
        label = "notifications",
        flow = repository.observeNotifications(currentUserId),
        fallback = emptyList(),
    )

    val notifications: StateFlow<List<VibeNotification>> = combine(
        remoteNotifications,
        _showcaseReadNotifIds,
    ) { remote, readShowcase ->
        val starter = VibeShowcaseData.starterNotifications.map { notif ->
            if (notif.id in readShowcase) notif.copy(read = true) else notif
        }
        (remote + starter).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VibeShowcaseData.starterNotifications,
    )

    val unreadNotificationCount: StateFlow<Int> = notifications
        .combine(_showcaseReadNotifIds) { list, _ -> list.count { !it.read } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = VibeShowcaseData.starterNotifications.count { !it.read },
        )

    val conversations: StateFlow<List<VibeConversation>> = safeFlow(
        label = "messages",
        flow = repository.observeConversations(currentUserId),
        fallback = emptyList(),
    )

    // Active Comments Sheet State
    private val _activeCommentsPost = MutableStateFlow<VibePost?>(null)
    val activeCommentsPost: StateFlow<VibePost?> = _activeCommentsPost.asStateFlow()

    private val _activeComments = MutableStateFlow<List<VibeComment>>(emptyList())
    val activeComments: StateFlow<List<VibeComment>> = _activeComments.asStateFlow()
    private var commentsJob: Job? = null

    // Active Chat Thread State
    private val _activeChatPeer = MutableStateFlow<UserProfile?>(null)
    val activeChatPeer: StateFlow<UserProfile?> = _activeChatPeer.asStateFlow()

    private val _activeMessages = MutableStateFlow<List<VibeMessage>>(emptyList())
    val activeMessages: StateFlow<List<VibeMessage>> = _activeMessages.asStateFlow()
    private var messagesJob: Job? = null

    init {
        viewModelScope.launch {
            _isBootstrapping.value = true
            val result = repository.ensureUserProfile()
            result.onSuccess { (_, isNewAccount) ->
                if (isNewAccount) {
                    _needsOnboarding.value = true
                }
            }.onFailure { err ->
                _profileError.value = friendlyFirestoreMessage(err, "Could not load your profile.")
            }
            _isBootstrapping.value = false
        }
    }

    fun skipOnboarding() {
        _needsOnboarding.value = false
    }

    // --- ACTIONS ---

    fun markStorySeen(storyId: String) {
        _seenStoryIds.update { it + storyId }
    }

    fun toggleLike(post: VibePost) {
        val currentlyLiked = post.id in likedPostIds.value
        if (post.isShowcase) {
            _showcaseLikedIds.update { current ->
                if (currentlyLiked) current - post.id else current + post.id
            }
            return
        }
        viewModelScope.launch {
            repository.toggleLikePost(post, currentUserProfile.value, currentlyLiked)
                .onFailure { err ->
                    _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Could not update like."))
                }
        }
    }

    fun ensureLiked(post: VibePost) {
        if (post.id !in likedPostIds.value) {
            toggleLike(post)
        }
    }

    fun toggleSave(post: VibePost) {
        val currentlySaved = post.id in savedPostIds.value
        if (post.isShowcase) {
            _showcaseSavedIds.update { current ->
                if (currentlySaved) current - post.id else current + post.id
            }
            _snackbarEvents.tryEmit(if (currentlySaved) "Removed from saved" else "Saved to your collection")
            return
        }
        viewModelScope.launch {
            repository.toggleSavePost(post.id, currentlySaved)
                .onSuccess {
                    _snackbarEvents.tryEmit(if (currentlySaved) "Removed from saved" else "Saved to your collection")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Could not update bookmark."))
                }
        }
    }

    fun toggleFollow(target: UserProfile) {
        val targetUid = target.effectiveId
        if (targetUid == currentUserId) return
        val currentlyFollowing = targetUid in followingIds.value
        if (targetUid.startsWith("showcase_")) {
            _showcaseFollowingIds.update { current ->
                if (currentlyFollowing) current - targetUid else current + targetUid
            }
            _snackbarEvents.tryEmit(
                if (currentlyFollowing) "Unfollowed @${target.username}" else "Following @${target.username}"
            )
            return
        }
        viewModelScope.launch {
            repository.toggleFollow(currentUserProfile.value, target, currentlyFollowing)
                .onSuccess {
                    _snackbarEvents.tryEmit(
                        if (currentlyFollowing) "Unfollowed @${target.username}" else "Following @${target.username}"
                    )
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Could not update follow status."))
                }
        }
    }

    fun openComments(post: VibePost) {
        _activeCommentsPost.value = post
        commentsJob?.cancel()
        if (post.isShowcase) {
            _activeComments.value = _showcaseLocalComments.value[post.id].orEmpty()
            return
        }
        _activeComments.value = emptyList()
        commentsJob = viewModelScope.launch {
            repository.observeComments(post.id)
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    _snackbarEvents.tryEmit("Unable to load comments right now.")
                }
                .collect { _activeComments.value = it }
        }
    }

    fun closeComments() {
        commentsJob?.cancel()
        commentsJob = null
        _activeCommentsPost.value = null
    }

    fun submitComment(text: String) {
        val post = _activeCommentsPost.value ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        if (post.isShowcase) {
            val actor = currentUserProfile.value
            val localComment = VibeComment(
                id = "lc_${UUID.randomUUID().toString().take(8)}",
                postId = post.id,
                authorId = currentUserId,
                authorName = actor.displayName,
                authorHandle = actor.username,
                authorAvatarPreset = actor.avatarPreset,
                text = clean.take(300),
                createdAt = Timestamp.now(),
            )
            _showcaseLocalComments.update { map ->
                val list = map[post.id].orEmpty() + localComment
                map + (post.id to list)
            }
            _activeComments.value = _showcaseLocalComments.value[post.id].orEmpty()
            return
        }
        viewModelScope.launch {
            repository.addComment(post, currentUserProfile.value, clean)
                .onFailure { err ->
                    _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Could not post comment."))
                }
        }
    }

    fun publishPost(
        caption: String,
        location: String,
        mediaType: MediaKind,
        mediaPreset: String,
        mediaUri: String,
        audioTitle: String,
        onComplete: () -> Unit,
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.createPost(
                author = currentUserProfile.value,
                caption = caption,
                location = location,
                mediaType = mediaType,
                mediaPreset = mediaPreset,
                mediaUri = mediaUri,
                audioTitle = audioTitle,
            ).onSuccess {
                _snackbarEvents.tryEmit(
                    if (mediaType == MediaKind.REEL) "Reel published to VIBE" else "Post shared to VIBE"
                )
                onComplete()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Failed to publish post."))
            }
            _isSubmitting.value = false
        }
    }

    fun publishStory(
        caption: String,
        mediaPreset: String,
        mediaUri: String,
        onComplete: () -> Unit,
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.createStory(
                author = currentUserProfile.value,
                caption = caption,
                mediaPreset = mediaPreset,
                mediaUri = mediaUri,
            ).onSuccess {
                _snackbarEvents.tryEmit("Story added for 24h")
                onComplete()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Failed to share story."))
            }
            _isSubmitting.value = false
        }
    }

    fun deletePost(post: VibePost) {
        if (post.authorId != currentUserId || post.isShowcase) return
        viewModelScope.launch {
            repository.deletePost(post.id)
                .onSuccess { _snackbarEvents.tryEmit("Post deleted") }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Could not delete post."))
                }
        }
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        avatarPreset: String,
        avatarUrl: String?,
        onSuccess: () -> Unit,
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.updateUserProfile(displayName, username, bio, avatarPreset, avatarUrl)
                .onSuccess {
                    _snackbarEvents.tryEmit("Profile updated")
                    onSuccess()
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Could not save profile."))
                }
            _isSubmitting.value = false
        }
    }

    fun markAllNotificationsRead() {
        val current = notifications.value
        val starterIds = current.filter { it.id.startsWith("sn_") && !it.read }.map { it.id }.toSet()
        if (starterIds.isNotEmpty()) {
            _showcaseReadNotifIds.update { it + starterIds }
        }
        val remoteUnread = current.filter { !it.id.startsWith("sn_") && !it.read }
        if (remoteUnread.isEmpty()) return
        viewModelScope.launch {
            remoteUnread.forEach { notif ->
                repository.markNotificationRead(notif.id)
            }
        }
    }

    fun markNotificationRead(notif: VibeNotification) {
        if (notif.read) return
        if (notif.id.startsWith("sn_")) {
            _showcaseReadNotifIds.update { it + notif.id }
            return
        }
        viewModelScope.launch {
            repository.markNotificationRead(notif.id)
        }
    }

    fun openChat(peer: UserProfile) {
        _activeChatPeer.value = peer
        messagesJob?.cancel()
        _activeMessages.value = emptyList()
        val convId = buildConversationId(currentUserId, peer.effectiveId)
        messagesJob = viewModelScope.launch {
            repository.observeMessages(convId, currentUserId)
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    _snackbarEvents.tryEmit("Unable to sync messages.")
                }
                .collect { _activeMessages.value = it }
        }
    }

    fun closeChat() {
        messagesJob?.cancel()
        messagesJob = null
        _activeChatPeer.value = null
    }

    fun sendChatMessage(text: String) {
        val peer = _activeChatPeer.value ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val convId = buildConversationId(currentUserId, peer.effectiveId)
        val exists = conversations.value.any { it.id == convId }
        viewModelScope.launch {
            repository.sendMessage(currentUserProfile.value, peer, clean, exists)
                .onFailure { err ->
                    _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Message could not be sent."))
                }
        }
    }

    fun sendStoryReply(story: VibeStory, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val peer = allUsers.value.firstOrNull { it.effectiveId == story.authorId }
            ?: UserProfile(
                id = story.authorId,
                userId = story.authorId,
                username = story.authorHandle,
                displayName = story.authorName,
                avatarPreset = story.authorAvatarPreset,
            )
        if (peer.effectiveId == currentUserId) {
            _snackbarEvents.tryEmit("You can't reply to your own story.")
            return
        }
        val convId = buildConversationId(currentUserId, peer.effectiveId)
        val exists = conversations.value.any { it.id == convId }
        viewModelScope.launch {
            repository.sendMessage(currentUserProfile.value, peer, "Replied to story: $clean", exists)
                .onSuccess { _snackbarEvents.tryEmit("Reply sent to @${peer.username}") }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(friendlyFirestoreMessage(err, "Could not send reply."))
                }
        }
    }

    fun notifyMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    fun findUser(userId: String): UserProfile? =
        if (userId == currentUserId) currentUserProfile.value
        else allUsers.value.firstOrNull { it.effectiveId == userId }

    override fun onCleared() {
        super.onCleared()
        commentsJob?.cancel()
        messagesJob?.cancel()
    }

    private companion object {
        const val TAG = "VibeVM"
    }
}
