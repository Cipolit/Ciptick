package dev.ciptick.mixin;

import dev.ciptick.Config;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Render only: spreads the 2-tick piston animation linearly over up to 3 ticks. */
@Mixin(PistonMovingBlockEntity.class)
public class PistonMixin {
	@Shadow private float progress;
	@Shadow private float progressO;
	@Shadow private int deathTicks;

	@Inject(method = "getProgress", at = @At("HEAD"), cancellable = true)
	private void ciptick$smooth(float partialTick, CallbackInfoReturnable<Float> cir) {
		Level level = ((BlockEntity) (Object) this).getLevel();
		if (!Config.INSTANCE.smoothPiston || level == null || !level.isClientSide()) return;
		if (progress <= 0f) {
			cir.setReturnValue(0f);
			return;
		}
		// ticks since the animation started; deathTicks keeps counting after vanilla progress hits 1
		float ticks = progressO >= 1f ? 1 + deathTicks + partialTick : progressO * 2 + partialTick;
		cir.setReturnValue(Math.min(1f, ticks / Config.INSTANCE.pistonTicks));
	}
}
