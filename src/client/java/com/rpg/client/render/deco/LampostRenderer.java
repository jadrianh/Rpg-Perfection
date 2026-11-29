package com.rpg.client.render.deco;

import com.rpg.RpgPerfection;
import com.rpg.deco.block.entity.LampostBlockEntity;
import mod.azure.azurelib.render.block.AzBlockEntityRenderer;
import mod.azure.azurelib.render.block.AzBlockEntityRendererConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class LampostRenderer extends AzBlockEntityRenderer<LampostBlockEntity> {
    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/block/lamppost.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/block/deco/lamppost.png");

    public LampostRenderer(BlockEntityRendererProvider.Context context) {
        super(AzBlockEntityRendererConfig.<LampostBlockEntity>builder(be -> GEO, be -> TEX).build());
    }
}