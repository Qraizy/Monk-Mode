# Monk Mode Experimental Fork

This repository is a local experimental fork of Olauncher for the **Monk Mode morning-routine prototype**. The underlying launcher remains intact: app discovery, app launching, app drawer, configured home apps, gestures, settings, private-space support, and Olauncher’s existing configuration remain in their original layers.

## What changed

The navigation start destination is now `MonkModeHostFragment`. The host resolves a Monk-specific local state before presenting any home surface:

- An incomplete morning routine routes to `MorningRoutineFragment`.
- A complete morning routine routes automatically to Olauncher’s existing `HomeFragment`.

The feature is contained in `app.olauncher.monk`:

| Package | Responsibility |
|---|---|
| `monk.model` | Small domain model for routine items, routine snapshots, and home state |
| `monk.data` | Dedicated local `MorningRoutineRepository`; it uses `monk_mode_routines` preferences rather than Olauncher’s preferences |
| `monk.state` | `MonkStateResolver`, the extension point for later contextual state rules |
| `monk.ui` | State host, routine screen, and routine ViewModel |

## First-prototype behaviours

- Default morning checklist with editable, one-action-per-line configuration.
- Tap-to-check and uncheck each item.
- Persistent local completion state.
- A count and horizontal progress indicator.
- Immediate automatic transition to the preserved launcher home when the final item is checked.
- `Reset checklist` while the routine is active.
- `Re-run morning routine` at the lower-right of the normal launcher home for repeatable testing.

The Android application ID is `app.monkmode.launcher`, so the experimental build can be installed beside an original Olauncher build.

## Explicit non-goals

This first routine records checklist interaction only. It does not claim independent evidence that a real-world action happened, add app blocking, alter app launching, add AI, add cloud sync, or introduce contextual automation beyond completion of the morning checklist.

## Next extensions

Future work should add new `MonkHomeState` variants and state-resolver inputs rather than place conditionals in `HomeFragment` or `MainViewModel`. Before structured history, schedules, evidence, or analytics are added, replace the repository implementation behind the existing interface with Room or DataStore.

## Licence

Olauncher is GPLv3. Any distribution of this fork must maintain the applicable GPLv3 source-availability and licence obligations.
