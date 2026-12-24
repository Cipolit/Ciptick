package dev.ciptick.mixin;

import dev.ciptick.Dither;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Runs after default-priority fog mods, which would otherwise overwrite the marker.
@Mixin(value = FogRenderer.class, priority = 1500)
public class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void ciptick$markNoclip(CallbackInfoReturnable<FogData> cir) {
        if (!Dither.active()) return;
        FogData fog = cir.getReturnValue();
        fog.environmentalStart = Dither.fogStart();
        fog.environmentalEnd = 1.0E12F;
    }
}
