package com.rpg.client.render.armor;

import mod.azure.azurelib.model.AzBone;
import mod.azure.azurelib.render.AzLayerRenderer;
import mod.azure.azurelib.render.AzRendererPipelineContext;
import mod.azure.azurelib.render.item.AzItemModelRenderer;
import mod.azure.azurelib.render.item.AzItemRendererPipeline;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.UUID;

public class BarrelChestplateItemModelRenderer extends AzItemModelRenderer {

    public BarrelChestplateItemModelRenderer(
        AzItemRendererPipeline itemRendererPipeline,
        AzLayerRenderer<UUID, ItemStack> layerRenderer
    ) {
        super(itemRendererPipeline, layerRenderer);
    }

    @Override
    public void renderRecursively(AzRendererPipelineContext<UUID, ItemStack> context, AzBone bone, boolean isReRender) {
        if ("cape".equals(bone.getName())) {
            int originalColor = context.renderColor();
            ItemStack stack = context.animatable();
            int dyedColor = DyedItemColor.getOrDefault(stack, -1);
            if (dyedColor != -1) {
                context.setRenderColor(0xFF000000 | dyedColor);
            }
            super.renderRecursively(context, bone, isReRender);
            context.setRenderColor(originalColor);
        } else {
            super.renderRecursively(context, bone, isReRender);
        }
    }
}
