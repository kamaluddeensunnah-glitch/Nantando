# Emulator core integration status

**Status: no emulator core is integrated.** The C++ shared library is a small JNI availability bridge that reports this honestly; it does not parse or emulate games. The Kotlin `EmulatorCore` API defines the frontend boundary for lifecycle, game loading, graphics configuration, controller configuration, and save-state operations. Calls through the current adapter fail as unavailable.

## Candidate research

Research reviewed on 2026-12-14.

The Lemon Project was inspected through its [public GitHub mirror](https://github.com/Ghael-V/Lemon-Project), whose README points to its [canonical project repository](https://git.lemon-emu.org/lemon/Lemon-Project):

- Its README describes an Android-only Switch emulator, and the Android app build config filters native builds to `arm64-v8a`. The source uses Android Gradle/CMake and declares NDK `28.2.13676358`.
- Its README says GPL-3.0-or-later, with inherited yuzu/Eden code carrying GPL-2.0-or-later notices. Redistribution/linking would require a complete review of the applicable licenses and reciprocal source-distribution obligations.
- Although the project has added Mali support, its README explicitly says it has no PowerVR-specific code paths and describes its supported target as Adreno and Mali. The target device named in this project's requirements uses a PowerVR GE8320 GPU. This is a material renderer/driver mismatch, so Lemon is not selected for Nantando's target.
- The project also has a substantial native CMake dependency/build surface. Its Android build scripts configure bundled dependencies and its Gradle configuration builds native ARM64 code; this is not a small drop-in library dependency. A future trial would need a pinned source revision, license inventory, reproducible native build, device-specific Vulkan validation, and separate performance/compatibility testing.

Skyline was also reviewed as a historical Android ARMv8 project. Its current [repository README](https://github.com/skyline-emu/skyline) says development ceased and source was removed from owner-controlled branches and tags; repository metadata currently reports no detected license. The README describes its historical license as MPL-2.0, but that is not enough to establish a buildable, redistributable source revision or audit inherited components, so Skyline is not a viable integration candidate.

This investigation verifies one Android/ARM64-capable candidate (Lemon), but not a legally and technically suitable core for the target PowerVR device. No core source, proprietary firmware, keys, or game content is copied into this repository.

## Current boundaries

- Storage Access Framework document URIs remain bookmarks; the app does not copy or modify game files.
- `.nsp`, `.xci`, `.nsz`, and `.xcz` suffixes are shown only as candidate extensions. Content integrity, encryption, format validity, and core compatibility cannot be established without a selected emulator core.
- Android Vulkan feature/version and OpenGL ES version are device-reported diagnostics, not proof that the core can render with those APIs. No graphics profile is applied.
- Android gamepad enumeration is diagnostic only. Touch/gamepad events are not forwarded, and mappings are not active.
- The core boundary accepts document URIs rather than filesystem paths, preserving scoped-storage compatibility. A real adapter must arrange safe descriptor access and any core-specific content pipeline.
- The runtime ABI and memory values are reported for diagnostics; they are not performance promises or gameplay compatibility results.

## Integration gate and next milestone

Before adding a core, identify a maintained source and exact revision; verify its license and all bundled dependency licenses; verify Android ARM64, renderer/driver, and NDK/CMake requirements against supported devices; then build it reproducibly and test legal user-owned content on real hardware. Do not mark a game playable until the core validates and loads it successfully.

The next recommended milestone is a compatibility spike on a supported GPU/backend: build a legally reviewed core as a separate ARM64 native target, implement the JNI lifecycle and SAF file-descriptor handoff, and prove initialization plus a verified test case on device. Until a candidate supports PowerVR or the target hardware changes, keep the frontend/core separation and unavailable status.
