# Backlog

/factory next takes the first unchecked item, checks it, and runs it.
Keep one feature per line as `- [ ]`, small enough for one pass through the loop.

- [x] The navbar must have this 4 elements: Home (with an icon of a house), Plan (with an icon of a calendar), Competitions or Comp for short (with an icon of a trophy) and Exercises (with an icon representing a list) → 003-navbar-four-tabs
- [ ] Persist the training session so a cold start restores it: the logged lifts and their set counts. Store it in app-internal storage with the Android framework and the Kotlin standard library only, no new dependency; persist on every change so a process death loses nothing.
- [ ] Record reps and weight for each set instead of only counting sets, and include them in what is persisted and restored.
- [ ] Add a History screen listing saved training days newest first; opening a day shows the lifts and sets logged on it.
- [ ] Add a Stats screen with a period selector (1 week, 1 month, 3 months) and an overview of sessions, sets and total tonnage for the selected period.
- [ ] Add a training-consistency heatmap to Stats: weeks across, weekdays down, each day shaded by the sets logged that day, with a less-to-more legend. Draw it with Compose, no charting library.
- [ ] Add training-habits charts to Stats: the distribution of sets by hour of day and by weekday, with the peak hour or day called out above the chart. Draw them with Compose, no charting library.
- [ ] Add a Settings screen reachable from the shell with theme mode (system, light, dark), persisted across launches.
