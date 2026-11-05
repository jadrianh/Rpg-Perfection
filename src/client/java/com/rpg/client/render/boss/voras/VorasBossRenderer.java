package com.rpg.client.render.boss.voras;

import com.rpg.RpgPerfection;
import com.rpg.entity.boss.voras.VorasBossEntity;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.render.layer.AzAutoGlowingLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class VorasBossRenderer extends AzEntityRenderer<VorasBossEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/voras.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/boss/voras/voras.png");

    public VorasBossRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<VorasBossEntity> createConfig() {
        return AzEntityRendererConfig.<VorasBossEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(VorasBossAnimator::new)
        .addRenderLayer(new AzAutoGlowingLayer<>())
        .setShadowRadius(entity -> 1.5F)
        .setPrerenderEntry(context -> {
            VorasBossEntity entity = context.animatable();
            AzBakedModel bakedModel = context.bakedModel();
            if (entity != null && bakedModel != null) {
                int dismember = entity.getDismemberState();
                // Ocultar extremidad derecha al superar 50%
                bakedModel.getBone("leg14").ifPresent(b -> b.setHidden(dismember >= 1));
                bakedModel.getBone("leg15").ifPresent(b -> b.setHidden(dismember >= 1));
                // Ocultar extremidad izquierda al superar 25%
                bakedModel.getBone("leg2").ifPresent(b -> b.setHidden(dismember >= 2));
                bakedModel.getBone("leg3").ifPresent(b -> b.setHidden(dismember >= 2));
            }
            return context;
        })
        .build();
    }
}
