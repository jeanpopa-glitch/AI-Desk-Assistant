# AI Desk Assistant — Android starter project

Target device: Samsung Galaxy A53 (Android). Package: `ro.aideskassistant`.

## Included in this first prototype
- Always-on-screen while the app is in the foreground (`FLAG_KEEP_SCREEN_ON`).
- Animated face with two eyes and a mouth.
- Romanian Android speech recognition and Romanian text-to-speech (device language services required).
- Wake phrase prototype: “Salut, asistent”, then a follow-up command.
- Voice command “Privește” opens the rear camera, displays the camera preview and captures one image.
- Visible in-app camera status while camera is active.

## Important limitations of this prototype
- This is Android Studio source code, not a compiled APK. The build environment used to prepare this project does not have the Android SDK or Gradle installed.
- It does not yet send messages or photos to OpenAI. A secure backend is required for the OpenAI Realtime API or Responses API. Do not put an OpenAI API key in the APK.
- Android speech recognition is not a guaranteed always-on wake-word engine. The current prototype listens while the app is open and restarts recognition after results/errors. For reliable long-running wake-word operation, use a dedicated on-device wake-word engine and a correctly declared foreground service, subject to Android/Samsung battery and microphone restrictions.
- Android 14+ restricts starting microphone foreground services from the background. Start voice mode while the app is visible and keep its persistent notification/permissions enabled in the production version.
- Camera is activated only after the user says “Privește” or taps the button. The preview is visible while the camera is active. The app does not record continuously.

## Build the APK
1. Install Android Studio on a computer.
2. Open this `AIDeskAssistant` folder in Android Studio.
3. Allow Gradle sync and install Android SDK Platform 35 if prompted.
4. Connect the Samsung Galaxy A53, enable Developer options and USB debugging, or use Build > Build Bundle(s) / APK(s) > Build APK(s).
5. The debug APK is normally created at `app/build/outputs/apk/debug/app-debug.apk`.
6. Install it on the phone and grant microphone and camera permissions.

## Next development step
Configure a small HTTPS backend that holds the OpenAI API key, creates short-lived Realtime API client credentials, relays conversation events, and accepts a still image only after the explicit “Privește” command. The Android app should connect to that backend, not directly to a permanent secret key.
