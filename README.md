# IME Switcher

A Quick Settings tile for opening Android's built-in input method picker. It replaces the old persistent notification service.

## Install and add the tile

1. Install the APK.
2. Open **IME Switcher** once.
3. On Android 13 and newer, accept the system prompt to add the tile.
4. If the prompt is unavailable, open Quick Settings, choose **Edit**, and add **IME Switch** manually.
5. Tap **IME Switch** whenever you need to change the active keyboard.

The app does not run a foreground notification service and does not require notification permission.

## Build

Open the project in Android Studio and build the `app` module. The project uses Kotlin and Gradle.

## Notes

- The tile invokes Android's native input method picker.
- Android 14 and newer use the PendingIntent-based TileService activity launch API.
- On Android versions below 13, add the tile manually from the Quick Settings editor.
