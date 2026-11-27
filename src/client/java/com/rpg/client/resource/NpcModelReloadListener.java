package com.rpg.client.resource;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.rpg.RpgPerfection;
import com.rpg.entity.npc.registry.NpcModelRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NpcModelReloadListener extends SimplePreparableReloadListener<Map<Identifier, NpcModelRegistry.NpcModelDefinition>> {
    private static final Logger LOGGER = LoggerFactory.getLogger("rpg-model-reloader");
    private static final Gson GSON = new Gson();

    @Override
    protected Map<Identifier, NpcModelRegistry.NpcModelDefinition> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<Identifier, NpcModelRegistry.NpcModelDefinition> parsedModels = new HashMap<>();

        resourceManager.listResources("npc_models", path -> path.getPath().endsWith(".json")).forEach((location, resource) -> {
            try (var reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json == null) return;
                NpcModelRegistry.NpcModelDefinition def = NpcModelRegistry.parseModelFromJson(json);
                if (def != null) {
                    parsedModels.put(def.id(), def);
                }
            } catch (Exception e) {
                LOGGER.error("Error al procesar definicion de modelo en: {}", location, e);
            }
        });

        return parsedModels;
    }

    @Override
    protected void apply(Map<Identifier, NpcModelRegistry.NpcModelDefinition> parsedModels, ResourceManager resourceManager, ProfilerFiller profiler) {
        NpcModelRegistry.clear();
        parsedModels.values().forEach(NpcModelRegistry::register);
        NpcModelRegistry.loadFromConfigDirectory();
        LOGGER.info("Cargados {} modelos de NPC modulares exitosamente.", NpcModelRegistry.getAllModels().size());
    }

    private static Identifier parseSafeId(String str) {
        Identifier id = Identifier.tryParse(str);
        if (id == null) {
            String[] parts = str.split(":", 2);
            return parts.length == 2 
                ? Identifier.fromNamespaceAndPath(parts[0], parts[1]) 
                : Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, str);
        }
        return id;
    }
}