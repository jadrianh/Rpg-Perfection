package com.rpg.mixin.claim;

import com.rpg.claim.ClaimSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowingFluid.class)
public abstract class FlowingFluidClaimMixin {

    @Inject(method = "spreadTo", at = @At("HEAD"), cancellable = true)
    private void rpg$preventFluidSpreadIntoClaim(
        LevelAccessor level,
        BlockPos pos,
        BlockState blockState,
        Direction direction,
        FluidState fluidState,
        CallbackInfo ci
    ) {
        if (level instanceof Level world && !world.isClientSide()) {
            ClaimSavedData claims = ClaimSavedData.get(world);
            if (claims != null && claims.isClaimed(pos)) {
                BlockPos fromPos = pos.relative(direction.getOpposite());
                if (!claims.isClaimed(fromPos) || !claims.isSameClaim(fromPos, pos)) {
                    ci.cancel();
                }
            }
        }
    }
}
