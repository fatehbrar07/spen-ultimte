# Phase 3 local screenshot OCR preview

Select **Read a screenshot**, then **Choose image**. Pick a screenshot using the system photo picker. Drag over a rectangular area with the pen or finger and choose **Read selection**. With no selection, use **Read full image**. Recognized text is selectable. Leaving the OCR screen discards the app's in-memory image, selection, and result.

The preview uses Google's bundled ML Kit Latin text-recognition model (16.0.1). The app processes the selected pixels locally and downscales long edges above 2560 pixels. The photo picker may show images from a system-configured cloud provider. The app consumes only the image the user selects. No image or recognized text is passed to another app or AI provider by this workflow.

This preview covers user-selected image OCR. Live screen capture, circle-to-ask, translation, explanation, object identification, handwriting prompts, Gemini Live, ChatGPT voice and Hermes integrations are pending. Recognition quality and photo-picker behavior on the SM-S928W require physical testing.

Version 0.4.0 passed a clean build, 11 JVM tests and lint with zero errors. Signature and APK alignment verified. The packaged manifest requests neither Internet nor network-state access. APK SHA-256 `b91b6b832bd9407797fb5583f241c88fd8efada84610be722b4e1af4f72c9dc8`.
