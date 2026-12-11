# Windowed Fullscreen

A client-side Minecraft Forge 1.8.9 mod that adds a **Windowed Fullscreen** toggle to Video Settings. On Windows, it changes Minecraft to a borderless window covering the full desktop, including the taskbar, without enabling exclusive fullscreen. The window is not topmost, so it can be switched behind other apps normally.

The toggle is saved in the Forge client configuration. Turning it off restores the window size, position, style, and display mode that were active before enabling it.

## Platform support

Borderless window management currently uses the Windows User32 API. On other operating systems the toggle is not shown.

## Build

Use JDK 8 and run `gradlew.bat build` (or `./gradlew build` on Unix-like systems). The mod jar is created in `build/libs`. ForgeGradle downloads the Minecraft/Forge development dependencies during the first build.
