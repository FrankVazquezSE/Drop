# Drop

An Android app that turns notifications into a black drop that falls from the front camera and opens into a card.

Drop is written in Kotlin with Jetpack Compose. The current version is 1.4.0.

## Features

- **Notification cards.** Tap a card to open its app, or swipe it away. Swipe down on a message to see the conversation and reply.
- **System alerts.** Small pills for charging, low battery, Wi-Fi, Bluetooth, USB, volume, alarms, camera and microphone use, and more. Each alert has its own icon, color, timing and on/off switch.
- **Music player.** Shows what's playing, with cover art, playback controls and lyrics that follow the song.
- **Camera gestures.** Tap, double tap, long press or swipe on the camera area to take a screenshot, switch on the flashlight, skip a track or open an app.
- **Themes.** Light and dark modes, two drop animations, two finishes and animated card backgrounds, including your own GIF.
- **Foldable support.** The drop lines up with the camera separately on the cover screen and the inner screen.

## Building

1. Clone the repo and open it in Android Studio.
2. Let Gradle sync.
3. Run the `app` configuration on a phone with Android 7.0 (API 24) or newer. Some features need a later version.

The app's setup screens walk through the permissions and lining the drop up with the camera.

## Permissions

| Permission | Why Drop uses it |
| --- | --- |
| Notification access | Reads new notifications so it can show them |
| Appear on top | Draws the drop over other apps |
| Accessibility (optional) | Puts the drop above the status bar and runs camera gestures |
| Bluetooth | Shows when a device connects or disconnects |
| Do Not Disturb access | Lets a camera gesture change Do Not Disturb or the ringer mode |
| Internet | Looks up lyrics and loads cover art |

When lyrics are on, Drop sends the song's title, artist, album and length to [lrclib.net](https://lrclib.net) to find them. Lyrics can be switched off in the app.

## Code overview

The source is in [`app/src/main/java/com/example/drop`](app/src/main/java/com/example/drop).

| File | What it does |
| --- | --- |
| `NotifLogger.kt` | Listens for notifications and decides which ones to show |
| `DropOverlay.kt` | Draws and animates the drop, pills and cards |
| `SystemAlerts.kt` | Watches battery, network, Bluetooth, sound and other system changes |
| `Alerts.kt` | Defines each alert and its settings |
| `Chats.kt` | Reads conversations for message cards |
| `Media.kt`, `Lyrics.kt` | Music player and lyrics |
| `Gestures.kt` | Camera gestures |
| `MainActivity.kt`, `AlertScreens.kt`, `Tour.kt` | Settings, setup and the interactive tour |
