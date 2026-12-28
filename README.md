<div align="center">

<img src="app/src/main/res/drawable-nodpi/ic_launcher_fg.png" width="180" alt="Heaven Cloud logo">

# Heaven Cloud

**Your personal cloud on Telegram, with the feel of a gallery app.**

[![Release](https://img.shields.io/github/v/release/Vashzumi/HeavenCloud?label=release)](https://github.com/Vashzumi/HeavenCloud/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Vashzumi/HeavenCloud/total?label=downloads)](https://github.com/Vashzumi/HeavenCloud/releases)
![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84)
[![MIT License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

[**Download the APK**](https://github.com/Vashzumi/HeavenCloud/releases/latest)

</div>

> [!IMPORTANT]
> This is an **unofficial** project, not affiliated with Telegram. Use it at your own risk.

Heaven Cloud stores your photos, videos and files in the **Saved Messages** of your own Telegram account and presents them as a gallery and file manager. The app has no server of its own.

## Screenshots

| Gallery | Files | Vault | Settings |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/galeria.jpg" width="200" alt="Gallery"> | <img src="docs/screenshots/arquivos.jpg" width="200" alt="Files"> | <img src="docs/screenshots/cofre.jpg" width="200" alt="Vault"> | <img src="docs/screenshots/config.jpg" width="200" alt="Settings"> |

## Features

### 🖼️ Gallery
- Photos and videos organized by date, in **mosaic** or **grid** view
- Viewer with zoom and a built-in video player
- Albums, favorites and tags
- Slideshow by folder

### 📁 Files
- Folders, search, and sorting by name, date or size
- Move, copy, rename and share
- Files above Telegram's size limit are **split into parts** (when uploaded from the Files tab)
- **Trash** with restore

### ☁️ Backup
- Automatic upload of the folders you choose, including in the **background**
- Upload and download notifications
- A thumbnail is sent with each photo, leaving the original untouched
- Keeps the date the photo was taken

### 🔒 Privacy
- App lock with fingerprint, face, pattern or PIN
- Authentication-protected **Vault**
- Option to hide the app in recent apps and block screenshots

### 🧹 Storage
- **Free up space** by deleting from your phone what is already backed up (Android 11+)
- Duplicate file finder
- Cache control

### 🎨 Appearance
- Light, dark and automatic themes, with **AMOLED** mode
- Liquid Glass and custom fonts

## Installation

1. Open the [latest release](https://github.com/Vashzumi/HeavenCloud/releases/latest).
2. Download the APK for your device:
   - `HeavenCloud-arm64.apk`: most current phones
   - `HeavenCloud-armv7.apk`: older 32-bit devices
3. Install it and sign in with your Telegram account.

If the app asks for an `api_id` and `api_hash`, create your own at [my.telegram.org](https://my.telegram.org/apps). Never share them.

## About your files' privacy

- Files are stored in Telegram's cloud **without end-to-end encryption**.
- The Vault protects access **inside the app only**. Anyone who gets into your Telegram account can still see the files in Saved Messages.
- Turn on **two-step verification** on your account.

## Building

The APK is built with GitHub Actions. Set these repository *Secrets*:

| Secret | Content |
|---|---|
| `KEYSTORE_BASE64` | Signing keystore in Base64 (alias `vault`) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `TG_API_ID` | Your Telegram `api_id` |
| `TG_API_HASH` | Your Telegram `api_hash` |

Built with **Kotlin**, **Jetpack Compose** and **TDLib**.

## License

Released under the [MIT](LICENSE) license.
