# Backlog

/factory next takes the first unchecked item, checks it, and runs it.
Keep one feature per line as `- [ ]`, small enough for one pass through the loop.

- [x] The navbar must have this 4 elements: Home (with an icon of a house), Plan (with an icon of a calendar), Competitions or Comp for short (with an icon of a trophy) and Exercises (with an icon representing a list) → 003-navbar-four-tabs
- [x] Remove the boxy tab-press shadow in the navbar: while a tab is held, the pressed indication from selectable() in NavTab (ui/navigation/LiftingShell.kt) covers the whole tab cell with a hard-cornered grey rectangle, especially visible in the light theme. Bound the press feedback to the icon capsule so no full-cell rectangle shows; theme tokens and DESIGN.md motion only, no new dependency. You can find some example of the issue at .shot-navbar/ → 004-navbar-press-shadow
- [x] Make clicking a navbar tab animate like the reference app, in two motions. The icon glyph: today it hard-cuts from outlined to filled in one frame (the if-selected icon passed to TabGlyph in NavTab, ui/navigation/LiftingShell.kt), while the reference cross-fades and scales the old glyph out and the new one in over roughly 100-150ms; animate the swap from the existing motion tokens (MotionScheme effects specs or AppSprings; no new duration, curve or dependency). The capsule: it settles in ~210ms (spring(0.9f, 700f) in AppSprings.navBar, DESIGN.md §6.1) where the reference's indicator pops in roughly 120ms (measured on the emulator); retune AppSprings.navBar to land that timing and update the DESIGN.md §6.1 row to match, expecting that edit to escalate for approval since DESIGN.md is a protected path. Icons and labels keep their place and nothing travels between tabs. Match design/reference/reference.apk on the emulator (compare Home against Library taps; its Search tab pushes a route and hides the bar), recording with animator_duration_scale 5 when the motion is too fast to judge by eye. → 005-navbar-tab-motion
- [x] Make the navbar capsule appear and disappear exactly like the reference app's pill, which comes from Material 3's own ShortNavigationBarItem (the reference uses it unchanged): the pill is always laid out at full size and only its alpha animates, driven by the Expressive default spatial spec, spring(0.8f, 380f), roughly 100ms of fade with a soft tail settling near 300ms, the same spec in both directions. Today NavTab fades and scales the capsule from zero with the bespoke spring(0.9f, 1800f) (ui/navigation/LiftingShell.kt). Change the capsule layer to alpha only, drive it with AppMotion.defaultSpatialSpec (the scheme token Material 3 itself uses; no new duration, curve or dependency), delete the now-unused AppSprings.navBar token and its tests, and update DESIGN.md §6.1's row and §9's "fades and scales" sentence to the fade mechanism; DESIGN.md is a protected path, so expect those edits to escalate for approval. The geometry stays 58 × 35 at Metrics.navCapsuleWidth/Height and nothing travels between tabs. Verify against design/reference/reference.apk on the emulator, with animator_duration_scale 5 if the fade is too soft to judge by eye. → 006-navbar-capsule-fade
- [x] Give the navbar selection the reference app's real two-part motion, which the last two passes missed. The capsule: the Material 3 item the reference's phone bar renders does not fade it in place, it narrows it. The item measures the indicator at `totalIndicatorWidth * indicatorAnimationProgress` with the height fixed (material3 NavigationItem.kt, TopIconOrIconOnlyMeasurePolicy) and the Indicator composable multiplies its alpha by that same progress, so one float on MotionSchemeKeyTokens.DefaultSpatial collapses the pill horizontally from both edges toward its centre while it softens and the height never changes. Measured on design/reference/reference.apk at 29.97fps, the outgoing pill goes 124, 120, 109, 103, 88 px wide with its height pinned at 92 px and its colour still full until the last frames, then it is gone; the incoming pill grows back the same way in about 300ms. Today NavTab only fades the capsule at its full 58 x 35 size (capsuleProgress to graphicsLayer alpha on a matchParentSize box, ui/navigation/LiftingShell.kt), so it vanishes in place instead of collapsing, which is why it still reads wrong. Lay the capsule out `Metrics.navCapsuleWidth * capsuleProgress` wide and `Metrics.navCapsuleHeight` tall, centred in the existing 58 x 35 box so the icon and the label never move, with alpha = capsuleProgress on the same layer, all from the one float already on AppMotion.defaultSpatialSpec; no scaleX or scaleY (a scaled capsule squashes its corner radius instead of re-measuring the shape) and no new duration, curve, spring or dependency. The icon: the reference wraps the glyph in AnimatedContent keyed on `selected`, entering with fadeIn() + scaleIn(initialScale = 0.8f) and leaving with fadeOut() + scaleOut(targetScale = 0.8f) (the reference's AdaptiveNavigationScaffold.kt), so the outgoing glyph shrinks to 0.8 as it fades and the incoming one grows from 0.8 to 1.0, settling in about 400ms. Today NavTab stacks the outlined glyph (alpha 1 - p, scale 1 to 0.85) over the filled one (alpha p, scale 0.85 to 1) on AppMotion.fastEffectsSpec, a ~100ms dissolve at a smaller scale than the reference uses. Drive both glyphs from one float on AppMotion.defaultSpatialSpec and set Metrics.navGlyphSwapScale to 0.8f, keeping the two glyphs complementary in alpha so the box never changes size. Update DESIGN.md §6.1's capsule row and §9's "fades out in place at its full 58 x 35 size ... (alpha only)" sentence to the narrowing mechanism and the glyph scale; DESIGN.md is a protected path, so expect those edits to escalate for approval. Verify against design/reference/reference.apk on the emulator by tapping Home against Library (its Search tab pushes a route and hides the bar), with animator_duration_scale 5 when 300ms is too quick to judge by eye. → 007-nav-capsule-glyph-motion
- [x] The focused item in the navbar should have the label colored the same as the pill, instead of being flat white/black depending on the theme. For instance, when clicking the exercises element, at the same time of the pill to appear, its label should also change color. (GitHub issue #8) → 008-navbar-label-pill-color
- [x] Fade and micro-scale the page when the selected navbar tab changes: today the shell swaps screens in one frame (the `when (destination)` block inside the weighted Box in LiftingShell.kt), so a tab tap cuts. DESIGN.md §6.2 already fixes the page transition as `scaleIn(0.96) + fadeIn` mirrored in and out on the expressive spatial and effects specs, and the reference does exactly that on a tab switch: its content AnimatedContent runs the Default pattern, entering with `scaleIn(fastSpatialSpec, 0.96f, Center) + fadeIn(fastEffectsSpec)` and leaving with `scaleOut(fastSpatialSpec, 0.96f, Center) + fadeOut(fastEffectsSpec)`; measured off its recording, the page area ramps over roughly 400ms instead of cutting. Replace the `when` with an `AnimatedContent` over `destination`, taking `targetState = destination`, that transitionSpec, a `label`, and `modifier = Modifier.fillMaxSize()`, and leave each of the four screens with its own `fillMaxSize()`; drive the scale from `AppMotion.fastSpatialSpec` and the fades from `AppMotion.fastEffectsSpec`, both tokens already in ui/theme/Motion.kt, so there is no new duration, curve, spring or dependency and nothing changes in app/build.gradle.kts, because `androidx.compose.animation` is already on the compile classpath (LiftingShell.kt imports `animateColorAsState` from it), which puts `AnimatedContent`, `fadeIn`, `scaleIn` and `togetherWith` in reach. Keep the training session hoisted exactly where it is (`rememberSaveable` above the block) so no page swap can lose it, and rely on Compose's own `MotionDurationScale` handling to snap the transition when the system animator scale is 0 rather than adding a bespoke reduced-motion flag or an enabled switch; DESIGN.md needs no edit for this one, since §6.2 already specifies the 0.96 scale and the fade. Out of scope in this pass: shared elements, `SeekableTransitionState` and predictive back, and per-tab scroll retention through `rememberSaveableStateHolder` — the four screens stay as they are, tabs are not a back stack, and no tab keeps internal state it does not keep today. Pin the behaviour in a Robolectric test beside NavBarTest.kt in the same `createAndroidComposeRule` + `@GraphicsMode(NATIVE)` style: click a tab and assert the arrived screen's heading is displayed, and that switching back renders the first screen again; do not assert the old page is gone, because both pages stay composed for the length of the cross-fade. Verify on the emulator against design/reference/reference.apk (Home against Library; its Search tab pushes a route and hides the bar), recording with animator_duration_scale 5 to compare the two envelopes, and confirm a fast double tap across two tabs settles on the last one with no blank page. → 009-navbar-tab-page-transition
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
  against design/reference/reference.apk and profile-sheet.png: its bar is a static
  row with the title at the left and 24dp actions in 40dp targets, its profile sheet a header
  card, one card per row and a centred version/licence footer, its badge the rosette holding a
  person glyph — compare spacing, silhouette and the medallion's saturated fill, never copy.
  Force-stop com.liftinghub and
  the reference app when done.
- [x] Make the profile card float like the reference instead of rising from the bottom edge. The → 013-profile-card-float
  reference is not a bottom sheet: its phone path, `AccountPopupDialog` in the reference's
  `shared/ui/components/`, is a `Dialog` holding a centred card, and on
  design/reference/profile-sheet.png at 1080px wide and 2.625 density that card measures
  379dp wide (16dp side margins, x 43..1037), floats with its top at 239dp and its bottom at
  714dp, so the page and the nav bar stay visible and dimmed on all four sides of it, and has 28dp
  corners and no drag handle. That is the one
  thing job 012 got wrong, and it got it wrong because this backlog line's predecessor told it to
  reuse `AppSheet`, not because it departed from its brief. What shipped is `AppSheet` at
  LiftingShell.kt:224: full-bleed, square at the bottom, pinned to the screen's bottom edge, with a
  drag handle, covering the whole bottom 45% of the screen and hiding the nav bar behind it.
  Everything inside the card is already right, so do not touch it: the 96dp header, the 64dp
  rosette, the type scale, the footer, and the dead rows all match the reference.
  Presentation, in ProfileSheetContent.kt, replacing only that one call site and leaving `AppSheet`
  and every other sheet in the app alone. The reference's phone path is a `Dialog`, not the
  anchored popup it uses elsewhere: `AccountPopupDialog` in
  `shared/ui/components/AccountPopupDialog.kt` builds a `Dialog` with
  `DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = true)` around a
  `Box(fillMaxSize)` whose `detectTapGestures` calls the dismiss, `contentAlignment = Center`, and
  then a card `Modifier.padding(16.dp).widthIn(max = 480.dp).fillMaxWidth()` with
  `RoundedCornerShape(28.dp)`, `color = surface` and `.shadow(6.dp, shape)`, its content padded
  14dp. Copy that honestly in this app's tokens: `Dialog` with
  `DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = true)` and
  `onDismissRequest = onDismiss`; inside it a full-size `Box` with
  `contentAlignment = Alignment.Center` carrying the outside-tap dismissal, which the reference has
  to implement by hand: with `usePlatformDefaultWidth = false` the dialog fills the window, so the
  platform has nothing outside to detect and the card would otherwise close only on back. Then the
  card as a `Surface` with `Modifier.fillMaxWidth().padding(horizontal = Spacing.sm)` (16dp
  margins, matching the reference's `padding(16.dp)`), `shape = AppShapes.large` (28dp on all four
  corners, which is the reference's own 28dp and a token that already exists), `color = surface`
  (the reference's fill, so the `surfaceContainerHigh` rows stay a step darker), and
  `shadowElevation = Metrics.pillShadow` (the reference casts 6dp; DESIGN §7 admits only an 8dp
  floating and a 24dp dialog shadow, so use the 8dp one instead of inventing a third). Content
  padding stays `Spacing.sm`, 2dp off the reference's 14dp because 14dp is not on the scale, and
  skip the reference's `widthIn(max = 480.dp)`, since on a phone the 16dp margins already decide
  the width and the cap would need a token that does not exist. The dialog window centres the
  card, which is where the reference sits (its midpoint is 476dp against a 462dp screen centre).
  Do not try to reach this shape by padding `AppSheet`, by passing `dragHandle = null`, or by a
  transparent container, because `ModalBottomSheet` always anchors to the bottom edge.
  Then the rhythm: the row cards go from 56dp to `Metrics.profileRowMinHeight = 72.dp`, which is
  the reference's measured row height; keep every gap and the outer padding at `Spacing.sm`, even
  though the reference spaces its groups 12dp apart, because `Spacing` has no 12dp step — the 12dp
  values in the app are `Metrics` dimensions, not gaps — and inventing a step for one gap is worse
  than being 4dp airier.
  DESIGN.md §10.5 says a sheet is a `ModalBottomSheet` with 32dp top corners, a drag handle and
  24dp padding, dismissed by drag, scrim or back, and this card has no handle and no drag. So the
  same job adds a paragraph to §10.5 directly after the sheet paragraph: "The profile card is the
  one floating sheet: a centred dialog-style card at 16dp side margins, all four corners at 28dp,
  filled `surface`, no tonal elevation, 16dp content padding, floating on the 8dp shadow, with no
  drag handle and no close button; a tap outside, the scrim and back all dismiss it, and the nav bar
  stays visible behind it."
  DESIGN.md is a protected path, so expect the escalation for approval; make the doc edit and the
  code change in the same pass, and do not leave §10.5 describing a card the app no longer has.
  Test, beside TopBarTest.kt in the same Robolectric + `@GraphicsMode(NATIVE)` style: the existing
  assertions that tapping `content-desc=Profile` reveals "Sign in", "Statistics", "Settings" and
  "GPL-3.0" must keep passing now that the content lives in a dialog window, so use
  `useUnmergedTree` where a node needs it rather than moving content back out of the dialog; keep
  the inert-row assertions. Do not try to automate the dismissal: a dialog window's back press does
  not route through the activity's `OnBackPressedDispatcher` under Robolectric and Espresso is not
  on the test classpath, so verify back and scrim by hand on the device instead.
  Update the two previews: `SheetPreview` currently fakes a `surfaceContainerLow` box with 24dp
  padding, so it must now show the card centred on a dimmed page with its 16dp margins, its 28dp
  corners and its 8dp shadow, light and dark, phone-sized. The card and the page share `surface`,
  so the shadow in the preview and the scrim on the device are what separate them; do not read that
  as a bug and do not tint the card to compensate. Verify on the device against
  design/reference/profile-sheet.png using the same measurements this brief was written
  from: the card's left and right edges land 42px from the screen edges at 1080px width, all four
  corners are round, there is no drag handle, the nav bar is still visible behind the scrim, the
  row cards are 189px tall, and `adb shell input keyevent KEYCODE_BACK` closes it. Force-stop
  com.liftinghub when done.
- [x] Give the profile card the reference's entrance motion, in three layers. Nothing in → 014-profile-card-entrance-motion
  ProfileSheetContent.kt animates today — no `animate`, `Animatable` or `graphicsLayer` in the file
  — so the card, its medallion, both rows and the footer all arrive in a single frame at full
  opacity and full size. The reference does three things at once, all readable from its source and
  visible when its card opening is recorded at 5× animator scale.
  The card itself: `PopupMotion.kt` gives the container `alpha` from `Animatable(0f)` and `scale`
  from `Animatable(0.95f)`, animated together in one `LaunchedEffect` — alpha to 1f on
  `fastEffectsSpec`, scale to 1f on `fastSpatialSpec`. So in `ProfileCard` wrap the `Surface` in
  `Modifier.graphicsLayer { alpha = ...; scaleX = ...; scaleY = ... }` fed by two `Animatable`s
  held in `remember` and started from `LaunchedEffect(Unit)`, reaching 1f on
  `AppMotion.fastEffectsSpec<Float>()` and `AppMotion.fastSpatialSpec<Float>()` respectively. Leave
  the platform dim alone, as the reference does.
  The stagger, which DESIGN §6 already specifies ("Entrance stagger, short lists only: 70ms per
  index, rise 24dp, scale 0.96 → 1"): the reference wraps each group in
  `Modifier.expressiveEntrance(index)`, which starts `alpha` 0, `translationY` 24dp and scale 0.96,
  waits `index * 70ms`, then animates all three to rest on `slowSpatialSpec`. Do the same in
  `ProfileSheetContent` for the header card, the Statistics row, the Settings row and the footer,
  with indices 0, 1, 2, 3 and `AppMotion.slowSpatialSpec<Float>()`. The reference numbers its groups
  0, 2, 3, 4 because it carries one more row than this app; the 70ms step is what matters, not the
  gaps in the sequence.
  The medallion's twist, which is the spin that is missing: in `AccountMenuHero` the 64dp avatar
  `Box` carries `graphicsLayer { scaleX = scale; scaleY = scale; rotationZ = (1f - value) * -45f }`
  with `scale = 0.6f + 0.4f * value` and `value` animating 0→1 on `slowSpatialSpec`, so the rosette
  starts at 60% size and 45° anticlockwise and grows upright into place. Apply those same three
  properties to the badge `Box` already in `HeaderCard`, driven by one `Animatable` on
  `AppMotion.slowSpatialSpec<Float>()`. Change that badge's shape in the same pass: it is
  `MaterialShapes.Cookie12Sided.toShape()` today, which came from counting the bumps off the
  screenshot by hand and landing ambiguously, and the reference's `AccountMenuHero` uses
  `MaterialShapes.Cookie9Sided`, so switch it to nine bumps; the twist is exactly what makes the
  bump count legible, which is why this belongs with the motion rather than in a pass of its own.
  Tokens, in Spacing.kt: `Metrics.dialogEnterScale = 0.95f`, `Metrics.entranceRise = 24.dp`,
  `Metrics.entranceScale = 0.96f`, `Metrics.entranceStaggerMs = 70`,
  `Metrics.profileBadgeEntranceScale = 0.6f`, `Metrics.profileBadgeEntranceRotation = -45f`; no raw
  float, `dp` or millisecond in the composables. Hold every `Animatable` in `remember` so a
  recomposition cannot restart the entrance, and do not animate anything on close (the next line
  covers that).
  DESIGN.md: the card scale and the stagger are already sanctioned there — §10.1's dialog row reads
  "enter 0.95 → 1 on fastSpatialSpec + fastEffectsSpec", and §6 carries the stagger — but the
  medallion's twist appears nowhere in it, so the same job adds one line to §6: "**Profile
  medallion:** on every open the rosette starts at 60% size and 45° anticlockwise and settles
  upright on `slowSpatialSpec`." DESIGN.md is protected, so expect the escalation for approval, and
  land the doc line and the code in the same pass.
  Out of scope, deliberately: the exit. The reference also fades and shrinks the card on dismiss,
  and matching that means keeping the dialog composed while an outgoing animation runs, so leave
  dismissal exactly as it works now — scrim tap and back close it with no outgoing motion.
  Tests: add no assertion, since this is timing and Robolectric's clock would only pin the
  intermediate frames; the existing TopBarTest assertions must still pass untouched, which also
  proves the entrance does not leave the card stuck mid-animation for a test that queries it. Verify
  on the device with `settings put global animator_duration_scale 5.0`: record the card opening and
  expect, in order, the card fading and scaling up as a whole, the medallion tilted and small before
  it settles upright, then the header, Statistics, Settings and the footer arriving about 70ms
  apart; compare with the same recording of design/reference/reference.apk. Then
  `settings delete global animator_duration_scale` and force-stop com.liftinghub and
  the reference app.
- [x] Animate the profile card out when it closes, so dismissing is not a snap. The shell holds the → 015-profile-card-exit-motion
  card open as a plain boolean and renders `if (profileOpen) ProfileCardDialog(onDismiss = {
  profileOpen = false })`, so clearing that flag removes the dialog from composition and destroys
  its window in the same frame; there is nothing left to animate, and the card, the rows and the dim
  all vanish together. The reference inverts the order: `PopupVisibility(dismissal.visible,
  onHidden = { dismissal.finish(onDismiss) })` keeps the card composed while its `alpha` animates to
  0f on `fastEffectsSpec` and its `scale` to 0.95f on `fastSpatialSpec`, and runs the real
  dismissal only in the completion callback. A dismiss request starts an animation; the state
  change happens when it ends.
  Build it as three phases rather than a boolean: `open` and `closing` in `rememberSaveable`, where
  a dismiss request sets `closing` and keeps the dialog composed, and the completion clears both and
  runs whatever the dismissal owed. Drive the card's two `Animatable`s from one
  `LaunchedEffect(closing)` that re-targets them to 0f and 0.95f on
  `AppMotion.fastEffectsSpec<Float>()` and `AppMotion.fastSpatialSpec<Float>()` — the same pair the
  entrance uses, so the exit is the entrance read backwards — and treat open→close→open mid-exit as
  a retarget rather than a queue, the way `PopupMotion.kt` drives one `LaunchedEffect(visible)`.
  This line assumes the entrance line above landed and therefore that the card's `alpha`/`scale`
  pair and `Metrics.dialogEnterScale` (0.95f) already exist; if it did not, add that pair here and
  keep the same token name.
  Leave the dim alone. I had expected to draw our own scrim to fade it, but the reference's dim
  belongs to its dialog window and stays at full strength until the window closes, so drawing one
  would be inventing motion the reference does not have. Keep the platform dim and the full-size
  tap-to-dismiss Box, and make `onDismissRequest` do nothing while `closing`, so a second tap or a
  back press during the exit cannot double-dismiss.
  Tokens: reuse `Metrics.dialogEnterScale`; add nothing new.
  DESIGN.md §10.1 documents only the enter ("enter 0.95 → 1 on fastSpatialSpec + fastEffectsSpec"),
  so the same job extends that row to the leave as well: "enter 0.95 → 1 and leave 1 → 0.95, alpha
  1 → 0 on the same pair". That is a protected path, so expect the escalation for approval, and land
  the doc and the code in one pass.
  Test, beside TopBarTest.kt in the same Robolectric + `@GraphicsMode(NATIVE)` style: render the
  card with a recording `onDismiss` and assert the callback has not fired while the exit is in
  flight, then advance the test clock past the animation with `mainClock.advanceTimeBy` and assert
  it fired exactly once. That pins the deferred dismissal without depending on driving synthetic
  touch input at a dialog window's scrim, which Robolectric makes awkward. Verify on the device with
  `settings put global animator_duration_scale 5.0`: tapping outside shrinks and fades the card
  before its window disappears, and a second tap during the exit does not dismiss twice; then
  `settings delete global animator_duration_scale` and force-stop com.liftinghub.
- [x] Close the gap between the profile card's two footer lines so it matches the reference. `Footer()` → 016-profile-footer-gap
  in ProfileSheetContent.kt stacks the version `Text` and the licence `Text` in a `Column` with no
  `verticalArrangement`, so they sit flush: on the device the version's box ends at y 1643 and
  `GPL-3.0` begins at 1643, a 0px gap. The reference's equivalent block is a `Column` with
  `verticalArrangement = Arrangement.spacedBy(2.dp)` (the footer block in AccountMenu.kt), and on
  the same 1080px screen at 2.625 density its two lines measure 5px apart, box to box — exactly 2dp.
  So give that `Column` `verticalArrangement = Arrangement.spacedBy(Metrics.profileFooterGap)` and add
  `Metrics.profileFooterGap = 2.dp` to Spacing.kt. Do not reach for `Spacing.xxs` (4dp): it is twice
  the reference's gap, and 2dp is not on the 4/8/16/24 scale, so it needs its own metric rather than
  a scale step invented for one call site. Change nothing else — the two styles (`labelLarge` on
  `primary`, `bodySmall` on `onSurfaceVariant`), the centring and the card's 16dp padding already
  match, and the two line heights are what supply the rest of the reference's 14px ink-to-ink gap, so
  do not add spacing above the version line or below the licence to "balance" it.
  Test beside TopBarTest.kt in the same Robolectric style: with the card open, assert the licence
  node's `boundsInRoot.top` sits at least 2dp below the version node's `boundsInRoot.bottom` — read
  the two bounds from their semantics nodes rather than asserting a pixel count, so it survives a
  density change but still fails if the gap goes back to zero. Verify on the device with the card
  open: the version box ends 5px above the licence box at 1080px width, which is 14px between the
  version text's descender and the top of `GPL-3.0`, and both lines stay centred.
- [x] Give the shell its first pushed route and build the Settings screen on it: a hub with an → 017-settings-route-theme-mode
  in-settings search field and an Interface section whose Appearance row opens an Appearance screen
  holding the app's one real setting, theme mode (System, Light, Dark), applied at once and remembered
  across launches. Nothing about routes exists today: `LiftingShell` holds `selectedOrdinal` and
  `ProfileCardPhase` and nothing else, the page area's `AnimatedContent` keys on `Destination`, and
  the profile card's Settings row is inert (`ProfileRow` in ProfileSheetContent.kt is documented as
  "One inert row... nothing to press yet"). So this line is the route stack, the collapsing header
  the reference puts on every settings screen, the hub, the Appearance screen, and the one preference
  behind them. **Routes.** Add `internal enum class Route { Settings, Appearance }` under
  `ui/navigation/` and
  `val routeStack = rememberSaveable(saver = RouteStackSaver) { mutableStateListOf<Route>() }` beside
  the session list; model the saver on the existing `SessionSaver` `listSaver` — store the names,
  restore with `Route.entries.firstOrNull { it.name ==... }`, and drop an unknown name instead of
  throwing. `BackHandler(enabled = routeStack.isNotEmpty()) { routeStack.removeLast() }`;
  `androidx.activity:activity-compose` 1.13.0 is already a dependency, so nothing new is added. Make
  the page area's target a two-case sealed `Page` — `Page.Tab(destination)` / `Page.Route(route)` — so
  the existing §6.2 `fadeIn + scaleIn(0.96)` ↔ `fadeOut + scaleOut(0.96)` pair on `fastEffectsSpec` /
  `fastSpatialSpec` covers tab→route and route→route without a second spec. The reference pushes with
  its own horizontal slide, and DESIGN §6.2 asks for a container transform from a row to its detail;
  both are motion lines of their own, so do not invent a third transition here and do not let the
  cross-fade drift from the tabs' pair. **The bar leaves.** While a route is open the shell's static
  `TopBar` is not composed and `NavBar` is not composed. Turn the Column's fixed
  `padding(bottom = Metrics.navBarHeight + Spacing.xxs)` into
  `animateDpAsState(if (routeStack.isEmpty()) Metrics.navBarHeight + Spacing.xxs else 0.dp, AppMotion.defaultSpatialSpec())`
  and wrap `NavBar` in
  `AnimatedVisibility(visible = routeStack.isEmpty(), enter = expandVertically(AppMotion.defaultSpatialSpec(), expandFrom = Alignment.Bottom), exit = shrinkVertically(AppMotion.defaultSpatialSpec(), shrinkTowards = Alignment.Bottom))`.
  Both ride that one scheme spec, so the bar leaves and the page takes its space in the same motion;
  the reference does exactly this, bottom-anchored (its own spring is 0.9 damped / 700 stiffness,
  which the scheme's default spatial spec replaces — no new duration, curve or spring). **The header
  collapses.** Build it once in `ui/components/DetailHeader.kt` as
  `DetailHeader(title, scrollState, onBack, modifier)`, and use it on every route. It is one
  `Surface` full-bleed to both screen edges (so no page padding may wrap it) that applies
  `WindowInsets.statusBars` itself, because on a route there is no shell `TopBar` to hold that inset.
  Geometry, from `design/reference/settings.png` and `design/reference/settings-more.png` at 1080px and
  2.625 density, all measured below the status bar: expanded the header is 108dp — a 64dp row holding
  a 40dp `IconButton` (`Metrics.touchTarget`) with a 24dp `Icons.AutoMirrored.Outlined.ArrowBack` at
  the 16dp margin and 12dp of air above and below it, then the title's own 44dp box at the 16dp
  margin; the reference's boxes land exactly on 64 + 44 = 108. Collapsed it is that same 64dp row,
  with the title beside the back target: its left edge measures 148px = 56dp, which is 16 + 40 with no
  gap, and its box is 74px = 28dp, our `titleLarge`. So drive one float from the page's own
  `ScrollState`: `fraction = (scrollState.value / collapseDistancePx).coerceIn(0f, 1f)` where the
  distance is the difference between those two heights (44dp), which is 1:1 with the finger and needs
  no nested-scroll plumbing or second spec, and use it to lerp four things — the header height (108dp
  → 64dp), the title style (`androidx.compose.ui.text.lerp` from `displaySmall` to `titleLarge`,
  which also shrinks the box 44dp → 28dp and keeps the leading honest), the title's x (16dp → 56dp)
  and its y (64dp → the collapsed row's `(64 - 28) / 2` = 18dp), and the container colour (`surface`
  at rest → `surfaceContainerHigh` when scrolled, which is what the reference's bar tints to). The
  title is one line, `maxLines = 1`, ellipsized. Use `displaySmall`, not `headlineLarge`: the
  reference's title box is 116px = 44dp, which is exactly `displaySmall`'s 36sp/44sp box, while
  `headlineLarge` would be 40dp and its ink would come out about 15% small. This is the reference's
  `LargeFlexibleTopAppBar` behaviour implemented on our own tokens: `material3`'s component pins its
  expanded title to `headlineMedium` (28sp) and would need fighting to reach the reference's 44dp box,
  and doing it by hand keeps the two styles at the ends of one lerp. **Routes are full-bleed.** The
  shell's page area currently applies
  `padding(start = Spacing.screenHorizontal, top = Spacing.xs, end = Spacing.screenHorizontal)` to
  every page; a route must not inherit it, or the header's tint and its status-bar inset stop at 16dp
  instead of the screen edge. So move that padding inside the `Page.Tab` branch (tabs keep it) and let
  each route apply its own 16dp to its content, below its header. Only the top padding is dropped for
  routes: the header supplies its own space. **The hub.** `ui/screens/SettingsScreen.kt` as
  `SettingsScreen(onOpenAppearance: () -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier)`:
  `DetailHeader`, then a scrolling `Column` with the search field, the `SectionLabel("Interface")`
  and the Appearance row. Measured on `design/reference/settings.png`: the search field is
  147px = 56dp tall, spans the same 16dp page margins as the cards, has a full corner radius and sits
  on `surfaceContainerHigh` (it measures one step above the row cards, not below), with a 24dp
  `Icons.Filled.Search` at the 16dp leading padding, 16dp to the hint, and the hint (`bodyLarge` in
  `onSurfaceVariant`) starting 179px = 68dp from the screen edge; the first section label's box then
  sits 24dp below the field. Row cards are 189px = 72dp tall and 379dp wide (16dp page margins, the
  same as the profile card), 20dp radius, on a `surface` page and on `surfaceContainer` themselves;
  rows inside one group sit 11px = 4.2dp apart; a section label's box sits 64px = 24dp below the
  previous element and 32px = 12dp above its first card, and its left edge is the card's left edge,
  with no extra indent. Inside a row: 16dp horizontal padding, a 32dp icon box, a 16dp gap, then the
  title (`bodyLarge`) with an optional description under it (`bodyMedium` in `onSurfaceVariant`), and
  a trailing 24dp chevron whose ink ends 16dp from the card's right edge; the reference's title ink
  starts 169px = 64.4dp from the card's left edge, which is exactly 16 + 32 + 16. A row with no icon —
  everything inside a sub-page, below — starts its text at the 16dp padding instead. Build the row
  once in `ui/components/SettingsRow.kt` as
  `SettingsRow(title, modifier, description: String? = null, leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null, onClick: (() -> Unit)? = null)`
  — the leading slot is a composable rather than an `ImageVector` because the Appearance row's glyph
  is a local drawable while the Info row's will be `Icons.Outlined.Info`; this is the same slot shape
  `ProfileRow` already takes. The row is a `Surface` on `AppShapes.small` (20dp, matching LiftRow)
  with `color = surfaceContainer`, containing a `Row` with
  `heightIn(min = Metrics.settingsRowMinHeight)` and
  `padding(horizontal = Metrics.settingsRowHorizontal, vertical = Spacing.xs)` so a two-line row
  settles at exactly 72dp and a wrapped description grows it, `verticalAlignment = CenterVertically`.
  Only a row with an `onClick` gets a press ripple and `Role.Button` on its semantics; the rest stay
  static surfaces. **The search field** is its own small composable in the same file,
  `SettingsSearchField(query, onQueryChange, modifier)`: a `Surface` pill at
  `Metrics.searchFieldHeight` (56dp) on `surfaceContainerHigh`, holding a `BasicTextField` with the
  `Icons.Filled.Search` leading glyph and, when the query is empty, a hint at `bodyLarge` in
  `onSurfaceVariant`; the query is `rememberSaveable`. It filters the hub's own rows —
  case-insensitive `contains` against each row's title and description — hides any section left with
  no match, and when nothing matches shows one centred `bodyMedium` line in `onSurfaceVariant`, 24dp
  of padding, saying so. It searches this screen only, not the sub-pages behind it: deep search needs
  the pages to register their rows, which is worth building when there are pages beyond these two.
  Wire the profile card's Settings row through a new `onOpenSettings` on `ProfileCardDialog` so it
  pushes `Route.Settings` and closes the card — Statistics stays inert. **The Appearance row's
  glyph.** `material-icons-core` 1.7.8 carries no palette, brush, tune or contrast glyph (it has
  `Info` and `Settings`, and neither fits this row), so add `res/drawable/ic_appearance_outlined.xml`
  beside `ic_stats_outlined.xml`, traced in the same convention — a stroked circle plus its right
  half filled, 24dp viewport, `strokeWidth = 2`, round caps, and `fillColor = "#00000000"` on the
  outline so `Icon(tint =...)` recolours it. **Appearance.** `ui/screens/AppearanceScreen.kt` as
  `AppearanceScreen(themeMode: ThemeMode, onThemeModeChange: (ThemeMode) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier)`:
  `DetailHeader`, then `SectionLabel("Theme")` and one row — title "Theme mode", no description, no
  icon, trailing value in `bodyLarge` on `primary` (the reference's `Auto` is the accent colour) plus
  a 24dp `Icons.Filled.KeyboardArrowDown` in `onSurfaceVariant`, 8dp apart. Tapping the row opens a
  `DropdownMenu` shaped per DESIGN §10.1: `shape = AppShapes.large` (28dp),
  `containerColor = surfaceContainer`, `tonalElevation = 0.dp`,
  `shadowElevation = Metrics.pillShadow` (a menu is a floating surface, and 8dp is one of the two
  shadows §7 allows), anchored under the row's trailing edge. Three items in a `Column` padded
  `Spacing.xs`, each a `Surface` at `heightIn(min = Metrics.controlHeight)` with 16dp horizontal
  padding and a leading slot, then an 8dp gap and the label at `bodyLarge`. The selected item is a
  full-radius fill in `secondaryContainer` with its label in `onSecondaryContainer` and
  `Icons.Filled.Check` (24dp, `primary`) in that slot; an unselected item is transparent and shows a
  swatch of the theme it would give you — `Metrics.menuSwatchWidth` x `Metrics.menuSwatchHeight` (72dp
  x 32dp, measured 189px x 84px in `design/reference/appearance-menu.png`) filled with that
  mode's own `surface`: `appColorScheme(dark = false).surface` for Light,
  `appColorScheme(dark = true).surface` for Dark, and the currently resolved `surface` for System,
  which is what "follow the system" gives you right now. Give the swatch `AppShapes.extraSmall` (16dp)
  even though the reference's corners measure about 8dp: the app's corner floor is 16dp and a swatch
  is not worth breaking it for. Selecting an item reports it upward and closes the menu, and the
  screen shows the new value at once. **The preference.** `ui/theme/ThemeMode.kt`:
  `enum class ThemeMode { System, Light, Dark }` plus
  `fun ThemeMode.isDark(systemInDark: Boolean): Boolean` (`System` → the argument, `Light` → false,
  `Dark` → true). `data/Preferences.kt`: `class Preferences(context: Context)` over
  `context.getSharedPreferences("preferences", Context.MODE_PRIVATE)`, with
  `var themeMode: ThemeMode` backed by `mutableStateOf`, a private set and
  `fun setThemeMode(mode: ThemeMode)` writing `putString("theme_mode", mode.name).apply()`; an
  unknown or missing stored name falls back to `System` and never throws. This line is the human
  authorisation for that one file and that one key: nothing else is written, no session data, no
  database, no new dependency — the framework's `SharedPreferences` and the standard library only.
  `MainActivity` then does `val preferences = remember { Preferences(applicationContext) }`,
  `LiftingHubTheme(darkTheme = preferences.themeMode.isDark(isSystemInDarkTheme()))`, and passes the
  mode and its setter into `LiftingShell(themeMode, onThemeModeChange)`, which forwards them to the
  two screens; give `LiftingShell` defaults of `ThemeMode.System` and `{}` so the existing Robolectric
  tests and previews keep compiling while the app always passes both. Switching cuts rather than
  lerps, because the whole scheme is swapped, exactly as the platform does when the system theme
  flips; DESIGN §6.2's "a theme change lerps the roles" is about a role changing inside one scheme, so
  add no interpolation. Tokens in Spacing.kt: `Metrics.detailHeaderExpandedHeight = 108.dp` (the
  collapsed height is the existing `Metrics.topBarHeight`, 64dp, and the collapse distance is the
  difference), `settingsRowMinHeight = 72.dp`, `settingsRowIconBox = 32.dp`,
  `settingsRowHorizontal = 16.dp`, `settingsHeaderGap = 12.dp` (a label's box to its first card, the
  24dp above the label being `Spacing.md`), `searchFieldHeight = 56.dp`, `menuSwatchWidth = 72.dp`,
  `menuSwatchHeight = 32.dp`. No row-gap metric: §11 now records the 4dp (measured 11px = 4.2dp
  here), and every section holds exactly one row, so there is no call site yet — add
  `settingsRowGap = 4.dp` with the row that needs it. Strings in `app/src/main/res/values/strings.xml`, all read with `stringResource`:
  `settings_title` "Settings", `settings_search_hint` "Search settings", `settings_no_results` "No
  settings match", `settings_interface` "Interface", `settings_appearance` "Appearance",
  `settings_appearance_detail` "Theme and colour", `appearance_title` "Appearance", `settings_theme`
  "Theme", `settings_theme_mode` "Theme mode", `theme_mode_system` "System", `theme_mode_light`
  "Light", `theme_mode_dark` "Dark", `back` "Back" (the back button's content description). Tests,
  beside TopBarTest.kt in the same Robolectric style (`@RunWith(RobolectricTestRunner::class)`,
  `@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")`, `@GraphicsMode(NATIVE)`,
  `createAndroidComposeRule<ComponentActivity>()` from `junit4.v2`): (1) tapping the profile card's
  Settings row shows "Settings" in the header with the Appearance row present and no nav-bar tab in
  the tree, and `compose.activity.onBackPressedDispatcher.onBackPressed()` brings the four tabs back;
  (2) typing "appear" into the search field leaves the Appearance row and typing "zzz" hides every row
  and shows the no-results line; (3) in a short viewport (`qualifiers = "w412dp-h600dp-xxhdpi"`) so
  the hub scrolls, scrolling it shrinks the title node from its 44dp box to its 28dp one, which pins
  the collapse without depending on a recorded frame; (4) `ThemeMode.isDark` maps all three constants;
  (5) constructing `Preferences`, setting `Dark` and constructing a second instance over the same
  context reads `Dark` back, and an unknown stored value reads `System`; (6) rendering the Appearance
  row with a recorded callback, opening the menu and clicking "Dark" reports `Dark`, and the row's
  trailing value then reads "Dark". Previews beside each screen at 412 x 915: Settings at rest,
  Settings with a query that matches nothing, Settings dark, Appearance with `System` and with `Dark`
  selected. Verify on the device: profile → Settings → Appearance → Theme mode → Dark re-themes the
  app under the still-open screen and the menu's two swatches swap with it; type in the search field
  and watch the list filter; rotate, then relaunch after `adb shell am force-stop com.liftinghub` and
  it comes back dark; then back out to the tabs and confirm the bar returns and the page takes its
  full height again; force-stop com.liftinghub when done. The collapse only plays once the hub is
  taller than the screen, which two rows are not, so trust test (3) for it and re-check it by eye when
  the hub grows.
- [x] Add the Info screen behind a second Settings group, built like the reference's About page: a → 018-settings-info-screen
  hero card with the app's mark, name and its version and build as chips, a row of link buttons with
  just GitHub in it for now, a short About paragraph, and the licence at the bottom. `SettingsScreen`
  gains `SectionLabel("Application & about")` below the Interface group and an Info row that pushes
  `Route.Info` (add the case to the enum and the `Page.Route` branch the route-stack line introduced;
  `routeStack`, `DetailHeader`, `SettingsRow` and the page transition all exist by then).
  `ui/screens/InfoScreen.kt` as
  `InfoScreen(version: String?, onBack: () -> Unit, modifier: Modifier = Modifier)`, the route
  supplying `appVersionName(LocalContext.current)`: `DetailHeader`, then a scrolling `Column` with
  `Spacing.md` between blocks. **The hero** is a `Surface` on `surfaceContainer` and `AppShapes.large`
  (28dp), full width inside the 16dp margins, padded `Spacing.md`, content centred: the mark, then
  `Spacing.sm` and the app name at `headlineLarge`, then `Spacing.sm` and a row of chips. The mark is
  a placeholder until there is a logo — an 88dp square (`Metrics.infoMark`) at `AppShapes.medium`
  (24dp) filled `primaryContainer`, holding "LH" at `displaySmall` in `onPrimaryContainer`, centred;
  one composable to replace when the real mark arrives, and no launcher icon is involved
  (AndroidManifest.xml declares no `android:icon` and the manifest is protected, so the app icon stays
  the platform default until a human adds one). The reference's hero measures 88dp for its mark, a
  99px = 37.7dp box for the name — our `headlineLarge` is 40dp, the nearest step — and three 32dp
  chips; give ours two, the version and the build type, because a third would have to report the
  device's ABI rather than the app's, which is a claim this screen cannot back
  (`design/reference/about.png`). A chip is a `Surface` at `Metrics.infoChipHeight` (32dp),
  full corner radius, filled `surfaceContainerHigh`, its label at `labelLarge` in `onSurfaceVariant`,
  `Spacing.xs` apart. The build type comes from
  `(context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0`, because `buildConfig`
  is off in this module: "Debug" or "Release". **The link row** is a `Row` with `Spacing.xs` between
  children, each child `Modifier.weight(1f)` — with one entry it spans the width, and a second one
  would split it evenly. A link card is a `Surface` on `AppShapes.small` (20dp),
  `heightIn(min = Metrics.infoLinkHeight)` (72dp, measured 194px = 74dp in the reference), filled
  `primaryContainer`, content centred: a 24dp glyph and the label at `labelLarge`, both in
  `onPrimaryContainer`, `Spacing.xs` between them. That tint is the accent region §11 allows on an
  about screen, and it must stay the only one here: the hero, the chips, the paragraph and the
  licence all stay on `surfaceContainer`.
  Only GitHub is shipped: the glyph is `res/drawable/ic_github.xml`, and it is already in the tree —
  the official Invertocat from github.com/logos, one filled path on a 24dp square viewport with
  `fillColor` set to `#FF000000` so `Icon(tint = ...)` recolours it. It is a negative-space mark: the
  path fills the disc and the cat is the hole, so tinting it with `onPrimaryContainer` gives the dark
  disc with a `primaryContainer` cat that the reference's card shows. Draw it with
  `Icon(painter = painterResource(R.drawable.ic_github), contentDescription = null, tint = ...)`. The
  click fires
  `Intent(Intent.ACTION_VIEW, Uri.parse(stringResource(R.string.info_github_url)))` from
  `LocalContext.current`, wrapped in `try/catch (ActivityNotFoundException)` so a device with no
  browser does nothing instead of crashing; the app hands the URL to another app rather than fetching
  it itself, which is why the permission it later gained for the creator's avatar is not used here. **The rest** is `SectionLabel("About")`
  over one card (`Surface`, `AppShapes.small`, `surfaceContainer`, 16dp padding) holding a
  `bodyMedium` paragraph in `onSurfaceVariant` that says what the app is and that everything stays on
  the device, because that is true today: no account, no sync; then the licence
  as one centred `bodyMedium` line in `onSurfaceVariant` with 16dp of padding, the way the reference
  closes its About page. The version comes from the package manager exactly as the profile card's
  footer does it: extract the existing lookup out of ProfileSheetContent.kt into `ui/AppVersion.kt` as
  `internal fun appVersionName(context: Context): String?` and call it from both, keeping the footer's
  behaviour unchanged (a null version still leaves the footer's app name alone) while here a null
  version drops the version chip rather than printing an empty one. Tokens in Spacing.kt:
  `Metrics.infoMark = 88.dp`, `infoChipHeight = 32.dp`, `infoLinkHeight = 72.dp`. Strings:
  `settings_application_about` "Application & about", `settings_info` "Info", `settings_info_detail`
  "Version, licence and what this app is", `info_title` "Info", `info_mark` "LH", `info_build_debug`
  "Debug", `info_build_release` "Release", `info_link_github` "GitHub", `info_github_url`
  "https://github.com/Rob-The-Coder/LiftingHub" (mark it `translatable="false"`), `info_about`
  "About", `info_about_body` "LiftingHub is a personal Olympic weightlifting log. Everything you
  record stays on this device: there is no account and no sync.",
  `info_licence_text` "Free software under the GNU General Public License v3.0.". Tests: the hero
  shows exactly the version passed in and drops the chip when it is null — render the screen with an
  injected version so the assertion does not depend on the test APK's own manifest; and the About
  paragraph and licence text are present. Previews: Info light and dark, and one with a null version.
  Verify on the device: Settings → Info shows this build's version (`0.1.0` today) and "Debug", the
  GitHub card opens the browser at the repository, and back returns to Settings without leaving a
  route behind; force-stop com.liftinghub when done.
- [x] Put the in-settings search field into the Settings hub that job 017 shipped without it. DESIGN §11 → 019-settings-search-field
  asks for it by name ("Display-scale title, in-settings search field, section headers `titleSmall` in
  `primary`") and the reference has it, but the job's intake rescoped it out, so on the device
  `SettingsScreen` runs from the 36sp title straight to "Interface" and the section label lands in the
  slot the field should hold. That is the whole of what looks wrong: the label itself already matches
  the reference, glyph for glyph. Measured on
  `factory/jobs/017-settings-route-theme-mode/shot-device-settings.png` against
  `design/reference/settings.png`, both 1080px at 2.625 density: the label's ink box is
  143 x 28px at x 45px in both and all nine of its glyph heights agree (cap `I` 26, ascender `f` 28,
  x-height 20), the row title agrees (233px wide, cap-to-descender 39), the description agrees
  (`bodyMedium`: cap `T` 27, x-height 20), and so do the 189px = 72dp card and the 42px = 16dp gap
  from the label's ink to the card's top edge. So retune nothing about the type. What the reference
  has there, measured on `settings.png`: the field spans the row cards' 16dp page margins
  (x 42..1037px, 996px = 379dp), is 147px = 56dp tall (y 489..635px), carries a full corner radius
  and sits on `surfaceContainerHigh` — its fill (223,229,215) is one step darker than a row card's
  `surfaceContainer` (235,239,228) on a `surface` page (249,250,242), never the reverse. Inside it a
  24dp `Icons.Filled.Search` takes a 16dp leading inset, then a 16dp gap, then the hint in
  `bodyLarge` on `onSurfaceVariant`, whose ink starts at 183px = 70dp from the screen edge. The first
  section label's box then sits 24dp under the field (field bottom 635px, label box 698px, its ink
  707px, the first card 774px), the same `Spacing.md` the hub already puts between two groups.
  **Build it.** `ui/components/SettingsSearchField.kt`, as
  `SettingsSearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier)`
  — stateless, with the hub owning the query, so a preview can show a typed query with no live field,
  the same hoisting `AppearanceScreen` already does for its mode. A `Surface` on `CircleShape`
  coloured `surfaceContainerHigh`, `height = Metrics.searchFieldHeight` (56dp, a new token beside
  `settingsRowMinHeight`), `padding(horizontal = Metrics.settingsRowHorizontal)` inside it, the glyph
  and the hint in a `Row(verticalAlignment = CenterVertically)` with `Spacer(Modifier.width(Spacing.sm))`
  between them, and the input a single-line `BasicTextField` with `textStyle = bodyLarge`,
  `cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)` and a `decorationBox` that draws the
  hint only while the query is empty. It is the first child of the hub's scrolling `Column`, above
  `SectionLabel("Interface")` and below the existing `padding(top = Spacing.md)`, because the
  reference's field scrolls away with the list — `settings-more.png` has it gone — and it
  needs `Spacer(Modifier.height(Spacing.md))` after it to make the 24dp to the first label.
  **Filtering.** The hub's two groups become a local list of a label plus its rows, so one query
  filters both: a group matches when its own label matches (then all its rows draw), otherwise a row
  matches when the query is blank or its title or its description contains it case-insensitively; a
  group draws only while it has something to show, and when nothing does the page draws
  `settings_search_empty` at the 16dp margin in `bodyLarge` / `onSurfaceVariant` in place of the
  labels and rows. Add `settings_search_hint` "Search settings" and `settings_search_empty`
  "No settings match" to `strings.xml`. No new dependency, duration or curve: the field is static,
  the cursor is the platform's, nothing animates.
  **Tests**, beside `SettingsRouteTest` in the same Robolectric style: the field is one node 56dp
  tall starting at the 16dp margin; typing "info" leaves the Info row and drops the Appearance row
  with its "Interface" label; typing "zzz" shows "No settings match" with neither row; clearing
  brings both groups back. **Previews**: the hub already has its light and dark pair — add two, one
  with a query that filters to a single row and one that matches nothing, so the empty state is
  judged on the real page. **On the device**, with an emulator attached: open Settings and check the
  field's top edge 65px under the header's title box and the label's ink back at 707px in a 1080px
  capture, tap the field, type "info" then "zzz", and read the empty state against
  `settings_search_empty` word for word; force-stop com.liftinghub when done.
- [x] Give the Info screen the reference's hero scale and the creator section it is missing. Job 018 → 020-info-hero-creator-section
  built the screen to this backlog's earlier brief, which was itself short of the reference on three
  counts: `InfoMark` is an 88dp square where the reference's mark is 112dp, the hero card pads
  `Spacing.md` (24dp) where the reference pads 28dp, and the chip row spaces its pills `Spacing.xs`
  (8dp) where the reference uses 16dp. Worse, the screen has no creator section at all: `InfoScreen`
  runs hero, GitHub row, About card, licence, while the reference puts a Creator section between its
  link row and its lower sections. Measured on `design/reference/about.png` at 1080px and
  2.625 density, below the status bar: the hero card spans x 42..1037 (the 16dp page margins) and
  y 520..1219, 700px = 267dp tall, on a 73.5px = 28dp corner; the mark is a 294 x 294px = 112dp
  square at x 393..686, centred on the card and 74px = 28dp below its top edge, filled
  `primaryContainer` (165,227,250) with the glyph in `onPrimaryContainer` (3,85,104) and rounded
  70px = 27dp (its top row measures 154px against the square's 294px, so 2r = 140px), which is
  `AppShapes.large`; the glyph fills 141px = 54dp of that 294px, 48% of the square, which a text
  monogram can only approach at `displayLarge`. The name is `headlineLarge` (ink 64px, 0.75em of
  32sp); the chips are 85px = 32dp tall against a 42px = 16dp gap, and the three of them centre on
  the page's own centre. The "Creator" label is `titleSmall` in `primary` (ink 26px tall, the section
  label this app already has), 12dp above a row that spans y 1626..1845 = 220px = 84dp, holds a
  158 x 158px = 60dp circular avatar inset ~13dp from the card's left edge (12dp of row padding plus
  the circle's antialiasing), then 43px = 16dp of air, then the name (ink 1699..1737, `bodyLarge`)
  above what the person made of it (ink 1745..1772, `bodyMedium`, 8px between the two inks), with
  the chevron's box ending at the row's 16dp right padding. The reference follows its creator with a
  contributors list; there is one author, so add the creator and no second list.
  **Tokens.** `Metrics.infoMarkSize` 88dp -> 112dp; add `Metrics.heroCardPadding` = 28dp,
  `personRowMinHeight` = 84dp, `personAvatarSize` = 60dp and `personRowVertical` = 12dp, each beside
  the existing info and profile metrics and commented like them. 28dp and 12dp are not `Spacing`
  steps and must not become ones: the reference's own `MdSpacing` is 4/8/16/24/32/48, exactly like
  this app's, so these are measured component metrics the way `profileRowHorizontal` already is.
  **Hero.** In `HeroCard` swap `padding(Spacing.md)` for `padding(Metrics.heroCardPadding)`, keep
  `AppShapes.large` and the `primaryContainer` fill, and give `InfoMark`'s monogram `displayLarge` —
  at 36% of the square it is the closest the scale comes to the reference's 48%, where `displaySmall`
  leaves the mark looking like a caption in a big square. In the chip row,
  `Arrangement.spacedBy(Spacing.sm)`. Everything else in the hero stays: the centred axis, the
  `headlineLarge` name, the 16dp gaps and the 32dp pills.
  **The creator row.** Build `ui/components/PersonRow.kt` as
  `PersonRow(name, role, modifier: Modifier = Modifier, avatar: @Composable () -> Unit, onClick: (() -> Unit)? = null)`
  — a sibling of `SettingsRow`, not a generalisation of it: that row's leading slot is pinned to a
  32dp icon box and this one needs 60dp, and widening the shared component to cover both would give
  every settings icon an avatar-sized hole. Same rules otherwise: `Surface` on `AppShapes.small` and
  `surfaceContainer`, a `Row` with `heightIn(min = Metrics.personRowMinHeight)`,
  `padding(horizontal = Metrics.settingsRowHorizontal, vertical = Metrics.personRowVertical)`, the
  avatar in `Modifier.size(Metrics.personAvatarSize)`, `Spacer(Modifier.width(Spacing.sm))`, the two
  lines in a `Column(weight(1f))` — name `bodyLarge` `onSurface`, role `bodyMedium`
  `onSurfaceVariant`, both single-line and ellipsised — then the trailing chevron; only a row with an
  `onClick` is a target, with `Role.Button` and the tap haptic, exactly as `SettingsRow` does it.
  **The section.** In `InfoScreen`, after the link row, `SectionLabel(R.string.info_creator)` +
  `Spacer(Modifier.height(Metrics.settingsHeaderGap))` + the row, whose avatar is the creator's own
  GitHub picture, fetched rather than bundled. The permission is already in `AndroidManifest.xml`
  (this line's first change: `INTERNET` is declared there, so do not touch the manifest), and the
  picture comes from `https://avatars.githubusercontent.com/u/69402496?s=120` — the id-based form of
  the account's avatar, so no username redirect is in play, asked for at 120px because the circle is
  60dp and 120 covers two densities. Load it with the framework alone, no new dependency:
  `BitmapFactory.decodeStream` over `HttpURLConnection(url).inputStream` inside
  `withContext(Dispatchers.IO)`, exposed as `@Composable fun rememberCreatorAvatar(): ImageBitmap?`
  in a new `ui/CreatorAvatar.kt` and held in one in-memory cache for the process, never on disk, so a
  failure returns null instead of throwing and a second visit does not refetch. Hoist the result
  through the screen the way `versionName` is already hoisted —
  `InfoScreen(versionName: String?, creatorAvatar: ImageBitmap?, onBack: () -> Unit)` — so tests and
  previews pin the state and nothing in the test suite ever reaches the network; the route passes
  `rememberCreatorAvatar()` in. Draw it as
  `Image(bitmap, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(Metrics.personAvatarSize).clip(CircleShape))`.
  **Both states, because a fetch can fail.** While the picture is in flight, and whenever it fails —
  offline, no avatar on the account, a 404 — the slot draws the monogram instead: a
  `Metrics.personAvatarSize` `CircleShape` on `surfaceContainerHigh` holding the creator's initial at
  `titleLarge` in `onSurfaceVariant`. The row therefore never shows a hole and the screen is complete
  with no network at all. The picture is decoration beside the name, so neither state carries a
  content description, and the circle stays out of `primaryContainer`: DESIGN §11 admits exactly two
  accent regions on this screen and a tinted circle would be a third. The row opens the creator's
  profile through the existing `openInBrowser` and `AppHaptic.Tap`, at
  `info_creator_url` `https://github.com/Rob-The-Coder` (mark it `translatable="false"`). The About
  card and the centred licence line stay below it, unchanged, and no section follows the creator,
  because the reference's next one is a contributor list and there is one author.
  **Strings.** `info_creator` "Creator", `info_creator_name` "Rob-The-Coder", `info_creator_role`
  "Creator of LiftingHub", `info_creator_url`, and `info_about_body` already lost its "no network
  access" claim when the permission arrived. No new duration or curve: nothing here animates, and
  the row reuses the tap haptic that exists.
  **Tests**, beside `InfoScreenTest` in the same Robolectric style: the hero's mark node measures
  112dp with the card's top edge 28dp above it; the creator section draws its label, the name and the
  role; the avatar renders both ways — a null state draws the monogram, a supplied `ImageBitmap`
  draws the image — so the suite never touches the network; and the row starts an `ACTION_VIEW` at
  the creator URL, read back with Robolectric's next-started-activity shadow instead of launching a
  browser. **Previews**: the Info screen's light, dark and null-version pair already exist and will
  show the new hero — give one of them an avatar and one a null avatar so both states are judged on
  the real page, and add a light and dark preview of `PersonRow` itself, since it is a new component.
  **On the device**, with an emulator attached: open Settings -> Info and check in a 1080px capture
  the card's 520px top edge, the mark's 294px square, the chips 42px apart and the creator row's
  220px with its 158px avatar; tap the row and confirm the browser lands on github.com/Rob-The-Coder,
  back out to Settings, and force-stop com.liftinghub when done.
- [x] Close the seam under the Info screen's hero card to the reference's 16dp. The column beneath → 021-info-hero-seam
  the page title spaces every block `Spacing.md` (24dp), so the GitHub card starts 63px under the
  hero where the reference starts it 42px. Measured after job 020 in a 1080px capture at 2.625: this
  screen's hero card ends at y 1226 and its link card begins at 1290, 63px of page between them;
  `design/reference/about.png` leaves 1220..1261 blank under the same card, 42px = 16dp,
  before its link row at 1262. The reference does not tune that one seam. `AboutScreen.kt` gives its
  content column `Arrangement.spacedBy(16.dp)`, and the extra pad above each label comes from the
  label itself: `CollaboratorsList` sets `padding(top = 8.dp, bottom = 12.dp)` on it. That is why the
  reference's lower seams still read 24dp box-to-box although its blocks sit 16dp apart — this app
  reaches the same 24dp with the column spacing alone, so a job that only drops the column to 16dp
  would pull the Creator and About labels 8dp too tight under the cards above them.
  **The change.** In `InfoScreen`'s scrolling `Column` swap `Arrangement.spacedBy(Spacing.md)` for
  `Arrangement.spacedBy(Spacing.sm)`, and in `CreatorSection` and `AboutSection` put `Spacing.xs`
  above the `SectionLabel` — a `Spacer`, the way the 12dp below it already is — leaving
  `Metrics.settingsHeaderGap` between the label and its card untouched. No new token: 16dp and 8dp
  are `Spacing.sm` and `Spacing.xs`.
  **What moves, px at 2.625.** Hero card to link card 63 -> 42; link card to the Creator label's box
  63 -> 63, the 16dp column plus the 8dp label landing on the 24dp the column already gave it;
  Creator row to the About label 63 -> 63; About card to the licence 105 -> 84, since the column's
  16dp plus the licence's own `Spacing.sm` is 32dp and the reference's column plus its `padding(16.dp)`
  gives the same 32dp. The reference's capture stops above the licence, so judge that one against its
  source rather than the picture. If the label's ink moves by more than a few px anywhere, the spacer
  went on the wrong side of the label: it belongs above it, never between it and its card.
  **Not this brief.** The link card's own height: 232px = 88dp here, measured 222px there against a
  pinned `height(86.dp)`. That is a second seam; leave it alone and do not change `infoLinkMinHeight`
  on the way past.
  **Tests**, beside the 37dp test in `InfoScreenTest`: the hero card's bottom edge — the
  `topmostColourBounds(scheme.surfaceContainer)` rect already carries it — to the GitHub card's top,
  `onNode(hasText(label(R.string.info_github)) and hasClickAction()).fetchSemanticsNode()`, is 16dp
  within 0.75dp; and the "Creator" label's box top minus the link card's bottom stays 24dp, so the
  8dp above a label cannot be shaved back off later without a failure. **Previews**: the screen's
  existing light and dark pair shows the new rhythm and no state is added, so no new preview. **On the
  device**, with an emulator attached: open Info through Profile, Settings, Info and check the hero
  card's bottom edge at 1226 with the link card's top at 1268 in a 1080px capture, 42px, and the
  Creator label's ink still about 71px under the link row; force-stop com.liftinghub when done.
  **DESIGN §11** gains the 16dp block spacing and the label's own 8dp — the paragraph fixes only the
  12dp between a label and its card today. No new dependency, string, duration or curve, and nothing
  outside this screen's column, so nothing here should need escalation.
- [x] Close the last reference differences on the Info hero and the Appearance screen, in one pass. → 022-info-hero-appearance-parity
  Every constant below is read from the reference's own composables, not inferred from a capture; the
  pixel measurements only confirm what those constants render to at 2.625, and name which of our
  numbers is wrong today. The five items share three files, so they are one change: finish all of
  them, and defer none of them into a follow-up.
  **The reference's own numbers.** `AppHeaderCard`, in `AboutScreen.kt`: the card pads
  `horizontal = 24.dp, vertical = 28.dp`; the mark is a `Modifier.size(112.dp)` `Surface` on
  `RoundedCornerShape(28.dp)` filled `primaryContainer`; then `Spacer(Modifier.height(16.dp))`; the
  name at `headlineLarge` in `FontWeight.Bold`; then `Spacer(Modifier.height(12.dp))`; then the
  badges in a `FlowRow` with `Arrangement.spacedBy(4.dp)`. `PlayerMenuPrimaryActions`, in
  `PlayerMenuComponents.kt`: each card `.weight(1f).height(86.dp)` on a 28dp corner with
  `spacedBy(2.dp)` between them. `ThemeModePreview`, in `SettingsFeatureControls.kt`: a `Row` of
  `width(72.dp)` and `height(32.dp)` clipped to `RoundedCornerShape(8.dp)`. `CollaboratorsList`, in
  `AboutScreen.kt`: a section label carrying `padding(top = 8.dp, bottom = 12.dp)`.
  **Info, the hero's two wide gaps.** `HeroCard` puts `Spacing.sm` (16dp) under the app's name and
  between the chips, where the reference has 12dp and 4dp: 42px against 31.5px, and 42px against
  10.5px. The other seven bands already match — 74px = 28dp of padding above the mark, the 294px =
  112dp mark, 42px between mark and name, the 99px name box, 74px below the chips — and the card
  measures 709px against the reference's 700px (`about.png`, 520..1219), which the 10.5px
  under the name accounts for on its own. Add `Metrics.heroChipGap` = 4dp beside the other Info
  metrics; 4dp sits below `Spacing.xs` (8dp) and must not become a step. Leave the chips' 32dp height
  and their `surfaceContainerHigh` fill alone: the reference tints its build badge
  `secondaryContainer`, and DESIGN §11 admits no third accent region on that page.
  **Info, the link card.** The reference pins `height(86.dp)`, 225.75px; ours is `heightIn(min =
  Metrics.infoLinkMinHeight)`, which the glyph, the label and the padding grow to 232px = 88dp.
  Replace the minimum with `Metrics.infoLinkHeight` = 86dp, centre its contents, and keep the 2dp
  seam to a neighbour. 86dp is not a `Spacing` step either.
  **Appearance, the gap under the page title.** The screen's scrolling `Column` takes
  `.padding(top = Spacing.md)` (24dp) under `DetailHeader`, and a header that ends flush at the
  title's box leaves 24px of descender slack below the ink, so 63px of padding reads as 72px. The
  reference paints the same title in a large app bar that keeps room under it and then pads its
  content 16dp more, as it does on About, and lands 96px. Measured in 1080px captures at 2.625: there
  the title's ink runs 332..419 and the "Theme" label's 516..544, leaving 420..515 blank, 96px; here
  188..275 and 348..376, leaving 276..347 blank, 72px. The rest of that screen already matches and
  must not move: the Theme mode row is 189px = 72dp in both, its title ink starts at x 85 in both,
  its value and chevron end at x 912 and 981 against 910 and 979, and the label sits 40px above the
  row in both. Info solved the same offset with `Metrics.heroCardTop` = 37dp; this screen needs about
  33dp (86px) rather than 37dp, because what follows the gap is a section label whose ink starts some
  9px inside its box, where the Info hero card's top edge is its own box. Land the ink at 96px rather
  than a round padding, and say in the token's comment which measurement it reproduces.
  **Appearance, the theme menu.** `ThemeModeMenuItem` paints its swatch
  `.size(Metrics.menuSwatchWidth, Metrics.menuSwatchHeight).background(colour, AppShapes.extraSmall)`
  — 72 x 32dp on a 16dp corner, which on a 32dp-tall box is a pill — and sets its label `bodyLarge`
  (16sp) inside a `CircleShape` row. Measured in 1080px captures: the swatch is 187 x 84px here and
  189 x 84px there, but its first painted row spans 105px here against 147px there. The label's ink
  is 41px tall and 95px wide here — "Light" — against 36px and 79px there, a `bodyLarge` against the
  reference's 14sp, and it is what widens the menu to 484px against 469px. The selected capsule is
  126px = 48dp tall, inset 8dp, against 117px = 44.6dp inset 4.2dp there. The item pitch already
  matches, 148px against 149px. So: the swatch corner at 8dp, the label a 14sp style (`labelLarge`)
  instead of `bodyLarge`, and the selected row 44dp with its capsule inset 4dp. The menu narrows
  towards the reference's width once the label shrinks; do not force a width onto it.
  **The one standing rule this changes.** DESIGN §3's floor is 16dp and says no 8dp corner exists in
  this app. The swatch earns a named exception because its box is only 32dp tall, where the floor
  turns a rectangle into a pill: add `AppCorners.swatch` = 8dp with that reason in the comment and
  use it only here, so the floor still governs every surface.
  **Tests.** In `InfoScreenTest`, beside the 37dp and 16dp ones already there: the hero card is 267dp
  tall; the name's box bottom to the chip row's top is 12dp; the gap between the two pills is 4dp,
  found by scanning the chip row's centre line for runs of `surfaceContainerHigh`; and the GitHub
  card's semantics bounds are 86dp tall. In the Appearance screen's suite: the "Theme" label's box top
  minus the header title's box bottom is 33dp within 0.75dp, with the row's own 72dp height pinned so
  the gap cannot be paid for out of the row; the swatch's first painted row spans 145px of its 187,
  an 8dp corner one row in; the menu label's box is 14sp; the selected capsule is 44dp tall.
  **Previews.** The Info screen's light and dark pair, the Appearance screen's pair, and
  `ThemeModeMenuLightPreview` with `ThemeModeMenuDarkPreview` already pin every surface this touches,
  and no state is added, so no new preview is needed.
  **On the device**, with an emulator attached. Through Profile, Settings, Info read the hero card at
  700px, the chips 85px tall and about 10px apart, and the link card at 225px in a 1080px capture.
  Through Profile, Settings, Appearance read the "Theme" label's ink 96px under the title's ink, then
  tap the Theme mode row and compare the swatches and the labels against
  `design/reference/appearance-menu.png`. Force-stop com.liftinghub when you finish.
  **DESIGN.** §11 gains the 12dp under the name, the 4dp between chips and the 86dp link card,
  replacing the "16dp under it" and "16dp apart" it states today, and gains the Appearance screen's
  number beside the Info screen's 37dp; §3 gains the named swatch exception. No new dependency,
  string, duration or curve.
  **Not this pass.** The reference offers a fourth mode, `ThemeMode.PURE_BLACK` with a `Color.Black`
  swatch, and calls its follow-the-system mode "Auto"; this app has three modes by DESIGN and its own
  word for the third. Adding a mode or renaming a string is a product decision and neither belongs
  here. If the approver would rather not touch DESIGN §3 at all, drop the swatch exception on its own
  and ship the other four items: nothing else depends on it.
- [x] Make the detail header collapse as its page scrolls, the second thing job 017's intake rescoped → 023-detail-header-collapse
  out. `DetailHeader` is today a fixed block — `Metrics.topBarHeight` (64dp) holding the back target
  plus `displaySmall`'s own 44dp title box, 108dp in all — so DESIGN §11's "The title is
  display-scale at rest and collapses into the bar as the list scrolls: 36sp/44 in a 108dp header,
  22sp/28 in the 64dp row the bar becomes" is unimplemented, and the one header carries the
  Appearance and Info routes too, so all three are affected. Nobody has seen it yet because a two-row
  hub does not scroll; it stays invisible until the hub grows, so the test below is what holds it.
  **Geometry**, from `design/reference/settings-more.png` (fully collapsed, scrolled to the
  bottom) against `settings.png` (at rest), 1080px, 2.625 density: at rest the header is
  108dp; collapsed it is `Metrics.topBarHeight` = 64dp with the back target still at the 16dp margin
  and the title beside it, its ink's left edge at 150px = 56dp — 16 + 40 with no gap — its box 74px =
  28dp and its ink 54px tall, which is `titleLarge`'s 22sp and not a smaller invention. Vertically it
  centres in the 64dp row, so its 28dp box starts at (64 - 28) / 2 = 18dp. The bar's fill at full
  collapse measures (235,239,228), exactly the row cards' `surfaceContainer` and not one step lighter;
  DESIGN §11 said `surfaceContainerHigh` until this line was written and now says `surfaceContainer`,
  so implement that and expect no DESIGN edit of your own. At rest the fill is `surface`.
  **The mechanism, and the trap.** Drive one float from the page's own `ScrollState`:
  `fraction = (scrollState.value / collapseDistancePx).coerceIn(0f, 1f)` with
  `collapseDistancePx = with(LocalDensity.current) { (Metrics.detailHeaderExpandedHeight - Metrics.topBarHeight).toPx() }`,
  44dp, and lerp the height (108dp -> 64dp), the title style
  (`androidx.compose.ui.text.lerp` from `displaySmall` to `titleLarge`), its start inset
  (16dp -> 56dp), its top (64dp -> 18dp) and the `Surface` colour (`surface` -> `surfaceContainer`)
  from that one float — no animation spec, no second curve, no accumulating state, so the header
  tracks the finger exactly. The trap is the layout: do not keep the header and the scrolling column
  as siblings in a `Column` and shrink the header, because the viewport's top then rises by the same
  amount the content is scrolled and the rows move at twice the finger's speed. Overlay instead — a
  `Box`, the scrolling column filling it with `Metrics.detailHeaderExpandedHeight` as its own content
  top padding, the header drawn over that edge — so for the first 44dp each row stays glued to the
  bar's bottom edge and past it slides under the bar, which is the reference's behaviour and needs no
  nested-scroll plumbing. Keep the status-bar inset on the header
  (`windowInsetsPadding(WindowInsets.statusBars)`) and leave the search field scrolling with the list.
  Tokens: `Metrics.detailHeaderExpandedHeight` = 108dp, `detailTitleCollapsedStart` = 56dp,
  `detailTitleCollapsedTop` = 18dp; the 16dp and the 64dp already exist as
  `Spacing.screenHorizontal` and `Metrics.topBarHeight`, and the style endpoints are two entries of
  the scale, so no new duration, curve or dependency.
  **Tests**, in the same Robolectric style at `w412dp-h600dp`, where the hub's content outgrows the
  viewport: at rest the header measures 108dp and the title's `boundsInRoot.left` is 16dp; after a
  scroll past 44dp the header measures 64dp with the title's left at 56dp and its top at 18dp. Read
  the bounds from the header's own node and from `onNodeWithText("Settings")` rather than from pixels,
  so the assertions survive a density change. **Previews**: `DetailHeader` takes its `ScrollState` as
  a parameter, so both ends render from `ScrollState(0)` and `ScrollState(120)` — add that light and
  dark pair beside the component, because no screen can show the collapsed state until it scrolls.
  **On the device**: a two-row hub still will not scroll, so the previews and the short-viewport test
  are the evidence; once the hub grows, scroll it and check the bar settles at 64dp with the title at
  56dp, against `settings-more.png`.
- [x] Add the Updates screen behind a new row in the settings hub's Application group: an "App update" → 024-updates-screen
  row that asks GitHub whether a newer release exists and opens its notes, a General group holding
  the automatic check and the dev-build channel, and the list of published releases at the bottom.
  **Where it lives.** The reference puts its `Updates` row first in the "Application & about" group
  and pushes a page from it. Ours goes in `SettingsScreen`'s Application group, above the Info row,
  with `Icons.Outlined.Refresh` and the description "Release notes and update checks". The reference
  goes one step further and appends the live state to that description — "… · Metrolist is up to
  date" — which this app can do too, because the check state already has to live in the shell for the
  screen's own row. `Route` gains `Updates`, the saver restoring by name so it needs nothing, and
  `LiftingShell` gains the branch that pushes it. **Files**: the screen in
  `ui/screens/UpdatesScreen.kt`, the feed and its parsing in `ui/update/UpdateFeed.kt`, the switch row
  beside `SettingsRow` in `ui/components/SettingsSwitchRow.kt`, copy in `strings.xml`.
  **The captures are 14.1.0, and the older ones are not.** The izzy build shipped with
  `BuildConfig.UPDATER_ENABLED` false, which is why `settings-more.png` shows an "Application & about"
  group of three rows with no Updates in it: that group is right, the build was the wrong one. A
  14.1.0 build turns the flag on, and the row, the screen, the release list and the notes sheet were
  captured from it on the shared emulator: `settings-app-about.png`, `updates.png`, `updates-more.png`
  and `updates-notes.png` in `design/reference/`. Every number below is a pixel from those 1080px
  captures at 2.625, and the source in `.scratch/metrolist-repo/` agrees with every one of them. Read
  the images before writing the screen; where this text and an image disagree, the image wins.
  **The screen's shape, measured.** The title is "Updates" in the large header, its box 310..426 —
  116px, 44dp, which is `displaySmall`'s line box — then the status card at 499..733: 996px wide on
  the 16dp margins, 234px = 89dp tall because its description wraps to two lines. The card's top
  sits 73px = 28dp below the title's box, and that number is this screen's own. It is **not** the
  Info screen's 37dp: in the same 14.1.0 build that hero card starts at 520px, 94px = 36dp under its
  title, so the two sub-pages differ by 8dp, visible when the two are put beside each other — which
  is what DESIGN §11's per-screen gap rule looks like in practice. Take it as
  `Metrics.updatesCardTop` = 28dp and pad
  `Metrics.updatesCardTop + detailHeaderPageInset(scrollState)`, the way `InfoScreen` and
  `AppearanceScreen` pad theirs.
  **The rhythm around it.** The status card's bottom at 733 to the "General" label's ink at 775 is
  42px = 16dp; the label to the first row's card at 850 is 32px = 12dp, which is
  `Metrics.settingsHeaderGap`; rows are 11px = 4dp apart, which is `Arrangement.spacedBy(Spacing.xxs)`.
  Row heights in the capture are 168px = 64dp for a title alone, 181px = 69dp for a title and one
  line of description, 234px = 89dp for two. Ours stay taller, because `Metrics.settingsRowMinHeight`
  is 72dp and every settings row in this app is that height: do not shrink the primitive here, and do
  not add a second row component, because the difference belongs to the app rather than this screen.
  **The status row.** A `SettingsRow` with a leading glyph, no trailing chevron, and it is the
  screen's one action: a tap runs a check now, and the row is not clickable while one runs. Title
  "App update"; the description joins two parts with the reference's separator — ` · `, U+00B7 with a
  space either side — so `strings.xml` gains one format string, `%1$s · %2$s`, and the parts are the
  overview "Release notes and update checks" and the state, in this app's own words: "Up to date,
  version %1$s", "Checking…", "Version %1$s is available", "Couldn't reach GitHub". The glyph is a
  circled check when settled, which is what the reference draws and what `Icons.Filled.CheckCircle`
  already is: `CheckCircle` up to date, `Refresh` while checking, `Warning` on failure, `AddCircle`
  when a release waits. Tint `onSurfaceVariant` for the neutral states, `primary` only when a release
  waits, `error` on failure. The reference tints its pending state `tertiary`, a role DESIGN §2.2 does
  not have; if the approver reads `primary` as the accent control alone, leave every glyph
  `onSurfaceVariant` and let the sentence carry the state. `NewReleases`, the reference's pending
  glyph, is in `material-icons-extended`, which is not a dependency: stay inside the core set.
  **General.** Two switch rows and nothing else. `SettingsSwitchRow` is new beside `SettingsRow`: the
  same `surfaceContainer` card on `MaterialTheme.shapes.small` and `Metrics.settingsRowMinHeight`,
  `bodyLarge` title and `bodyMedium` description, but the card is `toggleable(role = Role.Switch)`
  with a stock `Switch(checked, onCheckedChange = null)` in the trailing slot, thumb content Check and
  Close at `SwitchDefaults.IconSize` — DESIGN §10.1's recipe, and exactly what the capture shows: the
  on switch carries a tick in its thumb, the off ones a cross. It reports the tap haptic the way
  `SettingsRow` does. Copy, ours and not the reference's: "Automatic checks" with "Runs when this
  screen opens, at most once an hour." and "Dev builds" with "Follows pre-releases as well as stable
  releases". The reference's install-method chooser, disabled auto-install, update-notifications and
  Android-notification-settings rows are deliberately absent: they need REQUEST_INSTALL_PACKAGES, a
  notification channel and POST_NOTIFICATIONS, all manifest changes, and none of them can be
  exercised while no release exists.
  **The check.** `GET https://api.github.com/repos/Rob-The-Coder/LiftingHub/releases?per_page=50` over
  `HttpURLConnection`, parsed with the framework's `org.json` — the way `ui/CreatorAvatar.kt` already
  fetches the creator's picture, so no dependency and no new permission, INTERNET being declared. A
  `User-Agent` header is mandatory or GitHub answers 403. Set connect and read timeouts, read
  `responseCode` before the body, and map a non-200, a parse failure and an `IOException` to the
  failure state rather than throwing. Dev builds off keeps `prerelease == false`; on keeps every
  non-draft release. Drafts never appear either way.
  **No background work.** No WorkManager, no service, no boot receiver, no notification. The check
  runs when the screen opens with the switch on, and only if the last check is more than an hour old,
  the timestamp and the loaded releases held in memory beside the screen's state. That is a
  deliberate ceiling: the reference's hourly sweep, its auto-install and its notifications all want
  machinery this app has no dependency for, and the switch's description promises exactly what
  happens, so the app never claims a check it does not run.
  **Is it newer?** Compare numerically, never as strings: strip one leading `v` from `tag_name`, split
  on `.`, compare part by part as integers, and treat a tag that does not parse as not newer — a
  malformed upstream tag must never offer an update, and `0.10.0` must beat `0.9.0`. The current
  version comes from `appVersionName(context)`, the same call the Info hero reads, so there is one
  answer to what the app is running. A version carrying a `+` suffix marks a dev build, and that alone
  turns the dev-builds switch on by default.
  **The release list.** The label is "Changelogs" in the reference and "Released versions" here, then
  one `SettingsRow` per release, newest first — the API orders them, so do not sort. **No leading
  glyph**: the capture settles it, the version's ink starting at x 84 = 32dp, the 16dp margin plus the
  card's own 16dp, with no icon box between them. Title is the version without its leading `v`; the
  description joins two parts with the same ` · `: "Published %1$s" and
  `DateUtils.getRelativeTimeSpanString`, the framework's localized answer where the reference uses
  `RelativeDateTimeFormatter`. The reference also repeats its overview in front of every release row;
  ours does not, and that repetition is the one place this screen should read better than the source.
  Row pitch in the capture is 245px = 93dp. The whole row opens the notes. With no releases — the case
  today — the group keeps its label and shows one quiet line instead of vanishing as the reference's
  `if (releases.isNotEmpty())` does: the screen should show the shape it will have. Copy "No releases
  yet.", `Spacing.md` under the label, `bodyMedium` in `onSurfaceVariant`, which is §10's
  empty-state rule.
  **The sheet.** `AppSheet` — 32dp top corners, 24dp padding, drag handle, dismissed by drag, scrim or
  back, no close button — holding the version title and the body. The reference lays its sheet out at
  20dp sides and titles it `headlineMedium`, 69dp over the two lines its own app name forces where
  ours fits one; it sets an `h2` block at `headlineSmall`, an `h3` at `titleLarge`, and draws every
  bullet as a "• " marker beside its text. Its sheet is `surfaceContainerHigh` and ours is
  `surfaceContainerLow` by DESIGN §10.5: the design authority wins, and that is the one visible
  difference to leave alone. Markdown rendering comes from `com.mikepenz.markdown` in the reference,
  which is a dependency, so it is out — but a bounded block pass is not a parser and earns its thirty
  lines: split the body on blank lines, render a block starting `#` as `titleLarge`, a block whose
  lines all start `- ` as bullet rows with a "• " marker, everything else as `bodyMedium` paragraphs,
  and strip `**`, backticks and link syntax down to their text. No inline styling, no nested lists,
  no images, no tables; anything else renders as its literal text. If that pass starts growing, cut
  it back to plain paragraphs.
  **Tests**, Robolectric beside the existing suites, at `w412dp-h915dp`. In `UpdatesScreenTest`: each
  of the four states renders its sentence with the version in it, joined by the separator
  `strings.xml` defines; the status row runs the check exactly once per tap and not while one runs;
  each switch reports the opposite of what it was tapped with; the status card's top sits 28dp under
  the title's box bottom within 0.75dp, read from `boundsInRoot` at rest where the page inset is zero;
  a release renders one row with no leading icon and the version as its title, two render in the order
  handed in, and none renders the empty line; a release row opens the sheet with that version in its
  title; a body of a heading, two bullets and a paragraph renders those three blocks, and a body of
  nonsense renders as text without throwing. In `SettingsSearchTest`, "update" and "release notes"
  both find the new row. In `UpdateFeedTest`, as plain JVM tests: a two-release payload parses version,
  body, date and the pre-release flag; `[]` parses empty; a broken payload and a 403 both land in the
  failure state; `0.10.0` beats `0.9.0`, `v1.2.3` equals `1.2.3`, `nightly` is not newer, and `0.2.0`
  beats `0.1.0+abc1234`.
  **Previews**: up to date, checking, failed and update-available, plus the empty release list, light
  and dark, and the sheet with a heading, two bullets and a paragraph. The screen takes its state and
  its callbacks as parameters, so every one of those renders with no network at all.
  **On the device**, with an emulator attached: build, install, open Settings and find "Updates" in the
  Application group above Info, then check the status card starts 28dp under the title and the group
  labels sit 12dp above their first row. Open the screen: the emulator either reaches GitHub and reads
  "Up to date, version 0.1.0" or has no route and reads "Couldn't reach GitHub" — both are a pass, and
  which one it was belongs in the report. Flip both switches, leave the screen, come back, and confirm
  they held; then kill the process, relaunch, and confirm they survived that too. With no release to
  open, the sheet is preview-only this round. Force-stop com.liftinghub when done.
  **DESIGN.** §11 gains an "Updates" paragraph beside the About one: the status row first with its
  four sentences and its glyph tints, the General group's two switches, the release list and its empty
  line, the sheet's block rendering, this screen's own 28dp under the header, and the ` · ` convention
  now that two of this app's descriptions join parts. §2.2 gains no role — the tints are `primary`,
  `onSurfaceVariant` and `error`, and no surface changes colour.
  **What it writes.** `data/Preferences.kt` grows two keys in its existing single store,
  `update_auto_check` and `update_dev_builds`, read the way `theme_mode` is read, a missing or unknown
  value meaning false, so the class comment promising the theme mode is the only thing this app writes
  to disk stops being true and is rewritten in the same commit. `MainActivity` already builds
  `Preferences`; carry the two values and their setters down `LiftingShell` and `SettingsScreen` the
  way `themeMode` already travels, or hand the object down if four more parameters read worse — the
  shape is the job's choice, the persistence is not. `PreferencesTest` gains the pair: a missing key
  reads false, a set value survives a second instance over the same store, and an unknown stored
  string never throws.
  **Not this pass.** Installing the download: `REQUEST_INSTALL_PACKAGES`, a FileProvider, the
  obtaining-a-URL dance and the APK hand-off to the package installer, all of which need a real
  release to test and a manifest change to ship. Also out: notifications and auto-install, the
  install-method chooser, the row that shares the installed APK, the reference's separate
  release-details page, and the notes sheet it opens by itself on the first launch after the version
  changed — that is how `updates-notes.png` was captured. The mechanism is small and worth copying if
  it is ever asked for: the app stores `lastRunAppVersion`, and on start compares it with its own
  version name, looks up the release for the version now installed and shows its notes, clearing the
  stored pending release when they are dismissed (`MetrolistApp.kt` around the launch effect,
  `AppUpdateManager.pendingReleaseForInstalledVersion`). It needs that one preference written to
  disk, so it waits for whoever asks for it. No new dependency, no manifest change, no new permission,
  and no string, asset or code copied from the reference.
- [x] Give the settings rows the reference's group shape and its 4dp rhythm, and give the App update → 025-settings-row-group-shape
  row the reference's update glyph. Job 024 gave the hub's Application group its second row, and the
  hub has never spaced its rows nor shaped them as a group, so the two cards draw as one fused slab.
  **The defect, measured.** In a 1080px capture of the shipped build at 2.625, a scan down the cards'
  flat middle (x 880, clear of the corner arcs) reads one continuous run, 1101..1478: 378px, exactly
  two 189px = 72dp cards with no page between them. The seam is 0px. The few px the eye catches at the
  sides are the two 20dp corners curving away from each other. The second half shows up as a corner
  probe: our cards are 20dp on all four corners, where the reference segments them.
  **The reference's own rule.** `ShapeUtils.kt:36`, `segmentedGroupShape(isFirst, isLast, pressed,
  outer = 20.dp, inner = 5.dp)` — the top corners are 20dp only on a group's first row, the bottom only
  on its last. Its hub rows call it at `SharedSettingsScreen.kt:1037`, its sub-screen groups at
  `Material3SettingsGroup.kt:135`, whose column is `Arrangement.spacedBy(4.dp)` at line 103. The same
  rule therefore covers the hub and the Updates screen job 024 shipped, and the gap is the same 4dp.
  **The shape rule.** Four dp between a group's rows. Its first row is 20dp on the top corners and 5dp
  on the bottom, a middle row 5dp all round, the last 5dp on top and 20dp underneath, and a one-row
  group 20dp everywhere. Pixels from `settings-app-about.png`, its 4-row Application group, left inset
  2px inside each card's top and bottom edge: Updates 31 / 6, Android Auto 6 / 6, Open supported links
  6 / 6, About Metrolist 7 / 24 — 20dp arcs against 5dp seams.
  **DESIGN changes first, and the human approved it on 2026-12-12.** §3 gains `AppCorners.rowSeam =
  5.dp`, named in the table the way `AppCorners.swatch` is, and the "no 4, 6, 8 or 12dp corner" comment
  above `AppShapes` in `Shape.kt` is reworded to point at the table instead of listing radii. §3's
  "Shape morphs, in exactly two places" becomes three, the settings row's seam joining the primary
  action control and the sheet. §11's "rows as individual 20dp cards ... 4dp apart inside a group"
  becomes the rule above, plus the press. The standing rule here is that where the reference and
  DESIGN disagree the human decides, and DESIGN is then edited to say so — so none of this is the
  approver's to refuse. DESIGN is a protected path: record in `build.md` that these three amendments
  are the human's decision of 2026-12-12, so an escalation finds the answer already given.
  **The change.**
  1. `AppCorners.rowSeam = 5.dp` in `ui/theme/Shape.kt`.
  2. A pure `settingsRowShape(first: Boolean, last: Boolean, pressed: Boolean = false):
     RoundedCornerShape` beside it: top corners `AppCorners.small` when `first || pressed` else
     `rowSeam`, bottom corners the same on `last || pressed`.
  3. `SettingsRow` and `SettingsSwitchRow` take **required** `first`/`last` — no defaults, so no call
     site can forget which slot of its group it paints. The 024 bug was a rhythm forgotten at a call
     site; do not reintroduce it as a default.
  4. Wrap the hub's `group.rows.forEach { ... }` in `Column(verticalArrangement =
     Arrangement.spacedBy(Spacing.xxs))`, the arrangement `UpdatesScreen` already uses at two places.
  5. Pass the position everywhere: the hub's rows by `index == 0` / `index == lastIndex`, the Updates
     screen's two switches first and last, its release rows by index, and the two one-row cases —
     `AppearanceScreen`'s row and the Updates status row — as `first = true, last = true`.
  **The press.** A held row takes `AppCorners.small` on both corners and returns to its slot's radius
  on release, so a pressed row is a rounded card wherever it sits. The reference animates the two
  corners with `animateDpAsState` on `MaterialTheme.motionScheme.fastSpatialSpec()`; here that is
  `AppMotion.fastSpatialSpec<Dp>()`, taken from the scheme rather than from a new spring. While held
  the container also lifts from `surfaceContainer` to `surfaceContainerHighest` — DESIGN §2.2's
  contrast table already names that role, and every scheme `appColorScheme` can return carries it. Ship
  the pair: the morph alone reads as the card tearing, where the lift plus the radius is what the
  reference ships. Keep the ripple the rows already have, over the same interaction source. If the
  approver would rather not have the colour lift, dropping that half alone leaves a legible press and
  is the one clause here that may go.
  **The glyph.** `material-icons-core` 1.7.8 carries no `Update`, `SystemUpdate`, `Sync`, `Download` or
  `Autorenew`; listing the artifact leaves `Refresh`, which is what ships today — an open C, where the
  reference draws a closed clock face inside a circular arrow whose head sits at the top right. Add
  `res/drawable/ic_update_outlined.xml`, a 24dp viewport drawn for this app: a clock rim with two
  hands, wrapped by an open circular arrow. Copy no path data and no file from the reference — the repo
  already carries five hand-drawn vectors, `ic_appearance_outlined` among them, and this is the sixth.
  Leave the row's leading slot alone: the 32dp box, 24dp glyph, 16dp inset and `onSurfaceVariant` tint
  already match the reference to the pixel, both glyph centres landing on x 126. Target ink is about
  47px = 18dp at 2.625, where `Refresh` inks 43px.
  **Tests.** A new `ui/theme/AppShapesTest.kt` beside `ThemeModeTest`: `settingsRowShape` returns
  20/20/5/5 for (true,false), 5/5/5/5 for (false,false), 5/5/20/20 for (false,true), 20dp on all four
  for (true,true), and 20dp on all four for any of the four slots with `pressed = true` — read off the
  returned shape's corner sizes rather than compared as objects. In `SettingsSearchTest`: the
  Application group's two cards are 4dp apart within 0.75dp, taken from the clickable nodes the
  existing `update finds the App update row` test already targets — that assertion fails today by
  exactly 4dp.
  **Previews.** The hub's existing light and dark pair already shows a first and a last row; add one
  preview beside `SettingsRow` with three cards 4dp apart in the three positions, because a middle row
  is unreachable in this app today.
  **On the device**, with an emulator attached: Profile -> Settings, capture at 1080px and redo both
  probes — the run must break for 11px = 4dp between App update and Info the way `settings-more.png`
  breaks 986..996, and the corner insets must read about 31px then 6px on the first card, 6px then 31px
  on the last, against 31 / 31 and 31 / 31 today. For the press, hold the row with `adb shell input
  motionevent DOWN 540 1195`, capture while it is down, then `input motionevent UP 540 1195`: the held
  card must read 31px at all four corners and its fill one step lighter than its neighbour's, and the
  card must settle back to its slot's corners once released. Force-stop com.liftinghub when done.
  **Not this brief**: the hub's other gaps (the search field's 24dp above the
  first label, `Metrics.settingsHeaderGap` between a label and its card), any copy change on either
  row, and anything on the Updates screen beyond its groups' shape. No new dependency, no manifest
  change, no string, and no asset taken from the reference.
- [x] Give the Updates screen's "App update" status row the reference's state glyphs, and make tapping → 026-app-update-details-page
  it open an "App update" details page instead of re-running the check. Two faults on one row.
  **The glyph.** Ours (`UpdatesScreen.kt`, `StatusRow`) draws `Icons.Filled.CheckCircle` in
  `onSurfaceVariant` when up to date, `Refresh` for idle and checking, `AddCircle` in `primary` for a
  pending release and `Warning` in `error` on failure. The reference's own status item — its
  `UpdatesScreen.kt:405-437`, `statusItem(state, onOpenDetails)` at line 219 — draws a filled
  **Verified** badge in `primary` when nothing is pending, a filled **NewReleases** badge in
  `tertiary` when a release waits, a filled **Error** circle in `error` on failure, and keeps Verified
  in `onSurfaceVariant` while the check runs. So the difference is both the glyph and the tint: its
  up-to-date row is the page's one accent, ours is grey. Every reference source path in this brief is
  relative to the main checkout's `.scratch/metrolist-repo/`, which no worktree contains — read it by
  absolute path.
  **The tap.** Ours passes `onCheckNow`, so the row is a second way to press the check. The reference
  navigates to `UpdateDetailsScreen` (`UpdatesScreen.kt:455+`), reached only from that row.
  **The page it opens, as the reference builds it.** Title "App update" at display scale, then a
  state headline in `headlineLarge` — "Metrolist is up to date" / "Update available" / "Checking" /
  "No updates" — then `UpdateInfo` (`shared/…/ui/update/UpdateInfo.kt:26-63`): a version tile on
  `primaryContainer`/`onPrimaryContainer` with 24dp top corners and 4dp bottom, then a row of further
  `secondaryContainer`/`onSecondaryContainer` tiles with 4dp top and 24dp bottom, 2dp seams and 2dp
  between the two rows, the columns 16dp apart in a 16dp-padded scrolling column. When a release is
  pending the page adds a `headlineLarge` "Changelog" and the notes body under the tiles. A bottom bar
  pins one full-width 56dp button: Check, Download, Install, Cancel or Retry depending on the state,
  and a pull-to-refresh runs a check.
  **What this app can show.** There is no downloader, no APK size in the payload and no install path —
  shipping those needs `REQUEST_INSTALL_PACKAGES`, a FileProvider, a download service and a real
  release to test, all excluded again here. So the page is the same skeleton with the actions this app
  actually has:
  - up to date: headline "You're up to date", version tile on `primaryContainer`, a
    `secondaryContainer` tile "Last successful check" / the time, button "Check for updates".
  - pending: headline "Version X is available", version tile for X, a `secondaryContainer` tile
    "Published" / the release's date, the notes body under a "What's new" label rendered by the
    existing `notesBlocks`, and the button becomes "Open release on GitHub" — an `ACTION_VIEW` at the
    release's HTML URL, the way the Info screen already opens its GitHub card. Add `htmlUrl` to
    `Release` and parse it; the payload already carries it.
  - failed: headline "Couldn't reach GitHub" in `error`, no tiles, button "Try again".
  - checking: headline "Checking…", the button disabled, the tiles from the last settled state.
  **The timestamp the second tile needs.** Add `update_last_check` to `Preferences` (epoch millis,
  `0` when never) and write it when a check settles **successfully** — the label says successful. The
  hour throttle keeps its own in-memory stamp written when the check starts (`LiftingShell.kt:212-219`)
  and must stay separate: it counts failed checks too, and it must not need the disk to hold.
  Format the tile's value with `DateFormat.getTimeInstance(DateFormat.SHORT)` in the device locale and
  draw no tile at all while the stamp is 0.
  **The route.** `Route.UpdateDetails` in `Route.kt` (the saver restores by name, so nothing else
  changes), a branch in `LiftingShell` beside `Route.Updates`, and `UpdatesScreen`'s status row takes
  `onOpenDetails` instead of `onCheckNow` — the screen stops owning the check, which is the point.
  **The glyphs.** `material-icons-core` carries none of the three, so three more drawables join
  `ic_update_outlined` from job 025: `ic_verified_filled`, `ic_new_releases_filled`,
  `ic_error_filled`. 24dp viewports, drawn for this app — a scalloped badge with a check, a starburst
  badge, a filled circle with an exclamation — tinted at the call site. No path data and no file from
  the reference. Map the reference's `tertiary` on a pending release to `primary`: DESIGN §2.2 has no
  tertiary role, and inventing one for a single glyph is a bigger decision than this row. If the
  approver wants the reference's second accent instead, it belongs in §2.2 as a named role and can be
  dropped from this pass.
  **DESIGN debt job 025 left.** That job shipped `AppCorners.rowSeam`, `settingsRowShape` and the
  segmented rows but no DESIGN edit, so §3 and §11 still describe the old uniform cards. Land the whole
  amendment here: §3's table gains `rowSeam = 5` and, for this page's tile stack, `tileSeam = 4`; the
  floor sentence stops naming 4dp and 6dp as impossible and instead points at the table, since 4dp is
  now a named seam; §3's "shape morphs, in exactly two places" becomes three; §11's "rows as individual
  20dp cards ... 4dp apart inside a group" becomes the segmented rule plus the held morph, and gains
  one sentence for the details page's tile stack. All of it was approved by the human on 2026-12-12 and
  again on 2026-12-14, so it is not the approver's to refuse; DESIGN is a protected path, so record
  that in `build.md`. If a reviewer would rather not have a 4dp seam, the tile stack can reuse
  `Metrics.connectedInnerRadius` (0dp, the app's connected-button seam) and lose the reference's rounded
  inner corners — say so rather than inventing a third number.
  **Tests**, beside the status-row case in `UpdatesScreenTest`: tapping the row reports `onOpenDetails`
  and does not report a check; the details screen renders the four states from data alone; the tile
  stack's outer corners are 24dp and its seams 4dp, 2dp apart, off a pure shape helper the way
  `AppShapesTest` reads `settingsRowShape`; `PreferencesTest` gains `update_last_check` — missing reads
  0, a stored value survives a second instance, and a failed check leaves it alone.
  **Previews**: the details page in up-to-date light and dark, pending with notes, and failed — four
  states — plus the status row's four glyph states in one column, because the pending glyph is
  otherwise unreachable without a newer release.
  **On the device**, with an emulator attached: the reference is installed as `com.metrolist.music` —
  Profile -> Settings -> Application & about -> Updates -> tap the status card, and compare its
  "App update" page (title, headline, two tinted tiles with their seam corners, the pinned button)
  against ours at 1080px. Turn the dev-builds switch on to make a nightly the pending release and check
  the pending glyph, the notes body and the GitHub button, then turn it off. Force-stop both apps when
  done.
  **Not this brief**: downloading, installing, sharing the APK, the install-method row, auto-install and
  notifications — every one needs a permission, a real release or a filesystem this app does not touch.
  Also out: pull-to-refresh (the pinned button is this app's one way to ask), the reference's second
  accent on a pending release, its mini-player inset, any copy taken from the reference, and any change
  to the hub's App update row, which job 025 already redrew.
- [x] Make a replaced dev build count as a newer one. The dev release is one rolling prerelease whose → 027-dev-build-digest
  tag never changes, so nothing in it is newer today and the dev switch can never fire.
  **The defect.** `isNewer` (`UpdateFeed.kt:119`) walks numeric version parts; the dev tag is
  `dev-latest`, `versionParts` returns null, and the function answers false forever. `UpdateFeedTest`
  pins that today as `nightly is not newer`. `.github/workflows/dev-apk.yml` force-moves the single
  `dev-latest` tag on every merge, keeps `prerelease: true`, and replaces `liftinghub-dev.apk` in
  place; the APK's own `versionName` stays `0.1.0`, and `app/build.gradle.kts` is not this job's to
  touch. Read off the API today: `tag_name` `dev-latest`, `published_at` stuck at 2026-12-02,
  `created_at` 2026-12-14, one asset `liftinghub-dev.apk`, 13,550,413 bytes,
  `digest: sha256:e8be84c…`, `updated_at` 2026-12-14T15:42. So the only honest "did it change" signal
  is the asset's digest — not the tag, not `published_at`, not the version name.
  **The rule.** A prerelease is newer when its asset's SHA-256 differs from the SHA-256 of the APK this
  build was installed from: hash `applicationInfo.sourceDir` once per process on `Dispatchers.IO` and
  compare. Nothing is written to disk, no clock is trusted, and a rebuild that produces identical bytes
  correctly reports up to date. If `sourceDir` cannot be read, fall back to `assetUpdatedAt` against
  `packageInfo.lastUpdateTime`; say in a comment which rule answered, not in the UI.
  **The payload.** Parse the first asset into `Release`: `assetName`, `assetSize`, `assetSha256`
  (`sha256:` stripped), `assetUpdatedAt` as epoch millis and `assetUrl`. Also parse the release `name`
  ("Dev build"), so a prerelease is labelled by its name rather than by its unparseable tag — that
  label is what the hub row and the status sentences print.
  **Stable releases are unchanged**: numeric tags still go through `isNewer`, and `parse` keeps
  dropping prereleases unless the dev switch is on, which is what makes this rule reachable only when
  the switch is.
  **Tests**, in `UpdateFeedTest` beside `nightly is not newer`: a payload carrying the asset fields
  parses them onto `Release`; equal digests mean not newer; different digests mean newer; a payload
  with no asset is never newer; the `updatedAt`/`lastUpdateTime` ordering decides only when the digest
  is missing. Leave the existing version tests alone.
  **Previews**: nothing new to draw — the hub row and the status row print the new label, and their
  previews already exist. **On the device**, with an emulator attached and the dev switch on: the row
  must offer the dev build while the installed APK differs from the published one, and go quiet once
  that same APK is installed. A locally built APK counts as different from the published bytes, which
  is the right answer and not a bug. Force-stop com.liftinghub when done.
  **Not this brief**: downloading, installing, any BuildConfig field, any version-name change, and
  `UPDATE_PACKAGES_WITHOUT_USER_ACTION`, which is system-only and not ours to request.
- [x] Download a pending update inside the app and hand it to the system installer, so a dev build → 028-update-download-install
  updates without a browser or a terminal. This is the one job allowed to change `AndroidManifest.xml`;
  the human approved that on 2026-12-14.
  **What the manifest gains, and nothing else.** `<uses-permission
  android:name="android.permission.REQUEST_INSTALL_PACKAGES" />` and `<receiver
  android:name=".update.UpdateInstallReceiver" android:exported="false" />`. No FileProvider and no
  `file_paths` xml: nothing here shares or exposes a file — the APK is streamed straight into an
  installer session, so the provider the reference carries for sharing is out of scope. AGENTS.md puts
  manifest permissions out of bounds for agents, so record this authorisation in `build.md` with its
  date; it is the human's, not the approver's.
  **Download.** `UpdateDownloader` in `ui/update/`, framework only: `HttpURLConnection` to
  `Release.assetUrl` in the shape `fetchReleases` already uses, streamed to
  `cacheDir/updates/liftinghub-dev.apk` while a SHA-256 is fed as the bytes arrive, `User-Agent` set,
  the same short timeouts, cancellation through `ensureActive()`, and progress as `(written, total)`
  from the asset's size. Compare length and digest against the asset on completion and delete the file
  on any mismatch; clear that directory before each attempt so a half file never installs. Surface
  `DownloadState`: `Idle`, `Running(written, total)`, `Ready(file)`, `Failed(reason)`.
  **Install.** A `PackageInstaller` session the way the reference does it: abandon our leftover
  sessions first, `MODE_FULL_INSTALL`, `setAppPackageName(context.packageName)`, `setSize`,
  `setRequireUserAction(USER_ACTION_NOT_REQUIRED)` on S and above, then `openWrite("base.apk")`, copy,
  `fsync`, and `commit` with a `PendingIntent.getBroadcast(..., FLAG_MUTABLE)` aimed at
  `UpdateInstallReceiver`. The receiver reads `PackageInstaller.EXTRA_STATUS` and reports success or a
  failure reason to the shell. Know what success costs: installing over the running app restarts it, so
  the receiver is reliably seen only for failures — the page must not render a "done" it will never
  get, and the next launch's up-to-date state is the confirmation.
  **The gate.** `packageManager.canRequestPackageInstalls()` decides whether the button may install.
  While it is false the primary action reads "Allow installing updates" and opens
  `Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES` for this package, re-checked on resume. No dialog: this
  app has none, and the system already shows its own when the session commits.
  **The page.** `UpdateDetailsScreen` already pins its one control in `UpdateAction` — a `Button` at
  `Metrics.updateActionHeight` that opens `pending.htmlUrl` in a browser when a release waits.
  That hand-off is what this job replaces: on a pending release the button downloads, then installs,
  and the browser path goes away, because the point is not to leave the app. The tiles gain the asset's
  size beside "Published". One pinned button follows the state: "Download" → "Cancel" while running →
  "Install" once ready → "Allow installing updates" while the gate is shut. A digest or install failure
  prints its own sentence above the button in `error` with "Try again". Progress is a
  `LinearProgressIndicator` in the body above the button, never a dialog or a blocking sheet, and the
  notes render through the existing `NotesBlocks` unchanged.
  **Signing, and why a device test can lie.** The workflow builds `assembleDebug` against one cached
  `.android-home/debug.keystore`, so CI builds install over each other; a locally built APK carries this
  checkout's own keystore and fails over a CI build with `STATUS_FAILURE_INCOMPATIBLE`. Install a CI
  build first, or uninstall once, before judging the installer, and expect that specific failure rather
  than chasing it.
  **Tests**, beside the pure parse tests: known bytes with their digest verify; a truncated stream and a
  wrong digest each fail and leave no file; a session failure maps to its sentence. No live network and
  no device in the suite.
  **Previews**: the details page in five action states — pending, downloading, ready with the gate open,
  gate shut, and failed — with the downloading one in light and dark.
  **On the device**, with an emulator attached: dev switch on, open the page, tap Download, watch the
  progress move, tap Install, accept the system prompt, and confirm the app returns on the new build
  with the page reading up to date. Force-stop com.liftinghub when done.
  **Not this brief**: silent install without the system prompt (needs root, a Shizuku-style helper or a
  platform signature — `UPDATE_PACKAGES_WITHOUT_USER_ACTION` is system-only), the install-method row,
  auto-install, notifications, sharing the APK, any FileProvider, and any stable-release path: there is
  one release and it is a prerelease.
- [x] Add the Material You switch to the Appearance screen so the wallpaper-generated scheme can be switched off for the default palette, the way the reference's Appearance screen does it. On the 14.1.0 reference on the emulator the Theme group reads Theme mode, then Material You with its switch on and the description "Use a generated Material color scheme"; tapping it off recolours the whole app to the default purple palette, reveals a Theme color row (seed swatches and a hex field) and greys out Colors from song artwork, and tapping it on restores the wallpaper colours. The source puts the switch directly after Theme mode in the "theme" group with no leading icon (`/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/shared/src/commonMain/kotlin/com/metrolist/shared/ui/settings/AppearanceSettingsRegistration.kt:128-134`), defaults `materialYouEnabled` to true (`/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/shared/src/commonMain/kotlin/com/metrolist/shared/settings/Settings.kt:373`), and feeds `dynamicColor = materialYouEnabled && hasDynamicColorSdk && artworkSeedColor == null` into the theme (`/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt:471`); with it on, the system dynamic scheme is used when the resolved palette style is TonalSpot and otherwise the scheme is generated from the wallpaper accent (`/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/androidApp/src/main/kotlin/com/metrolist/android/ui/theme/Theme.kt:79-97`, `/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/shared/src/commonMain/kotlin/com/metrolist/shared/ui/theme/CommonTheme.kt:199-216`). → 029-material-you-switch
  **Ours.** LiftingHub already generates from the wallpaper and only lacks the switch: `appColorScheme` (`ui/theme/Colour.kt:24`) returns `dynamicLightColorScheme`/`dynamicDarkColorScheme` on API 31+ and the baseline `lightColorScheme()`/`darkColorScheme()` below. Make Material You gate that platform path. On: today's wallpaper scheme. Off: the existing baseline scheme, the default seed #6750A4 in TonalSpot — still generated, never hand-written. Below Android 12 the platform has no wallpaper generator, so the row is not composed there rather than sitting dead on API 26–30; it is hidden and Theme mode stays the group's only row. No new dependency, no `materialkolor`, no `app/build.gradle.kts` or manifest change.
  **Preference and wiring.** `Preferences` (`data/Preferences.kt`) gains an observable `material_you` boolean defaulting to true, read through the existing `readBoolean`, with `val materialYou: Boolean` and `fun setMaterialYou(enabled: Boolean)` updating state first and writing `store.edit().putBoolean("material_you", enabled).apply()`; update the class comment's key count from four to five. `MainActivity` passes `materialYou = preferences.materialYou` into `LiftingHubTheme` and both `materialYou = preferences.materialYou` and `onMaterialYouChange = preferences::setMaterialYou` into `LiftingShell`; `LiftingShell` gains `materialYou: Boolean = true` and `onMaterialYouChange: (Boolean) -> Unit = {}` after its theme-mode pair and passes them to `AppearanceScreen`; `AppearanceScreen` takes required `materialYou: Boolean` and `onMaterialYouChange: (Boolean) -> Unit` after `onThemeModeChange`. `LiftingHubTheme` gains `materialYou: Boolean = true` and calls `appColorScheme(darkTheme, materialYou)`. `appColorScheme(dark: Boolean = isSystemInDarkTheme(), materialYou: Boolean = true)` uses the dynamic pair only when `materialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S`, otherwise the baseline pair. Because the preference is state at the activity root, flipping the switch recolours the app at once without a restart. Pass the setting into the Theme mode menu's `ThemeMode.swatchColour` so its Light and Dark swatches stay `appColorScheme(dark = …, materialYou = materialYou).surface`.
  **The row.** In `ui/screens/AppearanceScreen.kt`, under the existing Theme label and `Metrics.settingsHeaderGap`, wrap the rows in `Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs))`: Theme mode becomes `first = true, last = Build.VERSION.SDK_INT < Build.VERSION_CODES.S` (so it is still the only row and rounds its own group end below 12), and on 12+ compose a `SettingsSwitchRow` after it with `first = false, last = true`, `title = stringResource(R.string.settings_material_you)`, `description = stringResource(R.string.settings_material_you_detail)`, `checked = materialYou`, `onCheckedChange = onMaterialYouChange`, no leading icon. Reuse `SettingsSwitchRow` unchanged for the switch, the checked tick, the `Tap` haptic and the held morph and segment corners; the 4dp seam is the group's existing `spacedBy(Spacing.xxs)`. Leave `Metrics.appearanceTitleGap` (33dp) and everything above the Theme label alone. Add to `app/src/main/res/values/strings.xml`: `settings_material_you` = "Material You" and `settings_material_you_detail` = "Use colours generated from your wallpaper" (our copy, not the reference's description).
  **DESIGN.md §2.1** (protected path): add a Material You row to the Model table after Modes — on by default, Android 12+ uses the platform scheme generated from the wallpaper, off paints the default seed's scheme, hidden below 12. The "generated, never hand-written" sentence stays true, because the off scheme is the default seed's scheme. Make that edit in the same pass and expect the protected-path escalation.
  **Tests.** In `PreferencesTest`: a fresh instance reads `materialYou` true; `setMaterialYou(false)` writes `material_you` and reads back through a second instance; a wrongly typed stored `material_you` reads true and never throws. In `AppearanceScreenTest`, update the screen call for the new required parameters and hoist a `materialYou` state and recorded callback as the mode is hoisted today; pin that the Material You row sits 4dp under the Theme mode row (their bounds) and that clicking it reports `false` once, flips the switch, and performs exactly one `AppHaptic.Tap`; keep the existing 33dp gap and 72dp row assertions passing.
  **Previews.** Update the existing Appearance light and dark previews for the new parameters (`materialYou = true`). Add a light and a dark preview with Material You off, using `LiftingHubTheme(darkTheme = …, materialYou = false)` so the page paints the baseline scheme; `SettingsSwitchRow`'s own previews already cover its checked and unchecked states.
  **On the device**, with the emulator attached: open Settings → Appearance, see the row on with the wallpaper scheme, turn it off and watch the whole app switch to the baseline palette at once, check the Theme mode menu swatches follow, force-stop and relaunch to confirm the choice persisted, then turn it back on and see the wallpaper scheme return. Force-stop com.liftinghub when done. The API 26–30 hidden case has no emulator here; the guard is a plain SDK check.
  **Not this brief**: the reference's Theme color seed picker that its off state reveals, Palette style, Colors from song artwork, UI enhancements, App icon, fonts, pure black, `materialkolor` or any generated-from-seed scheme beyond the platform path, any new dependency, and any build-file or manifest change.
- [x] Add the reference's Theme colour row: while Material You is off, show a card under the switch for choosing the seed the palette is generated from, and generate the scheme from that seed on every Android version. → 030-theme-colour-seed
  **What the reference does.** On the 14.1.0 Appearance screen turning Material You off inserts the card immediately under the switch: title "Theme color", description "Choose the color used to generate the app palette", six round preset swatches — Purple `#6750A4`, Teal `#006A6A`, Green `#386A20`, Rose `#8C4A60`, Red `#9C4146`, Gold `#765A00` — and a hex field labelled "Hex color" with a `#` prefix. Tapping a preset or entering a valid six-digit hex recolours the app at once and is remembered; the chosen swatch carries a selected ring. Reference source paths are under `/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/`: the card is composed only while `settings.materialYouEnabled` is false (`shared/src/commonMain/kotlin/com/metrolist/shared/ui/settings/AppearanceSettingsRegistration.kt:141-157`); the card is `ThemeSeedColorSetting` (`shared/src/commonMain/kotlin/com/metrolist/shared/ui/settings/SettingsFeatureControls.kt:640-780`); its seed is `settings.selectedThemeColor`, default `0`, which `parseThemeSeedColor` maps to the default `#6750A4` (`shared/src/commonMain/kotlin/com/metrolist/shared/settings/Settings.kt:378`), and `resolveThemeSeedColor` (`shared/src/commonMain/kotlin/com/metrolist/shared/ui/theme/CommonTheme.kt:71-81`) uses that seed exactly while Material You is off. Off does not fall back to a baseline scheme: the reference generates from this seed with materialkolor at `SPEC_2025` (`shared/src/commonMain/kotlin/com/metrolist/shared/ui/theme/CommonTheme.kt:130-144`). We checked source and emulator: Material You off shows the six swatches and the hex field, and switching it on removes the card and restores the wallpaper colours.
  **The generator dependency.** Today `appColorScheme` (`ui/theme/Colour.kt`) has only the platform wallpaper pair on Android 12+ and the baseline pair otherwise, and no seed can drive it. DESIGN §1 already names the generator, so add `com.materialkolor:material-kolor-material3` at the version the reference pins for `materialKolor` (`/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/gradle/libs.versions.toml`) and use `com.materialkolor.material3.dynamicColorScheme`, `com.materialkolor.dynamiccolor.ColorSpec` (`SPEC_2025`) and `com.materialkolor.PaletteStyle`. This is a new runtime dependency and `app/build.gradle.kts` is a protected path: the spec must say so and the approver escalates it for the human's approval; no other dependency and no other build-file change.
  **Generation.** Extend the colour resolver in `ui/theme/Colour.kt` with the seed: when Material You is on and Android 12+, keep the platform `dynamicLightColorScheme`/`dynamicDarkColorScheme`; in every other case generate with `dynamicColorScheme(seedColor, isDark, PaletteStyle.TonalSpot, contrastLevel = 0.0, specVersion = ColorSpec.SpecVersion.SPEC_2025)`. When Material You is off the seed is the chosen Theme colour; when it is on below 12 the seed is the default `#6750A4`, as the reference does. Material You now has a generator on every API level, so lift job 029's Android-12 gate on its row: the switch is composed everywhere, and Theme mode's `last = Build.VERSION.SDK_INT < Build.VERSION_CODES.S` becomes `false` because the switch follows it on every level. The next entry adds the Palette style row and its argument; keep this job's fixed TonalSpot. Generate inside a `remember` keyed on the inputs rather than per recomposition.
  **Preference and wiring.** `Preferences` (`data/Preferences.kt`) gains `themeColour: Int` (ARGB, default `0xFF6750A4.toInt()`) backed by a `mutableStateOf` and a tolerant `readInt` like `readBoolean` (missing, wrongly typed or unknown reads the default), with `setThemeColour(Int)` updating state and writing `store.edit().putInt("theme_colour", colour).apply()`. Its class comment currently says five keys; it becomes six. `MainActivity` passes `themeColour = preferences.themeColour` to `LiftingHubTheme` (new `themeColour: Int = 0xFF6750A4.toInt()` parameter forwarded to the resolver) and `themeColour = preferences.themeColour, onThemeColourChange = preferences::setThemeColour` to `LiftingShell`; the shell adds `themeColour: Int = 0xFF6750A4.toInt()` and `onThemeColourChange: (Int) -> Unit = {}` after its material You pair and passes them to `AppearanceScreen`, which takes required `themeColour: Int` and `onThemeColourChange: (Int) -> Unit` after `onMaterialYouChange`. Thread the seed into the Theme mode menu's Light and Dark swatches (`ThemeModeMenu`, `ThemeModeMenuContent`, `ThemeModeMenuItem` and `ThemeMode.swatchColour`) so what they paint matches what each mode would use.
  **The card.** Render it as the Theme group's next row only while `materialYou` is false, between the Material You switch and the future Palette style row: a `Surface` on `surfaceContainer` with `settingsRowShape(first = false, last = true)` (it is the group's last row until the next entry adds Palette style), `Metrics.settingsRowHorizontal` horizontal padding and `Spacing.sm` vertical padding. Inside: title and description in the same `bodyLarge` / `bodyMedium` `onSurfaceVariant` styles as a settings row; a `Spacing.sm` gap; a `FlowRow` of six 48dp circular preset swatches separated by `Spacing.xs`; another `Spacing.sm` gap; and an `OutlinedTextField` labelled "Hex colour" with a `#` prefix. Each swatch paints a miniature of the palette that seed would generate — the reference draws primary, secondary and tertiary arcs over the generated `surfaceContainerHighest` — computed once per swatch with `remember`. Each is a `selectable` radio item whose content description is the colour's name, with the selected state announced; the selected swatch carries a 3dp `onSurface` ring and the others a 1dp `outlineVariant` ring (the 48dp size and ring widths go in `Metrics`, not raw dp in the screen). Tapping a preset reports its ARGB once and performs one `AppHaptic.Tap` through `LocalAppHaptics`. The hex field uppercases and filters input to six hex digits; a valid six-digit value reports its colour, an incomplete or invalid one changes nothing, and the field syncs when `themeColour` comes back from the caller. IME Done hides the keyboard. There is no chevron and no menu.
  **Strings.** Add to `app/src/main/res/values/strings.xml`: `settings_theme_colour` = "Theme colour"; `settings_theme_colour_detail` = "Choose the colour used to generate the app palette"; `theme_colour_hex` = "Hex colour"; and the six preset names `theme_colour_purple` = "Purple", `theme_colour_teal` = "Teal", `theme_colour_green` = "Green", `theme_colour_rose` = "Rose", `theme_colour_red` = "Red", `theme_colour_gold` = "Gold". Our copy, not the reference's.
  **Tests.** In `PreferencesTest`: a fresh instance reads `themeColour` as #6750A4; a written `setThemeColour(0xFF006A6A.toInt())` reads back through a second instance and writes only `theme_colour`; a wrongly typed `theme_colour` reads the default and never throws. In `AppearanceScreenTest`: update the harness for the new required parameters and hoist a `themeColour` state plus recorded callback like the mode; pin that the Theme colour card is present with Material You off and absent with it on, that tapping Teal reports `0xFF006A6A` once, marks Teal selected and ticks once, and that a six-digit hex reports its colour while a short value reports nothing. Existing menu and layout tests keep passing; a test that pinned the switch's absence below 12 goes, because the switch is now on every SDK.
  **Previews.** Update the Appearance light and dark previews for the new required parameters; the Material You off pair now shows the Theme colour card with a selected preset and a filled hex field (add that pair if it is not already there). The on previews show no card.
  **On the device**, with the emulator: turn Material You off; the Theme colour card appears below the switch; tap Teal and watch the whole app — including the Theme mode menu swatches — recolour at once; type a hex colour and see it apply; force-stop and relaunch and confirm the choice and the card persist; turn Material You on, confirm the wallpaper scheme returns and the card disappears, then off again and confirm the chosen seed returns. Force-stop com.liftinghub when done. The switch now showing on API 26–30 is a plain SDK deletion with no old-API emulator here; say so rather than claim a device check.
  **Not this brief**: the Palette style row (the next entry), Colors from song artwork, Matugen and desktop, system contrast, the legibility guard in DESIGN §2.3, pure black, any second dependency or build/manifest change beyond adding materialkolor. DESIGN §2.1's colour model was updated for this feature in the main working tree; no protected edit is expected in this job.
- [x] Add the reference's Palette style row to the Appearance Theme group so the generated palette follows the chosen style (the eight DESIGN styles, Expressive included), both with Material You on and off. This job needs the Theme colour/generator entry above merged first. → 031-palette-style-row
  **What the reference does.** The Appearance Theme group has a choice row titled "Palette style" (description "Change how the app combines generated theme colors") that shows its current value and a chevron; on the 14.1.0 emulator it read "Expressive". Reference paths are under `/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/`: the choices are built at `shared/src/commonMain/kotlin/com/metrolist/shared/ui/settings/AppearanceSettingsRegistration.kt:77-88` (Dynamic, TonalSpot, Vibrant, Expressive, Rainbow, FruitSalad, Monochrome, Neutral, Content), the row is at 165-173 and uses the `paletteStyle` choice, and `themePaletteStyle` defaults to `DYNAMIC` (`shared/src/commonMain/kotlin/com/metrolist/shared/settings/Settings.kt:379`). `resolvePaletteStyle` and `shouldUseSystemDynamicColors` (`shared/src/commonMain/kotlin/com/metrolist/shared/ui/theme/CommonTheme.kt:146-202`) read the platform wallpaper scheme only while the resolved style is TonalSpot; every other style is generated from the wallpaper accent colour (`android.R.color.system_accent1_500`) at the chosen style (`shared/src/commonMain/kotlin/com/metrolist/shared/ui/theme/Theme.kt` — the Android theme is `androidApp/src/main/kotlin/com/metrolist/android/ui/theme/Theme.kt:79-97`), and with Material You off the style shapes the scheme generated from `selectedThemeColor`. When Material You is on below 12 the generated seed is the default one.
  **Ours and DESIGN.** The reference's ninth style, Dynamic, only adds behaviour with its song-artwork colours; DESIGN §2.1 fixes this app at eight — TonalSpot, Vibrant, Expressive, Rainbow, FruitSalad, Monochrome, Neutral, Content — with default TonalSpot. Keep that list and order and implement all eight, Expressive included; don't add Dynamic. `PaletteStyle` is a new enum in `ui/theme/` carrying an `@StringRes` label like `ThemeMode`, and it maps the eight styles to `com.materialkolor.PaletteStyle`. Extend the seed resolver with a `paletteStyle` argument: Material You on + Android 12+ + TonalSpot keeps `dynamicLightColorScheme`/`dynamicDarkColorScheme`; Material You on + 12+ + another style generates from the wallpaper accent seed at that style; Material You on below 12 generates from the default `#6750A4`; Material You off generates from the chosen Theme colour at the chosen style. Read the wallpaper accent once per configuration with `colorResource(android.R.color.system_accent1_500)` and cache the generated scheme in `remember` keyed on the inputs. Contrast stays 0.0; system contrast, the DESIGN §2.3 legibility guard and pure black are out.
  **Preference and wiring.** `Preferences` gains `paletteStyle: PaletteStyle` backed by state, stored under `palette_style` as its name, default `TonalSpot`; missing or unknown stored names read TonalSpot, mirroring `readThemeMode`; `setPaletteStyle` updates state then writes; the class comment's key count goes from six to seven. `MainActivity` passes `paletteStyle = preferences.paletteStyle` to `LiftingHubTheme` (new parameter defaulting to TonalSpot) and both value and setter through `LiftingShell` (new `paletteStyle`/`onPaletteStyleChange` with defaults beside the Theme colour pair) and `AppearanceScreen` (required after the Theme colour pair). The colour resolver, the Theme mode menu swatches and the Theme colour card's swatch previews all take the current style.
  **The row and menu.** Put a `SettingsRow` after the Theme colour card in the same segmented group; ours ends the Theme group (we don't have the reference's Colors from song artwork row). It is always composed, Material You on or off, on every API level. Give it the title, a description of our own, the current style label in `primary` `bodyLarge` and the same `KeyboardArrowDown` as Theme mode; its tap opens a `DropdownMenu` anchored at the row precisely as Theme mode's. Update the slots: Theme mode `first = true, last = false`; Material You `first = false, last = false`; the Theme colour card while shown `first = false, last = false`; Palette style `first = false, last = true` (when the card is absent the switch seams into it through the existing shape helper). Build the menu like `ThemeModeMenu`: `AppShapes.large`, `surfaceContainer`, `Metrics.menuTonalElevation` and `pillShadow`, a Column padded `Spacing.xxs` and spaced by `Spacing.xxs`, one item per style in DESIGN's order, `Metrics.menuItemHeight` tall, full-radius `secondaryContainer` fill with `onSecondaryContainer` label and a tick for the selected one, transparent with `onSurface` for the rest, `Role.RadioButton` with the selected state, and a tick of `AppHaptic.Tap`, one report of the new style and menu close on selection. Expose an internal `PaletteStyleMenuContent(selected, onSelect)` so previews and the Robolectric test can compose it without the popup window, as `ThemeModeMenuContent` is exposed today.
  **Strings.** Add `settings_palette_style` = "Palette style", `settings_palette_style_detail` = "Choose how the generated colours are shaped" (our copy) and the eight labels `palette_style_tonal_spot` = "Tonal spot", `palette_style_vibrant` = "Vibrant", `palette_style_expressive` = "Expressive", `palette_style_rainbow` = "Rainbow", `palette_style_fruit_salad` = "Fruit salad", `palette_style_monochrome` = "Monochrome", `palette_style_neutral` = "Neutral", `palette_style_content` = "Content". `PaletteStyle` carries its label resource as `ThemeMode` does.
  **Tests.** In `PreferencesTest`: a fresh instance reads TonalSpot; writing Expressive persists and reads back through a second instance; an unknown stored name reads TonalSpot. In `AppearanceScreenTest`: update the harness for the new required parameters and add a stateful palette style; pin that the row is present and its trailing label is the current style both with Material You on and off, that opening it shows all eight styles with the current one selected, and that choosing Expressive reports once, closes the menu and ticks once; keep the Theme mode menu tests and the group spacing assertions passing, updating any row count/slot expectations.
  **Previews.** Update the Appearance light and dark previews for the new required parameters and add a light and a dark `PaletteStyleMenuContent` preview with Expressive selected (the open state drawn on the menu surface as the Theme mode previews are); the Appearance previews now show the Palette style row with its value.
  **On the device**, on the emulator: with Material You on and palette style TonalSpot (the default) confirm the platform wallpaper scheme is unchanged; choose Expressive and see the palette change (now generated from the wallpaper accent in that style); switch back to Tonal spot and see the platform scheme return; turn Material You off, choose Expressive and then another style and watch the scheme follow the chosen seed's style; restart and confirm the style persists; toggle Material You on again to see the style still applies. Force-stop com.liftinghub when done.
  **Not this brief**: the reference's Dynamic style (DESIGN fixes eight; it equals TonalSpot here without song-artwork colours), Colors from song artwork, Matugen and desktop, contrast from the system, the DESIGN §2.3 legibility guard, pure black, any dependency beyond the materialkolor entry above, and any build-file or manifest change.
- [x] Refactor the Exercises tab into the exercise library: a single-select pill shelf with Exercises and Categories (Categories selected by default), a controls row with a working sort split button and circular search on the left and a List/Grid segmented toggle on the right, and below it the 10 category tiles or all 624 exercises from the attached CSV depending on the pill, in grid or list view. Category and exercise covers are flat placeholders for now. → 032-exercise-library
  **What the reference does.** The 14.1.0 Library screen is one scrolling lazy grid whose first full-span items are a 48dp pill shelf (Tracks, Playlists, Artists, Albums, Podcasts, 8dp apart), then a controls row: on the left a tonal split sort button ("Date added" plus a direction chevron whose rotation follows the sort), a circular search button, and on the right a two-segment List/Grid control. Pills are single-select ToggleButtons (`surfaceContainer` to `primaryContainer`); the sort split opens an anchored menu from its leading half; the search button turns into a filled Close X while the query is open, and a full-width rounded search field appears under the controls without moving the sort or view controls. The grid is 3 columns of square tiles with caption stacks; the list swaps to full-width rows with a thumbnail, two lines and a trailing three-dot. The header (pills, controls, search) scrolls with the content as the grid's first items. Source paths are under `/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/`: `shared/src/commonMain/kotlin/com/metrolist/shared/ui/screens/LibraryContent.kt:480-513` (grid padding, full-span header/search items), `:686-914` (pills, sort split, search toggle, List/Grid segments), `:941-1117` (items), `shared/src/commonMain/kotlin/com/metrolist/shared/ui/components/ChipShelf.kt:38-98` and `:133-161` (pills), `shared/src/commonMain/kotlin/com/metrolist/shared/ui/components/MediaHeaderActions.kt:189-235` and `:248-356` (search field), and `shared/src/commonMain/kotlin/com/metrolist/shared/ui/components/LibraryItemContainer.kt:29` (list item). We checked source and the 14.1.0 reference on the emulator: the 3-column square grid, the list rows with trailing dots, the sort/search controls and the search-open state all match this.
  **Ours and DESIGN.** Build on DESIGN.md §11's List/library, the single-select chip rule and the search-open field rule added there, the §10.1 chip recipe (ToggleButton with `ToggleButtonDefaults.shapesFor(ExtraSmallContainerHeight)` and `ButtonDefaults.ExtraSmallContentPadding`, 48dp tall, `surfaceContainer` unselected and `primaryContainer` selected), the §10.2 grid tile (square placeholder with 24dp corners, 6dp caption gap, title `AppText.tileTitle`, supporting `labelSmall`, 8dp safe bottom), the §10.3 connected-button recipe for the split sort button and the List/Grid segments (48dp high, 2dp seams, 20dp outer corners from `AppCorners.small`, no new radius), and the §10.1 card row for list rows (64dp, 20dp container, 48dp thumbnail at 12dp radius, `AppText.rowTitle`). The shell already wraps tab content in `Spacing.screenHorizontal`; the shelf, controls and content take no extra horizontal padding and sit on that 16dp margin. The tab title stays the shell's "Exercises". New metrics (chip height and padding, search field height if not `Metrics.controlHeight`, split-button and segment widths) go in `Metrics`/`Spacing.kt`; no raw dp, sp or Color in the screen or components. DESIGN.md was updated by this handoff and needs no further edit in this job.
  **Data and wiring.** Copy the attached CSV verbatim to `app/src/main/assets/exercises.csv` (162,141 bytes; sha256 cecb36515c587ad287080b83602d9ea25cd119a062466a2a3deb292d805a2318; source `/home/roberto/.dsh/attachments/v1/files/ce/cecb36515c587ad287080b83602d9ea25cd119a062466a2a3deb292d805a2318/exercises_merged.csv`). Add `data/Exercises.kt` with an `Exercise` model (name, category, youtubeUrl, catalystUrl, description, plus a stable row ordinal) and a small Kotlin stdlib CSV reader that handles quoted fields with commas (241 descriptions are quoted; there are no embedded quotes or newlines, but handle `""`); no new dependency. Parse once from assets, not per recomposition, and do not hardcode categories, rows or counts. Keep all 624 rows in file order, including the two duplicate names in the same category (`Dumbbell Press In Squat` and `Clean-Jerk` are each present twice), keyed by row ordinal, not by name. Derive the 10 categories in first-seen file order with their counts (General Exercises 39, Trunk (Ab & Back) 81, Accessory - Lower/Whole Body 49, Accessory - Prep & Prehab 52, Snatch 96, Carries 13, Jumping & Plyometrics 19, Jerk 53, Accessory - Upper Body 132, Clean 90). Leave `data/Lifts.kt`, `LiftsTest` and the 8-lift session catalog untouched. Rewrite `LiftsScreen` in place: drop its `onAddToSession` parameter and the old tile grid and AppSheet "Add to today" sheet, remove the shell's `onAddToSession` argument, and keep `LiftTile` and `AppSheet` for the kitchen sink and other screens. The screen takes the parsed exercises (defaulting to the packaged asset, injectable for previews and tests) and no navigation callback yet: category tiles/rows and exercise tiles/rows do nothing when tapped in this entry, and the next entry wires the category detail. State is transient `rememberSaveable` (no `Preferences` or disk key): Categories selected by default, sort key Name ascending, Grid view, search closed and empty. Use one `LazyVerticalGrid` with 3 columns, 6dp grid gap, 12dp list gap and full-span header items for the pill shelf, controls row and search field so they scroll with the content like the reference. Pills are Exercises then Categories, single-select (tapping the selected one does nothing; selection is never empty); use `nav_exercises` for Exercises and a new string for Categories. The sort split button's leading half opens a menu anchored to it; its options are Name and Category on the Exercises pill and Name and Exercise count on Categories, with the current key shown on the leading half (switching pills falls back to Name if the old key is unavailable). The trailing half is a direction toggle with a `KeyboardArrowDown` glyph rotated 180 degrees in ascending order and a content description for the current direction; it reverses the current ordering. Sort comparisons: Name compares exercise names (or category names), Category groups by category then exercise name, Exercise count orders categories by item count then name. The search circle toggles search open; open, it shows a Close glyph in `primaryContainer`/`onPrimaryContainer` and inserts a 48dp full-radius `surfaceContainerHigh` search field under the controls (leading search glyph, hint `Search exercises` on the Exercises pill and `Search categories` on Categories, trailing Clear when the query is non-empty). Search filters live by exercise name and category on Exercises, by category name on Categories; closing clears the query. No results shows the DESIGN empty state (`No matches. Try another search.`, 48dp padding, `onSurfaceVariant`). The List/Grid segmented control sits at the right of the controls row: two connected ToggleButtons with List and Grid glyphs, content descriptions "List view" and "Grid view", Grid selected by default; Grid renders 3-column square placeholder tiles (24dp corner, flat `surfaceContainerHigh`, nothing inside) with caption title and supporting (category name plus plural count for categories, exercise name plus category for exercises); List renders card rows with a 48dp flat `surfaceContainerHigh` 12dp-corner thumbnail, title, supporting and a dead More options three-dot on the right. The dead three-dot is an `IconButton` with no action and no haptic; exercise rows are not clickable. New interactive controls perform one `AppHaptic.Tap` on an accepted change through `LocalAppHaptics` (as the settings rows do); dead dots and dead rows perform none. No new dependency, build-file or manifest change.
  **Strings.** Add to `app/src/main/res/values/strings.xml` (English only): `exercises_categories` = "Categories"; the sort labels `exercises_sort_name` = "Name", `exercises_sort_category` = "Category", `exercises_sort_count` = "Exercise count"; the direction descriptions `exercises_sort_ascending` = "Sort direction: ascending" and `exercises_sort_descending` = "Sort direction: descending"; `exercises_search` = "Search", `exercises_close_search` = "Close search", `exercises_clear_search` = "Clear search"; the field hints `exercises_search_exercises` = "Search exercises" and `exercises_search_categories` = "Search categories"; the view descriptions `exercises_view_grid` = "Grid view" and `exercises_view_list` = "List view"; `exercises_no_matches` = "No matches. Try another search."; `exercises_more_options` = "More options"; and a plural `exercise_count` with one "%d exercise" and other "%d exercises". Reuse `nav_exercises` ("Exercises") for the Exercises pill and the tab title. Add no loading or error copy; the screen has neither state.
  **Tests.** Add a JVM test beside `LiftsTest` for the CSV parser and data: a quoted description containing commas parses intact, a `""` escape parses, the checked-in asset parses to 624 rows in file order with the 10 categories and the counts above, the two duplicate names are both kept with distinct ordinals, and no field is blank. Add a Robolectric screen test in the style of `AppearanceScreenTest`/`SettingsRouteTest` with an injected small catalogue: Categories is selected on open and the pill selection is single; the Exercises pill shows all exercises and its sort menu offers Name and Category; Categories offers Name and Exercise count; selecting a sort and flipping direction reorders the visible labels; Grid is the default and List swaps tiles for rows; opening search shows the 48dp field, typing filters, a no-match query shows the empty sentence, and clearing or closing restores the full list; dead row taps and dead More options do nothing and tick nothing; accepted taps tick `AppHaptic.Tap` once. Keep to the existing `createAndroidComposeRule<ComponentActivity>()` and `@GraphicsMode(NATIVE)` style; no emulator-only tests.
  **Previews.** Add `@Preview` composables at `widthDp = 412, heightDp = 915`, light and dark, beside the screen: the default Categories grid, the Exercises grid, list mode, and search open with a query showing the no-matches empty state. Feed a small in-memory sample catalogue so previews never read assets; no error or loading previews, since the screen has neither state.
  **On the device**, with the emulator attached: install the debug build, open Exercises, and verify the shell title, the pill row with Categories selected, the 10 category placeholders and counts, then the Exercises pill showing the whole catalogue in grid and list; open the sort menu and flip direction; open search, type "snatch" and watch the list filter, try a nonsense query for the empty sentence, clear and close; tap a category and an exercise and confirm nothing happens in this entry; force-stop com.liftinghub when done.
  **Not this brief**: the category detail screen and its route (the next entry) and any category navigation, exercise tap or add-to-today, the contents of the dead three-dot menus, grid/list, sort or search persistence in `Preferences` or on disk, actual artwork or category descriptions, loading skeletons or error states (the data is a packaged asset), pills beyond these two, drag reorder, selection or hidden items, wide/rail layouts, the Today screen's add-lift links and session catalog, deleting `LiftTile`/`AppSheet`, and any new dependency, build-file or manifest change. DESIGN.md is already updated; no protected edit is expected.
- [x] Add the category detail screen that the category tiles open, after the library entry above has merged: a back arrow, a giant placeholder image, the category title, count and placeholder description, working sort and search, and every exercise in that category as a row with its name, a placeholder thumbnail and a dead three-dot. Exercise taps are dead. This entry extends the same files; run it after the library job, not beside it. → 033-exercise-category-detail
  **What the reference does.** A playlist detail in the 14.1.0 reference is a route over the tabs with the bottom bar gone. A 64dp top strip below the status bar carries a back target at the start (and an overflow at the end when the object has actions) and no title. Below it, 1:1 cover art at the 16dp page margin with 28dp corners, then a 16dp gap to a `surfaceContainerHigh` info card with 20dp corners and 16dp padding holding a display-scale title, author, metadata and description (8dp above the description); then the playlist action buttons; then a controls row with the split sort button and a 40dp search circle (no grid/list toggle); then rows with a square thumbnail, title/subtitle and a trailing three-dot. Source paths are under `/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/`: `shared/src/commonMain/kotlin/com/metrolist/shared/ui/screens/PlaylistContent.kt:128` (screen), `:243` (back closes search), `:468-477` (sort and search row), `:513` and `:714` (rows), `:931` (row layout), `shared/src/commonMain/kotlin/com/metrolist/shared/ui/components/CollectionHeader.kt:37-104` (16dp margin, 1:1 art, 28dp corner, 8dp vertical padding, `surfaceContainerHigh` 20dp info card with 16dp padding, 16dp gap) and `:127-165` (64dp top strip with back/overflow), `shared/src/commonMain/kotlin/com/metrolist/shared/ui/components/PlaylistComponents.kt:142-228` (title, metadata, 8dp gap before description), `shared/src/commonMain/kotlin/com/metrolist/shared/ui/components/CollectionFilterBar.kt:89-219` (split sort and direction), and `shared/src/commonMain/kotlin/com/metrolist/shared/ui/mobile/MobileLibrary.kt:906-921` (trailing More options button). We checked source and the 14.1.0 reference on the emulator: the playlist detail shows the back arrow top-left, the large rounded 1:1 cover, the info card, action buttons, then the sort/search controls and rows with trailing dots.
  **Ours and DESIGN.** Use DESIGN.md §11's card detail as updated by this handoff: the category detail is a pushed shell route, so the top and bottom bars leave by the existing route rule; the screen applies `Spacing.screenHorizontal` itself and starts under the status bar with a 64dp row holding only a 40dp back target at the 16dp margin (icon `ArrowBack`, content description "Back", no title, no overflow). The 1:1 art slot sits at the 16dp page margin on the 28dp `AppCorners.large` corner as a flat `surfaceContainerHigh` placeholder with nothing inside (DESIGN §8), 8dp (`Spacing.xs`) below the top row. A 16dp gap leads to the `surfaceContainerHigh` info card (`AppCorners.small` 20dp, 16dp padding): category name in `headlineMedium`, the plural "N exercises" in `bodyMedium` `onSurfaceVariant`, and 8dp under it "Category description coming soon." in `bodyMedium` `onSurfaceVariant`; no Shuffle, Play, heart, top-right overflow, add-song or grid/list toggle. Under the card, a 16dp gap to the sort split button and 40dp search circle only: sort key Name, its leading half opens a menu with just Name (the CSV gives no other useful sort key) and the trailing half flips A-Z/Z-A; search opens the same 48dp field under the controls, hint "Search exercises", filters by exercise name and closes with Clear/Close. A 12dp gap then lists every exercise in the category as a §10.1 card row (64dp, 20dp corner, `surfaceContainer`, 16dp horizontal padding, 12dp gap): a 48dp flat `surfaceContainerHigh` thumbnail at 12dp radius, the exercise name in `AppText.rowTitle` (one line, ellipsis) and a trailing 40dp `IconButton` with a 24dp `MoreVert` and content description "More options" that is a dead no-op; the row itself has no click handler, so tapping either does nothing. These rows carry no supporting line, selection state or chevron. Back arrow and system back pop; the page uses the shell's existing route transition. Detail sort, direction, search-open and query are local to the open category and reset on each open; the library's pill, sort, view, search-open and query must survive the push and pop unchanged and across process death.
  **Wiring and navigation.** `Route` in `ui/navigation/Route.kt` becomes a sealed interface or class with the five existing entries as data objects and a new `ExerciseCategory(val category: String)`; `RouteStackSaver` saves the existing names unchanged and saves/restores the category route as its category name, dropping unknown or malformed entries as it does now. Add the route to `LiftingShell`'s `when` so it composes `ExerciseCategoryScreen(category, exercises, onBack = pop)` and reuse the existing bar hide, back handler and page transition. `LiftsScreen` gains `onOpenCategory: (String) -> Unit`; the shell pushes `Route.ExerciseCategory(category)` from it, and the category tiles and rows call it. Keep the library state across this push and pop: hoist the pill, sort key and direction, Grid/List view, search-open flag and query above the page `AnimatedContent` as `rememberSaveable` state (or keep them in a `SaveableStateHolder` keyed to the tab) so returning to the library shows the same pill, order, view and search as left and rotation/process death restores them; the detail state is local and keyed to the category. Load the CSV once per process, not once per screen, and pass the same catalogue to both screens. Exercise row click stays dead in both screens; the detail's back arrow (40dp target) and system back are the only ways back.
  **Strings.** Only one new string beyond the previous entry: `exercises_category_description_placeholder` = "Category description coming soon." Reuse `back`, the `exercise_count` plural, `exercises_sort_name`, `exercises_sort_ascending`, `exercises_sort_descending`, `exercises_search`, `exercises_close_search`, `exercises_clear_search`, `exercises_search_exercises`, `exercises_no_matches` and `exercises_more_options` from the library entry. The detail has no top-bar title, so no title string; the category name and counts come from data.
  **Tests.** In the data test, the category filter yields each category's expected count (Snatch 96, Clean 90) and duplicate rows stay distinct. In the Robolectric suite: `RouteStackSaver` round-trips `ExerciseCategory("Snatch")` and still drops an unknown name; the shell opens the detail from a category tile, hides the top and bottom bars, and back pops to the library with the same pill, sort, direction, view, search-open flag and query; rotation or recreation restores the category route and the library state; the detail shows the category title, plural count, placeholder sentence, one row per exercise from an injected catalogue, the flat placeholder art and dead More options; tapping a row or the dot does nothing and ticks nothing; sort direction flips the row order; search filters and an empty result shows the empty sentence; no "Shuffle" or "Play all" text exists on the detail; back pops. Keep to the existing `createAndroidComposeRule<ComponentActivity>()` and `@GraphicsMode(NATIVE)` style; no network or device tests.
  **Previews.** Add `@Preview` composables at `widthDp = 412, heightDp = 915`, light and dark, beside the screen: the category detail populated with a sample category and a few rows, and the same with a search query that matches nothing. Show the placeholder image, info card, controls and dead dots. Reuse the sample catalogue.
  **On the device**, with the emulator attached: open Exercises, choose Categories, scroll to and open Snatch; verify the detail hides the tabs, has the back arrow, the giant flat placeholder, the info card with "Snatch", "96 exercises" and the placeholder sentence, only sort and search controls, and the 96 rows with placeholder thumbnails and dead dots; tap a row and a dot and see nothing happen; flip the sort direction and search, then clear; back and confirm the library is as left; rotate; force-stop com.liftinghub when done.
  **Not this brief**: shuffle or play-all, favorite/heart, the detail's top-right overflow menu, add-song or any action buttons, actual artwork, real category descriptions (placeholder only), exercise tap or adding to today, functional three-dot menus, showing the video/catalyst URLs or descriptions in the UI, grid/list toggle on the detail, persistence of the detail's sort/search, search-first back handling, a container-transform transition or SharedTransitionLayout, predictive back, wide/two-pane layouts, and any new dependency, build-file or manifest change. The library entry above owns the library's pills, data loader and controls; do not change them beyond hoisting the state it names. DESIGN.md was already updated by this handoff; no protected edit is expected.
- [x] Fix the Exercises library controls against the reference: the 32dp pills in their 48dp shelf with no pill highlighted at rest while Categories content shows (tap selects, a second tap clears), the sort split button's natural leading width and 40dp halves with 20dp outer and 4dp inner corners in the 56dp row, the 40dp List/Grid ButtonGroup with its 12dp press-width animation and static connected shapes, and the reference's shelf, controls, search-slot, grid-cell and list spacing. → 034-exercise-library-controls
  **What the reference does.** On the 14.1.0 reference's Library screen the header item is 113dp tall: a 48dp chip shelf starts 1dp under the app bar and 2dp inside the 16dp page margin, chips are 32dp tall inside their 48dp touch row, 8dp apart, and pills are fully rounded at 16dp radius. Chips use `ToggleButtonDefaults.shapesFor(ButtonDefaults.ExtraSmallContainerHeight)`, `ButtonDefaults.ExtraSmallContentPadding`, and `surfaceContainer` to `primaryContainer`; selection is nullable and starts clear: tapping a chip selects it and tapping the selected chip clears it (`ChipShelf.kt:78-96`, `LibraryContent.kt:704-712`). The controls row is 56dp high (`SplitButtonDefaults.MediumContainerHeight`) with 8dp under the shelf, and its 40dp visual controls are vertically centered: the tonal split sort button and a 40dp circular search on the left 12dp apart, a List/Grid `ButtonGroup` at the trailing page margin. The sort leading half wraps its label (`Date added` measured 98.7dp wide, never a fixed width) and opens the menu anchored to it; the trailing half is 48dp wide with the direction icon, the seam is 2dp, and the measured corners are 20dp outer and 4dp inner (`LibraryContent.kt:730-831`). Each view segment is a 40dp `ToggleButton` in a `ButtonGroup` with 2dp `ConnectedSpaceBetween`, 20dp icons, outer corners 20dp and inner corners 8dp; `ButtonGroupScope.animateWidth(interactionSource, 12.dp)` widens a pressed segment by 12dp, and the reference's `staticConnectedLeadingButtonShapes`/`staticConnectedTrailingButtonShapes` help pin `checkedShape = shape` with the connected pressed shape, so a checked segment keeps the connected shape instead of morphing to a circle; the glyphs are fixed per segment, outlined List always and the four-square filled Grid always (`LibraryContent.kt:878-911`, `PlayerArtworkBackground.kt:1025-1058`). The search circle is 40dp; opening search turns it to Close and shows a field with an 8dp top inset inside a full-span `library_search` item that is always present between the header and the content (zero height when closed), so its gaps wrap both sides: 24dp from header to the first grid row with 12dp row gaps, 16dp to the first list row with 8dp list gaps (`LibraryContent.kt:490-513`, `MediaHeaderActions.kt:189-235`). Grid column gap is 6dp and grid row gap 12dp, each grid cell insets its tile content 4dp on every side (`gridCellInset`), so visible art-to-art spacing is 14dp and visible page margins are 20dp; list rows sit 8dp apart (`LibraryContent.kt:419-431,480-488`, `Dimensions.kt:37,43`, `LibraryItemContainer.kt:29-53`, `Shapes.kt:42-44`). The page content starts flush under the app bar: on the 1080x2424 reference capture the bar ends at y310, the header starts at y310, and the centered pill fill spans y334..417. Source paths are under `/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/`; we checked them and the 14.1.0 reference on the emulator: the pill row, sort/search/row heights, view segments, search-open slot and header/grid/list gaps all measure as above.
  **Ours and DESIGN.** `app/src/main/java/com/liftinghub/ui/screens/LiftsScreen.kt` currently uses `Metrics.controlHeight` (48dp) for the pills and view segments, pins the sort leading half to `Metrics.sortSplitLeadingWidth` (136dp) with 0dp inner corners, opens on `LibraryPill.Categories`, uses one 6dp `contentGap` for both axes with no cell inset, puts 4dp between tile title and supporting, inserts the search item only while open, and the shell pads the Exercises page top by `Spacing.xs` (8dp); those are the mismatches. DESIGN.md is updated by this handoff with the measured rules: §5 splits grid column/grid row gaps and records library cell inset 4 and list gap 8, §10.1 fixes the chip, segmented-control and split-sort recipes, §10.2 removes the caption inner gap and adds the cell inset, and §11 records the flush page inset, shelf, 56dp controls row, always-present search slot and grid/list spacing. This job follows DESIGN and uses tokens only: add the missing named values to `ui/theme/Spacing.kt` (32dp chip height, 40dp library control height, 56dp controls-row height, 1dp shelf top inset, 2dp shelf side inset, 4dp cell inset, 8dp library list gap, 12dp controls gap; reuse the existing 4/8/16dp `Spacing`, 6dp `Metrics.gridGap`, 12dp gaps, `Metrics.connectedSeam`, `AppCorners.small` 20dp and `AppCorners.tileSeam` 4dp), no raw dp/sp/Color in screens or components, and delete `Metrics.sortSplitLeadingWidth` once unused. No new dependency: material3 1.5.0 already exposes `ButtonDefaults.ExtraSmallContainerHeight` (32dp), `SplitButtonLayout`/`SplitButtonDefaults` (`MediumContainerHeight` 56dp), `ButtonGroup`, `ButtonGroupScope.animateWidth`, and the `ButtonGroupDefaults` connected shape APIs the reference uses.
  **Wiring and state.** Make the selected pill nullable: `LibraryPill?` default `null`, saved with a nullable `rememberSaveable` saver, with content, search hint and sort options driven by `pill ?: LibraryPill.Categories`. Both ToggleButtons render `checked = selectedPill == pill` and selected semantics accordingly, so no pill is selected at rest. A pill tap always toggles: selected -> `null`, unselected -> that pill; every accepted tap ticks `AppHaptic.Tap` once (including tapping Categories from `null` or clearing a highlighted pill), and the sort key falls back to Name when the effective pill does not offer it. Thus Categories content shows with no highlight at rest; tapping Categories highlights it without changing content; tapping it again clears it; tapping Exercises highlights it and shows exercises; tapping Exercises again clears it and returns to Categories content. Update `LibraryState` to `pill: LibraryPill? = null` and route all content/sort/hint checks through the effective pill; no state is persisted to disk. Pills: `ToggleButton` height `ButtonDefaults.ExtraSmallContainerHeight` with `ToggleButtonDefaults.shapesFor(ButtonDefaults.ExtraSmallContainerHeight)` and `ButtonDefaults.ExtraSmallContentPadding`, put in a Row with `height(Metrics.controlHeight)` (48dp), `verticalAlignment = CenterVertically`, 8dp gaps, `padding(top = 1dp)` and 2dp horizontal content padding; that gives the 18dp pill start inside the 16dp page margin and the 9dp visual top below the bar. Make the Exercises tab page top inset 0 in `LiftingShell.kt` (Home/Plan/Comp keep `Spacing.xs`). Controls row: `height(SplitButtonDefaults.MediumContainerHeight)` (56dp), `verticalAlignment = CenterVertically`, `horizontalArrangement = spacedBy(12dp)`, sort and search at the start, flexible space, view group at the end. Sort: build with M3 `SplitButtonLayout`/`SplitButtonDefaults` as the reference does where material3 1.5.0 matches these numbers, otherwise the same shapes directly; leading half natural width wrapping the sort label with the menu anchored to it, trailing half 48dp wide with the direction icon and unchanged toggle logic, 40dp visual height, outer corners `AppCorners.small` 20dp, inner `AppCorners.tileSeam` 4dp, 2dp seam, tonal colors, no fixed width. View: use a M3 `ButtonGroup` with two 40dp `ToggleButton`s, `PaddingValues(0.dp)`, 2dp `ButtonGroupDefaults.ConnectedSpaceBetween`, `Modifier.size(40.dp).animateWidth(interactionSource, 12.dp)` inside the ButtonGroupScope, and explicit static connected leading/trailing shapes (leading shape, pressed shape, `checkedShape = shape`, using an `asStaticShape`-equivalent holder) so checked keeps the connected shape and a press widens the segment 12dp; use fixed 20dp glyphs per segment (outlined List both states, filled four-square Grid both states, no swap), and keep selected-segment taps no-ops with no tick. Keep the existing 40dp search circle and finder. Remove the fixed 136dp leading pin from code, tests and tokens.
  **Spacing and search slot.** In `LiftsLibrary`, stop sharing one gap: grid items use `horizontalArrangement = spacedBy(6dp)` and `verticalArrangement = spacedBy(12dp)`, list items (all full-span) use `verticalArrangement = spacedBy(8dp)`. Apply the 4dp cell inset to every grid tile's content, categories and exercises alike, inside the cell target and not to list rows. Keep the search item always present as a full-span item between header and content: zero height while closed, and when open holds the existing 48dp `LibrarySearchField` with an 8dp top inset; because it participates in the vertical arrangement this yields the reference's 24dp closed header-to-first-grid gap and 16dp header-to-first-list gap, and an open field sits 8dp into its slot with a gap on each side. Preserve the existing search open/close/clear behavior and the hint based on the effective pill. In grid tiles remove the 4dp gap between title and supporting so the caption stack is art, 6dp gap, title then supporting directly, then the 8dp safe bottom; keep the current title wrapping and type tokens. Leave `ExerciseCategoryScreen.kt` untouched in this brief.
  **Strings.** No new strings. Reuse the existing sort labels, direction descriptions, view labels, search hints (`exercises_search_categories` for the null effective pill), `exercises_more_options`, empty-state and count strings; only make the existing lookups follow the effective pill.
  **Tests.** Rework `app/src/test/java/com/liftinghub/ui/navigation/LiftsScreenTest.kt` (and any other test that pinned 48dp pills or segments, the 136dp sort leading width, or Categories selected on open): at rest both pills are unselected in semantics and the hint is "Search categories" with the 10 category tiles; tapping Categories selects it without changing content, tapping it again clears it and keeps Categories; tapping Exercises selects it, shows exercises and its Name/Category sort menu, tapping it again clears it and returns to Categories with the fallback sort key; every pill tap ticks once and clearing/none highlights correctly; the sort leading width differs between Name and Exercise count and the trailing is 48dp; the controls row is 56dp and view segments are 40dp with a 2dp gap; a pressed view segment widens 12dp on the animation clock and settles back, and switching view keeps icons/shapes fixed; grid gaps are 6dp columns and 12dp rows with 4dp cell inset; list gaps are 8dp; the closed header-to-first-row spacing is 24dp in grid and 16dp in list and the open field has its 8dp top inset; search filtering, the no-matches state and defaults still pass; category tiles/rows still call `onOpenCategory` once; dead exercise rows and three-dots stay no-ops. Update `LiftingShellTest` for the Exercises tab page inset 0 while the other tabs keep 8dp. Use the existing `createAndroidComposeRule<ComponentActivity>()` plus `@GraphicsMode(NATIVE)` style; no device or network tests.
  **Previews.** Update the library previews in `LiftsScreen.kt`: the default Categories preview shows no pill highlighted (state `pill = null`) with Categories content; keep the Exercises-selected preview with exercises shown, the list preview and the search preview, and add a Categories-selected preview so selected and unselected pills and the resting state are all shown, light and dark at 412x915 in the existing `LibraryPreview`. No error state exists.
  **On the device**, with the emulator attached: install the debug build, open Exercises and compare side by side with the 14.1.0 reference's Library screen. At rest neither pill is filled, pills are 32dp visual inside their 48dp row and start 18dp from the screen edge, the controls row is 56dp with 40dp sort halves (trailing 48dp wide), a 40dp search circle and 40dp view segments with a 2dp seam; tap Categories (fills without changing content), tap it again (clears), tap Exercises (fills and shows exercises), tap it again (clears, returns to Categories, sort falls back if needed); press-and-hold a view segment to see it widen 12dp and settle, switch List/Grid and see the connected shapes and fixed icons; open the sort menu and direction and search; scroll the grid and verify 6dp column/12dp row gaps with 4dp cell inset and 8dp list gaps and the 24dp/16dp closed header gaps. Force-stop com.liftinghub when done; if the reference is opened, force-stop it too.
  **Not this brief**: the category detail/in-collection view UI fixes (next brief) and `ExerciseCategoryScreen.kt`; tile corner radius (DESIGN's 20-24dp, not the reference's 12dp), caption line counts, line heights, type scale or placeholder appearance; list card-row height 64dp or thumbnail geometry; actual artwork; the sort option set/order/direction semantics or arrow direction; search field design; horizontal pill scrolling beyond the two pills; colour roles or themes; persistence of library state; dead exercise rows and their three-dots; and any new dependency, build-file or manifest change. DESIGN.md has been updated for these rules; no protected edit is expected in this job.
- [x] Match the reference's library motion: animate pill, query and sort changes in place, cross-fade the Grid/List switch with a shared placeholder cover and copied scroll state, expand/shrink the always-present search slot, use the reference's default-spring sort chevron, and restore the Material split-button press morph. Tab/route transitions and M3 pill/segmented/menu motion already match; category-detail motion is next. → 035-library-motion
  **What the reference does.** In the 14.1.0 reference the library's motion has two layers. Header controls keep their standard M3 motion: pill selection is a `ToggleButton` shape/colour transition (`ChipShelf.kt:133-161`), and the sort menu uses M3's stock `DropdownMenuPopup` transition (`ExpressiveSelectionMenu.kt`). Pill, query and sort changes keep the header fixed and animate the affected items in place; `design/reference/motion/chip-switch.png` (283ms) shows old and new cells overlapping mid-switch. The reference explicitly adds `Modifier.animateItem()` to its auto-playlist items (`LibraryContent.kt:533`) and the user items sit in `ReorderableItem` (`:596`). The Grid/List switch wraps the whole LazyGrid (header included) in `SharedTransitionLayout` and `AnimatedContent(targetState = currentLayout)` with `fadeIn(defaultEffectsSpec()) togetherWith fadeOut(fastEffectsSpec())`; the cover is a `sharedElement` whose `BoundsTransform` uses `defaultSpatialSpec<Rect>()`, so the 130ms strip's tiles shrink into rows while captions cross-fade; the incoming layout starts from the outgoing `LazyGridState` first visible index/offset, and the outgoing layout blocks input (`LibraryContent.kt:433-490`). The sort-direction chevron uses `animateFloatAsState` with its default Compose spring, no explicit motion scheme, and the split sort button passes no custom shapes to its leading half and `trailingButtonShapesFor(MediumContainerHeight)` to its trailing half, so pressing morphs the inner corners (`LibraryContent.kt:736-812`). Search is an always-present full-span item; `ExpandableSearchBar` enters with `fadeIn(tween(200)) + expandVertically(tween(250))` and exits with `fadeOut(tween(150)) + shrinkVertically(tween(200))` (`MediaHeaderActions.kt:189-235`); it also requests focus and reveals results after opening, which this brief excludes. The `tab-switch.png` (309ms) and `page-push.png` (181ms) strips are the normal route transition from `NavigationMotion.transition()`: default `scaleIn(0.96) + fadeIn(fastEffectsSpec)` against `scaleOut(0.96) + fadeOut(fastEffectsSpec)`, the same for pops (`MobileApp.kt:1864-1870`, `NavigationTransition.kt:63-83`). Source paths are under `/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/`; the strips and timings are in `design/reference/motion/`.
  **Already matching.** M3 `ToggleButton` colours/shapes for pills (the same defaults and `shapesFor(ExtraSmallContainerHeight)`), the ButtonGroup's 12dp press-width growth and static connected shapes, the circular search button's M3 states, the sort menu's stock M3 popup transition, and the shell's tab-switch/page-push transition (`PageTransitionScale=0.96` with the same fast effect/spatial specs). The chip shelf's desktop carousel/wheel handling has no counterpart with two pills. Do not alter these here.
  **Ours and DESIGN.** `LiftsScreen.kt` currently switches its single LazyVerticalGrid by `state.grid` with no layout transition, has no item animations, shows the search field with `if (state.searchOpen)` and no animation, sets the chevron's animationSpec to `AppMotion.defaultSpatialSpec<Float>()`, and gives both sort halves custom `SplitButtonShapes` with `pressedShape = shape`. DESIGN.md is updated by this handoff: §6.1 adds the reference's literal search-slot tween pair and default-spring chevron as the only non-MotionScheme exceptions; §10.1 gives the split sort button the Material shape sets and default-spring chevron and adds the expandable-search recipe; §11 adds the library's per-item motion, AnimatedContent/SharedTransitionLayout switch with shared cover, header in the transition, copied scroll and blocked outgoing input, plus search/split/chevron motion. Use tokens only: add named search-slot specs to `ui/theme/Motion.kt` (fade 200ms + expand 250ms in; fade 150ms + shrink 200ms out) so no raw tween durations live in the screen; use `AppMotion` for the layout fade and `BoundsTransform { _, _ -> AppMotion.defaultSpatialSpec<Rect>() }` for shared-cover bounds; use Compose's default `animateFloatAsState` for the chevron. No new dependency or string is needed; `SharedTransitionLayout`, `sharedElement`, `animateItem`, `SplitButtonDefaults` and `animateFloatAsState` are already available.
  **Wiring.** Keep the current library state/callbacks and existing behavior. Restructure `LiftsLibrary` to wrap an `AnimatedContent` keyed by the grid/list layout in `SharedTransitionLayout`, with each branch rendering the complete LazyGrid (header, search item, items, empty state) using that branch's spans and arrangements; use the current LazyGridState for the incoming layout and seed a temporary state for the outgoing layout from its firstVisibleItemIndex/offset as the reference does, and block input on the outgoing layout while the switch runs. Add `Modifier.animateItem()` to every category/exercise tile/row root in both layouts, but not the header, search item or empty state, so pill, query and sort changes animate add/remove/move within a stable layout; do not wrap the filter content switch in another AnimatedContent. Give the tile's square placeholder and the row's 48dp placeholder thumbnail a matching shared-element modifier, `sharedElement(rememberSharedContentState(key), this@AnimatedContent, boundsTransform = BoundsTransform { _, _ -> AppMotion.defaultSpatialSpec<Rect>() })`, keyed by the item across both layouts, preserving click targets, list-row geometry and dead exercise rows/three-dots. Keep the always-present search item and replace its `if` with `AnimatedVisibility` using the new search specs; preserve open/close/query/clear behavior and keep the 8dp top inset inside the visible content so the closed slot remains zero-height. Remove `splitButtonShapes` and `pressedShape = shape` from `SortSplitButton`; use the Material default leading shapes and trailing `trailingButtonShapesFor(MediumContainerHeight)` (the unpressed 40dp halves/48dp trailing/2dp seam/20dp outer/4dp inner remain), and remove the chevron's explicit `animationSpec`. Leave shell page/nav transitions, the sort menu and category-detail motion unchanged.
  **Strings.** No new strings; retain the current search hint/categories/exercises/sort labels and all existing accessibility labels. No data or persistence change.
  **Tests.** Update `app/src/test/java/com/liftinghub/ui/navigation/LiftsScreenTest.kt` for the animated structure and add clock-controlled coverage: after a pill/query/sort change the outgoing and incoming items overlap while the header stays fixed, then settle to only the new items in the right order; pill/segment taps still tick once with the existing selection semantics; Grid/List with the clock paused leaves both layouts composed, settles to the chosen layout, and carries a non-zero scroll position across; the outgoing layout does not accept input during the switch; search is zero-height closed, grows to 48dp + 8dp inset after opening and reverses on close while live filtering/clear/no-match still work; the chevron still flips semantically and no explicit motion-scheme spec remains; keep the shell tab/page tests unchanged. Assert no raw tween durations remain in the screen and that the new Motion.kt specs are used. Split-button press shape is hard to assert semantically; cover it in the on-device/reference check. Use `mainClock.autoAdvance = false`/`advanceTimeBy` for interim states and settle with `waitForIdle`; keep the existing Robolectric/`@GraphicsMode(NATIVE)` style.
  **Previews.** Existing library previews cover the settled states (Categories still and selected, Exercises, List, Search open, narrow overflow; light and dark); keep them rendering the target state. No new persistent state exists, so no new preview state is required; ensure the search-open preview shows the fully expanded field, not a zero-height AnimatedVisibility frame. Motion itself is judged on device/reference strips, not a still preview.
  **On the device**, with the emulator attached (restore `animator_duration_scale` afterwards): install the branch, open Exercises and compare against the reference strips (5× duration is useful; restore the setting):
  - Tap Categories↔Exercises and type a filter, then pick a sort: the header stays fixed; old and new cells overlap and settle; chip tint/selection stays the M3 default (`chip-switch.png`).
  - Toggle Grid↔List: the header stays; old and new layouts cross-fade; placeholder covers shrink/move into row thumbnails and back; scroll position carries over; the view segment press-width still grows 12dp (`grid-list.png`).
  - Open/close search: the field fades and expands, then fades and shrinks; the grid reflows around it.
  - Flip direction: the chevron uses the default float spring (no expressive overshoot); press-hold the leading/trailing half: inner corners morph via the Material split shape defaults.
  - Confirm the sort menu, tab-switch and category push still animate as before (`sort-menu.png`, `tab-switch.png`, `page-push.png`). Force-stop com.liftinghub when done.
  **Not this brief**: category detail/in-collection motion (its own search expansion, menu, chevron/split shapes; next pass); search auto-focus and results reveal; predictive/swipe back; sort-menu group shapes or press-position anchoring; reference loading/pull-to-refresh/artwork/reorder animations that have no LiftingHub counterpart; shell topbar/nav/menu changes; changing job-034 geometry/tokens; new strings, data, or dependencies.
- [x] Keep the reference's cover spring in the library Grid/List transition and remove the card surfaces that hide it: make category and exercise list rows transparent and flush at the page margin while preserving the shared placeholder cover. → 036-library-cover-spring
  **What the reference does.** On the live 14.1.0 reference at 5× animator scale the library switch moves the cover. The orange "Downloaded" cover starts full grid size at (392..689 × 682..981) at 0ms, passes through (332..601 × 702..971) at ~26ms, (202..405 × 744..949) at ~68ms and (124..289 × 770..935) at ~106ms, reaches its 48dp list box (42..167 × 796..921) at ~200ms and settles afterward; the old 130ms `grid-list.png` strip ends before the cover finishes. Source: `SharedTransitionLayout` around `AnimatedContent(targetState = currentLayout, fadeIn(defaultEffectsSpec()) togetherWith fadeOut(fastEffectsSpec()))`, with artwork tagged `Modifier.sharedElement(rememberSharedContentState(key), this@AnimatedContent, boundsTransform = BoundsTransform { _, _ -> motionScheme.defaultSpatialSpec<Rect>() })` in both `GridCard` and `ListCard` (`LibraryContent.kt:433-456,545,616`; `YTItemCards.kt:1083,1149`), so covers visibly travel and scale on the default spatial spring while both complete layouts (header included) cross-fade; the incoming layout starts from the outgoing `LazyGridState` first visible index/offset and the outgoing blocks input (`LibraryContent.kt:433-490`). Live list rows are transparent and flush at the 16dp page margin: `LibraryItem`'s list branch renders `ListCard` (`LibraryContent.kt:1077-1105`; `YTItemCards.kt:1124`), a plain `Row` with a 48dp thumbnail at 16dp and a 12dp gap to the title at 76dp, no `Surface` fill, and no inner horizontal inset; titles and icons sit on the page colour. Our existing 64dp row height, 48dp thumbnail and 12dp gap stay; only the card is removed.
  **Ours and DESIGN.** `LiftsScreen.kt:246-265,338-385` already implements the shared cover with `SharedTransitionLayout`, `coverModifier = sharedElement(rememberSharedContentState(key), this@AnimatedContent, boundsTransform = coverBounds)` where `coverBounds` returns `AppMotion.defaultSpatialSpec<Rect>()`, and the recorded 035 build moves the placeholder cover from tile to row and back on the same default spring; keep that wiring, the keys, fade specs, header, copied scroll and input block. The transition reads flat and springless because `LibraryRow` (`LiftsScreen.kt:1063-1136`) and `ExerciseCategoryScreen.ExerciseRow` (`ExerciseCategoryScreen.kt:635-684`) are `Surface(shape = RoundedCornerShape(AppCorners.small), color = MaterialTheme.colorScheme.surfaceContainer)` cards with `.padding(horizontal = Spacing.sm)` inside; the shared cover (a `surfaceContainerHigh` placeholder) has almost no contrast against those cards as it travels, and large row cards fade in over the motion. Drop the `Surface`, its shape and colour and the 16dp inner row padding so the rows are transparent and content starts at the library's 16dp page margin (thumbnail x=16dp, title x=76dp); keep the 64dp height, 48dp `surfaceContainerHigh` thumbnail at 12dp radius, 12dp gap, title/supporting styles, 40dp dead three-dot, row gap, click/haptic behaviour and touch targets. Update the KDocs from card row to DESIGN §10.1's list row. DESIGN.md is updated by this handoff: §10.1 primitive 1 is a transparent List row with no container/fill/radius and no extra inner horizontal inset; §11 says list rows are those transparent rows and Library motion keeps the shared cover on the default spatial spring, with both layouts fading and the cover outlasting the fade.
  **Wiring.** Do not touch `LiftsScreen`'s `SharedTransitionLayout`, `sharedCover`, `coverBounds`, `AnimatedContent` transitionSpec, item keys, scroll-copy or `blockInput`; they are correct and must remain. Remove the `Surface` wrapper and inner `padding(horizontal = Spacing.sm)` in `LibraryRow` and `ExerciseCategoryScreen.ExerciseRow`; change comments only. No state, callbacks, strings, previews states or other detail components change. Tokens stay in the theme; no raw dp/colour.
  **Strings.** None; do not edit `strings.xml` or the content descriptions.
  **Tests.** Keep the existing `LiftsScreenTest` switch tests (`the Grid List switch keeps the scroll position`, `the outgoing layout is blocked while the Grid List switch runs`, `the search slot replays its enter when the switch composes it open`) and the 64dp + 8dp list pitch assertion green. Extend the List-view pixel coverage with the existing `pixels()`/`paintedBounds` helpers: capture after switching to List and assert an empty point inside a category row matches page `surface` (not `surfaceContainer`), the 48dp thumbnail still paints `surfaceContainerHigh`, and the row title starts 76dp from the screen edge (16 + 48 + 12). Mirror for an exercise row in `ExerciseCategoryScreenTest`. Do not add an animation-timing unit test; judge the shared-cover spring from device frames. Do not weaken an existing test.
  **Previews.** Existing `Library list light/dark`, category, exercise and search previews and `ExerciseCategoryScreen` detail previews render the transparent flush rows; verify them and keep the preview set (no new state or preview needed).
  **On the device**, with the emulator attached: build/install the debug APK, open Exercises, select Categories then List and Exercises then List; confirm no card surface and the title starts 76dp from the screen edge with the thumbnail at the 16dp margin. Open a category and verify its exercise rows are transparent too. Record Grid→List and List→Grid at 5× and compare with the installed 14.1.0 reference (dismiss its "Not now" update dialog if it opens; its Library is the same layout): the cover must travel and scale on the spring while both layouts cross-fade and list rows appear at their final bounds, with no card overlays. Check a scrolled switch retains position and blocks the outgoing layout. Force-stop com.liftinghub and com.metrolist.music, and restore `animator_duration_scale`.
  **Not this brief**: changing the shared-cover motion, keys, `BoundsTransform`, fade specs or `SharedTransitionLayout`; the 64dp list-row height, 48dp thumbnail size/radius, 12dp gap or 8dp list gap; grid geometry/radii; the 16dp outer page margin; header, pill, search, sort menu/chevron, split button, segmented toggle, tab/route/theme motion; category-detail top bar, giant art, info card, controls, state, sort/search; actual artwork, fonts, strings, persistence, new dependencies, build files or manifest.
- [x] Open the category detail from the exercise tab with the reference's shared-cover transition: the tapped category's tile or row cover becomes the detail's giant cover on the default spatial spring, with its corner radius morphing, while the page keeps its existing 0.96 push. → 037-category-cover-open-transition
  **What the reference does.** The reference's item-cover opening is its expressive album artwork transition. An album card's cover (`AlbumArtworkRole.Card`, `AlbumArtworkTransition.kt:36-54`) and the album detail header's art (`AlbumArtworkRole.Header`, `AlbumComponents.kt:64-65,112-121`) share one element keyed by album and source token (`AlbumArtworkTransition.kt:72-75`); `albumArtworkTransition` registers `sharedElement(rememberSharedContentState(key), visibility, boundsTransform = BoundsTransform { _, _ -> MotionScheme.expressive().defaultSpatialSpec<Rect>() })` on the nav-level shared scope (`AlbumArtworkTransition.kt:127-193`, `ExpressiveNavigation.kt:59-76`, scope at `MetrolistApp.kt:1748`) and animates the corner radius on `defaultSpatialSpec<Dp>()` between the two roles' radii (`AlbumArtworkTransition.kt:171-192`: card art 12dp at `YTItemCards.kt:505-555,782-825`, phone album header 28dp at `CollectionHeader.kt:81`), with an overlay clip that keeps the travelling art inside the source's visible bounds (`AlbumArtworkTransition.kt:93-123`). It is enabled only by `NavigationPattern.Expressive`, which the reference gives to an album destination opened from a source other than the Library, Downloads, AutoPlaylist and an `LP*` playlist (`NavigationPattern.kt:5-16`, `AlbumArtworkTransition.kt:57-68`); the page transition for an album destination stays the default 0.96 scale + fade because `pagePattern` returns `Default` for albums (`NavigationContainer.kt:49-52`), so the cover is what moves while the page cross-fades. Reference paths are under `/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/shared/src/commonMain/kotlin/com/metrolist/shared/ui/` and `/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/androidApp/src/main/kotlin/com/metrolist/android/ui/`. On the 14.1.0 reference at `animator_duration_scale` 5, opening the Bad Religion album from Search ("true north" → Albums) leaves the detail's header cover at its final 16dp-margin 1:1 bounds and essentially full opacity on the first transition frame (its area differs from the settled frame by 8.5/255 mean, against 108 before the tap) while the rest of the detail fades in, and the outgoing row's cover is gone; opening the same album from the Library instead fades the cover with the page. The reference's Library→playlist/album push is the plain page push (`design/reference/motion/page-push.png`, 181ms), which our shell already follows. Its track rows play instead of opening a page (`MobileApp.kt:727-734`, `MobileLibrary.kt:843-850`), so it has no exercise opening.
  **Ours and DESIGN.** `LiftsScreen.kt:249-283` wraps only the Grid/List switch in its own `SharedTransitionLayout` and `AnimatedContent`; the category cover placeholder uses that local scope's `sharedCover("cover-category-${name}")` on the tile and row (`LiftsScreen.kt:259-264,361-385,1001-1135`), and the category detail's giant 1:1 cover is a plain `Surface` at `AppCorners.large` (28dp) in `ExerciseCategoryScreen.kt:196-235`, with nothing shared. The page is pushed by the shell's `AnimatedContent` with `PageTransitionScale = 0.96f` (`LiftingShell.kt:386-406,625`); the library's local shared cover leaves composition at the page switch, so the detail opens with only the cross-fade. DESIGN §6.2 and §12's gate tell 6 already require a container transform from a row to its detail (job 033 deferred it). This handoff adds the measured rule: §6.1 gets a `Library cover → detail hero` row on `motionScheme.defaultSpatialSpec()` for bounds and radius; §11's `Library motion` and `Detail` say the category's cover is the shared element, growing from the tile's 24dp or row's 12dp placeholder into the detail's 28dp placeholder on the default spatial spec, above the page fade, and returning on pop. Use only the existing tokens (`Metrics.tileRadius` 24, `Metrics.thumbnailRadius` 12, `AppCorners.large` 28, `AppMotion.defaultSpatialSpec`), no new duration, curve or dependency; the page push stays 0.96 + fade as the reference's `pagePattern` keeps album pushes Default.
  **Wiring.** `LiftingShell.kt:386-406`: wrap the page `AnimatedContent` in a shell-level `SharedTransitionLayout` and expose the page transition's `AnimatedVisibilityScope` to its content (a composition local suffices), so both the library page and the category route register the shared element; the shell's top bar, nav bar, `bottomInset` animation, route stack (`:443,535`) and the page `transitionSpec` stay unchanged. `LiftsScreen.kt`: the category tile and row's cover placeholder (the `coverModifier` on `LibraryTile`/`LibraryRow`) gets a second, shell-scoped shared element keyed per category in addition to the existing local Grid/List cover; exercise covers stay on the local cover only, since exercise taps are dead and there is no exercise destination. `ExerciseCategoryScreen.kt`: the giant cover in `CategoryHeader` gets the matching shell-scoped shared element and the radius morph; the key must match the tile's and the row's. The reference animates from the counterpart role's radius, so record the source's radius (24 from a tile, 12 from a row) under the key, animate from it to the detail's 28 and reverse on pop; bounds use `BoundsTransform { _, _ -> AppMotion.defaultSpatialSpec<Rect>() }`, the radius `AppMotion.defaultSpatialSpec<Dp>()`, with a viewport/source-bounds clip on the overlay. Do not change the category detail's layout, its sort/search state, the library state/saver, or the local Grid/List shared cover's keys, scroll copy, input block and fade specs.
  **Strings.** None.
  **Tests.** No animation-timing unit test: the shared transition is visual and the right check is device frames. Keep `LiftsScreenTest`'s Grid/List shared-cover, scroll-copy and input-block tests, `ExerciseCategoryScreenTest` and the shell's route/state tests green; if a non-brittle assertion fits, keep the existing Robolectric one that a category tile/row opens the detail and back restores the library's pill, sort, view and query. Do not assert shared-element bounds or spring timing.
  **Previews.** No new state and no new preview: the existing library and category-detail previews render the same layouts; the shared cover is motion only.
  **On the device**, with the emulator attached: build/install the debug APK, save `animator_duration_scale` and set it to 5 for the recording, open Exercises, stay on Categories, tap a category tile and record frames; back, switch to List and tap a category row and record; then compare with the 14.1.0 reference on the emulator opened from Search (`true north` → Albums → Bad Religion) at the same scale (dismiss the reference's update prompt with "Not now" if it shows). The cover must start at the tapped tile (or the 48dp row thumbnail), travel and scale into the detail's giant cover on the default spatial spring while the page cross-fades at 0.96, stay fully opaque above the fade, morph its corner radius 24→28 from a tile or 12→28 from a row, leave no copy at the old place, and return on back; the Grid/List shared cover must still run. Force-stop `com.liftinghub` and `com.metrolist.music`, restore `animator_duration_scale` to its previous value (delete it when it was null) and verify.
  **Not this brief**: exercise tap navigation or an exercise detail (the reference's tracks play rather than open, and our exercise taps stay dead); the page push's 0.96 scale/fade, the shell's top bar, nav bar or `bottomInset`; the local Grid/List shared cover, its keys, scroll copy, input block or fade specs; the reference's carousel mask handling; the category detail's 28dp art, layout, search/sort or dead dots; actual artwork; strings, data, persistence, predictive back, dependencies, build files or any DESIGN change beyond the §6.1 and §11 additions above.
- [x] Fix the library category covers during the Grid/List switch: the switch alone holds the covers at the outgoing layout's size for the whole shared-cover spring (48dp circles in Grid, 114dp covers in List) and snaps them at the end instead of morphing between tile and row. → 038-fix-category-cover-switch
  **What the video shows.** The follow-up (request 20261223-144819) says the user did nothing but enter the Exercises tab and switch from Grid to List and back; no category detail is opened to trigger it. The original clip (576×1296, 7.79 s, 382 frames extracted under `factory/jobs/backlog/20261223-134827/`) starts in the tail of a previous switch's shared-cover spring: at 0.000–0.110 s eight Grid tiles draw their covers about 68 px (≈48dp, the List thumbnail size) at the tile's top-left with the tile's 24dp radius — at the clip's scale (1080 px device width over 576, density 2.625) — so they read as circles, while the ninth tile, `Snatch`, keeps its full 160 px (≈114dp) cover; at 0.110 s every cover snaps to 160 px. The switch to List at 0.585 s draws every row's cover 160 px wide at the 48dp row position, merging the rows into one 161×866 px vertical pill at x 22–183, y 376–1242, until 1.378 s, when the covers snap to 48dp rounded squares. The switch back to Grid at 2.304 s repeats it: 48dp covers on the tiles until 3.087 s, then a snap to 114dp. So the cover sits at the incoming layout's position while its size stays at the outgoing layout's for the whole shared-cover spring (≈0.8 s after each switch), then snaps; the settled state is correct. Labels, tile/row positions and the controls stay put. The clip then opens the first category (~4.0 s), shows its detail and pops; that transition works and the Grid is correct afterwards. The clue is `Snatch`: in the List its row is below the fold, so it is the one category with no second cover carrying the shell key while both layouts are composed. No reference counterpart: the reference app has no exercise library or Grid/List placeholder switch, so this is an app regression and DESIGN §11 governs the library motion.
  **Ours and DESIGN.** DESIGN §11 Library motion requires the placeholder cover to be a `sharedElement` in both layouts, keyed by the item and with a `BoundsTransform` returning `defaultSpatialSpec<Rect>()`, so it visibly travels and scales from the grid tile to the row thumbnail and back on the default spatial spring, outlasting the fade; §11's category open shares the same cover into the detail. Job 037 put a second shared element on the same cover node the library's Grid/List shared element already uses: `categoryCover()` in `app/src/main/java/com/liftinghub/ui/navigation/LiftingShell.kt:260-314` registers `sharedElement(rememberSharedContentState("category-cover-$category"), visibility, boundsTransform = BoundsTransform { _, _ -> AppMotion.defaultSpatialSpec<Rect>() }, clipInOverlayDuringTransition = CoverOverlayClip)` and `LiftsScreen.kt:371-396` gives that same shell key to the category tile and the category row, alongside the local `sharedCover("cover-category-${category.name}")` (`LiftsScreen.kt:261-267`). Both layouts stay composed for the Grid/List `AnimatedContent` (`LiftsScreen.kt:251-282`), so while the shared-cover spring runs the tile and the row both carry the shell key for the same category; job 037's spec assumption 2 said that coexistence "never shows", but the clip shows the cover holding the outgoing layout's size until the spring ends. Job 037's switch frames are from 12:06, and `categoryCover()` was committed at 12:20; its round-2 device check at 13:15 covered open/pop only, so the switch was not re-verified. DESIGN §11 already specifies both behaviours and needs no change; the fix is to keep the two from conflicting. The existing local `cover-category-…` element, its `BoundsTransform`, fade specs, scroll copy and `blockInput` stay; the detail's key, radius record, radius morph and overlay clip stay.
  **Wiring.** `LiftsScreen.kt`: the category covers must not put the shell-scoped `categoryCover` element on two live nodes at once while the local `AnimatedContent` over `state.grid` is running — the plain Grid/List switch, with no category detail open. Either register the shell element only for the layout the state points at (the outgoing layout's copy drops it), or register it only while the local transition is settled (both layouts drop it during the crossfade); the settled node keeps both shared elements as today, and the cover must visibly scale and travel again. The detail side (`ExerciseCategoryScreen.kt:211-240`) is unchanged. Do not change the keys' meaning, the two `SharedTransitionLayout` scopes, `SharedCoverState`/`CoverOverlayClip`, the page `AnimatedContent`, the route stack, `LiftingShell`'s page transition, `ExerciseCategoryScreen`'s layout, the library state/saver, `LibraryTile`/`LibraryRow` metrics or the exercise covers (exercise covers keep the local element only).
  **Strings.** None.
  **Tests.** No new animation or shared-element bounds test: Compose's shared-element rendering is not observable in the Robolectric suite, and the right check is the device. Keep `LiftsScreenTest`'s Grid/List shared-cover, scroll-copy and input-block cases, `ExerciseCategoryScreenTest` and the shell's route/state tests green; do not assert shared-element bounds or spring timing.
  **Previews.** No new state or preview; the existing library (Categories, List) and category-detail previews must render unchanged at rest.
  **On the device**, with the emulator attached: build and install the current main debug APK; the installed 0.1.0 build (last updated 13:15:05) already contains both the `category-cover-` and `cover-category-` keys (job 037's round-2 build), and the previous switch check compared settled screenshots only, so check it frame by frame. Open Exercises, Categories, and record the plain Grid→List→Grid switch at `animator_duration_scale` 5 (or screenrecord and extract the frames): while the spring runs the covers must scale and travel from the 114dp tile to the 48dp row and back, not hold the source size; after each switch the covers must rest at their own size (1:1 at `Metrics.tileRadius` in Grid, 48dp at `Metrics.thumbnailRadius` in List) with no overlap, including the `Snatch` tile and row. Then open a category and pop to confirm the detail cover still travels 24/12→28 and back, and switch again while scrolled. The user's clip is the acceptance for the switch; judge it frame by frame, not from settled screenshots. Force-stop `com.liftinghub` and `com.metrolist.music`, restore `animator_duration_scale` to its previous value (delete it when it was null) and verify.
  **Not this brief**: changing the shared-cover keys, the shell `SharedTransitionLayout`/visibility scopes, `SharedCoverState`, the overlay clip or the page transition; the local Grid/List shared cover's keys, `BoundsTransform`, fade specs, scroll copy or input block; the detail's layout, 28dp cover, radius morph, sort/search or dead rows; category or exercise covers getting new keys; the library state/saver; DESIGN, strings, dependencies, build files, manifest or new previews/tests.
- [ ] Make the category detail's opening mirror its closing: the cover has to grow from the tapped tile or row into the 28dp giant cover from the first frame, instead of appearing at the big cover with the opening's early frames skipped.
  **What the user sees.** The follow-up (request 20261223-232607) reports the category detail's push: the pop is perfect — the detail's giant square shrinks back into the category's tile or row — but the push is not its reverse. It "is kind of like it skips a few frames", and instead of the small cover morphing into the big one gradually, it starts with the big square at once. No attachment came with the request, so the user's sentence is the only record of the defect. No reference counterpart for this push-cover growth: the reference's album artwork transition shares one cover between its card and header (`/home/roberto/Android/LiftingHub/.scratch/metrolist-repo/shared/src/commonMain/kotlin/com/metrolist/shared/ui/navigation/AlbumArtworkTransition.kt:127-193`), but its 14.1.0 open was measured (job 037, `factory/jobs/037-category-cover-open-transition/shot-device-18-ref-open-003.png`) with the album header art already at its final 1:1 bounds while the search results were still visible; the reference's open does not grow from the row. The app's push is DESIGN §11's deliberate difference, and the pop already follows it.
  **Ours and DESIGN.** DESIGN §11 (`DESIGN.md:418-421`) requires the category cover to be a shared element that grows from the tile's 24dp or row's 12dp placeholder into the detail's 28dp giant cover on the default spatial spec for both bounds and corner radius, drawn above the page fade, and to return on pop; §6.1's `Library cover → detail hero` row (`DESIGN.md:237`) already names the same spec, so DESIGN needs no change. The app wires this already: `categoryCover()` in `app/src/main/java/com/liftinghub/ui/navigation/LiftingShell.kt:260-314` records each side's resting radius in a `DisposableEffect`, animates the radius on the visibility transition with `AppMotion.defaultSpatialSpec<Dp>()`, registers `sharedElement(rememberSharedContentState("category-cover-$category"), visibility, boundsTransform = BoundsTransform { _, _ -> AppMotion.defaultSpatialSpec<Rect>() }, clipInOverlayDuringTransition = CoverOverlayClip)` and clips the body with the animated radius; the shell page `SharedTransitionLayout` and `AnimatedContent` (`LiftingShell.kt:553-584`) provide the shared-transition and visibility scopes (plus the cover state) to the pages; the library's category tile and row (`app/src/main/java/com/liftinghub/ui/screens/LiftsScreen.kt:372-404`) and the detail's giant cover (`app/src/main/java/com/liftinghub/ui/screens/ExerciseCategoryScreen.kt:211-240`) call it with the matching key. Job 037's round-1 `shot-device-20-grid-fine-006/011/021/041.png` and job 038's 5× captures `factory/jobs/038-fix-category-cover-switch/round-1/open-grid-clean/` and `open-list-clean/` show the cover leaving the tile/row and growing on the emulator, so the wiring works in those frames; but they are 5× captures and the saved frames sample every other frame, so they do not prove the push's first frames at normal speed. The pop's shared element target is the library's small cover, the push's is the detail's big cover, and the push composes the detail page for the first time — so a start-of-push defect reads as the big square immediately, where the same defect on the pop would read as its end state. Reproduce at `animator_duration_scale` 1 with every frame before changing anything: either the entering detail cover draws in place before the shared-element match/overlay is active, or the push's first composition drops frames and the same default spatial spring is already advanced when it first draws.
  **Wiring.** The fix belongs in the push's start only; the pop is the target motion and must stay. Read the path above and decide from the 1× frames which of the two starts is happening, then make the push draw the cover at the tapped tile/row on its first visible frame and reach the detail's 28dp cover on the default spatial spring, drawn above the 0.96-fading page, settling at the settled detail's bounds. If the detail's first composition is the cost, reduce that work without changing the transition specs; if the first frame draws the entering cover in place, make that cover wait for the shared-element match/overlay instead of drawing in place. Do not change `categoryCover()`'s key/roles/radius animation/overlay clip, the two `SharedTransitionLayout` scopes, the shell page `AnimatedContent`/transition or `PageTransitionScale`, the Grid/List shared cover and its keys/fade specs/scroll copy/input block, the route stack, the library state/saver, the library or detail layout and metrics, or the exercise covers.
  **Strings.** None.
  **Tests.** No animation-timing or shared-element bounds test: the defect is the push's first frames and Compose's shared-element rendering is not observable in the Robolectric suite. Keep `LiftsScreenTest`'s Grid/List shared-cover, scroll-copy and input-block cases, `ExerciseCategoryScreenTest`, `LiftingShellTest` and the route-stack tests green; the category open/pop round-trip assertion stays as it is. Do not assert shared-element bounds or spring timing.
  **Previews.** No new state and no new preview: the existing library (Categories, List) and category-detail previews render the same resting layouts; the shared cover is motion only.
  **On the device**, with the emulator attached: build/install the debug APK, save `animator_duration_scale` and set it to 1, open Exercises on Categories, and record a Grid-tile open and a List-row open with every frame extracted from before the tap to settled (screenrecord), then pop and record the same; repeat at 5 to compare the slowed shape with the reference's shared-artwork motion. The push must show the cover at the tapped tile (or 48dp row thumbnail) on its first visible frame, travel and scale into the detail's 28dp giant cover on the default spatial spring above the 0.96-fading page — no big cover drawn in place at the start and no skipped start — and settle at the detail's 1:1 cover; the pop must still return it to the tile/row; the Grid/List switch must still morph. If the 1× frames show dropped frames rather than a wrong start, record the push's frame trace and fix the first-frame work, not the springs. The user's phone runs the debug dev APK; if the push only janks there, note it against the queued release-variant entry but do not change the motion here. Force-stop `com.liftinghub` and `com.metrolist.music`, restore `animator_duration_scale` to its previous value (delete it when it was null) and verify.
  **Not this brief**: the pop's shared cover (it is the target motion); the Grid/List shared cover, its keys, scroll copy, input block or fade specs; the page push's 0.96 scale/fade, the shell top bar, nav bar or `bottomInset`; the category detail's layout, 28dp art, sort/search, dead dots or rows; the library state/saver or tile/row metrics; category or exercise covers getting new keys; actual artwork; strings, data, persistence, predictive back, dependencies, build files, manifest, the dev-APK release-variant build (its own queued entry) or a DESIGN change.
- [ ] Build the rolling dev APK from the release variant, signed with the existing cached debug keystore, so the user's 120 Hz phone stops measuring its scroll on a debug build; keep all app code and motion.
  **What the reference does.** No reference counterpart: this changes how the rolling dev APK is built and signed, not a screen, motion or reference-parity behaviour. The reference's library motion and every app screen stay as they are.
  **Ours and DESIGN.** The user's answers to request 20261222-223530 report the lag on a phone running the rolling dev APK: fast scrolling misses 120 fps in both the grid and the list, in both Categories and Exercises, while slow scrolling is fine, and the motion must stay. The workflow builds and publishes a debug APK: `.github/workflows/dev-apk.yml:53-58` runs `:app:assembleDebug :app:testDebugUnitTest` and copies `app-debug.apk` to `liftinghub-dev.apk`, and its header comment at lines 3-5 calls it the newest debug APK. That APK is `android:debuggable` and includes `debugImplementation("androidx.compose.ui:ui-tooling")` (`app/build.gradle.kts:66`); the app's only build-type UI, the Info chip at `InfoScreen.kt:72-76`, shows Debug from `FLAG_DEBUGGABLE`. The app already defines a `release` build type with `isMinifyEnabled = false` and no signing config (`app/build.gradle.kts:23-31`). The smallest change that keeps every motion the user asked for is to publish the rolling APK from that release variant instead: no debuggable flag, no Compose tooling, and no app-code, DESIGN, theme, layout or string change. The release output is unsigned; sign it with the same cached `.android-home/debug.keystore` the current dev APK uses (cache key `android-debug-keystore-v1`), not a new key: the certificate must not change so the user's existing dev install updates in place. Keep the cache key and path exactly, and sign the unsigned release output inside the workflow rather than adding a Gradle signing config; AGENTS forbids touching the signing config.
  **Wiring.** Only `.github/workflows/dev-apk.yml` changes: keep the `:app:assembleDebug :app:testDebugUnitTest` build (the tests and the debug keystore cache still need it), add `:app:assembleRelease`, sign the unsigned release output with the cached debug keystore, and copy that signed APK to `liftinghub-dev.apk`. Keep the cache path/key `.android-home/debug.keystore` / `android-debug-keystore-v1`, the `dev-latest` tag move, the single `Dev build` prerelease, the `liftinghub-dev.apk` asset name and its stable download URL, the existing `versionName`/`versionCode`, the app's update-feed digest rule and the release variant's `isMinifyEnabled = false`. Update the workflow's "newest debug APK" comment and the step names to say release-built; no app source, manifest, build types, signingConfig, dependency pin, tests or strings change.
  **Strings.** None. The Info chip will read `Release` through the existing `info_build_release` string because `FLAG_DEBUGGABLE` is false; do not edit `InfoScreen.kt` or add a "Dev" label.
  **Tests.** No new unit test: this is a build-type and packaging change. Keep `factory/checks.sh` (`:app:assembleDebug`, `:app:lintDebug`, `:app:testDebugUnitTest`) green and run `./gradlew :app:assembleRelease` as an extra compile check; do not add release to the gate. Verify the sign-and-install path locally: build the debug APK, build the release APK, sign the release output with the same debug keystore, and `adb install -r` it over the debug install; it must replace the package without uninstalling, launch, be non-debuggable and show Release in Info. That local sequence succeeded in this request; the CI must retain its cached keystore so the published certificate stays the one the installed dev APK already trusts. Do not add an animation-timing test.
  **Previews.** None: no composable, state, string or resource changes; the existing Info previews cover the Debug and Release chips.
  **On the device**, with the emulator attached: install the debug APK and confirm Info shows Debug; build `:app:assembleRelease`, sign it with the local debug keystore, install it with `adb install -r` over the debug build and confirm the replacement, launch and Release chip; reinstall the debug APK and force-stop `com.liftinghub`; force-stop `com.metrolist.music` if the reference was used; restore `animator_duration_scale` to its previous value if it was changed. The emulator is SwiftShader and cannot verify 120 fps; the user's 120 Hz phone is the acceptance on the next rolling dev APK, so the PR must tell the user to retest it.
  **Not this brief**: any app code, UI, motion or DESIGN change (the user requires the shared-cover spring, per-item `animateItem` glide and every other motion to stay); the library's scroll path, shared elements, keys, timing or theme; strings, `InfoScreen.kt` or the Info chip's label logic; R8/minification, a new signing key, a Gradle signingConfig, removing `ui-tooling` from the debug variant, or changing the debug build/previews/checks; `versionCode`/`versionName`; the dev tag, release name, asset name, stable URL or prerelease flag; the update feed or digest logic; a stable-release channel; new dependencies, permissions or manifest entries. If the user's phone still misses 120 fps on the release-built dev APK, that is a separate scroll-path entry; do not trade the motion here.
- [ ] Persist the training session so a cold start restores it: the logged lifts and their set counts. Store it in app-internal storage with the Android framework and the Kotlin standard library only, no new dependency; persist on every change so a process death loses nothing.
- [ ] Record reps and weight for each set instead of only counting sets, and include them in what is persisted and restored.
- [ ] Add a History screen listing saved training days newest first; opening a day shows the lifts and sets logged on it.
- [ ] Add a Stats screen with a period selector (1 week, 1 month, 3 months) and an overview of sessions, sets and total tonnage for the selected period. It is reached from the profile sheet's inert "Statistics" row: wire that row to open it.
- [ ] Add a training-consistency heatmap to Stats: weeks across, weekdays down, each day shaded by the sets logged that day, with a less-to-more legend. Draw it with Compose, no charting library.
- [ ] Add training-habits charts to Stats: the distribution of sets by hour of day and by weekday, with the peak hour or day called out above the chart. Draw them with Compose, no charting library.
