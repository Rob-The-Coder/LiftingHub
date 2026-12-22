# DESIGN.md — the Expressive system for this app

Read before writing a screen. This file is the system, not a wish-list: every value here is
either a token you will copy into `ui/theme/`, or a rule you can check on a screenshot.

Derived from an audit of a reference app's Compose implementation — Kotlin Multiplatform, Material 3
Expressive — whose source and captures stay outside this repository. What is copied is the *system*:
colour model, shape scale, type scale, springs, component recipes, each verified against a capture
before it was written down. What is not copied is that app's media-first screen structure — build
your own screens on these primitives.

---

## 0. Build order (do not reorder)

1. `ui/theme/` — colour, type, shape, spacing, motion. No screens yet.
2. **The kitchen sink** — preview-only, not a route: every primitive in every state, dark and
   light, narrow and wide. This is the only place the system is judged in isolation.
3. The five primitives (§10). Nothing else is a component.
4. First screen, scored against the gate (§12).
5. Only then: further screens, each scored.

Writing screens before the sink is how a system becomes 27 amendments. A rule you cannot see
on a screenshot is a wish.

---

## 1. Stack and structure

- Kotlin + Jetpack Compose, `MaterialExpressiveTheme`, `@OptIn(ExperimentalMaterial3ExpressiveApi::class)`.
- Minimum `material3` that ships Expressive (`MotionScheme`, `ButtonDefaults.shapes`,
  `ToggleButton`, `LinearWavyProgressIndicator`). Pin it; this system depends on those APIs.
- Colour generation: `materialkolor` (`dynamicColorScheme`, `ColorSpec.SpecVersion.SPEC_2025`) or the
  platform dynamic scheme on Android 12+. One dependency, not a hand-written palette.
- One module, three style layers, no indirection:

```
ui/theme/Tokens.kt      // colour roles, shape, spacing, type, motion  — the only place numbers live
ui/components/          // the five primitives
ui/screens/             // screens compose primitives; they never invent sizes
```

- **A raw `dp`, `sp` or `Color` in a screen or component is a bug.** It comes from the theme.

---

## 2. Colour

### 2.1 Model

| Item | Value |
| --- | --- |
| Default seed | `#6750A4` |
| Fallback seed (nothing usable) | `#4285F4` |
| Material You | On by default: the palette follows the wallpaper on Android 12+; off generates from the Theme colour |
| Theme colour | Seed used while Material You is off, chosen in Appearance from six presets or a hex value; default `#6750A4` |
| Palette style default | `TonalSpot`, from 8: TonalSpot, Vibrant, Expressive, Rainbow, FruitSalad, Monochrome, Neutral, Content |
| Spec | `SPEC_2025`, contrast level 0.0 default, `0..1` from system contrast |
| Modes | light, dark, pure black (AMOLED) |

The scheme is **generated, never hand-written**. If the seed comes from user content, generate per
item and validate (§2.3).

With Material You on, Android 12+ reads the platform wallpaper scheme when the palette style is
`TonalSpot` and generates from the wallpaper's accent colour for every other style; below 12 it
generates from the default seed. With Material You off, the scheme generates from the Theme colour at
the chosen style on every API level. The Material You switch and the Palette style row sit in
Appearance on every API level, and the Theme colour row appears directly under the switch only while
Material You is off.

### 2.2 Role usage — decide once

| Need | Role |
| --- | --- |
| Page background | `surface` |
| Chrome: sheets, floating controls | `surfaceContainer` (the nav bar is unfilled, on `surface`) |
| Cards, sheet content | `surfaceContainerLow` / `surfaceContainerHigh` |
| Selection: active pill, its icon and label | `secondaryContainer` / `onSecondaryContainer` |
| Body text | `onSurface` |
| Secondary text, icons | `onSurfaceVariant` |
| The one accent region | `primaryContainer` / `onPrimaryContainer` — also the about screen's link row (§11) |
| The one accent control | `primary` / `onPrimary` |
| Badge, identity medallion | `primary` / `onPrimary` |
| Destructive | `error` / `errorContainer` |

**One accent region per screen, maximum.** A region is an area — a card plus its header, a band —
not a chip. A screen with three tinted chips has no accent; it has noise. An about screen carries
one, its link row, and nothing else tinted; its mark is a dark artwork tile, not a tinted region.

### 2.3 Legibility guard (port it, it is 30 lines)

Generate, then validate; on failure regenerate from the default seed.

| Check | Minimum contrast |
| --- | --- |
| `onSurface` / `surface`, `onBackground` / `background`, `onSurface` / `surfaceContainerHighest` | 4.0 |
| `onPrimary` / `primary`, `onPrimaryContainer` / `primaryContainer`, `onSecondaryContainer` / `secondaryContainer` | 4.0 |
| `onSurfaceVariant` / `surface`, `primary` / `surface` | 2.5 (controls, not text) |

Plus: dark mode must satisfy `surface.luminance < onSurface.luminance`, and every role must be
opaque and finite.

### 2.4 Pure black

Force these to `#000000`: `surface`, `background`, `surfaceDim`, `surfaceBright`, all five
`surfaceContainer*`, `surfaceVariant`. Text and accents unchanged. **Consequence: the surface
tiers collapse, so separation must come from shape, scrim and blur — design for that case.**

---

## 3. Shape

```kotlin
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(16.dp),
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)
```

**The floor is 16dp.** Nothing in this app has a 4 or 6dp corner, and the radii below the floor are
named in the table below, never invented at a call site. That single rule does more for the
Expressive read than any animation.

The theme menu's colour swatch is the one surface that needed a new name: `AppCorners.swatch`, 8dp,
because its box is 72×32dp and a 16dp corner there turns a rectangle into a pill; the reference clips
its swatches at 8dp too. It is used in that one place, and the floor still governs every surface.

| Element | Radius |
| --- | --- |
| Card, grid tile | 20 |
| Album/hero art in a card | 24 |
| Player art (if you have one) | 28 |
| Bottom sheet (top corners) | 32 |
| Dialog | 28 |
| Menu surface / group / item | 28 / 20 / 8 (item only) |
| The theme menu's colour swatch | 8 (`AppCorners.swatch`, named above) |
| Thumbnail in a list row | 12 (the one exception: it must not read as a button) |
| Nav bar selection capsule, its icon | full |

**Concentric nesting:** inner radius ≈ outer radius − the padding between them, floored at 12dp.
A 24dp card with 16dp padding holds a 12dp thumbnail; the same card with 8dp padding holds a 16dp
field. If the inner radius is ≥ `outer − padding`, the nesting reads as a mistake, not a system.

**Shape morphs, in exactly two places.** The primary action control (radius/proportion on press) and
the sheet (top corners morph as it rises). Everything else answers a press with a state layer, not a
new shape.

---

## 4. Type

```kotlin
val AppTypography = Typography(
    displayLarge  = TextStyle(fontWeight = FontWeight.Bold,     fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.25).sp),
    displayMedium = TextStyle(fontWeight = FontWeight.Bold,     fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall  = TextStyle(fontWeight = FontWeight.Bold,     fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge  = TextStyle(fontWeight = FontWeight.Bold,    fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold,    fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall  = TextStyle(fontWeight = FontWeight.Bold,    fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge  = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall  = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    bodyLarge   = TextStyle(fontWeight = FontWeight.Normal,    fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium  = TextStyle(fontWeight = FontWeight.Normal,    fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall   = TextStyle(fontWeight = FontWeight.Normal,    fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelLarge  = TextStyle(fontWeight = FontWeight.Medium,    fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium,    fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall  = TextStyle(fontWeight = FontWeight.Medium,    fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
)
```

Rules:

- **Bold is the ceiling.** No Black, no ExtraBold. Headings Bold, titles SemiBold, body Normal,
  labels Medium.
- **One display figure per screen**, and only where a number is the subject. Never a title, never
  in a list, never in a sheet.
- **Adjacent levels differ by ≥1.35×.** 57 → 32 → 22 → 16 → 14 → 12. If your hierarchy is
  14/16/20/24 it will read flat no matter what the shape does.
- Line height ≈1.12× size at display, ≈1.33× at body. Never `lineHeight == fontSize`.
- Long titles: wrap, or marquee at the list-item level only. Never shrink the type to fit.
- Secondary text is `onSurfaceVariant`. Never a hand-picked grey.

---

## 5. Spacing and density

```kotlin
object Spacing { val xxs = 4.dp; val xs = 8.dp; val sm = 16.dp; val md = 24.dp; val lg = 32.dp; val xl = 48.dp }
```

| Metric | Value |
| --- | --- |
| Screen horizontal padding | 16 |
| Grid column / grid row gap | 6 / 12 |
| Library grid cell inset | 4 |
| Library list row gap | 8 |
| List row height | 64 (48 minimum when only text) |
| List thumbnail | 48 |
| Grid thumbnail | 128 (large) / 104 (small) |
| Carousel item | 115 wide, 5 apart, 12 radius |
| Nav bar | 72 tall, four full-height tab targets, no shadow, capsule 58 × 35 |
| Mini player / bottom pill | 64–66, 12 side padding, 6 above the bar |
| Section gap | 24 narrow, 32 wide |

**Density is a setting, not a constant:** 10 steps from 0.55× to 2.0×, plus a landscape multiplier
(1.05 at ≥600dp, 1.1 at ≥720, 1.15 at ≥840) and a small-screen clamp (availableWidth/360, floor
0.85). When the small-screen factor applies, divide `fontScale` by it so text does not grow with the
layout.

---

## 6. Motion

```kotlin
MaterialExpressiveTheme(
    colorScheme = animatedScheme,
    typography = AppTypography,
    shapes = AppShapes,
    motionScheme = MotionScheme.expressive(),
    content = content,
)
```

### 6.1 The motion specs that matter

| Where | Spec | Settles |
| --- | --- | --- |
| Nav capsule narrowing and glyph swap | `motionScheme.defaultSpatialSpec()` | expressive |
| Rail / panel width | `spring(0.82f, 380f)` | ~250ms |
| Press feedback, morph return | `spring(0.6f, 500f)` | ~300ms, ~9% overshoot |
| Scheme colour change | `motionScheme.defaultEffectsSpec()` | expressive |
| Library search slot | fade 200ms + expand 250ms in; fade 150ms + shrink 200ms out | 200ms / 150ms fade, 250ms / 200ms size |
| Library cover → detail hero | `motionScheme.defaultSpatialSpec()` (bounds and corner radius) | expressive |
| Sort-direction chevron | Compose's default `animateFloatAsState` float spring | default |

Everything else derives from `MotionScheme.expressive()`: `fastSpatialSpec`, `defaultSpatialSpec`,
`fastEffectsSpec`, `defaultEffectsSpec`. The two reference-derived rows above are the only literal
exceptions; no other bespoke duration or curve.

### 6.2 Rules

- **Springs lead, durations are the fallback.** If an element answers a finger, it overshoots.
  Tab content and theme swaps fade instead; library filter, sort and search changes animate items
  in place as §11 says.
- **Enter and exit mirror.** Expanded from the bottom ⇒ shrink toward the bottom.
- **Colour animates, geometry does not.** A theme change lerps the roles; nothing moves.
- **Page transition:** `scaleIn(0.96) + fadeIn` ↔ out, on the expressive spatial/effects specs.
  Use `SeekableTransitionState` so predictive back seeks the transition instead of cutting it.
- **Container transform for row → detail** (`SharedTransitionLayout`, or `SeekableTransitionState`
  with matching keys); the library's category cover is the shared element (§11). A fade between
  two screens is the difference between an app and a slideshow.
- **Entrance stagger, short lists only:** 70ms per index, rise 24dp, scale 0.96 → 1. Never on a list
  that is already on screen.
- **Profile medallion:** on every open the rosette starts at 60% size and 45° anticlockwise and settles upright on `slowSpatialSpec`.
- **Reduced motion:** `MotionDurationScale == 0` ⇒ snap. Never `!important` around it.

### 6.3 Haptics

One vocabulary, one provider (`ui/haptics/AppHaptics.kt`): a component names what a touch meant and
the provider plays it. Nothing calls the platform directly.

| Event | Meaning | API 30+ | Below 30 |
| --- | --- | --- | --- |
| `Tap` | A tab or row took the tap | `VIRTUAL_KEY` | `VIRTUAL_KEY` |
| `Confirm` | The user committed a choice | `CONFIRM` | `VIRTUAL_KEY` |
| `Complete` | A set or an action finished | `GESTURE_THRESHOLD_ACTIVATE` | `VIRTUAL_KEY` |
| `Reject` | The action was refused or invalid | `REJECT` | `VIRTUAL_KEY` |

- **The vocabulary is the rule.** No component performs a haptic except through
  `LocalAppHaptics.perform(AppHaptic.…)`. A new haptic site adds an event to `AppHaptic` and a row to
  the table above — never a platform call, never a raw `HapticFeedbackType` in a composable.
- **One provider, at the shell root,** carrying the `enabled` gate. A test injects a player and
  asserts the events, not the vibration.
- **Confirm, do not announce.** Play when the app accepts the touch — not on press-down, not on
  release — and never as the only carrier of information: the screen must show the same answer.
- **One event per gesture.** A tap that changes selection ticks once.
- **Below API 30 every event is `VIRTUAL_KEY`.** Keep the four distinct in code so raising the floor
  later earns the difference without a rewrite.
- **No intensity setting.** Tune an event by choosing a heavier constant, not by multiplying it.

---

## 7. Surfaces and elevation

- **No borders**, except one hairline on the mini player (25% `outline`) where a floating pill sits on
  artwork. That is the budget.
- **Two shadows exist:** floating pill 8dp, dialog/player art 24dp. Nothing else casts — the nav bar
  is flat on the page, separated by shape alone.
- Separation order: **tier first** (`surface` → `surfaceContainer` → `...High` → `...Highest`), then
  shape, then shadow. When everything is elevated, nothing is.
- **Blur budget: one surface per screen**, and only when there is an image to blur. No blur behind
  text, no glass nav bar over content.

---

## 8. Icons and imagery

- **Material Symbols**, `Outlined` when unselected, `Filled` when selected. 24dp default, 20dp in
  dense controls, never below 18. Where the set has no glyph, a local vector drawable stands in
  (the trophy): same 24dp, same outline/filled pairing, tinted by `Icon`.
- Icon buttons are 40–48dp targets even when the glyph is 20.
- Images are 1:1 unless the content says otherwise, `ContentScale.Crop`, radius 12 (thumbnail) or
  20–28 (hero). An image never borrows the container's radius and is never a chip. An image slot
  with no artwork yet is a flat `surfaceContainerHigh` placeholder at the slot's shape and size,
  empty inside; no borrowed or invented image stands in.
- If an image seeds the palette, sample at ≤128px, discard alpha <128, take the dominant via `Score`,
  and validate the result (§2.3).

---

## 9. Shell and navigation

- **Phone: flat bar** — full width, pinned to the bottom, sitting directly on `surface`: no
  container, no shadow, no side margins, no divider. Four equal quarters; each tab is a full-height
  target (`Role.Tab`) with its icon above its label, both always visible, label `labelLarge`.
- **Selection is a capsule behind the icon only** — 58 × 35, full radius, `secondaryContainer` with
  the icon and the label on `onSecondaryContainer`; unselected icons and labels stay
  `onSurfaceVariant`. The capsule is decoration: icons and labels hold their position, so nothing
  shifts when the tab changes. On a change the old capsule collapses horizontally toward its centre
  as it fades and the new one grows back out of it, its height pinned at 35 and its width
  re-measured on the same `motionScheme.defaultSpatialSpec()` float that drives its alpha, so the
  stadium's radius stays true instead of being squashed by a scale. The glyph swaps outlined ↔
  filled on that same spec: the outgoing one shrinks to 0.8 as it fades, the incoming one grows back
  from 0.8. The icon's and the label's colour ride that spec too, so the tint lands with the capsule
  rather than ahead of it. Nothing travels between tabs.
- **The shell has no separate circular action:** the Exercises tab is the exercise library (§11).
- **Wide: rail** at 96dp collapsed / 220dp expanded, width animated `spring(0.82, 380)`, selected
  indicator `secondaryContainer`, icons above labels when collapsed.
- **The bar hides on detail routes** (`routeStack.isNotEmpty()`), and content reflows by its height.
- **A sheet grows from the element that opened it** (mini player → player, card → detail sheet),
  with the top-corner morph. This is the app's signature transition; build it once, use everywhere.

---

## 10. The five primitives

Build these before any screen. Each replaces something M3 offers that would fight the scale.

**1. List row (list item).** 64dp tall, transparent on the page — no container, fill or corner
radius; content runs from the row's start with no extra horizontal inset. 48dp thumbnail
(12dp radius) with 12dp gap, title `bodyMedium`/`titleSmall` Medium, secondary `labelSmall`
`onSurfaceVariant`, trailing affordance, whole row is the target. Currently-playing state changes
the thumbnail's *shape* (circle), not the row's colour.

**2. Grid tile.** Square art with 20–24dp radius, caption stack below with a 6dp gap, title
`bodyMedium` Medium (line height 19sp), supporting `labelSmall` directly under the title with no
gap, and 8dp safe space under the caption so descenders never clip. In a library grid the tile is
inset 4dp inside its cell. No card behind it: the art is the card.

**3. Connected button group.** M3 `Button`s sharing `ButtonDefaults.shapes` with
`connectedLeading/Middle/Trailing` shapes, hairline-free 2dp seams, height 48dp, icon 20dp + 8dp gap,
label `labelLarge`. Use for peer actions on one object — never for navigation, never destructive
beside primary.

**4. Wavy progress.** `LinearWavyProgressIndicator` for any determinate progress; track thickness
clamped 2–10dp, thumb `max(8dp, thickness)`, gap = thumb radius when shown, active `primary`,
inactive `primary.copy(alpha = 0.30f)`. Linear only for indeterminate.

**5. Sheet.** `ModalBottomSheet` with 32dp top corners, `surfaceContainerLow`, tonal elevation 0,
drag handle, content padded 24dp; corner morph on rise; dismiss thresholds 56dp positional,
125dp/s velocity. A sheet never has a close button — drag, scrim, back.

The profile card is the one floating sheet: a centred dialog-style card at 16dp side margins, all four corners at 28dp, filled `surface`, no tonal elevation, 16dp content padding, floating on the 8dp shadow, with no drag handle and no close button; a tap outside, the scrim and back all dismiss it, and the nav bar stays visible behind it. It enters on its own: the card fades and scales 0.95 → 1 on `fastEffectsSpec` and `fastSpatialSpec`, its medallion twists upright on `slowSpatialSpec` (§6.2), and the header, both rows and the footer take the §6.2 stagger; dismissal plays that motion backwards: the card fades to 0 and shrinks to 0.95 on `fastEffectsSpec` + `fastSpatialSpec`, and the dialog closes only when the exit ends.

### 10.1 Derived pieces (compose them, do not re-invent)

| Need | Build from |
| --- | --- |
| Chip / filter | `ToggleButton` + `ToggleButtonDefaults.shapesFor(ExtraSmallContainerHeight)`: a 32dp chip centered in a 48dp shelf row, 8dp apart, shelf inset 2dp inside the page margin; `ExtraSmallContentPadding`; `surfaceContainer` → `primaryContainer`; a second tap clears selection |
| Segmented control | `ButtonGroup` + 40dp `ToggleButton` segments, 2dp `ConnectedSpaceBetween`, 20dp glyph; `ButtonGroupScope.animateWidth(interactionSource, 12.dp)` grows a pressed segment; static connected leading/trailing shapes with `checkedShape = shape`, so a checked segment keeps its connected shape (outer 20dp, inner 8dp) |
| Split sort button | `SplitButtonLayout` in a 56dp `MediumContainerHeight` row: 40dp visual tonal halves, 2dp seam, 20dp outer and 4dp inner corners at rest; use the Material split-button shape sets (leading default, `trailingButtonShapesFor(MediumContainerHeight)` trailing) so pressing morphs the inner corners; the leading half wraps its label and opens the menu, the trailing half is 48dp wide and toggles direction with the chevron on the default float spring |
| Expandable search | `AnimatedVisibility` fade 200ms + expand 250ms in, fade 150ms + shrink 200ms out; the 48dp field with its 8dp top inset lives in its always-present slot |
| Stat tile | `Surface` 20dp radius, `surfaceContainerHigh`, label `labelMedium`, figure `displaySmall`/`titleLarge`, context `bodySmall` |
| Menu | exterior 28dp, group 20dp with first/last 20→5 corners, item 8dp, 20dp/16dp padding, icon 16dp gap |
| Dialog | 28dp radius, `surfaceContainerHigh`, 24dp padding, enter 0.95 → 1 and leave 1 → 0.95, alpha 1 → 0 on the same pair |
| Snackbar | pill, 24dp radius, `inverseSurface`, 16dp horizontal, 120–400dp wide |
| Switch | stock `Switch` with `thumbContent` = Check/Close at `SwitchDefaults.IconSize` |
| FAB | `RoundedCornerShape(16.dp)`, enters `fadeIn + slideInVertically { it / 2 }` |

---

## 11. Screen archetypes

**Root / feed.** Static top bar: title `titleLarge` + actions (24dp icons, 40dp targets), container
`surfaceContainer`, no scroll behaviour, no logo. Content: filter chip shelf (48dp), then sections.
Section header: `headlineSmall` (or `headlineMedium` on wide) + optional 40×32 pill action.
Carousels 115dp items / 5dp gaps; grids 6dp/12dp with 16dp page padding.

**List / library.** The page starts flush under the app bar (no tab top inset). A 48dp filter
chip shelf sits 1dp below the bar, inset 2dp inside the 16dp page margin, with 32dp chips 8dp
apart. Chips are single-select and a second tap clears the selection; no chip selected is a
valid resting state and shows the library's default content. The controls row is 56dp high,
8dp under the shelf, its 40dp controls vertically centered: the split sort button and circular
search 12dp apart on the left, the list/grid segmented toggle at the trailing margin. Opening
search turns the circle to Close and inserts a full-width `surfaceContainerHigh` field with an
8dp top inset in a full-span search slot that always sits between the header and the content
(zero height while closed), so the 12dp grid row gap (8dp list gap) wraps it on both sides.
Grid columns are 6dp apart and grid rows 12dp apart, each tile inset 4dp inside its cell; list
rows are §10.1 transparent list rows and sit 8dp apart. Closing search clears the query. Empty
state: 48dp padding, `onSurfaceVariant`, says what to do next. Loading: skeletons matching real
geometry, never a bare spinner.

**Library motion.** Pill, query and sort changes keep the header fixed and animate the affected
items in place with `Modifier.animateItem()`; never cross-fade the whole body. The Grid/List
switch keeps both complete layouts (header included) inside `SharedTransitionLayout` and
`AnimatedContent` (fade in on `defaultEffectsSpec`, fade out on `fastEffectsSpec`). The
placeholder cover is a `sharedElement` in both layouts, keyed by the item and with a
`BoundsTransform` returning `defaultSpatialSpec<Rect>()`, so the cover visibly travels and scales
from the grid tile to the row thumbnail and back on the default spatial spring while both layouts
fade; the cover spring outlasts the fade. The incoming layout starts from the outgoing scroll
position and the outgoing layout blocks input while the switch runs. The search slot opens and
closes with the literal timings in §6.1. The sort chevron uses the default float spring and the
split button uses the Material split-button shape sets so its pressed inner corners morph.
Opening a category shares its cover too: the tile's 24dp or row's 12dp placeholder is a shared
element that grows into the detail's 28dp giant cover on the default spatial spec for both bounds
and corner radius, drawn above the page fade while the pages cross-fade at §6.2's 0.96 scale, and
returns to the tile or row on pop.

**Detail.** Two variants, chosen by entity type: *hero* (full-bleed image ~320dp, 48dp translucent
circular back/overflow over it, display-scale title, metadata lines, one action row, then a
`surfaceContainer` "latest" card) or *card* (a 64dp top row holding only the back target at the
16dp margin, no title in the bar; then 1:1 art at the 16dp page margin on the 28dp large corner;
then a `surfaceContainerHigh` info card with 20dp corners and 16dp padding holding the
`headlineMedium` title, a `bodyMedium` `onSurfaceVariant` metadata line and a description 8dp
under it in the same style; then, for a collection, the library's sort and search controls and
its rows). The card's 28dp art is the shared cover when the page was opened from a library tile
or row (§11 Library motion). An entity that is a place gets a hero; an entity that is an object
gets a card. A card with no actions carries no overflow.

**Primary action surface.** The one screen the app exists for: the accent region may live here (and
only here), one `primary` control inside it, one display figure, everything else calm. No new motion
while the user is mid-action.

**Settings.** Display-scale title, in-settings search field, section headers `titleSmall` in
`primary`, rows as individual 20dp cards (72dp tall: 32dp icon box, title `bodyLarge`, description
`bodyMedium` `onSurfaceVariant`, trailing chevron) — 4dp apart inside a group. The title is
display-scale at rest and collapses into the bar as the list scrolls: 36sp/44 in a 108dp header,
22sp/28 in the 64dp row the bar becomes, the header tinting to `surfaceContainer` as it goes — the
container a row card already paints, measured on the reference at full collapse.

A sub-page's gap under that header is measured per screen, not shared: the Appearance screen carries
33dp — 86px at 2.625 — of box space, so its first section label's ink lands 96px under the title's
ink, beside the Info screen's 37dp to its hero card.

**About / info.** The second place the accent region may live, and the only one besides the primary
action surface: a hero card holds the app's mark as a dark tile — the artwork on its `#1D1B20` field,
the same field as the launcher icon's background — and below it a row of external-link cards is the
screen's one `primaryContainer` region, glyph and label in `onPrimaryContainer`, the cards sharing
the row evenly, each pinned to 86dp tall with its contents centred. The link row is the whole accent
— everything else, the name, the version and build chips, the creator and the paragraph saying what
the app is, stays on `surfaceContainer` (chips on `surfaceContainerHigh`), so no tinted area appears
beside it; the mark's dark field is artwork, not a tint. The hero pads
28dp on all four sides, the mark is a 112dp square on the large corner, the app's name is
`headlineLarge` 12dp under it, and the chips are 32dp pills 4dp apart.
The card starts 37dp under the page title's box: the reference paints that title in a large app bar
that keeps about 20dp beneath it before its content pads 16dp more, and measured off the capture its
card's top edge falls 120px — 45dp — below the title's last ink, where a header ending flush at the
title leaves 32dp. The mark is the real artwork, the same dark tile as the launcher icon, fitted to
its 112dp square rather than the launcher's safe circle, so it sits larger in its box than the icon
does on a home screen. Under the link row the screen carries labelled sections, each label 12dp
above its card: the creator first, one 84dp row carrying the creator's own GitHub picture as a 60dp
avatar — fetched from GitHub and kept in memory for the life of the process, the creator's initial
standing in while it loads or when there is no network — the name, what they made and a chevron; then
the paragraph saying what the app is. The licence closes the screen as one centred line. The
reference follows its creator with a contributors list; there is one author here, so there is no
second list.

---

## 12. The Expressive gate

Score every screen before calling it done. Five of six must be observable — on a still or in five
seconds of recording.

| # | Tell | Passes when |
| --- | --- | --- |
| 1 | A shape moves | One control morphs under the finger, or the sheet's corners morph as it rises |
| 2 | Radius generosity | Cards, chips, rows sit on the 16/20/24/28/32 scale; adjacent radii differ by the padding between them |
| 3 | Type contrast | Adjacent levels ≥1.35× apart, one display figure where a number is the subject |
| 4 | Saturated region | Colour occupies an area on the screens that own it; not a lone tinted chip |
| 5 | Overshoot | Something visibly settles past its target (ζ≈0.6–0.7, 250–300ms) |
| 6 | Continuity | A row opens into its detail through a container transform, not a fade |

**Still-frame test:** if you cannot point at tells 2, 3 and 4, it reads as baseline M3 — fix those
first, they are cheap. **Five-second test:** if 1, 5 or 6 are missing, it reads as Material 2.5.

---

## 13. Anti-patterns

| Do not | Because |
| --- | --- |
| Use 4–8dp radii anywhere | That is the single strongest "not Expressive" signal |
| Make every control a pill | Then nothing is a pill; the selection capsule and primary action lose their weight |
| Border or divider between surfaces | Tier + shape + shadow separate; borders flatten |
| Give every element a shadow | Two shadows exist, for a reason |
| Blur more than one surface | Glass everywhere means no foreground |
| Cap headings at SemiBold and everything at 16sp | Hierarchy becomes invisible |
| Animate geometry on a theme change | Colour lerps; layout stays |
| Use `FilterChip`, `ElevatedCard`, `ListItem`, `Badge` | Baseline radii and paddings fight the scale; rebuild from `ToggleButton`, `Surface`, `Card` |
| A gradient as decoration | Only if it carries data and its hue is the accent (§14) |
| Ship a screen without the gate | The gate is the difference between this and stock M3 |

---

## 14. Optional: atmosphere without artwork

If the app has no imagery and the layout reads too flat, one device is available: a **data-derived
gradient** as the accent region.

1. It **replaces** the `primaryContainer` fill; never adds a second colour device.
2. It **carries a number** — depth maps to a real value (progress, count, ratio). Next week looks
   different; if the value does not change, the gradient must not.
3. **Hue locked to the accent**, ramping between two surface tones; no second hue, no
   blue→purple default.
4. **Generated in the token layer**, validated by the contrast audit against the lightest stop at 4.5:1.
5. ≤240dp tall, fading fully to `surface` before content; ≤3% noise to stop 8-bit banding on OLED;
   never animated.

---

## 15. Where the values come from

| Concern | File you will write | Where the value was measured |
| --- | --- | --- |
| Seed, palette styles, pure black, contrast guard | `ui/theme/Colour.kt` | audit §2 |
| Shape scale, component radii, concentric rule | `ui/theme/Shape.kt` | audit §4 |
| Type scale | `ui/theme/Type.kt` | audit §3 |
| Spacing, fixed metrics, density | `ui/theme/Spacing.kt` | audit §5 |
| Motion scheme, springs, transitions | `ui/theme/Motion.kt` | audit §7, §10.6 |
| Flat nav bar, rail | `ui/navigation/` | audit §10 |
| Player/sheet morph, mini player | `ui/components/` | audit §13 |

Two things to keep from that audit verbatim: the **shape floor of 16dp** and the **spring set in
§6.1**. They are what the feel is made of.
