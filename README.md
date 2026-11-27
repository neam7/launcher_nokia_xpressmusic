<p align="center">
  <strong>English</strong> ·
  <a href="docs/README_ES.md">Español</a> ·
  <a href="docs/README_IT.md">Italiano</a> ·
  <a href="docs/README_PT.md">Português</a> ·
  <a href="docs/README_FR.md">Français</a> ·
  <a href="docs/README_DE.md">Deutsch</a>
</p>

# XpressMusic Launcher

A free Android launcher in the style of the XpressMusic music phones, with **two interfaces to choose from**: keypad (with side music keys) or touch.

> Independent fan project, **not an official Nokia product** and not affiliated with or endorsed by Nokia. All brands belong to their owners.

## In motion

<table>
<tr><td><img src="docs/images/en/player.gif" width="200" alt="XpressMusic Launcher: player"></td></tr>
</table>

## Screenshots

<table>
<tr><td><img src="docs/images/en/home.png" width="200" alt="XpressMusic Launcher: home"></td><td><img src="docs/images/en/menu.png" width="200" alt="XpressMusic Launcher: menu"></td><td><img src="docs/images/en/music.png" width="200" alt="XpressMusic Launcher: music"></td><td><img src="docs/images/en/playing.png" width="200" alt="XpressMusic Launcher: playing"></td></tr>
</table>

<table>
<tr><td><img src="docs/images/en/touch-home.png" width="200" alt="XpressMusic Launcher: touch-home"></td><td><img src="docs/images/en/touch-menu.png" width="200" alt="XpressMusic Launcher: touch-menu"></td><td><img src="docs/images/en/touch-playing.png" width="200" alt="XpressMusic Launcher: touch-playing"></td></tr>
</table>

## Features

- Keypad interface with the red side strip: ⏮ ⏯ ⏭
- Touch interface with contacts bar, shortcuts, media key and slide to unlock
- Own music player: artists, albums, playlists, shuffle, repeat and equalizer
- Music keeps playing with the screen off, with controls in the notification
- Music keys also control other music apps
- 7 color themes and 3 wallpapers
- Own messaging, contacts, call log and gallery
- 8 games, simulated radio, connections panel and secret codes
- Works on any screen size, including foldables

Switch interface in `Settings` → `Interface`. To see the title of a song playing in another app, notification access is required.

## Requirements

Android 12 or later. The app itself is available in **English and Spanish**.

## Install

1. Download the APK from [Releases](../../releases).
2. Open it on your phone and allow installing apps from that source.
3. Open the app and, if you want it as your home screen, go to `Settings` → `Set default launcher`.
4. If Android shows **Restricted setting** when enabling notification access or the lock service: open the app info, tap `⋮` → `Allow restricted settings`, and try again.

The keypad lock prevents accidental presses; it is not a security feature. Android's own screen lock does that.

## Permissions

The sensitive permissions are **optional**: each one is requested only when you use that feature, and the launcher keeps working if you say no.

| For | What it is used for |
|---|---|
| Music, media playback service | Playing your songs, also with the screen off. |
| Contacts, SMS, call log, phone | Built-in contacts, messaging, log and calls. It always asks before sending an SMS; emergency numbers go to the system dialer. |
| Photos | Built-in gallery. |
| Notification access | Showing your notifications on the home screen. |
| Accessibility service | Only to turn the screen off when locking. It does not read the screen. |
| Phone state, Bluetooth, Do Not Disturb, system settings | Dual SIM icons and the connections panel (profiles, brightness, rotation, Bluetooth). |
| Vibration, network state | Key vibration and the Wi-Fi icon. |

## Privacy

The app **does not request internet access**: no ads, no analytics, no accounts. Notifications are kept in memory only, are never saved or sent, and are not shown while the phone is locked.

## Build from source

Needs a JDK and the Android SDK (Android Studio includes both).

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Author

Neftalí Angeles Montaño
