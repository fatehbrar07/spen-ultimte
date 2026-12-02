# Phase 1 pen input

Use the foreground diagnostic surface to adapt platform events into a Kotlin engine. Normalize pressure and tilt using advertised ranges, with optional min/max calibration saved in DataStore. Keep gesture enablement persistent and live Command Mode foreground-only. Test invalid axes, gesture rejection, entry, exit and disarming before packaging the debug build.

## Use

On the blue surface, draw with the S Pen to display normalized pressure and tilt. Select **Calibrate pen**, make several strokes with light and firm pressure and different angles, then select **Save calibration**. **Reset calibration** restores normalization against the device's advertised axes. An absent or invalid axis appears as unknown.

Select **Enable gestures** to opt in. Slowly draw across the blue surface from left to right to enter Command Mode. Draw right to left to exit, or use **Disarm**. Each gesture takes 350–1500 ms and stays nearly horizontal. Only foreground stylus contact on the surface participates. The preference survives restart. The armed state clears on focus loss, pause, cancellation or restart. Live arming changes only the diagnostic mode state.

Phase 0 diagnostics are still available below the Phase 1 controls. The optional Samsung SDK, system-wide input, actual handset behavior and native Air Actions coexistence require physical checks. The Phase 0 dependency scan is historical. Phase 1 adds AndroidX DataStore Preferences 1.1.4, with the exact resolved graph and hashes in the lockfile and verification metadata.

## Verification

Version 0.2.0 passed a clean assemble, seven JVM tests and lint with zero errors and four version warnings. ZIP alignment and debug APK signature checks passed.

APK SHA-256 `2f86540d42e74d45815a37dfc48f0c9e34b5880bf9fb4c3cfb4d46b40893f867`.
