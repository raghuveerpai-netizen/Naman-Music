package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MusicCategory
import com.example.data.Song
import com.example.data.formatDurationMs
import com.example.data.parseLyrics
import com.example.player.PlaybackState
import com.example.player.RepeatModeState
import com.example.ui.components.DevotionalArtworkImage
import com.example.ui.components.OrnamentalGoldDivider
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamMutedOnDark
import com.example.ui.theme.CreamOnDark
import com.example.ui.theme.DeepTempleMaroon
import com.example.ui.theme.DevanagariSerifFont
import com.example.ui.theme.SaffronBright

@Composable
fun FullPlayerScreen(
    playbackState: PlaybackState,
    categories: List<MusicCategory>,
    isFavorite: Boolean,
    onClose: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSleepTimerSelect: (Int?) -> Unit,
    onFavoriteClick: () -> Unit,
    onOpenLyrics: (Song) -> Unit,
    onAddToPlaylistClick: (Song) -> Unit,
    onRemoveFromQueue: (String) -> Unit,
    onSelectQueueSong: (Song) -> Unit,
    onDismissError: () -> Unit,
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val song = playbackState.currentSong ?: return
    val catLabel = remember(song, categories) {
        categories.filter { it.id in song.categoryIds }.joinToString(", ") { it.name }.ifBlank { song.language }
    }

    var showSleepDialog by remember { mutableStateOf(false) }
    var showQueueDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepTempleMaroon),
    ) {
        DevotionalArtworkImage(
            imageUrl = song.coverImageUrl,
            artworkKey = "mandala",
            contentDescription = "Player background",
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepTempleMaroon.copy(alpha = 0.72f),
                            DeepTempleMaroon.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("player_close_button")) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Minimize player", tint = ChampagneGold, modifier = Modifier.size(30.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("NOW PLAYING", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp), color = AntiqueGold)
                    Text(catLabel, style = MaterialTheme.typography.labelMedium, color = CreamOnDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Listening to \"${song.title}\" by ${song.artist} on Naman Music (भक्ति • संगीत • शांति).")
                        }
                        context.startActivity(Intent.createChooser(send, "Share Song"))
                    },
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Share song", tint = ChampagneGold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Cover Art
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .aspectRatio(1f),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(2.dp, AntiqueGold.copy(alpha = 0.8f)),
                shadowElevation = 18.dp,
            ) {
                DevotionalArtworkImage(
                    imageUrl = song.coverImageUrl,
                    artworkKey = song.artworkKey,
                    contentDescription = song.title,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            OrnamentalGoldDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // Song Metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = listOf(song.artist, song.album).filter { it.isNotBlank() }.joinToString(" • "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CreamMutedOnDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onFavoriteClick, modifier = Modifier.testTag("player_favorite_button")) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (isFavorite) SaffronBright else CreamOnDark,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            if (!playbackState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDismissError),
                ) {
                    Text(
                        text = playbackState.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamOnDark,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Seekbar
            val maxDur = playbackState.durationMs.coerceAtLeast(1L)
            Slider(
                value = playbackState.positionMs.coerceIn(0L, maxDur).toFloat(),
                onValueChange = { onSeek(it.toLong()) },
                valueRange = 0f..maxDur.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = SaffronBright,
                    activeTrackColor = SaffronBright,
                    inactiveTrackColor = AntiqueGold.copy(alpha = 0.25f),
                ),
                modifier = Modifier.fillMaxWidth().testTag("player_seek_slider"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatDurationMs(playbackState.positionMs), style = MaterialTheme.typography.labelSmall, color = CreamMutedOnDark)
                Text(formatDurationMs(playbackState.durationMs), style = MaterialTheme.typography.labelSmall, color = CreamMutedOnDark)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onToggleShuffle, modifier = Modifier.testTag("player_shuffle_button")) {
                    Icon(
                        Icons.Filled.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playbackState.shuffleEnabled) SaffronBright else CreamMutedOnDark,
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.testTag("player_prev_button")) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous", tint = ChampagneGold, modifier = Modifier.size(34.dp))
                }
                Surface(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePlay)
                        .testTag("player_play_pause_button"),
                    shape = CircleShape,
                    color = SaffronBright,
                    shadowElevation = 10.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (playbackState.isBuffering) {
                            CircularProgressIndicator(modifier = Modifier.size(30.dp), color = DeepTempleMaroon, strokeWidth = 3.dp)
                        } else {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                tint = DeepTempleMaroon,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                }
                IconButton(onClick = onNext, modifier = Modifier.testTag("player_next_button")) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next", tint = ChampagneGold, modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = onCycleRepeat, modifier = Modifier.testTag("player_repeat_button")) {
                    val icon = if (playbackState.repeatMode == RepeatModeState.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat
                    val active = playbackState.repeatMode != RepeatModeState.OFF
                    Icon(icon, contentDescription = "Repeat mode", tint = if (active) SaffronBright else CreamMutedOnDark)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Secondary Controls Row: Lyrics, Sleep Timer, Queue, Playlist
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                PlayerChipButton(
                    icon = Icons.Filled.MenuBook,
                    label = "Lyrics",
                    onClick = { onOpenLyrics(song) },
                )
                PlayerChipButton(
                    icon = Icons.Filled.Timer,
                    label = playbackState.sleepTimerMinutesRemaining?.let { "${it}m" } ?: "Sleep",
                    onClick = { showSleepDialog = true },
                )
                PlayerChipButton(
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    label = "Queue (${playbackState.queue.size})",
                    onClick = { showQueueDialog = true },
                )
                PlayerChipButton(
                    icon = Icons.Filled.FavoriteBorder,
                    label = "Playlist",
                    onClick = { onAddToPlaylistClick(song) },
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showSleepDialog) {
        val options = listOf(null to "Off", 15 to "15 minutes", 30 to "30 minutes", 45 to "45 minutes", 60 to "60 minutes")
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            title = { Text("Sleep Timer") },
            text = {
                Column {
                    options.forEach { (mins, label) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSleepTimerSelect(mins)
                                    showSleepDialog = false
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (playbackState.sleepTimerMinutesRemaining == mins) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else MaterialTheme.colorScheme.surface,
                        ) {
                            Text(label, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepDialog = false }) { Text("Close") }
            },
        )
    }

    if (showQueueDialog) {
        AlertDialog(
            onDismissRequest = { showQueueDialog = false },
            title = { Text("Up Next (${playbackState.queue.size})") },
            text = {
                LazyColumn(modifier = Modifier.height(260.dp)) {
                    itemsIndexed(playbackState.queue, key = { idx, item -> "${item.id}_$idx" }) { _, qSong ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectQueueSong(qSong)
                                    showQueueDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    qSong.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (qSong.id == song.id) FontWeight.Bold else FontWeight.Normal,
                                    ),
                                    color = if (qSong.id == song.id) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                                Text(qSong.artist, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (playbackState.queue.size > 1) {
                                IconButton(onClick = { onRemoveFromQueue(qSong.id) }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove from queue", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showQueueDialog = false }) { Text("Done") }
            },
        )
    }
}

@Composable
private fun PlayerChipButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = label, tint = ChampagneGold, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = CreamOnDark)
    }
}

@Composable
fun LyricsScreen(
    song: Song,
    playbackPositionMs: Long,
    isCurrentSong: Boolean,
    onBack: () -> Unit,
    onPlayClick: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val lines = remember(song.lyrics) { parseLyrics(song.lyrics) }
    val activeIndex = remember(lines, playbackPositionMs, isCurrentSong) {
        if (!isCurrentSong || lines.none { it.timestampMs != null }) -1
        else lines.indexOfLast { (it.timestampMs ?: Long.MAX_VALUE) <= playbackPositionMs }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepTempleMaroon)
            .safeDrawingPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("lyrics_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(song.title, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${song.language} • ${song.artist}", style = MaterialTheme.typography.labelSmall, color = CreamMutedOnDark)
            }
            if (song.isPlayable) {
                IconButton(onClick = onPlayClick) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play song", tint = SaffronBright)
                }
            }
        }
        OrnamentalGoldDivider(modifier = Modifier.padding(horizontal = 24.dp))

        if (!song.isPlayable) {
            Surface(
                color = SaffronBright.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
            ) {
                Text(
                    "Preview Metadata Only — Audio file has not yet been uploaded. Administrators can attach an MP3 URL from the Admin Console.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    modifier = Modifier.padding(10.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (lines.isEmpty()) {
                item {
                    Text(
                        "No lyrics or stotra text added for this song yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = CreamMutedOnDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                itemsIndexed(lines) { index, line ->
                    val isActive = index == activeIndex
                    Text(
                        text = line.text,
                        fontFamily = DevanagariSerifFont,
                        fontSize = if (isActive) 22.sp else 18.sp,
                        lineHeight = if (isActive) 32.sp else 28.sp,
                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isActive) SaffronBright else CreamOnDark.copy(alpha = if (activeIndex >= 0) 0.68f else 0.94f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
