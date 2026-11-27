package com.rpg.mixin;

import com.rpg.world.BloodMoonManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reenvía el estado de la Luna Sangrienta cuando un jugador cambia de dimensión.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerBloodMoonMixin {

    @Inject(method = "triggerDimensionChangeTriggers", at = @At("HEAD"))
    private void rpg$syncBloodMoonOnDimensionChange(ServerLevel destination, CallbackInfo ci) {
        BloodMoonManager.syncToPlayer((ServerPlayer) (Object) this, destination);
    }
}
