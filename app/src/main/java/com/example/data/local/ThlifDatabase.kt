package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "library_items")
data class LibraryEntity(
    @PrimaryKey val mangaId: Int,
    val titleEn: String,
    val titleRomaji: String,
    val countryOfOrigin: String,
    val status: String,
    val averageScore: Int,
    val popularity: Int,
    val genresCsv: String,
    val description: String,
    val coverUrl: String,
    val bannerUrl: String,
    val siteUrl: String,
    val isAdult: Boolean,
    val sourceId: String,
    val sourceName: String,
    val mangadexId: String?,
    val suwayomiMangaId: Int?,
    val suwayomiLang: String,
    val shelf: String,
    val addedAtMillis: Long
)

@Entity(tableName = "reading_progress")
data class ProgressEntity(
    @PrimaryKey val mangaId: Int,
    val mangaTitle: String,
    val coverUrl: String,
    val chapterId: String,
    val chapterNumber: String,
    val chapterTitle: String,
    val scrollFraction: Float,
    val updatedAtMillis: Long
)

@Entity(tableName = "read_chapters", primaryKeys = ["mangaId", "chapterKey"])
data class ReadChapterEntity(
    val mangaId: Int,
    val chapterKey: String,
    val readAtMillis: Long
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey val id: String,
    val authorName: String,
    val authorHandle: String,
    val authorBadge: String,
    val categoryKey: String,
    val mangaTag: String,
    val mangaId: Int?,
    val content: String,
    val likes: Int,
    val isLiked: Boolean,
    val isBookmarked: Boolean,
    val hasSpoiler: Boolean,
    val createdAtMillis: Long,
    val timeLabel: String,
    val repliesJson: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val kindKey: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val createdAtMillis: Long,
    val isRead: Boolean,
    val targetMangaId: Int?,
    val targetTabRoute: String?
)

@Entity(tableName = "downloaded_chapters")
data class DownloadedChapterEntity(
    @PrimaryKey val id: String,
    val mangaId: Int,
    val mangaTitle: String,
    val coverUrl: String,
    val chapterNumber: String,
    val chapterTitle: String,
    val sourceName: String,
    val pageCount: Int,
    val downloadedAtLabel: String,
    val savedAtMillis: Long
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val mangaId: Int,
    val title: String,
    val year: String,
    val createdAtMillis: Long
)

@Dao
interface ThlifDao {
    // Library
    @Query("SELECT * FROM library_items ORDER BY addedAtMillis DESC")
    fun observeLibrary(): Flow<List<LibraryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLibraryItem(item: LibraryEntity)

    @Query("UPDATE library_items SET shelf = :shelf WHERE mangaId = :mangaId")
    suspend fun updateShelf(mangaId: Int, shelf: String)

    @Query("DELETE FROM library_items WHERE mangaId = :mangaId")
    suspend fun deleteLibraryItem(mangaId: Int)

    // Progress & History
    @Query("SELECT * FROM reading_progress ORDER BY updatedAtMillis DESC")
    fun observeProgress(): Flow<List<ProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(item: ProgressEntity)

    @Query("DELETE FROM reading_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM reading_progress WHERE mangaId = :mangaId")
    suspend fun deleteProgress(mangaId: Int)

    // Read chapters
    @Query("SELECT chapterKey FROM read_chapters WHERE mangaId = :mangaId")
    suspend fun getReadChapterKeys(mangaId: Int): List<String>

    @Query("SELECT COUNT(*) FROM read_chapters")
    fun observeTotalReadChapters(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markChapterRead(item: ReadChapterEntity)

    @Query("DELETE FROM read_chapters WHERE mangaId = :mangaId AND chapterKey = :key")
    suspend fun unmarkChapterRead(mangaId: Int, key: String)

    // Community posts
    @Query("SELECT * FROM community_posts ORDER BY createdAtMillis DESC")
    fun observePosts(): Flow<List<CommunityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPost(post: CommunityPostEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPostsIgnore(posts: List<CommunityPostEntity>)

    @Query("DELETE FROM community_posts WHERE id = :id")
    suspend fun deletePost(id: String)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY createdAtMillis DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(n: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNotificationsIgnore(list: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotification(id: String)

    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()

    // Downloads metadata
    @Query("SELECT * FROM downloaded_chapters ORDER BY savedAtMillis DESC")
    fun observeDownloads(): Flow<List<DownloadedChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(item: DownloadedChapterEntity)

    @Query("DELETE FROM downloaded_chapters WHERE id = :id")
    suspend fun deleteDownload(id: String)

    @Query("DELETE FROM downloaded_chapters")
    suspend fun clearDownloads()

    // Reminders
    @Query("SELECT * FROM reminders")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(r: ReminderEntity)

    @Query("DELETE FROM reminders WHERE mangaId = :mangaId")
    suspend fun deleteReminder(mangaId: Int)
}

@Database(
    entities = [
        LibraryEntity::class,
        ProgressEntity::class,
        ReadChapterEntity::class,
        CommunityPostEntity::class,
        NotificationEntity::class,
        DownloadedChapterEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ThlifDatabase : RoomDatabase() {
    abstract fun dao(): ThlifDao

    companion object {
        @Volatile
        private var INSTANCE: ThlifDatabase? = null

        fun getInstance(context: Context): ThlifDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ThlifDatabase::class.java,
                    "thlif_manga_db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
