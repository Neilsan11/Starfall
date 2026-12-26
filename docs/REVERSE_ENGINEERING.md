# Reverse Engineering Report — Sakura Optimized (`Sakura-optimized-release.apk`)

All facts below were collected statically via **REA (Reverse Engineer Anything)** and read-only binary inspection of the shipped APK. No target code was executed.

## 1. Artifact Identity & Evidence Ledger

| Artifact | Size (bytes) | SHA-256 | REA Evidence ID(s) |
|---|---:|---|---|
| `Sakura-optimized-release.apk` | 15,557,272 | `95e0581fc776cad34f1d73302094c799a4b23f479dc96f624c6f9792f44dcbeb` | `ev_0796c8c3b8ec94ca8d89e632ce71e9694a1714e2f4c188df86b15d8ef8e136ff` (inventory), `ev_7266e5f6b4ea0b7fcb23a13e99dfa4bc3da3f369cb2533e7d435b4d530f406e5` (signature) |
| `classes.dex` (DEX 038) | 7,587,196 | `9a319f0c04770b29e45ee8285e571098c143c37550ac620368d380396166bb96` | `ev_e7d0343f79748ec610ea01e899c9e5e5840843dba0fff735eb8e8c12a02b3fcb` |
| `AndroidManifest.xml` (AXML) | 20,964 | `4896617b3615ae6ebb99af02ff6a8a9fe3d0eaa796e1385ecd8648f26959665c` | `ev_e7d0343f79748ec610ea01e899c9e5e5840843dba0fff735eb8e8c12a02b3fcb` |
| `resources.arsc` | 1,054,420 | `f2829d2af283ac7077beaed2b0fc11fc1bd9253ff65cc3fea9f936520b0572a9` | `ev_e7d0343f79748ec610ea01e899c9e5e5840843dba0fff735eb8e8c12a02b3fcb` |
| `lib/arm64-v8a/libyuzu-android.so` | 23,631,312 | `5828a6ba78fb8a067dcbbcf8beb6cfb8c825ee50e6f75abcf895e7de1c5c6ee2` | `ev_f5b7d2072af0bb173925c89a699125a9977f187c6de5155d6c1efd162a1c42ca`, `ev_c2f5b5ee9a0f88e2d38c78cf26491ce3d37de3085f52f7639678acba56304027`, `ev_b039c3ee16b9fdb1feb90cae116f77caa912010717e37e28fe7e6473838c499c`, `ev_1f7f392e9623e12923f55b7222846b6e50b7e37cab63e2b2ada6445377d41943` |
| `lib/arm64-v8a/libhook_impl.so` | 269,144 | `8e49c208c7d32bf19d58be267bc89b992f368114489daf5a7e9113597e33ab60` | `ev_04516f50ac122ab2d16f2567411c81e50227650d394160d6d4b14eea822f2825`, `ev_fd0881a2edee41d4576916ef5dba9c913f92df7789fb06fafc8546c94d7bc9dd`, `ev_93d39cd4ce87140ffb5442045e4ce4446ff2cab81bff6bb9fff2cffb6654238e`, `ev_896808dfa2ffd3b349fb730cf12767db98c0987b227af09bb270069bdca5cef6`, `ev_0204f5f54a8a876157fc7c2986ba63d982f8fd8e8553bea2d3fbf5d147f39a8a`, `ev_af1a8ca3fe4e9fb11b7c2fc99592875901fc6aa7096c1248415b666c38a737c3` |
| `lib/arm64-v8a/libgsl_alloc_hook.so` | 4,536 | `60c00d3e6dc6a191d8ed000ee2b587e414512bf93743e1663aef4738826af74b` | `ev_a18b221a77061b11f60f025a1b8b7718ba246307acc407784db673f965eeac9c`, `ev_203f17a915b3c02a468505b9f8624b0ba32dab9f75d86102432d10d9fb43e647` |
| `lib/arm64-v8a/libmain_hook.so` | 4,424 | `f30480a19e486691d1d5bb55d6824406a7e62685b866c246aa1bb5a8faa3cd47` | `ev_d150e6f034d24b99331c8d6ed44be3d7ee3e6166ac301e68b48d790ffa6f2816`, `ev_817c4ebd29956c08f4c2b2ad7f784a16d1aecfcee483a3f0dfbaf62b0591388e` |
| `lib/arm64-v8a/libfile_redirect_hook.so` | 4,224 | `d2b008f2b8fd3070a76e3e83b9e3e98b09edc2273ab6b6f33d0197e204cfd6e7` | `ev_2ed949061c79d188458e99c83aff35b2391bc33f6f9327e4e43070cb34d5c5d0`, `ev_129b635fae2d823cbb4f8564cf525851f8a7a63e1dddc57d77b517f0df51091a` |

### APK Signing & Packaging Notes
- **Signature**: APK v2 only (`v1`, `v3`, `v3.1` absent), 1 signer certificate SHA-256 `8df1f82d23ab79fe8287add52270a15e0bf93da1f18ee5117d65fb282e44c91c`.
- **Obfuscation**: Resource entries include case-colliding names (e.g., `res/-r.xml` and `res/-R.xml`), and DEX classes have `SourceFile` stripped, though class, field, and method names under `org.yuzu.yuzu_emu.*` are preserved.

## 2. Native Toolchain & Binary Hardening

- **Toolchain (observed in ELF notes & `.comment`)**: Android NDK `r28c` (`13676358`), Clang `19.0.1`, LLD `19.0.1`, targeting `arm64-v8a` / Android API 26 (`libyuzu-android.so` build-id `bf713a3847f49633255a0521be7831bd42b0b10c`; `libhook_impl.so` build-id `3bc50eb5232d78741237842430adaae1e20bd13a`).
- **Hardening**:
  - `libyuzu-android.so`: NX enabled, RELRO + `BIND_NOW` enabled, stack protector (`__stack_chk_fail`), FORTIFY (`__memset_chk`), stripped (`SHT_SYMTAB` absent), AArch64 BTI/PAC disabled.
  - `libhook_impl.so`: NX enabled, RELRO + `BIND_NOW` enabled, stripped (`SHT_SYMTAB` absent).

## 3. AdrenoTools Hook Shim Analysis

The 3 small `.so` libraries act as thin `DT_NEEDED: libhook_impl.so` PLT/GOT tail-call trampolines (`ADRP` + `LDR` + `BR`):

| Shim Library | Exported Symbol(s) | Forwards To (`libhook_impl.so`) |
|---|---|---|
| `libfile_redirect_hook.so` | `fopen` | `hook_fopen` |
| `libmain_hook.so` | `android_dlopen_ext`, `android_load_sphal_library` | `hook_android_dlopen_ext`, `hook_android_load_sphal_library` |
| `libgsl_alloc_hook.so` | `gsl_memory_alloc_pure`, `gsl_memory_alloc_pure_64`, `gsl_memory_free_pure` | `hook_gsl_memory_alloc_pure_64`, `hook_gsl_memory_free_pure` |

Strings inside `libhook_impl.so` (`ev_af1a8ca3fe4e9fb11b7c2fc99592875901fc6aa7096c1248415b666c38a737c3`) show it implements:
- Linker namespace creation/exporting (`__loader_android_create_namespace`, `__loader_android_get_exported_namespace`, `__loader_android_link_namespaces`, `sphal`).
- Custom driver loading & fallback (`hook_android_dlopen_ext: loading custom driver`, `applied libgsl_alloc_hook`, `applied libfile_redirect_hook`).
- KGSL ioctl memory tracking on `/dev/kgsl-3d0` (`IOCTL_KGSL_GPUOBJ_FREE`, `IOCTL_KGSL_GPUMEM_GET_INFO`, `libgsl.so`, `vkbgsl.so`) and `exynos9810` / `ro.arch` / `ro.build.version.sdk` checks.
- Config initialization exports: `init_hook_param` and `init_gsl`.

## 4. Reconstruction Coverage, Decompilation & Remaining Gaps

- **Observed & Recovered Directly**:
  - Complete `AndroidManifest.xml` with resolved resource references (`@style/...`, `@string/...`, `@xml/...`, `@drawable/...`, `@mipmap/...`), package ID (`org.suyu.suyu_emu.optimized`), version (`34480547` / `fef77777f8`), permissions, activities, aliases, services, and providers (decoded via Apktool `3.0.3`, exit code `0`).
  - `1,294` decoded resource files under `app/src/main/res/` and `2` files under `app/src/main/assets/`.
  - `682` JADX-decompiled `.java` files under `app/src/main/java/org/yuzu/yuzu_emu/` (from `705` total `org.yuzu.yuzu_emu` files produced by JADX `1.5.7` `--deobf`, excluding `databinding` classes which ViewBinding regenerates from `res/layout/`). Note: JADX processed all `4,519` classes in `classes.dex` and exited with code `1` due to `223` method-level decompilation errors.
  - All **648** `libyuzu-android.so` dynamic exports (including 235 `Java_*` / `JNI_*` exports) and **523** C++ source paths under `suyu-mtk/src/` embedded in `libyuzu-android.so`.
  - Complete hook trampoline exports (`libfile_redirect_hook.so`, `libmain_hook.so`, `libgsl_alloc_hook.so`) and Ghidra `12.2` C decompilation of `libhook_impl.so` reconstructed into `native/hook_shim/src/hook_impl.cpp`.
  - Targeted Ghidra `12.2` decompilation and C++ reconstruction of Sakura's custom `libyuzu-android.so` modules resolved via `.eh_frame_hdr` and `.rodata` xrefs:
    - `NativeFreedrenoConfig` (`native/src/android/jni/native_freedreno.cpp`): all 16 JNI methods + `.freedreno.conf` / `freedreno_games/<program_id>.conf` parser, `setenv`/`unsetenv`, and comma-separated summary string.
    - `ArmRecomp` & `recomp_loader` (`native/src/core/arm/recomp/arm_recomp.{h,cpp}`, `native/src/android/jni/recomp_loader.cpp`): `/aot_cache/recompiled` + `/recompiled` `.so` loader (`recomp_image_lookup`, `recomp_image_set_base`, `recomp_image_index`), sorted 16-slot fast dispatcher, `SUYU_RECOMP_FORCE_MISS_AFTER`, `32`-entry PC trail, `recomp_coverage.txt` telemetry, and unresolved import traps (`0xFFFFFFFF00000000`).
    - `RendererMalikan` (`native/src/video_core/renderer_malikan/renderer_malikan.{h,cpp}`): `PanVK` (`0x14`) shortcut bypass, Mali Turbo profile & `b027dc42ce` `VK_EXT_conditional_rendering` workaround, and one-time performance defaults (`0x00e06340`).
    - `TileFlow` (`native/src/video_core/renderer_vulkan/vk_tileflow_stats.h`): 17-counter `TileFlowStats` struct and `600`-tick telemetry logger (`0x012f4aa0`).
- **Installed Permanent Tools Kept on Host**:
  - **Ghidra 12.2**: `C:\Users\minat\Tools\ghidra_12.2_PUBLIC` (with Adoptium JDK 25 at `C:\Users\minat\Tools\jdk-25\jdk-25.0.5.1+2`). Temporary JADX, Apktool, and Ghidra scratch project/script directories were removed after extraction.
- **Why Pure Recompilation Still Requires Manual Work**:
  - `libyuzu-android.so` (23.6 MB, stripped ARM64 C++20) decompiles in Ghidra to non-compilable C pseudocode without original headers, C++ templates, third-party dependencies, or CMake definitions; compiling a working `.so` requires merging an upstream `yuzu`/`suyu` C++ tree with the `suyu-mtk` deltas (`RendererMalikan`, `TileFlow`, `ArmRecomp`, etc.).
  - JADX output from `classes.dex` contains Kotlin-to-Java decompilation artifacts (`Intrinsics`, `$$serializer`, synthetic lambdas, `C0610x...` classes, merged synthetic helpers) and `223` method errors that must be cleaned up or ported back to Kotlin/Java to compile.
  - The host currently lacks an Android SDK, NDK (`r28c`), CMake/Ninja, and Gradle wrapper/distribution to build an APK locally.
