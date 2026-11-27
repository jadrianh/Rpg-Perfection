package com.rpg.client.render.backpack;

import com.rpg.RpgPerfection;
import com.rpg.cosmetics.backpack.BackpackCosmetics;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class BackpackModelRegistry {

    private BackpackModelRegistry() {}

    private static final Map<Identifier, ExtraModelKey<BlockStateModel>> BASE_MODEL_KEYS = new HashMap<>();
    private static final Map<Identifier, ExtraModelKey<BlockStateModel>> STRAPS_MODEL_KEYS = new HashMap<>();

    public static final ExtraModelKey<BlockStateModel> COGWHEEL_WHEEL_KEY = ExtraModelKey.create(() -> RpgPerfection.MOD_ID + ":backpack/cogwheel_wheel");
    public static final ExtraModelKey<BlockStateModel> END_CRYSTAL_FRAME_KEY = ExtraModelKey.create(() -> RpgPerfection.MOD_ID + ":backpack/end_crystal_frame");
    public static final ExtraModelKey<BlockStateModel> END_CRYSTAL_INNER_KEY = ExtraModelKey.create(() -> RpgPerfection.MOD_ID + ":backpack/end_crystal_inner");

    static {
        for (Identifier id : BackpackCosmetics.ALL) {
            String name = id.getPath();
            BASE_MODEL_KEYS.put(id, ExtraModelKey.create(() -> RpgPerfection.MOD_ID + ":backpack/" + name));
            STRAPS_MODEL_KEYS.put(id, ExtraModelKey.create(() -> RpgPerfection.MOD_ID + ":backpack/" + name + "_straps"));
        }
    }

    public static void registerModelLoadingPlugin() {
        ModelLoadingPlugin.register(context -> {
            for (Identifier id : BackpackCosmetics.ALL) {
                String name = id.getPath();
                Identifier baseModelId = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/" + name);
                Identifier strapsModelId = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/" + name + "_straps");

                context.addModel(BASE_MODEL_KEYS.get(id), SimpleUnbakedExtraModel.blockStateModel(baseModelId));
                context.addModel(STRAPS_MODEL_KEYS.get(id), SimpleUnbakedExtraModel.blockStateModel(strapsModelId));
            }

            context.addModel(COGWHEEL_WHEEL_KEY, SimpleUnbakedExtraModel.blockStateModel(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/cogwheel_wheel")));
            context.addModel(END_CRYSTAL_FRAME_KEY, SimpleUnbakedExtraModel.blockStateModel(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/end_crystal_frame")));
            context.addModel(END_CRYSTAL_INNER_KEY, SimpleUnbakedExtraModel.blockStateModel(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/end_crystal_inner")));
        });
    }

    public static BlockStateModel getBaseModel(Identifier cosmetic) {
        Identifier normalized = BackpackCosmetics.normalize(cosmetic);
        ExtraModelKey<BlockStateModel> key = BASE_MODEL_KEYS.get(normalized);
        if (key == null) {
            return null;
        }
        FabricModelManager manager = (FabricModelManager) Minecraft.getInstance().getModelManager();
        return manager.getModel(key);
    }

    public static BlockStateModel getStrapsModel(Identifier cosmetic) {
        Identifier normalized = BackpackCosmetics.normalize(cosmetic);
        ExtraModelKey<BlockStateModel> key = STRAPS_MODEL_KEYS.get(normalized);
        if (key == null) {
            return null;
        }
        FabricModelManager manager = (FabricModelManager) Minecraft.getInstance().getModelManager();
        return manager.getModel(key);
    }

    public static BlockStateModel getCogwheelWheelModel() {
        FabricModelManager manager = (FabricModelManager) Minecraft.getInstance().getModelManager();
        return manager.getModel(COGWHEEL_WHEEL_KEY);
    }

    public static BlockStateModel getEndCrystalFrameModel() {
        FabricModelManager manager = (FabricModelManager) Minecraft.getInstance().getModelManager();
        return manager.getModel(END_CRYSTAL_FRAME_KEY);
    }

    public static BlockStateModel getEndCrystalInnerModel() {
        FabricModelManager manager = (FabricModelManager) Minecraft.getInstance().getModelManager();
        return manager.getModel(END_CRYSTAL_INNER_KEY);
    }
}
