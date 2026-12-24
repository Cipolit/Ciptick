package dev.ciptick.mixin;

import dev.ciptick.Cheats;
import dev.ciptick.Config;
import dev.ciptick.Dither;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FogRenderer.class, priority = 500)
public class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void ciptick$markNoclip(CallbackInfoReturnable<FogData> cir) {
        if (!Config.INSTANCE.dithering || !Cheats.isNoclipping(Cheats.body)) return;
        FogData fog = cir.getReturnValue();
        fog.environmentalStart = Dither.MARKER - (Config.INSTANCE.ditherDistance
                + 64 * (Config.INSTANCE.ditherPixelSize - 1) + 512 * (Config.INSTANCE.ditherVisibility / 10));
        fog.environmentalEnd = 1.0E12F;
    }
}
