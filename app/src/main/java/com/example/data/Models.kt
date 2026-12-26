package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAP_ADMIN_EMAIL = "raghuveerpai@gmail.com"

enum class UserRole { USER, ADMIN }
enum class AccountStatus { ACTIVE, INACTIVE }
enum class CollectionType { FESTIVAL, FEATURED }
enum class NotificationType { SONG, CATEGORY, FESTIVAL, ANNOUNCEMENT }

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobile: String = "",
    val role: String = UserRole.USER.name,
    val accountStatus: String = AccountStatus.ACTIVE.name,
    val photoUrl: String = "",
    val totalListeningSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val firstName: String
        get() = fullName.trim().substringBefore(" ").ifBlank {
            email.substringBefore("@").ifBlank { "Devotee" }
        }

    val isAdminRole: Boolean
        get() = role == UserRole.ADMIN.name || email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)

    val isActiveAccount: Boolean
        get() = accountStatus != AccountStatus.INACTIVE.name
}

@Keep
@IgnoreExtraProperties
data class MusicCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val artworkKey: String = "temple",
    val language: String = "Multi-Language",
    @get:PropertyName("isActive") @PropertyName("isActive") val isActive: Boolean = true,
    val displayOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Song(
    @DocumentId val id: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val categoryIds: List<String> = emptyList(),
    val language: String = "Sanskrit",
    val description: String = "",
    val coverImageUrl: String = "",
    val artworkKey: String = "hero",
    val audioUrl: String = "",
    val audioStoragePath: String = "",
    val durationSeconds: Long = 0L,
    val lyrics: String = "",
    val releaseDate: String = "",
    val playCount: Long = 0L,
    @get:PropertyName("isFeatured") @PropertyName("isFeatured") val isFeatured: Boolean = false,
    @get:PropertyName("isDailySong") @PropertyName("isDailySong") val isDailySong: Boolean = false,
    @get:PropertyName("isActive") @PropertyName("isActive") val isActive: Boolean = true,
    @get:PropertyName("isDemoPreview") @PropertyName("isDemoPreview") val isDemoPreview: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val isPlayable: Boolean
        get() = audioUrl.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class DevotionalCollection(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val type: String = CollectionType.FEATURED.name,
    val festivalName: String = "",
    val coverImageUrl: String = "",
    val artworkKey: String = "temple",
    val songIds: List<String> = emptyList(),
    @get:PropertyName("isPublished") @PropertyName("isPublished") val isPublished: Boolean = true,
    val displayOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FavoriteEntry(
    @DocumentId val id: String = "",
    val songId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserPlaylist(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val songIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ListeningHistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val songId: String = "",
    val songTitle: String = "",
    val artist: String = "",
    val listeningDurationSeconds: Long = 0L,
    @ServerTimestamp val playedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = NotificationType.ANNOUNCEMENT.name,
    val targetAudience: String = "ALL",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class SyncedLyricLine(
    val timestampMs: Long?,
    val text: String,
)

fun parseLyrics(rawLyrics: String): List<SyncedLyricLine> {
    if (rawLyrics.isBlank()) return emptyList()
    val timestampRegex = Regex("^\\[(\\d{1,2}):(\\d{2})]\\s*(.*)$")
    return rawLyrics.lines().map { line ->
        val match = timestampRegex.matchEntire(line.trim())
        if (match != null) {
            val min = match.groupValues[1].toLongOrNull() ?: 0L
            val sec = match.groupValues[2].toLongOrNull() ?: 0L
            SyncedLyricLine(
                timestampMs = (min * 60L + sec) * 1000L,
                text = match.groupValues[3],
            )
        } else {
            SyncedLyricLine(timestampMs = null, text = line)
        }
    }
}

fun formatDuration(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return "%d:%02d".format(mins, secs)
}

fun formatDurationMs(ms: Long): String = formatDuration(ms / 1000L)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
