package com.rpg.client.render.satchel;

import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;

public final class SatchelModelRegistry {

    private SatchelModelRegistry() {}

    public static final ExtraModelKey<BlockStateModel> SATCHEL_WORN_KEY = ExtraModelKey.create(
        () -> RpgPerfection.MOD_ID + ":satchel/satchel_worn"
    );

    public static void registerModelLoadingPlugin() {
        ModelLoadingPlugin.register(context -> {
            context.addModel(
                SATCHEL_WORN_KEY,
                SimpleUnbakedExtraModel.blockStateModel(
                    Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel/satchel_worn")
                )
            );
        });
    }

    public static BlockStateModel getWornModel() {
        FabricModelManager manager = (FabricModelManager) Minecraft.getInstance().getModelManager();
        return manager.getModel(SATCHEL_WORN_KEY);
    }
}
