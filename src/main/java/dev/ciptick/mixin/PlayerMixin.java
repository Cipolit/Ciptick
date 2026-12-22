package dev.ciptick.mixin;

import dev.ciptick.Cheats;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla sets noPhysics = isSpectator() every tick; turn it back on for noclip while flying. */
@Mixin(Player.class)
public class PlayerMixin {
	@Inject(method = "tick", at = @At(value = "FIELD",
			target = "Lnet/minecraft/world/entity/player/Player;noPhysics:Z", shift = At.Shift.AFTER, ordinal = 0))
	private void ciptick$noclip(CallbackInfo ci) {
		Player player = (Player) (Object) this;
		if (player.getUUID().equals(Cheats.noclip) && player.getAbilities().flying) {
			player.noPhysics = true;
			player.setOnGround(false); // otherwise landing cancels flight
		}
	}
}
