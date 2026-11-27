package com.rpg.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class RpgConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("rpg-config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("rpg_config.json");

    public static final int DEFAULT_ARTIFACT_SLOTS = 3;
    public static final int MIN_ARTIFACT_SLOTS = 1;
    public static final int MAX_ARTIFACT_SLOTS = 8;

    private static int artifactSlots = DEFAULT_ARTIFACT_SLOTS;

    private RpgConfig() {}

    public static int getArtifactSlots() {
        return artifactSlots;
    }

    public static void setArtifactSlots(int slots) {
        artifactSlots = Math.clamp(slots, MIN_ARTIFACT_SLOTS, MAX_ARTIFACT_SLOTS);
        save();
    }

    public static synchronized void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.has("artifactSlots")) {
                int readSlots = json.get("artifactSlots").getAsInt();
                artifactSlots = Math.clamp(readSlots, MIN_ARTIFACT_SLOTS, MAX_ARTIFACT_SLOTS);
            }
        } catch (Exception e) {
            LOGGER.error("Error al cargar la configuracion de rpg_config.json, usando valores por defecto", e);
            artifactSlots = DEFAULT_ARTIFACT_SLOTS;
        }
    }

    public static synchronized void save() {
        try {
            if (CONFIG_PATH.getParent() != null) {
                Files.createDirectories(CONFIG_PATH.getParent());
            }
            JsonObject json = new JsonObject();
            json.addProperty("artifactSlots", artifactSlots);

            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(json, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Error al guardar la configuracion en rpg_config.json", e);
        }
    }

    static {
        load();
    }
}
