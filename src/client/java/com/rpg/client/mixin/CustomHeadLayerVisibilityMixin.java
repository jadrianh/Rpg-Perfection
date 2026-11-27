package com.rpg.client.mixin;

import com.rpg.client.state.ArtifactClientState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CustomHeadLayer.class)
public abstract class CustomHeadLayerVisibilityMixin {

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void rpg$cancelCustomHeadRenderIfHidden(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int light,
            LivingEntityRenderState state,
            float limbSwing,
            float limbSwingAmount,
            CallbackInfo ci
    ) {
        if (ArtifactClientState.isArmorHidden() && state instanceof AvatarRenderState avatarState) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && avatarState.id == mc.player.getId()) {
                ci.cancel();
            }
        }
    }
}
