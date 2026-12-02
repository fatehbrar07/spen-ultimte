# S Pen Ultimate Diagnostic

[Download the 0.5.2 preview APK](https://raw.githubusercontent.com/fatehbrar07/spen-ultimte/133228f4bbbd44a1affc32f1a2cd448a5285a80d/downloads/S-Pen-Ultimate-0.5.2-Preview.apk) · Android 14 or newer · 68 MB

Phase 0 instrumentation for a stock Samsung Galaxy S24 Ultra. Open the app to see the platform build and a timestamped local trace. The public diagnostic needs no root, network permission, Samsung SDK binaries, or changes to Samsung services. Shizuku and the accessibility service are independently optional. Logs are held in memory and reset when the activity is recreated.

- [Phase 4 quick notes](docs/phase-4.md)
- [Phase 3 screenshot OCR](docs/phase-3.md)
- [Phase 2 foreground controls](docs/phase-2.md)
- [Phase 1 input engine and usage](docs/phase-1.md)
- [Phase 0 assessment and threat model](docs/phase-0.md)
- [Pinned repository audit](docs/repository-audit.md)
- [40-row feasibility matrix](docs/feature-matrix.md)
- [SM-S928W physical test runbook](docs/physical-test.md)
- [Dependency inventory and build evidence](docs/build-evidence.md)

## Build

Install a JDK 17 or 21, Android SDK Platform 35 and Build-Tools 35.0.0. Set `ANDROID_HOME` or configure the SDK in Android Studio. The wrapper obtains Gradle 8.9 and checks its distribution digest. Run:

```sh
./gradlew clean :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

In Windows PowerShell, run `./gradlew.bat clean :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. The supplied artifact uses a diagnostic debug certificate. Builds with a different local debug keystore have a different signature. Uninstall an incompatible debug build before installing another. That clears any app state. Keep the same keystore when intentionally producing update-compatible diagnostics.

For a private raw SDK probe, only if authorized by the Samsung terms applicable to your copy, put `sdk-v1.0.0.jar` and `spenremote-v1.0.2.jar` in a local directory outside the source and run `./gradlew :app:assembleDebug -PsamsungSdkDir=/absolute/path`. This bundles the supplied JARs in the resulting private APK. The baseline artifact excludes both. The optional build was not compiled against authorized vendor binaries here. Start a 30-second session in focus, establish raw button and XY as positive controls, then repeat in another app and after return while the session is still active. Use the Stop raw SDK button to end early. Repeat the native Samsung regression tests with this variant. A missing or silent backend is inconclusive without a foreground positive control.

## Diagnostic release notes

Version 0.1.0 records focused stylus and candidate mapped Air Actions, lifecycle/focus, candidate OEM slot events and stylus-source InputDevice battery. It includes a one-shot accessibility tap/swipe probe and a read-only Shizuku identity check. Phase 1 behavior and release signing remain gated on physical evidence and review.
