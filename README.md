# LiftingHub

Android app for Olympic weightlifting training, built with Jetpack Compose on Material 3
Expressive.

Read `DESIGN.md` before writing a screen. It is the system, not a wish list: colours, shape
scale, type scale, springs, the five primitives, and the Expressive gate every screen is scored
against.

## What exists

| Path | Purpose |
| --- | --- |
| `DESIGN.md` | The design system. |
| `ui/theme/` | Tokens: colour, shape, type, spacing, metrics, motion. The only place raw `dp`, `sp` and colour values live. |
| `ui/components/` | The five primitives plus `SectionLabel`: `LiftRow`, `LiftTile`, `ConnectedActionGroup`, `SetProgress`, `AppSheet`. |
| `ui/navigation/LiftingShell.kt` | Floating pill bar, circular action beside it, session state, add-lift sheet. |
| `ui/screens/TodayScreen.kt` | The primary action surface: one accent region, one display figure, one primary control. |
| `ui/screens/LiftsScreen.kt` | The lift library: 128dp tiles, three columns, tap for a sheet. |
| `ui/screens/SystemScreen.kt` | The kitchen sink (`DESIGN.md` §0 step 2): every primitive in its states, then the token layer. |
| `data/Lifts.kt` | The catalog: the sport's competition lifts and common assistance work. |

Colour is generated at runtime, from the wallpaper on Android 12 and up and from the baseline
tonal scheme below that. Swapping in `materialkolor` later replaces `ui/theme/Colour.kt` and
nothing else.

## Flow

Today starts empty and says what to do. Adding a lift opens a sheet, logging a set moves the
wavy progress, and the accent region always shows the lift that still has sets left. Lifts is
the library; a tile opens a sheet that adds the lift to today. System is the design-system
route, and it is the only place the token layer is judged on its own.

## Build and run

Needs JDK 17 or newer and the Android SDK with platform 37 installed.

```bash
./gradlew :app:assembleDebug   # APK lands in app/build/outputs/apk/debug/
./gradlew :app:installDebug    # to a connected device
./gradlew :app:lintDebug       # report in app/build/reports/
```

## Versions, and why they are pinned

- **AGP 9.5.3**, which has built-in Kotlin. The `org.jetbrains.kotlin.android` plugin is
  deliberately absent; AGP 9 refuses to apply it.
- **material3 1.5.0**. First release where `MaterialExpressiveTheme` and
  `MotionScheme.expressive()` are public API. In 1.4.0 they are internal.
- **Compose BOM 2026.09.00** (Compose 1.12.1), not the newest. material3 1.5.0 needs Compose
  1.12, and Compose 1.13 requires compileSdk 37.1 while this machine has 37.0.
- **buildToolsVersion 36.0.0** because that is what is installed. Delete the line after an SDK
  update and AGP will pick its own default.

## State

The session lives in `rememberSaveable` with a list saver, so it survives rotation and process
death restore. It is not written to disk yet: a cold start from the launcher begins empty.

## Not there yet

- Launcher icon. `android:icon` is unset, so the system default shows. That needs your mark.
- Detail routes and the container transform (`DESIGN.md` §9), the wide-screen rail, filter
  chips, and the settings screen.
- Persistence, and reps and weight per set: today only counts sets.

## Headless builds

If the build process cannot write to `$HOME`, keep the caches inside the repo and skip the
Kotlin daemon:

```bash
export GRADLE_USER_HOME="$PWD/.gradle-home"
export ANDROID_USER_HOME="$PWD/.android-home"
./gradlew :app:assembleDebug -Pkotlin.compiler.execution.strategy=in-process
```
