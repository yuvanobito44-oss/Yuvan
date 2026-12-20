package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.VibeAmber
import com.example.ui.theme.VibeCoral
import com.example.ui.theme.VibeCyan
import com.example.ui.theme.VibeMagenta
import com.example.ui.theme.VibeMint
import com.example.ui.theme.VibeViolet
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale
import kotlin.math.abs

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MediaKind {
    PHOTO,
    REEL;

    companion object {
        fun fromRaw(raw: String?): MediaKind =
            entries.firstOrNull { it.name == raw } ?: PHOTO
    }
}

enum class NotificationKind {
    LIKE,
    COMMENT,
    FOLLOW,
    MESSAGE;

    companion object {
        fun fromRaw(raw: String?): NotificationKind =
            entries.firstOrNull { it.name == raw } ?: LIKE
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val avatarPreset: String = "magenta",
    val discoverable: Boolean = true,
    val verified: Boolean = false,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val postsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val effectiveId: String get() = userId.ifBlank { id }
}

@Keep
@IgnoreExtraProperties
data class VibePost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorAvatarUrl: String = "",
    val authorAvatarPreset: String = "magenta",
    val caption: String = "",
    val location: String = "",
    val mediaType: String = MediaKind.PHOTO.name,
    val mediaPreset: String = "cyber_city",
    val mediaUri: String = "",
    val audioTitle: String = "",
    val visibility: String = "public",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val kind: MediaKind get() = MediaKind.fromRaw(mediaType)
    val isShowcase: Boolean get() = id.startsWith("showcase_")
}

@Keep
@IgnoreExtraProperties
data class VibeComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorAvatarPreset: String = "violet",
    val text: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VibeStory(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorAvatarPreset: String = "magenta",
    val mediaPreset: String = "cyber_city",
    val mediaUri: String = "",
    val caption: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val isShowcase: Boolean get() = id.startsWith("story_show_")
}

@Keep
@IgnoreExtraProperties
data class VibeFollow(
    @DocumentId val id: String = "",
    val followerId: String = "",
    val targetUserId: String = "",
    val targetHandle: String = "",
    val targetName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VibeConversation(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantHandles: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun otherUserId(myUid: String): String =
        participantIds.firstOrNull { it != myUid } ?: myUid

    fun otherDisplayName(myUid: String): String {
        val other = otherUserId(myUid)
        return participantNames[other].orEmpty().ifBlank { "VIBE Creator" }
    }

    fun otherHandle(myUid: String): String {
        val other = otherUserId(myUid)
        return participantHandles[other].orEmpty().ifBlank { "creator" }
    }
}

@Keep
@IgnoreExtraProperties
data class VibeMessage(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val senderId: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VibeNotification(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val actorHandle: String = "",
    val type: String = NotificationKind.LIKE.name,
    val summary: String = "",
    val targetId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val kind: NotificationKind get() = NotificationKind.fromRaw(type)
}

object VibeMediaPresets {
    val mediaKeys: List<String> = listOf("cyber_city", "studio", "horizon", "auth_hero")
    val avatarKeys: List<String> = listOf("magenta", "violet", "cyan", "coral", "mint", "amber")

    @DrawableRes
    fun drawableForMedia(key: String): Int = when (key) {
        "studio" -> R.drawable.img_feed_studio
        "horizon" -> R.drawable.img_feed_horizon
        "auth_hero" -> R.drawable.img_auth_hero
        else -> R.drawable.img_feed_cyber_city
    }

    fun labelForMedia(key: String): String = when (key) {
        "cyber_city" -> "Neon Rain"
        "studio" -> "Night Loft"
        "horizon" -> "Stage Glow"
        "auth_hero" -> "Skyline"
        else -> "Midnight"
    }

    fun colorsForAvatar(key: String): Pair<Color, Color> = when (key) {
        "violet" -> VibeViolet to VibeCyan
        "cyan" -> VibeCyan to Color(0xFF3B82F6)
        "coral" -> VibeCoral to VibeMagenta
        "mint" -> VibeMint to VibeCyan
        "amber" -> VibeAmber to VibeCoral
        else -> VibeMagenta to VibeViolet
    }
}

fun formatTimeAgo(timestamp: Timestamp?): String {
    val ts = timestamp ?: return "now"
    val diffSec = abs((System.currentTimeMillis() - ts.toDate().time) / 1000L)
    return when {
        diffSec < 60L -> "now"
        diffSec < 3600L -> "${diffSec / 60L}m"
        diffSec < 86400L -> "${diffSec / 3600L}h"
        diffSec < 604800L -> "${diffSec / 86400L}d"
        else -> "${diffSec / 604800L}w"
    }
}

fun formatCount(count: Long): String = when {
    count >= 1_000_000L -> String.format(Locale.ROOT, "%.1fM", count / 1_000_000.0).replace(".0", "")
    count >= 1_000L -> String.format(Locale.ROOT, "%.1fK", count / 1_000.0).replace(".0", "")
    else -> count.toString()
}

fun buildConversationId(uidA: String, uidB: String): String =
    listOf(uidA, uidB).sorted().joinToString("_")
