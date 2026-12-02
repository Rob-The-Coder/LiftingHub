# Design reference

`reference/` holds screenshots of the app whose look LiftingHub follows. It is
gitignored: never commit third-party screenshots, APKs or assets to this repo.

## What goes in

- `reference/<screen>-<state>.png` — phone-sized screenshots, one per screen and
  state (home, list, detail, sheet, empty, error; light and dark). Capture at a
  phone ratio so proportions match the app you are copying.
- `reference/*.apk` — the reference app itself, if you have it. This machine has
  no emulator and no `/dev/kvm`, so an APK cannot be navigated here. It is still
  useful for extracting colours, dimensions and strings statically
  (`aapt2 dump resources`, `aapt2 dump badging`).

## How agents use it

`AGENTS.md` tells the builder and the UI/UX reviewers to open the relevant PNGs
with `read_image` and match layout, density, spacing and motion — never to copy
text, assets or code. `Read` returns text, not pixels; a screenshot is only
"seen" through `read_image`.

Refresh these when the reference app changes. Delete a file when it stops being
a useful reference; nothing here is versioned.
