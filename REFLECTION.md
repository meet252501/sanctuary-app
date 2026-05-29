# 📖 Sanctuary App — Developer Reflection

## What Is Sanctuary?

Sanctuary is a mindfulness and affirmation Android app built with Jetpack Compose and MVVM architecture. It delivers personalized daily affirmations, guided breathing sessions, mood journaling, ambient soundscapes, 5-4-3-2-1 grounding, and an AI-assisted CBT reframing feature — all in a premium dark-mode UI.

---

## ✅ What Was Easy

### 1. Jetpack Compose UI
Compose made it natural to build the animated, layered UI Sanctuary required. Features like `AnimatedContent`, `AnimatedVisibility`, `InfiniteTransition`, and the gesture-based swipe card came together quickly. The declarative model meant UI state and animations were colocated, reducing mental overhead.

### 2. Room Database + StateFlow
The MVVM pipeline — Room DAOs → Repository → StateFlow in ViewModel → `collectAsStateWithLifecycle` in Composables — is clean and battle-tested. Once the initial schema was defined, adding new features (vision board, voice path in mood logs) was just adding entities and flows.

### 3. On-Device AI Affirmation Generator
Building the `AffirmationGenerator` object was surprisingly satisfying. A single `generate(goal, moodScore)` call produces deeply contextual affirmations without any network request. The CBT reframe function (`reframe()`) adds a "bridging thought" layer that makes hard-to-believe affirmations accessible — this felt genuinely useful and required no ML library.

### 4. WorkManager + AlarmManager Integration
Daily affirmation notifications via `WorkManager` and precise mindful reminders via `AlarmManager` (with `USE_EXACT_ALARM` permission handling for Android 12+) worked reliably. The `BootReceiver` correctly reschedules alarms after device restart.

---

## 🔴 What Was Difficult

### 1. ViewModel Complexity at Scale
The `SanctuaryViewModel` grew to 1300+ lines managing 12+ screens, audio state, recording state, badges, streak tracking, TTS, themes, and reminders. Some code sections became orphaned during rapid iteration, causing non-obvious build failures that required careful surgical fixes:
- Orphaned `catch` blocks from incomplete TTS initialization
- Missing `_isAutoPlaying` and `_isJournalRecording` StateFlow declarations that were referenced but never declared
- The `SanctuaryTheme.CELESTIAL` enum reference (actual name: `CELESTIAL_DARK`) causing a runtime `IllegalArgumentException`

**Lesson**: Large ViewModels need to be split by domain (e.g., `AudioViewModel`, `JournalViewModel`) and incremental feature additions must always be paired with compilation checks.

### 2. Missing Audio Package
The entire `com.aistudio.sanctuary.lkmzpq.audio` package (`AudioService`, `AmbientAudioManager`, `AmbientTrack`) was referenced in the ViewModel but never created. This was a **build-breaking** omission. The `AudioService` needed to be a proper foreground service (Android requires foreground services for background audio on O+), adding notification channel boilerplate on top.

### 3. Resource Management
The `ui/utils/SoundManager` used compile-time `R.raw.chime_soft` and `R.raw.bell_deep` references with no corresponding files in `res/raw/`. This caused a double problem: compile failure (missing R constant) and potential runtime crash. Switching to `getIdentifier()` dynamic lookup decoupled the build from the audio asset presence.

### 4. SOSScreen State Isolation
The SOSScreen was accidentally hardcoded with `val sosStep = 0` and `val isSosActive = false`, making the entire 5-4-3-2-1 grounding feature non-functional at runtime despite the ViewModel having perfectly implemented `startSOS()`, `nextSOSStep()`, `completeSOS()`, and `dismissSOS()` functions. The fix was simple but the bug was subtle — local variables shadowing ViewModel state.

### 5. Sealed Interface Exhaustiveness
`SanctuaryScreen.SOS` was defined in the sealed interface but missing from both the `getScreenOrder()` function and the `when (screen)` block in `SanctuaryMainLayout`. In Kotlin, non-exhaustive `when` on a sealed type triggers a compiler warning but doesn't always fail — which meant this could have shipped silently broken.

---

## 💭 What I'd Change

### 1. Split the ViewModel
I'd break `SanctuaryViewModel` into focused sub-ViewModels:
- `AffirmationViewModel` — home feed, favorites, auto-play
- `WellnessViewModel` — breathe, SOS, sleep
- `JournalViewModel` — mood logs, voice recording
- `SettingsViewModel` — theme, notifications, premium

### 2. Dependency Injection (Hilt)
Currently the Repository is instantiated directly in the ViewModel. With Hilt, the audio managers, schedulers, and database would be properly scoped and testable.

### 3. More Robust Migration Strategy
`MIGRATION_6_7` + `fallbackToDestructiveMigration()` is risky. I'd use a dedicated migration test suite and remove the destructive fallback in production.

### 4. Real TTS Voice Selection
The TTS initialization code was partially removed during refactoring. I'd implement a proper voice picker using `TextToSpeech.OnInitListener` with a ranked voice selection (female, enhanced, locale-matched).

### 5. UI Tests
The app has `testTag` annotations on key elements but no actual Compose UI test suite. Adding `ComposeTestRule` tests for the core user flows (daily challenge, journal entry, breathe session) would have caught the SOSScreen hardcoding bug immediately.

---

## 📊 Architecture Summary

```
MainActivity
    └── SanctuaryMainLayout (Compose)
            ├── AnimatedContent(screen) → 13 screens
            ├── SanctuaryTopBar
            └── SanctuaryFloatingDock
                    ↑
            SanctuaryViewModel (MVVM brain)
                    ├── SanctuaryRepository
                    │       └── AppDatabase (Room v7)
                    │               ├── AffirmationDao
                    │               ├── MoodLogDao
                    │               ├── GoalPreferenceDao
                    │               ├── ReminderDao
                    │               └── VisionBoardDao
                    ├── AmbientAudioManager (audio package)
                    ├── VoiceRecordingManager (journal)
                    └── ReminderScheduler (AlarmManager)
```

---

## 🤖 AI-Assisted Development Notes

AI assistance was used throughout to:
- Generate the initial affirmation template corpus (8 categories × 5 mood levels × 5 affirmations each)
- Structure Room entity migrations cleanly
- Debug the broken ViewModel sections (orphaned code fragments, missing state variables)
- Write the CBT reframe bridging thought logic
- Design the `AffirmationWorker` notification with category-specific emoji

The most valuable use was **deep code scanning** — systematically identifying the 7 critical build errors that would have prevented the app from compiling at all.
