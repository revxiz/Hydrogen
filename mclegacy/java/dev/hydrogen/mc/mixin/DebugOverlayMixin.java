package dev.hydrogen.mc.mixin;

import dev.hydrogen.mc.HydrogenClient;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Appends a single concise Hydrogen status line to the right F3 panel on 1.20.1 and 1.21.1. */
@Mixin(DebugScreenOverlay.class)
public abstract class DebugOverlayMixin {
	@Inject(method = "getSystemInformation", at = @At("RETURN"))
	private void hydrogen$appendDebugLine(CallbackInfoReturnable<List<String>> cir) {
		HydrogenClient.appendDebugLines(cir.getReturnValue(), false);
	}
}
