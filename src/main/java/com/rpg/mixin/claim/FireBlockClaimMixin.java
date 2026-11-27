package com.rpg.mixin.claim;

import com.rpg.claim.ClaimSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireBlock.class)
public abstract class FireBlockClaimMixin {

    @Inject(method = "checkBurnOut", at = @At("HEAD"), cancellable = true)
    private void rpg$preventFireBurnInClaim(
        Level level,
        BlockPos pos,
        int i,
        RandomSource randomSource,
        int j,
        CallbackInfo ci
    ) {
        if (ClaimSavedData.isClaimed(level, pos)) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void rpg$extinguishFireInClaim(
        BlockState state,
        ServerLevel level,
        BlockPos pos,
        RandomSource random,
        CallbackInfo ci
    ) {
        if (ClaimSavedData.isClaimed(level, pos)) {
            level.removeBlock(pos, false);
            ci.cancel();
        }
    }
}
