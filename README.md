# AimAssist Pro — Android project

Native Android app with a customizable crosshair preview and an optional visual overlay.

## Build APK with GitHub Actions
1. Upload the contents of this project to your GitHub repository (keep the `AimAssistPro` folder contents at the repository root).
2. Open **Actions** in GitHub.
3. Select **Build Android APK**.
4. Tap **Run workflow** (or push a commit to `main` / `master`).
5. When the run succeeds, open it and download the `AimAssistPro-debug-apk` artifact.

## Build locally
Open this project in Android Studio with JDK 17 and Android SDK Platform 36 installed, then run:
`gradle assembleDebug`

The APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

## Use
- Install the debug APK on your Android phone.
- Open AimAssist Pro and customize the crosshair.
- Tap **تفعيل المؤشر العائم** and grant Android's “Display over other apps” permission.
- Return to the app and tap the activation button again.

## Build correction
Java and Kotlin are both explicitly configured to target JVM 17. This addresses the build log error where Java compilation targeted 1.8 while Kotlin targeted 17. The workflow uses Gradle 8.11.1, which is compatible with the Android Gradle Plugin version in this project.

## Notes
- This is a native Android implementation based on the files in the supplied archive.
- The overlay is a visual aid only; it does not read game memory, automate input, or modify games.
- Android and individual apps/games may restrict overlays. The overlay is not guaranteed to appear in every app.
