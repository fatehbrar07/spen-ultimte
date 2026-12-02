# Phase 4 quick notes preview

Open **Quick notes** from the diagnostic home. Choose **New note**, enter text and tap **Save**. Tap a saved note to edit it or delete it after confirmation. The note editor accepts text from the phone keyboard, including handwriting-to-text if the installed keyboard provides it. Saved notes are local to this app and use an app-private Room database. The editor asks before discarding edits through its Back control. The editor retains unsaved drafts across rotation in version 0.5.2. Unsaved drafts are cleared if Android ends the app process.

This preview covers typed quick notes. Native stroke storage, handwritten recognition, annotation, clipboard history and gesture macros remain pending. The notes build adds Room 2.6.1 and Kotlin Symbol Processing 2.0.21-1.0.28. Exact versions and hashes are in the Gradle lock and verification files.

## Device acceptance

Create a note, close and restart the app, and confirm that it is still present. Edit it and confirm it remains a single record. Cancel deletion, confirm the note remains, then confirm deletion and reopen the list. Check that the back button prompts when an edited draft is unsaved. These tests require Android runtime access and have not yet been run.

Version 0.5.0 assembled with a full Temurin JDK 21 and passed the 11 existing JVM tests, lint, APK signature and alignment checks. APK SHA-256 `3b6d84d43c4c7643a50c1a49dd7fbb0b2ba844f1b1304ab976621c6e3fd466f4`.

## Importing text

In **Quick notes**, tap **Paste into new note** to load plain text from the current clipboard into an unsaved draft. Review it and tap **Save** to keep it. This is a manual clipboard history workflow with one saved note per import. The app reads the clipboard only when you press this button.

On the screenshot OCR screen, tap **Save text to Quick notes** to keep the recognized text. Each press saves a new note. Text over 16,000 characters requires selecting a smaller source region or copying an excerpt into the editor.
