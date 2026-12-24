package dev.ciptick.mixin;

import dev.ciptick.Dither;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.IOException;

@Mixin(ShaderManager.class)
public class ShaderManagerMixin {
    @Redirect(method = "loadShader", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/packs/resources/Resource;readAllAsString()Ljava/lang/String;"))
    private static String ciptick$dither(Resource resource, Identifier location) throws IOException {
        return Dither.patch(location.getNamespace(), location.getPath(), resource.readAllAsString());
    }
}
