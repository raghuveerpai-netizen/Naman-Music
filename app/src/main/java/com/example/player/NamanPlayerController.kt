package com.example.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.Song
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RepeatModeState { OFF, ALL, ONE }

data class PlaybackState(
    val currentSong: Song? = null,
    val queue: List<Song> = emptyList(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeState = RepeatModeState.OFF,
    val sleepTimerMinutesRemaining: Int? = null,
    val errorMessage: String? = null,
    val sessionAccumulatedSeconds: Long = 0L,
)

class NamanPlayerController(
    context: Context,
    private val onSongStarted: (Song) -> Unit = {},
    private val onListeningChunk: (Song, Long) -> Unit = { _, _ -> },
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var sleepDeadlineMs: Long? = null
    private var trackedSeconds = 0L
    private var pendingPlayAction: (() -> Unit)? = null

    init {
        connectController()
    }

    private fun connectController() {
        val token = SessionToken(appContext, ComponentName(appContext, NamanPlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    val controller = future.get()
                    mediaController = controller
                    controller.addListener(playerListener)
                    pendingPlayAction?.invoke()
                    pendingPlayAction = null
                } catch (e: Exception) {
                    _state.update { it.copy(errorMessage = e.localizedMessage ?: "Audio engine unavailable.") }
                }
            },
            ContextCompat.getMainExecutor(appContext),
        )
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) startProgressLoop() else stopProgressLoop()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            _state.update { it.copy(isBuffering = buffering) }
            if (playbackState == Player.STATE_READY) {
                val dur = mediaController?.duration?.takeIf { it > 0L } ?: 0L
                _state.update { it.copy(durationMs = dur, errorMessage = null) }
            }
            if (playbackState == Player.STATE_ENDED) {
                flushListeningChunk()
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val songId = mediaItem?.mediaId ?: return
            val matched = _state.value.queue.firstOrNull { it.id == songId } ?: return
            if (_state.value.currentSong?.id != matched.id) {
                flushListeningChunk()
                _state.update {
                    it.copy(
                        currentSong = matched,
                        positionMs = 0L,
                        durationMs = (matched.durationSeconds * 1000L).coerceAtLeast(0L),
                        errorMessage = null,
                    )
                }
                onSongStarted(matched)
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val friendly = when (error.errorCode) {
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
                -> "Network interruption while streaming audio. Please check your connection and retry."
                else -> "Unable to play this audio source. Verify the audio file URL is valid and accessible."
            }
            _state.update { it.copy(isPlaying = false, isBuffering = false, errorMessage = friendly) }
        }
    }

    fun playSong(song: Song, queue: List<Song> = listOf(song)) {
        if (!song.isPlayable) {
            _state.update {
                it.copy(
                    errorMessage = "Audio file not yet uploaded for \"${song.title}\". You can still read the lyrics below.",
                )
            }
            return
        }
        val playableQueue = queue.filter { it.isPlayable }.ifEmpty { listOf(song) }
        val startIndex = playableQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)

        flushListeningChunk()
        _state.update {
            it.copy(
                currentSong = song,
                queue = playableQueue,
                positionMs = 0L,
                durationMs = (song.durationSeconds * 1000L).coerceAtLeast(0L),
                isBuffering = true,
                errorMessage = null,
            )
        }

        val action = {
            val controller = mediaController
            if (controller != null) {
                val items = playableQueue.map { toMediaItem(it) }
                controller.setMediaItems(items, startIndex, 0L)
                controller.prepare()
                controller.play()
                onSongStarted(song)
            }
        }
        if (mediaController != null) action() else pendingPlayAction = action
    }

    fun addToQueue(song: Song) {
        if (!song.isPlayable) return
        val existing = _state.value.queue
        if (existing.any { it.id == song.id }) return
        _state.update { it.copy(queue = existing + song) }
        mediaController?.addMediaItem(toMediaItem(song))
    }

    fun removeFromQueue(songId: String) {
        val idx = _state.value.queue.indexOfFirst { it.id == songId }
        if (idx < 0) return
        if (_state.value.queue.size <= 1) return
        val updated = _state.value.queue.toMutableList().apply { removeAt(idx) }
        _state.update { it.copy(queue = updated) }
        mediaController?.removeMediaItem(idx)
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
            flushListeningChunk()
        } else {
            if (controller.playbackState == Player.STATE_IDLE && _state.value.currentSong != null) {
                controller.prepare()
            }
            controller.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceAtLeast(0L)
        mediaController?.seekTo(clamped)
        _state.update { it.copy(positionMs = clamped) }
    }

    fun skipNext() {
        mediaController?.let {
            if (it.hasNextMediaItem()) it.seekToNextMediaItem()
            else if (it.mediaItemCount > 0) it.seekTo(0, 0L)
        }
    }

    fun skipPrevious() {
        mediaController?.let {
            if (it.currentPosition > 3000L) it.seekTo(0L)
            else if (it.hasPreviousMediaItem()) it.seekToPreviousMediaItem()
        }
    }

    fun toggleShuffle() {
        val next = !_state.value.shuffleEnabled
        mediaController?.shuffleModeEnabled = next
        _state.update { it.copy(shuffleEnabled = next) }
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatModeState.OFF -> RepeatModeState.ALL
            RepeatModeState.ALL -> RepeatModeState.ONE
            RepeatModeState.ONE -> RepeatModeState.OFF
        }
        mediaController?.repeatMode = when (next) {
            RepeatModeState.OFF -> Player.REPEAT_MODE_OFF
            RepeatModeState.ALL -> Player.REPEAT_MODE_ALL
            RepeatModeState.ONE -> Player.REPEAT_MODE_ONE
        }
        _state.update { it.copy(repeatMode = next) }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            sleepDeadlineMs = null
            _state.update { it.copy(sleepTimerMinutesRemaining = null) }
            return
        }
        sleepDeadlineMs = System.currentTimeMillis() + minutes * 60_000L
        _state.update { it.copy(sleepTimerMinutesRemaining = minutes) }
        sleepTimerJob = scope.launch {
            while (true) {
                val deadline = sleepDeadlineMs ?: break
                val remainingMs = deadline - System.currentTimeMillis()
                if (remainingMs <= 0L) {
                    mediaController?.pause()
                    flushListeningChunk()
                    sleepDeadlineMs = null
                    _state.update { it.copy(sleepTimerMinutesRemaining = null, isPlaying = false) }
                    break
                }
                val minsLeft = ((remainingMs + 59_999L) / 60_000L).toInt()
                _state.update { it.copy(sleepTimerMinutesRemaining = minsLeft) }
                delay(5000L)
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun stopAndClear() {
        flushListeningChunk()
        sleepTimerJob?.cancel()
        sleepDeadlineMs = null
        mediaController?.stop()
        mediaController?.clearMediaItems()
        _state.value = PlaybackState()
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val controller = mediaController ?: break
                val pos = controller.currentPosition.coerceAtLeast(0L)
                val dur = controller.duration.takeIf { it > 0L } ?: _state.value.durationMs
                if (controller.isPlaying) {
                    trackedSeconds += 1L
                    if (trackedSeconds >= 15L) {
                        flushListeningChunk()
                    }
                }
                _state.update {
                    it.copy(
                        positionMs = pos,
                        durationMs = dur,
                        sessionAccumulatedSeconds = trackedSeconds,
                    )
                }
                delay(500L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
    }

    private fun flushListeningChunk() {
        val song = _state.value.currentSong
        if (song != null && trackedSeconds >= 3L) {
            onListeningChunk(song, trackedSeconds)
        }
        trackedSeconds = 0L
    }

    private fun toMediaItem(song: Song): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .setAlbumTitle(song.album)
            .apply {
                if (song.coverImageUrl.isNotBlank()) {
                    setArtworkUri(Uri.parse(song.coverImageUrl))
                }
            }
            .build()
        return MediaItem.Builder()
            .setMediaId(song.id)
            .setUri(Uri.parse(song.audioUrl))
            .setMediaMetadata(metadata)
            .build()
    }

    fun release() {
        flushListeningChunk()
        progressJob?.cancel()
        sleepTimerJob?.cancel()
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        mediaController = null
    }
}
