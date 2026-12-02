# Stock One UI feasibility matrix

The 40 rows split compound requests for independent testing. **API** means a documented implementation path, **conditional** means a device, target app, hosting or integration prerequisite remains, and **hold** means the requested behavior lacks an established path under the project constraints. All handset acceptance checks are pending.

| # | Feature | Judgment | Backend and acceptance criterion |
|---:|---|---|---|
| 1 | Phone air mouse | Hold system-wide | Raw in-air XY must reach app while another app is focused. Measure drift and latency. |
| 2 | Remote tapping | Conditional | Source plus consented accessibility. Confirm deliberate single tap on target. |
| 3 | Remote dragging | Conditional | Accessibility strokes and reliable release. Drag and verify cancel/release on disconnect. |
| 4 | Instagram scrolling | Conditional | Accessibility swipe. Test feed and Reels independently. |
| 5 | YouTube scrolling | Conditional | Accessibility swipe. Test feed, Shorts and fullscreen independently. |
| 6 | Custom air gestures | Conditional | Raw motion plus recognition. Compare foreground and cross-app results. |
| 7 | Volume | API | AudioManager with stream limits. Verify focused media behavior. |
| 8 | Brightness | API | Window-only setting or explicit system-write grant. Confirm restoration. |
| 9 | App switching | Conditional | Accessibility recents or explicit activity launch. Test One UI restrictions. |
| 10 | Quick settings | Conditional | Accessibility global action. Test supported states and locked screen. |
| 11 | Per-app profiles | Conditional | Local profiles and consented foreground package detection. Verify transitions. |
| 12 | Circle-to-ask-AI | Conditional | Consented capture, selection, provider. Verify protected windows and selection boundaries. |
| 13 | Translate selected regions | API | ML Kit OCR and translation models. Verify supported languages and offline reuse. |
| 14 | Gemini Live handoff | Conditional | User-visible app handoff. Confirm supported flow on installed version. |
| 15 | ChatGPT voice handoff | Conditional | Supported handoff or user launch. Validate installed app and account. |
| 16 | Hermes commands | Conditional | Scoped authenticated task endpoints. Test connectivity, deny unlisted task. |
| 17 | Object identification | Conditional | On-device classification or authorized hosted model. Record category limits. |
| 18 | Text explanation | Conditional | Local or authorized provider. Verify user-approved payload and cost. |
| 19 | Handwritten AI prompts | Conditional | ML Kit Digital Ink then user-reviewed prompt. Test language and correction. |
| 20 | Floating Air Command menu | Conditional | User-enabled overlay or accessibility overlay. Verify native menu coexistence. |
| 21 | Screen annotations | API | In-app canvas or consented capture. Verify coordinate mapping and rotation. |
| 22 | Handwriting recognition | API | Digital Ink model, with offline inference after download. Test stroke order. |
| 23 | Clipboard history | Hold for silent system-wide monitoring | Foreground/user-initiated imports feasible. Test clipboard access restrictions. |
| 24 | Gesture macros | Conditional | Scoped user-approved playback. Confirm cancel, lock and focus behavior. |
| 25 | Pressure shortcuts | API in app | MotionEvent pressure. Calibrate and verify threshold by pen/tool. |
| 26 | Configurable touch sequences | Conditional | Accessibility gesture dispatch. Verify timing bounds and cancellation. |
| 27 | Quick notes | API | Local Compose canvas, Room, optional platform note intent. Verify offline restore. |
| 28 | Windows air mouse | Conditional | Foreground pen stream and authenticated local companion. Verify Windows session policy. |
| 29 | Linux remote control | Conditional | Companion with compositor/input permissions. Test Wayland and X11 separately. |
| 30 | Wireless graphics tablet | Conditional | Send stylus samples to host tablet input stack. Verify pressure, tilt and latency. |
| 31 | Remote keyboard | Conditional | Authenticated host input, with key-release on loss. Verify layout and repeat. |
| 32 | Presentation remote | Conditional | Scoped next/previous host actions. Test presentation apps and reconnect. |
| 33 | SSH shortcuts | Conditional | Pinned host keys and explicit authorized destinations. Test mismatch rejection. |
| 34 | Hermes task launcher | Conditional | Allowlisted task IDs and explicit confirmation. Test service identity and denial. |
| 35 | Remote desktop controls | Conditional | Authorized RDP client/handoff. Verify independent credential storage and target seat. |
| 36 | Custom gesture training | Conditional | Local labeled samples and feedback. Measure held-out false positives. |
| 37 | Automatic mode switching | Conditional | Foreground focus and proven device signals. Verify safe disarm on loss. |
| 38 | Pen battery monitoring | Hold for dedicated battery | Prove valid pen-specific percentage against One UI. Missing value remains unknown. |
| 39 | Insertion/removal triggers | Conditional | Candidate OEM signal. Verify repeatability, polarity and spoof resistance before actions. |
| 40 | Haptic feedback, sensitivity calibration, false-activation prevention and profile import/export | API with input-dependent validation | Android vibration, local calibration and bounded versioned profiles. Test phone haptic behavior, drift, false triggers and malformed imports. |
