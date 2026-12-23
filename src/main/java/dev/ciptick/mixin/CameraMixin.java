package dev.ciptick.mixin;

import dev.ciptick.Cheats;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void ciptick$seeThroughBlocks(CameraRenderState state, DeltaTracker delta, CallbackInfo ci) {
		if (Cheats.isNoclipping(Minecraft.getInstance().player)) state.smartCull = false;
	}

	@Inject(method = "getMaxZoom", at = @At("HEAD"), cancellable = true)
	private void ciptick$fullZoom(float distance, CallbackInfoReturnable<Float> cir) {
		if (Cheats.isNoclipping(Minecraft.getInstance().player)) cir.setReturnValue(distance);
	}
}
