package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BOOTSTRAP_ADMIN_EMAIL
import com.example.data.DevotionalCollection
import com.example.data.ListeningHistoryEntry
import com.example.data.MusicCategory
import com.example.data.NamanRepository
import com.example.data.NotificationItem
import com.example.data.NotificationType
import com.example.data.Song
import com.example.data.UiState
import com.example.data.UserPlaylist
import com.example.data.UserProfile
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NamanViewModel(
    private val repository: NamanRepository,
    val currentUserId: String,
    initialUserEmail: String,
) : ViewModel() {

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            if (user != null && user.uid == currentUserId) {
                repository.ensureUserProfile(user).onFailure { err ->
                    _message.value = friendlyFirestoreMessage(err)
                }
            }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(tag: String, initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w("NamanVM", "Stream error in $tag", root)
                emit(UiState.Error(friendlyFirestoreMessage(root)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = initial,
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiStateFlow("userProfile")

    private val isAdminFlow: Flow<Boolean> = userProfile
        .map { state ->
            val profile = (state as? UiState.Success)?.data
            profile?.isAdminRole == true ||
                initialUserEmail.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
        }
        .distinctUntilChanged()

    val isAdmin: StateFlow<Boolean> = isAdminFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = initialUserEmail.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true),
    )

    val categories: StateFlow<UiState<List<MusicCategory>>> =
        isAdminFlow.flatMapLatest { admin -> repository.observeCategories(includeInactive = admin) }
            .toUiStateFlow("categories")

    val songs: StateFlow<UiState<List<Song>>> =
        isAdminFlow.flatMapLatest { admin -> repository.observeSongs(includeInactive = admin) }
            .toUiStateFlow("songs")

    val collections: StateFlow<UiState<List<DevotionalCollection>>> =
        isAdminFlow.flatMapLatest { admin -> repository.observeCollections(includeUnpublished = admin) }
            .toUiStateFlow("collections")

    val favoriteIds: StateFlow<Set<String>> =
        repository.observeFavoriteIds(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(emptySet())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val playlists: StateFlow<UiState<List<UserPlaylist>>> =
        repository.observeUserPlaylists(currentUserId).toUiStateFlow("playlists")

    val listeningHistory: StateFlow<UiState<List<ListeningHistoryEntry>>> =
        repository.observeListeningHistory(currentUserId).toUiStateFlow("listeningHistory")

    val notifications: StateFlow<UiState<List<NotificationItem>>> =
        repository.observeNotifications().toUiStateFlow("notifications")

    val allUsers: StateFlow<UiState<List<UserProfile>>> =
        isAdminFlow.flatMapLatest { admin ->
            if (admin) repository.observeAllUsers() else flowOf(emptyList())
        }.toUiStateFlow("allUsers")

    fun clearMessage() {
        _message.value = null
    }

    fun showMessage(msg: String) {
        _message.value = msg
    }

    fun onSongStarted(song: Song) {
        viewModelScope.launch {
            if (song.id.isNotBlank()) {
                repository.incrementPlayCount(song.id)
            }
        }
    }

    fun onListeningChunk(song: Song, durationSeconds: Long) {
        viewModelScope.launch {
            if (song.id.isNotBlank() && durationSeconds >= 3L) {
                repository.recordListeningHistory(currentUserId, song, durationSeconds)
            }
        }
    }

    fun toggleFavorite(songId: String) {
        val currentlyFav = songId in favoriteIds.value
        viewModelScope.launch {
            repository.toggleFavorite(currentUserId, songId, currentlyFav)
                .onSuccess {
                    _message.value = if (currentlyFav) "Removed from Favorites" else "Added to Favorites"
                }
                .onFailure { _message.value = friendlyFirestoreMessage(it) }
        }
    }

    fun createPlaylist(name: String, description: String) {
        runMutation("Playlist \"$name\" created") {
            repository.createPlaylist(currentUserId, name, description)
        }
    }

    fun addSongToPlaylist(playlist: UserPlaylist, songId: String) {
        if (songId in playlist.songIds) {
            _message.value = "Already in ${playlist.name}"
            return
        }
        runMutation("Added to ${playlist.name}") {
            repository.updatePlaylistSongs(currentUserId, playlist.id, playlist.songIds + songId)
        }
    }

    fun removeSongFromPlaylist(playlist: UserPlaylist, songId: String) {
        runMutation("Removed from ${playlist.name}") {
            repository.updatePlaylistSongs(currentUserId, playlist.id, playlist.songIds - songId)
        }
    }

    fun deletePlaylist(playlistId: String) {
        runMutation("Playlist deleted") {
            repository.deletePlaylist(currentUserId, playlistId)
        }
    }

    fun updateProfile(fullName: String, mobile: String) {
        runMutation("Profile updated") {
            repository.updateOwnProfile(fullName, mobile)
        }
    }

    fun deleteAccount(onComplete: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteOwnProfileData()
                .onSuccess {
                    _isBusy.value = false
                    _message.value = "Account data removed."
                    onComplete()
                }
                .onFailure {
                    _isBusy.value = false
                    _message.value = friendlyFirestoreMessage(it)
                }
        }
    }

    // --- Admin Actions ---

    fun seedCatalog() {
        runMutation("21 sacred categories & sample catalog seeded!") {
            repository.seedInitialCatalog()
        }
    }

    fun saveCategory(category: MusicCategory) {
        runMutation("Category saved") { repository.saveCategory(category) }
    }

    fun deleteCategory(categoryId: String) {
        runMutation("Category deleted") { repository.deleteCategory(categoryId) }
    }

    fun saveSong(song: Song) {
        runMutation("Song saved") { repository.saveSong(song) }
    }

    fun setDailySong(songId: String) {
        val current = (songs.value as? UiState.Success)?.data.orEmpty()
        runMutation("Song of the Day updated") { repository.setDailySong(songId, current) }
    }

    fun deleteSong(songId: String) {
        runMutation("Song deleted") { repository.deleteSong(songId) }
    }

    fun saveCollection(collection: DevotionalCollection) {
        runMutation("Collection saved") { repository.saveCollection(collection) }
    }

    fun deleteCollection(collectionId: String) {
        runMutation("Collection deleted") { repository.deleteCollection(collectionId) }
    }

    fun updateUserStatus(userId: String, active: Boolean) {
        runMutation(if (active) "User activated" else "User deactivated") {
            repository.updateUserStatus(userId, active)
        }
    }

    fun sendNotification(title: String, message: String, type: NotificationType, audience: String) {
        runMutation("Announcement sent") {
            repository.sendNotification(title, message, type, audience)
        }
    }

    fun deleteNotification(notificationId: String) {
        runMutation("Notification removed") { repository.deleteNotification(notificationId) }
    }

    private fun runMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            block()
                .onSuccess { _message.value = successMessage }
                .onFailure { _message.value = friendlyFirestoreMessage(it) }
            _isBusy.value = false
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5000L
    }
}
