# Reference repositories

Default branch shallow clones and GitHub issue/release listing snapshots taken on 2 December 2026. A public listing or working release provides no independent SM-S928W test. Issues listed here are a bounded sample, and an empty release list applies to the queried endpoint. No reference implementation or Samsung JAR was copied into the app.

## PenMouseS

Pinned commit `33a452e3b45045afd95fa317dd45c7ba8f66361f`. License finding: **GPL-3.0**. [Pinned tree](https://github.com/jojczak/PenMouseS/tree/33a452e3b45045afd95fa317dd45c7ba8f66361f)

SPenManager.kt and MouseService.kt pair SDK callbacks with accessibility injection. Gradle includes two Samsung JARs plus Compose, Hilt and Firebase.

Evaluate behavior independently. GPL obligations apply to reuse. Samsung JAR rights require separate authorization.

Release listing: [v2.2](https://github.com/jojczak/PenMouseS/releases/tag/v2.2), [v2.1.1](https://github.com/jojczak/PenMouseS/releases/tag/v2.1.1), [v2.0.1](https://github.com/jojczak/PenMouseS/releases/tag/v2.0.1).

Issue sample: [#5 An error occured! Nearby devices](https://github.com/jojczak/PenMouseS/issues/5), [#4 Allow sensitivity to be set to 0 for stable cursor](https://github.com/jojczak/PenMouseS/issues/4).

## S-Pen-Mouse

Pinned commit `9380bf6237524da327231b0a6d613c377e0519b2`. License finding: **No repository-wide license found**. [Pinned tree](https://github.com/sr-tream/S-Pen-Mouse/tree/9380bf6237524da327231b0a6d613c377e0519b2)

SamsungPenRemote.java uses private Binder and PenUserService.java uses a shell UserService. Manifest adds overlay and foreground-service permissions. Build pins Shizuku 13.1.5.

Reference only. Private paths and reported compatibility need firmware evidence.

Release listing: [v0.2.6](https://github.com/sr-tream/S-Pen-Mouse/releases/tag/v0.2.6), [v0.2.0](https://github.com/sr-tream/S-Pen-Mouse/releases/tag/v0.2.0), [v0.1.6](https://github.com/sr-tream/S-Pen-Mouse/releases/tag/v0.1.6).

Issue sample: no issue in returned sample.

## SPenWand

Pinned commit `673c4b7289f916b250e744c032a1afc1684960f4`. License finding: **MIT**. [Pinned tree](https://github.com/devanshkmishra/SPenWand/tree/673c4b7289f916b250e744c032a1afc1684960f4)

PenRemoteBinding.kt and SamsungSpenEventSource.kt wrap local Samsung SDK, with Compose, coroutines and DataStore. Sender manifest includes network access.

Foreground sender and transport design reference. Preserve notices if reused. SDK rights remain separate.

Release listing: [v0.1.0-alpha](https://github.com/devanshkmishra/SPenWand/releases/tag/v0.1.0-alpha).

Issue sample: no issue in returned sample.

## UScreen

Pinned commit `0543fabdf744cae17fb77d633c0a019df8094257`. License finding: **MIT**. [Pinned tree](https://github.com/majmichu1/UScreen/tree/0543fabdf744cae17fb77d633c0a019df8094257)

TouchCapture.kt emits pen contact data for desktop input. Android app uses Compose and OkHttp. Linux side depends on desktop/input permissions. THIRD_PARTY_LICENSES.md lists additional terms.

Tablet architecture reference. Review per-component terms and Windows/Linux support separately.

Release listing: [v1.2.16](https://github.com/majmichu1/UScreen/releases/tag/v1.2.16), [v1.2.15](https://github.com/majmichu1/UScreen/releases/tag/v1.2.15), [v1.2.14](https://github.com/majmichu1/UScreen/releases/tag/v1.2.14).

Issue sample: [#67 black screens on hyprland and plasma desktops after installing](https://github.com/majmichu1/UScreen/issues/67), [#66 Compatibility: Lenovo Idea Tab Plus + Lenovo Ideapad 15ADA05](https://github.com/majmichu1/UScreen/issues/66).

## airpoint

Pinned commit `8f12d550e1c166016a1efa64776739e870786ccc`. License finding: **MIT**. [Pinned tree](https://github.com/AR13X3/airpoint/tree/8f12d550e1c166016a1efa64776739e870786ccc)

SamsungSpenSource.kt integrates optional SDK via spen flavor. Android manifest includes Bluetooth, connected-device foreground service and network access.

Transport and adapter reference. Optional SDK is external. Verify foreground and host support.

Release listing: [v1.0.0](https://github.com/AR13X3/airpoint/releases/tag/v1.0.0).

Issue sample: no issue in returned sample.

## spen-air-actions

Pinned commit `cf30e99d8cfb273a22ada0dc13ab7a579e96b03a`. License finding: **No repository-wide license found**. [Pinned tree](https://github.com/MRaphaelpy/spen-air-actions/tree/cf30e99d8cfb273a22ada0dc13ab7a579e96b03a)

SecEpenDigitizer.kt probes vendor sysfs and PenController.kt includes root paths. Manifest queries a LineageOS integration and declares BLE and foreground service.

Reference only. Root and LineageOS paths fail the stock requirements.

Release listing: no release returned.

Issue sample: [#1 KernelSU Next: root can never be granted (su hidden until allowlisted) + pairing needs a PAIRING_REQUEST receiver](https://github.com/MRaphaelpy/spen-air-actions/issues/1).

## SPenGestureFix

Pinned commit `ad46855efc9d73974fd4b22e2a6702d140f46f6a`. License finding: **MIT with additional attribution notice in LICENSE**. [Pinned tree](https://github.com/Clutsy/SPenGestureFix/tree/ad46855efc9d73974fd4b22e2a6702d140f46f6a)

SPenGestureService.kt derives pen signals from an input stream. PenRuntimeState.kt maps slot switches. Manifest has overlay, foreground and broad visibility permissions.

Reference only for this phase. Review attribution text and privilege assumptions before reuse.

Release listing: [V2.1](https://github.com/Clutsy/SPenGestureFix/releases/tag/V2.1), [Build2](https://github.com/Clutsy/SPenGestureFix/releases/tag/Build2), [Build](https://github.com/Clutsy/SPenGestureFix/releases/tag/Build).

Issue sample: no issue in returned sample.

## Shizuku

Pinned commit `b844bc491f1790c72328e1a8e5b2349f8978f0ea`. License finding: **Apache-2.0**. [Pinned tree](https://github.com/RikkaApps/Shizuku/tree/b844bc491f1790c72328e1a8e5b2349f8978f0ea)

Server, shell and manager modules provide permission-gated Binder access. Source checkout uses submodules for the client API.

Use published client libraries for read-only probes. Manager and shell abilities depend on Android policy.

Release listing: [v13.6.0](https://github.com/RikkaApps/Shizuku/releases/tag/v13.6.0), [v13.5.4](https://github.com/RikkaApps/Shizuku/releases/tag/v13.5.4), [v13.5.3](https://github.com/RikkaApps/Shizuku/releases/tag/v13.5.3).

Issue sample: [#2766 when trying to enable shizuku, this error appears, 'sh: /sdcard/Android/data/moe.shizuku.privileged.api/start.sh: No such file or directory'](https://github.com/RikkaApps/Shizuku/issues/2766), [#2764 Nutcracker](https://github.com/RikkaApps/Shizuku/issues/2764).

## scrcpy

Pinned commit `c939183a7cdca4599cee337e60bc0e147b6c9828`. License finding: **Apache-2.0**. [Pinned tree](https://github.com/Genymobile/scrcpy/tree/c939183a7cdca4599cee337e60bc0e147b6c9828)

Android server Gradle builds an ADB-launched component. Desktop build uses Meson/native multimedia dependencies.

Reference for explicit companion workflows. An ADB-launched server is a different privilege model than an installed app.

Release listing: [v5.0.1](https://github.com/Genymobile/scrcpy/releases/tag/v5.0.1), [v5.0](https://github.com/Genymobile/scrcpy/releases/tag/v5.0), [v4.1](https://github.com/Genymobile/scrcpy/releases/tag/v4.1).

Issue sample: [#7195 ADB Error](https://github.com/Genymobile/scrcpy/issues/7195), [#7194 zoom scrreen](https://github.com/Genymobile/scrcpy/issues/7194).
