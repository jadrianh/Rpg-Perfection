package com.rpg.client.render.armor;

import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.render.AzLayerRenderer;
import mod.azure.azurelib.render.AzRendererPipelineContext;
import mod.azure.azurelib.render.armor.AzArmorModelRenderer;
import mod.azure.azurelib.render.armor.AzArmorRendererPipeline;
import mod.azure.azurelib.render.armor.AzArmorRendererPipelineContext;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.UUID;

public class BarrelChestplateArmorModelRenderer extends AzArmorModelRenderer {

    private static final float DEG_TO_RAD = 0.017453292F;

    public BarrelChestplateArmorModelRenderer(
        AzArmorRendererPipeline armorRendererPipeline,
        AzLayerRenderer<UUID, ItemStack> layerRenderer
    ) {
        super(armorRendererPipeline, layerRenderer);
    }

    @Override
    public void renderRecursively(AzRendererPipelineContext<UUID, ItemStack> context, AzBone bone, boolean isReRender) {
        if ("cape".equals(bone.getName())) {
            float rotX = 0.0F;
            float rotY = 0.0F;
            float rotZ = 0.0F;

            try {
                AzArmorRendererPipelineContext armorContext = armorRendererPipeline.context();
                HumanoidRenderState renderState = armorContext.renderState();

                if (renderState instanceof AvatarRenderState avatarState) {
                    float baseLean = 6.0F;
                    if (avatarState.isCrouching) {
                        baseLean += 20.0F;
                    } else if (avatarState.isVisuallySwimming) {
                        baseLean += 45.0F;
                    } else if (avatarState.isFallFlying) {
                        baseLean += 70.0F;
                    }

                    float flap = avatarState.capeFlap;
                    float lean = avatarState.capeLean / 2.0F;
                    float lean2 = avatarState.capeLean2 / 2.0F;

                    float totalLeanDegrees = baseLean + lean + flap;
                    totalLeanDegrees = Math.max(2.0F, Math.min(85.0F, totalLeanDegrees));

                    rotX = -totalLeanDegrees * DEG_TO_RAD;
                    rotZ = Math.max(-25.0F, Math.min(25.0F, lean2)) * DEG_TO_RAD;
                    rotY = -Math.max(-20.0F, Math.min(20.0F, lean2 * 0.5F)) * DEG_TO_RAD;
                } else if (renderState != null) {
                    float baseLean = 6.0F;
                    if (renderState.isCrouching) {
                        baseLean += 20.0F;
                    } else if (renderState.isVisuallySwimming) {
                        baseLean += 45.0F;
                    } else if (renderState.isFallFlying) {
                        baseLean += 70.0F;
                    }
                    rotX = -baseLean * DEG_TO_RAD;
                }
            } catch (Exception ignored) {
            }

            bone.setRotX(rotX);
            bone.setRotY(rotY);
            bone.setRotZ(rotZ);

            int originalColor = context.renderColor();
            ItemStack stack = context.animatable();
            int dyedColor = DyedItemColor.getOrDefault(stack, -1);
            if (dyedColor != -1) {
                context.setRenderColor(0xFF000000 | dyedColor);
            }

            super.renderRecursively(context, bone, isReRender);

            context.setRenderColor(originalColor);
            bone.setRotX(0);
            bone.setRotY(0);
            bone.setRotZ(0);
        } else {
            super.renderRecursively(context, bone, isReRender);
        }
    }
}
