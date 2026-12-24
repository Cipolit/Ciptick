package dev.ciptick.mixin;

import dev.ciptick.Cheats;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClipContext.class)
public class ClipContextMixin {
	@Shadow @Final private Vec3 from;

	@Inject(method = "getBlockShape", at = @At("HEAD"), cancellable = true)
	private void ciptick$aimPastOwnBlocks(BlockState state, BlockGetter level, BlockPos pos,
			CallbackInfoReturnable<VoxelShape> cir) {
		Player player = Cheats.body;
		if (!Cheats.isNoclipping(player)) return;
		AABB box = player.getBoundingBox();
		if (box.inflate(0.1).contains(from) && box.intersects(new AABB(pos))) {
			cir.setReturnValue(Shapes.empty());
		}
	}
}
