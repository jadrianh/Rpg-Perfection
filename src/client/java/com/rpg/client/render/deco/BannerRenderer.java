package com.rpg.client.render.deco;

import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import com.rpg.deco.block.BannerBlock;
import com.rpg.deco.block.entity.BannerBlockEntity;
import mod.azure.azurelib.render.block.AzBlockEntityRenderer;
import mod.azure.azurelib.render.block.AzBlockEntityRendererConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class BannerRenderer extends AzBlockEntityRenderer<BannerBlockEntity> {
    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/block/banner.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/block/deco/banner.png");

    public BannerRenderer(BlockEntityRendererProvider.Context context) {
        super(AzBlockEntityRendererConfig.<BannerBlockEntity>builder(be -> GEO, be -> TEX)
            .setPrerenderEntry(renderContext -> {
                Direction facing = renderContext.animatable().getBlockState().getValue(BannerBlock.FACING);
                renderContext.poseStack().rotate(
                    Axis.YP,
                    (float) Math.toRadians(180.0F - facing.toYRot())
                );
                return renderContext;
            })
            .build());
    }
}