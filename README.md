# NightFiles — Android file manager

A modern-dark Android Studio starter app built with Kotlin + Jetpack Compose.

## Included
- Android Storage Access Framework folder permission (no broad storage permission)
- Browse folders and files within the selected tree
- Search current folder
- Sort by name, newest, largest, and type
- Grid/list toggle control (the current implementation uses a compact list layout)
- Create folders
- Rename and delete files/folders
- Open files with compatible Android apps
- File size/date metadata and recursive storage-used estimate
- Dark UI and file-type icons

## Build an APK
1. Install Android Studio (latest stable) on a computer.
2. Open this project folder in Android Studio.
3. Allow Gradle sync to finish.
4. Connect an Android phone with USB debugging enabled, or use an emulator.
5. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. Android Studio will show the APK output location.

## Important notes
- The app only sees the folder tree the user explicitly grants through Android's system folder picker. This is the recommended scoped-storage approach.
- Some protected Android folders (including parts of `Android/data`) may be unavailable due to Android restrictions.
- File operations depend on the selected storage provider; some providers may deny rename/delete operations.
- This is a functional starter version, not yet a Play Store release. ZIP create/extract, duplicate detection, encrypted vault, clipboard copy/move, favorites persistence, and a true grid view are not implemented in this first build.
