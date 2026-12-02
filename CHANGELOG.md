# Changelog

Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions follow [Semantic Versioning](https://semver.org/).

## [1.4.0] - 2026-12-02
### Added
- Offline Quran text: the full Uthmani text (AlQuran Cloud quran-uthmani edition) is bundled in the app, so the reader, search, bookmarks and tafseer data work with no internet.
- Quran reading is now displayed as per-ayah images (thetruetruth/quran-verses-image, MIT license, pinned to commit 1d5e514), each image carrying its ayah number in the end-of-ayah ornament; tapping an ayah opens its tafseer sheet, which also shows the ayah image.
- Saved ayahs on the dashboard and the player follow-along card also render the ayah images.
### Changed
- The Amiri text reading mode was removed: the reader shows ayah images only. The Quran text stays inside the app as the data layer for tafseer, copy/share, bookmarks and search.
- The reading-style and Quran font-size options were removed from Settings (a single display mode remains).
### Removed
- The Quran-PNG/quran-image page-image mode and its per-page tap-to-ayah map were dropped in favor of the per-ayah image display.

## [1.3.0] - 2026-12-01
### Fixed
- Countdown root fix: the default location (Makkah) kept the DEVICE timezone, so a device on Morocco time counted down to Makkah's Fajr as a raw wall-clock difference (06:08:53 instead of ~4:09). All countdown math now runs in the location's timezone (extracted to a unit-tested `PrayerMath`), and the chosen location (label, coordinates, timezone) is persisted across launches.
- Hijri date and countdown now share one timezone basis: the "today" asked from AlAdhan is the location's civil day, not the device's. Prayer reminder alarms also fire at the prayer's absolute instant in the location zone.
- Shortcut icons: Zakat no longer shows the Tasbih hand icon and Tasbih/Qibla no longer share one card. Four cards with the right icon each: Adhkar, Tasbih (hand), Qibla (compass), Zakat (calculator), in a 2x2 grid with equal heights.
- "Recent activity" no longer shows a cut-off static card: it shows the real last reading position ("سورة X • الآية N") with a "تابع القراءة" button that opens the reader at that ayah, plus up to 3 recent activities as full-width rows.
### Added
- Settings → Location: high-accuracy GPS fix (getCurrentLocation + reverse-geocoded city/country label) and an offline country → city picker covering 40+ countries, each with its IANA timezone.
- Hijri day rollover option (at Maghrib / at midnight) next to the existing ±day adjustment.
- The countdown's logo circle is now a progress ring between the previous and the next prayer.
- Prayer row states: past prayers are dimmed with a ✓, the current prayer is marked «الآن», the next prayer is filled, and tomorrow's Fajr is marked «غداً».
- "ورد اليوم المقترح" card suggesting a daily surah.
- Hadith of the day: number, grade (درجة), and a copy button next to share.
- The top greeting now changes with the time of day (morning / midday / evening / night) with a fitting dhikr or ayah.
- Location and Hijri settings are included in JSON backup/restore.
### Changed
- Saved-ayahs empty state is shorter with an «افتح المصحف» button; non-empty shows the last 3.

## [1.2.1] - 2026-12-01
### Fixed
- Update check: the raw.githubusercontent.com CDN can serve a cached update.json for up to 5 minutes after a release; the app now cache-busts the manifest URL so a fresh release is seen immediately.
- The update sheet now downloads the APK inside the app with a progress bar and launches the system installer (new permission: REQUEST_INSTALL_PACKAGES). On download failure it falls back to the release page in the browser.

## [1.2.0] - 2026-12-01
### Fixed
- Quran reader: a failed or slow surah load no longer shows placeholder verses of another surah; loads are cancelled on switch, validated (surah number + ayah count), retried once, and show an Arabic error with a retry button. The basmala is no longer duplicated on ayah 1. Ayah end markers use Arabic-Indic digits.
- Prayer countdown now uses the selected city's own timezone (Riyadh countdown was wrong from a Morocco device). City presets carry their timezone; Casablanca added. Manual city picks say "تم اختيار {city}" instead of "حسب موقعك". The widget shows the next prayer's time. Loading no longer flashes 00:00:00.
- "موقعي GPS" button no longer wraps letter by letter; it is a full-width button.
### Added
- Calculation methods for Morocco (Habous), Algeria, Tunisia, France, Turkey, Dubai, Kuwait, Qatar and Moonsighting Committee.
- Manual Hijri date adjustment (-2..+2 days) in Settings.
- Adhkar "reset all" now asks for confirmation.
### Changed
- "الوضع الليلي (Dark Mode)" is now "الوضع الليلي". Notification offset chips scroll instead of breaking. "استماع" button no longer wraps. Reciter count grammar fixed.

## [1.1.0] - 2026-12-01
### Added
- Opt-in Quran reading style "Page images": the Mushaf reader can show scanned Madinah mushaf pages loaded on demand from the jsDelivr CDN (project: agusibrahim/quran-image, pinned to one commit). Nothing is bundled in the app; with no connection the reader falls back to the text view with a short Arabic notice.
- Tapping an ayah on a page image opens the same tafseer/bookmark action sheet as the text reader (tap coordinates come from the project's map.json).
- Settings: "Quran reading style" card (Text / Page images) with attribution to the image project. The font-size slider is hidden while page images are active.
- Notifications with a switch for each type in Settings: persistent Quran playback notification (MediaSession, lock-screen controls, foreground service), prayer-time reminders (0-30 minutes before), and a daily hadith. Notification sound is off by default; the optional sound is the phone's normal notification sound, never music.
- One-time permissions page after the start screen (notifications, location, background operation). It is skipped when everything is granted and appears again only if a permission was revoked.
- In-app update check on the main screen and in Settings; update sheet opens the GitHub release. Manifest: `update.json`.
- Branded start screen (Al-Bayan name in Amiri on an emerald-teal gradient) shown briefly on launch.

## [1.0.0] - 2026-12-01
### Added
- First public release: Quran audio streaming, Mushaf reader with Tafseer Al-Muyassar, prayer times with countdown, Qibla compass, Adhkar and Tasbih.
### Changed
- Package and application id are now `com.zaid.albayan`.
- Release signing reads a local `keystore.properties` (not committed).
