<div align="center">

# 🕌 البَيان — Al-Bayan
### Comprehensive Islamic Companion & Productivity Application for Android

[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-059669?style=for-the-badge&logo=android&logoColor=white)](#)
[![Language](https://img.shields.io/badge/Kotlin-2.2-0D9488?style=for-the-badge&logo=kotlin&logoColor=white)](#)
[![UI](https://img.shields.io/badge/Jetpack%20Compose-Material%203-10B981?style=for-the-badge&logo=jetpackcompose&logoColor=white)](#)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean%20Repository-D97706?style=for-the-badge)](#)
[![Direction](https://img.shields.io/badge/Layout-Native%20RTL%20(Arabic)-047857?style=for-the-badge)](#)

**Al-Bayan (البيان)** is a modern, native Android application built with **Kotlin** and **Jetpack Compose** that unifies Quran audio streaming, interactive Mushaf reading with **Tafseer Al-Muyassar**, location-aware prayer schedules with live countdowns, a hardware-sensor **Qibla compass**, categorized daily **Adhkar**, and a tactile **Tasbih** counter into a cohesive Right-to-Left (RTL) experience.

</div>

---

## ✨ Key Features

### 1. 🏠 Smart Dashboard & Live Prayer Engine
- **Time-Aware Arabic Greeting**: Dynamically adapts between morning (*صباح الخير والبركة*) and evening (*مساء السكينة والطمأنينة*) over an emerald-teal architectural hero card.
- **Next Prayer Countdown (`HH:MM:SS`)**: Real-time 1-second coroutine ticker that calculates the exact time remaining until the next prayer and seamlessly rolls over from today's **Isha** to tomorrow's **Fajr**.
- **6-Time Prayer Schedule & Hijri Date**: Displays **Fajr, Sunrise, Dhuhr, Asr, Maghrib, and Isha** alongside the current Hijri date and GPS/city location badge.
- **Daily Hadith & Quick Resume**: Curated authentic Hadith of the day with one-tap favorite/share actions, recent audio/reading activity, and saved Ayah bookmarks preview.

### 2. 🎧 Gapless Quran Audio Streamer & Full-Screen Player
- **Singleton Audio Engine**: Built around a standalone `AudioPlaybackController` outside the Compose UI render cycle so recitation continues uninterrupted across screen navigation.
- **Reciter Directory & Live Search**: Fetches renowned reciters via the MP3Quran v3 API with instant Arabic filtering and automatic 114-Surah queue construction.
- **Advanced Playback Controls**:
  - **Queue & Shuffle**: Maintains both ordered (`queue`) and randomized (`shuffledQueue`) playlists.
  - **Repeat Modes**: Cycle between `RepeatMode.OFF`, `RepeatMode.ALL`, and `RepeatMode.ONE`.
  - **Playback Speed**: Variable speed control (`0.75x`, `1.0x`, `1.25x`, `1.5x`) via Android `PlaybackParams`.
  - **Sleep Timer**: Configurable auto-pause countdown (`15m`, `30m`, `60m`).
  - **Persistent Mini-Player & Full-Screen Overlay**: Docked mini-player bar across all tabs that expands into an immersive full-screen player with integrated Queue and Verse Reader panels.

### 3. 📖 Interactive Mushaf Reader & Tafseer Al-Muyassar
- **Authentic Typography**: Bundled **Amiri** font for Surah headers and Arabic display, paired with **Noto Naskh Arabic** for UI legibility. Quranic verses are displayed as per-ayah images.
- **Customizable Reading Experience**: Real-time Arabic font size slider (`18sp` – `48sp`) with live preview.
- **Ayah Action Sheet**: Tapping any verse opens a modal bottom sheet to:
  - Read **Tafseer Al-Muyassar** (`ar.muyassar`) fetched on demand.
  - Bookmark or unbookmark the verse to local Room storage.
  - Copy the formatted verse and Surah reference to the system clipboard.
  - Share the verse and its Tafseer via the native Android share sheet.

### 4. 🧭 Islamic Productivity Suite
- **Categorized Adhkar (الأذكار)**: Dedicated tabs for **Morning (أذكار الصباح)**, **Evening (أذكار المساء)**, and **Sleep (أذكار النوم)** with tap-to-increment counters, virtue descriptions, per-item progress bars, and category completion tracking.
- **Haptic Digital Tasbih (المسبحة الإلكترونية)**: Interactive circular progress ring with native Android hardware vibration feedback (`VibrationEffect` / `HapticFeedbackConstants`), selectable Dhikr phrases, round counter, and target presets (`33`, `99`, `100`, `1000`).
- **Sensor Qibla Compass (اتجاه القبلة)**: Combines device rotation/magnetometer sensors (`Sensor.TYPE_ROTATION_VECTOR`, `TYPE_ACCELEROMETER`, `TYPE_MAGNETIC_FIELD`) with Great-Circle spherical trigonometry toward the Kaaba in Makkah (`21.4225° N, 39.8262° E`), plus quick city presets and manual emulator calibration.

### 5. 💾 Offline-First Persistence & JSON Portability
- **Room Database + Jetpack DataStore**: Persists bookmarked Ayahs, favorite Surahs, favorite Hadiths, recent activity logs, Adhkar progress, Tasbih counters, theme mode, font size, and prayer calculation method.
- **Zero-Permission JSON Backup & Restore**: Export all user data to an `al-bayan-backup.json` file via the Android Storage Access Framework (`CreateDocument` / `OpenDocument`) or clipboard JSON import/export, plus a one-tap **Factory Reset**.

---

## 🏗️ System Architecture

```
┌────────────────────────────────────────────────────────────────────────────┐
│                   Jetpack Compose UI Layer (Forced RTL)                    │
│                                                                            │
│  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  ┌──────────────┐ │
│  │DashboardScreen│  │  QuranScreen  │  │ProductivityScr│  │SettingsScreen│ │
│  │ • Hero Banner │  │ • Reciter List│  │ • Adhkar Tabs │  │ • Dark Mode  │ │
│  │ • Next Prayer │  │ • 114 Surahs  │  │ • HapticTasbih│  │ • Font Scale │ │
│  │ • 6-Time Grid │  │ • Mushaf View │  │ • Qibla Dial  │  │ • Calc Method│ │
│  │ • Hadith/Marks│  │ • Tafseer Btm │  │ • Prayer List │  │ • JSON I/O   │ │
│  └───────┬───────┘  └───────┬───────┘  └───────┬───────┘  └──────┬───────┘ │
│          │                  │                  │                 │         │
│  ┌───────┴──────────────────┴──────────────────┴─────────────────┴───────┐ │
│  │         MiniPlayerBar (Persistent)  ◄──►  FullScreenPlayerOverlay     │ │
│  └───────────────────────────────────┬───────────────────────────────────┘ │
└──────────────────────────────────────┼─────────────────────────────────────┘
                                       ▼
┌────────────────────────────────────────────────────────────────────────────┐
│                      ViewModel & Domain State Layer                        │
│                                                                            │
│  • AlBayanViewModel (StateFlows, 1s Prayer Countdown Ticker, Location Sync)│
│  • AudioPlaybackController (Singleton MediaPlayer, Queue, Shuffle, Timer)  │
│  • QiblaSensorController (SensorEventListener + Spherical Bearing Math)    │
└──────────────────┬───────────────────────────────────────┬─────────────────┘
                   ▼                                       ▼
┌──────────────────────────────────────┐ ┌───────────────────────────────────┐
│     Local Persistence (Offline)      │ │       Remote Islamic APIs         │
│  • Room Database (AlBayanDatabase)   │ │  • MP3Quran v3 (Reciters & Audio) │
│  • Preferences DataStore             │ │  • AlQuran Cloud (Surah & Tafseer)│
│  • SAF JSON Backup & Restore Engine  │ │  • AlAdhan v1 (Timings & Hijri)   │
└──────────────────────────────────────┘ └───────────────────────────────────┘
```

---

## 🌐 External APIs & Data Sources

| Feature | Provider | Endpoint |
| :--- | :--- | :--- |
| **Quran Reciters & Audio Streams** | MP3Quran API v3 | `https://www.mp3quran.net/api/v3/reciters?language=ar` |
| **Quranic Surah Text (Uthmani)** | AlQuran Cloud API | `https://api.alquran.cloud/v1/surah/{id}` |
| **Verse Tafseer (Al-Muyassar)** | AlQuran Cloud API | `https://api.alquran.cloud/v1/ayah/{id}:{ayah}/editions/ar.muyassar` |
| **Prayer Times & Hijri Calendar** | AlAdhan API v1 | `https://api.aladhan.com/v1/timings/{DD-MM-YYYY}?latitude={lat}&longitude={lng}&method={id}&timezonestring={IANA-zone}` |
| **App update check** | This repository | `https://raw.githubusercontent.com/zapks-cloud/al-bayan/main/update.json` |
| **Quran Ayah Images** | [thetruetruth/quran-verses-image](https://github.com/thetruetruth/quran-verses-image) (MIT) via jsDelivr CDN | `https://cdn.jsdelivr.net/gh/thetruetruth/quran-verses-image@1d5e514/images/verse/{surah}_{ayah}.png` |

> **Quran display** uses per-ayah images (one image per verse, each with its number in the ayah-end ornament), fetched on demand from the jsDelivr CDN, pinned to commit `1d5e514d32c6e823e2ca57ab727e6c481ae01d69` of the quran-verses-image project (MIT license). They are never bundled in the app or this repository. Attribution: thetruetruth/quran-verses-image. The full Uthmani Quran text is bundled in the app as the offline data layer for the reader, tafseer, search, bookmarks and copy/share.

> **Resilient Offline Fallback**: All remote data sources include graceful fallbacks (default reciters, core Surah verses, and Makkah coordinates `21.4225, 39.8262`) so the app remains responsive even when offline or when location permissions are declined.

---

## 🛠️ Tech Stack

- **Language**: Kotlin 2.2 (`Coroutines`, `StateFlow`, `Flow`)
- **UI Framework**: Jetpack Compose + Material Design 3 (`enableEdgeToEdge`, custom `Canvas` geometric backdrops, forced `LayoutDirection.Rtl`)
- **Typography**: Locally bundled Google Fonts (`Amiri` & `Noto Naskh Arabic` in `res/font/`)
- **Local Storage**: AndroidX Room (`2.7.0` with KSP) & Jetpack DataStore Preferences (`1.1.7`)
- **Networking & Images**: OkHttp / Retrofit + Coil Compose (`AsyncImage`)
- **Hardware & System APIs**:
  - `android.media.MediaPlayer` & `PlaybackParams`
  - `android.hardware.SensorManager` (`TYPE_ROTATION_VECTOR`, `TYPE_ACCELEROMETER`, `TYPE_MAGNETIC_FIELD`)
  - `com.google.android.gms.location.FusedLocationProviderClient`
  - `android.os.Vibrator` / `VibrationEffect`
  - `ActivityResultContracts.CreateDocument` & `OpenDocument` (Storage Access Framework)

---

## 📂 Project Structure

```text
app/src/main/
├── AndroidManifest.xml                  # Permissions (Internet, Vibrate, Location) & RTL config
├── java/com/zaid/albayan/
│   ├── MainActivity.kt                  # App entry point, RTL Scaffold, SAF & Permission launchers
│   ├── data/
│   │   ├── IslamicConstants.kt          # 114 Surahs metadata, Adhkar, Hadiths & calculation methods
│   │   ├── Models.kt                    # Core domain data classes & enums
│   │   ├── local/
│   │   │   └── AlBayanDatabase.kt       # Room entities, DAOs & database singleton
│   │   ├── remote/
│   │   │   └── IslamicApiService.kt     # MP3Quran, AlQuran Cloud & AlAdhan network client
│   │   └── repository/
│   │       └── AlBayanRepository.kt     # Unified Room + DataStore repository & JSON backup engine
│   ├── service/
│   │   ├── AudioPlaybackController.kt   # Singleton audio engine with queue, shuffle & sleep timer
│   │   └── QiblaSensorController.kt     # Compass sensor listener & Great-Circle Makkah bearing math
│   ├── ui/
│   │   ├── components/
│   │   │   └── PlayerComponents.kt      # Persistent MiniPlayerBar & FullScreenPlayerOverlay
│   │   ├── screens/
│   │   │   ├── DashboardScreen.kt       # Hero greeting, prayer countdown, Hadith & quick cards
│   │   │   ├── QuranScreen.kt           # Reciter search, 114 Surahs list, Mushaf reader & Tafseer sheet
│   │   │   ├── ProductivityScreen.kt    # Adhkar counters, Haptic Tasbih, Qibla compass & timings
│   │   │   └── SettingsScreen.kt        # Dark mode, font slider, calculation methods & JSON backup
│   │   └── theme/
│   │       ├── Color.kt                 # Emerald, Teal, Gold & Slate color tokens
│   │       ├── Theme.kt                 # RTL Material 3 theme & Islamic geometric Canvas pattern
│   │       └── Type.kt                  # Amiri & Noto Naskh Arabic typography definitions
│   └── viewmodel/
│       └── AlBayanViewModel.kt          # Global UI state holder & 1-second prayer countdown ticker
└── res/
    ├── drawable/                        # Custom adaptive launcher icon & mosque hero artwork
    ├── font/                            # Bundled amiri.ttf & noto_naskh_arabic.ttf
    └── values/strings.xml               # Arabic & English string resources
```

---

## 🚀 Getting Started & Building

### Prerequisites
- **Android Studio** Ladybug / Meerkat or newer
- **JDK 11+**
- **Android SDK 36** (`minSdk = 24`, `targetSdk = 36`)

### Build & Run via Gradle
```bash
# Assemble Debug APK
gradle :app:assembleDebug

# Run Unit & Robolectric Tests
gradle :app:testDebugUnitTest
```

---

## 🔒 Privacy & Permissions Compliance

Al-Bayan follows Google Play's least-privilege permission standards:
- **`INTERNET` & `ACCESS_NETWORK_STATE`**: Used strictly for streaming Quran recitations and fetching Surah text, Tafseer, and prayer timings.
- **`ACCESS_COARSE_LOCATION` & `ACCESS_FINE_LOCATION`** *(Runtime Optional)*: Requested only when the user taps the location sync badge to compute local prayer timings and Qibla bearing. Defaults to Makkah (`21.4225° N, 39.8262° E`) if declined.
- **`VIBRATE`**: Powers tactile haptic pulses on the digital Tasbih and Adhkar counters.
- **Zero Storage Permissions**: Backup export and restore use the system Storage Access Framework (`CreateDocument` / `OpenDocument`), requiring no broad file-system permissions.

---

## 📄 License

Released under the [GNU General Public License v3.0](LICENSE). Maintained by ZA ID LH.
