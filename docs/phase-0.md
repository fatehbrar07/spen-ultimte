# S Pen Ultimate Phase 0

**Release gate: hold for physical evidence and review.** The target is the Canadian Galaxy S24 Ultra SM-S928W. Android version, security patch, firmware, One UI, OEM intent and pen behavior remain unverified. Both this workspace's ADB and the linked VPS chat reported no devices. The Cloud environment reported no outbound identities or configured secrets, and tool discovery did not expose Hermes MCP/A2A. No Hermes endpoint or authentication test was possible.

## Platform findings

- **Documented** Android window input exposes contact, hover, pressure, distance, tilt and button fields when the device reports them. It is window-routed. An advertised axis with a zero reading differs from an absent axis. [MotionEvent](https://developer.android.com/reference/android/view/MotionEvent)
- **Documented** Samsung Air Actions maps gestures to keys declared by the foreground app. The user enables app actions in Samsung settings. Samsung issues the key for default enablement. The public SDK exposes button and relative XY via device-dependent Samsung modules and requires explicit listener cleanup. The SPenWand implementation and its SDK notes report a foreground-activity limit for raw callbacks, which is a compatibility hypothesis for this handset. A foreground service alone gives no supported routing guarantee. The SDK overview lists older devices. Exact SM-S928W behavior remains open. [Air Actions](https://developer.samsung.com/galaxy-spen-remote/air-actions.html) · [Remote SDK](https://developer.samsung.com/galaxy-spen-remote/s-pen-remote-sdk.html) · [SPenWand SDK notes](https://github.com/devanshkmishra/SPenWand/blob/673c4b7289f916b250e744c032a1afc1684960f4/android-sender/libs/README.md) · [Samsung guidance](https://developer.samsung.com/sdp/blog/en/2020/06/11/avoid-common-mistakes-when-using-the-s-pen-remote-sdk)
- **Documented** Accessibility can dispatch touchscreen gestures after user enablement and capability declaration. This API provides output, with no raw S Pen input subscription. Dispatch acceptance and delivery to the target are separate observations. [AccessibilityService](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService#dispatchGesture(android.accessibilityservice.GestureDescription,android.accessibilityservice.AccessibilityService.GestureResultCallback,android.os.Handler))
- **Documented** InputDevice battery state applies to the input device. A digitizer can report no battery even when an associated S Pen is charged. Samsung's battery and silo state have no established public S Pen contract in this audit. Candidate slot broadcasts are firmware-specific and spoofable. [InputDevice](https://developer.android.com/reference/android/view/InputDevice#getBatteryState())
- **Documented** On modern Android, MediaProjection requires user consent, a foreground service of the specified type and a fresh token per session. Protected content stays protected. Android restricts clipboard reads when the app lacks focus and is outside applicable exceptions, such as the default IME. [MediaProjection](https://developer.android.com/media/grow/media-projection) · [Android 10 clipboard changes](https://developer.android.com/about/versions/10/privacy/changes#clipboard-data)
- **Inference** Native Air Command coexistence is plausible with app-local actions and no Samsung service changes. Before and after device checks are required. Shizuku shell identity does not establish access to every service, permission, input node, or firmware callback.

## Architecture

Use focused Android input as the default diagnostic, with separate mapped Air Actions, candidate slot, battery, accessibility and Shizuku paths. The console is Kotlin and Compose, with a bounded in-memory Flow. Session persistence and encrypted exports need Room, DataStore and Android Keystore when the app stores user material. Persistent Command Mode belongs to the next phase once viable explicit gestures are observed. Keep its mode state independent of callback availability and require a fresh arming action after backgrounding, lock or binder death. Prefer platform APIs. An authorized local Samsung SDK adapter can distinguish raw button/XY from mapped keys. A private Binder implementation, root/system service replacement and a modified ROM are outside this diagnostic.

## Threat model

| Surface | Failure or abuse | Control and remaining verification |
|---|---|---|
| Pen input | F9/F10 from a keyboard or an accidental flourish looks like a pen command | Log candidates with source and focus. Require a positive control and an explicit armed state before future actions. |
| Slot broadcasts | Another app spoofs insertion or sends malformed extras | Observe on demand and use no arrival as authority to execute actions. Remove receiver when stopped by the user or destroyed. |
| Accessibility | Gestures land in an unintended window or obstruct normal touch | User enables service and presses a one-shot button. Require focused activity and visible local surface immediately before dispatch. A window transition can still race dispatch. No window content capture. Verify shutdown and native behavior. |
| Shizuku | Permission denied, wrong privilege identity, binder death or authorized client misuse | User triggers query, report server identity, never run commands or use a UserService. No cached authorization or queued action replay. Remove callbacks on destroy. |
| Traces and firmware | Sensitive diagnostics leak through exports or backup | Memory-only with clear control and app backup disabled. Redact serials and crop screenshots before sharing. |
| Supply chain | Unlicensed binaries, compromised dependencies or stolen signing key | No copied reference code or vendor JARs. Pin dependency graph, verify artifacts and publish APK digest. Keep release signing secrets outside source and build logs. |
| Future capture and AI | Protected/third-party content leakage, prompt injection or unauthorized costs | Explicit capture and provider consent, selected-region minimization, on-device OCR and downloaded preapproved language models. Separate API billing from subscriptions. Treat recognized screen text and model results as untrusted data. |
| Future desktop and Hermes | Replay, pairing impersonation, malicious input and arbitrary command execution | Authenticated encrypted pairing, pinned peer identity, session expiration, replay checks, short-lived credentials and button/key release on disconnect. Use fixed, authorized task IDs with bounded parameters and explicit approval for sensitive actions. Test actual Windows/Linux/Hermes endpoints. |

## Decisions

| Phase | Decision | Gate |
|---|---|---|
| 1 Pen input | Conditional go | Review actual pressure, tilt, hover, button paths and Command Mode gestures on this firmware. |
| 2 Phone control | Split | Conditional for consented accessibility and stock controls. No-go for system-wide air mouse until usable cross-app pen motion and coexistence are proven. |
| 3 AI and Hermes | Split | Conditional for local capture and OCR. Require explicit provider handoff and verified Hermes endpoint, scope and budget for integrations. |
| 4 Productivity | Conditional go | Scope cross-app clipboard to user-mediated imports, validate handwriting languages and prove macro safeguards. |
| 5 Remote | Conditional go | Establish a foreground pen source, paired encrypted companion, OS permission model and disconnect safety. |
| 6 Advanced | Split | Local training and profiles are plausible. Automatic silo and battery features require repeatable device evidence. |
| 7 Release | No-go | Physical regressions, security/dependency review, release key ownership and release signing remain open. |

Phase 0 exits after firmware identification, repeatable input and privilege probes, native Air Actions/Air Command regression checks and explicit review of the matrix and phase decisions. Phase 1 has not started.
