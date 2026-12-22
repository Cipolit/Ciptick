package dev.ciptick.mixin;

import dev.ciptick.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla only slows the client down with the tick rate; this also speeds it up above 20 TPS. */
@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Shadow
	public ClientLevel level;

	@Inject(method = "getTickTargetMillis", at = @At("RETURN"), cancellable = true)
	private void ciptick$fastClient(float defaultMillis, CallbackInfoReturnable<Float> cir) {
		// client stays at 20 TPS, so the player moves normally; overrides syncClient
		if (Config.INSTANCE.normalPlayer) {
			cir.setReturnValue(defaultMillis);
			return;
		}
		if (!Config.INSTANCE.syncClient || level == null || !level.tickRateManager().runsNormally()) return;
		float millis = level.tickRateManager().millisecondsPerTick();
		if (millis < cir.getReturnValueF()) cir.setReturnValue(millis);
	}
}
