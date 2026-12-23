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
| `ui/theme/ThemeMode.kt` | The one setting's three values, `System`, `Light` and `Dark`, and the scheme each resolves to. |
| `ui/theme/ThemeColour.kt` | The six preset seeds, the default `#6750A4`, and the six-digit hex parse the Theme colour card uses. |
| `ui/theme/PaletteStyle.kt` | The eight palette styles the Appearance screen offers, `TonalSpot` to `Content`, and each one's materialkolor mapping. |
| `ui/components/` | The five primitives plus `SectionLabel`: `LiftRow`, `LiftTile`, `ConnectedActionGroup`, `SetProgress`, `AppSheet`. |
| `ui/components/DetailHeader.kt` | The detail header: a full-bleed `surface` that owns the status-bar inset, a 40dp back target, and the display-scale page title under it, which collapses into the 64dp bar and tints to `surfaceContainer` as the page scrolls. |
| `ui/components/SettingsRow.kt` | The settings row: one 72dp card of a segmented group on `surfaceContainer`, its `first`/`last` slot rounding the group's ends and seaming where a neighbour follows, with an optional leading glyph, description and trailing slot; a tap ticks `AppHaptic.Tap`, and a held card rounds every corner and lifts one container step. |
| `ui/components/SettingsSwitchRow.kt` | The settings switch row: the same slot-shaped 72dp card with a stock switch in its trailing slot, the Check/Close thumb, and the whole card as the switch's target; a toggle ticks `AppHaptic.Tap`, and a held card rounds every corner and lifts one container step. |
| `ui/components/PersonRow.kt` | The person row: an 84dp card on `surfaceContainer` with a 60dp avatar slot, a name over a role and a trailing chevron; only a row with a link is a target, and its tap ticks `AppHaptic.Tap`. |
| `ui/components/SettingsSearchField.kt` | The in-settings search field: a 56dp full-radius pill on `surfaceContainerHigh` with the 24dp search glyph, the hint and a single-line input; the hub owns the query. |
| `ui/components/ProfileSheetContent.kt` | The profile card: an account header, the Statistics and Settings rows, and the app's name, version and licence. The Settings row opens the settings hub; the sign-in header and the Statistics row stay inert. The card's entrance is its own fade and 0.95 → 1 scale, a 70ms stagger and a medallion that twists upright, and dismissing plays that fade and scale backwards before the dialog closes. |
| `ui/haptics/` | The four-event haptic vocabulary, `Tap`, `Confirm`, `Complete` and `Reject`, and the one provider installed at the shell root. |
| `ui/navigation/LiftingShell.kt` | Static top bar with the page title and an account action, flat four-tab bar — Home, Plan, Comp, Exercises — and session state; the account action opens the profile card, and the Exercises tab hosts the exercise library. A pushed route covers the tabs and hides the top bar and the bar; back pops one. |
| `ui/navigation/Route.kt` | The route stack: the sealed route type — `Settings`, `Appearance`, `Info`, `Updates`, `UpdateDetails` and the parameterized `ExerciseCategory(category)`, saved as `ExerciseCategory:<name>` — saved as flat names; a name this build no longer knows and a blank category entry are dropped on restore. |
| `ui/screens/TodayScreen.kt` | The primary action surface: one accent region, one display figure, one primary control. |
| `ui/screens/PlanScreen.kt` | The Plan placeholder: one line saying plans are not built. |
| `ui/screens/CompScreen.kt` | The Comp placeholder: one line saying competitions are not built. |
| `ui/screens/LiftsScreen.kt` | The exercise library: the Exercises/Categories pill shelf (no pill highlighted at rest, with Categories content showing), a tonal sort split button and circular search on the left with List/Grid segments on the right, a live search field that opens under the controls with a no-matches sentence, and the flat square grid placeholders or transparent list rows the catalogue renders in; category tiles and rows open the category detail, while exercise tiles, exercise rows and the dead three-dot do nothing. |
| `ui/screens/ExerciseCategoryScreen.kt` | The category detail the library's category tiles open: the back-only 64dp top row, the full-width flat 1:1 art placeholder, the `surfaceContainerHigh` info card with the category name, count and placeholder sentence, the Name-only sort split button and search circle with the live search field, and every exercise in the category as a dead transparent list row with a dead three-dot. |
| `ui/screens/SystemScreen.kt` | The kitchen sink (`DESIGN.md` §0 step 2): every primitive in its states, then the token layer. Unrouted and preview-only. |
| `ui/screens/SettingsScreen.kt` | The Settings hub: the detail header, the `SettingsSearchField` pill, the Interface section and its Appearance row, then the Application & about section and its Info row; one query filters both sections. |
| `ui/screens/AppearanceScreen.kt` | The Appearance screen: the detail header, the Theme section with its Theme mode row, whose menu switches the whole scheme, the Material You switch under it on every Android version, which keeps the wallpaper-generated colours or generates the scheme from the chosen seed, the Theme colour card under the switch while Material You is off with its six preset swatches and hex field, and the Palette style row closing the group whose menu picks one of the eight DESIGN styles the generated palette is shaped by. |
| `ui/screens/InfoScreen.kt` | The Info screen: the hero card with the mark, the app name and its version and build chips, the GitHub link card, the Creator section with the creator's fetched GitHub picture or its monogram, the About paragraph and the licence. |
| `ui/screens/UpdatesScreen.kt` | The Updates screen: the status row that opens the App update details page, the General group's two switches, and the released versions, whose rows open their notes in the sheet. |
| `ui/screens/UpdateDetailsScreen.kt` | The App update details page: the status headline, a two-tier tile stack — the installed or pending version over the last check's time or the release's day and asset size — the release's notes under their label, and one pinned control that checks, downloads, cancels, installs, asks for the install permission or retries the failed step, with the download's progress and any failure sentence above it. |
| `ui/update/UpdateFeed.kt` | The update feed: GitHub's published releases, the framework-only fetch with a `User-Agent` and short timeouts, the payload parse that maps every failure to a state, the numeric newer-than rule for stable releases, and the installed APK's digest that decides a replaced pre-release. |
| `ui/update/UpdateDownloader.kt` | The update download: the framework-only streaming fetch with the feed's `User-Agent` and short timeouts into `cacheDir/updates`, the pure bytes-to-file SHA-256 and length verification helper that deletes any mismatch, and the `DownloadState` it reports. |
| `ui/update/UpdateInstaller.kt` | The install session: the app's leftover sessions abandoned first, a full-install `PackageInstaller` session for this package with the APK copied and fsynced, committed toward the receiver with a mutable broadcast `PendingIntent`. |
| `ui/update/UpdateInstallReceiver.kt` | The non-exported install status receiver: relays the system's confirm intent, records success or a failure's status-to-sentence mapping in the shell-observed in-memory report. |
| `update/UpdateInstallReceiver.kt` | The manifest's `.update.UpdateInstallReceiver`: a one-line subclass of the `ui/update` receiver so the authorized manifest entry resolves. |
| `data/Lifts.kt` | The catalog: the sport's competition lifts and common assistance work. |
| `data/Exercises.kt` | The packaged exercise catalogue: the 624-row `exercises.csv` asset read by a stdlib CSV reader into `Exercise` rows keyed by file-order ordinal, the 10 categories summarised in first-seen order with their counts, and the exact-name category filter returning one category's rows in first-seen file order. |
| `data/Preferences.kt` | The app's stored preferences: one private `SharedPreferences` store and seven keys, `theme_mode`, `material_you`, `theme_colour`, `palette_style`, `update_auto_check`, `update_dev_builds` and `update_last_check`. |

Colour is generated at runtime by `materialkolor` at the chosen Palette style — Tonal spot by
default, one of the eight DESIGN styles — SPEC_2025, contrast 0.0. The platform wallpaper scheme is
read only while Material You is on at Android 12 and up with Tonal spot selected; at Android 12
and up with any other style the scheme generates from the wallpaper's accent colour at that style;
below 12 with Material You on, and everywhere with it off, the scheme is generated from a seed:
the default `#6750A4` or the Theme colour chosen in Appearance.

## Flow

The bar has four destinations. Home starts empty and says what to do; adding a lift takes you to
Exercises, the library, whose Exercises/Categories pills, sort split button, search and List/Grid
segments show the packaged catalogue as flat placeholder tiles or transparent list rows — pill, query
and sort changes glide the items while the header stays fixed, the Grid/List switch cross-fades
through a shared placeholder cover at the same scroll position, and the search slot expands and
shrinks; category tiles and rows open the category detail, whose back target returns to the
library with its state intact, the tapped category's cover travelling into the detail's giant
cover and back;
logging a set moves the wavy progress, and the accent region always shows the lift that still has
sets left. Plan and Comp are empty screens: one line saying the feature is not built yet. The top
bar's account action opens the profile card, which floats centred over the dimmed page, its
entrance a fade and a 0.95 → 1 scale, a medallion twisting upright and a 70ms stagger: an account
header, the Statistics and
Settings rows, and the app's version and licence. Back, the platform dim or a tap outside dismiss
it: the card plays its entrance backwards, fading out and shrinking to 0.95, and the dialog closes
only when that motion ends. Its Settings row pushes the Settings hub over the tabs, which hides the
top bar and the bar; the hub's Appearance row opens Appearance, whose Theme mode row switches the
scheme at once — Light, Dark or System — and the choice is stored, so the app comes back to it on
the next launch; the Material You switch under it, shown on every Android version, keeps the
wallpaper's generated palette or, turned off, reveals the Theme colour card under the switch and
generates the palette from the chosen seed at once — six preset swatches or a hex field — stored
the same way. The Palette style row ends the group on every Android version: its menu lists the
eight DESIGN styles with the current one ticked, Tonal spot keeping the platform scheme while
Material You is on at Android 12 and up and every other style recolouring the app from the
wallpaper's accent or the seed at once, stored the same way. The hub's search field filters both
sections by title and description as you type;
when nothing matches,
the page says "No settings match" in place of the labels and rows.
Below Interface the hub's Application & about section leads with the App update row, which opens
the Updates screen: the status row opens the App update details page and carries the answer in its
own description, the General group holds the automatic check — run as the screen opens, at most once
an hour — and the dev-builds switch, and every published release opens its notes in a sheet. The
details page states that answer at display scale over the release's tiles: the installed version and
the last successful check when it is up to date, the pending release — a pre-release announced by
its name — and its publication day when a release waits, and the release's notes under "What's new".
Its one pinned control is what the state allows: it checks for updates or tries a failed check
again, and on a pending release it downloads the APK — the wavy bar above it moves with the bytes
— cancels a running download, asks for the install permission while unknown sources are shut for
the app, installs the verified file once it is ready, or tries the failed download or install
again, printing the failure's own sentence above it in the error colour.
The Info row below it opens the Info screen: the hero with the app's name, its version and build chips
and the mark, the GitHub link card, the Creator row with the creator's GitHub picture or its
monogram, the About paragraph and the licence. Back pops one route at a time and the bar returns.
The kitchen sink is still in the repo as `SystemScreen.kt`, but it has no route and
survives only as previews.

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
- **materialkolor 4.0.5**. Generates the app's colour schemes from a seed on every Android
  version; 4.0.5 is the newest line that compiles on the project's Kotlin 2.2 toolchain (6.1.0
  requires Kotlin 2.4.21).
- **Compose BOM 2026.09.00** (Compose 1.12.1), not the newest. material3 1.5.0 needs Compose
  1.12, and Compose 1.13 requires compileSdk 37.1 while this machine has 37.0.
- **buildToolsVersion 36.0.0** because that is what is installed. Delete the line after an SDK
  update and AGP will pick its own default.

## State

The session lives in `rememberSaveable` with a list saver, so it survives rotation and process
death restore. It is not written to disk: a cold start from the launcher begins empty. Seven
preferences are stored, in the private `preferences` store: `theme_mode`, `material_you` (on by
default, and the Appearance switch that shows it on every Android version), `theme_colour` (the
ARGB seed used while Material You is off, default `#6750A4`), `palette_style` (the generated
palette's style stored by name, default Tonal spot, unknown names reading the default), the
updates screen's `update_auto_check` and `update_dev_builds`, and `update_last_check`, the moment
a check last settled with a release payload (0 when none has, and left alone by a failed check).
The check itself is not: the loaded releases, the live state, the hour's timestamp, the download's
state, the install report and the unknown-sources gate live in the shell's plain `remember` for
the life of the process. The downloaded APK under `cacheDir/updates` is the one file written,
cleared before every attempt.

## Not there yet

- Launcher icon. `android:icon` is unset, so the system default shows. That needs your mark.
- The container transform between a row and its screen (`DESIGN.md` §9), the wide-screen rail,
  filter chips, and the screens behind the hub's other rows.
- Persistence, and reps and weight per set: today only counts sets.

## Headless builds

If the build process cannot write to `$HOME`, keep the caches inside the repo and skip the
Kotlin daemon:

```bash
export GRADLE_USER_HOME="$PWD/.gradle-home"
export ANDROID_USER_HOME="$PWD/.android-home"
./gradlew :app:assembleDebug -Pkotlin.compiler.execution.strategy=in-process
```
