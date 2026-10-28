package com.rpg.client.render.npc;

import com.rpg.RpgPerfection;
import com.rpg.entity.npc.NpcEntity;
import com.rpg.entity.npc.registry.NpcModelRegistry;
import net.minecraft.resources.Identifier;

/**
 * Proveedor dinámico de recursos (modelo, textura y animación) para NpcEntity.
 * En AzureLib 4.x la clase abstracta GeoModel fue eliminada en favor de funciones proveedoras
 * integradas en AzEntityRendererConfig y AzEntityAnimator.
 */
public final class DynamicAzNpcModel {

    private DynamicAzNpcModel() {}

    public static Identifier getModelLocation(NpcEntity entity) {
        String modelKey = entity.getModelId();
        NpcModelRegistry.NpcModelDefinition def = NpcModelRegistry.getModel(modelKey);
        return def != null ? def.geoLocation() : NpcModelRegistry.FALLBACK.geoLocation();
    }

    public static Identifier getTextureLocation(NpcEntity entity) {
        String textureKey = entity.getTextureId();
        if (textureKey != null && !textureKey.isBlank()) {
            Identifier id = Identifier.tryParse(textureKey.contains(":") ? textureKey : RpgPerfection.MOD_ID + ":" + textureKey);
            if (id != null) return id;
        }

        NpcModelRegistry.NpcModelDefinition def = NpcModelRegistry.getModel(entity.getModelId());
        return def != null ? def.defaultTexture() : NpcModelRegistry.FALLBACK.defaultTexture();
    }

    public static Identifier getAnimationLocation(NpcEntity entity) {
        String modelKey = entity.getModelId();
        NpcModelRegistry.NpcModelDefinition def = NpcModelRegistry.getModel(modelKey);
        return def != null ? def.animLocation() : NpcModelRegistry.FALLBACK.animLocation();
    }
}
