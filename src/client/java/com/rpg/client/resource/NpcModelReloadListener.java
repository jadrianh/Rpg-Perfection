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
                if (json == null || !json.has("id")) return;

                Identifier modelId = parseSafeId(json.get("id").getAsString());
                String displayName = json.has("display_name") ? json.get("display_name").getAsString() : modelId.getPath();

                Identifier geo = json.has("geo_path") 
                    ? parseSafeId(json.get("geo_path").getAsString()) 
                    : NpcModelRegistry.FALLBACK.geoLocation();

                Identifier anim = json.has("animation_path") 
                    ? parseSafeId(json.get("animation_path").getAsString()) 
                    : NpcModelRegistry.FALLBACK.animLocation();

                Identifier defTexture = json.has("default_texture") 
                    ? parseSafeId(json.get("default_texture").getAsString()) 
                    : NpcModelRegistry.FALLBACK.defaultTexture();

                List<Identifier> textures = new ArrayList<>();
                if (json.has("available_textures") && json.get("available_textures").isJsonArray()) {
                    json.getAsJsonArray("available_textures").forEach(elem -> textures.add(parseSafeId(elem.getAsString())));
                }
                if (textures.isEmpty()) {
                    textures.add(defTexture);
                }

                float scale = json.has("scale") ? json.get("scale").getAsFloat() : 1.0f;
                float shadow = json.has("shadow_radius") ? json.get("shadow_radius").getAsFloat() : 0.5f;
                String idle = json.has("default_idle_animation") ? json.get("default_idle_animation").getAsString() : "idle";
                String wave = json.has("interaction_animation") ? json.get("interaction_animation").getAsString() : "wave";

                parsedModels.put(modelId, new NpcModelRegistry.NpcModelDefinition(
                    modelId, displayName, geo, anim, defTexture, textures, scale, shadow, idle, wave
                ));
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
        LOGGER.info("Cargados {} modelos de NPC Data-Driven exitosamente.", parsedModels.size());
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