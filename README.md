# Volume to Sleep 📱💤

An Android utility app designed to remap your physical **volume buttons** to act as the **power/sleep button**. Perfect for devices with a broken, unresponsive, or worn-out physical power button!

---

## 📥 Download APK (For Non-Tech Users)
If you just want to install the app on your phone without building code:
1. Go to the [Releases Page](../../releases) of this repository.
2. Download the latest `app-debug.apk` (or release APK) file.
3. Open the downloaded file on your Android phone and tap **Install** (you may need to allow installation from unknown sources).

---

## 🌟 Why Volume to Sleep?

Is your phone's power button broken, sticking, or completely dead? Do you want to avoid wearing out your physical power button or need an easy way to lock your screen? 

**Volume to Sleep** runs quietly in the background as an Accessibility Service, intercepting your volume button presses (`Volume Down` or `Volume Up`) and instantly putting your phone to sleep (`Lock Screen`).

---

## ✨ Features

- **Global Volume Key Interception:** Works across any screen or app using Android's Accessibility Service API.
- **Flexible Button Selection:** Choose between **Volume Down (-)**, **Volume Up (+)**, or both.
- **Smart Trigger Modes:**
  - **Single Press:** Instant sleep on volume press.
  - **Double Press:** Requires 2 quick presses (allows you to keep normal volume control on single press!).
  - **Long Press:** Hold volume key for 0.5s to trigger sleep.
- **Instant Screen Lock:** Utilizes Android's native `GLOBAL_ACTION_LOCK_SCREEN` (Android 9+) for instant, secure display locking without root required.
- **Haptic Feedback:** Optional subtle vibration confirmation when your device goes to sleep.
- **Modern Material 3 UI:** Built with Jetpack Compose featuring live status detection, 1-tap permission setup, and a clean onboarding guide.
- **Custom Adaptive App Icon:** Sleek custom vector icon featuring power ring and sleep badge.

---

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose & Material 3
- **Core API:** Android `AccessibilityService` (`flagRequestFilterKeyEvents`, `GLOBAL_ACTION_LOCK_SCREEN`)
- **Architecture:** MVVM & SharedPreferences settings persistence

---

## 🚀 Getting Started & Setup

1. **Install and Open:** Install the app on your Android device (Android 7.0+ recommended, Android 9.0+ for instant lock).
2. **Grant Accessibility Permission:** Tap **Enable Accessibility Permission** in the app to open Android System Settings, locate **Volume Sleep Key Mapper**, and turn it on.
3. **Configure Your Preference:** Select your preferred volume button (e.g. Volume Down) and trigger mode (Single or Double press).
4. **Lock Your Phone:** Press your volume button anytime to put your screen to sleep!
