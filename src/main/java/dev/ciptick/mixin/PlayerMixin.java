package dev.ciptick.mixin;

import dev.ciptick.Cheats;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
	@Inject(method = "tick", at = @At(value = "FIELD",
			target = "Lnet/minecraft/world/entity/player/Player;noPhysics:Z", shift = At.Shift.AFTER, ordinal = 0))
	private void ciptick$noclip(CallbackInfo ci) {
		Player player = (Player) (Object) this;
		boolean noclipping = Cheats.isNoclipping(player);
		player.blocksBuilding = !noclipping;
		if (noclipping) {
			if (player.level().isClientSide()) Cheats.body = player;
			player.noPhysics = true;
			player.setOnGround(false);
		}
	}

	@Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
	private void ciptick$stayStanding(CallbackInfo ci) {
		Player player = (Player) (Object) this;
		if (Cheats.isNoclipping(player)) {
			player.setPose(Pose.STANDING);
			ci.cancel();
		}
	}

	@Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
	private void ciptick$ignoreCurrent(CallbackInfoReturnable<Boolean> cir) {
		if (Cheats.isNoclipping((Player) (Object) this)) cir.setReturnValue(false);
	}
}
