package com.rpg.client.render.ice_golem;

import com.rpg.RpgPerfection;
import com.rpg.entity.miniboss.ice_golem.IceGolemEntity;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class IceGolemRenderer extends AzEntityRenderer<IceGolemEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/ice_golem.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/ice_golem/ice_golem.png");

    public IceGolemRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<IceGolemEntity> createConfig() {
        return AzEntityRendererConfig.<IceGolemEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(IceGolemAnimator::new)
        .setShadowRadius(entity -> 1.4F)
        .build();
    }
}
