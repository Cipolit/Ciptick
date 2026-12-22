package dev.ciptick.mixin;

import dev.ciptick.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sound pitch follows the tick speed, like G4mespeed's "shift pitch". */
@Mixin(SoundEngine.class)
public class SoundEngineMixin {
	@Inject(method = "calculatePitch", at = @At("RETURN"), cancellable = true)
	private void ciptick$shiftPitch(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
		var level = Minecraft.getInstance().level;
		if (Config.INSTANCE.shiftPitch && level != null) {
			cir.setReturnValue(cir.getReturnValueF() * level.tickRateManager().tickrate() / 20f);
		}
	}
}
