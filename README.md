# Proof — Private Visual Habit Tracker

Proof is an Android app for tracking habits through **photo proof**. Every day (or several times a day) you take a picture that confirms you did the habit — gym, drawing, language study, reading, repairs, plant growth, anything. All photos and notes stay **only on your phone**. The app has **no internet permission**, no analytics, no ads, no cloud.

> **Your photos never leave your device. Not because we promise it — because the app physically cannot send them anywhere.**

---

## ✨ Features

- **Habit tracking with photo proof** — one or many photos per day, each with an optional short note.
- **Streaks** — consecutive days with at least one photo, shown on the main screen with a 🔥 badge.
- **Flexible reminders**:
  - Several specific times per day (e.g. `09:00`, `13:30`, `20:00`).
  - Fixed interval inside an active window (e.g. every 2 hours from 08:00 to 22:00).
  - Off.
- **Local-only storage** — photos are saved to the app's private `filesDir`, never to the shared gallery.
- **No network access** — the app does not declare `android.permission.INTERNET`. This is a deliberate feature, verifiable in the Play Store permissions list.
- **Freemium**:
  - Free: up to 2 habits.
  - Pro (subscription or lifetime): unlimited habits.
- **Three languages** — English, Russian, Chinese. The user picks the language on first launch and can change it later.
- **Privacy-first onboarding** — no accounts, no sign-in, no telemetry.

---

## 🏗 Architecture

| Layer | Technology |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Persistence | Room (habits, photos metadata), DataStore (Pro status, language) |
| Camera | CameraX (`ImageCapture` → `filesDir/habits/{habitId}/`) |
| Reminders | WorkManager (`OneTimeWorkRequest` chained via `scheduleNext`) |
| Billing | Google Play Billing Library v7 (subscription + one-time product) |
| Image loading | Coil |

---

## 🔐 Privacy model

1. **No internet permission.** `AndroidManifest.xml` does not declare `android.permission.INTERNET`. The app cannot make network requests, period.
2. **Private storage.** Photos are written to `context.filesDir`, which is sandboxed to the app. Other apps cannot read it. No `READ_MEDIA_IMAGES` is requested.
3. **No backup to cloud.** `android:allowBackup="false"` prevents Android Auto Backup from uploading `filesDir` to Google Drive.
4. **No accounts.** There is nothing to sign into, nothing to identify you.

If you ever want a backup, export is explicit and user-controlled (via Storage Access Framework — planned for a future release).

---
