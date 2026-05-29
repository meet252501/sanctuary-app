<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="120" alt="Sanctuary Logo"/>

# 🌙 Sanctuary

### *Your Personal Mindfulness & Affirmation Companion*

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-26-orange)](https://developer.android.com/studio/releases/platforms)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-35-blue)](https://developer.android.com/studio/releases/platforms)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**A premium AI-powered mindfulness app featuring personalized affirmations, guided breathing, mood journaling, ambient soundscapes, and a 5-4-3-2-1 grounding system — all in a stunning dark-mode Compose UI.**

[Features](#-features) • [Architecture](#-architecture) • [Setup](#-setup) • [Screenshots](#-screenshots) • [Reflection](#-reflection)

</div>

---

## ✨ Features

### 🧘 Core Wellbeing
| Feature | Description |
|---------|-------------|
| **Daily Affirmations** | 400+ curated affirmations across 8 goal categories (Confidence, Gratitude, Love, Health, Success, Peace, Self-Love, Abundance) |
| **AI CBT Reframing** | Powered by Gemini API — turns hard-to-believe affirmations into bridging thoughts you can actually practice |
| **Guided Breathing** | Animated breathing session timer with phase indicators (Inhale → Hold → Exhale → Rest) |
| **Gratitude Journal** | Daily prompts, mood scoring, short reflections, and past entry history |
| **5-4-3-2-1 SOS Grounding** | Emergency anxiety tool that walks through the 5 senses with animated guidance |
| **Sleep Sounds** | Ambient audio player with looping soundscape support (rain, ocean, forest, fire, and more) |

### 🎯 Personalization
| Feature | Description |
|---------|-------------|
| **Goal Categories** | Choose which affirmation categories you want to focus on |
| **Vision Board** | Pin your favourite affirmations into a beautiful personal vision board |
| **5 Premium Themes** | Celestial Dark, Enchanted Forest, Deep Ocean, Sunset Aura, Cherry Blossom |
| **Smart Reminders** | Precise AlarmManager reminders with custom time and message |
| **Daily Challenge** | 3-affirmation daily challenge with badge rewards |

### 📊 Growth Tracking
| Feature | Description |
|---------|-------------|
| **Streak System** | Tracks consecutive daily engagement |
| **Badge System** | Unlockable badges for milestones (First Step, Week Warrior, etc.) |
| **Growth Dashboard** | Visualize your mood trends and streak history |
| **Mood Logs** | Emoji-based mood tracking with labels and reflection notes |

### 🔔 Smart Notifications
- **WorkManager** daily affirmation push notifications with category emoji
- **AlarmManager** precise mindful reminder scheduling
- **Boot Receiver** that reschedules alarms after device restart
- **Home Screen Widget** showing a fresh affirmation with one-tap refresh

---

## 🏗 Architecture

```
┌─────────────────────────────────────────────────────────┐
│                      MainActivity                        │
│              (Deep-link & shortcut handling)             │
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────┐
│                SanctuaryMainLayout                       │
│         AnimatedContent → 13 Screens (Compose)          │
│    SanctuaryTopBar    ╱    SanctuaryFloatingDock         │
└──────────────────────┬──────────────────────────────────┘
                       │ collectAsStateWithLifecycle
┌──────────────────────▼──────────────────────────────────┐
│              SanctuaryViewModel (MVVM Brain)             │
│  StateFlow<*> for every screen • viewModelScope.launch   │
│  ┌────────────┐  ┌──────────────┐  ┌─────────────────┐  │
│  │  Audio Mgr │  │ VoiceRecord  │  │ReminderScheduler│  │
│  └────────────┘  └──────────────┘  └─────────────────┘  │
└──────────────────────┬──────────────────────────────────┘
                       │ suspend fun / Flow
┌──────────────────────▼──────────────────────────────────┐
│             SanctuaryRepository                          │
│      Pre-seeds DB on first launch (preseedIfNeeded)      │
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────┐
│         AppDatabase (Room v7 — SQLite)                   │
│  AffirmationDao  MoodLogDao  GoalPreferenceDao           │
│  ReminderDao     VisionBoardDao  StreakDao                │
└─────────────────────────────────────────────────────────┘
```

**Pattern:** MVVM + Repository + Room + StateFlow + Jetpack Compose

**Key Libraries:**
```toml
[libraries]
compose-bom        = "2024.05.00"
room               = "2.6.1"
lifecycle-viewmodel= "2.8.7"
work-runtime       = "2.9.1"
firebase-bom       = "33.7.0"
generativeai       = "0.9.0"   # Gemini SDK
```

---

## 📱 Screens

| Screen | Description |
|--------|-------------|
| **Onboarding** | Goal category selection on first launch |
| **Home** | Swipeable affirmation card, daily challenge, mood log |
| **Explore** | Browse all affirmations by category with search |
| **Favorites** | Saved affirmations with share & vision board actions |
| **Breathe** | Guided breathing session with animated circle |
| **Sleep** | Ambient soundscape mixer with premium tracks |
| **Journal** | Gratitude journal with mood tracking |
| **Vision Board** | Drag-and-drop affirmation board |
| **Growth Dashboard** | Streak, badges, and mood charts |
| **Reminders** | Custom mindful reminder scheduler |
| **SOS** | 5-4-3-2-1 grounding for anxiety moments |
| **Settings** | Theme, notifications, data export |
| **Paywall** | Premium upgrade screen |

---

## 🚀 Setup

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17+
- Android SDK 26+

### 1. Clone the Repository
```bash
git clone https://github.com/meet252501/sanctuary-app.git
cd sanctuary-app
```

### 2. Configure the Gemini API Key
Create a `local.properties` file in the project root:
```properties
sdk.dir=YOUR_ANDROID_SDK_PATH
GEMINI_API_KEY=your_gemini_api_key_here
```
> Get a free Gemini API key at [Google AI Studio](https://aistudio.google.com)

### 3. Firebase Setup (Optional)
The app uses Firebase for optional cloud sync. Replace `app/google-services.json` with your own from the Firebase Console, or remove the `FirebaseSyncManager` calls to run fully offline.

### 4. Build & Run
```bash
./gradlew assembleDebug
# or open in Android Studio and click Run ▶
```

---

## 🤖 AI-Assisted Development

This app was built with significant AI assistance using **Google AI Studio (Gemini)**. Key AI contributions:

- **Affirmation Corpus Generation** — 400+ affirmations across 8 categories × 5 mood levels, each carefully tuned to feel authentic not generic
- **CBT Reframe Logic** — The `reframe()` function generates "bridging thoughts" that make hard affirmations psychologically accessible
- **Architecture Planning** — MVVM + Repository + Room schema designed through iterative AI-assisted review
- **Bug Detection & Fixing** — Deep code scan identified 7 critical build-breaking errors:
  - Missing `audio` package (AudioService, AmbientAudioManager, AmbientTrack)
  - Broken ViewModel with orphaned code fragments
  - `CELESTIAL` vs `CELESTIAL_DARK` enum name mismatch
  - SOSScreen hardcoded non-functional state
  - SoundManager compile-time R.raw crash
  - Missing SOS case in navigation when block
- **Code Review** — Systematic analysis of threading patterns, permission handling, and Android 12+ compatibility

---

## 📝 Reflection

See [REFLECTION.md](REFLECTION.md) for a full honest write-up covering:
- What was easy (Compose animations, Room + StateFlow pipeline, on-device AI)
- What was hard (ViewModel complexity at scale, missing audio package, resource management)
- What I'd change (split ViewModel, add Hilt DI, add Compose UI tests)

---

## 📁 Project Structure

```
sanctuary/
├── app/src/main/java/com/aistudio/sanctuary/lkmzpq/
│   ├── audio/                    # Ambient audio service & manager
│   │   ├── AmbientAudioManager.kt
│   │   ├── AmbientTrack.kt
│   │   └── AudioService.kt
│   ├── database/                 # Room DB, DAOs, Repository, migrations
│   │   ├── Database.kt
│   │   ├── SanctuaryRepository.kt
│   │   ├── PrepopulatedData.kt
│   │   └── FirebaseSyncManager.kt
│   ├── ui/
│   │   ├── screens/              # 13 Composable screens
│   │   ├── components/           # Shared Compose components
│   │   ├── viewmodels/           # SanctuaryViewModel + SanctuaryScreen
│   │   ├── utils/                # ShareHelper, ExportHelper, SoundManager
│   │   ├── AffirmationGenerator.kt  # On-device AI (no API key needed)
│   │   ├── AffirmationWidgetProvider.kt
│   │   ├── ReminderScheduler.kt
│   │   ├── BootReceiver.kt
│   │   └── SanctuaryTheme.kt
│   ├── utils/                    # ImageShareHelper
│   ├── workers/                  # AffirmationWorker (WorkManager)
│   └── MainActivity.kt
├── app/src/main/res/
│   ├── layout/widget_affirmation.xml
│   ├── xml/                      # Widget info, file_paths, shortcuts
│   └── values/                   # Colors, strings, themes
├── REFLECTION.md
└── README.md
```

---

## 🔐 Security

- API keys stored in `local.properties` (gitignored)
- `.env` file gitignored
- `debug.keystore` and `debug.keystore.base64` gitignored
- FileProvider configured for secure file sharing
- `FLAG_IMMUTABLE` on all PendingIntents (Android 12+ compliant)

---

## 📄 License

```
MIT License — Copyright (c) 2026 Meet Sutariya
Permission is granted to use, copy, modify, and distribute this software.
```

---

<div align="center">
Built with ❤️ using Jetpack Compose, Room, and Gemini AI
<br/>
<i>Sanctuary — because your mind deserves a safe space.</i>
</div>
