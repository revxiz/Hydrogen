<div align="center">

<img src="mcshared/resources/assets/hydrogen/icon.png" width="96" alt="Hydrogen logo">

# Hydrogen

**Zero-dependency, hardware-aware performance mod for Minecraft (1.20.1 to 26.3).**

[![Build](https://img.shields.io/github/actions/workflow/status/revxiz/hydrogen-mc/build.yml?branch=main&style=flat-square&label=build)](https://github.com/revxiz/hydrogen-mc/actions/workflows/build.yml)
[![Release](https://img.shields.io/badge/release-1.3.0-38bdf8?style=flat-square)](#installation)
[![License](https://img.shields.io/badge/license-MIT-blue?style=flat-square)](LICENSE)

</div>

Hydrogen probes host CPU topology, GPU VRAM, display refresh rate, and settled frame times at runtime to derive machine-specific budgets instead of shipping fixed thresholds. It requires no external libraries (no Fabric API, Quilt Standard Libraries, or config library).

Client-side features cover rendering, culling, thread affinity, frequency boosting, VRAM management, and diagnostics. Server-side features (dynamic simulation distance, bit-exact biome/trig fast paths, bounded NBT string deduplication, and opt-in passive mob AI / idle hopper throttling) also run on dedicated servers.

## Installation

Download the jar matching your loader and Minecraft version and drop it into `mods/`.

| Minecraft | Fabric | Quilt | Forge | NeoForge |
|---|:---:|:---:|:---:|:---:|
| **26.3** | [jar](dist/fabric/hydrogen-fabric-26.3-1.3.0.jar) | [jar](dist/quilt/hydrogen-quilt-26.3-1.3.0.jar) | [jar](dist/forge/hydrogen-forge-26.3-1.3.0.jar) | [jar](dist/neoforge/hydrogen-neoforge-26.3-1.3.0.jar) |
| **26.2** | [jar](dist/fabric/hydrogen-fabric-26.2-1.3.0.jar) | [jar](dist/quilt/hydrogen-quilt-26.2-1.3.0.jar) | [jar](dist/forge/hydrogen-forge-26.2-1.3.0.jar) | [jar](dist/neoforge/hydrogen-neoforge-26.2-1.3.0.jar) |
| **26.1 to 26.1.2** | [jar](dist/fabric/hydrogen-fabric-26.1-1.3.0.jar) | [jar](dist/quilt/hydrogen-quilt-26.1-1.3.0.jar) | [jar](dist/forge/hydrogen-forge-26.1-1.3.0.jar) ¹ | [jar](dist/neoforge/hydrogen-neoforge-26.1-1.3.0.jar) ¹ |
| **1.21.11** | [jar](dist/fabric/hydrogen-fabric-1.21.11-1.3.0.jar) | [jar](dist/quilt/hydrogen-quilt-1.21.11-1.3.0.jar) | [jar](dist/forge/hydrogen-forge-1.21.11-1.3.0.jar) | [jar](dist/neoforge/hydrogen-neoforge-1.21.11-1.3.0.jar) |
| **1.21 and 1.21.1** | [jar](dist/fabric/hydrogen-fabric-1.21.1-1.3.0.jar) | [jar](dist/quilt/hydrogen-quilt-1.21.1-1.3.0.jar) | [jar](dist/forge/hydrogen-forge-1.21.1-1.3.0.jar) ¹ | [jar](dist/neoforge/hydrogen-neoforge-1.21.1-1.3.0.jar) ¹ |
| **1.20 to 1.20.4** | [jar](dist/fabric/hydrogen-fabric-1.20.1-1.3.0.jar) | [jar](dist/quilt/hydrogen-quilt-1.20.1-1.3.0.jar) | [jar](dist/forge/hydrogen-forge-1.20.1-1.3.0.jar) ¹ | use the Forge jar ² |

¹ Forge and NeoForge jars target the exact patch version in the filename (26.1.2, 1.21.1, 1.20.1).
² NeoForge 1.20.1 is compatible with the Forge 47 jar.

### Requirements

| Loader | Minimum version | Java |
|---|---|---|
| Fabric Loader | 0.16.0 (`0.19.3` on 26.x) | 17 (1.20.x), 21 (1.21.x), 25 (26.x) |
| Quilt Loader | 0.26.0 (`0.30.1` on 26.x) | 17 (1.20.x), 21 (1.21.x), 25 (26.x) |
| Forge | 47.4 / 52.1 / 61.2 / 64.1 / 65.1 / 66.1 | 17 (1.20.x), 21 (1.21.x), 25 (26.x) |
| NeoForge | 21.1 / 21.11 / 26.1.2 / 26.2 / 26.3 | 21 (1.21.x), 25 (26.x) |

## Architecture & Core Systems

- **Dynamic Resolution Scaling + FidelityFX CAS:** Scales the 3D world target (floor `drs.minScale=0.70`) under sustained GPU or VRAM pressure and sharpens with single-pass AMD FidelityFX CAS before drawing the HUD and text at native resolution. Supports OpenGL 3.2 (1.20.x/1.21.1), Blaze3D (1.21.11 to 26.2), and RenderPearl (26.3), with automatic blit fallback and automatic pause under Fabulous graphics, post-effects, or Iris shader packs.
- **CPU/GPU Bottleneck Split & Activity Profiles:** Measures CPU work time separately from GPU/present wait (using non-blocking `GL_TIME_ELAPSED` queries where available) so CPU-bound frames throttle safe CPU-side knobs instead of blurring resolution, while stationary building locks native scale.
- **Conservative Culling:**
  - Zero-allocation 3D Amanatides-Woo DDA voxel raymarcher (`OcclusionCache`) testing center + 4 padded corners before culling entities, block entities, or particles behind full opaque blocks.
  - Depth-2 interior leaf face culling preserving two full exterior canopy layers.
  - DPI-aware sub-pixel culling, distant entity ground-shadow culling, adaptive particle spawn budgeting, and outer-ring ambient `animateTick` thinning.
- **Topology-Aware Thread Affinity & Governor:** Reads CPU layout via `GetLogicalProcessorInformationEx` (Windows), sysfs (Linux), or sysctl (macOS). Pins the render/server thread inside one cache domain, sweeps worker threads off those physical cores and SMT siblings, boosts clocks under load on AC power with crash recovery, and throttles FPS/meshing via `IdleController` when minimized, unfocused, or paused.
- **Collector-Aware GC Telemetry & Coordination:** Inspects active GC and HotSpot flags (`GcPolicy`). Never invokes `System.gc()` on stop-the-world collectors without `-XX:+ExplicitGCInvokesConcurrent`; evaluates post-GC Old Gen occupancy rather than Eden churn; trips a 50 ms session safety breaker if a triggered sweep ever stalls.
- **Settled Calibration & Baseline Persistence:** Waits for JIT/world warmup variance to settle before sampling, runs one silent post-warmup recalibration pass, and stores the best hardware-fingerprinted baseline in `config/hydrogen-baseline.properties`.
- **Memory, Math & Server Optimizations:** Bounded 4096-slot lock-free NBT `StringPool`, bit-exact early-pruned Voronoi biome lookup, 64 KB quadrant-folded trig LUT, forward-cone chunk ordering, OpenAL sound pool protection, dynamic simulation distance under sustained MSPT overload, and opt-in passive mob AI / idle hopper throttling (disabled by default).

### Explicit Non-Goals

1. **Flat GUI item lighting:** Handled properly via draw-call batching by mods like ImmediatelyFast.
2. **Object pooling for `Vec3` / `SectionPos`:** Unsafe across external mod references and slower than escape analysis and young-gen bump allocation on modern JVMs.
3. **Lazy block-atlas / model loading:** Breaks stitched GPU atlases, causes mid-game mesh stalls, and conflicts with Sodium, Iris, and modded model loaders.

## Benchmarks

Measured on **Intel Core i5-10400 (6C/12T), NVIDIA GeForce GT 1030 2 GB, 2560x1440 @ 144 Hz fullscreen** using identical world copies, locked `2560x1440` framebuffers, deterministic 30-second camera sweeps, and Spark async-profiler (4 ms interval).

| Scenario (2560x1440 Fullscreen) | Baseline FPS | Hydrogen FPS | Baseline 1% Low | Hydrogen 1% Low | Spark Profiler Notes |
|---|---:|---:|---:|---:|---|
| **MC 1.20.1 Fabric** (OpenGL 3.2, RD 16, default config) | 123.5 | **160.0 (+29.6%)** | 29.3 | **54.1 (+84.7%)** | `drawElements` -32.5%, MSPT p95 -25.9%, Heap -222 MB (-12.1%), Hydrogen CPU 0.97% |
| **MC 1.21.11 148-Mod Pack** (Sodium + Iris + Lithium + FerriteCore + EntityCulling + MoreCulling + Dynamic FPS + ImmediatelyFast + Ixeris, RD 20, 100% native) | 168.3 | **179.9 (+6.9%)** | 71.1 | **111.7 (+57.0%)** | p95 frametime -48.3%, 0.1% low +86.3%, MSPT p95 -21.2%, G1 Young GCs -50%, Hydrogen CPU 0.04% |
| **MC 26.3 Heavy Base** (Vulkan RenderPearl, RD 16, 100% native) | 220.6 | **229.3 (+3.9%)** | 137.0 | **153.7 (+12.2%)** | `ModelPart.render` -59.0%, `prepareFrame` -55.0%, `renderLevel` -42.9%, Hydrogen CPU 0.43% |
| **MC 26.3 High-RD** (Vulkan RenderPearl, RD 24, DRS 70% + CAS) | 181.2 | **193.7 (+6.9%)** | 144.2 | **164.0 (+13.8%)** | p95 frametime -12.9%, `prepareFrame` -41.0%, Hydrogen CPU 0.19% |

![FPS and 1% Low Comparison](benchmarks/fps-and-lows.png)
![30-Second Frametime Stability](benchmarks/frametime-timeline.png)
![Spark Profiler CPU Breakdown](benchmarks/spark-cpu-breakdown.png)
![Native 1440p vs 70% DRS + FidelityFX CAS](benchmarks/cas-visual-comparison.png)

## Configuration & Commands

Settings live in `config/hydrogen.properties` (all `auto` values resolve dynamically from measured hardware). Open the native in-game config screen via **Mod Menu** (Fabric/Quilt) or `/hydrogen config` (all loaders).

| Command (`/hydrogen` or `/hy`) | Description |
|---|---|
| `/hydrogen config` | Open the in-game configuration screen |
| `/hydrogen status` | Live FPS, 1% low, pacing score, DRS/CAS, VRAM, CPU, GC, culling, and MSPT |
| `/hydrogen hud [on\|off\|pos]` | Toggle or position the corner Mini-HUD and frametime sparkline |
| `/hydrogen memory` | GC collector mode, post-GC Old Gen %, allocation rate (MB/s), and pause telemetry |
| `/hydrogen stutters [clear]` | Recent frame hitches with root-cause attribution (GC, VRAM, server tick, DRS, chunk burst) |
| `/hydrogen doctor` | Live JVM/GC/VRAM diagnostics and copyable Java-version-accurate JVM flags |
| `/hydrogen report` | Copy an anonymized Markdown bug report to clipboard and `config/hydrogen-report.md` |
| `/hydrogen compat` | Detected mods, compatibility status, and stepped-aside hooks |
| `/hydrogen benchmark [reset]` | Re-run settled calibration (`reset` clears the persisted baseline first) |
| `/hydrogen toggle <feature>` | Live session toggle without editing `config/hydrogen.properties` |
| `/hydrogen reload` | Hot-reload `config/hydrogen.properties` from disk |

A compact summary line appears on the right side of the F3 overlay (`hud.f3.enabled=true`); an optional second telemetry line is available via `hud.f3.detailed=true`.

## Mod Compatibility

`CompatRegistry` and `HydrogenMixinPlugin` evaluate loaded mods at pre-launch and step aside only on overlapping hooks across 35+ mods, including Sodium, Embeddium, Rubidium, VulkanMod, Iris, Oculus, OptiFine, Nvidium, Distant Horizons, ImmediatelyFast, Fabrishot, EntityCulling, MoreCulling, CullLeaves, Sodium Extra, Polytone, Dynamic FPS, FPS Reducer, FerriteCore, ModernFix, Lithium, Radium, Canary, ServerCore, DynamicView, VMP, C2ME, Ixeris, Spark, and BetterF3. Missing bytecode targets and runtime hook failures are isolated by per-feature circuit breakers.

## Building & Testing

Gradle runs on JDK 25 and compiles each Minecraft branch with its matching toolchain (17, 21, or 25).

```bash
# Core unit tests (no Minecraft download required)
./gradlew :core:test -Ploader=none

# Stress-test harness (2M frames + multi-threaded contention)
./gradlew :core:stressRun -Ploader=none

# Build jars into build/dist/
./gradlew collectJars                     # all loaders and versions
./gradlew collectJars -Ploader=fabric     # single loader
./gradlew collectJars -Pmc=26.3           # single Minecraft branch
./gradlew :neoforge-1.21.1:build          # single target
./gradlew updateDist                      # refresh committed jars in dist/<loader>/

# Verify bytecode, mixin targets, and packaging across built jars
python3 scripts/verify_jars.py
```

See [CHANGELOG.md](CHANGELOG.md) for release history.

## License

[MIT](LICENSE)
