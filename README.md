# Raven App Control

<img src="docs/images/icon.png" alt="Raven App Control" width="112">

**Your apps. Your control.**

Disable and re-enable apps on AYN devices while preserving their installed files and data, with search, system-app filtering and protection for essential components.

**Current release: 1.3.2** · Package: `dev.raven.control` · Version code: `9` · License: **GPL-3.0-only**

[Download the APK](https://github.com/Rsotbiemrptson/Raven-App-Control/releases/download/v1.3.2/Raven-App-Control-1.3.2.apk) · [Release notes and checksums](https://github.com/Rsotbiemrptson/Raven-App-Control/releases/tag/v1.3.2)

## Features

- Use an app-disable switch: on means disabled; off means enabled.
- Search by app name or package; browse Enabled and Disabled.
- Show or hide system apps using the toggle beside Search.
- Protect Raven itself, Android essentials, platform-signed and non-launchable system components, shared identities, launchers, enabled keyboards, active accessibility services and device administrators.
- Shared Raven sidebar/card palettes, with light/dark appearance and a color wheel, RGB sliders, hex input and six preset dots.
- Works offline without ads, analytics, internet permission or a background monitoring service.

## Compatibility

Tested on **AYN Odin 3 running Android 15** and previously on **Odin 2 running Android 13**, in the device owner's profile. Requires the working AYN factory `PServerBinder` root service. Other models and firmware require hardware compatibility testing. It does not root a device or install a root manager. A generic `su` backend is not included.

Android 11/API 30 or later is required to install. Meeting that Android version alone does not establish factory-root compatibility.

## Install and use

1. Download the APK from [Releases](https://github.com/Rsotbiemrptson/Raven-App-Control/releases).
2. Open it on your device and allow installation from your chosen file manager if Android asks.
3. Open Raven App Control and wait for **AYN root connected**.
4. Turn an app's Disable switch **on** to disable it. Open **Disabled** and turn the switch **off** to enable it again.

Disabled apps retain their installed files and data. Android keeps the disabled state across restarts; Raven does not need to stay running. The System apps switch beside Search applies to both lists.

**Re-enable apps before uninstalling Raven.** Uninstalling the controller does not undo Android's disabled-app settings. Android's App info screen may offer Enable; an authorized ADB connection can also restore a package with `adb shell pm enable --user 0 PACKAGE`.

Disabling a system app can affect features that depend on it. Protected-app rules are conservative, not a complete dependency map for every firmware. Raven asks before disabling other system apps and verifies the resulting state with Android.

## Verify the download

Compare the APK's SHA-256 with the release's `SHA256SUMS.txt`:

```powershell
Get-FileHash .\Raven-App-Control-1.3.2.apk -Algorithm SHA256
```

Version 1.3.2 SHA-256:

```text
ddff026e3299a979382f1d628f66dacf94bd1e135213183a9295b99d6b06553e
```

Release signing-certificate SHA-256:

```text
05ffc7ff791cc573abd83a9d35fef0f2b0f4559b5897ea934af92414fad41046
```

## Source and builds

The repository includes the app's Java source, resources, manifest, portable Windows build script and device-test sources. No private signing material is included. Local builds use a separate development key and cannot replace the published APK without uninstalling it first.

See [Building](docs/BUILD.md), [Testing](docs/TESTING.md) and [Architecture](docs/ARCHITECTURE.md).

## Version 1.3.2

Updates the shared Raven layout, theme controls, six-color picker, visible toggle tracks and approved family icon. Tested in both orientations and themes on Odin 3. Version 1.3.0 remains the rollback. See [Changelog](CHANGELOG.md).

## License

Licensed under **GPL-3.0-only**, matching Raven Backup. See [LICENSE](LICENSE).

## Repository layout

- `src/`, `res/`, `AndroidManifest.xml`: app source and resources.
- `build.ps1`: portable Windows build with local development signing by default.
- `tests/` and `scripts/`: disposable fixture sources and verification helpers.
- `releases/v1.3.2/`: checksum, certificate fingerprint, license and release notes. APKs are available from GitHub Releases.
- `docs/`: installation, usage, recovery, removal, build, testing and publishing guides.

See [Release status](RELEASE-STATUS.md), [Contributing](CONTRIBUTING.md), [Security](SECURITY.md) and [Third-party notices](THIRD_PARTY_NOTICES.md).
