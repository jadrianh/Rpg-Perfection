package com.rpg.client.mixin;

import com.rpg.client.combat.PassThroughFoliageHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void rpg$passThroughFoliageAttack(CallbackInfoReturnable<Boolean> cir) {
        if (PassThroughFoliageHandler.onAttack((Minecraft) (Object) this)) {
            cir.setReturnValue(true);
        }
    }
}
