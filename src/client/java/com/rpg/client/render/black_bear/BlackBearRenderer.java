package com.rpg.client.render.black_bear;

import com.rpg.RpgPerfection;
import com.rpg.entity.miniboss.black_bear.BlackBearEntity;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class BlackBearRenderer extends AzEntityRenderer<BlackBearEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/black_bear.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/black_bear/black_bear.png");

    public BlackBearRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<BlackBearEntity> createConfig() {
        return AzEntityRendererConfig.<BlackBearEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(BlackBearAnimator::new)
        .setScale(1.45F)
        .setShadowRadius(1.4F)
        .build();
    }
}
