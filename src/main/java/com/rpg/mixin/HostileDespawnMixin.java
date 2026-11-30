package com.rpg.mixin;

import com.rpg.RpgPerfection;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class HostileDespawnMixin {

    @Inject(method = "removeWhenFarAway", at = @At("HEAD"), cancellable = true)
    private void rpg$despawnModHostilesOnPeaceful(double distanceToClosestPlayer, CallbackInfoReturnable<Boolean> cir) {
        Mob self = (Mob) (Object) this;
        if (self.level().getDifficulty() == Difficulty.PEACEFUL
                && self.getType().builtInRegistryHolder().key().identifier().getNamespace().equals(RpgPerfection.MOD_ID)
                && self.getType().getCategory() == MobCategory.MONSTER) {
            cir.setReturnValue(true);
        }
    }
}