package com.rpg.client.mixin;

import com.rpg.client.render.zoom.SpyglassZoomHandler;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {

    @Inject(method = "getFieldOfViewModifier(ZF)F", at = @At("RETURN"), cancellable = true)
    private void rpg$applySpyglassZoom(boolean isFirstPerson, float tickProgress, CallbackInfoReturnable<Float> cir) {
        float mult = SpyglassZoomHandler.getFovMultiplier();
        if (mult < 0.999f) {
            cir.setReturnValue(cir.getReturnValue() * mult);
        }
    }
}
