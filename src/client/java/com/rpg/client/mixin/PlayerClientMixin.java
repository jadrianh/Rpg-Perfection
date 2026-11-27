package com.rpg.client.mixin;

import com.rpg.client.render.zoom.SpyglassZoomHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerClientMixin {

    @Inject(method = "isScoping", at = @At("HEAD"), cancellable = true)
    private void rpg$isScopingArtifact(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && (Object) this == mc.player && SpyglassZoomHandler.isZooming()) {
            cir.setReturnValue(true);
        }
    }
}
