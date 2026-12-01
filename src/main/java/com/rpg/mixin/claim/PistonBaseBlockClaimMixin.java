package com.rpg.mixin.claim;

import com.rpg.claim.ClaimSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public abstract class PistonBaseBlockClaimMixin {

    @Inject(method = "moveBlocks", at = @At("HEAD"), cancellable = true)
    private void rpg$preventPistonGriefing(
        Level level,
        BlockPos pos,
        Direction direction,
        boolean extending,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (level.isClientSide()) return;

        ClaimSavedData claims = ClaimSavedData.get(level);
        if (claims == null) return;

        PistonStructureResolver resolver = new PistonStructureResolver(level, pos, direction, extending);
        if (!resolver.resolve()) return;

        Direction pushDir = resolver.getPushDirection();

        // 1. Verificar bloques empujados y sus destinos
        for (BlockPos toPush : resolver.getToPush()) {
            if (!claims.isSameClaim(pos, toPush)) {
                cir.setReturnValue(false);
                return;
            }
            BlockPos destPos = toPush.relative(pushDir);
            if (!claims.isSameClaim(pos, destPos)) {
                cir.setReturnValue(false);
                return;
            }
        }

        // 2. Verificar bloques que se destruyen por el pistón
        for (BlockPos toDestroy : resolver.getToDestroy()) {
            if (!claims.isSameClaim(pos, toDestroy)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
