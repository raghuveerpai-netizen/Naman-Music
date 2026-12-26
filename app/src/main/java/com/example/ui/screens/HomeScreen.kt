package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CollectionType
import com.example.data.DevotionalCollection
import com.example.data.ListeningHistoryEntry
import com.example.data.MusicCategory
import com.example.data.Song
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.DevotionalArtworkImage
import com.example.ui.components.EmptyDevotionalState
import com.example.ui.components.OrnamentalGoldDivider
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongRowCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamMutedOnDark
import com.example.ui.theme.CreamOnDark
import com.example.ui.theme.DeepTempleMaroon
import com.example.ui.theme.DevanagariSerifFont
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.KumkumMaroon
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.SaffronBright

@Composable
fun HomeScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    categoriesState: UiState<List<MusicCategory>>,
    songsState: UiState<List<Song>>,
    collectionsState: UiState<List<DevotionalCollection>>,
    historyState: UiState<List<ListeningHistoryEntry>>,
    favoriteIds: Set<String>,
    currentSongId: String?,
    notificationCount: Int,
    onSearchTap: () -> Unit,
    onNotificationsTap: () -> Unit,
    onAdminTap: () -> Unit,
    onSeedCatalog: () -> Unit,
    onCategoryClick: (MusicCategory) -> Unit,
    onCollectionClick: (DevotionalCollection) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onLyricsClick: (Song) -> Unit,
    onViewAllCategories: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
) {
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val songs = (songsState as? UiState.Success)?.data.orEmpty()
    val collections = (collectionsState as? UiState.Success)?.data.orEmpty()
    val history = (historyState as? UiState.Success)?.data.orEmpty()

    val dailySong = remember(songs) { songs.firstOrNull { it.isDailySong } ?: songs.firstOrNull() }
    val popularSongs = remember(songs) { songs.sortedByDescending { it.playCount }.take(5) }
    val recentSongs = remember(songs) { songs.take(5) }
    val recommendedSongs = remember(songs) {
        songs.filter { it.isFeatured }.ifEmpty { songs.take(4) }
    }
    val recentlyPlayedSongs = remember(history, songs) {
        val byId = songs.associateBy { it.id }
        history.mapNotNull { byId[it.songId] }.distinctBy { it.id }.take(5)
    }
    val festivals = remember(collections) { collections.filter { it.type == CollectionType.FESTIVAL.name } }
    val featuredCollections = remember(collections) { collections.filter { it.type != CollectionType.FESTIVAL.name } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = bottomPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Branded Maroon Header
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DeepTempleMaroon,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                shadowElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, AntiqueGold),
                            color = Color(0xFF350711),
                        ) {
                            DevotionalArtworkImage(
                                imageUrl = "",
                                artworkKey = "logo",
                                contentDescription = "Naman Music logo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp)
                                    .clip(CircleShape),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.brand_title),
                                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.6.sp),
                                color = ChampagneGold,
                                maxLines = 1,
                            )
                            Text(
                                text = stringResource(R.string.brand_tagline),
                                fontFamily = DevanagariSerifFont,
                                fontSize = 12.sp,
                                color = CreamMutedOnDark,
                            )
                        }
                        if (isAdmin) {
                            IconButton(
                                onClick = onAdminTap,
                                modifier = Modifier.testTag("home_admin_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Open Admin Console",
                                    tint = SaffronBright,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = onNotificationsTap,
                            modifier = Modifier.testTag("home_notifications_button"),
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(24.dp),
                                )
                                if (notificationCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .align(Alignment.TopEnd)
                                            .clip(CircleShape)
                                            .background(SaffronBright),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Namaste, ${profile?.firstName ?: "Devotee"} 🙏",
                        style = MaterialTheme.typography.titleLarge,
                        color = CreamOnDark,
                    )
                    Text(
                        text = "Free sacred music & stotras • No subscription ever",
                        style = MaterialTheme.typography.bodySmall,
                        color = CreamMutedOnDark,
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Search Bar Pill
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onSearchTap)
                            .testTag("home_search_bar"),
                        color = CreamOnDark.copy(alpha = 0.13f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = ChampagneGold,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CreamMutedOnDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Loading / Empty Admin Seed Banner
        if (songsState is UiState.Loading || categoriesState is UiState.Loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = KumkumMaroon)
                }
            }
        } else if (categories.isEmpty() && songs.isEmpty()) {
            item {
                EmptyDevotionalState(
                    title = "Welcome to Naman Music",
                    subtitle = if (isAdmin) {
                        "Your Firestore catalog is empty. Tap below to seed all 21 sacred categories, 7 festival collections, lyrics previews, and the built-in original Tanpura drone."
                    } else {
                        "The devotional music library is being prepared by the temple administrators. Please check back shortly."
                    },
                    action = if (isAdmin) {
                        {
                            Button(
                                onClick = onSeedCatalog,
                                colors = ButtonDefaults.buttonColors(containerColor = SacredSaffron),
                                modifier = Modifier.testTag("seed_catalog_button"),
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Seed 21 Categories & Sample Catalog")
                            }
                        }
                    } else null,
                )
            }
        }

        // Song of the Day Hero
        if (dailySong != null) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(title = stringResource(R.string.daily_devotional))
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clickable { onPlaySong(dailySong, songs) }
                            .testTag("daily_devotional_card"),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, AntiqueGold),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            DevotionalArtworkImage(
                                imageUrl = dailySong.coverImageUrl,
                                artworkKey = "hero",
                                contentDescription = dailySong.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                DeepTempleMaroon.copy(alpha = 0.94f),
                                                DeepTempleMaroon.copy(alpha = 0.72f),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Surface(
                                    color = SaffronBright,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = if (dailySong.isPlayable) "SONG OF THE DAY • LIVE AUDIO" else "SONG OF THE DAY • PREVIEW",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DeepTempleMaroon,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Column(modifier = Modifier.fillMaxWidth(0.72f)) {
                                    Text(
                                        text = dailySong.title,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = ChampagneGold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = dailySong.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CreamOnDark,
                                        maxLines = 1,
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onPlaySong(dailySong, songs) },
                                            shape = RoundedCornerShape(999.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = SaffronBright,
                                                contentColor = DeepTempleMaroon,
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (dailySong.isPlayable) "Play" else "Preview",
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                        }
                                        if (dailySong.lyrics.isNotBlank()) {
                                            Surface(
                                                color = CreamOnDark.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(999.dp),
                                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .clickable { onLyricsClick(dailySong) },
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Icon(Icons.Filled.MenuBook, contentDescription = "Lyrics", tint = ChampagneGold, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Lyrics", style = MaterialTheme.typography.labelMedium, color = CreamOnDark)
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
        }

        // Featured Categories Carousel
        if (categories.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(
                        title = stringResource(R.string.featured_categories),
                        actionLabel = "See All",
                        onActionClick = onViewAllCategories,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(categories.take(10), key = { it.id }) { cat ->
                            Card(
                                modifier = Modifier
                                    .width(148.dp)
                                    .height(132.dp)
                                    .clickable { onCategoryClick(cat) }
                                    .testTag("home_cat_${cat.id}"),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, GoldHairline),
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    DevotionalArtworkImage(
                                        imageUrl = cat.imageUrl,
                                        artworkKey = cat.artworkKey,
                                        contentDescription = cat.name,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, DeepTempleMaroon.copy(alpha = 0.88f)),
                                                ),
                                            ),
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp),
                                    ) {
                                        Text(
                                            text = cat.language,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold,
                                        )
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CreamOnDark,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Festival Specials
        if (festivals.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(
                        title = stringResource(R.string.festival_specials),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(festivals, key = { it.id }) { col ->
                            CollectionCard(col = col, onClick = { onCollectionClick(col) })
                        }
                    }
                }
            }
        }

        // Recently Played
        if (recentlyPlayedSongs.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = stringResource(R.string.recently_played))
                    recentlyPlayedSongs.forEach { song ->
                        SongRowCard(
                            song = song,
                            isFavorite = song.id in favoriteIds,
                            isCurrentlyPlaying = song.id == currentSongId,
                            onPlayClick = { onPlaySong(song, recentlyPlayedSongs) },
                            onFavoriteClick = { onFavoriteClick(song.id) },
                            onLyricsClick = { onLyricsClick(song) },
                        )
                    }
                }
            }
        }

        // Popular Devotional Songs
        if (popularSongs.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = stringResource(R.string.popular_songs))
                    popularSongs.forEach { song ->
                        SongRowCard(
                            song = song,
                            isFavorite = song.id in favoriteIds,
                            isCurrentlyPlaying = song.id == currentSongId,
                            onPlayClick = { onPlaySong(song, popularSongs) },
                            onFavoriteClick = { onFavoriteClick(song.id) },
                            onLyricsClick = { onLyricsClick(song) },
                        )
                    }
                }
            }
        }

        // Featured Collections (non-festival)
        if (featuredCollections.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(
                        title = stringResource(R.string.featured_collections),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(featuredCollections, key = { it.id }) { col ->
                            CollectionCard(col = col, onClick = { onCollectionClick(col) })
                        }
                    }
                }
            }
        }

        // Recently Added / Recommended
        if (recentSongs.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrnamentalGoldDivider()
                    SectionHeader(title = stringResource(R.string.recently_added))
                    recentSongs.forEach { song ->
                        SongRowCard(
                            song = song,
                            isFavorite = song.id in favoriteIds,
                            isCurrentlyPlaying = song.id == currentSongId,
                            onPlayClick = { onPlaySong(song, recentSongs) },
                            onFavoriteClick = { onFavoriteClick(song.id) },
                            onLyricsClick = { onLyricsClick(song) },
                        )
                    }
                }
            }
        }

        if (recommendedSongs.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = stringResource(R.string.recommended_songs))
                    recommendedSongs.forEach { song ->
                        SongRowCard(
                            song = song,
                            isFavorite = song.id in favoriteIds,
                            isCurrentlyPlaying = song.id == currentSongId,
                            onPlayClick = { onPlaySong(song, recommendedSongs) },
                            onFavoriteClick = { onFavoriteClick(song.id) },
                            onLyricsClick = { onLyricsClick(song) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionCard(
    col: DevotionalCollection,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .width(210.dp)
            .height(124.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            DevotionalArtworkImage(
                imageUrl = col.coverImageUrl,
                artworkKey = col.artworkKey,
                contentDescription = col.title,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(DeepTempleMaroon.copy(alpha = 0.2f), DeepTempleMaroon.copy(alpha = 0.9f)),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    color = SacredSaffron.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = col.festivalName.ifBlank { col.type },
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamOnDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Column {
                    Text(
                        text = col.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${col.songIds.size} sacred items",
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamMutedOnDark,
                    )
                }
            }
        }
    }
}
