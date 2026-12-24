package dev.ciptick.mixin;

import dev.ciptick.Cheats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.PushReaction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "getPistonPushReaction", at = @At("HEAD"), cancellable = true)
	private void ciptick$ignorePiston(CallbackInfoReturnable<PushReaction> cir) {
		if ((Object) this instanceof Player player && Cheats.isNoclipping(player)) cir.setReturnValue(PushReaction.IGNORE_ENTITY);
	}
}
