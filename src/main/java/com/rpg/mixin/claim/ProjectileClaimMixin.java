package com.rpg.mixin.claim;

import com.rpg.claim.ClaimSavedData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public abstract class ProjectileClaimMixin {

    @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true)
    private void rpg$protectEntitiesFromProjectiles(EntityHitResult hitResult, CallbackInfo ci) {
        Entity target = hitResult.getEntity();
        if (target != null && ClaimSavedData.isProtectedHangingOrStand(target.level(), target)) {
            ci.cancel();
        }
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"))
    private void rpg$extinguishBurningProjectileOnClaimHit(BlockHitResult hitResult, CallbackInfo ci) {
        Projectile self = (Projectile) (Object) this;
        if (self.isOnFire() && ClaimSavedData.isClaimed(self.level(), hitResult.getBlockPos())) {
            self.clearFire();
        }
    }
}
