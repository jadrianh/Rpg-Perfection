package com.rpg.client.render.goblin;

import com.rpg.RpgPerfection;
import com.rpg.entity.goblin.BomberGoblinEntity;
import com.rpg.entity.goblin.GoblinEntity;
import com.rpg.entity.goblin.GoblinRangerEntity;
import com.rpg.entity.goblin.SpearGoblinEntity;
import com.rpg.registry.ModEntities;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.Identifier;

/** Registro único de capas y renderers vanilla de las cuatro patrullas goblin. */
@Environment(EnvType.CLIENT)
public final class GoblinRenderers {

    private GoblinRenderers() {
    }

    public static void register() {
        ModelLayerRegistry.registerModelLayer(
            GoblinModelLayers.GOBLIN, () -> GoblinModel.createBodyLayer(GoblinModel.Variant.GOBLIN)
        );
        ModelLayerRegistry.registerModelLayer(
            GoblinModelLayers.SPEAR_GOBLIN, () -> GoblinModel.createBodyLayer(GoblinModel.Variant.SPEAR_GOBLIN)
        );
        ModelLayerRegistry.registerModelLayer(
            GoblinModelLayers.GOBLIN_RANGER, () -> GoblinModel.createBodyLayer(GoblinModel.Variant.RANGER)
        );
        ModelLayerRegistry.registerModelLayer(
            GoblinModelLayers.BOMBER_GOBLIN, () -> GoblinModel.createBodyLayer(GoblinModel.Variant.BOMBER)
        );

        EntityRenderers.register(
            ModEntities.GOBLIN,
            context -> new GoblinRenderer<GoblinEntity>(
                context, GoblinModel.Variant.GOBLIN,
                new GoblinRenderer.ModelLayerLocationHolder(GoblinModelLayers.GOBLIN),
                texture("goblin_1")
            )
        );
        EntityRenderers.register(
            ModEntities.SPEAR_GOBLIN,
            context -> new GoblinRenderer<SpearGoblinEntity>(
                context, GoblinModel.Variant.SPEAR_GOBLIN,
                new GoblinRenderer.ModelLayerLocationHolder(GoblinModelLayers.SPEAR_GOBLIN),
                texture("spear_goblin")
            )
        );
        EntityRenderers.register(
            ModEntities.GOBLIN_RANGER,
            context -> new GoblinRenderer<GoblinRangerEntity>(
                context, GoblinModel.Variant.RANGER,
                new GoblinRenderer.ModelLayerLocationHolder(GoblinModelLayers.GOBLIN_RANGER),
                texture("goblin_ranger_1")
            )
        );
        EntityRenderers.register(
            ModEntities.BOMBER_GOBLIN,
            context -> new GoblinRenderer<BomberGoblinEntity>(
                context, GoblinModel.Variant.BOMBER,
                new GoblinRenderer.ModelLayerLocationHolder(GoblinModelLayers.BOMBER_GOBLIN),
                texture("bomber_goblin")
            )
        );
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/goblin/" + name + ".png");
    }
}
