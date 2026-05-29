package com.aistudio.sanctuary.lkmzpq.database

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "affirmations")
data class AffirmationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val category: String,
    val isFavorite: Boolean = false,
    val customCreated: Boolean = false,
    val intensity: String = "moderate" // "gentle", "moderate", "bold"
)

@Entity(tableName = "streak_dates")
data class StreakDateEntity(
    @PrimaryKey val dateStr: String // Format: YYYY-MM-DD
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val timeStr: String,
    val isEnabled: Boolean = true,
    val tag: String,
    val subtitle: String
)

@Entity(tableName = "goal_preferences")
data class GoalPreferenceEntity(
    @PrimaryKey val category: String,
    val isSelected: Boolean = true
)

@Entity(tableName = "mood_logs")
data class MoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateStr: String,
    val timestamp: Long,
    val moodScore: Int,
    val moodLabel: String,
    val reflection: String,
    val journalEntry: String = "",
    val gratitudePrompt: String = "",
    val voiceRecordPath: String? = null
)

@Entity(tableName = "vision_board_items")
data class VisionBoardItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val affirmationId: Int,
    val colorHex: String = "#1F2937",
    val position: Int = 0
)

@Entity(tableName = "earned_badges")
data class EarnedBadgeEntity(
    @PrimaryKey val badgeId: String,
    val earnedAtTimestamp: Long,
    val streakCount: Int
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(
    tableName = "playlist_items",
    foreignKeys = [ForeignKey(
        entity = PlaylistEntity::class,
        parentColumns = ["id"],
        childColumns = ["playlistId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("playlistId")]
)
data class PlaylistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playlistId: Int,
    val affirmationId: Int,
    val position: Int = 0
)

// ──────────────────────────────────────── DAOs ────────────────────────────────────────

@Dao
interface AffirmationDao {
    @Query("SELECT * FROM affirmations ORDER BY id ASC")
    fun getAllAffirmationsFlow(): Flow<List<AffirmationEntity>>

    @Query("SELECT * FROM affirmations ORDER BY id ASC")
    fun getAllAffirmationsSync(): List<AffirmationEntity>

    @Query("SELECT * FROM affirmations WHERE category = :category ORDER BY id ASC")
    fun getAffirmationsByCategoryFlow(category: String): Flow<List<AffirmationEntity>>

    @Query("SELECT * FROM affirmations WHERE customCreated = 1 ORDER BY id DESC")
    fun getCustomAffirmationsFlow(): Flow<List<AffirmationEntity>>

    @Query("SELECT * FROM affirmations WHERE isFavorite = 1")
    fun getFavoriteAffirmationsFlow(): Flow<List<AffirmationEntity>>

    @Query("SELECT * FROM affirmations WHERE intensity = :intensity ORDER BY id ASC")
    fun getAffirmationsByIntensityFlow(intensity: String): Flow<List<AffirmationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAffirmation(affirmation: AffirmationEntity)

    @Update
    suspend fun updateAffirmation(affirmation: AffirmationEntity)

    @Delete
    suspend fun deleteAffirmation(affirmation: AffirmationEntity)

    @Query("DELETE FROM affirmations")
    suspend fun deleteAllAffirmations()

    @Query("UPDATE affirmations SET isFavorite = :isFav WHERE id = :id")
    suspend fun setFavorite(id: Int, isFav: Boolean)

    @Query("SELECT COUNT(*) FROM affirmations")
    suspend fun getCount(): Int
}

@Dao
interface StreakDao {
    @Query("SELECT * FROM streak_dates ORDER BY dateStr DESC")
    fun getAllStreakDatesFlow(): Flow<List<StreakDateEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun recordCompletionDate(date: StreakDateEntity)

    @Query("DELETE FROM streak_dates WHERE dateStr = :dateStr")
    suspend fun removeCompletionDate(dateStr: String)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY id ASC")
    fun getAllRemindersFlow(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY id ASC")
    fun getAllRemindersSync(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity)

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    @Query("UPDATE reminders SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Int, enabled: Boolean)
}

@Dao
interface GoalPreferenceDao {
    @Query("SELECT * FROM goal_preferences")
    fun getAllGoalPreferencesFlow(): Flow<List<GoalPreferenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePreference(pref: GoalPreferenceEntity)
}

@Dao
interface MoodLogDao {
    @Query("SELECT * FROM mood_logs ORDER BY timestamp DESC")
    fun getAllMoodLogsFlow(): Flow<List<MoodLogEntity>>

    @Query("SELECT * FROM mood_logs ORDER BY timestamp DESC")
    suspend fun getAllMoodLogsSync(): List<MoodLogEntity>

    @Query("SELECT * FROM mood_logs WHERE journalEntry != '' ORDER BY timestamp DESC")
    fun getJournalEntriesFlow(): Flow<List<MoodLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodLog(moodLog: MoodLogEntity)

    @Delete
    suspend fun deleteMoodLog(moodLog: MoodLogEntity)
}

@Dao
interface VisionBoardDao {
    @Query("SELECT * FROM vision_board_items ORDER BY position ASC")
    fun getAllVisionBoardItemsFlow(): Flow<List<VisionBoardItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: VisionBoardItemEntity)

    @Delete
    suspend fun deleteItem(item: VisionBoardItemEntity)

    @Query("DELETE FROM vision_board_items WHERE affirmationId = :affirmationId")
    suspend fun deleteByAffirmationId(affirmationId: Int)

    @Query("SELECT COUNT(*) FROM vision_board_items")
    suspend fun getCount(): Int
}

// Badge Dao
@Dao
interface EarnedBadgeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadge(badge: EarnedBadgeEntity)

    @Query("SELECT COUNT(*) FROM earned_badges WHERE badgeId = :badgeId")
    suspend fun hasBadge(badgeId: String): Int

    @Query("SELECT * FROM earned_badges ORDER BY earnedAtTimestamp DESC")
    fun getAllBadgesFlow(): Flow<List<EarnedBadgeEntity>>

    @Query("SELECT * FROM earned_badges ORDER BY earnedAtTimestamp DESC")
    suspend fun getAllBadgesSync(): List<EarnedBadgeEntity>
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY id DESC")
    fun getAllPlaylistsFlow(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Delete
    suspend fun deletePlaylist(playlist: PlaylistEntity)
}

@Dao
interface PlaylistItemDao {
    @Query("SELECT * FROM playlist_items WHERE playlistId = :playlistId ORDER BY position ASC")
    fun getItemsForPlaylistFlow(playlistId: Int): Flow<List<PlaylistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: PlaylistItemEntity)

    @Delete
    suspend fun deleteItem(item: PlaylistItemEntity)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND affirmationId = :affirmationId")
    suspend fun removeAffirmationFromPlaylist(playlistId: Int, affirmationId: Int)
}

// ──────────────────────────────────────── Database ────────────────────────────────────────

@Database(
    entities = [
        AffirmationEntity::class,
        StreakDateEntity::class,
        ReminderEntity::class,
        GoalPreferenceEntity::class,
        MoodLogEntity::class,
        VisionBoardItemEntity::class,
        EarnedBadgeEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun affirmationDao(): AffirmationDao
    abstract fun streakDao(): StreakDao
    abstract fun reminderDao(): ReminderDao
    abstract fun goalPreferenceDao(): GoalPreferenceDao
    abstract fun moodLogDao(): MoodLogDao
    abstract fun visionBoardDao(): VisionBoardDao
    abstract fun badgeDao(): EarnedBadgeDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playlistItemDao(): PlaylistItemDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sanctuary_database"
                )
                    .addMigrations(MIGRATION_6_7)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
    override fun migrate(database: androidx.sqlite.db.SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE mood_logs ADD COLUMN voiceRecordPath TEXT")
    }
}
