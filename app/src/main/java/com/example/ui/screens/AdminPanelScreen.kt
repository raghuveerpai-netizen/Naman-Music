package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DevotionalCollection
import com.example.data.MusicCategory
import com.example.data.NotificationItem
import com.example.data.NotificationType
import com.example.data.Song
import com.example.data.UserProfile
import com.example.data.formatDuration
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamMutedOnDark
import com.example.ui.theme.DeepTempleMaroon
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.SacredCrimson
import com.example.ui.theme.SacredGreen
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.SaffronBright

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    users: List<UserProfile>,
    categories: List<MusicCategory>,
    songs: List<Song>,
    collections: List<DevotionalCollection>,
    notifications: List<NotificationItem>,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveSong: (Song) -> Unit,
    onDeleteSong: (String) -> Unit,
    onSetDailySong: (String) -> Unit,
    onSaveCategory: (MusicCategory) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveCollection: (DevotionalCollection) -> Unit,
    onDeleteCollection: (String) -> Unit,
    onUpdateUserStatus: (String, Boolean) -> Unit,
    onSendNotification: (String, String, NotificationType, String) -> Unit,
    onDeleteNotification: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    if (!isAdmin) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Access Restricted", style = MaterialTheme.typography.headlineLarge, color = SacredCrimson)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Only authorized administrator accounts can access the Naman Music Admin Console.")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack) { Text("Go Back") }
        }
        return
    }

    val tabs = listOf("Reports", "Songs", "Categories", "Collections", "Users", "Alerts")
    var activeTab by remember { mutableIntStateOf(0) }

    var editingSong by remember { mutableStateOf<Song?>(null) }
    var showSongDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<MusicCategory?>(null) }
    var showCatDialog by remember { mutableStateOf(false) }
    var editingCollection by remember { mutableStateOf<DevotionalCollection?>(null) }
    var showColDialog by remember { mutableStateOf(false) }
    var showNotifDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Surface(color = DeepTempleMaroon, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Admin Console", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
                    Text("Backend-verified RBAC • Firestore", style = MaterialTheme.typography.labelSmall, color = CreamMutedOnDark)
                }
                IconButton(
                    onClick = {
                        when (activeTab) {
                            1 -> { editingSong = null; showSongDialog = true }
                            2 -> { editingCategory = null; showCatDialog = true }
                            3 -> { editingCollection = null; showColDialog = true }
                            5 -> showNotifDialog = true
                        }
                    },
                ) {
                    if (activeTab in listOf(1, 2, 3, 5)) {
                        Icon(Icons.Filled.Add, contentDescription = "Add item", tint = SaffronBright)
                    }
                }
            }
        }

        ScrollableTabRow(selectedTabIndex = activeTab, edgePadding = 8.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = activeTab == idx, onClick = { activeTab = idx }, text = { Text(label) })
            }
        }

        when (activeTab) {
            0 -> AdminReportsTab(
                users = users,
                categories = categories,
                songs = songs,
                collections = collections,
                onSeedCatalog = onSeedCatalog,
            )
            1 -> AdminSongsTab(
                songs = songs,
                onAdd = { editingSong = null; showSongDialog = true },
                onEdit = { editingSong = it; showSongDialog = true },
                onSetDaily = onSetDailySong,
                onToggleActive = { s -> onSaveSong(s.copy(isActive = !s.isActive)) },
                onDelete = onDeleteSong,
            )
            2 -> AdminCategoriesTab(
                categories = categories,
                songs = songs,
                onAdd = { editingCategory = null; showCatDialog = true },
                onEdit = { editingCategory = it; showCatDialog = true },
                onToggleActive = { c -> onSaveCategory(c.copy(isActive = !c.isActive)) },
                onDelete = onDeleteCategory,
            )
            3 -> AdminCollectionsTab(
                collections = collections,
                onAdd = { editingCollection = null; showColDialog = true },
                onEdit = { editingCollection = it; showColDialog = true },
                onTogglePublished = { c -> onSaveCollection(c.copy(isPublished = !c.isPublished)) },
                onDelete = onDeleteCollection,
            )
            4 -> AdminUsersTab(users = users, onToggleStatus = onUpdateUserStatus)
            5 -> AdminAlertsTab(
                notifications = notifications,
                onSendNew = { showNotifDialog = true },
                onDelete = onDeleteNotification,
            )
        }
    }

    if (showSongDialog) {
        SongEditorDialog(
            initial = editingSong,
            categories = categories,
            onDismiss = { showSongDialog = false },
            onSave = {
                onSaveSong(it)
                showSongDialog = false
            },
        )
    }
    if (showCatDialog) {
        CategoryEditorDialog(
            initial = editingCategory,
            onDismiss = { showCatDialog = false },
            onSave = {
                onSaveCategory(it)
                showCatDialog = false
            },
        )
    }
    if (showColDialog) {
        CollectionEditorDialog(
            initial = editingCollection,
            songs = songs,
            onDismiss = { showColDialog = false },
            onSave = {
                onSaveCollection(it)
                showColDialog = false
            },
        )
    }
    if (showNotifDialog) {
        SendNotificationDialog(
            onDismiss = { showNotifDialog = false },
            onSend = { t, m, type, aud ->
                onSendNotification(t, m, type, aud)
                showNotifDialog = false
            },
        )
    }
}

@Composable
private fun AdminReportsTab(
    users: List<UserProfile>,
    categories: List<MusicCategory>,
    songs: List<Song>,
    collections: List<DevotionalCollection>,
    onSeedCatalog: () -> Unit,
) {
    val totalPlays = remember(songs) { songs.sumOf { it.playCount } }
    val totalListeningSec = remember(users) { users.sumOf { it.totalListeningSeconds } }
    val topSongs = remember(songs) { songs.sortedByDescending { it.playCount }.take(5) }
    val popularCategories = remember(categories, songs) {
        categories.map { cat ->
            val catSongs = songs.filter { cat.id in it.categoryIds }
            Triple(cat.name, catSongs.size, catSongs.sumOf { it.playCount })
        }.sortedByDescending { it.third }.take(5)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Users", users.size.toString(), Modifier.weight(1f))
                StatCard("Songs", songs.size.toString(), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Categories", categories.size.toString(), Modifier.weight(1f))
                StatCard("Total Plays", totalPlays.toString(), Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Collections", collections.size.toString(), Modifier.weight(1f))
                StatCard("Listen Time", formatDuration(totalListeningSec), Modifier.weight(1f))
            }
        }
        item {
            Button(
                onClick = onSeedCatalog,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SacredSaffron),
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Seed / Refresh 21 Categories & Demo Metadata")
            }
        }
        item {
            Text("Most Played Songs", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        items(topSongs, key = { it.id }) { s ->
            SimpleAdminRow(s.title, "${s.artist} • ${s.language}", "${s.playCount} plays")
        }
        item {
            Text("Most Popular Categories", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        items(popularCategories) { (name, count, plays) ->
            SimpleAdminRow(name, "$count songs", "$plays plays")
        }
        item {
            Text("Recently Registered Users", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        items(users.take(5), key = { it.uid.ifBlank { it.id } }) { u ->
            SimpleAdminRow(u.fullName, u.email, u.accountStatus)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineLarge, color = DeepTempleMaroon)
        }
    }
}

@Composable
private fun SimpleAdminRow(title: String, subtitle: String, badge: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldHairline),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text(badge, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SacredSaffron)
        }
    }
}

@Composable
private fun AdminSongsTab(
    songs: List<Song>,
    onAdd: () -> Unit,
    onEdit: (Song) -> Unit,
    onSetDaily: (String) -> Unit,
    onToggleActive: (Song) -> Unit,
    onDelete: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(songs, query) {
        songs.filter {
            query.isBlank() || it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true)
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text("Search songs…") }, singleLine = true, modifier = Modifier.weight(1f))
            Button(onClick = onAdd) { Text("Add") }
        }
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { s ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, GoldHairline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Text(
                                "${s.artist} • ${if (s.isPlayable) "Audio Ready" else "Metadata Only"} • ${s.playCount} plays",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (s.isPlayable) SacredGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onSetDaily(s.id) }) {
                            Icon(Icons.Filled.Star, contentDescription = "Set Song of the Day", tint = if (s.isDailySong) SaffronBright else GoldHairline)
                        }
                        Switch(checked = s.isActive, onCheckedChange = { onToggleActive(s) })
                        IconButton(onClick = { onEdit(s) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit song") }
                        IconButton(onClick = { onDelete(s.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete song", tint = SacredCrimson) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    categories: List<MusicCategory>,
    songs: List<Song>,
    onAdd: () -> Unit,
    onEdit: (MusicCategory) -> Unit,
    onToggleActive: (MusicCategory) -> Unit,
    onDelete: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Create Category")
        }
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories, key = { it.id }) { cat ->
                val count = songs.count { cat.id in it.categoryIds }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, GoldHairline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleSmall)
                            Text("${cat.language} • Order ${cat.displayOrder} • $count songs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = cat.isActive, onCheckedChange = { onToggleActive(cat) })
                        IconButton(onClick = { onEdit(cat) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit category") }
                        IconButton(onClick = { onDelete(cat.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete category", tint = SacredCrimson) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCollectionsTab(
    collections: List<DevotionalCollection>,
    onAdd: () -> Unit,
    onEdit: (DevotionalCollection) -> Unit,
    onTogglePublished: (DevotionalCollection) -> Unit,
    onDelete: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Create Festival / Featured Collection")
        }
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(collections, key = { it.id }) { col ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, GoldHairline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(col.title, style = MaterialTheme.typography.titleSmall)
                            Text("${col.type} • ${col.festivalName.ifBlank { "Curated" }} • ${col.songIds.size} songs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = col.isPublished, onCheckedChange = { onTogglePublished(col) })
                        IconButton(onClick = { onEdit(col) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit collection") }
                        IconButton(onClick = { onDelete(col.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete collection", tint = SacredCrimson) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    users: List<UserProfile>,
    onToggleStatus: (String, Boolean) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(users, query) {
        users.filter {
            query.isBlank() ||
                it.fullName.contains(query, ignoreCase = true) ||
                it.email.contains(query, ignoreCase = true) ||
                it.mobile.contains(query, ignoreCase = true)
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search name, email, or mobile…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.uid.ifBlank { it.id } }) { u ->
                val targetUid = u.uid.ifBlank { u.id }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, GoldHairline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${u.fullName} (${u.role})", style = MaterialTheme.typography.titleSmall)
                            Text(u.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Listened ${formatDuration(u.totalListeningSeconds)} • ${u.mobile.ifBlank { "No mobile" }}", style = MaterialTheme.typography.labelSmall, color = SacredSaffron)
                        }
                        Switch(checked = u.isActiveAccount, onCheckedChange = { onToggleStatus(targetUid, it) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAlertsTab(
    notifications: List<NotificationItem>,
    onSendNew: () -> Unit,
    onDelete: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Button(onClick = onSendNew, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Send Announcement")
        }
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notifications, key = { it.id }) { n ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, GoldHairline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(n.title, style = MaterialTheme.typography.titleSmall)
                            Text(n.message, style = MaterialTheme.typography.bodySmall)
                            Text("${n.type} • ${n.targetAudience}", style = MaterialTheme.typography.labelSmall, color = SacredSaffron)
                        }
                        IconButton(onClick = { onDelete(n.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete alert", tint = SacredCrimson) }
                    }
                }
            }
        }
    }
}
