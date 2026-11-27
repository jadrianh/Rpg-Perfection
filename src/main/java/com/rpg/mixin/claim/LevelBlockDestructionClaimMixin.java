package com.rpg.mixin.claim;

import com.rpg.claim.ClaimSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelBlockDestructionClaimMixin {

    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void rpg$preventMobGriefingInClaim(
        BlockPos pos,
        boolean drop,
        Entity entity,
        int maxUpdateDepth,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (entity != null && (entity instanceof WitherBoss || entity instanceof Ravager || entity instanceof EnderDragon)) {
            Level self = (Level) (Object) this;
            if (ClaimSavedData.isClaimed(self, pos)) {
                cir.setReturnValue(false);
            }
        }
    }
}
