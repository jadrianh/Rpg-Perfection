package com.rpg.client.mixin;

import com.rpg.client.state.ArtifactClientState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerVisibilityMixin {

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void rpg$cancelArmorRenderIfHidden(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int light,
            HumanoidRenderState state,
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
