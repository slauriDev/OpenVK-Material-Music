# OpenVK Material Music

**An independent Android music client for OpenVK.**

OpenVK Material Music is an unofficial Android application designed for listening to music through OpenVK instances, featuring a modern interface built with Jetpack Compose and Material 3.

<p align="left">
  <img src="https://img.shields.io/github/license/slauriDev/OpenVK-Material-Music?style=for-the-badge" alt="License">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Platform">
  <img src="https://img.shields.io/badge/Min%20SDK-27-orange?style=for-the-badge" alt="Minimum SDK">
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/github/last-commit/slauriDev/OpenVK-Material-Music?style=for-the-badge" alt="Last commit">
</p>

---

## Features

- **Music playback** — listen to music using the built-in Media3 player.
- **Music library** — browse and manage your music.
- **Search** — find tracks and other music content.
- **Offline playback** — download tracks and listen without an internet connection.
- **Multiple accounts** — save multiple OpenVK accounts and switch between them.
- **Multiple instances** — connect to different OpenVK servers.
- **Modern interface** — Material 3 design with smooth animations.
- **Appearance customization** — dark theme and dynamic color support.
- **Playback controls** — manage playback and your listening queue.

## Requirements

- Android 8.1 (API 27) or newer.
- An account on a supported OpenVK instance.
- Internet connection for online features.

## Building

### Requirements

- JDK 17
- Android SDK
- Gradle Wrapper

### Build APK

Clone the repository:

```bash
git clone https://github.com/slauriDev/OpenVK-Material-Music.git
cd OpenVK-Material-Music
```

Build the debug APK:

```bash
./gradlew assembleDebug
```

On Windows:

```bat
gradlew.bat assembleDebug
```

The resulting APK will be located in:

```text
app/build/outputs/apk/debug/
```

## Technology Stack

- **Kotlin** — primary programming language.
- **Jetpack Compose** — declarative UI toolkit.
- **Material 3** — application design system.
- **AndroidX Media3** — audio playback.
- **OkHttp** — network communication.
- **Coil 3** — image loading.
- **DataStore** — persistent application settings.

## Disclaimer

OpenVK Material Music is an independent, unofficial project and is not affiliated with or endorsed by the OpenVK development team.

OpenVK is an independent social networking platform. This application communicates with OpenVK instances through their APIs.

## Links

- [GitHub Repository](https://github.com/slauriDev/OpenVK-Material-Music)
- [Developer on GitHub](https://github.com/slauriDev)
- [Telegram Channel](https://t.me/OpenVKMusic)

## License

This project is licensed under the **GNU Affero General Public License v3.0**.

See the [LICENSE](LICENSE) file for details.
