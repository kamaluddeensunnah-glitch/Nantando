# Nantando

Nantando is an offline Android frontend for bookmarking local documents. It uses Android's Storage Access Framework and stores library metadata locally. Search, favorites, recently accessed bookmarks, and optional cover art are supported; removing an entry does not delete the original document.

**Emulation is not implemented.** The JNI library in this repository is an explicit availability bridge, not an emulator. It reports that no compatible core is linked. File extensions are only classified as unverified candidates; no game file is validated or launchable. Graphics profiles, controller mapping, and gameplay input remain unavailable until a real backend supports them.

## Build

Requirements: JDK 17, Android SDK Platform 35, Android NDK `28.2.13676358`, CMake `3.22.1`, and Gradle 8.9.

```sh
gradle --no-daemon testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions installs the Android SDK/NDK, runs unit tests and builds the APK on pushes to `main`, pull requests, and manual dispatch, then uploads it as the `Nantando-debug-apk` artifact for 14 days.

## Compatibility

The application targets Android 8.0 (API 26) and later and reports Android-advertised Vulkan/OpenGL ES capabilities, process-device memory, supported ABIs, and connected gamepads. Those reports do not establish that an emulator renderer or controller backend can use them.

Core research, license/build findings, and the staged integration boundary are documented in [docs/CORE_INTEGRATION.md](docs/CORE_INTEGRATION.md). No games, firmware, or encryption keys are bundled or fetched.
