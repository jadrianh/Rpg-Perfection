package com.rpg.client.mixin;

import com.rpg.client.render.light.DynamicLightingEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.BlockLightEngine;
import net.minecraft.world.level.lighting.LightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightEngine.class)
public abstract class LightEngineMixin {

    @Inject(method = "getLightValue", at = @At("RETURN"), cancellable = true)
    private void rpg$injectDynamicLight(BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof BlockLightEngine) {
            int dynamic = DynamicLightingEngine.getDynamicBlockLight(pos);
            if (dynamic > cir.getReturnValue()) {
                cir.setReturnValue(dynamic);
            }
        }
    }
}
