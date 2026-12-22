package dev.ciptick.mixin;

import dev.ciptick.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Shadow
	public ClientLevel level;

	@Inject(method = "getTickTargetMillis", at = @At("RETURN"), cancellable = true)
	private void ciptick$fastClient(float defaultMillis, CallbackInfoReturnable<Float> cir) {
		if (Config.INSTANCE.normalPlayer) {
			cir.setReturnValue(defaultMillis);
			return;
		}
		if (!Config.INSTANCE.syncClient || level == null || !level.tickRateManager().runsNormally()) return;
		float millis = level.tickRateManager().millisecondsPerTick();
		if (millis < cir.getReturnValueF()) cir.setReturnValue(millis);
	}
}
