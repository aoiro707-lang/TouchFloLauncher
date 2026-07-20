# TouchFlo Launcher (Python + Kotlin, Chaquopy)

A home-screen launcher for Android 13 / Pixel 4a with a swipeable
bottom tab bar (Home, People, Programs, Weather), inspired by the
tabbed "flip through panes" interaction model of early HTC home
screens. App logic (clock/date formatting, weather data shaping,
app-list sorting) lives in Python (`app/src/main/python/launcher_logic.py`);
Kotlin + XML handle the actual native UI rendering, since Android's
UI toolkit itself isn't Python-drivable — Chaquopy embeds a real
CPython interpreter in the APK and lets Kotlin call into your `.py`
functions directly.

## Requirements
- Android Studio (Koala or newer recommended)
- JDK 17 (bundled with recent Android Studio)
- Android SDK Platform 33 installed via SDK Manager
- A Chaquopy license key is **not** required for personal/local
  builds under their free tier limits — check https://chaquo.com
  for current terms if you plan to publish

## Setup
1. Open this folder (`TouchFloLauncher/`) directly in Android Studio
   via **File → Open**.
2. Let Gradle sync — it will download the Chaquopy plugin and
   AndroidX/Material dependencies (needs network access).
3. If Android Studio doesn't have the Gradle wrapper jar yet, use
   **File → Sync Project with Gradle Files**, or run
   `gradle wrapper` once from a terminal with Gradle installed to
   generate `gradle/wrapper/gradle-wrapper.jar`.
4. Build → Make Project, then Build → Build Bundle(s)/APK(s) →
   Build APK(s).
5. Install on your Pixel 4a (`adb install app-debug.apk` or drag
   the APK onto the device), then on-device go to
   **Settings → Apps → Default apps → Home app** and select
   "TouchFlo Launcher".

## Extending it
- `launcher_logic.py` is where you'll wire in real data: pull actual
  missed-call counts and calendar events via Android content
  providers in Kotlin, pass them into the Python functions, or call
  a weather API's HTTP endpoint directly from Python using the
  `requests` pip package (uncomment the `pip { install "requests" }`
  line in `app/build.gradle`).
- `PeopleFragment.kt` reads real contacts once you request the
  `READ_CONTACTS` runtime permission (not yet wired up — add a
  permission request flow in `MainActivity` before contacts will
  show).
- Tabs are added/reordered in `TabPagerAdapter.kt` — add a new
  Fragment + layout, then add it to the `when` block and `tabTitles`
  list in `MainActivity.kt`.

## Notes
- `minSdk` is set to 26, `targetSdk`/`compileSdk` to 33 (Android 13,
  matching the Pixel 4a).
- ABI filter is locked to `arm64-v8a` since the Pixel 4a is an
  arm64 device — this keeps the APK smaller.
- This project structure was scaffolded without Android SDK/Gradle
  actually installed in the environment that generated it, so it
  hasn't been compiled or run yet — please do a first build in
  Android Studio and fix any dependency-version mismatches Gradle
  flags (Chaquopy/AGP/Kotlin plugin versions drift over time).
