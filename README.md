# Nantando

Nantando is an offline Android frontend foundation for a local game library. The current build lets you bookmark documents selected through Android's Storage Access Framework and remove bookmarks without deleting the original files.

**Emulation is not implemented.** No Nintendo Switch emulator core is included, so this app does not validate game formats or launch games. Graphics and controller controls are intentionally unavailable until a compatible core is integrated and verified.

## Build

Requirements: JDK 17, Android SDK Platform 35, and Gradle 8.9.

```sh
gradle --no-daemon assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions builds this APK on pushes to `main`, pull requests, and manual dispatch, then uploads it as the `Nantando-debug-apk` artifact for 14 days.

## Compatibility

The application targets Android 8.0 (API 26) and later. It has not been tested with an emulator core or validated for Nintendo Switch game compatibility. A real, legally compatible ARM64 core and its license/build requirements must be evaluated before game support can be claimed.
