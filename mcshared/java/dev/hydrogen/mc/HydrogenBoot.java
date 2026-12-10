package dev.hydrogen.mc;

import dev.hydrogen.core.HLog;
import dev.hydrogen.core.Hydrogen;
import dev.hydrogen.core.compat.RenderBackend;
import dev.hydrogen.mc.compat.ModProbe;
import dev.hydrogen.mc.loader.LoaderBridge;
import dev.hydrogen.mc.platform.Platforms;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Loader-neutral start-up, called from each loader's earliest entry point:
 * Fabric's preLaunch, Quilt's pre_launch, or the Forge and NeoForge mod
 * constructor. CPU topology, the config file and the GC listener are set up here
 * so the first frame is already governed.
 *
 * Nothing in this class may load a Minecraft class.
 */
public final class HydrogenBoot {
	private static final AtomicBoolean BOOTED = new AtomicBoolean();

	private HydrogenBoot() {
	}

	public static void boot() {
		if (!BOOTED.compareAndSet(false, true)) {
			return;
		}

		try {
			boolean dedicated = !LoaderBridge.physicalClient();
			Hydrogen h = Hydrogen.boot(LoaderBridge.configDir().resolve("hydrogen.properties"),
					Platforms.detect(), dedicated);

			ModProbe.apply(h.compat());
			h.syncConflictGuardFlag();
			HydrogenMixinPlugin.flushSkippedTo(h);

			String guardSummary = h.compat().startupGuardSummary();

			if (!guardSummary.isEmpty()) {
				HLog.once("conflict-guard-summary", "Hydrogen: " + guardSummary);
			}

			if (ModProbe.vulkanMod()) {
				h.compat().setBackend(RenderBackend.VULKAN);
			} else if (ModProbe.sodium()) {
				h.compat().setBackend(RenderBackend.SODIUM_GL);
			}

			HLog.LOG.info("Hydrogen started on {} ({}), renderer {}",
					LoaderBridge.name(), dedicated ? "dedicated server" : "client", h.compat().describe());

			Runtime.getRuntime().addShutdownHook(new Thread(() -> {
				try {
					h.shutdown();
				} catch (Exception e) {
					HLog.LOG.debug("Hydrogen: error during JVM shutdown cleanup", e);
				}
			}, "Hydrogen shutdown"));
		} catch (Exception | LinkageError e) {
			BOOTED.set(false);
			HLog.warnOnce("boot", "Hydrogen failed to start, the game continues untuned", e);
		}
	}
}
