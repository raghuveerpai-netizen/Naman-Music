package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class NamanRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing Naman Music.")

    private fun safeId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, operation: OperationType, path: String): Flow<T> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, operation, path)
            }
            throw error
        }

    // --- User Profile ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(uid, OperationType.GET, path),
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<UserProfile> {
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                Result.success(existing ?: UserProfile(uid = user.uid, email = user.email.orEmpty()))
            } else {
                val fullName = user.displayName?.trim().takeUnless { it.isNullOrBlank() }
                    ?: user.email?.substringBefore("@")?.ifBlank { "Devotee" }
                    ?: "Devotee"
                val email = user.email?.trim().takeUnless { it.isNullOrBlank() } ?: "user@namanmusic.app"
                val payload = mapOf(
                    "uid" to user.uid,
                    "fullName" to fullName.take(100),
                    "email" to email.take(150),
                    "mobile" to user.phoneNumber.orEmpty().take(20),
                    "role" to UserRole.USER.name,
                    "accountStatus" to AccountStatus.ACTIVE.name,
                    "photoUrl" to (user.photoUrl?.toString().orEmpty().take(600)),
                    "totalListeningSeconds" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
                val created = docRef.get().await()
                    .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                Result.success(created ?: UserProfile(uid = user.uid, fullName = fullName, email = email))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOwnProfile(fullName: String, mobile: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = fullName.trim()
            val cleanMobile = mobile.trim()
            require(cleanName.length in 1..100) { "Full name must be between 1 and 100 characters." }
            require(cleanMobile.length <= 20) { "Mobile number must be at most 20 characters." }
            db.collection("users").document(uid).update(
                mapOf(
                    "fullName" to cleanName,
                    "mobile" to cleanMobile,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOwnProfileData(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val batch = db.batch()
            userRef.collection("favorites").get().await().documents.forEach { batch.delete(it.reference) }
            userRef.collection("playlists").get().await().documents.forEach { batch.delete(it.reference) }
            userRef.collection("listeningHistory").get().await().documents.forEach { batch.delete(it.reference) }
            batch.delete(userRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Categories ---

    fun observeCategories(includeInactive: Boolean): Flow<List<MusicCategory>> = flow {
        val uid = requireUserId()
        val query: Query = if (includeInactive) {
            db.collection("categories")
        } else {
            db.collection("categories").whereEqualTo("isActive", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(MusicCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayOrder }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "categories"),
        )
    }

    // --- Songs ---

    fun observeSongs(includeInactive: Boolean): Flow<List<Song>> = flow {
        val uid = requireUserId()
        val query: Query = if (includeInactive) {
            db.collection("songs")
        } else {
            db.collection("songs").whereEqualTo("isActive", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Song::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "songs"),
        )
    }

    suspend fun incrementPlayCount(songId: String): Result<Unit> {
        val path = "songs/$songId"
        return try {
            requireUserId()
            require(songId.isNotBlank())
            db.collection("songs").document(songId)
                .update("playCount", FieldValue.increment(1L))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Collections (Festival Specials & Featured) ---

    fun observeCollections(includeUnpublished: Boolean): Flow<List<DevotionalCollection>> = flow {
        val uid = requireUserId()
        val query: Query = if (includeUnpublished) {
            db.collection("collections")
        } else {
            db.collection("collections").whereEqualTo("isPublished", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(DevotionalCollection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayOrder }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "collections"),
        )
    }

    // --- Favorites ---

    fun observeFavoriteIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .logFirestoreErrors(uid, OperationType.LIST, path),
        )
    }

    suspend fun toggleFavorite(userId: String, songId: String, isCurrentlyFavorite: Boolean): Result<Unit> {
        val path = "users/$userId/favorites/$songId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user favorite update." }
            val ref = db.collection("users").document(userId).collection("favorites").document(songId)
            if (isCurrentlyFavorite) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "songId" to songId,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Personal Playlists ---

    fun observeUserPlaylists(userId: String): Flow<List<UserPlaylist>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/playlists"
        emitAll(
            db.collection("users").document(userId).collection("playlists")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserPlaylist::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path),
        )
    }

    suspend fun createPlaylist(userId: String, name: String, description: String): Result<Unit> {
        val playlistId = safeId("pl")
        val path = "users/$userId/playlists/$playlistId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanName = name.trim()
            require(cleanName.length in 1..80) { "Playlist name must be 1 to 80 characters." }
            db.collection("users").document(userId).collection("playlists").document(playlistId).set(
                mapOf(
                    "userId" to userId,
                    "name" to cleanName,
                    "description" to description.trim().take(250),
                    "songIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlaylistSongs(userId: String, playlistId: String, songIds: List<String>): Result<Unit> {
        val path = "users/$userId/playlists/$playlistId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val bounded = songIds.distinct().take(200)
            db.collection("users").document(userId).collection("playlists").document(playlistId).update(
                mapOf(
                    "songIds" to bounded,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePlaylist(userId: String, playlistId: String): Result<Unit> {
        val path = "users/$userId/playlists/$playlistId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("playlists").document(playlistId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Listening History ---

    fun observeListeningHistory(userId: String): Flow<List<ListeningHistoryEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/listeningHistory"
        emitAll(
            db.collection("users").document(userId).collection("listeningHistory")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ListeningHistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.playedAt ?: Timestamp(0, 0) }
                        .take(50)
                }
                .logFirestoreErrors(uid, OperationType.LIST, path),
        )
    }

    suspend fun recordListeningHistory(
        userId: String,
        song: Song,
        durationSeconds: Long,
    ): Result<Unit> {
        val entryId = safeId("hist")
        val path = "users/$userId/listeningHistory/$entryId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeDuration = durationSeconds.coerceIn(0L, 36000L)
            val batch = db.batch()
            val histRef = db.collection("users").document(userId).collection("listeningHistory").document(entryId)
            batch.set(
                histRef,
                mapOf(
                    "userId" to userId,
                    "songId" to song.id,
                    "songTitle" to song.title.take(160),
                    "artist" to song.artist.take(120),
                    "listeningDurationSeconds" to safeDuration,
                    "playedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val userRef = db.collection("users").document(userId)
            batch.update(
                userRef,
                mapOf(
                    "totalListeningSeconds" to FieldValue.increment(safeDuration),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Notifications ---

    fun observeNotifications(): Flow<List<NotificationItem>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                        .take(50)
                }
                .logFirestoreErrors(uid, OperationType.LIST, "notifications"),
        )
    }

    // --- Admin Operations ---

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, "users"),
        )
    }

    suspend fun seedInitialCatalog(): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            SeedCatalog.initialCategories.forEach { (id, cat) ->
                batch.set(
                    db.collection("categories").document(id),
                    mapOf(
                        "name" to cat.name,
                        "description" to cat.description,
                        "imageUrl" to cat.imageUrl,
                        "artworkKey" to cat.artworkKey,
                        "language" to cat.language,
                        "isActive" to true,
                        "displayOrder" to cat.displayOrder,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            SeedCatalog.initialSongs.forEach { (id, song) ->
                batch.set(
                    db.collection("songs").document(id),
                    mapOf(
                        "title" to song.title,
                        "artist" to song.artist,
                        "album" to song.album,
                        "categoryIds" to song.categoryIds,
                        "language" to song.language,
                        "description" to song.description,
                        "coverImageUrl" to song.coverImageUrl,
                        "artworkKey" to song.artworkKey,
                        "audioUrl" to song.audioUrl,
                        "audioStoragePath" to song.audioStoragePath,
                        "durationSeconds" to song.durationSeconds,
                        "lyrics" to song.lyrics,
                        "releaseDate" to song.releaseDate,
                        "playCount" to song.playCount,
                        "isFeatured" to song.isFeatured,
                        "isDailySong" to song.isDailySong,
                        "isActive" to song.isActive,
                        "isDemoPreview" to song.isDemoPreview,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            SeedCatalog.initialCollections.forEach { (id, col) ->
                batch.set(
                    db.collection("collections").document(id),
                    mapOf(
                        "title" to col.title,
                        "description" to col.description,
                        "type" to col.type,
                        "festivalName" to col.festivalName,
                        "coverImageUrl" to col.coverImageUrl,
                        "artworkKey" to col.artworkKey,
                        "songIds" to col.songIds,
                        "isPublished" to col.isPublished,
                        "displayOrder" to col.displayOrder,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            SeedCatalog.initialNotifications.forEach { (id, n) ->
                batch.set(
                    db.collection("notifications").document(id),
                    mapOf(
                        "title" to n.title,
                        "message" to n.message,
                        "type" to n.type,
                        "targetAudience" to n.targetAudience,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_catalog")
            Result.failure(e)
        }
    }

    suspend fun saveCategory(category: MusicCategory): Result<Unit> {
        val id = category.id.ifBlank { safeId("cat") }
        val path = "categories/$id"
        return try {
            requireUserId()
            val cleanName = category.name.trim()
            require(cleanName.length in 1..100) { "Category name must be 1 to 100 characters." }
            val ref = db.collection("categories").document(id)
            if (category.id.isBlank()) {
                ref.set(
                    mapOf(
                        "name" to cleanName,
                        "description" to category.description.trim().take(500),
                        "imageUrl" to category.imageUrl.trim().take(600),
                        "artworkKey" to category.artworkKey.ifBlank { "temple" }.take(60),
                        "language" to category.language.ifBlank { "Multi-Language" }.take(50),
                        "isActive" to category.isActive,
                        "displayOrder" to category.displayOrder.coerceIn(0L, 10000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to cleanName,
                        "description" to category.description.trim().take(500),
                        "imageUrl" to category.imageUrl.trim().take(600),
                        "artworkKey" to category.artworkKey.ifBlank { "temple" }.take(60),
                        "language" to category.language.ifBlank { "Multi-Language" }.take(50),
                        "isActive" to category.isActive,
                        "displayOrder" to category.displayOrder.coerceIn(0L, 10000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireUserId()
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSong(song: Song): Result<Unit> {
        val id = song.id.ifBlank { safeId("song") }
        val path = "songs/$id"
        return try {
            requireUserId()
            val cleanTitle = song.title.trim()
            val cleanArtist = song.artist.trim()
            val cleanCats = song.categoryIds.filter { it.isNotBlank() }.distinct().take(10)
            require(cleanTitle.length in 1..160) { "Song title must be 1 to 160 characters." }
            require(cleanArtist.length in 1..120) { "Artist name must be 1 to 120 characters." }
            require(cleanCats.isNotEmpty()) { "Select at least one category." }

            val audioUrl = song.audioUrl.trim().take(800)
            val isDemo = audioUrl.isBlank()
            val ref = db.collection("songs").document(id)
            if (song.id.isBlank()) {
                ref.set(
                    mapOf(
                        "title" to cleanTitle,
                        "artist" to cleanArtist,
                        "album" to song.album.trim().take(120),
                        "categoryIds" to cleanCats,
                        "language" to song.language.ifBlank { "Sanskrit" }.take(50),
                        "description" to song.description.trim().take(1000),
                        "coverImageUrl" to song.coverImageUrl.trim().take(600),
                        "artworkKey" to song.artworkKey.ifBlank { "hero" }.take(60),
                        "audioUrl" to audioUrl,
                        "audioStoragePath" to song.audioStoragePath.trim().take(500),
                        "durationSeconds" to song.durationSeconds.coerceIn(0L, 36000L),
                        "lyrics" to song.lyrics.take(25000),
                        "releaseDate" to song.releaseDate.trim().take(30),
                        "playCount" to song.playCount.coerceAtLeast(0L),
                        "isFeatured" to song.isFeatured,
                        "isDailySong" to song.isDailySong,
                        "isActive" to song.isActive,
                        "isDemoPreview" to isDemo,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to cleanTitle,
                        "artist" to cleanArtist,
                        "album" to song.album.trim().take(120),
                        "categoryIds" to cleanCats,
                        "language" to song.language.ifBlank { "Sanskrit" }.take(50),
                        "description" to song.description.trim().take(1000),
                        "coverImageUrl" to song.coverImageUrl.trim().take(600),
                        "artworkKey" to song.artworkKey.ifBlank { "hero" }.take(60),
                        "audioUrl" to audioUrl,
                        "audioStoragePath" to song.audioStoragePath.trim().take(500),
                        "durationSeconds" to song.durationSeconds.coerceIn(0L, 36000L),
                        "lyrics" to song.lyrics.take(25000),
                        "releaseDate" to song.releaseDate.trim().take(30),
                        "isFeatured" to song.isFeatured,
                        "isDailySong" to song.isDailySong,
                        "isActive" to song.isActive,
                        "isDemoPreview" to isDemo,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setDailySong(songId: String, currentSongs: List<Song>): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            currentSongs.filter { it.isDailySong && it.id != songId }.forEach { other ->
                batch.update(
                    db.collection("songs").document(other.id),
                    mapOf("isDailySong" to false, "updatedAt" to FieldValue.serverTimestamp()),
                )
            }
            batch.update(
                db.collection("songs").document(songId),
                mapOf("isDailySong" to true, "updatedAt" to FieldValue.serverTimestamp()),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "songs/$songId")
            Result.failure(e)
        }
    }

    suspend fun deleteSong(songId: String): Result<Unit> {
        val path = "songs/$songId"
        return try {
            requireUserId()
            db.collection("songs").document(songId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCollection(collection: DevotionalCollection): Result<Unit> {
        val id = collection.id.ifBlank { safeId("col") }
        val path = "collections/$id"
        return try {
            requireUserId()
            val cleanTitle = collection.title.trim()
            require(cleanTitle.length in 1..120) { "Collection title must be 1 to 120 characters." }
            val safeType = if (collection.type == CollectionType.FESTIVAL.name) {
                CollectionType.FESTIVAL.name
            } else CollectionType.FEATURED.name
            val ref = db.collection("collections").document(id)
            if (collection.id.isBlank()) {
                ref.set(
                    mapOf(
                        "title" to cleanTitle,
                        "description" to collection.description.trim().take(500),
                        "type" to safeType,
                        "festivalName" to collection.festivalName.trim().take(80),
                        "coverImageUrl" to collection.coverImageUrl.trim().take(600),
                        "artworkKey" to collection.artworkKey.ifBlank { "temple" }.take(60),
                        "songIds" to collection.songIds.distinct().take(100),
                        "isPublished" to collection.isPublished,
                        "displayOrder" to collection.displayOrder.coerceIn(0L, 10000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to cleanTitle,
                        "description" to collection.description.trim().take(500),
                        "type" to safeType,
                        "festivalName" to collection.festivalName.trim().take(80),
                        "coverImageUrl" to collection.coverImageUrl.trim().take(600),
                        "artworkKey" to collection.artworkKey.ifBlank { "temple" }.take(60),
                        "songIds" to collection.songIds.distinct().take(100),
                        "isPublished" to collection.isPublished,
                        "displayOrder" to collection.displayOrder.coerceIn(0L, 10000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCollection(collectionId: String): Result<Unit> {
        val path = "collections/$collectionId"
        return try {
            requireUserId()
            db.collection("collections").document(collectionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserStatus(targetUserId: String, active: Boolean): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "accountStatus" to if (active) AccountStatus.ACTIVE.name else AccountStatus.INACTIVE.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendNotification(
        title: String,
        message: String,
        type: NotificationType,
        targetAudience: String,
    ): Result<Unit> {
        val id = safeId("notif")
        val path = "notifications/$id"
        return try {
            requireUserId()
            val cleanTitle = title.trim()
            val cleanMsg = message.trim()
            require(cleanTitle.length in 1..120) { "Title must be 1 to 120 characters." }
            require(cleanMsg.length in 1..600) { "Message must be 1 to 600 characters." }
            db.collection("notifications").document(id).set(
                mapOf(
                    "title" to cleanTitle,
                    "message" to cleanMsg,
                    "type" to type.name,
                    "targetAudience" to targetAudience.ifBlank { "ALL" }.take(50),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireUserId()
            db.collection("notifications").document(notificationId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
