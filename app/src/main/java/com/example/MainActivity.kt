package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.DevotionalCollection
import com.example.data.MusicCategory
import com.example.data.NamanRepository
import com.example.data.Song
import com.example.data.UiState
import com.example.player.NamanPlayerController
import com.example.ui.NamanViewModel
import com.example.ui.components.MiniPlayerBar
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.FavoritesAndPlaylistsScreen
import com.example.ui.screens.FullPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LyricsScreen
import com.example.ui.screens.NamanAuthScreen
import com.example.ui.screens.NamanSplashScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamMutedOnDark
import com.example.ui.theme.DeepTempleMaroon
import com.example.ui.theme.NamanMusicTheme
import com.example.ui.theme.SaffronBright
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    CATEGORIES("categories", "Categories", Icons.Filled.Category, Icons.Outlined.Category),
    SEARCH("search", "Search", Icons.Filled.Search, Icons.Outlined.Search),
    FAVORITES("favorites", "Favorites", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NamanMusicTheme {
                NamanAppRoot()
            }
        }
    }
}

@Composable
private fun NamanAppRoot() {
    var splashDone by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (!splashDone) {
        NamanSplashScreen(onFinished = { splashDone = true })
    } else if (currentUser == null) {
        NamanAuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val user = currentUser!!
        key(user.uid) {
            NamanAuthenticatedShell(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
            )
        }
    }
}

@Composable
private fun NamanAuthenticatedShell(
    currentUserId: String,
    userEmail: String,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: NamanViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                NamanViewModel(NamanRepository(db), currentUserId, userEmail)
            }
        },
    )

    val playerController = remember(currentUserId) {
        NamanPlayerController(
            context = context,
            onSongStarted = { song -> vm.onSongStarted(song) },
            onListeningChunk = { song, secs -> vm.onListeningChunk(song, secs) },
        )
    }
    DisposableEffect(playerController) {
        onDispose { playerController.release() }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }

    val profileState by vm.userProfile.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val categoriesState by vm.categories.collectAsStateWithLifecycle()
    val songsState by vm.songs.collectAsStateWithLifecycle()
    val collectionsState by vm.collections.collectAsStateWithLifecycle()
    val favoriteIds by vm.favoriteIds.collectAsStateWithLifecycle()
    val playlistsState by vm.playlists.collectAsStateWithLifecycle()
    val historyState by vm.listeningHistory.collectAsStateWithLifecycle()
    val notificationsState by vm.notifications.collectAsStateWithLifecycle()
    val allUsersState by vm.allUsers.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val playbackState by playerController.state.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val songs = (songsState as? UiState.Success)?.data.orEmpty()
    val collections = (collectionsState as? UiState.Success)?.data.orEmpty()
    val playlists = (playlistsState as? UiState.Success)?.data.orEmpty()
    val history = (historyState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val allUsers = (allUsersState as? UiState.Success)?.data.orEmpty()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var openedCategory by remember { mutableStateOf<MusicCategory?>(null) }
    var openedCollection by remember { mutableStateOf<DevotionalCollection?>(null) }
    var showAdmin by remember { mutableStateOf(false) }
    var showFullPlayer by remember { mutableStateOf(false) }
    var lyricsSong by remember { mutableStateOf<Song?>(null) }
    var playlistPickerSong by remember { mutableStateOf<Song?>(null) }

    LaunchedEffect(message) {
        val m = message
        if (!m.isNullOrBlank()) {
            snackbarHostState.showSnackbar(m)
            vm.clearMessage()
        }
    }

    val handlePlaySong: (Song, List<Song>) -> Unit = { song, queue ->
        if (!song.isPlayable) {
            if (song.lyrics.isNotBlank()) {
                lyricsSong = song
            }
            vm.showMessage("Preview metadata only — audio not yet uploaded by Admin.")
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            playerController.playSong(song, queue)
        }
    }

    val handleSignOut: () -> Unit = {
        playerController.stopAndClear()
        signOutUser(credentialManager, scope)
    }

    val handleDeleteAccount: () -> Unit = {
        playerController.stopAndClear()
        vm.deleteAccount {
            signOutUser(credentialManager, scope)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail && !showAdmin && openedCategory == null && openedCollection == null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            onExpand = { showFullPlayer = true },
                            onTogglePlay = { playerController.togglePlayPause() },
                            onNext = { playerController.skipNext() },
                        )
                        Surface(
                            color = DeepTempleMaroon,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            NavigationBar(
                                containerColor = DeepTempleMaroon,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                                contentDescription = tab.label,
                                            )
                                        },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = DeepTempleMaroon,
                                            selectedTextColor = ChampagneGold,
                                            indicatorColor = SaffronBright,
                                            unselectedIconColor = CreamMutedOnDark,
                                            unselectedTextColor = CreamMutedOnDark,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail && !showAdmin && openedCategory == null && openedCollection == null) {
                    NavigationRail(containerColor = DeepTempleMaroon) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                        contentDescription = tab.label,
                                        tint = if (selected) SaffronBright else CreamMutedOnDark,
                                    )
                                },
                                label = { Text(tab.label, color = ChampagneGold) },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    val activeCat = openedCategory
                    val activeCol = openedCollection
                    when {
                        showAdmin -> {
                            AdminPanelScreen(
                                isAdmin = isAdmin,
                                users = allUsers,
                                categories = categories,
                                songs = songs,
                                collections = collections,
                                notifications = notifications,
                                onBack = { showAdmin = false },
                                onSeedCatalog = { vm.seedCatalog() },
                                onSaveSong = { vm.saveSong(it) },
                                onDeleteSong = { vm.deleteSong(it) },
                                onSetDailySong = { vm.setDailySong(it) },
                                onSaveCategory = { vm.saveCategory(it) },
                                onDeleteCategory = { vm.deleteCategory(it) },
                                onSaveCollection = { vm.saveCollection(it) },
                                onDeleteCollection = { vm.deleteCollection(it) },
                                onUpdateUserStatus = { id, active -> vm.updateUserStatus(id, active) },
                                onSendNotification = { t, m, type, aud -> vm.sendNotification(t, m, type, aud) },
                                onDeleteNotification = { vm.deleteNotification(it) },
                            )
                        }
                        activeCat != null -> {
                            val catSongs = remember(songs, activeCat.id) {
                                songs.filter { activeCat.id in it.categoryIds }
                            }
                            CategoryDetailScreen(
                                title = activeCat.name,
                                subtitle = activeCat.description,
                                artworkKey = activeCat.artworkKey,
                                imageUrl = activeCat.imageUrl,
                                songs = catSongs,
                                favoriteIds = favoriteIds,
                                currentSongId = playbackState.currentSong?.id,
                                onBack = { openedCategory = null },
                                onPlaySong = handlePlaySong,
                                onFavoriteClick = { vm.toggleFavorite(it) },
                                onLyricsClick = { lyricsSong = it },
                                onAddToPlaylistClick = { playlistPickerSong = it },
                                bottomPadding = 16.dp,
                            )
                        }
                        activeCol != null -> {
                            val colSongs = remember(songs, activeCol.songIds) {
                                val map = songs.associateBy { it.id }
                                activeCol.songIds.mapNotNull { map[it] }
                            }
                            CategoryDetailScreen(
                                title = activeCol.title,
                                subtitle = activeCol.description,
                                artworkKey = activeCol.artworkKey,
                                imageUrl = activeCol.coverImageUrl,
                                songs = colSongs,
                                favoriteIds = favoriteIds,
                                currentSongId = playbackState.currentSong?.id,
                                onBack = { openedCollection = null },
                                onPlaySong = handlePlaySong,
                                onFavoriteClick = { vm.toggleFavorite(it) },
                                onLyricsClick = { lyricsSong = it },
                                onAddToPlaylistClick = { playlistPickerSong = it },
                                bottomPadding = 16.dp,
                            )
                        }
                        else -> when (currentTab) {
                            MainTab.HOME -> HomeScreen(
                                profile = profile,
                                isAdmin = isAdmin,
                                categoriesState = categoriesState,
                                songsState = songsState,
                                collectionsState = collectionsState,
                                historyState = historyState,
                                favoriteIds = favoriteIds,
                                currentSongId = playbackState.currentSong?.id,
                                notificationCount = notifications.size,
                                onSearchTap = { currentTab = MainTab.SEARCH },
                                onNotificationsTap = { currentTab = MainTab.PROFILE },
                                onAdminTap = { showAdmin = true },
                                onSeedCatalog = { vm.seedCatalog() },
                                onCategoryClick = { openedCategory = it },
                                onCollectionClick = { openedCollection = it },
                                onPlaySong = handlePlaySong,
                                onFavoriteClick = { vm.toggleFavorite(it) },
                                onLyricsClick = { lyricsSong = it },
                                onViewAllCategories = { currentTab = MainTab.CATEGORIES },
                                bottomPadding = 12.dp,
                            )
                            MainTab.CATEGORIES -> CategoriesScreen(
                                categories = categories,
                                songs = songs,
                                onCategoryClick = { openedCategory = it },
                                bottomPadding = 12.dp,
                            )
                            MainTab.SEARCH -> SearchScreen(
                                songs = songs,
                                categories = categories,
                                collections = collections,
                                favoriteIds = favoriteIds,
                                currentSongId = playbackState.currentSong?.id,
                                onPlaySong = handlePlaySong,
                                onCategoryClick = { openedCategory = it },
                                onCollectionClick = { openedCollection = it },
                                onFavoriteClick = { vm.toggleFavorite(it) },
                                onLyricsClick = { lyricsSong = it },
                                onAddToPlaylistClick = { playlistPickerSong = it },
                                bottomPadding = 12.dp,
                            )
                            MainTab.FAVORITES -> FavoritesAndPlaylistsScreen(
                                songs = songs,
                                favoriteIds = favoriteIds,
                                playlists = playlists,
                                currentSongId = playbackState.currentSong?.id,
                                onPlaySong = handlePlaySong,
                                onFavoriteClick = { vm.toggleFavorite(it) },
                                onLyricsClick = { lyricsSong = it },
                                onCreatePlaylist = { name, desc -> vm.createPlaylist(name, desc) },
                                onRemoveFromPlaylist = { pl, sid -> vm.removeSongFromPlaylist(pl, sid) },
                                onDeletePlaylist = { vm.deletePlaylist(it) },
                                onAddToPlaylistClick = { playlistPickerSong = it },
                                bottomPadding = 12.dp,
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                profile = profile,
                                isAdmin = isAdmin,
                                history = history,
                                notifications = notifications,
                                songs = songs,
                                onUpdateProfile = { name, mobile -> vm.updateProfile(name, mobile) },
                                onPlaySong = handlePlaySong,
                                onOpenAdmin = { showAdmin = true },
                                onSignOut = handleSignOut,
                                onDeleteAccount = handleDeleteAccount,
                                bottomPadding = 12.dp,
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Player Overlay
        AnimatedVisibility(
            visible = showFullPlayer && playbackState.currentSong != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        ) {
            FullPlayerScreen(
                playbackState = playbackState,
                categories = categories,
                isFavorite = playbackState.currentSong?.id in favoriteIds,
                onClose = { showFullPlayer = false },
                onTogglePlay = { playerController.togglePlayPause() },
                onNext = { playerController.skipNext() },
                onPrevious = { playerController.skipPrevious() },
                onSeek = { playerController.seekTo(it) },
                onToggleShuffle = { playerController.toggleShuffle() },
                onCycleRepeat = { playerController.cycleRepeatMode() },
                onSleepTimerSelect = { playerController.setSleepTimer(it) },
                onFavoriteClick = { playbackState.currentSong?.id?.let { vm.toggleFavorite(it) } },
                onOpenLyrics = { lyricsSong = it },
                onAddToPlaylistClick = { playlistPickerSong = it },
                onRemoveFromQueue = { playerController.removeFromQueue(it) },
                onSelectQueueSong = { playerController.playSong(it, playbackState.queue) },
                onDismissError = { playerController.clearError() },
            )
        }

        // Full-Screen Lyrics & Stotras Overlay
        AnimatedVisibility(
            visible = lyricsSong != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            lyricsSong?.let { lSong ->
                LyricsScreen(
                    song = lSong,
                    playbackPositionMs = playbackState.positionMs,
                    isCurrentSong = playbackState.currentSong?.id == lSong.id,
                    onBack = { lyricsSong = null },
                    onPlayClick = { handlePlaySong(lSong, songs) },
                )
            }
        }
    }

    // Add to Playlist Picker
    playlistPickerSong?.let { targetSong ->
        AlertDialog(
            onDismissRequest = { playlistPickerSong = null },
            title = { Text("Add to Playlist") },
            text = {
                if (playlists.isEmpty()) {
                    Text("No playlists yet. Create one in Favorites → Playlists first.")
                } else {
                    Column {
                        playlists.forEach { pl ->
                            TextButton(
                                onClick = {
                                    vm.addSongToPlaylist(pl, targetSong.id)
                                    playlistPickerSong = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(pl.name)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { playlistPickerSong = null }) { Text("Close") }
            },
        )
    }
}
