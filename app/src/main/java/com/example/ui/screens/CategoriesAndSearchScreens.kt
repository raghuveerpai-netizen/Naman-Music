package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.DevotionalCollection
import com.example.data.MusicCategory
import com.example.data.Song
import com.example.ui.components.DevotionalArtworkImage
import com.example.ui.components.EmptyDevotionalState
import com.example.ui.components.SongRowCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamMutedOnDark
import com.example.ui.theme.CreamOnDark
import com.example.ui.theme.DeepTempleMaroon
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.SaffronBright

@Composable
fun CategoriesScreen(
    categories: List<MusicCategory>,
    songs: List<Song>,
    onCategoryClick: (MusicCategory) -> Unit,
    bottomPadding: Dp,
) {
    var query by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("All") }
    val languages = remember(categories) {
        listOf("All") + categories.map { it.language }.distinct().sorted()
    }
    val filtered = remember(categories, query, selectedLang) {
        categories.filter { cat ->
            val matchQuery = query.isBlank() ||
                cat.name.contains(query, ignoreCase = true) ||
                cat.description.contains(query, ignoreCase = true)
            val matchLang = selectedLang == "All" || cat.language.equals(selectedLang, ignoreCase = true)
            matchQuery && matchLang
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Surface(color = DeepTempleMaroon, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = "Sacred Categories",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ChampagneGold,
                )
                Text(
                    text = "${categories.size} devotional collections curated for peace",
                    style = MaterialTheme.typography.bodySmall,
                    color = CreamMutedOnDark,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Filter categories…", color = CreamMutedOnDark) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ChampagneGold) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = CreamOnDark)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("categories_search_input"),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CreamOnDark,
                        unfocusedTextColor = CreamOnDark,
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.45f),
                    ),
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(languages) { lang ->
                FilterChip(
                    selected = selectedLang == lang,
                    onClick = { selectedLang = lang },
                    label = { Text(lang) },
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyDevotionalState(
                title = "No Categories Found",
                subtitle = "Try clearing your filter or ask an admin to add new categories.",
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomPadding + 16.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { cat ->
                    val count = songs.count { cat.id in it.categoryIds }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .clickable { onCategoryClick(cat) }
                            .testTag("category_tile_${cat.id}"),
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
                                            listOf(
                                                DeepTempleMaroon.copy(alpha = 0.12f),
                                                DeepTempleMaroon.copy(alpha = 0.90f),
                                            ),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp),
                            ) {
                                Text(
                                    text = "${cat.language} • $count items",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                )
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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

@Composable
fun CategoryDetailScreen(
    title: String,
    subtitle: String,
    artworkKey: String,
    imageUrl: String,
    songs: List<Song>,
    favoriteIds: Set<String>,
    currentSongId: String?,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onLyricsClick: (Song) -> Unit,
    onAddToPlaylistClick: (Song) -> Unit,
    bottomPadding: Dp,
) {
    BackHandler(onBack = onBack)
    var sortByPopular by remember { mutableStateOf(false) }
    val sorted = remember(songs, sortByPopular) {
        if (sortByPopular) songs.sortedByDescending { it.playCount } else songs
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = bottomPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
            ) {
                DevotionalArtworkImage(
                    imageUrl = imageUrl,
                    artworkKey = artworkKey,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(DeepTempleMaroon.copy(alpha = 0.55f), DeepTempleMaroon.copy(alpha = 0.92f)),
                            ),
                        ),
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ChampagneGold,
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = ChampagneGold,
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CreamMutedOnDark,
                            maxLines = 2,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val firstPlayable = sorted.firstOrNull { it.isPlayable }
                        if (firstPlayable != null) {
                            Button(
                                onClick = { onPlaySong(firstPlayable, sorted) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SaffronBright,
                                    contentColor = DeepTempleMaroon,
                                ),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play All")
                            }
                        }
                        Surface(
                            color = CreamOnDark.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.clickable { sortByPopular = !sortByPopular },
                        ) {
                            Text(
                                text = if (sortByPopular) "Sort: Popular" else "Sort: Newest",
                                style = MaterialTheme.typography.labelLarge,
                                color = CreamOnDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        }

        if (sorted.isEmpty()) {
            item {
                EmptyDevotionalState(
                    title = "No Songs Yet",
                    subtitle = "No devotional tracks have been added to this collection yet.",
                )
            }
        } else {
            items(sorted, key = { it.id }) { song ->
                SongRowCard(
                    song = song,
                    isFavorite = song.id in favoriteIds,
                    isCurrentlyPlaying = song.id == currentSongId,
                    onPlayClick = { onPlaySong(song, sorted) },
                    onFavoriteClick = { onFavoriteClick(song.id) },
                    onLyricsClick = { onLyricsClick(song) },
                    onAddToPlaylistClick = { onAddToPlaylistClick(song) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
fun SearchScreen(
    songs: List<Song>,
    categories: List<MusicCategory>,
    collections: List<DevotionalCollection>,
    favoriteIds: Set<String>,
    currentSongId: String?,
    onPlaySong: (Song, List<Song>) -> Unit,
    onCategoryClick: (MusicCategory) -> Unit,
    onCollectionClick: (DevotionalCollection) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onLyricsClick: (Song) -> Unit,
    onAddToPlaylistClick: (Song) -> Unit,
    bottomPadding: Dp,
) {
    var query by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("All") }
    val languages = remember(songs) {
        listOf("All") + songs.map { it.language }.distinct().sorted()
    }
    val matchedSongs = remember(songs, query, selectedLanguage) {
        songs.filter { song ->
            val matchLang = selectedLanguage == "All" || song.language.equals(selectedLanguage, ignoreCase = true)
            val matchQuery = query.isBlank() ||
                song.title.contains(query, ignoreCase = true) ||
                song.artist.contains(query, ignoreCase = true) ||
                song.album.contains(query, ignoreCase = true) ||
                song.lyrics.contains(query, ignoreCase = true)
            matchLang && matchQuery
        }
    }
    val matchedCategories = remember(categories, query) {
        if (query.isBlank()) emptyList()
        else categories.filter { it.name.contains(query, ignoreCase = true) }
    }
    val matchedCollections = remember(collections, query) {
        if (query.isBlank()) emptyList()
        else collections.filter {
            it.title.contains(query, ignoreCase = true) || it.festivalName.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Surface(color = DeepTempleMaroon, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ChampagneGold,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Songs, stotras, artists, lyrics…", color = CreamMutedOnDark) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ChampagneGold) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = CreamOnDark)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("global_search_input"),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CreamOnDark,
                        unfocusedTextColor = CreamOnDark,
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.45f),
                    ),
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(languages) { lang ->
                FilterChip(
                    selected = selectedLanguage == lang,
                    onClick = { selectedLanguage = lang },
                    label = { Text(lang) },
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomPadding + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (matchedCategories.isNotEmpty()) {
                item {
                    Text(
                        text = "Matching Categories",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matchedCategories, key = { it.id }) { cat ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.clickable { onCategoryClick(cat) },
                            ) {
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepTempleMaroon,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (matchedCollections.isNotEmpty()) {
                item {
                    Text(
                        text = "Festival & Featured Collections",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                items(matchedCollections, key = { it.id }) { col ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GoldHairline),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCollectionClick(col) },
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = col.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = col.festivalName.ifBlank { col.type },
                                style = MaterialTheme.typography.labelSmall,
                                color = SacredSaffron,
                            )
                        }
                    }
                }
            }

            if (matchedSongs.isEmpty()) {
                item {
                    EmptyDevotionalState(
                        title = "No Matches Found",
                        subtitle = "Try searching another bhajan, stotra, deity, or language.",
                    )
                }
            } else {
                items(matchedSongs, key = { it.id }) { song ->
                    SongRowCard(
                        song = song,
                        isFavorite = song.id in favoriteIds,
                        isCurrentlyPlaying = song.id == currentSongId,
                        onPlayClick = { onPlaySong(song, matchedSongs) },
                        onFavoriteClick = { onFavoriteClick(song.id) },
                        onLyricsClick = { onLyricsClick(song) },
                        onAddToPlaylistClick = { onAddToPlaylistClick(song) },
                    )
                }
            }
        }
    }
}
