package com.rpg.client.render.boss.voras;

import com.rpg.RpgPerfection;
import com.rpg.entity.boss.voras.VorasUndeadBossEntity;
import mod.azure.azurelib.model.AzBakedModel;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.render.layer.AzAutoGlowingLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class VorasUndeadBossRenderer extends AzEntityRenderer<VorasUndeadBossEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/voras.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/boss/voras/voras.png");

    private static final String[] BROKEN_BONES = {
        "pedipalp2", "pedipalp3", "fang",
        "leg2", "leg3", "leg14", "leg15",
        "leg17", "leg18", "leg5", "leg6"
    };

    public VorasUndeadBossRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<VorasUndeadBossEntity> createConfig() {
        return AzEntityRendererConfig.<VorasUndeadBossEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(VorasUndeadBossAnimator::new)
        .addRenderLayer(new AzAutoGlowingLayer<>())
        .setShadowRadius(entity -> 1.5F)
        .setPrerenderEntry(context -> {
            AzBakedModel bakedModel = context.bakedModel();
            if (bakedModel != null) {
                // Ocultar extremidades destruidas y pedipalpos en el modelo no-muerto
                for (String bone : BROKEN_BONES) {
                    bakedModel.getBone(bone).ifPresent(b -> b.setHidden(true));
                }
            }
            return context;
        })
        .build();
    }
}
