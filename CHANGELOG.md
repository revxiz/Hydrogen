# Changelog

All notable changes to Hydrogen are documented in this file.

## [1.3.0] - 2026-12-02

### Added
- Native zero-dependency in-game configuration screen (`AbstractHydrogenConfigScreen` + per-version renderers) accessible from Mod Menu (Fabric/Quilt) and `/hydrogen config` across all loaders.
- Zero-allocation `StutterTracker` attributing frame hitches (`GC_PAUSE`, `DRS_TRANSITION`, `VRAM_PRESSURE`, `SERVER_TICK`, `WORLD_BURST`, `RENDER_SPIKE`) with `/hydrogen stutters [clear]` and optional hitch logging (`diagnostics.stutterLog.enabled`).
- Split CPU/GPU bottleneck detection (`BottleneckDetector`, non-blocking OpenGL `GpuTimerQuery`, `CpuThrottleController`) and gameplay activity profiles (`ActivityProfileTracker`).
- Live corner Mini-HUD overlay with frametime sparkline (`/hydrogen hud`, optional hotkey) and anonymized bug report exporter (`/hydrogen report`).
- 1% low FPS, frame pacing score, spike-resilient DRS (`drs.spikeGuard`), Old Gen and allocation-rate telemetry, optional second F3 line (`hud.f3.detailed`), `/hydrogen memory`, and `/hydrogen doctor` with Java 25-aware JVM flag recommendations.

### Changed
- Defaulted `gc.enabled` to `auto`, enabling explicit GC coordination only on confirmed concurrent collectors (`ZGC`, `Shenandoah`, or `G1` with `-XX:+ExplicitGCInvokesConcurrent`).
- Switched GC triggers from total heap occupancy to post-GC Old Gen occupancy via `MemoryPoolMXBean.getCollectionUsage()` and JMX `memoryUsageAfterGc`.
- Hardened calibration with a `SETTLING` phase, one-shot automatic post-warmup recalibration, and atomic hardware-fingerprinted baseline persistence (`config/hydrogen-baseline.properties`).

### Fixed
- Fixed 3D world black screen (with HUD still visible) on OpenGL 3.2 (`CasUpscaler`/`RenderScaler`: saved and unbound GL33 sampler objects on unit 0, preserved `GL_COLOR_WRITEMASK` and `GL_READ_FRAMEBUFFER`, disabled scissor during fallback blits, routed state through `GlStateManager`, added NaN guards in CAS shader).
- Fixed 3D world black screen on Blaze3D/RenderPearl (`ModernRenderBridge`/`RenderScaler`: `.withCull(false)` on CAS pipeline, explicit Reverse-Z and standard depth/color clears, same-frame `TRACY_BLIT` fallback, 4-frame deferred target retirement, post-effect pausing, `drs.allowWithSodium=auto`, `compat.disableDrsOnVulkan=true`, and `GameRenderer.resize` restoration guard).
- Fixed ~230 ms stop-the-world GC freezes on G1 by preventing `System.gc()` calls without concurrent explicit GC and enforcing a 50 ms STW session safety breaker.
- Fixed `FastTrig.sin(double)` / `cos(double)` large-input wrapping to match vanilla `Mth`, and made `FastTrigMixin` respect master/feature toggles.
- Protected critical vanilla texture namespaces (`environment/`, `effect/`, `colormap/`, `font/`, `misc/`) from VRAM texture eviction.

## [1.2.0] - 2026-10-04

### Added
- Single-pass AMD FidelityFX CAS sharpening for Dynamic Resolution Scaling across OpenGL 3.2, Blaze3D, and RenderPearl.
- Zero-allocation conservative 3D DDA wall occlusion culling (`OcclusionCache` + `ChunkCachedVoxel`) for entities, block entities, and particles.
- Depth-2 interior leaf culling, adaptive particle budgeting, distant entity shadow culling, and outer-ring ambient `animateTick` throttling.
- `IdleController` (FPS cap, chunk mesh pause, and CPU boost release when minimized, unfocused, or paused).
- Dynamic simulation distance scaling under sustained server MSPT overload without modifying visual render distance or `options.txt`.
- Bit-exact early-pruned Voronoi biome lookup, quadrant-folded trig LUT, and bounded 4096-slot lock-free NBT `StringPool`.
- Proactive compatibility engine (`CompatRegistry`, `HydrogenMixinPlugin`, runtime circuit breakers) covering 35+ mods.
- Client-side `/hydrogen` (`/hy`) commands and right-hand F3 summary line.
- Minecraft 26.3 support (SDL3 + RenderPearl `DeviceInfo`), stable NeoForge 26.3 support, and Linux DRM sysfs VRAM fallback.

## [1.1.0] - 2026-08-18

### Added
- Multi-version, multi-loader build matrix covering Minecraft 1.20.1 through 26.2 across Fabric, Quilt, Forge, and NeoForge with zero external dependencies.
- Native OS CPU topology discovery (Windows, Linux, macOS), dedicated render-thread core pinning, worker thread sweeping, and AC power-profile boost with crash recovery.
- Initial dynamic resolution scaling, VRAM pressure monitoring/eviction, forward-cone chunk ordering, and OpenAL sound pool protection.

## [1.0.0] - 2026-06-01

### Added
- Initial release of Hydrogen: hardware-measured frametime budgeting, runtime calibration, and zero-dependency client optimization core.
