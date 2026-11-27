package com.rpg.mixin.claim;

import com.rpg.claim.ClaimSavedData;
import net.minecraft.world.entity.monster.Enderman;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.entity.monster.Enderman$EndermanTakeBlockGoal")
public abstract class EndermanTakeBlockClaimMixin {

    @Shadow @Final private Enderman enderman;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void rpg$preventEndermanTakeBlockInClaim(CallbackInfoReturnable<Boolean> cir) {
        if (this.enderman != null && ClaimSavedData.isClaimed(this.enderman.level(), this.enderman.blockPosition())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void rpg$preventEndermanTickInClaim(CallbackInfo ci) {
        if (this.enderman != null && ClaimSavedData.isClaimed(this.enderman.level(), this.enderman.blockPosition())) {
            ci.cancel();
        }
    }
}
