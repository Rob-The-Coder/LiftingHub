# LiftingHub — agent instructions

LiftingHub is a single-user Android app for Olympic weightlifting training:
Jetpack Compose on Material 3 Expressive, local-only, no backend, no accounts.

`DESIGN.md` is the design authority: colours, shape scale, type scale, springs,
the five primitives, and the Expressive gate every screen is scored against.
Read it before writing a screen. Where this file and `DESIGN.md` disagree,
`DESIGN.md` wins.

## graphify

A local knowledge graph may exist at `graphify-out/` (god nodes, community structure,
cross-file relationships). It is gitignored, so a fresh checkout will not have it — the
rules below only apply when `graphify-out/graph.json` exists.

- For codebase questions, first run `graphify query "<question>"`. Use
  `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for
  focused concepts. These return a scoped subgraph, usually much smaller than
  `GRAPH_REPORT.md` or raw grep output.
- Dirty `graphify-out/` files are expected after hooks or incremental updates; dirty graph
  files are not a reason to skip graphify. Only skip graphify if the task is about stale
  or incorrect graph output, or the user explicitly says not to use it.
- If `graphify-out/wiki/index.md` exists, use it for broad navigation instead of raw
  source browsing.
- Read `graphify-out/GRAPH_REPORT.md` only for broad architecture review or when
  query/path/explain do not surface enough context.
- When ending a task, run `graphify update .` to keep the graph current (AST-only, no API
  cost). If it refuses to write after a code removal, re-run with `--force`.

## Hard rules

- **Tokens only.** Colour, spacing, shape, type and motion values come from the
  theme token layer. Raw `dp`, `sp`, `Color(...)` and literal font sizes belong
  there, never in a screen or component.
- **Primitives first.** Compose new UI from the existing primitives and
  components before inventing one: the lift row and tile, the connected action
  group, set progress, the sheet, section labels. `DESIGN.md` says what each is
  for and which one a screen archetype starts from.
- **No new runtime dependency.** If a feature needs one, the spec must say so
  and the approver escalates it to a human.
- **No persistence unless the spec asks.** Nothing is written to disk today.
  Introducing storage, a database, a backup rule or a sync path is a human
  decision.
- **No new formatter, linter or static-analysis config.** `:app:lintDebug` is
  the only check; do not add ktlint, detekt or Spotless.
- **Strings.** New user-facing strings go in
  `app/src/main/res/values/strings.xml` and are read with `stringResource(...)`.
  Leave strings in code you are not already changing.
- **Match the surrounding code.** Its naming, its comment density, and the way
  Compose is already written here.

## Build and verify

Builds run under a sandbox that cannot write your home directory, so point
Gradle and the Android tools at the repo's caches first:

```bash
main="$(dirname "$(git rev-parse --path-format=absolute --git-common-dir)")"
sdk="$(sed -n 's/^sdk\.dir=//p' "$main/local.properties" 2>/dev/null)"
export ANDROID_HOME="${ANDROID_HOME:-$sdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"
export GRADLE_USER_HOME="$main/.gradle-home"
export ANDROID_USER_HOME="$main/.android-home"
```

Then:

```bash
./gradlew :app:assembleDebug      # compile
./gradlew :app:lintDebug          # lint; errors fail the build
./gradlew :app:testDebugUnitTest  # JVM unit tests
```

From a factory worktree, `bash <main checkout>/factory/checks.sh` runs all
three the way the gate does, and sets those variables itself.

Never weaken a check to make it pass: no test is skipped or special-cased, and
lint stays at its default severity.

## Looking at the UI

Both routes below need the environment exports from **Build and verify**; the
Android CLI fails without them.

Two ways, in this order.

**Previews, always.** Render the `@Preview` composables (the `android-cli`
skill documents the rest):

```bash
android preview list app                                  # fully-qualified names
android preview render --output <dir> --component-tree \
  --fqn <fully-qualified-preview> app
```

`--component-tree` also writes a JSON tree with bounds and semantics, which is
the cheapest way to check touch targets and labels. The PNG is not visible
through `Read`: call `read_image` on it to see the screen.

Any UI change ships at least one `@Preview` for each state it adds (empty,
populated, error; light and dark), sized for a phone, beside the composable it
shows. Previews are debug tooling already in the build, not app behaviour.

**A device, when there is one.** In the workspace sandbox an emulator cannot be
started: `/dev/kvm` is hidden and `$HOME` is read-only. The sandbox still shares
localhost with the machine, so an emulator the human started is reachable. In a
session with full access the same commands work locally
(`android emulator start Pixel_10`, and `android emulator stop Pixel_10` when you
are done). Either way, check `adb devices` first; when a device is listed:

```bash
android run --apks=app/build/outputs/apk/debug/app-debug.apk   # install + launch
android layout                                                 # JSON tree on screen
android screen capture -o shot.png                             # then read_image it
android input tap 'text=Continue'                              # tap by label
adb shell input tap <x> <y>                                    # or a coordinate from layout
```

The first `layout` call on a device installs an instrumentation helper and takes
a few seconds. Prefer `android input tap 'text=…'` (or `content-desc=…`) over raw
coordinates: a coordinate lands on whatever has moved into that pixel. Detail
screens hide the bottom navigation, so leaving one is
`adb shell input keyevent KEYCODE_BACK`, not a nav tap.

The device is shared and stateful. One job at a time drives it, nothing may wipe
its data, and you force-stop what you installed when you finish
(`adb shell am force-stop com.liftinghub`). If no device is listed, use previews
and say so; never claim you tapped through a flow you could not. A screen that
looks stale or empty is not proof: force-stop and relaunch the app, then look
again before you conclude the data is missing.

## Reference UI

The product's look is inspired by another app. Its screenshots live in
`design/reference/` in the main checkout (gitignored: third-party material is
never committed), and the folder's README says how they are captured. Before
changing a screen, open the relevant ones with `read_image` and match their
layout, density, spacing and motion — except where `DESIGN.md` decides
otherwise. Never copy text, assets or code from it; match the feel, not the
file.

The main checkout's `.scratch/metrolist-repo/` also holds the reference source
when present, for constants, shapes and behaviour a capture cannot settle. A
value in a spec or `DESIGN.md` presented as the reference's measurement is a
claim, not evidence: check it against that source and the captures, especially
painted control heights against shelf, row, slot and touch heights. Deliberate
differences are `DESIGN.md` choices. UI jobs route a dedicated reference
reviewer that records measured reference-versus-branch evidence in
`round-<N>/review-reference.md`.

When a device is up and the reference APK is in that folder, you may run it
(`android run --apks=design/reference/<file>.apk`) and look at it with
`android layout` and `android screen capture`. Force-stop it when you finish so
the next job finds a clean device.

## Do not touch

- `AndroidManifest.xml` permissions, `exported` flags, or `allowBackup`.
- Signing config, `compileSdk`/`minSdk`/`targetSdk`, `buildToolsVersion`, or the
  pinned dependency versions.
- The Gradle wrapper in `gradle/`.
