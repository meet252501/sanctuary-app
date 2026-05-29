package com.aistudio.sanctuary.lkmzpq.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SanctuaryRepository(private val db: AppDatabase) {

    private val affirmationDao = db.affirmationDao()
    private val streakDao = db.streakDao()
    private val reminderDao = db.reminderDao()
    private val goalPreferenceDao = db.goalPreferenceDao()
    private val moodLogDao = db.moodLogDao()
    private val visionBoardDao = db.visionBoardDao()
    private val badgeDao = db.badgeDao()
    private val playlistDao = db.playlistDao()
    private val playlistItemDao = db.playlistItemDao()

    val allAffirmations: Flow<List<AffirmationEntity>> = affirmationDao.getAllAffirmationsFlow()
    val favoriteAffirmations: Flow<List<AffirmationEntity>> = affirmationDao.getFavoriteAffirmationsFlow()
    val allStreakDates: Flow<List<StreakDateEntity>> = streakDao.getAllStreakDatesFlow()
    val allReminders: Flow<List<ReminderEntity>> = reminderDao.getAllRemindersFlow()
    val allGoalPreferences: Flow<List<GoalPreferenceEntity>> = goalPreferenceDao.getAllGoalPreferencesFlow()
    val allMoodLogs: Flow<List<MoodLogEntity>> = moodLogDao.getAllMoodLogsFlow()
    val journalEntries: Flow<List<MoodLogEntity>> = moodLogDao.getJournalEntriesFlow()
    val allVisionBoardItems: Flow<List<VisionBoardItemEntity>> = visionBoardDao.getAllVisionBoardItemsFlow()
    val allEarnedBadges: Flow<List<EarnedBadgeEntity>> = badgeDao.getAllBadgesFlow()
    val allPlaylists: Flow<List<PlaylistEntity>> = playlistDao.getAllPlaylistsFlow()

    fun getAffirmationsByCategory(category: String): Flow<List<AffirmationEntity>> =
        affirmationDao.getAffirmationsByCategoryFlow(category)

    fun getCustomAffirmationsFlow(): Flow<List<AffirmationEntity>> =
        affirmationDao.getCustomAffirmationsFlow()

    suspend fun insertAffirmation(affirmation: AffirmationEntity) =
        affirmationDao.insertAffirmation(affirmation)

    suspend fun toggleFavorite(id: Int, isFav: Boolean) =
        affirmationDao.setFavorite(id, isFav)

    suspend fun deleteAffirmation(affirmation: AffirmationEntity) =
        affirmationDao.deleteAffirmation(affirmation)

    suspend fun recordStreakDate(dateStr: String) =
        streakDao.recordCompletionDate(StreakDateEntity(dateStr))

    suspend fun removeStreakDate(dateStr: String) =
        streakDao.removeCompletionDate(dateStr)

    suspend fun updateReminderEnabled(id: Int, isEnabled: Boolean) =
        reminderDao.setEnabled(id, isEnabled)

    suspend fun insertReminder(reminder: ReminderEntity) =
        reminderDao.insertReminder(reminder)

    suspend fun updateReminder(reminder: ReminderEntity) =
        reminderDao.updateReminder(reminder)

    suspend fun deleteReminder(reminder: ReminderEntity) =
        reminderDao.deleteReminder(reminder)

    suspend fun saveGoalPreference(pref: GoalPreferenceEntity) =
        goalPreferenceDao.savePreference(pref)

    suspend fun insertMoodLog(moodLog: MoodLogEntity) =
        moodLogDao.insertMoodLog(moodLog)

    suspend fun deleteMoodLog(moodLog: MoodLogEntity) =
        moodLogDao.deleteMoodLog(moodLog)

    // Vision Board
    suspend fun addToVisionBoard(item: VisionBoardItemEntity) = visionBoardDao.insertItem(item)
    suspend fun removeFromVisionBoard(item: VisionBoardItemEntity) = visionBoardDao.deleteItem(item)
    suspend fun removeFromVisionBoardByAffirmation(affirmationId: Int) = visionBoardDao.deleteByAffirmationId(affirmationId)
    suspend fun getVisionBoardCount(): Int = visionBoardDao.getCount()

    // Badges
    suspend fun awardBadge(badge: EarnedBadgeEntity) = badgeDao.insertBadge(badge)
    suspend fun hasBadge(badgeId: String): Boolean = badgeDao.hasBadge(badgeId) > 0
    suspend fun getAllBadgesSync(): List<EarnedBadgeEntity> = badgeDao.getAllBadgesSync()

    suspend fun getAllMoodLogsSync(): List<MoodLogEntity> = moodLogDao.getAllMoodLogsSync()


    // Playlists
    suspend fun createPlaylist(name: String): Long =
        playlistDao.insertPlaylist(PlaylistEntity(name = name))

    suspend fun deletePlaylist(playlist: PlaylistEntity) =
        playlistDao.deletePlaylist(playlist)

    fun getPlaylistItemsFlow(playlistId: Int): Flow<List<PlaylistItemEntity>> =
        playlistItemDao.getItemsForPlaylistFlow(playlistId)

    suspend fun addToPlaylist(playlistId: Int, affirmationId: Int, position: Int = 0) =
        playlistItemDao.insertItem(PlaylistItemEntity(playlistId = playlistId, affirmationId = affirmationId, position = position))

    suspend fun removeFromPlaylist(playlistId: Int, affirmationId: Int) =
        playlistItemDao.removeAffirmationFromPlaylist(playlistId, affirmationId)

    // Community Picks — curated hardcoded list for offline community feed
    fun getCommunityPicks(): List<AffirmationEntity> = listOf(
        AffirmationEntity(id = -1, text = "I am worthy of love and belonging, exactly as I am.", category = "Self-Love"),
        AffirmationEntity(id = -2, text = "Every day I am becoming a stronger, wiser version of myself.", category = "Confidence"),
        AffirmationEntity(id = -3, text = "I release what I cannot control and find peace in the present.", category = "Peace"),
        AffirmationEntity(id = -4, text = "My mind is clear, my heart is open, and my spirit is free.", category = "Peace"),
        AffirmationEntity(id = -5, text = "I attract opportunities that align with my highest good.", category = "Abundance"),
        AffirmationEntity(id = -6, text = "I honor my needs without apology or shame.", category = "Self-Love"),
        AffirmationEntity(id = -7, text = "Gratitude turns what I have into enough, and more.", category = "Gratitude"),
        AffirmationEntity(id = -8, text = "I am the architect of my life and I choose to build a beautiful one.", category = "Success"),
        AffirmationEntity(id = -9, text = "My sensitivity is my superpower — I feel deeply and love fully.", category = "Love"),
        AffirmationEntity(id = -10, text = "I breathe in calm and breathe out everything that no longer serves me.", category = "Health"),
        AffirmationEntity(id = -11, text = "I trust the journey, even when I cannot see the destination.", category = "Confidence"),
        AffirmationEntity(id = -12, text = "Today I give myself permission to be imperfect and still worthy.", category = "Self-Love")
    )

    // Pre-populate data on first launch or empty DB
    suspend fun preseedIfNeeded() {
        val allCategories = listOf(
            "Confidence", "Gratitude", "Success", "Love", "Health", "Abundance", "Self-Love", "Peace",
            "Exam Anxiety", "Grief", "Postpartum", "Interview Prep", "Public Speaking", "Body Image"
        )
        if (goalPreferenceDao.getAllGoalPreferencesFlow().first().isEmpty()) {
            allCategories.forEachIndexed { idx, cat ->
                goalPreferenceDao.savePreference(GoalPreferenceEntity(cat, idx < 8))
            }
        } else {
            val existing = goalPreferenceDao.getAllGoalPreferencesFlow().first().map { it.category }.toSet()
            allCategories.drop(8).forEach { cat ->
                if (cat !in existing) goalPreferenceDao.savePreference(GoalPreferenceEntity(cat, false))
            }
        }

        val expectedCount = PrepopulatedData.affirmations.size
        if (affirmationDao.getCount() != expectedCount) {
            affirmationDao.deleteAllAffirmations()
            val affirmations = PrepopulatedData.affirmations
            affirmations.forEach { affirmationDao.insertAffirmation(it) }
        }

        // Seed Explore grid categories so they always show affirmations
        val gridCategoryMap = mapOf(
            "SLEEP"            to "Peace",
            "MIND"             to "Confidence",
            "BODY"             to "Health",
            "SOUL"             to "Gratitude",
            "EXAM ANXIETY"     to "Exam Anxiety",
            "GRIEF"            to "Grief",
            "POSTPARTUM"       to "Postpartum",
            "INTERVIEW"        to "Interview Prep",
            "PUBLIC SPEAKING"  to "Public Speaking",
            "BODY IMAGE"       to "Body Image",
            // Also seed the standard suggestion labels
            "DEEP SLEEP MELODIES" to "Peace",
            "MORNING CLARITY"     to "Confidence",
            "FOREST BATHING"      to "Health",
            "ANXIETY RELEASE"     to "Peace"
        )
        val generator = com.aistudio.sanctuary.lkmzpq.ui.AffirmationGenerator
        gridCategoryMap.forEach { (gridLabel, generatorGoal) ->
            val existing = affirmationDao.getAffirmationsByCategoryFlow(gridLabel).first()
            if (existing.isEmpty()) {
                val moodLevels = listOf(1, 2, 3, 4, 5)
                moodLevels.forEach { mood ->
                    val text = generator.generate(generatorGoal, mood)
                    affirmationDao.insertAffirmation(
                        AffirmationEntity(
                            text = text,
                            category = gridLabel,
                            customCreated = false,
                            intensity = when (mood) { 1, 2 -> "gentle"; 4, 5 -> "bold"; else -> "moderate" }
                        )
                    )
                }
            }
        }

        if (reminderDao.getAllRemindersFlow().first().isEmpty()) {
            val initialReminders = listOf(
                ReminderEntity(
                    title = "Breathe",
                    timeStr = "09:00",
                    tag = "MINDFULNESS",
                    subtitle = "A moment for your lungs. Take three deep, conscious breaths to ground your energy in this moment."
                ),
                ReminderEntity(
                    title = "Evening Wind Down",
                    timeStr = "22:00",
                    tag = "SLEEP",
                    subtitle = "The sun has set. Begin softening your gaze and dimming the lights for a restful transition to sleep."
                ),
                ReminderEntity(
                    title = "Hydration Flow",
                    timeStr = "12:00",
                    tag = "HEALTH",
                    subtitle = "Nourish your cells. A small sip of water can refresh your focus and vitality today."
                ),
                ReminderEntity(
                    title = "Mindful Walk",
                    timeStr = "17:00",
                    tag = "WALK",
                    subtitle = "You reached your movement goal for the afternoon. Your body thanks you for the rhythm of walking."
                )
            )
            initialReminders.forEach { reminderDao.insertReminder(it) }
        }

        if (streakDao.getAllStreakDatesFlow().first().isEmpty()) {
            val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val cal = java.util.Calendar.getInstance()
            streakDao.recordCompletionDate(StreakDateEntity(format.format(cal.time)))
            cal.add(java.util.Calendar.DATE, -1)
            streakDao.recordCompletionDate(StreakDateEntity(format.format(cal.time)))
            cal.add(java.util.Calendar.DATE, -1)
            streakDao.recordCompletionDate(StreakDateEntity(format.format(cal.time)))
        }
    }
}
