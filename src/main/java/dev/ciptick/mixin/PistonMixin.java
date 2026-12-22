package dev.ciptick.mixin;

import dev.ciptick.Ciptick;
import dev.ciptick.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Client only: keeps moving pistons on the server's tick speed and smooths their animation. */
@Mixin(PistonMovingBlockEntity.class)
public class PistonMixin {
	@Shadow private float progress;
	@Shadow private float progressO;

	/** Fraction of a piston tick still owed, when client and server run at different speeds. */
	@Unique private float ciptick$owed;
	@Unique private static boolean ciptick$extraTick;

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private static void ciptick$followServer(Level level, BlockPos pos, BlockState state,
			PistonMovingBlockEntity piston, CallbackInfo ci) {
		if (!level.isClientSide() || ciptick$extraTick) return;
		float ratio = Ciptick.serverPerClientTick(level);
		if (ratio == 1f) return;

		PistonMixin self = (PistonMixin) (Object) piston;
		self.ciptick$owed += ratio;
		if (self.ciptick$owed < 1f) {
			ci.cancel();
			return;
		}
		self.ciptick$owed -= 1f;
		// server faster than client: run the missing ticks now
		ciptick$extraTick = true;
		while (self.ciptick$owed >= 1f && !piston.isRemoved()) {
			self.ciptick$owed -= 1f;
			PistonMovingBlockEntity.tick(level, pos, state, piston);
		}
		ciptick$extraTick = false;
		if (piston.isRemoved()) ci.cancel();
	}

	@Inject(method = "getProgress", at = @At("HEAD"), cancellable = true)
	private void ciptick$smooth(float partialTick, CallbackInfoReturnable<Float> cir) {
		Level level = ((BlockEntity) (Object) this).getLevel();
		if (level == null || !level.isClientSide()) return;
		float ratio = Ciptick.serverPerClientTick(level);
		// position inside the current piston tick
		float partial = ratio == 1f ? partialTick : Math.min(1f, ciptick$owed + partialTick * ratio);
		if (Config.INSTANCE.smoothPiston) {
			// 2 ticks = G4mespeed "pause at end", 3 = no pause
			cir.setReturnValue(progressO >= 1f ? 1f
					: Math.min(1f, (progress * 2 + partial) / Config.INSTANCE.pistonTicks));
		} else if (ratio != 1f) {
			cir.setReturnValue(progressO + (progress - progressO) * partial);
		}
	}
}
