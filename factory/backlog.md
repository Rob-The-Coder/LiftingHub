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
- [x] Make the profile card float like the reference instead of rising from the bottom edge. The → 013-profile-card-float
  reference is not a bottom sheet: its phone path, `AccountPopupDialog` in the reference's
  `shared/ui/components/`, is a `Dialog` holding a centred card, and on
  design/reference/metrolist-profile-sheet.png at 1080px wide and 2.625 density that card measures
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
  design/reference/metrolist-profile-sheet.png using the same measurements this brief was written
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
  apart; compare with the same recording of design/reference/Metrolist-izzy.apk. Then
  `settings delete global animator_duration_scale` and force-stop com.liftinghub and
  com.metrolist.music.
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
  Geometry, from `design/reference/metrolist-settings.png` and `-settings-more.png` at 1080px and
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
  and the Appearance row. Measured on `design/reference/metrolist-settings.png`: the search field is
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
  x 32dp, measured 189px x 84px in `design/reference/metrolist-appearance-menu.png`) filled with that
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
  (`design/reference/metrolist-about.png`). A chip is a `Surface` at `Metrics.infoChipHeight` (32dp),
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
  `design/reference/metrolist-settings.png`, both 1080px at 2.625 density: the label's ink box is
  143 x 28px at x 45px in both and all nine of its glyph heights agree (cap `I` 26, ascender `f` 28,
  x-height 20), the row title agrees (233px wide, cap-to-descender 39), the description agrees
  (`bodyMedium`: cap `T` 27, x-height 20), and so do the 189px = 72dp card and the 42px = 16dp gap
  from the label's ink to the card's top edge. So retune nothing about the type. What the reference
  has there, measured on `metrolist-settings.png`: the field spans the row cards' 16dp page margins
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
  reference's field scrolls away with the list — `metrolist-settings-more.png` has it gone — and it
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
  link row and its lower sections. Measured on `design/reference/metrolist-about.png` at 1080px and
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
  `design/reference/metrolist-about.png` leaves 1220..1261 blank under the same card, 42px = 16dp,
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
- [ ] Close the last differences in the Info hero and the link card under it. Job 021 fixed the
  column's seams; what is left sits inside the hero's chip band and in the link card's height, and
  the first of them is the whole of the card's 9px error. Measured in a 1080px capture at 2.625
  against `design/reference/metrolist-about.png`, whose hero card spans 520..1219 = 700px, and
  against our own preview, where it spans 376..1085 = 709px.
  **The gap under the app's name.** The reference's `AppHeaderCard`, in `AboutScreen.kt`, spaces the
  name from its chips with `Spacer(Modifier.height(12.dp))`; `HeroCard` uses `Spacing.sm` (16dp),
  which is 42px against the reference's 31.5px. Every other band already matches — 74px = 28dp above
  the mark, the 294px = 112dp mark, 42px = 16dp between mark and name, the 99px name box, 74px below
  the chips — so 709 - 10.5 answers for the reference's 700.
  **The chips sit 4dp apart, not 16dp.** The same header puts its badges in a `FlowRow` with
  `Arrangement.spacedBy(4.dp)`, 10.5px, where `HeroCard` uses `Spacing.sm` and paints its two pills
  42px apart. Add `Metrics.heroChipGap` = 4dp beside the other Info metrics — 4dp sits below
  `Spacing.xs` (8dp) and must not become a step — and leave the pills' 32dp height and their
  `surfaceContainerHigh` fill alone: the reference tints its build badge `secondaryContainer`, and
  DESIGN §11 admits no third accent region on that page.
  **The link card is 86dp, once.** The reference pins `height(86.dp)` = 225.75px; ours is
  `heightIn(min = Metrics.infoLinkMinHeight)`, which an icon, a label and the padding grow to 232px =
  88dp. Replace the minimum with `Metrics.infoLinkHeight` = 86dp, centre the glyph and the label in
  it, and keep the 2dp seam between link cards. 86dp is not a `Spacing` step either.
  **Tests**, in `InfoScreenTest` beside the 37dp and 16dp ones: the hero card's height is 267dp; the
  name's box bottom to the chip row's top is 12dp; the gap between the two pills is 4dp, found by
  scanning the chip row's centre line for runs of `surfaceContainerHigh`; the GitHub card's semantics
  bounds are 86dp tall. **Previews**: the screen's light and dark pair already shows the hero and the
  link card and no state is added. **On the device**, with an emulator attached: open Info through
  Profile, Settings, Info and read the hero card at 700px, the chips 85px tall and about 10px apart,
  and the link card at 225px in a 1080px capture; force-stop com.liftinghub when done. **DESIGN §11**
  gains the 12dp under the name and the 4dp between the chips, replacing the "16dp under it" and
  "16dp apart" it states today. No new dependency, string, duration or curve.
- [ ] Start the Appearance screen's sections where the reference does, 96px under the page title's
  ink where `AppearanceScreen` leaves 72px. The screen's scrolling `Column` takes
  `.padding(top = Spacing.md)` (24dp) under `DetailHeader`, and a header that ends flush at the
  title's box leaves 24px of descender slack below the ink, so 63px of padding reads as 72px. The
  reference paints the same title in a large app bar that keeps room under it and then pads its
  content 16dp more, exactly as it does on About, and lands 96px. Measured in 1080px captures at
  2.625: there the title's ink runs 332..419 and the "Theme" label's 516..544, with 420..515 blank,
  96px; here 188..275 and 348..376, with 276..347 blank, 72px. The rest of that screen already
  matches and must not move: the Theme mode row is 189px = 72dp in both, its title ink starts at
  x 85 in both, its value and chevron end at x 912 and 981 against 910 and 979, and the label sits
  40px above the row in both.
  **The number.** Info solved the same offset with `Metrics.heroCardTop` = 37dp; Appearance needs
  about 33dp (86px) rather than 37dp, because what follows the gap here is a section label whose ink
  starts some 9px inside its box, where the Info hero card's top edge is its own box. Land the ink at
  96px rather than a round padding, and say in the token's comment which measurement it reproduces.
  **Tests**, in the Appearance screen's Robolectric suite: the "Theme" label's box top minus the
  header title's box bottom is 33dp within 0.75dp, and the row's own 72dp height stays pinned so the
  gap cannot be paid for out of the row. **Previews**: the screen's light and dark pair already shows
  it and no state is added. **On the device**: open Appearance through Profile, Settings, Appearance
  and read the "Theme" label's ink 96px under the title's ink in a 1080px capture; force-stop
  com.liftinghub when done. **DESIGN §11** gains the number beside the Info screen's 37dp. No new
  dependency, string, duration or curve.
- [ ] Bring the theme menu in line with the reference's: 8dp swatch corners, 14sp labels and a 44dp
  selected row. `AppearanceScreen`'s `ThemeModeMenuItem` paints the swatch
  `.size(Metrics.menuSwatchWidth, Metrics.menuSwatchHeight).background(colour, AppShapes.extraSmall)`
  — 72 x 32dp on a 16dp corner, which on a 32dp-tall box is a pill — and sets its label `bodyLarge`
  (16sp) inside a `CircleShape` row. The reference's `ThemeModePreview`, in
  `SettingsFeatureControls.kt`, is a `Row` of `width(72.dp).height(32.dp)` clipped to
  `RoundedCornerShape(8.dp)`:
  the same 72 x 32dp on an 8dp corner, so it reads as a soft rectangle of colour. Measured in 1080px
  captures: the swatch is 187 x 84px here and 189 x 84px there, but its first painted row spans 105px
  here against 147px there. The label's ink is 41px tall and 95px wide here — "Light" — against 36px
  and 79px there, a `bodyLarge` against the reference's 14sp, and it is what widens the menu to 484px
  against 469px. The selected row's capsule is 126px = 48dp tall, inset 8dp, against 117px = 44.6dp
  inset 4.2dp there. The item pitch already matches, 148px against 149px.
  **The one exception to DESIGN §3.** Its floor is 16dp and says no 8dp corner exists in this app.
  The swatch earns the exception because its box is only 32dp tall, where the floor turns a rectangle
  into a pill: add `AppCorners.swatch` = 8dp with that reason in the comment and use it only here, so
  the floor still holds for every surface.
  **The change.** The swatch's corner at 8dp; the label a 14sp style — `labelLarge` — instead of
  `bodyLarge`; the selected row 44dp tall with its capsule inset 4dp. The menu narrows towards the
  reference's width once the label shrinks; do not force a width on it.
  **Not this pass.** The reference offers a fourth mode, `ThemeMode.PURE_BLACK` with a `Color.Black`
  swatch, and calls its follow-the-system mode "Auto"; this app has three modes by DESIGN and its own
  word for the third. Adding a mode or renaming a string is a product decision and neither belongs
  here.
  **Tests**, in the suite that already covers the menu: the swatch's first painted row spans 145px of
  its 187 (an 8dp corner, one row in), the label's box is 14sp, and the selected capsule is 44dp
  tall. **Previews**: `ThemeModeMenuLightPreview` and `ThemeModeMenuDarkPreview` already pin the menu
  and show the change. **On the device**: open Appearance, tap the Theme mode row, and compare the
  swatches and the labels against `design/reference/metrolist-appearance-menu.png`; force-stop
  com.liftinghub when done. No new dependency, string, duration or curve; the swatch shape is the
  only thing that touches DESIGN §3.
- [ ] Make the detail header collapse as its page scrolls, the second thing job 017's intake rescoped
  out. `DetailHeader` is today a fixed block — `Metrics.topBarHeight` (64dp) holding the back target
  plus `displaySmall`'s own 44dp title box, 108dp in all — so DESIGN §11's "The title is
  display-scale at rest and collapses into the bar as the list scrolls: 36sp/44 in a 108dp header,
  22sp/28 in the 64dp row the bar becomes" is unimplemented, and the one header carries the
  Appearance and Info routes too, so all three are affected. Nobody has seen it yet because a two-row
  hub does not scroll; it stays invisible until the hub grows, so the test below is what holds it.
  **Geometry**, from `design/reference/metrolist-settings-more.png` (fully collapsed, scrolled to the
  bottom) against `metrolist-settings.png` (at rest), 1080px, 2.625 density: at rest the header is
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
  56dp, against `metrolist-settings-more.png`.
- [ ] Persist the training session so a cold start restores it: the logged lifts and their set counts. Store it in app-internal storage with the Android framework and the Kotlin standard library only, no new dependency; persist on every change so a process death loses nothing.
- [ ] Record reps and weight for each set instead of only counting sets, and include them in what is persisted and restored.
- [ ] Add a History screen listing saved training days newest first; opening a day shows the lifts and sets logged on it.
- [ ] Add a Stats screen with a period selector (1 week, 1 month, 3 months) and an overview of sessions, sets and total tonnage for the selected period. It is reached from the profile sheet's inert "Statistics" row: wire that row to open it.
- [ ] Add a training-consistency heatmap to Stats: weeks across, weekdays down, each day shaded by the sets logged that day, with a less-to-more legend. Draw it with Compose, no charting library.
- [ ] Add training-habits charts to Stats: the distribution of sets by hour of day and by weekday, with the peak hour or day called out above the chart. Draw them with Compose, no charting library.
