package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Song
import com.example.data.formatDuration
import com.example.player.PlaybackState
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamMutedOnDark
import com.example.ui.theme.CreamOnDark
import com.example.ui.theme.DeepTempleMaroon
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.KumkumMaroon
import com.example.ui.theme.SacredGreen
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.SaffronSoft
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@DrawableRes
fun resolveArtworkDrawable(key: String?): Int = when (key?.lowercase()) {
    "temple" -> R.drawable.img_cat_temple
    "bhajan" -> R.drawable.img_cat_bhajan
    "mandala" -> R.drawable.img_splash_mandala
    "logo" -> R.drawable.img_naman_logo
    else -> R.drawable.img_daily_hero
}

@Composable
fun DevotionalArtworkImage(
    imageUrl: String,
    artworkKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val fallbackRes = resolveArtworkDrawable(artworkKey)
    val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null
    val model: Any = if (imageUrl.isNotBlank()) imageUrl else fallbackRes
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = painterResource(fallbackRes),
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun OrnamentalGoldDivider(
    modifier: Modifier = Modifier,
    color: Color = AntiqueGold.copy(alpha = 0.65f),
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp),
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, color, Color.Transparent),
            ),
            start = Offset(0f, midY),
            end = Offset(midX - 18f, midY),
            strokeWidth = 2f,
        )
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, color, Color.Transparent),
            ),
            start = Offset(midX + 18f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 2f,
        )
        // Center temple diamond
        drawCircle(color = color, radius = 4.5f, center = Offset(midX, midY))
        drawCircle(color = color, radius = 9f, center = Offset(midX, midY), style = Stroke(width = 1.5f))
    }
}

@Composable
fun SubtleMandalaOverlay(
    modifier: Modifier = Modifier,
    tint: Color = AntiqueGold.copy(alpha = 0.14f),
    rings: Int = 4,
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxR = minOf(size.width, size.height) * 0.48f
        for (i in 1..rings) {
            val r = maxR * (i.toFloat() / rings.toFloat())
            drawCircle(color = tint, radius = r, center = center, style = Stroke(width = 1.5f))
            val petals = 8 + i * 4
            for (p in 0 until petals) {
                val angle = (2.0 * PI * p) / petals
                val px = center.x + (r * cos(angle)).toFloat()
                val py = center.y + (r * sin(angle)).toFloat()
                drawCircle(color = tint, radius = 3f, center = Offset(px, py))
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(SacredSaffron),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = SacredSaffron,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
fun SongRowCard(
    song: Song,
    isFavorite: Boolean,
    isCurrentlyPlaying: Boolean,
    onPlayClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onLyricsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAddToPlaylistClick: (() -> Unit)? = null,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPlayClick)
            .testTag("song_card_${song.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentlyPlaying) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            } else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            width = if (isCurrentlyPlaying) 1.5.dp else 1.dp,
            color = if (isCurrentlyPlaying) SacredSaffron else GoldHairline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                DevotionalArtworkImage(
                    imageUrl = song.coverImageUrl,
                    artworkKey = song.artworkKey,
                    contentDescription = song.title,
                    modifier = Modifier.fillMaxSize(),
                )
                if (isCurrentlyPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DeepTempleMaroon.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Playing",
                            tint = ChampagneGold,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = if (song.isPlayable) SacredGreen.copy(alpha = 0.14f) else SaffronSoft,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = if (song.isPlayable) {
                                if (song.durationSeconds > 0L) formatDuration(song.durationSeconds) else "Stream"
                            } else "Lyrics Preview",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (song.isPlayable) SacredGreen else KumkumMaroon,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = song.language,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (song.lyrics.isNotBlank()) {
                IconButton(onClick = onLyricsClick, modifier = Modifier.testTag("lyrics_btn_${song.id}")) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = "Read lyrics",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (onAddToPlaylistClick != null) {
                IconButton(onClick = onAddToPlaylistClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = "Add to playlist",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            IconButton(onClick = onFavoriteClick, modifier = Modifier.testTag("fav_btn_${song.id}")) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = if (isFavorite) SacredSaffron else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    playbackState: PlaybackState,
    onExpand: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = playbackState.currentSong ?: return
    val progress = if (playbackState.durationMs > 0L) {
        (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onExpand)
            .testTag("mini_player_bar"),
        color = DeepTempleMaroon,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
        shadowElevation = 8.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DevotionalArtworkImage(
                    imageUrl = song.coverImageUrl,
                    artworkKey = song.artworkKey,
                    contentDescription = song.title,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CreamOnDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildString {
                            append(song.artist)
                            playbackState.sleepTimerMinutesRemaining?.let { append(" • Sleep ${it}m") }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamMutedOnDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier.testTag("mini_player_toggle"),
                ) {
                    if (playbackState.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = ChampagneGold,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SaffronBright),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                tint = DeepTempleMaroon,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
                IconButton(onClick = onNext, modifier = Modifier.testTag("mini_player_next")) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next song",
                        tint = ChampagneGold,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = SaffronBright,
                trackColor = AntiqueGold.copy(alpha = 0.18f),
            )
        }
    }
}

@Composable
fun EmptyDevotionalState(
    title: String,
    subtitle: String,
    iconSize: Dp = 56.dp,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(iconSize + 24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center,
        ) {
            DevotionalArtworkImage(
                imageUrl = "",
                artworkKey = "logo",
                contentDescription = title,
                modifier = Modifier
                    .size(iconSize)
                    .clip(CircleShape),
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(16.dp))
            action()
        }
    }
}
