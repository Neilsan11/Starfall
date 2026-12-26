<div align="left">
  <img src="Banner.gif" width="50%">
</div>

[![Discord](https://img.shields.io/badge/Discord-Join%20Community-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/jR5te5ywnc)
[![Jump to Releases](https://img.shields.io/badge/⬇_JUMP_TO-RELEASES-8A2BE2?style=for-the-badge&logo=github)](https://github.com/Neilsan11/Starfall/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue?style=for-the-badge)](https://www.gnu.org/licenses/gpl-3.0)
[![Based on Suyu](https://img.shields.io/badge/Based%20on-Suyu-8A2BE2?style=for-the-badge)](https://github.com/suyu-emu/suyu)
# Starfall (Sakura Emulator Revival) — `org.suyu.suyu_emu.optimized`

**Starfall** is an open-source Android Nintendo Switch emulator frontend and native Vulkan/ARM64 fork built on the **Sakura** / **[suyu-main](https://github.com/suyu-emu/suyu-main)** codebase (`GPL-3.0-or-later`).

## Built Release APK
- **[Release/starfall-release.apk](Release/starfall-release.apk)** (`arm64-v8a`, Android API `26`–`36`, APK Signature Scheme v2 verified, `application-label: 'Starfall'`, `package: 'org.suyu.suyu_emu.optimized'`)
- **[Release/SHA256SUMS.txt](Release/SHA256SUMS.txt)** — SHA-256 verification digest for `starfall-release.apk`

## Features & Architecture
- **Starfall UI Redesign (`src/android/app/src/main/java/org/yuzu/yuzu_emu/ui/compose/`)**
  - Animated `StarfallBackdrop` (`theme/StarfallBackdrop.kt`) with twinkling stars, aurora glows, and continuous diagonal falling stars
  - Fluid iOS liquid-glass surfaces (`iosGlassSurface`, `iosSpringPress` in `theme/SuyuTheme.kt`, `common/SuyuScaffold.kt`, `games/GamesScreen.kt`, `games/GameDetailScreen.kt`, `settings/SettingsHomeScreen.kt`, `settings/SettingsListScreen.kt`, `screens/SetupScreen.kt`, `emulation/InGameMenu.kt`)
  - `Starfall` branding, launcher icons (`starfall.png` adaptive & mipmap assets), and `ic_starfall_brand`
- **Frame Generation & User-Provided `Lossless.dll` (`features/framegen/LosslessDllManager.kt`, `src/video_core/renderer_vulkan/vk_frame_generation.*`)**
  - Native Vulkan compute temporal frame-interpolation pass (`src/video_core/host_shaders/vulkan_frame_gen.comp` -> `FrameInterpolator` -> `PresentManager`) with `2x` / `3x` / `4x` multiplier, configurable `Motion Flow Scale` (`25%`–`100%`), and `Performance Mode`
  - Accessible in both **Settings → Graphics → Frame Generation (Lossless.dll)** and **In-Game Quick Settings**
  - **No proprietary `Lossless.dll` is bundled** in this repository or APK. Users import their own `Lossless.dll` via the Android document picker, which `LosslessDllManager` validates (PE `MZ`/`PE\0\0`, `0x8664`/`0xAA64`, `.rsrc` section, DXBC shader blobs & LSFG markers) and stores in app-private storage (`filesDir/framegen/Lossless.dll`)
- **Sakura Native Mali & TileFlow Modules (`src/video_core/`)**
  - `renderer_malikan/renderer_malikan.{h,cpp}` (`RendererMalikan`, Mali Turbo defaults, PanVK detection)
  - `renderer_vulkan/vk_tileflow_stats.h` (`TileFlowStats` render-pass counters)
  - `vulkan_common/vulkan_device.{h,cpp}` (Mali `VK_EXT_conditional_rendering` workaround, `force_static_vertex_input`)

## Building Android APK from Source
Requirements:
- JDK 21 (`JAVA_HOME`)
- Android SDK (`android-36`, Build-Tools `36.0.0`, NDK `28.2.13676358`, CMake `3.31.6`)
- `glslangValidator` on `PATH`

Create `src/android/local.properties` pointing to your Android SDK (`sdk.dir=...`), then run:

```powershell
cd src\android
.\gradlew.bat :app:assembleMainlineRelease --no-daemon --max-workers=4
```

## Documentation & License
- Reverse-engineering provenance from `Sakura-optimized-release.apk`: [docs/REVERSE_ENGINEERING.md](docs/REVERSE_ENGINEERING.md) and [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
- License: **GPL-3.0-or-later** ([LICENSE.txt](LICENSE.txt))


## Star History

<a href="https://www.star-history.com/?repos=neilsan11%2Fstarfall&type=date&legend=top-left">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=neilsan11/starfall&type=date&theme=dark&legend=top-left" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=neilsan11/starfall&type=date&legend=top-left" />
   <img alt="Star History Chart" src="https://api.star-history.com/chart?repos=neilsan11/starfall&type=date&legend=top-left" />
 </picture>
</a>
