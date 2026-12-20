package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class VibeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun isSafeId(value: String): Boolean =
        value.isNotEmpty() && value.length <= 128 && value.matches(Regex("^[a-zA-Z0-9_\\-]+$"))

    private fun <T> Flow<T>.logStreamError(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- STREAMS ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) snapshot.toObject(UserProfile::class.java, est) else null
                }
                .logStreamError(uid, OperationType.GET, path)
        )
    }

    fun observeDiscoverableUsers(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, est) }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observePosts(): Flow<List<VibePost>> = flow {
        val uid = requireUserId()
        val path = "posts"
        emitAll(
            db.collection("posts")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VibePost::class.java, est)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeStories(): Flow<List<VibeStory>> = flow {
        val uid = requireUserId()
        val path = "stories"
        emitAll(
            db.collection("stories")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VibeStory::class.java, est)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeComments(postId: String): Flow<List<VibeComment>> = flow {
        val uid = requireUserId()
        val path = "posts/$postId/comments"
        emitAll(
            db.collection("posts").document(postId).collection("comments")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VibeComment::class.java, est)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeLikedPostIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/liked"
        emitAll(
            db.collection("users").document(userId).collection("liked")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeSavedPostIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/saved"
        emitAll(
            db.collection("users").document(userId).collection("saved")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeFollowingIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/following"
        emitAll(
            db.collection("users").document(userId).collection("following")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeNotifications(userId: String): Flow<List<VibeNotification>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VibeNotification::class.java, est)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeConversations(userId: String): Flow<List<VibeConversation>> = flow {
        val uid = requireUserId()
        val path = "conversations"
        emitAll(
            db.collection("conversations")
                .whereArrayContains("participantIds", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VibeConversation::class.java, est)
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeMessages(convId: String, userId: String): Flow<List<VibeMessage>> = flow {
        val uid = requireUserId()
        val path = "conversations/$convId/messages"
        emitAll(
            db.collection("conversations").document(convId).collection("messages")
                .whereArrayContains("participantIds", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VibeMessage::class.java, est)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logStreamError(uid, OperationType.LIST, path)
        )
    }

    // --- MUTATIONS ---

    suspend fun ensureUserProfile(): Result<Pair<UserProfile, Boolean>> {
        var path = "users/unknown"
        return try {
            val user = auth.currentUser ?: error("User not authenticated.")
            val uid = user.uid
            require(isSafeId(uid)) { "Invalid user identifier." }
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, est)
                if (existing != null) return Result.success(existing to false)
            }

            val rawName = user.displayName?.trim().orEmpty()
            val displayName = rawName.ifBlank { "VIBE Creator" }.take(50)
            val handleBase = (rawName.ifBlank { user.email?.substringBefore("@") ?: "vibe" })
                .lowercase()
                .replace(Regex("[^a-z0-9._]"), "")
                .take(22)
                .ifBlank { "vibeuser" }
            val username = if (handleBase.length < 3) "${handleBase}_vibe" else handleBase
            val photoUrl = user.photoUrl?.toString()?.take(600).orEmpty()

            val publicPayload = buildMap<String, Any> {
                put("userId", uid)
                put("username", username)
                put("displayName", displayName)
                put("bio", "Living in the midnight feed ✨")
                if (photoUrl.isNotBlank()) put("avatarUrl", photoUrl)
                put("avatarPreset", "magenta")
                put("discoverable", true)
                put("verified", false)
                put("followersCount", 0L)
                put("followingCount", 0L)
                put("postsCount", 0L)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            val privatePayload = buildMap<String, Any> {
                put("userId", uid)
                val email = user.email?.trim().orEmpty().take(160)
                if (email.isNotBlank()) put("email", email)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            val batch = db.batch()
            batch.set(docRef, publicPayload)
            batch.set(docRef.collection("private").document("account"), privatePayload)
            batch.commit().await()

            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    username = username,
                    displayName = displayName,
                    bio = "Living in the midnight feed ✨",
                    avatarUrl = photoUrl,
                    avatarPreset = "magenta",
                    discoverable = true,
                    verified = false,
                ) to true
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        username: String,
        bio: String,
        avatarPreset: String,
        avatarUrl: String?,
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val cleanDisplay = displayName.trim().take(50)
            val cleanHandle = username.trim().lowercase().replace(Regex("[^a-z0-9._]"), "").take(30)
            val cleanBio = bio.trim().take(220)
            require(cleanDisplay.isNotBlank()) { "Display name cannot be empty." }
            require(cleanHandle.length >= 2) { "Username must be at least 2 characters." }

            val updates = buildMap<String, Any> {
                put("displayName", cleanDisplay)
                put("username", cleanHandle)
                put("bio", cleanBio)
                put("avatarPreset", avatarPreset.take(60))
                if (!avatarUrl.isNullOrBlank()) {
                    put("avatarUrl", avatarUrl.take(600))
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createPost(
        author: UserProfile,
        caption: String,
        location: String,
        mediaType: MediaKind,
        mediaPreset: String,
        mediaUri: String,
        audioTitle: String,
    ): Result<String> {
        val postId = "p_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "posts/$postId"
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim().take(500)
            val payload = buildMap<String, Any> {
                put("authorId", uid)
                put("authorName", author.displayName.ifBlank { "VIBE Creator" }.take(50))
                put("authorHandle", author.username.ifBlank { "vibeuser" }.take(32))
                if (author.avatarUrl.isNotBlank()) put("authorAvatarUrl", author.avatarUrl.take(600))
                put("authorAvatarPreset", author.avatarPreset.ifBlank { "magenta" }.take(60))
                put("caption", cleanCaption)
                if (location.isNotBlank()) put("location", location.trim().take(80))
                put("mediaType", mediaType.name)
                put("mediaPreset", mediaPreset.ifBlank { "cyber_city" }.take(60))
                if (mediaUri.isNotBlank()) put("mediaUri", mediaUri.take(600))
                if (audioTitle.isNotBlank()) put("audioTitle", audioTitle.trim().take(80))
                put("visibility", "public")
                put("likesCount", 0L)
                put("commentsCount", 0L)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            val batch = db.batch()
            batch.set(db.collection("posts").document(postId), payload)
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "postsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(postId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val path = "posts/$postId"
        return try {
            val uid = requireUserId()
            require(isSafeId(postId)) { "Invalid post ID." }
            val batch = db.batch()
            batch.delete(db.collection("posts").document(postId))
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "postsCount" to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createStory(
        author: UserProfile,
        caption: String,
        mediaPreset: String,
        mediaUri: String,
    ): Result<String> {
        val storyId = "st_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "stories/$storyId"
        return try {
            val uid = requireUserId()
            val payload = buildMap<String, Any> {
                put("authorId", uid)
                put("authorName", author.displayName.ifBlank { "You" }.take(50))
                put("authorHandle", author.username.ifBlank { "vibeuser" }.take(32))
                put("authorAvatarPreset", author.avatarPreset.ifBlank { "magenta" }.take(60))
                put("mediaPreset", mediaPreset.ifBlank { "cyber_city" }.take(60))
                if (mediaUri.isNotBlank()) put("mediaUri", mediaUri.take(600))
                put("caption", caption.trim().take(140))
                put("visibility", "public")
                put("createdAt", FieldValue.serverTimestamp())
            }
            db.collection("stories").document(storyId).set(payload).await()
            Result.success(storyId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikePost(
        post: VibePost,
        actor: UserProfile,
        currentlyLiked: Boolean,
    ): Result<Unit> {
        val path = "posts/${post.id}/likes"
        return try {
            val uid = requireUserId()
            require(isSafeId(post.id)) { "Invalid post ID." }
            val postRef = db.collection("posts").document(post.id)
            val likeRef = postRef.collection("likes").document(uid)
            val userLikedRef = db.collection("users").document(uid).collection("liked").document(post.id)

            val batch = db.batch()
            if (currentlyLiked) {
                batch.delete(likeRef)
                batch.delete(userLikedRef)
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                batch.set(
                    userLikedRef,
                    mapOf(
                        "userId" to uid,
                        "postId" to post.id,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                if (post.authorId != uid && isSafeId(post.authorId) && !post.authorId.startsWith("showcase_")) {
                    val notifId = "nl_${post.id}_${uid}".take(120)
                    batch.set(
                        db.collection("users").document(post.authorId)
                            .collection("notifications").document(notifId),
                        mapOf(
                            "recipientId" to post.authorId,
                            "actorId" to uid,
                            "actorName" to actor.displayName.ifBlank { "Someone" }.take(50),
                            "actorHandle" to actor.username.ifBlank { "vibeuser" }.take(32),
                            "type" to NotificationKind.LIKE.name,
                            "summary" to "liked your ${if (post.kind == MediaKind.REEL) "reel" else "post"}",
                            "targetId" to post.id,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSavePost(postId: String, currentlySaved: Boolean): Result<Unit> {
        var path = "users/unknown/saved/$postId"
        return try {
            val uid = requireUserId()
            require(isSafeId(postId)) { "Invalid post ID." }
            path = "users/$uid/saved/$postId"
            val ref = db.collection("users").document(uid).collection("saved").document(postId)
            if (currentlySaved) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "postId" to postId,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        post: VibePost,
        actor: UserProfile,
        text: String,
    ): Result<Unit> {
        val commentId = "c_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "posts/${post.id}/comments/$commentId"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(300)
            require(cleanText.isNotEmpty()) { "Comment cannot be empty." }
            require(isSafeId(post.id)) { "Invalid post ID." }

            val postRef = db.collection("posts").document(post.id)
            val batch = db.batch()
            batch.set(
                postRef.collection("comments").document(commentId),
                mapOf(
                    "postId" to post.id,
                    "authorId" to uid,
                    "authorName" to actor.displayName.ifBlank { "VIBE Creator" }.take(50),
                    "authorHandle" to actor.username.ifBlank { "vibeuser" }.take(32),
                    "authorAvatarPreset" to actor.avatarPreset.ifBlank { "magenta" }.take(60),
                    "text" to cleanText,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                postRef,
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (post.authorId != uid && isSafeId(post.authorId) && !post.authorId.startsWith("showcase_")) {
                val notifId = "nc_${commentId}".take(120)
                batch.set(
                    db.collection("users").document(post.authorId)
                        .collection("notifications").document(notifId),
                    mapOf(
                        "recipientId" to post.authorId,
                        "actorId" to uid,
                        "actorName" to actor.displayName.ifBlank { "Someone" }.take(50),
                        "actorHandle" to actor.username.ifBlank { "vibeuser" }.take(32),
                        "type" to NotificationKind.COMMENT.name,
                        "summary" to "commented: ${cleanText.take(60)}",
                        "targetId" to post.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFollow(
        actor: UserProfile,
        target: UserProfile,
        currentlyFollowing: Boolean,
    ): Result<Unit> {
        val targetUid = target.effectiveId
        var path = "users/unknown/following/$targetUid"
        return try {
            val uid = requireUserId()
            require(isSafeId(targetUid)) { "Invalid target user ID." }
            if (uid == targetUid) return Result.success(Unit)
            path = "users/$uid/following/$targetUid"
            val isRealUser = !targetUid.startsWith("showcase_")

            val batch = db.batch()
            val followRef = db.collection("users").document(uid).collection("following").document(targetUid)
            val selfRef = db.collection("users").document(uid)
            val delta = if (currentlyFollowing) -1L else 1L

            if (currentlyFollowing) {
                batch.delete(followRef)
            } else {
                batch.set(
                    followRef,
                    mapOf(
                        "followerId" to uid,
                        "targetUserId" to targetUid,
                        "targetHandle" to target.username.take(32),
                        "targetName" to target.displayName.take(50),
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.update(
                selfRef,
                mapOf(
                    "followingCount" to FieldValue.increment(delta),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (isRealUser) {
                batch.update(
                    db.collection("users").document(targetUid),
                    mapOf(
                        "followersCount" to FieldValue.increment(delta),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                if (!currentlyFollowing) {
                    val notifId = "nf_${uid}".take(120)
                    batch.set(
                        db.collection("users").document(targetUid)
                            .collection("notifications").document(notifId),
                        mapOf(
                            "recipientId" to targetUid,
                            "actorId" to uid,
                            "actorName" to actor.displayName.ifBlank { "Someone" }.take(50),
                            "actorHandle" to actor.username.ifBlank { "vibeuser" }.take(32),
                            "type" to NotificationKind.FOLLOW.name,
                            "summary" to "started following you",
                            "targetId" to uid,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        var path = "users/unknown/notifications/$notifId"
        return try {
            val uid = requireUserId()
            require(isSafeId(notifId)) { "Invalid notification ID." }
            path = "users/$uid/notifications/$notifId"
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .update(
                    mapOf(
                        "read" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        actor: UserProfile,
        other: UserProfile,
        text: String,
        conversationExists: Boolean,
    ): Result<String> {
        val otherUid = other.effectiveId
        var path = "conversations/unknown"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Message cannot be empty." }
            val convId = buildConversationId(uid, otherUid)
            require(isSafeId(convId)) { "Invalid conversation ID." }
            path = "conversations/$convId"

            val participants = listOf(uid, otherUid).sorted()
            val names = mapOf(
                uid to actor.displayName.ifBlank { "You" }.take(50),
                otherUid to other.displayName.ifBlank { "Creator" }.take(50),
            )
            val handles = mapOf(
                uid to actor.username.ifBlank { "vibeuser" }.take(32),
                otherUid to other.username.ifBlank { "creator" }.take(32),
            )

            val convRef = db.collection("conversations").document(convId)
            val msgId = "m_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val batch = db.batch()
            if (conversationExists) {
                batch.update(
                    convRef,
                    mapOf(
                        "participantNames" to names,
                        "participantHandles" to handles,
                        "lastMessage" to cleanText,
                        "lastSenderId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            } else {
                batch.set(
                    convRef,
                    mapOf(
                        "participantIds" to participants,
                        "participantNames" to names,
                        "participantHandles" to handles,
                        "lastMessage" to cleanText,
                        "lastSenderId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.set(
                convRef.collection("messages").document(msgId),
                mapOf(
                    "participantIds" to participants,
                    "senderId" to uid,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (!otherUid.startsWith("showcase_") && otherUid != uid && isSafeId(otherUid)) {
                val notifId = "nm_${msgId}".take(120)
                batch.set(
                    db.collection("users").document(otherUid)
                        .collection("notifications").document(notifId),
                    mapOf(
                        "recipientId" to otherUid,
                        "actorId" to uid,
                        "actorName" to actor.displayName.ifBlank { "Someone" }.take(50),
                        "actorHandle" to actor.username.ifBlank { "vibeuser" }.take(32),
                        "type" to NotificationKind.MESSAGE.name,
                        "summary" to "sent a message: ${cleanText.take(60)}",
                        "targetId" to convId,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(convId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
