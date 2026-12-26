# Subscription Tracker

(Formerly Item Tracker. The package name `com.itemtracker.app` is unchanged, so updates install over earlier versions.)

A personal Android app that tracks how long household items last, so you can set subscription and reorder frequencies.

## Build and install

### Option 0: from your phone (GitHub builds it)
Every push to `main` runs the **Build APK** workflow (`.github/workflows/build.yml`), which runs the tests and publishes
`SubscriptionTracker-<version>.apk` under **Releases**. On your phone, open the repository → Releases → tap the APK → Install.

The app checks for a newer release each time it's freshly opened and offers to update. You can also update from: **Settings → Check for updates → Update to x.y.z**.
The first time, Android asks you to allow Subscription Tracker to install apps.

### Option A: Android Studio (about 15 minutes, mostly downloads)
1. Install **Android Studio** (free): https://developer.android.com/studio
2. Clone or download this repository, then **File → Open** and choose its folder. Let Gradle sync finish.
   The build uses Gradle 9.1 and Android Gradle Plugin 9.0 (built-in Kotlin), so use a current Android Studio.
3. On your phone, turn on **Developer options** (Settings → About phone → tap *Build number* 7 times), then turn on **USB debugging**.
4. Plug the phone in, pick it in the device dropdown, and press **Run ▶**. The app installs and opens.

To get an APK file instead: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**. The file lands in `app/build/outputs/apk/debug/app-debug.apk`. Copy it to the phone and open it (allow "install unknown apps" when asked).

### Option B: Claude Code on your computer
With Android Studio installed (for the Android SDK), run `claude` in this folder and ask:
"build the debug APK and fix any build errors".

### Tests
Unit tests (JUnit 6 + AssertJ) cover the logic: averages, rounding, order dates, alerts, CSV, sync merging, share parsing and the updater.
Run them with `./gradlew test` or right-click the `test` folder in Android Studio → Run.

## How it works

What the app does and why is in [SPEC.md](SPEC.md), by topic. Using it day to day: [docs/spec/tracking.md](docs/spec/tracking.md).
