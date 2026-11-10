package com.rpg.client.mixin;

import com.rpg.client.render.zoom.SpyglassZoomHandler;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {

    @Inject(method = "getFieldOfViewModifier", at = @At("HEAD"), cancellable = true)
    private void rpg$spyglassArtifactZoom(boolean firstPerson, float effectScale, CallbackInfoReturnable<Float> cir) {
        if (firstPerson && SpyglassZoomHandler.isZooming()) {
            cir.setReturnValue(0.1F);
        }
    }
}
