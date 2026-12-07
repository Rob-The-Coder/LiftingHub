# Backlog

/factory next takes the first unchecked item, checks it, and runs it.
Keep one feature per line as `- [ ]`, small enough for one pass through the loop.

- [x] The navbar must have this 4 elements: Home (with an icon of a house), Plan (with an icon of a calendar), Competitions or Comp for short (with an icon of a trophy) and Exercises (with an icon representing a list) → 003-navbar-four-tabs
- [x] Remove the boxy tab-press shadow in the navbar: while a tab is held, the pressed indication from selectable() in NavTab (ui/navigation/LiftingShell.kt) covers the whole tab cell with a hard-cornered grey rectangle, especially visible in the light theme. Bound the press feedback to the icon capsule so no full-cell rectangle shows; theme tokens and DESIGN.md motion only, no new dependency. You can find some example of the issue at .shot-navbar/ → 004-navbar-press-shadow
- [x] Make clicking a navbar tab animate like the reference app, in two motions. The icon glyph: today it hard-cuts from outlined to filled in one frame (the if-selected icon passed to TabGlyph in NavTab, ui/navigation/LiftingShell.kt), while Metrolist cross-fades and scales the old glyph out and the new one in over roughly 100-150ms; animate the swap from the existing motion tokens (MotionScheme effects specs or AppSprings; no new duration, curve or dependency). The capsule: it settles in ~210ms (spring(0.9f, 700f) in AppSprings.navBar, DESIGN.md §6.1) where the reference's indicator pops in roughly 120ms (measured on the emulator); retune AppSprings.navBar to land that timing and update the DESIGN.md §6.1 row to match, expecting that edit to escalate for approval since DESIGN.md is a protected path. Icons and labels keep their place and nothing travels between tabs. Match design/reference/Metrolist-izzy.apk on the emulator (compare Home against Library taps; its Search tab pushes a route and hides the bar), recording with animator_duration_scale 5 when the motion is too fast to judge by eye. → 005-navbar-tab-motion
- [x] Make the navbar capsule appear and disappear exactly like the reference app's pill, which comes from Material 3's own ShortNavigationBarItem (Metrolist uses it unchanged): the pill is always laid out at full size and only its alpha animates, driven by the Expressive default spatial spec, spring(0.8f, 380f), roughly 100ms of fade with a soft tail settling near 300ms, the same spec in both directions. Today NavTab fades and scales the capsule from zero with the bespoke spring(0.9f, 1800f) (ui/navigation/LiftingShell.kt). Change the capsule layer to alpha only, drive it with AppMotion.defaultSpatialSpec (the scheme token Material 3 itself uses; no new duration, curve or dependency), delete the now-unused AppSprings.navBar token and its tests, and update DESIGN.md §6.1's row and §9's "fades and scales" sentence to the fade mechanism; DESIGN.md is a protected path, so expect those edits to escalate for approval. The geometry stays 58 × 35 at Metrics.navCapsuleWidth/Height and nothing travels between tabs. Verify against design/reference/Metrolist-izzy.apk on the emulator, with animator_duration_scale 5 if the fade is too soft to judge by eye. → 006-navbar-capsule-fade
- [x] Give the navbar selection the reference app's real two-part motion, which the last two passes missed. The capsule: the Material 3 item the reference's phone bar renders does not fade it in place, it narrows it. The item measures the indicator at `totalIndicatorWidth * indicatorAnimationProgress` with the height fixed (material3 NavigationItem.kt, TopIconOrIconOnlyMeasurePolicy) and the Indicator composable multiplies its alpha by that same progress, so one float on MotionSchemeKeyTokens.DefaultSpatial collapses the pill horizontally from both edges toward its centre while it softens and the height never changes. Measured on design/reference/Metrolist-izzy.apk at 29.97fps, the outgoing pill goes 124, 120, 109, 103, 88 px wide with its height pinned at 92 px and its colour still full until the last frames, then it is gone; the incoming pill grows back the same way in about 300ms. Today NavTab only fades the capsule at its full 58 x 35 size (capsuleProgress to graphicsLayer alpha on a matchParentSize box, ui/navigation/LiftingShell.kt), so it vanishes in place instead of collapsing, which is why it still reads wrong. Lay the capsule out `Metrics.navCapsuleWidth * capsuleProgress` wide and `Metrics.navCapsuleHeight` tall, centred in the existing 58 x 35 box so the icon and the label never move, with alpha = capsuleProgress on the same layer, all from the one float already on AppMotion.defaultSpatialSpec; no scaleX or scaleY (a scaled capsule squashes its corner radius instead of re-measuring the shape) and no new duration, curve, spring or dependency. The icon: the reference wraps the glyph in AnimatedContent keyed on `selected`, entering with fadeIn() + scaleIn(initialScale = 0.8f) and leaving with fadeOut() + scaleOut(targetScale = 0.8f) (Metrolist AdaptiveNavigationScaffold.kt), so the outgoing glyph shrinks to 0.8 as it fades and the incoming one grows from 0.8 to 1.0, settling in about 400ms. Today NavTab stacks the outlined glyph (alpha 1 - p, scale 1 to 0.85) over the filled one (alpha p, scale 0.85 to 1) on AppMotion.fastEffectsSpec, a ~100ms dissolve at a smaller scale than the reference uses. Drive both glyphs from one float on AppMotion.defaultSpatialSpec and set Metrics.navGlyphSwapScale to 0.8f, keeping the two glyphs complementary in alpha so the box never changes size. Update DESIGN.md §6.1's capsule row and §9's "fades out in place at its full 58 x 35 size ... (alpha only)" sentence to the narrowing mechanism and the glyph scale; DESIGN.md is a protected path, so expect those edits to escalate for approval. Verify against design/reference/Metrolist-izzy.apk on the emulator by tapping Home against Library (its Search tab pushes a route and hides the bar), with animator_duration_scale 5 when 300ms is too quick to judge by eye. → 007-nav-capsule-glyph-motion
- [x] The focused item in the navbar should have the label colored the same as the pill, instead of being flat white/black depending on the theme. For instance, when clicking the exercises element, at the same time of the pill to appear, its label should also change color. (GitHub issue #8) → 008-navbar-label-pill-color
- [x] Fade and micro-scale the page when the selected navbar tab changes: today the shell swaps screens in one frame (the `when (destination)` block inside the weighted Box in LiftingShell.kt), so a tab tap cuts. DESIGN.md §6.2 already fixes the page transition as `scaleIn(0.96) + fadeIn` mirrored in and out on the expressive spatial and effects specs, and the reference does exactly that on a tab switch: its content AnimatedContent runs the Default pattern, entering with `scaleIn(fastSpatialSpec, 0.96f, Center) + fadeIn(fastEffectsSpec)` and leaving with `scaleOut(fastSpatialSpec, 0.96f, Center) + fadeOut(fastEffectsSpec)`; measured off its recording, the page area ramps over roughly 400ms instead of cutting. Replace the `when` with an `AnimatedContent` over `destination`, taking `targetState = destination`, that transitionSpec, a `label`, and `modifier = Modifier.fillMaxSize()`, and leave each of the four screens with its own `fillMaxSize()`; drive the scale from `AppMotion.fastSpatialSpec` and the fades from `AppMotion.fastEffectsSpec`, both tokens already in ui/theme/Motion.kt, so there is no new duration, curve, spring or dependency and nothing changes in app/build.gradle.kts, because `androidx.compose.animation` is already on the compile classpath (LiftingShell.kt imports `animateColorAsState` from it), which puts `AnimatedContent`, `fadeIn`, `scaleIn` and `togetherWith` in reach. Keep the training session hoisted exactly where it is (`rememberSaveable` above the block) so no page swap can lose it, and rely on Compose's own `MotionDurationScale` handling to snap the transition when the system animator scale is 0 rather than adding a bespoke reduced-motion flag or an enabled switch; DESIGN.md needs no edit for this one, since §6.2 already specifies the 0.96 scale and the fade. Out of scope in this pass: shared elements, `SeekableTransitionState` and predictive back, and per-tab scroll retention through `rememberSaveableStateHolder` — the four screens stay as they are, tabs are not a back stack, and no tab keeps internal state it does not keep today. Pin the behaviour in a Robolectric test beside NavBarTest.kt in the same `createAndroidComposeRule` + `@GraphicsMode(NATIVE)` style: click a tab and assert the arrived screen's heading is displayed, and that switching back renders the first screen again; do not assert the old page is gone, because both pages stay composed for the length of the cross-fade. Verify on the emulator against design/reference/Metrolist-izzy.apk (Home against Library; its Search tab pushes a route and hides the bar), recording with animator_duration_scale 5 to compare the two envelopes, and confirm a fast double tap across two tabs settles on the last one with no blank page. → 009-navbar-tab-page-transition
- [x] Set up the haptic vocabulary: create ui/haptics/AppHaptics.kt defining an AppHaptic enum → 011-haptic-vocabulary
  (Tap, Confirm, Complete, Reject) and one AppHapticsProvider composable installed at the shell root
  that exposes LocalAppHaptics and maps each event onto LocalView via HapticFeedbackConstants with
  SDK guards — Tap to VIRTUAL_KEY, Confirm to CONFIRM (API 30+, VIRTUAL_KEY below), Complete to
  GESTURE_THRESHOLD_ACTIVATE (API 30+, VIRTUAL_KEY below), Reject to REJECT (API 30+, VIRTUAL_KEY
  below). The provider takes an enabled: () -> Boolean gate defaulting to { true } and an injectable
  player function so tests record instead of vibrate. Migrate NavTab's selection tick
  (LocalHapticFeedback + HapticFeedbackType.ToggleOn, LiftingShell.kt) to
  LocalAppHaptics.perform(AppHaptic.Tap); rework NavBarTest's RecordingHapticFeedback into a
  recording player installed through the provider, still asserting exactly one tick per tab tap but
  now on AppHaptic.Tap; document the vocabulary and the rule that no component performs a haptic
  except through an AppHaptic event in a new DESIGN.md section (protected path, expect escalation).
  Haptics cannot be verified on the emulator (no vibrator): verify on the device per AGENTS.md or
  say previews-only.
- [x] Add the shell's top bar and the profile sheet it opens. The shell has no top bar today, so → 012-shell-top-bar-profile-sheet
  every screen prints its own `titleLarge` heading and account state has nowhere to live. Put a
  static 64dp bar above the page area, full-bleed in `surfaceContainer`, with
  `Spacing.screenHorizontal` padding inside it (DESIGN §11 "Root / feed": title `titleLarge`,
  actions 24dp in 40dp targets, no scroll behaviour, no logo, so it never moves or collapses).
  Because the app is edge-to-edge, the band has to cover the status-bar strip: put the `Surface`
  outside the top inset and consume the inset inside it, so LiftingShell.kt's outer `Column` keeps
  only the horizontal and bottom insets. Left: the page's title, from a second `@StringRes title`
  field on `Destination` next to the `label` the nav bar reads, so both words live on the same enum
  and stay in one place; three of the four titles reuse the tab's own string (`nav_home`,
  `nav_plan`, `nav_exercises`) and Comp takes the existing `comp_title`, "Competitions", so the tab
  keeps its short "Comp" (four labels have to fit across the bar) while the page header carries the
  full word — that retires the per-screen title line, so delete `Text("Today", ...)` from
  TodayScreen.kt and the `Text(stringResource(...))` title from PlanScreen, CompScreen and
  LiftsScreen, keeping each screen's subtitle and everything below it. Do not add a new string for
  the long form and do not leave `comp_title` orphaned: the bar is now its only reader, which is
  correct. Right: one `Icons.Outlined.AccountCircle` at 24dp in `onSurfaceVariant`, inside a 40dp
  `IconButton` whose `contentDescription` is
  `stringResource(R.string.profile)`, and tapping it opens the sheet. The page's horizontal
  padding then moves out of the outer Column: the bar applies it inside itself, and the page Box
  keeps its own as `padding(horizontal = Spacing.screenHorizontal, top = Spacing.xs)` with the
  existing bottom offset of `Metrics.navBarHeight + Spacing.xxs`, so the gap under the bar is the
  reference's ~12dp rather than the old 24dp; the page's `AnimatedContent`, its
  `AppMotion.fastSpatialSpec`/`fastEffectsSpec` transition and each screen's `fillMaxSize()` must
  keep behaving exactly as they do after job 009.
  The sheet reuses `AppSheet` (already 32dp top corners, `surfaceContainerLow`, 24dp content
  padding, drag handle, no close button) with a new `ProfileSheetContent` in `ui/components/`
  inside it, so the content can be previewed and tested without a dialog window. Top to bottom,
  separated by `Spacing.sm`: a header card, two row cards, a centred footer. Header card:
  `Surface` in `surfaceContainerHigh` at `AppShapes.small`, 16dp padding, a badge then a 16dp gap
  before "Sign in" at `titleLarge` in `onSurface`. The badge is the M3 Expressive rosette rather
  than an asset: a `Metrics.profileBadgeSize` (64dp) Box clipped to
  `MaterialShapes.Cookie12Sided.toShape()` filled `primary`, with a 32dp
  `Icons.Outlined.AccountCircle` in `onPrimary` centred in it. `MaterialShapes` and
  `toShape` ship in the material3 1.5.0 already on the classpath and graphics-shapes 1.0.1 is an
  api dependency of it (checked in the module metadata), so this needs no new dependency and no
  new asset; `toShape()` is `@Composable` and `@ExperimentalMaterial3ExpressiveApi`, so the new
  file carries the same `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` the shell already
  uses. That badge is the sheet's one saturated accent, because DESIGN §2.2 assigns
  `primaryContainer`/`onPrimaryContainer` to an accent *region* and `primary`/`onPrimary` to the
  one accent *control*, and the reference's medallion is unmistakably the full-strength fill with
  a light glyph on it; so nothing else in the sheet is tinted, and the same job adds the badge as
  a row in that §2.2 table ("Badge, identity medallion | `primary` / `onPrimary`") so the design
  authority and the code say the same thing: insert it directly after the
  `| The one accent control | primary / onPrimary |` row at DESIGN.md:72, and leave the "one accent
  region per screen, maximum" rule at DESIGN.md:75 standing, since the badge is that one region.
  DESIGN.md is a protected path, so expect the escalation for approval on that one-line edit; make
  the edit and the badge in the same pass and do not leave the doc describing the old behaviour.
  Row cards use
  the same `Surface` and shape, `heightIn(min = Metrics.profileRowMinHeight)` (56dp), 20dp
  horizontal and 16dp vertical padding, a 24dp leading icon in `onSurfaceVariant`, a 16dp gap,
  then the label at `bodyLarge` in `onSurface`: "Statistics" and "Settings". Settings takes
  `Icons.Outlined.Settings`; the core icon artifact ships no chart glyph, so add
  `res/drawable/ic_stats_outlined.xml`, hand-traced like the existing `ic_trophy_outlined.xml`
  (24dp viewport, `strokeWidth` 2, round cap and join, no fill), drawing the reference's rising
  line `M3,17L9,10.5L13.5,15L21,7.5` with the arrow head `M21,12.5V7.5H16`. Footer, centred after
  a `Spacing.md` gap: `${stringResource(R.string.app_name)} ($versionName)` at `labelLarge` in
  `primary`, then `stringResource(R.string.profile_licence)` ("GPL-3.0", which is what the repo's
  LICENSE is) at `bodySmall` in `onSurfaceVariant`. Read `versionName` from
  `LocalContext.current.packageManager.getPackageInfo(packageName, 0).versionName` inside a
  `remember` and fall back to the bare app name when it is null, rather than turning on
  `buildFeatures.buildConfig` (protected file) or hardcoding "0.1.0" where it goes stale.
  Every control in the sheet is deliberately inert for now, as asked: the header card and both
  row cards are plain `Surface`s with no `onClick`, so they carry no click semantics and TalkBack
  does not offer them as actions, while `AppSheet`'s scrim, drag and back still dismiss. Sign-in
  itself (Google account, sync, backup) is out of scope; this pass only puts the header where
  that state will land, and each row goes live in the job that builds its screen.
  Strings in `strings.xml`, read with `stringResource`: `profile`, `profile_sign_in`,
  `profile_statistics`, `profile_settings`, `profile_licence`. Tokens in Spacing.kt:
  `Metrics.topBarHeight = 64.dp`, `Metrics.profileBadgeSize = 64.dp`,
  `Metrics.profileRowMinHeight = 56.dp`. No raw dp, sp or Color in the bar or the sheet.
  Previews: the bar light and dark with Home selected, plus one with Comp selected so the longer
  "Competitions" title is visible at the shortest tab label, and
  `ProfileSheetContent` light and dark, phone-sized, beside each composable. Test beside
  NavBarTest.kt in the same Robolectric + `@GraphicsMode(NATIVE)` + `createAndroidComposeRule`
  style: in the shell assert the bar reads "Home", tap the Plan tab, assert it reads "Plan" and
  that the screen no longer prints its own title (exactly one "Plan" node), tap the Comp tab and
  assert the bar reads "Competitions" while the tab above it still reads "Comp" (exactly one "Comp"
  node, so the short label did not leak into the header), then tap
  `content-desc=Profile` and assert "Sign in", "Statistics", "Settings" and "GPL-3.0" are on
  screen; and render `ProfileSheetContent` alone asserting the three labels exist and that each
  `assertHasNoClickAction()`, which is the requirement that they are dead. Assert the licence
  line, not the version, because `versionName` is null under Robolectric. Verify on the emulator
  against design/reference/Metrolist-izzy.apk and metrolist-profile-sheet.png: its bar is a static
  row with the title at the left and 24dp actions in 40dp targets, its profile sheet a header
  card, one card per row and a centred version/licence footer, its badge the rosette holding a
  person glyph — compare spacing, silhouette and the medallion's saturated fill, never copy.
  Force-stop com.liftinghub and
  com.metrolist.music when done.
- [x] Persist the training session so a cold start restores it: the logged lifts and their set counts. Store it in app-internal storage with the Android framework and the Kotlin standard library only, no new dependency; persist on every change so a process death loses nothing. → 013-persist-training-session
- [ ] Record reps and weight for each set instead of only counting sets, and include them in what is persisted and restored.
- [ ] Add a History screen listing saved training days newest first; opening a day shows the lifts and sets logged on it.
- [ ] Add a Stats screen with a period selector (1 week, 1 month, 3 months) and an overview of sessions, sets and total tonnage for the selected period. It is reached from the profile sheet's inert "Statistics" row: wire that row to open it.
- [ ] Add a training-consistency heatmap to Stats: weeks across, weekdays down, each day shaded by the sets logged that day, with a less-to-more legend. Draw it with Compose, no charting library.
- [ ] Add training-habits charts to Stats: the distribution of sets by hour of day and by weekday, with the peak hour or day called out above the chart. Draw them with Compose, no charting library.
- [ ] Add a Settings screen reachable from the shell with theme mode (system, light, dark), persisted across launches. It is reached from the profile sheet's inert "Settings" row: wire that row to open it.