# Relay — Android Companion (Java)

A local Android command assistant. A standalone source project, with no AI API or backend. It launches YouTube searches or other supported destinations with Android intents. The user chooses and plays videos themselves; no automated playback or screen text extraction is implemented.

## Android Studio setup
1. Extract the ZIP. Open the folder relay-android in Android Studio (not the app subfolder).
2. Install Android SDK Platform 35, select JDK 17, and use Gradle 8.7 or a compatible Android Studio Gradle configuration. The project declares Android Gradle Plugin 8.6.1. A Gradle wrapper binary is not bundled; use a locally installed Gradle 8.7 or generate a wrapper with `gradle wrapper --gradle-version 8.7` in the project folder. Initial dependency sync requires internet.
3. Sync Gradle. Connect an Android device (Android 7+), enable USB debugging or use an emulator. Click Run, or Build > Build APK(s).
4. In Relay, enter "Play Brown Rang" or "Brown Rang bajao" and tap Send. YouTube opens its search results; choose the result manually.
5. For optional manual scrolling, tap Scroll control settings > Open settings. Enable Relay manual scroll controls in Installed/downloaded accessibility services. Reopen YouTube or a supported browser. Tap the floating up/down controls for one swipe each; tap × to hide. Disable the service any time in settings. Some Android devices restrict accessibility for sideloaded apps; follow Android's on-device security guidance. Do not enable untrusted apps.

## Website integration (same Android device)
Open website/relay-connect.html on the device where Relay is installed. Enter a query and tap Open on Android. The Android companion asks for confirmation before launching YouTube. The custom deep link is relay://search?query=URL_ENCODED_QUERY. It is deliberately restricted to YouTube searches and cannot run arbitrary commands. It does not connect devices across the internet; browsers may block custom-scheme navigation and require an explicit tap.

## Privacy and scope
- No account, AI API key, remote server, root access, screen data retrieval, or persistent background command listener.
- The service receives window-state package names and dispatches only user-requested up/down gestures on an allowlist (YouTube, Chrome, Firefox, Samsung Internet).
- Overlay position may vary by device. Gestures need physical user input, and are not guaranteed on every screen.
- App source and parser test are supplied; APK compilation and device testing have not been performed here (Android SDK, Gradle and javac unavailable).

## GitHub Actions APK
Open Actions → Build Relay APK → a successful run → Artifacts → Relay-debug-apk. Extract the ZIP to obtain the signed debug APK. This is a test build, not a production release.
