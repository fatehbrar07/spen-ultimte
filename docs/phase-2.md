# Phase 2 foreground controls preview

Enable gestures in S Pen Ultimate and make the Phase 1 left-to-right entry stroke on the blue surface. The phone controls appear while Command Mode is armed. Tap a control with the pen or finger.

- Media volume uses Android's media stream. Device policy and fixed-volume devices can limit the result.
- Brightness presets affect the diagnostic window. Use **Use system brightness** to clear the override.
- Recent apps and Quick settings request Android accessibility global actions using the existing optional service. Enable it in **Accessibility settings** first. The action is requested only from a focused, armed window. Losing focus disarms Command Mode.
- The app records whether Android accepted a request or the control was unavailable. A request still needs physical verification on One UI.

System-wide air mouse, remote tap and drag, cross-app scrolling, airborne custom gestures and per-app profiles remain pending. The key prerequisite is an input backend proven to deliver pen signals outside the diagnostic activity while Samsung's native behavior continues to work. The menu runs in the diagnostic window. This preview uses the Phase 1 gestures and does not add a cross-app overlay.

Version 0.3.0 passed a clean build, nine JVM tests, signature and alignment checks, and lint with zero errors. Handset behavior remains untested. APK SHA-256 `7a4cc52851a4f282af111e52d92858e86f9354d044b343be80e7d523bb281689`.
