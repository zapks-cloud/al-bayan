# Changelog

Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions follow [Semantic Versioning](https://semver.org/).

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
