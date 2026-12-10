PROJECT: NANTANDO SWITCH OFFLINE

Professional Android Nintendo Switch Emulator Frontend & Integration

Act as a world-class Android developer, emulator engineer, Kotlin specialist, graphics performance engineer, and UI/UX designer.

Your mission is to develop a professional Android application named:

NANTANDO SWITCH OFFLINE

The target device is:

- TECNO Spark 10 (KI5q)
- Android 13
- MediaTek Helio G37 CPU
- PowerVR GE8320 GPU
- 8GB physical RAM + virtual memory expansion
- 128GB internal storage
- ARM64 Android architecture

IMPORTANT:
Do not claim that a Nintendo Switch emulator engine has been implemented unless a real, compatible emulator core is integrated and verified.
Build the application frontend, library manager, configuration system, and a genuine emulator integration architecture.

1. DEVELOPMENT TECHNOLOGY

Use:

- Android Studio
- Kotlin
- Jetpack Compose
- Gradle Kotlin DSL
- Android NDK and JNI when required by the selected emulator core
- Android Storage Access Framework
- Vulkan capability detection
- Material 3 design system

Build a native Android application.

2. APP DESIGN

Create a premium gaming interface with:

- Dark gaming theme
- Professional Nintendo-inspired gaming library layout
- Custom Nantando Switch branding
- Home screen with game cards
- Game library screen
- Emulator settings screen
- Controller configuration screen
- Performance profile screen
- About and diagnostics screen

Use smooth animations and lightweight UI components.

Avoid unnecessary heavy graphics and background services.

3. OFFLINE GAME LIBRARY

Implement:

- Local game file selection
- SAF document picker
- Local game library
- Game cover display
- Game title and file format detection where supported
- Recently played section
- Favorites
- Game search
- Game removal from library without deleting original files
- Local metadata storage
- Offline functionality without account registration

Support only formats accepted by the integrated emulator core.

Do not download copyrighted games automatically.

4. EMULATOR ENGINE INTEGRATION

Create a modular emulator interface:

EmulatorCore

- initialize()
- isCompatible()
- loadGame()
- startGame()
- pauseGame()
- resumeGame()
- stopGame()
- saveState()
- loadState()
- configureGraphics()
- configureController()

Create an EmulatorCoreAdapter abstraction.

Integrate a legitimate open-source emulator core only after checking:

- Android compatibility
- ARM64 support
- License
- Build requirements
- Graphics requirements
- Project maintenance status

If a compatible core is unavailable, implement a clear placeholder and document how to integrate a real core later.

Never simulate successful game emulation.

5. LOW-END DEVICE PERFORMANCE

Optimize for TECNO Spark 10.

Implement:

- Low graphics preset
- Balanced graphics preset
- Compatibility preset
- Configurable resolution scale
- Frame pacing options where supported by the engine
- Shader cache support where supported
- Background task minimization
- Memory usage monitoring
- Thermal status monitoring
- Battery usage optimization
- Optional game-specific settings

Do not force unsupported Vulkan features.

Detect the available graphics APIs and drivers at runtime.

Do not advertise fake FPS boosts or unsupported performance settings.

6. CONTROLLER SYSTEM

Implement:

- Touchscreen controls
- Virtual joystick
- A/B/X/Y buttons
- D-pad
- L/R and ZL/ZR buttons
- Start and Select
- Configurable button layout
- Bluetooth gamepad detection
- Gamepad mapping settings

Keep controls responsive and configurable.

7. ANDROID PERMISSIONS AND SECURITY

Use scoped storage and SAF.

Avoid unnecessary permissions.

Do not require root access.

Do not collect user game files or personal information.

Do not include hidden downloads or suspicious background processes.

8. PROJECT STRUCTURE

Create a clean modular project:

app/
core/
common/
storage/
graphics/
performance/
controller/
emulator-api/
emulator-adapter/
feature/
home/
library/
settings/
diagnostics/
about/

Use MVVM architecture.

Add dependency injection only where useful.

Use repository patterns for game library management.

9. ERROR HANDLING

Implement clear messages for:

- Unsupported game file
- Missing emulator core
- Unsupported graphics API
- Insufficient device resources
- Game loading failure
- Emulator crash
- Missing permissions

Do not silently crash.

10. BUILD REQUIREMENTS

Provide:

- Complete Android Studio project
- Gradle wrapper
- Kotlin source files
- AndroidManifest.xml
- Resource files
- README.md
- GitHub Actions workflow
- Debug APK build instructions
- Release APK build instructions
- ARM64 compatibility notes
- Emulator core integration guide

Use a stable Android Gradle Plugin and compatible Kotlin versions.

Verify all dependencies before using them.

11. TESTING

Create tests for:

- Game library
- File selection
- Settings persistence
- Controller configuration
- Emulator adapter
- Error handling

Run Gradle build and tests.

Fix all compilation errors.

12. FINAL DELIVERABLE

Produce a real, buildable Android Studio project.

Do not return pseudocode in place of required source files.

Do not claim that Nintendo Switch games work unless a real emulator core has been integrated and tested.

Provide the exact commands needed to build the APK.

Project name:
NANTANDO SWITCH OFFLINE

Package name:
com.nantando.switchoffline

Target:
TECNO Spark 10 Android 13 ARM64

Prioritize stability, honest compatibility reporting, lightweight design, offline operation, and maintainable architecture.
