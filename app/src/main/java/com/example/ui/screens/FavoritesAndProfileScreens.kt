package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.ListeningHistoryEntry
import com.example.data.NotificationItem
import com.example.data.Song
import com.example.data.UserPlaylist
import com.example.data.UserProfile
import com.example.data.formatDuration
import com.example.ui.components.EmptyDevotionalState
import com.example.ui.components.SongRowCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamMutedOnDark
import com.example.ui.theme.CreamOnDark
import com.example.ui.theme.DeepTempleMaroon
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.KumkumMaroon
import com.example.ui.theme.SacredCrimson
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.SaffronBright

@Composable
fun FavoritesAndPlaylistsScreen(
    songs: List<Song>,
    favoriteIds: Set<String>,
    playlists: List<UserPlaylist>,
    currentSongId: String?,
    onPlaySong: (Song, List<Song>) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onLyricsClick: (Song) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onRemoveFromPlaylist: (UserPlaylist, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onAddToPlaylistClick: (Song) -> Unit,
    bottomPadding: Dp,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var expandedPlaylistId by remember { mutableStateOf<String?>(null) }

    val favoriteSongs = remember(songs, favoriteIds) { songs.filter { it.id in favoriteIds } }
    val songsById = remember(songs) { songs.associateBy { it.id } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Surface(color = DeepTempleMaroon, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("My Sanctuary", style = MaterialTheme.typography.headlineLarge, color = ChampagneGold)
                        Text(
                            "${favoriteSongs.size} favorites • ${playlists.size} playlists",
                            style = MaterialTheme.typography.bodySmall,
                            color = CreamMutedOnDark,
                        )
                    }
                    Button(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronBright,
                            contentColor = DeepTempleMaroon,
                        ),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("create_playlist_button"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Playlist")
                    }
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Favorites (${favoriteSongs.size})") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Playlists (${playlists.size})") })
        }

        if (selectedTab == 0) {
            if (favoriteSongs.isEmpty()) {
                EmptyDevotionalState(
                    title = "No Favorites Yet",
                    subtitle = "Tap the heart icon on any devotional song, stotra, or bhajan to save it here.",
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, bottomPadding + 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(favoriteSongs, key = { it.id }) { song ->
                        SongRowCard(
                            song = song,
                            isFavorite = true,
                            isCurrentlyPlaying = song.id == currentSongId,
                            onPlayClick = { onPlaySong(song, favoriteSongs) },
                            onFavoriteClick = { onFavoriteClick(song.id) },
                            onLyricsClick = { onLyricsClick(song) },
                            onAddToPlaylistClick = { onAddToPlaylistClick(song) },
                        )
                    }
                }
            }
        } else {
            if (playlists.isEmpty()) {
                EmptyDevotionalState(
                    title = "No Personal Playlists",
                    subtitle = "Create a morning pooja, evening aarti, or meditation playlist.",
                    action = {
                        Button(onClick = { showCreateDialog = true }) {
                            Text("Create First Playlist")
                        }
                    },
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, bottomPadding + 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(playlists, key = { it.id }) { pl ->
                        val isExpanded = expandedPlaylistId == pl.id
                        val plSongs = pl.songIds.mapNotNull { songsById[it] }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, GoldHairline),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedPlaylistId = if (isExpanded) null else pl.id
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        modifier = Modifier.size(44.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.QueueMusic,
                                                contentDescription = null,
                                                tint = ChampagneGold,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${plSongs.size} songs" + if (pl.description.isNotBlank()) " • ${pl.description}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete playlist", tint = SacredCrimson)
                                    }
                                }
                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    if (plSongs.isEmpty()) {
                                        Text(
                                            "No songs yet. Tap the playlist icon on any song to add it here.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    } else {
                                        plSongs.forEach { song ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { onPlaySong(song, plSongs) }
                                                    .padding(vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(song.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                                                    Text(song.artist, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                IconButton(onClick = { onRemoveFromPlaylist(pl, song.id) }) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Remove from playlist", modifier = Modifier.size(18.dp))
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
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Personal Playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Playlist Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("playlist_name_input"),
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = name.trim().isNotEmpty(),
                    onClick = {
                        onCreatePlaylist(name, desc)
                        showCreateDialog = false
                    },
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    history: List<ListeningHistoryEntry>,
    notifications: List<NotificationItem>,
    songs: List<Song>,
    onUpdateProfile: (String, String) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    bottomPadding: Dp,
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    val songsById = remember(songs) { songs.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                color = DeepTempleMaroon,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        modifier = Modifier.size(74.dp),
                        shape = CircleShape,
                        color = KumkumMaroon,
                        border = BorderStroke(2.dp, AntiqueGold),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = "User profile avatar",
                                tint = ChampagneGold,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = profile?.fullName?.ifBlank { "Devotee" } ?: "Devotee",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold,
                    )
                    Text(
                        text = profile?.email.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = CreamMutedOnDark,
                    )
                    if (!profile?.mobile.isNullOrBlank()) {
                        Text(
                            text = profile?.mobile.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamMutedOnDark,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = SaffronBright.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                        ) {
                            Text(
                                text = "Role: ${if (isAdmin) "ADMIN" else "USER"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            color = CreamOnDark.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = "Listened: ${formatDuration(profile?.totalListeningSeconds ?: 0L)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamOnDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isAdmin) {
                    Button(
                        onClick = onOpenAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("profile_admin_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronBright,
                            contentColor = DeepTempleMaroon,
                        ),
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Admin Console", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }

                ProfileActionRow(
                    icon = Icons.Filled.Edit,
                    title = "Edit Profile & Mobile Number",
                    subtitle = "Update full name and contact number",
                    onClick = { showEditDialog = true },
                )
                ProfileActionRow(
                    icon = Icons.Filled.Notifications,
                    title = "Devotional Announcements (${notifications.size})",
                    subtitle = "New songs, categories, festival collections",
                    onClick = { showNotificationsSheet = true },
                )
                ProfileActionRow(
                    icon = Icons.Filled.Share,
                    title = "Share Naman Music",
                    subtitle = "Invite family & friends to listen free",
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Listen to bhajans, stotras, mantras & aartis free on Naman Music (भक्ति • संगीत • शांति).",
                            )
                        }
                        context.startActivity(Intent.createChooser(send, "Share Naman Music"))
                    },
                )
            }
        }

        // Listening History
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = SacredSaffron, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Listening History", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (history.isEmpty()) {
                    Text(
                        "Play a song to start tracking your listening journey.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    history.take(8).forEach { entry ->
                        val song = songsById[entry.songId]
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable(enabled = song != null) {
                                    song?.let { onPlaySong(it, songs) }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GoldHairline),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.songTitle.ifBlank { entry.songId }, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(entry.artist, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = formatDuration(entry.listeningDurationSeconds),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SacredSaffron,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sign Out & Account Deletion
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out")
                }
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_button"),
                ) {
                    Text("Delete My Account Data", color = SacredCrimson)
                }
            }
        }
    }

    if (showEditDialog) {
        var fullName by remember { mutableStateOf(profile?.fullName.orEmpty()) }
        var mobile by remember { mutableStateOf(profile?.mobile.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Update Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it },
                        label = { Text("Mobile Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = fullName.trim().isNotEmpty(),
                    onClick = {
                        onUpdateProfile(fullName, mobile)
                        showEditDialog = false
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showNotificationsSheet) {
        AlertDialog(
            onDismissRequest = { showNotificationsSheet = false },
            title = { Text("Announcements & Updates") },
            text = {
                if (notifications.isEmpty()) {
                    Text("No announcements right now.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        notifications.take(10).forEach { n ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall)
                                    Text(n.message, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "${n.type} • Audience: ${n.targetAudience}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SacredSaffron,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showNotificationsSheet = false }) { Text("Close") }
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account Data?") },
            text = { Text("This permanently deletes your profile, favorites, playlists, and listening history from Firestore and signs you out.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = SacredCrimson),
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                ) { Text("Delete Permanently") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ProfileActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldHairline),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = DeepTempleMaroon, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
