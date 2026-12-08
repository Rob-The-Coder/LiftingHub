# Design reference

`reference/` holds screenshots of the app whose look LiftingHub follows. It is
gitignored: never commit third-party screenshots, APKs or assets to this repo.

## What goes in

- `reference/<screen>-<state>.png` — phone-sized screenshots, one per screen and
  state (home, list, detail, sheet, empty, error; light and dark). Capture at a
  phone ratio so proportions match the app you are copying.
- `reference/*.apk` — the reference app itself, if you have it. In the workspace
  sandbox agents cannot start an emulator, but when you have one running
  (`android emulator start Pixel_10`) they can install and drive the APK with
  `android run --apks=design/reference/<file>.apk` and inspect it with
  `android layout` and `android screen capture`. Without a device it is still
  useful statically (`aapt2 dump resources`, `aapt2 dump badging`).
- `reference/motion/<interaction>.png` — filmstrips of one interaction's motion,
  with the slow-motion recording beside each strip. `motion/MOTION.md` indexes
  them: what was tapped, how long it took, and what to watch.

## How agents use it

`AGENTS.md` tells the builder and the UI/UX reviewers to open the relevant PNGs
with `read_image` and match layout, density, spacing and motion — never to copy
text, assets or code. `Read` returns text, not pixels; a screenshot is only
"seen" through `read_image`.

Refresh these when the reference app changes. Delete a file when it stops being
a useful reference; nothing here is versioned.
