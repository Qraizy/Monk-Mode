# Fork Provenance

This is a local experimental fork of the Olauncher source supplied in the Monk Mode project workspace.

| Field | Value |
|---|---|
| Local Git branch | `monk-mode-experimental` |
| Android application ID | `app.monkmode.launcher` |
| Version | `0.1.0-experimental` |
| Prototype | Contextual morning routine/checklist gate |
| Core launcher status | Preserved: discovery, app launching, app drawer, configured home apps, gestures, settings, private-space support, and launcher lifecycle |

## Validation

The fork was validated with:

```text
./gradlew testDebugUnitTest assembleDebug --console=plain
```

The task completed successfully. The unit test report records five tests passing with zero failures, including the two Monk Mode state-resolution tests. The generated debug APK is signed with the default debug key and is intended only for local testing.

The source project retains Olauncher's GPLv3 licence. Any distribution of this derivative work must meet the corresponding GPLv3 obligations.
