# Architecture Overview — Sakura Optimized (`suyu-mtk`)

## 1. Lineage & Identity
- **App Name**: `Sakura Optimized`
- **Package ID**: `org.suyu.suyu_emu.optimized`
- **Original Repository Reference** (in `classes.dex` & `resources.arsc`): `https://github.com/911TOAST/Sakura`
- **Codebase Base**: `suyu-mtk` (Suyu / Yuzu Android fork with MediaTek/Mali & Adreno driver extensions)

## 2. Kotlin / Android Package Map (`org.yuzu.yuzu_emu`)

Recovered from `classes.dex` (`1,114` classes under `org.yuzu.yuzu_emu`):

- **Root**: `NativeLibrary`, `YuzuApplication`
- **Activities**: `EmulationActivity`, `DiscordPresenceActivity`, `DiscordOAuthCallbackActivity`, `WallpaperContributionActivity`
- **UI & Theming (`ui.*`)**:
  - `ui.main.MainActivity` (+ launcher aliases `MainActivityDark`, `MainActivityNeon`, `MainActivityPoly`)
  - `ui.theme`: `SakuraActivity`, `SuyuM3Kt`, `ThemeController`, `ThemeSpec`
  - `ui`: `GamesFragment`, `MidScreenSwipeRefreshLayout`, `MotionBlur`
  - `views`: `CarouselRecyclerView`, `FixedRatioSurfaceView`, `GradientBorderCardView`
- **Performance Dashboard & Auto-Tune (`features.dashboard`)**:
  - `PerfDashboardActivity`, `AutoTuneEngine`, `AutoTuneSheetKt`, `TweaksSheetKt`, `BenchmarkResult`, `FrameStats`, `SystemStats`, `TuneConfig`, `TuneLever`, `TuneReport`, `TuneTarget`
- **Game Music Player (`features.music`)**:
  - `MusicActivity`, `GameMusicPlayer`, `YoutubeMusicSource` (NewPipeExtractor)
- **Settings (`features.settings`)**:
  - `model`: `AbstractSetting`, `AbstractBooleanSetting`, `AbstractByteSetting`, `AbstractIntSetting`, `AbstractLongSetting`, `AbstractShortSetting`, `AbstractStringSetting`, `BooleanSetting`, `ByteSetting`, `IntSetting`, `LongSetting`, `ShortSetting`, `StringSetting`, `Settings`
  - `model.view` & `ui`: `SettingsActivity`, `SettingsSubscreenActivity`, `SettingsFragment`, `SettingsSearchFragment`, `GpuUnswizzleDialogFragment`, `WallpaperViewModel`
- **Input (`features.input`)**:
  - `NativeInput`, `YuzuInputDevice`, `YuzuInputOverlayDevice`, `YuzuPhysicalDevice`, `YuzuVibrator`, `model.*`
- **Driver Fetcher & Playtime Stats**:
  - `features.fetcher`: `DriverGroupAdapter`, `ReleaseAdapter`
  - `features.stats`: `PlaytimeStatsActivity`, `PlaytimeStore`, `PlaytimeData`, `GamePlaytime`
- **Networking & Discord (`network`)**:
  - `NetPlayManager`, `NetDataValidators`, `DiscordOAuth`, `DiscordAuthCoordinator`, `DiscordPresence`, `DiscordArtUploader`, `DiscordAssetRegistrar`, `PresenceCustomization`
- **Wallpaper Engine (`utils.background`)**:
  - `WallpaperRepository`, `WallpaperRenderer`, `WallpaperHttp`, `SecureBackgroundStore`, `WallpaperContributions`, `BackgroundCatalog`, plus providers: `Wallhaven*`, `WaifuPicsResult`, `Nekos*`, `SafebooruPost`, `PicsumPhoto`, `Bing*`, `Wikimedia*`
- **Updater & Utilities (`updater`, `utils`)**:
  - `APKInstaller`, `AppInstallReceiver`, `NativeConfig`, `NativeFreedrenoConfig`, `GameMetadata`, `GpuDriverHelper`, `DriverResolver`, `FreedrenoPreset`, `FreedrenoPresets`, `FreezeWatchdog`, `ShaderCacheShare`, `StorageCleanup`, `SuyuMotion`, `FontManager`, `ForegroundService`

## 3. Native Module Layout (`suyu-mtk/src/`)

523 source file paths were recovered from `libyuzu-android.so` diagnostic strings:

- `android/app/src/main/jni/`: `native.cpp`, `android_config.cpp`, `emu_window/emu_window.cpp`, `native_config.cpp`, `native_freedreno.cpp`, `native_input.cpp`, `native_log.cpp`, `recomp_loader.cpp`
- `audio_core/`: `adsp/`, `in/`, `opus/`, `out/`, `renderer/`, `sink/` (`cubeb_sink.cpp`, `oboe_sink.cpp`)
- `common/`: `android/applets/`, `android/multiplayer/`, `fs/`, `net/`, `fiber.cpp`, `host_memory.cpp`, `settings.cpp`, `signal_chain.cpp`
- `core/`:
  - `arm/dynarmic/` (`arm_dynarmic_32.cpp`, `arm_dynarmic_64.cpp`, `dynarmic_cp15.cpp`)
  - `arm/nce/` (`interpreter_visitor.cpp`, `patcher.cpp`)
  - `arm/recomp/` (`arm_recomp.cpp`)
  - `crypto/`, `debugger/`, `file_sys/`, `frontend/applets/`, `hle/kernel/`, `hle/service/` (Switch IPC services), `internal_network/`, `loader/`, `memory/`
- `dynarmic/`: ARM32/ARM64 JIT frontend & ARM64 backend
- `frontend_common/`: `config.cpp`, `firmware_manager.cpp`, `play_time_manager.cpp`
- `hid_core/` & `input_common/`
- `network/`: `announce_multiplayer_session.cpp`, `network.cpp`, `room.cpp`
- `shader_recompiler/`: Maxwell frontend, IR optimization passes, SPIR-V backend
- `video_core/`:
  - `engines/`, `host1x/`, `macro/`, `texture_cache/`, `textures/`, `vulkan_common/`
  - `renderer_vulkan/` (including `vk_tileflow_stats.h`, `vk_spirv_patches.cpp`)
  - `renderer_malikan/` (`renderer_malikan.cpp` — Mali/MTK Vulkan fast path)
- `web_service/`: `announce_room_json.cpp`, `verify_user_jwt.cpp`, `web_backend.cpp`
