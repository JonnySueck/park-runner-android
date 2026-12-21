# Park Runner (Android · Jetpack Compose)

A Material 3 **Jetpack Compose** Android app for discovering nearby parks using your device location, racing timed trials, claiming course records, and leveling up by exploring parks across your state. Reaching **Max Level (`Lvl 50 · State Legend`)** unlocks once you have visited all parks in your selected state.

## Features
- **All 18 UI screens** faithful to the Stitch Park Runner design system:
  - **Onboarding & Auth**: Discover Parks, Timed Trials, Level Up / Auth Hub, Sign Up (all 50 US states), Log In, Forgot Password, Reset Password
  - **Explore & Park Discovery**: Interactive Compose Canvas park map with pulsing GPS indicator, fog-of-war overlays for undiscovered parks, filter chips, locked park preview, and Park Discovery Celebration (`+250 XP`)
  - **Timed Trials & Course Records**: Park detail view with bookmarking and active trial cards, live stopwatch/pace/PR delta tracker with pause/resume, and Course Record Ownership Celebration (`+400 XP`)
  - **Badges, Leaderboards & Leveling**: Park Passport badge grid, per-park leaderboards, State & Friends leaderboards, Level Progression tiers (`L1 Trailhead` → `L50 State Legend`), Max Level celebration screen, and Account Settings
- **Location Tracking**: Android `LocationManager` integration with runtime permission requests (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`) and graceful fallback to curated Cedar District, Oregon coordinates.
- **Bundled Typography & Palette**: `Bricolage Grotesque`, `Cabin`, and `Spline Sans Mono` fonts bundled offline in `app/src/main/res/font/`.

## Tech Stack
- Kotlin 1.9.24 · AGP 8.5.2 · Gradle 8.8
- Jetpack Compose BOM `2024.09.00` · Material 3 · Navigation Compose `2.8.1`
- `minSdk = 26` · `compileSdk = 35` · `targetSdk = 35`

## Getting Started
1. Clone this repository:
   ```bash
   git clone https://github.com/JonnySueck/park-runner-android.git
   ```
2. Open the folder in **Android Studio** (**File → Open**).
3. Wait for Gradle sync to complete and press **Run** on an emulator or Android device (API 26+).

## Running Tests & Building via CLI
```bash
gradle testDebugUnitTest assembleDebug
```
The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
