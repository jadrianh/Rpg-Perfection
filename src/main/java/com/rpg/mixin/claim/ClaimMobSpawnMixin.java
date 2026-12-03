package com.rpg.mixin.claim;

import com.rpg.claim.ClaimSpawnProtection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ClaimMobSpawnMixin {
    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void rpg$blockHostileSpawnInClaim(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (ClaimSpawnProtection.shouldBlockHostileSpawn((ServerLevel) (Object) this, entity)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tryAddFreshEntityWithPassengers", at = @At("HEAD"), cancellable = true)
    private void rpg$blockHostilePassengerSpawnInClaim(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (ClaimSpawnProtection.shouldBlockHostileSpawn((ServerLevel) (Object) this, entity)) {
            cir.setReturnValue(false);
        }
    }
}
