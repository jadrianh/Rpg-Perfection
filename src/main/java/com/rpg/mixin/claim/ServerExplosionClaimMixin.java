package com.rpg.mixin.claim;

import com.rpg.claim.ClaimSavedData;
import com.rpg.handler.CreeperExplosionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerExplosion.class)
public abstract class ServerExplosionClaimMixin {

    @Shadow @Final private ServerLevel level;
    @Shadow @Final private Entity source;
    @Shadow @Final private Vec3 center;

    @Inject(method = "interactWithBlocks", at = @At("HEAD"))
    private void rpg$filterClaimedBlocksFromExplosion(List<BlockPos> list, CallbackInfo ci) {
        if (list == null || list.isEmpty()) {
            return;
        }

        ClaimSavedData claims = ClaimSavedData.get(this.level);
        if (claims != null) {
            list.removeIf(claims::isClaimed);
        }
        CreeperExplosionHandler.handleExplosionBlocks(this.source, this.center, list);
    }

    @Inject(method = "createFire", at = @At("HEAD"))
    private void rpg$filterClaimedBlocksFromFire(List<BlockPos> list, CallbackInfo ci) {
        if (list == null || list.isEmpty()) {
            return;
        }

        ClaimSavedData claims = ClaimSavedData.get(this.level);
        if (claims != null) {
            list.removeIf(claims::isClaimed);
        }
    }

    @Redirect(
        method = "hurtEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"
        )
    )
    private boolean rpg$protectEntitiesFromExplosions(Entity entity, ServerLevel level, DamageSource source, float amount) {
        if (ClaimSavedData.isEntityProtectedFromExplosion(level, entity)) {
            return false;
        }
        return entity.hurtServer(level, source, amount);
    }
}
