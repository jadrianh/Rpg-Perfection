package com.rpg.client.render.npc;

import com.rpg.entity.npc.NpcEntity;
import com.rpg.entity.npc.registry.NpcModelRegistry;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class DynamicAzNpcRenderer extends AzEntityRenderer<NpcEntity> {

    public DynamicAzNpcRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<NpcEntity> createConfig() {
        return AzEntityRendererConfig.<NpcEntity>builder(
            DynamicAzNpcModel::getModelLocation,
            DynamicAzNpcModel::getTextureLocation
        )
        .setAnimatorProvider(DynamicAzNpcAnimator::new)
        .setShadowRadius(DynamicAzNpcRenderer::getShadowRadius)
        .setScale(DynamicAzNpcRenderer::getScale)
        .build();
    }

    private static float getShadowRadius(NpcEntity entity) {
        NpcModelRegistry.NpcModelDefinition def = NpcModelRegistry.getModel(entity.getModelId());
        return (def != null) ? def.shadowRadius() : 0.5f;
    }

    private static float getScale(NpcEntity entity) {
        NpcModelRegistry.NpcModelDefinition def = NpcModelRegistry.getModel(entity.getModelId());
        float modelScale = (def != null) ? def.scale() : 1.0f;
        return entity.getNpcScale() * modelScale;
    }

    @Override
    public void extractRenderState(NpcEntity entity, mod.azure.azurelib.render.entity.AzEntityRenderState state, float delta) {
        super.extractRenderState(entity, state, delta);

        if (state.nameTag != null) {
            String title = entity.getNpcTitle();
            if (title != null && !title.isBlank()) {
                String formatted = title.startsWith("§") ? title : ("§7[" + title + "]");
                state.scoreText = net.minecraft.network.chat.Component.literal(formatted);
            } else {
                state.scoreText = null;
            }
        }
    }
}
