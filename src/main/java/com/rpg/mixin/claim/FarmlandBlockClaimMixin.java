package com.rpg.mixin.claim;

import com.rpg.claim.ClaimSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockClaimMixin {

    @Inject(method = "fallOn", at = @At("HEAD"), cancellable = true)
    private void rpg$preventFarmlandTramplingInClaim(
        Level level,
        BlockState state,
        BlockPos pos,
        Entity entity,
        double fallDistance,
        CallbackInfo ci
    ) {
        if (ClaimSavedData.isClaimed(level, pos)) {
            entity.causeFallDamage(fallDistance, 1.0F, entity.damageSources().fall());
            ci.cancel();
        }
    }
}
