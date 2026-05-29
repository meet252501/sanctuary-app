package com.aistudio.sanctuary.lkmzpq.ui.viewmodels

import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryScreen
import com.aistudio.sanctuary.lkmzpq.ui.AffirmationGenerator

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.aistudio.sanctuary.lkmzpq.database.PrepopulatedData
import androidx.lifecycle.viewModelScope
import com.aistudio.sanctuary.lkmzpq.database.AffirmationEntity
import com.aistudio.sanctuary.lkmzpq.database.AppDatabase
import com.aistudio.sanctuary.lkmzpq.database.EarnedBadgeEntity
import com.aistudio.sanctuary.lkmzpq.database.GoalPreferenceEntity
import com.aistudio.sanctuary.lkmzpq.database.MoodLogEntity
import com.aistudio.sanctuary.lkmzpq.database.ReminderEntity
import com.aistudio.sanctuary.lkmzpq.database.SanctuaryRepository
import com.aistudio.sanctuary.lkmzpq.database.VisionBoardItemEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import com.aistudio.sanctuary.lkmzpq.ui.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed interface SanctuaryScreen {
    object Onboarding : SanctuaryScreen
    object Home : SanctuaryScreen
    object Explore : SanctuaryScreen
    object Favorites : SanctuaryScreen
    object Sleep : SanctuaryScreen
    object BreatheSession : SanctuaryScreen
    object Reminders : SanctuaryScreen
    object Settings : SanctuaryScreen
    object Paywall : SanctuaryScreen
    object Journal : SanctuaryScreen
    object GrowthDashboard : SanctuaryScreen
    object VisionBoard : SanctuaryScreen
    object SOS : SanctuaryScreen           // NEW: 5-4-3-2-1 grounding
}

data class SoundscapeItem(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val durationMin: Int = 30,
    val isPlaying: Boolean = false,
    val volume: Float = 0.5f,
    val isPremium: Boolean = false
)

// Badge definitions
data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val requiredStreakDays: Int
)

val ALL_BADGES = listOf(
    BadgeDefinition("first_step", "First Step", "Completed your first day", "eco", 1),
    BadgeDefinition("weekly_warrior", "Weekly Warrior", "7-day streak achieved", "military_tech", 7),
    BadgeDefinition("monthly_master", "Monthly Master", "30 days of practice", "emoji_events", 30),
    BadgeDefinition("century_sage", "Century Sage", "100 days of sanctuary", "workspace_premium", 100),
    BadgeDefinition("community_explorer", "Community Explorer", "Saved 5+ community affirmations", "people", 0),
    BadgeDefinition("journal_pro", "Journal Pro", "Wrote 10+ journal entries", "book", 0),
    BadgeDefinition("vocal_champion", "Vocal Champion", "Completed 5 vocal affirmation sessions", "record_voice", 0),
    BadgeDefinition("sound_master", "Sound Master", "Used soundscapes 10+ times", "headphones", 0)
)

// Gratitude prompts (rotating daily)
val GRATITUDE_PROMPTS = listOf(
    "What made you smile today, even briefly?",
    "Name three things you're grateful for right now.",
    "Who has positively influenced your life this week?",
    "What is something your body did today that you're thankful for?",
    "What is a simple pleasure you enjoyed recently?",
    "What challenge are you grateful to have overcome?",
    "Who in your life are you most grateful for, and why?",
    "What is something you take for granted that deserves appreciation?",
    "What is a skill or talent you are grateful to have?",
    "What moment from the past week do you want to remember forever?",
    "What aspect of your home are you grateful for today.",
    "Name a book, song, or movie that has enriched your life.",
    "What is something in nature that fills you with wonder?",
    "What opportunity are you grateful to have right now?",
    "What is something that went better than expected today?",
    "Who made you feel seen or heard recently?",
    "What lesson are you grateful life has taught you?",
    "What is something new you learned that excites you?",
    "Name a place that makes you feel peaceful and why.",
    "What is an act of kindness you received recently?",
    "What about your morning routine are you grateful for?",
    "What technology or tool are you grateful for today?",
    "What is something you said today that you're proud of?",
    "Who would you like to thank but haven't yet?",
    "What part of your health are you most grateful for?",
    "What is a memory that always makes you feel warm inside?",
    "Name something in your life that was once difficult but is now easier.",
    "What is a quality in yourself that you appreciate?",
    "What problem do you have that many others would wish they could have?",
    "What is something coming up in your life that you're looking forward to?"
)

class SanctuaryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SanctuaryRepository(AppDatabase.getDatabase(application))

    // UI Screen navigation state
    private val _currentScreen = MutableStateFlow<SanctuaryScreen>(SanctuaryScreen.Onboarding)
    val currentScreen: StateFlow<SanctuaryScreen> = _currentScreen.asStateFlow()

    // Premium state - persisted in SharedPreferences
    private val prefs by lazy { application.getSharedPreferences("sanctuary_prefs", Context.MODE_PRIVATE) }
    private val _isPremiumUser = MutableStateFlow(
        prefs.getBoolean("is_premium_user", false)
    )
    val isPremiumUser: StateFlow<Boolean> = _isPremiumUser.asStateFlow()

    fun activatePremium() {
        _isPremiumUser.value = true
        prefs.edit().putBoolean("is_premium_user", true).apply()
    }

    fun togglePremiumStatus() {
        val newVal = !_isPremiumUser.value
        _isPremiumUser.value = newVal
        prefs.edit().putBoolean("is_premium_user", newVal).apply()
    }

    private val syncManager = com.aistudio.sanctuary.lkmzpq.database.FirebaseSyncManager(application, repository)
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()
    private val _lastSyncResult = MutableStateFlow<Boolean?>(null)
    val lastSyncResult: StateFlow<Boolean?> = _lastSyncResult.asStateFlow()

    private val _currentUserEmail = MutableStateFlow<String?>(syncManager.getCurrentUserEmail())
    val currentUserEmail: StateFlow<String?> = _currentUserEmail.asStateFlow()

    fun handleGoogleSignIn(idToken: String) {
        viewModelScope.launch {
            val success = syncManager.signInWithGoogle(idToken)
            if (success) {
                _currentUserEmail.value = syncManager.getCurrentUserEmail()
            }
        }
    }

    fun syncDataToCloud() {
        viewModelScope.launch {
            _isSyncing.value = true
            _lastSyncResult.value = null
            val success = syncManager.syncDataToCloud()
            _isSyncing.value = false
            _lastSyncResult.value = success
        }
    }

    // Filter goals
    val goalPreferences = repository.allGoalPreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allAffirmations = repository.allAffirmations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteAffirmations = repository.favoriteAffirmations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allStreakDates = repository.allStreakDates.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allReminders = repository.allReminders.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customAffirmations = repository.getCustomAffirmationsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allMoodLogs = repository.allMoodLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // NEW: Journal entries (mood logs with journal text)
    val journalEntries = repository.journalEntries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // NEW: Vision Board
    val visionBoardItems = repository.allVisionBoardItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // NEW: Earned Badges
    val earnedBadges = repository.allEarnedBadges.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // NEW: Community Picks
    val communityPicks: List<com.aistudio.sanctuary.lkmzpq.database.AffirmationEntity> get() = repository.getCommunityPicks()
    private val _savedCommunityCount = MutableStateFlow(prefs.getInt("saved_community_count", 0))
    fun saveCommunityAffirmation(text: String, category: String) {
        viewModelScope.launch {
            repository.insertAffirmation(
                com.aistudio.sanctuary.lkmzpq.database.AffirmationEntity(
                    text = text, category = category, customCreated = true, isFavorite = true
                )
            )
            val newCount = _savedCommunityCount.value + 1
            _savedCommunityCount.value = newCount
            prefs.edit().putInt("saved_community_count", newCount).apply()
            if (newCount >= 5 && !repository.hasBadge("community_explorer")) {
                val badge = com.aistudio.sanctuary.lkmzpq.database.EarnedBadgeEntity(
                    badgeId = "community_explorer",
                    earnedAtTimestamp = System.currentTimeMillis(),
                    streakCount = 0
                )
                repository.awardBadge(badge)
                _newlyUnlockedBadge.value = ALL_BADGES.find { it.id == "community_explorer" }
            }
        }
    }

    // NEW: SOS Grounding state
    private val _sosStep = MutableStateFlow(0) // 0=inactive, 1-5=sense countdown
    val sosStep: StateFlow<Int> = _sosStep.asStateFlow()

    private val _isSosActive = MutableStateFlow(false)
    val isSosActive: StateFlow<Boolean> = _isSosActive.asStateFlow()

    fun startSOS() { _isSosActive.value = true; _sosStep.value = 1 }
    fun nextSOSStep() { if (_sosStep.value < 5) _sosStep.value += 1 else completeSOS() }
    fun completeSOS() { _isSosActive.value = false; _sosStep.value = 0; navigateTo(SanctuaryScreen.Home) }
    fun dismissSOS() { _isSosActive.value = false; _sosStep.value = 0 }

    // NEW: Vocal Validation (say it aloud)
    private val _vocalSessionCount = MutableStateFlow(prefs.getInt("vocal_session_count", 0))
    val vocalSessionCount: StateFlow<Int> = _vocalSessionCount.asStateFlow()

    private val _isVocalActive = MutableStateFlow(false)
    val isVocalActive: StateFlow<Boolean> = _isVocalActive.asStateFlow()

    private val _vocalCountdown = MutableStateFlow(0)
    val vocalCountdown: StateFlow<Int> = _vocalCountdown.asStateFlow()

    fun startVocalAffirmation() {
        viewModelScope.launch {
            _isVocalActive.value = true
            for (i in 3 downTo 1) {
                _vocalCountdown.value = i
                delay(1000)
            }
            _vocalCountdown.value = 0
            // Simulate 3-second reading window
            delay(3000)
            completeVocalAffirmation()
        }
    }

    private fun completeVocalAffirmation() {
        _isVocalActive.value = false
        val newCount = _vocalSessionCount.value + 1
        _vocalSessionCount.value = newCount
        prefs.edit().putInt("vocal_session_count", newCount).apply()
        viewModelScope.launch {
            if (newCount >= 5 && !repository.hasBadge("vocal_champion")) {
                repository.awardBadge(
                    com.aistudio.sanctuary.lkmzpq.database.EarnedBadgeEntity(
                        badgeId = "vocal_champion",
                        earnedAtTimestamp = System.currentTimeMillis(),
                        streakCount = 0
                    )
                )
                _newlyUnlockedBadge.value = ALL_BADGES.find { it.id == "vocal_champion" }
            }
        }
    }

    // NEW: Font style preference
    private val _fontStyle = MutableStateFlow(
        prefs.getString("font_style", "Serif") ?: "Serif"
    )
    val fontStyle: StateFlow<String> = _fontStyle.asStateFlow()

    fun setFontStyle(style: String) {
        _fontStyle.value = style
        prefs.edit().putString("font_style", style).apply()
    }

    // NEW: Affirmation text color override (stored as ARGB hex string)
    private val _affirmationTextColorHex = MutableStateFlow(
        prefs.getString("affirmation_text_color", "#FFFAFAF0") ?: "#FFFAFAF0"
    )
    val affirmationTextColorHex: StateFlow<String> = _affirmationTextColorHex.asStateFlow()

    fun setAffirmationTextColor(hex: String) {
        _affirmationTextColorHex.value = hex
        prefs.edit().putString("affirmation_text_color", hex).apply()
    }

    // NEW: Journal AI companion response
    private val _journalAiResponse = MutableStateFlow<String?>(null)
    val journalAiResponse: StateFlow<String?> = _journalAiResponse.asStateFlow()

    fun generateJournalAiResponse(mood: String, journalText: String) {
        viewModelScope.launch {
            val goal = when {
                mood.contains("happy", true) || mood.contains("great", true) -> "Gratitude"
                mood.contains("sad", true) || mood.contains("low", true) -> "Self-Love"
                mood.contains("anx", true) || mood.contains("stress", true) -> "Peace"
                mood.contains("excit", true) -> "Success"
                else -> "Confidence"
            }
            delay(600)
            _journalAiResponse.value = AffirmationGenerator.generate(goal, 3)
        }
    }

    fun clearJournalAiResponse() { _journalAiResponse.value = null }

    // NEW: Soundscape play counter for Sound Master badge
    private val _soundscapePlayCount = MutableStateFlow(prefs.getInt("soundscape_play_count", 0))

    // NEW: Newly unlocked badge for animation
    private val _newlyUnlockedBadge = MutableStateFlow<BadgeDefinition?>(null)
    val newlyUnlockedBadge: StateFlow<BadgeDefinition?> = _newlyUnlockedBadge.asStateFlow()

    fun clearNewlyUnlockedBadge() { _newlyUnlockedBadge.value = null }

    // ── TTS / Speaking indicator ──────────────────────────────────────────────
    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    // ── Auto-play ─────────────────────────────────────────────────────────────
    private val _isAutoPlaying = MutableStateFlow(false)
    val isAutoPlaying: StateFlow<Boolean> = _isAutoPlaying.asStateFlow()

    fun toggleAutoPlay() {
        val newVal = !_isAutoPlaying.value
        _isAutoPlaying.value = newVal
        if (newVal) startAutoPlay()
    }

    // ── Journal Voice Recording ────────────────────────────────────────────────
    private val _isJournalRecording = MutableStateFlow(false)
    val isJournalRecording: StateFlow<Boolean> = _isJournalRecording.asStateFlow()

    private val _journalRecordingSeconds = MutableStateFlow(0)
    val journalRecordingSeconds: StateFlow<Int> = _journalRecordingSeconds.asStateFlow()

    private val _currentJournalVoicePath = MutableStateFlow<String?>(null)
    val currentJournalVoicePath: StateFlow<String?> = _currentJournalVoicePath.asStateFlow()

    private var journalRecordingTimerJob: kotlinx.coroutines.Job? = null
    private val voiceRecordingManager = com.aistudio.sanctuary.lkmzpq.ui.utils.VoiceRecordingManager(application)

    fun startJournalRecording() {
        viewModelScope.launch {
            try {
                val outputPath = "${application.cacheDir}/voice_${System.currentTimeMillis()}.mp4"
                _currentJournalVoicePath.value = outputPath
                voiceRecordingManager.startRecording(outputPath)
                _isJournalRecording.value = true
                _journalRecordingSeconds.value = 0
                journalRecordingTimerJob = viewModelScope.launch {
                    while (_isJournalRecording.value) {
                        kotlinx.coroutines.delay(1000)
                        _journalRecordingSeconds.value += 1
                    }
                }
            } catch (e: Exception) {
                _isJournalRecording.value = false
            }
        }
    }

    fun addMoodLog(moodScore: Int, moodLabel: String, reflection: String) {
        viewModelScope.launch {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateStr = format.format(Date())
            repository.insertMoodLog(
                MoodLogEntity(
                    dateStr = dateStr,
                    timestamp = System.currentTimeMillis(),
                    moodScore = moodScore,
                    moodLabel = moodLabel,
                    reflection = reflection
                )
            )
            
            checkJournalBadge()
        }
    }

    // NEW: Full journal entry with gratitude prompt and voice recording
    fun addJournalEntry(moodScore: Int, moodLabel: String, reflection: String, journalEntry: String, gratitudePrompt: String, voiceRecordPath: String? = null) {
        viewModelScope.launch {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateStr = format.format(Date())
            repository.insertMoodLog(
                MoodLogEntity(
                    dateStr = dateStr,
                    timestamp = System.currentTimeMillis(),
                    moodScore = moodScore,
                    moodLabel = moodLabel,
                    reflection = reflection,
                    journalEntry = journalEntry,
                    gratitudePrompt = gratitudePrompt,
                    voiceRecordPath = voiceRecordPath
                )
            )
            
            checkJournalBadge()
        }
    }

    private suspend fun checkJournalBadge() {
        if (!repository.hasBadge("journal_pro")) {
            val logs = repository.getAllMoodLogsSync()
            if (logs.size >= 5) {
                val badge = com.aistudio.sanctuary.lkmzpq.database.EarnedBadgeEntity(
                    badgeId = "journal_pro",
                    earnedAtTimestamp = System.currentTimeMillis(),
                    streakCount = 0
                )
                repository.awardBadge(badge)
                _newlyUnlockedBadge.value = ALL_BADGES.find { it.id == "journal_pro" }
            }
        }
    }

    fun deleteMoodLog(moodLog: MoodLogEntity) {
        viewModelScope.launch {
            repository.deleteMoodLog(moodLog)
        }
    }

    // NEW: Get today's gratitude prompt (rotating by day of year)
    fun getTodayGratitudePrompt(): String {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return GRATITUDE_PROMPTS[dayOfYear % GRATITUDE_PROMPTS.size]
    }

    // Dynamic current affirmation card parameters
    private val _currentAffirmationIndex = MutableStateFlow(0)
    val currentAffirmationIndex: StateFlow<Int> = _currentAffirmationIndex.asStateFlow()

    // Active Category Filter for Home
    private val _selectedHomeCategory = MutableStateFlow<String?>("All")
    val selectedHomeCategory: StateFlow<String?> = _selectedHomeCategory.asStateFlow()

    // Affirmation intensity filter ("gentle", "moderate", "bold", "all")
    // Default is "all" — intensity filter is opt-in by user in settings
    private val _affirmationIntensity = MutableStateFlow(
        run {
            val stored = prefs.getString("affirmation_intensity", "all") ?: "all"
            // Migrate old default "moderate" to "all" so existing installs show all categories
            if (stored == "moderate") {
                prefs.edit().putString("affirmation_intensity", "all").apply()
                "all"
            } else stored
        }
    )
    val affirmationIntensity: StateFlow<String> = _affirmationIntensity.asStateFlow()

    private val _currentAmbientTrack = MutableStateFlow(com.aistudio.sanctuary.lkmzpq.audio.AmbientTrack.NONE)
    val currentAmbientTrack: StateFlow<com.aistudio.sanctuary.lkmzpq.audio.AmbientTrack> = _currentAmbientTrack.asStateFlow()

    private val ambientAudioManager = com.aistudio.sanctuary.lkmzpq.audio.AmbientAudioManager(getApplication<Application>())

    fun setAmbientTrack(track: com.aistudio.sanctuary.lkmzpq.audio.AmbientTrack) {
        _currentAmbientTrack.value = track
        ambientAudioManager.playTrack(track)
        
        if (track != com.aistudio.sanctuary.lkmzpq.audio.AmbientTrack.NONE) {
            val newCount = _soundscapePlayCount.value + 1
            _soundscapePlayCount.value = newCount
            prefs.edit().putInt("soundscape_play_count", newCount).apply()
            
            viewModelScope.launch {
                if (newCount >= 5 && !repository.hasBadge("sound_master")) {
                    val badge = com.aistudio.sanctuary.lkmzpq.database.EarnedBadgeEntity(
                        badgeId = "sound_master",
                        earnedAtTimestamp = System.currentTimeMillis(),
                        streakCount = 0
                    )
                    repository.awardBadge(badge)
                    _newlyUnlockedBadge.value = ALL_BADGES.find { it.id == "sound_master" }
                }
            }
        }
    }
    fun setAffirmationIntensity(intensity: String) {
        _affirmationIntensity.value = intensity
        prefs.edit().putString("affirmation_intensity", intensity).apply()
    }

    // Personalized filtered affirmations list (with intensity filter)
    val filteredAffirmations = combine(
        allAffirmations,
        goalPreferences,
        selectedHomeCategory,
        affirmationIntensity
    ) { affirmations, preferences, selectCat, intensity ->
        val activeCategories = preferences.filter { it.isSelected }.map { it.category }
        affirmations.filter { aff ->
            val matchesCategorySelection = if (selectCat == null || selectCat == "All") {
                activeCategories.isEmpty() || activeCategories.contains(aff.category)
            } else {
                aff.category == selectCat
            }
            val matchesIntensity = intensity == "all" || aff.intensity == intensity || aff.customCreated
            matchesCategorySelection && matchesIntensity
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Search query keyword input
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchedAffirmations = combine(
        allAffirmations,
        searchQuery
    ) { affirmations, query ->
        if (query.isBlank()) {
            emptyList()
        } else {
            val dbResults = affirmations.filter {
                it.text.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
            if (dbResults.isNotEmpty()) {
                dbResults
            } else {
                // Generate inline fallback — no DB needed, no timing issue
                val gridToGoal = mapOf(
                    "SLEEP"               to "Peace",
                    "MIND"                to "Confidence",
                    "BODY"                to "Health",
                    "SOUL"                to "Gratitude",
                    "EXAM ANXIETY"        to "Exam Anxiety",
                    "GRIEF"               to "Grief",
                    "POSTPARTUM"          to "Postpartum",
                    "INTERVIEW"           to "Interview Prep",
                    "PUBLIC SPEAKING"     to "Public Speaking",
                    "BODY IMAGE"          to "Body Image",
                    "DEEP SLEEP MELODIES" to "Peace",
                    "MORNING CLARITY"     to "Confidence",
                    "FOREST BATHING"      to "Health",
                    "ANXIETY RELEASE"     to "Peace"
                )
                val goal = gridToGoal[query.uppercase()]
                    ?: if (AffirmationGenerator.availableGoals.any { it.equals(query, ignoreCase = true) }) query
                       else null
                if (goal != null) {
                    (1..5).map { mood ->
                        AffirmationEntity(
                            id = -(1000 + mood),
                            text = AffirmationGenerator.generate(goal, mood),
                            category = query.uppercase(),
                            customCreated = false,
                            intensity = when (mood) { 1, 2 -> "gentle"; 4, 5 -> "bold"; else -> "moderate" }
                        )
                    }
                } else {
                    emptyList()
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Deep Scan Web Feature State
    private val _isDeepScanning = MutableStateFlow(false)
    val isDeepScanning: StateFlow<Boolean> = _isDeepScanning.asStateFlow()

    private val _webResults = MutableStateFlow<List<AffirmationEntity>>(emptyList())
    val webResults: StateFlow<List<AffirmationEntity>> = _webResults.asStateFlow()

    fun startDeepScan(query: String) {
        if (query.isBlank() || _isDeepScanning.value) return
        viewModelScope.launch {
            _isDeepScanning.value = true
            _webResults.value = emptyList()
            delay(500)
            val webQuotes = listOf(
                "The mind is everything. What you think you become.",
                "Peace comes from within. Do not seek it without.",
                "In the midst of movement and chaos, keep stillness inside of you.",
                "The quieter you become, the more you are able to hear.",
                "Your calm mind is the ultimate weapon against your challenges.",
                "Nothing can bring you peace but yourself."
            ).shuffled().take(3).map {
                AffirmationEntity(text = "$it (Discovered for '$query')", category = "Web Discovery", customCreated = true)
            }
            _webResults.value = webQuotes
            _isDeepScanning.value = false
        }
    }

    fun clearWebResults() {
        _webResults.value = emptyList()
        _isDeepScanning.value = false
    }

    // NEW: AI Affirmation Generator state
    private val _generatedAffirmation = MutableStateFlow<String?>(null)
    val generatedAffirmation: StateFlow<String?> = _generatedAffirmation.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    fun generateAffirmation(goal: String, moodScore: Int) {
        viewModelScope.launch {
            _isGenerating.value = true
            delay(800) // Simulate generation time
            _generatedAffirmation.value = AffirmationGenerator.generate(goal, moodScore)
            _isGenerating.value = false
        }
    }

    fun clearGeneratedAffirmation() { _generatedAffirmation.value = null }

    // NEW: CBT Reframe state
    private val _reframedAffirmation = MutableStateFlow<String?>(null)
    val reframedAffirmation: StateFlow<String?> = _reframedAffirmation.asStateFlow()

    private val _isReframing = MutableStateFlow(false)
    val isReframing: StateFlow<Boolean> = _isReframing.asStateFlow()

    fun reframeAffirmation(originalText: String) {
        viewModelScope.launch {
            _isReframing.value = true
            delay(600) // Simulate cognitive processing time
            _reframedAffirmation.value = AffirmationGenerator.reframe(originalText)
            _isReframing.value = false
        }
    }

    fun clearReframedAffirmation() { _reframedAffirmation.value = null }

    // NEW: Daily Challenge state
    private val _isDailyChallengeCompleted = MutableStateFlow(
        prefs.getString("challenge_date", "") == SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    )
    val isDailyChallengeCompleted: StateFlow<Boolean> = _isDailyChallengeCompleted.asStateFlow()

    private val _challengeStep = MutableStateFlow(0) // 0-2 for 3 affirmations
    val challengeStep: StateFlow<Int> = _challengeStep.asStateFlow()

    private val _isChallengeActive = MutableStateFlow(false)
    val isChallengeActive: StateFlow<Boolean> = _isChallengeActive.asStateFlow()

    fun startDailyChallenge() {
        _challengeStep.value = 0
        _isChallengeActive.value = true
    }

    fun nextChallengeStep() {
        if (_challengeStep.value < 2) {
            _challengeStep.value += 1
        } else {
            completeDailyChallenge()
        }
    }

    fun completeDailyChallenge() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        prefs.edit().putString("challenge_date", today).apply()
        _isDailyChallengeCompleted.value = true
        _isChallengeActive.value = false
        recordReflectionForToday()
    }

    fun dismissChallenge() {
        _isChallengeActive.value = false
    }

    // Breath Timer Helper state
    private val _breathePhase = MutableStateFlow("BREATHE IN")
    val breathePhase: StateFlow<String> = _breathePhase.asStateFlow()

    private val _secondsRemaining = MutableStateFlow(720)
    val secondsRemaining: StateFlow<Int> = _secondsRemaining.asStateFlow()

    private val _isBreatheActive = MutableStateFlow(false)
    val isBreatheActive: StateFlow<Boolean> = _isBreatheActive.asStateFlow()

    // NEW: Breathing pattern (box, 4-7-8, standard)
    private val _breathingPattern = MutableStateFlow("STANDARD") // "STANDARD", "BOX", "478"
    val breathingPattern: StateFlow<String> = _breathingPattern.asStateFlow()

    fun setBreathingPattern(pattern: String) {
        _breathingPattern.value = pattern
        // Reset timer based on pattern
        _secondsRemaining.value = when (pattern) {
            "BOX" -> 480  // 8 mins
            "478" -> 360  // 6 mins
            else -> 720   // 12 mins
        }
    }

    // Soundscapes list (expanded)
    private val _soundscapes = MutableStateFlow(listOf(
        SoundscapeItem("rain", "Rain on Tin", "Rhythmic drumming for deep REM entry.", "rainy", 45),
        SoundscapeItem("binaural", "Cosmic Hum", "Low-frequency brown noise for stillness.", "waves", 60),
        SoundscapeItem("forest", "Ancient Pines", "Whispering winds and distant owl echoes.", "forest", 30, isPremium = true),
        SoundscapeItem("ocean", "Ocean Waves", "Slow rolling tides for deep relaxation.", "ocean", 45, isPremium = true),
        SoundscapeItem("fire", "Crackling Fire", "Warm hearth sounds for cozy mindfulness.", "fire", 30),
        SoundscapeItem("tibetan", "Tibetan Bowls", "Resonant singing bowls for deep meditation.", "tibetan", 20, isPremium = true),
        SoundscapeItem("whitenoise", "White Noise", "Pure white noise for focused concentration.", "noise", 60),
        SoundscapeItem("creek", "Mountain Creek", "Gentle babbling water for mental clarity.", "creek", 30, isPremium = true)
    ))
    val soundscapes: StateFlow<List<SoundscapeItem>> = _soundscapes.asStateFlow()

    private val _activeSoundscape = MutableStateFlow<SoundscapeItem?>(null)
    val activeSoundscape: StateFlow<SoundscapeItem?> = _activeSoundscape.asStateFlow()

    // Settings elements
    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("is_dark_theme", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // NEW: Sleep Timer support
    private val _sleepTimerRemainingMs = MutableStateFlow<Long?>(null)
    val sleepTimerRemainingMs: StateFlow<Long?> = _sleepTimerRemainingMs.asStateFlow()
    
    private var sleepTimerJob: kotlinx.coroutines.Job? = null

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes == 0) {
            _sleepTimerRemainingMs.value = null
            return
        }
        
        _sleepTimerRemainingMs.value = minutes * 60 * 1000L
        sleepTimerJob = viewModelScope.launch {
            while ((_sleepTimerRemainingMs.value ?: 0) > 0) {
                delay(1000)
                _sleepTimerRemainingMs.value = (_sleepTimerRemainingMs.value ?: 0) - 1000
            }
            // Timer finished, stop all sounds
            _sleepTimerRemainingMs.value = null
            stopAllSoundscapes()
        }
    }
    
    fun stopAllSoundscapes() {
        val updated = soundscapes.value.map { it.copy(isPlaying = false) }
        _soundscapes.value = updated
        _activeSoundscape.value = null
        
        val context = getApplication<Application>().applicationContext
        val intent = Intent(context, com.aistudio.sanctuary.lkmzpq.audio.AudioService::class.java).apply {
            action = com.aistudio.sanctuary.lkmzpq.audio.AudioService.ACTION_STOP_ALL
        }
        androidx.core.content.ContextCompat.startForegroundService(context, intent)
    }

    private val _currentTheme = MutableStateFlow(
        SanctuaryTheme.valueOf(prefs.getString("current_theme", SanctuaryTheme.CELESTIAL_DARK.name) ?: SanctuaryTheme.CELESTIAL_DARK.name)
    )
    val currentTheme: StateFlow<SanctuaryTheme> = _currentTheme.asStateFlow()

    fun setTheme(theme: SanctuaryTheme) {
        _currentTheme.value = theme
        prefs.edit().putString("current_theme", theme.name).apply()
    }

    fun toggleDarkTheme() {
        val newVal = !_isDarkTheme.value
        _isDarkTheme.value = newVal
        prefs.edit().putBoolean("is_dark_theme", newVal).apply()
    }

    private val _isCinematicBlurEnabled = MutableStateFlow(prefs.getBoolean("blur_enabled", true))
    val isCinematicBlurEnabled: StateFlow<Boolean> = _isCinematicBlurEnabled.asStateFlow()

    private val _customBackgroundUri = MutableStateFlow<String?>(prefs.getString("custom_background_uri", null))
    val customBackgroundUri: StateFlow<String?> = _customBackgroundUri.asStateFlow()

    fun setCustomBackgroundUri(uri: String?) {
        _customBackgroundUri.value = uri
        prefs.edit().putString("custom_background_uri", uri).apply()
    }

    private val _ambientFluidity = MutableStateFlow(75f)
    val ambientFluidity: StateFlow<Float> = _ambientFluidity.asStateFlow()

    private val _isDeepSanctuaryMode = MutableStateFlow(false)
    val isDeepSanctuaryMode: StateFlow<Boolean> = _isDeepSanctuaryMode.asStateFlow()

    // NEW: Onboarding completion tracking
    private val _hasCompletedOnboarding = MutableStateFlow(
        prefs.getBoolean("has_completed_onboarding", false)
    )
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

    fun completeOnboarding(selectedCategories: List<String>) {
        viewModelScope.launch {
            // Save selected goals
            selectedCategories.forEach { cat ->
                repository.saveGoalPreference(GoalPreferenceEntity(cat, true))
            }
            // Mark categories not selected as unselected
            val allCats = listOf("Confidence", "Gratitude", "Success", "Love", "Health", "Abundance", "Self-Love", "Peace")
            allCats.filter { it !in selectedCategories }.forEach { cat ->
                repository.saveGoalPreference(GoalPreferenceEntity(cat, false))
            }
            prefs.edit().putBoolean("has_completed_onboarding", true).apply()
            _hasCompletedOnboarding.value = true
        }
    }

    // NEW: Smart reminder time suggestion
    fun suggestOptimalReminderTime(): String {
        val dates = allStreakDates.value
        if (dates.isEmpty()) return "09:00"
        // Suggest morning if most streaks are early dates, evening otherwise
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (hour < 12) "08:00" else "21:00"
    }

    // Vision Board functions
    fun addToVisionBoard(affirmationId: Int, colorHex: String = "#1F2937") {
        viewModelScope.launch {
            val position = repository.getVisionBoardCount()
            repository.addToVisionBoard(
                VisionBoardItemEntity(
                    affirmationId = affirmationId,
                    colorHex = colorHex,
                    position = position
                )
            )
        }
    }

    fun removeFromVisionBoard(item: VisionBoardItemEntity) {
        viewModelScope.launch { repository.removeFromVisionBoard(item) }
    }

    private var breatheJob: Job? = null
    private val reminderScheduler = ReminderScheduler(application)

    fun stopJournalRecording() {
        journalRecordingTimerJob?.cancel()
        voiceRecordingManager.stopRecording()
        _isJournalRecording.value = false
        _journalRecordingSeconds.value = 0
    }

    fun clearJournalRecording() {
        _currentJournalVoicePath.value?.let { path ->
            val file = java.io.File(path)
            if (file.exists()) file.delete()
        }
        _currentJournalVoicePath.value = null
    }

    fun playJournalVoice(path: String) {
        voiceRecordingManager.playRecording(path) {}
    }

    init {
        viewModelScope.launch {
            repository.preseedIfNeeded()
        }
        startBreathLogic()
        viewModelScope.launch {
            allStreakDates.collect { dates ->
                checkAndAwardBadges(calculateStreak(dates))
            }
        }
    }

    fun navigateTo(screen: SanctuaryScreen) {
        _currentScreen.value = screen
    }

    fun setHomeCategoryFilter(category: String?) {
        _selectedHomeCategory.value = category
        _currentAffirmationIndex.value = 0
    }

    fun nextAffirmation() {
        val count = filteredAffirmations.value.size
        if (count > 0) {
            _currentAffirmationIndex.value = (_currentAffirmationIndex.value + 1) % count
            recordReflectionForToday()
        }
    }

    fun previousAffirmation() {
        val count = filteredAffirmations.value.size
        if (count > 0) {
            _currentAffirmationIndex.value = if (_currentAffirmationIndex.value - 1 < 0) {
                count - 1
            } else {
                _currentAffirmationIndex.value - 1
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        clearWebResults()

        if (query.isNotBlank()) {
            viewModelScope.launch {
                delay(150) // Let DB flow settle first
                val currentAffirmations = allAffirmations.value
                val matches = currentAffirmations.filter {
                    it.text.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
                }

                if (matches.isEmpty()) {
                    // Map grid labels to AffirmationGenerator goals
                    val gridToGoal = mapOf(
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
                        "DEEP SLEEP MELODIES" to "Peace",
                        "MORNING CLARITY"     to "Confidence",
                        "FOREST BATHING"      to "Health",
                        "ANXIETY RELEASE"     to "Peace"
                    )
                    val goal = gridToGoal[query.uppercase()] ?: query
                    val generator = AffirmationGenerator
                    for (mood in 1..5) {
                        val text = generator.generate(goal, mood)
                        repository.insertAffirmation(
                            AffirmationEntity(
                                text = text,
                                category = query.uppercase(),
                                customCreated = false,
                                intensity = when (mood) { 1, 2 -> "gentle"; 4, 5 -> "bold"; else -> "moderate" }
                            )
                        )
                    }
                }
            }
        }
    }


    fun toggleGoalPreference(pref: GoalPreferenceEntity) {
        viewModelScope.launch {
            repository.saveGoalPreference(pref.copy(isSelected = !pref.isSelected))
        }
    }

    fun toggleFavorite(affirmation: AffirmationEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(affirmation.id, !affirmation.isFavorite)
        }
    }

    fun addCustomAffirmation(text: String, category: String) {
        viewModelScope.launch {
            repository.insertAffirmation(
                AffirmationEntity(
                    text = text,
                    category = category,
                    customCreated = true,
                    intensity = "moderate"
                )
            )
        }
    }

    fun deleteAffirmation(affirmation: AffirmationEntity) {
        viewModelScope.launch { repository.deleteAffirmation(affirmation) }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            val newEnabledState = !reminder.isEnabled
            repository.updateReminderEnabled(reminder.id, newEnabledState)
            if (newEnabledState) {
                reminderScheduler.scheduleReminder(
                    id = reminder.id, timeStr = reminder.timeStr,
                    title = reminder.title, subtitle = reminder.subtitle
                )
            } else {
                reminderScheduler.cancelReminder(reminder.id)
            }
        }
    }

    fun testReminderAlarm(reminder: ReminderEntity) {
        sendLocalSystemNotification(
            title = "Sanctuary Reminds You: ${reminder.title}",
            message = "Time: ${reminder.timeStr} - ${reminder.subtitle}"
        )
    }

    fun updateReminder(reminder: com.aistudio.sanctuary.lkmzpq.database.ReminderEntity) {
        viewModelScope.launch { repository.updateReminder(reminder) }
    }

    fun deleteReminder(reminder: com.aistudio.sanctuary.lkmzpq.database.ReminderEntity) {
        viewModelScope.launch { repository.deleteReminder(reminder) }
    }

    fun insertReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.insertReminder(reminder)
            if (reminder.isEnabled) {
                reminderScheduler.scheduleReminder(
                    id = reminder.id, timeStr = reminder.timeStr,
                    title = reminder.title, subtitle = reminder.subtitle
                )
            }
        }
    }



    fun toggleCinematicBlur() { _isCinematicBlurEnabled.value = !_isCinematicBlurEnabled.value }
    fun updateAmbientFluidity(value: Float) { _ambientFluidity.value = value }

    fun toggleDeepSanctuaryMode() {
        val newVal = !_isDeepSanctuaryMode.value
        _isDeepSanctuaryMode.value = newVal
        val context = getApplication<Application>().applicationContext
        val hasPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else true

        if (hasPermission) {
            if (newVal) {
                sendLocalSystemNotification("Stillness Activated", "Deep Sanctuary Mode is now active.")
            } else {
                sendLocalSystemNotification("Stillness Deactivated", "Welcome back. Digital signals are gently restored.")
            }
        }
    }

    fun toggleSoundscape(item: SoundscapeItem) {
        val updated = soundscapes.value.map {
            if (it.id == item.id) it.copy(isPlaying = !it.isPlaying) else it
        }
        _soundscapes.value = updated
        val anyPlaying = updated.any { it.isPlaying }
        if (anyPlaying) {
            _activeSoundscape.value = updated.firstOrNull { it.isPlaying }
            if (_secondsRemaining.value == 0) _secondsRemaining.value = 5 * 60
        } else {
            _activeSoundscape.value = null
        }
    }

    fun updateSoundscapeVolume(id: String, volume: Float) {
        _soundscapes.value = soundscapes.value.map { if (it.id == id) it.copy(volume = volume) else it }
    }

    fun togglePlayPauseBreathe() { _isBreatheActive.value = !_isBreatheActive.value }

    private fun startBreathLogic() {
        breatheJob?.cancel()
        breatheJob = viewModelScope.launch {
            var phaseCount = 0
            while (true) {
                if (_isBreatheActive.value) {
                    if (_secondsRemaining.value > 0) { _secondsRemaining.value -= 1 }

                    // Pattern-based breathing cycles
                    when (_breathingPattern.value) {
                        "BOX" -> {
                            // Box: 4-4-4-4
                            phaseCount = (phaseCount + 1) % 16
                            when {
                                phaseCount < 4 -> _breathePhase.value = "BREATHE IN"
                                phaseCount < 8 -> _breathePhase.value = "HOLD"
                                phaseCount < 12 -> _breathePhase.value = "BREATHE OUT"
                                else -> _breathePhase.value = "HOLD"
                            }
                        }
                        "478" -> {
                            // 4-7-8 pattern
                            phaseCount = (phaseCount + 1) % 19
                            when {
                                phaseCount < 4 -> _breathePhase.value = "BREATHE IN"
                                phaseCount < 11 -> _breathePhase.value = "HOLD"
                                else -> _breathePhase.value = "BREATHE OUT"
                            }
                        }
                        else -> {
                            // Standard: 4-4-4
                            phaseCount = (phaseCount + 1) % 12
                            when {
                                phaseCount < 4 -> _breathePhase.value = "BREATHE IN"
                                phaseCount < 8 -> _breathePhase.value = "HOLD"
                                else -> _breathePhase.value = "BREATHE OUT"
                            }
                        }
                    }
                }
                delay(1000)
            }
        }
    }

    fun recordReflectionForToday() {
        viewModelScope.launch {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = format.format(Date())
            repository.recordStreakDate(todayStr)
            // Check badges after recording
            checkAndAwardBadges(calculateStreak(allStreakDates.value))
        }
    }

    fun removeReflectionDate(dateStr: String) {
        viewModelScope.launch { repository.removeStreakDate(dateStr) }
    }

    // NEW: Badge check and award
    private fun checkAndAwardBadges(currentStreak: Int) {
        viewModelScope.launch {
            ALL_BADGES.forEach { badge ->
                if (currentStreak >= badge.requiredStreakDays && !repository.hasBadge(badge.id)) {
                    repository.awardBadge(
                        EarnedBadgeEntity(
                            badgeId = badge.id,
                            earnedAtTimestamp = System.currentTimeMillis(),
                            streakCount = currentStreak
                        )
                    )
                    _newlyUnlockedBadge.value = badge
                }
            }
        }
    }

    fun calculateStreak(allDates: List<com.aistudio.sanctuary.lkmzpq.database.StreakDateEntity>): Int {
        if (allDates.isEmpty()) return 0
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val parsedActiveDates = allDates
            .distinctBy { it.dateStr }
            .mapNotNull {
                try {
                    format.parse(it.dateStr)?.let { d ->
                        val cal = Calendar.getInstance()
                        cal.time = d
                        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
                        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
                        cal.time
                    }
                } catch (e: Exception) { null }
            }.sortedDescending()

        if (parsedActiveDates.isEmpty()) return 0

        val calendar = Calendar.getInstance()
        calendar.time = Date()
        calendar.set(Calendar.HOUR_OF_DAY, 0); calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0); calendar.set(Calendar.MILLISECOND, 0)
        val today = calendar.time
        calendar.add(Calendar.DATE, -1)
        val yesterday = calendar.time

        val firstDate = parsedActiveDates.first()
        if (firstDate != today && firstDate != yesterday) return 0

        var streak = 0
        val checkCalendar = Calendar.getInstance()
        checkCalendar.time = today

        for (activeDate in parsedActiveDates) {
            if (activeDate == checkCalendar.time) {
                streak++
                checkCalendar.add(Calendar.DATE, -1)
            } else break
        }
        return streak
    }

    private fun sendLocalSystemNotification(title: String, message: String) {
        val context = getApplication<Application>().applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "sanctuary_reminders"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Sanctuary Mindful Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Heads up wellness reminders and silent states"
                enableLights(true); lightColor = android.graphics.Color.YELLOW
            }
            notificationManager.createNotificationChannel(channel)
        }
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(title).setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true)
        val notificationId = (System.currentTimeMillis() % 10000).toInt()
        notificationManager.notify(notificationId, builder.build())
    }

    private fun startAutoPlay() {
        viewModelScope.launch {
            while (_isAutoPlaying.value) {
                kotlinx.coroutines.delay(3000)
                if (_isAutoPlaying.value) {
                    nextAffirmation()
                } else {
                    _isAutoPlaying.value = false
                }
            }
        }
    }

    private val _notificationsEnabled = MutableStateFlow(
        prefs.getBoolean("notifications_enabled", false)
    )
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _notificationFrequency = MutableStateFlow(
        prefs.getInt("notification_frequency", 3)
    )
    val notificationFrequency: StateFlow<Int> = _notificationFrequency.asStateFlow()

    fun toggleNotifications(enabled: Boolean) {
        _notificationsEnabled.value = enabled
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
        if (enabled) {
            scheduleNotifications(getApplication<Application>())
        } else {
            cancelNotifications(getApplication<Application>())
        }
    }

    fun setNotificationFrequency(timesPerDay: Int) {
        _notificationFrequency.value = timesPerDay
        prefs.edit().putInt("notification_frequency", timesPerDay).apply()
        if (_notificationsEnabled.value) {
            scheduleNotifications(getApplication<Application>())
        }
    }

    private fun scheduleNotifications(context: Context) {
        val intervalHours = maxOf(1L, 24L / _notificationFrequency.value)
        val workRequest = androidx.work.PeriodicWorkRequestBuilder<com.aistudio.sanctuary.lkmzpq.workers.AffirmationWorker>(
            intervalHours, java.util.concurrent.TimeUnit.HOURS
        ).build()
        androidx.work.WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "DailyAffirmations",
            androidx.work.ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    private fun cancelNotifications(context: Context) {
        androidx.work.WorkManager.getInstance(context).cancelUniqueWork("DailyAffirmations")
    }

    override fun onCleared() {
        super.onCleared()
    }
}

class SanctuaryViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SanctuaryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SanctuaryViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
