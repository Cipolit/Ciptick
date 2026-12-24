package dev.ciptick.mixin;

import dev.ciptick.Dither;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Sodium keeps its own fog copy, taken before or after other fog mods, so mark it where it is read.
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.util.FogParameters", remap = false)
public class SodiumFogMixin {
    @Inject(method = "environmentalStart", at = @At("HEAD"), cancellable = true, require = 0)
    private void ciptick$start(CallbackInfoReturnable<Float> cir) {
        if (Dither.active()) cir.setReturnValue(Dither.fogStart());
    }

    @Inject(method = "environmentalEnd", at = @At("HEAD"), cancellable = true, require = 0)
    private void ciptick$end(CallbackInfoReturnable<Float> cir) {
        if (Dither.active()) cir.setReturnValue(1.0E12F);
    }
}
