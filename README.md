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
| `ui/components/ProfileSheetContent.kt` | The profile card: an account header, the Statistics and Settings rows, and the app's name, version and licence. Every control is inert; the card's entrance is its own fade and 0.95 → 1 scale, a 70ms stagger and a medallion that twists upright, and dismissing plays that fade and scale backwards before the dialog closes. |
| `ui/haptics/` | The four-event haptic vocabulary, `Tap`, `Confirm`, `Complete` and `Reject`, and the one provider installed at the shell root. |
| `ui/navigation/LiftingShell.kt` | Static top bar with the page title and an account action, flat four-tab bar — Home, Plan, Comp, Exercises — and session state; the account action opens the profile card, adding a lift lives on the Exercises screen. |
| `ui/screens/TodayScreen.kt` | The primary action surface: one accent region, one display figure, one primary control. |
| `ui/screens/PlanScreen.kt` | The Plan placeholder: one line saying plans are not built. |
| `ui/screens/CompScreen.kt` | The Comp placeholder: one line saying competitions are not built. |
| `ui/screens/LiftsScreen.kt` | The lift library: 128dp tiles, three columns, tap for a sheet. |
| `ui/screens/SystemScreen.kt` | The kitchen sink (`DESIGN.md` §0 step 2): every primitive in its states, then the token layer. Unrouted and preview-only. |
| `data/Lifts.kt` | The catalog: the sport's competition lifts and common assistance work. |

Colour is generated at runtime, from the wallpaper on Android 12 and up and from the baseline
tonal scheme below that. Swapping in `materialkolor` later replaces `ui/theme/Colour.kt` and
nothing else.

## Flow

The bar has four destinations. Home starts empty and says what to do; adding a lift takes you to
Exercises, the library, where a tile opens a sheet that adds it to today; logging a set moves the
wavy progress, and the accent region always shows the lift that still has sets left. Plan and Comp
are empty screens: one line saying the feature is not built yet. The top bar's account action opens
the profile card, which floats centred over the dimmed page, its entrance a fade and a 0.95 → 1
scale, a medallion twisting upright and a 70ms stagger: an account header, two inert rows, and the
app's version and licence. Back, the platform dim or a tap outside dismiss it: the card plays its
entrance backwards, fading out and shrinking to 0.95, and the dialog closes only when that motion
ends. The theme follows the system. The kitchen sink is still in the repo as `SystemScreen.kt`, but
it has no route and survives only as previews.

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
