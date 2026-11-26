package com.rpg.client.mixin;

import com.rpg.client.combat.PassThroughFoliageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @Inject(method = "raycastHitResult", at = @At("RETURN"), cancellable = true)
    private void rpg$passThroughFoliage(float partialTicks, Entity cameraEntity, CallbackInfoReturnable<HitResult> cir) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        HitResult original = cir.getReturnValue();
        HitResult adjusted = PassThroughFoliageHandler.tryPassThrough(
                cameraEntity,
                original,
                player.entityInteractionRange(),
                partialTicks,
                player.isShiftKeyDown()
        );
        if (adjusted != original) {
            cir.setReturnValue(adjusted);
        }
    }
}
