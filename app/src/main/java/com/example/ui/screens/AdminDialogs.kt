package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.CollectionType
import com.example.data.DevotionalCollection
import com.example.data.MusicCategory
import com.example.data.NotificationType
import com.example.data.Song

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SongEditorDialog(
    initial: Song?,
    categories: List<MusicCategory>,
    onDismiss: () -> Unit,
    onSave: (Song) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var artist by remember { mutableStateOf(initial?.artist.orEmpty()) }
    var album by remember { mutableStateOf(initial?.album.orEmpty()) }
    var language by remember { mutableStateOf(initial?.language ?: "Sanskrit") }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var coverUrl by remember { mutableStateOf(initial?.coverImageUrl.orEmpty()) }
    var audioUrl by remember { mutableStateOf(initial?.audioUrl.orEmpty()) }
    var storagePath by remember { mutableStateOf(initial?.audioStoragePath.orEmpty()) }
    var durationStr by remember { mutableStateOf(initial?.durationSeconds?.toString() ?: "0") }
    var releaseDate by remember { mutableStateOf(initial?.releaseDate.orEmpty()) }
    var lyrics by remember { mutableStateOf(initial?.lyrics.orEmpty()) }
    var selectedCats by remember {
        mutableStateOf(
            initial?.categoryIds?.toSet()
                ?: categories.firstOrNull()?.id?.let { setOf(it) }
                ?: emptySet(),
        )
    }
    var isFeatured by remember { mutableStateOf(initial?.isFeatured ?: false) }
    var isDaily by remember { mutableStateOf(initial?.isDailySong ?: false) }
    var isActive by remember { mutableStateOf(initial?.isActive ?: true) }
    var artworkKey by remember { mutableStateOf(initial?.artworkKey ?: "hero") }

    val languages = listOf("Sanskrit", "Kannada", "Hindi", "Telugu", "Tamil", "English", "Instrumental")
    val artworks = listOf("hero", "temple", "bhajan", "mandala")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add New Song / Stotra" else "Edit Song") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Song Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Singer / Artist *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = album, onValueChange = { album = it }, label = { Text("Album Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = audioUrl, onValueChange = { audioUrl = it }, label = { Text("Streaming Audio URL (HTTPS MP3/WAV)") }, modifier = Modifier.fillMaxWidth())
                Text(
                    "Tip: Leave Audio URL blank to create a clearly labeled lyrics-preview entry. Once Firebase Cloud Storage is enabled, paste its download URL here.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(value = storagePath, onValueChange = { storagePath = it }, label = { Text("Storage Path (optional, e.g. audio/id.mp3)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = coverUrl, onValueChange = { coverUrl = it }, label = { Text("Cover Image URL (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = durationStr, onValueChange = { durationStr = it.filter { c -> c.isDigit() } }, label = { Text("Duration (seconds)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = releaseDate, onValueChange = { releaseDate = it }, label = { Text("Release Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(value = lyrics, onValueChange = { lyrics = it }, label = { Text("Lyrics / Stotra (Unicode; optional [mm:ss] sync)") }, modifier = Modifier.fillMaxWidth(), minLines = 4)

                Text("Language", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    languages.forEach { lang ->
                        FilterChip(selected = language == lang, onClick = { language = lang }, label = { Text(lang) })
                    }
                }

                Text("Fallback Artwork", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    artworks.forEach { key ->
                        FilterChip(selected = artworkKey == key, onClick = { artworkKey = key }, label = { Text(key) })
                    }
                }

                Text("Categories * (${selectedCats.size} selected)", style = MaterialTheme.typography.labelLarge)
                categories.forEach { cat ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = cat.id in selectedCats,
                            onCheckedChange = { checked ->
                                selectedCats = if (checked) selectedCats + cat.id else selectedCats - cat.id
                            },
                        )
                        Text(cat.name, style = MaterialTheme.typography.bodySmall)
                    }
                }

                SwitchRow("Featured", isFeatured) { isFeatured = it }
                SwitchRow("Song of the Day", isDaily) { isDaily = it }
                SwitchRow("Active (visible to users)", isActive) { isActive = it }
            }
        },
        confirmButton = {
            Button(
                enabled = title.trim().isNotEmpty() && artist.trim().isNotEmpty() && selectedCats.isNotEmpty(),
                onClick = {
                    onSave(
                        (initial ?: Song()).copy(
                            title = title.trim(),
                            artist = artist.trim(),
                            album = album.trim(),
                            categoryIds = selectedCats.toList(),
                            language = language,
                            description = description.trim(),
                            coverImageUrl = coverUrl.trim(),
                            artworkKey = artworkKey,
                            audioUrl = audioUrl.trim(),
                            audioStoragePath = storagePath.trim(),
                            durationSeconds = durationStr.toLongOrNull() ?: 0L,
                            releaseDate = releaseDate.trim(),
                            lyrics = lyrics,
                            isFeatured = isFeatured,
                            isDailySong = isDaily,
                            isActive = isActive,
                            isDemoPreview = audioUrl.trim().isBlank(),
                        ),
                    )
                },
            ) { Text("Save Song") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    initial: MusicCategory?,
    onDismiss: () -> Unit,
    onSave: (MusicCategory) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var language by remember { mutableStateOf(initial?.language ?: "Multi-Language") }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl.orEmpty()) }
    var artworkKey by remember { mutableStateOf(initial?.artworkKey ?: "temple") }
    var orderStr by remember { mutableStateOf(initial?.displayOrder?.toString() ?: "10") }
    var isActive by remember { mutableStateOf(initial?.isActive ?: true) }
    val artworks = listOf("temple", "bhajan", "hero", "mandala")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Create Category" else "Edit Category") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Language") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = orderStr, onValueChange = { orderStr = it.filter { c -> c.isDigit() } }, label = { Text("Display Order") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Fallback Artwork", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    artworks.forEach { key ->
                        FilterChip(selected = artworkKey == key, onClick = { artworkKey = key }, label = { Text(key) })
                    }
                }
                SwitchRow("Active (visible to users)", isActive) { isActive = it }
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().isNotEmpty(),
                onClick = {
                    onSave(
                        (initial ?: MusicCategory()).copy(
                            name = name.trim(),
                            description = desc.trim(),
                            language = language.trim().ifBlank { "Multi-Language" },
                            imageUrl = imageUrl.trim(),
                            artworkKey = artworkKey,
                            displayOrder = orderStr.toLongOrNull() ?: 0L,
                            isActive = isActive,
                        ),
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollectionEditorDialog(
    initial: DevotionalCollection?,
    songs: List<Song>,
    onDismiss: () -> Unit,
    onSave: (DevotionalCollection) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var type by remember { mutableStateOf(initial?.type ?: CollectionType.FESTIVAL.name) }
    var festivalName by remember { mutableStateOf(initial?.festivalName.orEmpty()) }
    var coverUrl by remember { mutableStateOf(initial?.coverImageUrl.orEmpty()) }
    var orderStr by remember { mutableStateOf(initial?.displayOrder?.toString() ?: "1") }
    var isPublished by remember { mutableStateOf(initial?.isPublished ?: true) }
    var selectedSongIds by remember { mutableStateOf(initial?.songIds?.toSet() ?: emptySet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Create Collection" else "Edit Collection") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Collection Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = type == CollectionType.FESTIVAL.name, onClick = { type = CollectionType.FESTIVAL.name }, label = { Text("Festival") })
                    FilterChip(selected = type == CollectionType.FEATURED.name, onClick = { type = CollectionType.FEATURED.name }, label = { Text("Featured") })
                }
                OutlinedTextField(value = festivalName, onValueChange = { festivalName = it }, label = { Text("Festival Name (e.g. Diwali)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = coverUrl, onValueChange = { coverUrl = it }, label = { Text("Cover Image URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = orderStr, onValueChange = { orderStr = it.filter { c -> c.isDigit() } }, label = { Text("Display Order") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                SwitchRow("Published", isPublished) { isPublished = it }
                Text("Songs (${selectedSongIds.size} selected)", style = MaterialTheme.typography.labelLarge)
                songs.forEach { song ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = song.id in selectedSongIds,
                            onCheckedChange = { checked ->
                                selectedSongIds = if (checked) selectedSongIds + song.id else selectedSongIds - song.id
                            },
                        )
                        Text(song.title, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.trim().isNotEmpty(),
                onClick = {
                    onSave(
                        (initial ?: DevotionalCollection()).copy(
                            title = title.trim(),
                            description = desc.trim(),
                            type = type,
                            festivalName = festivalName.trim(),
                            coverImageUrl = coverUrl.trim(),
                            songIds = selectedSongIds.toList(),
                            isPublished = isPublished,
                            displayOrder = orderStr.toLongOrNull() ?: 0L,
                        ),
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SendNotificationDialog(
    onDismiss: () -> Unit,
    onSend: (String, String, NotificationType, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(NotificationType.ANNOUNCEMENT) }
    var audience by remember { mutableStateOf("ALL") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send Announcement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message *") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NotificationType.entries.forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.name) })
                    }
                }
                OutlinedTextField(value = audience, onValueChange = { audience = it }, label = { Text("Audience (ALL or language)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = title.trim().isNotEmpty() && message.trim().isNotEmpty(),
                onClick = { onSend(title, message, type, audience) },
            ) { Text("Send") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
