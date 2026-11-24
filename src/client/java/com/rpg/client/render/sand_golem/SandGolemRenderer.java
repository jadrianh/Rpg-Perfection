package com.rpg.client.render.sand_golem;

import com.rpg.RpgPerfection;
import com.rpg.entity.miniboss.sand_golem.SandGolemEntity;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class SandGolemRenderer extends AzEntityRenderer<SandGolemEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/sand_golem.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/sand_golem/sand_golem.png");

    public SandGolemRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<SandGolemEntity> createConfig() {
        return AzEntityRendererConfig.<SandGolemEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(SandGolemAnimator::new)
        .setScale(1.75F)
        .setShadowRadius(1.6F)
        .build();
    }
}
