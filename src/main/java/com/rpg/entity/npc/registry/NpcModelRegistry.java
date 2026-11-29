package com.rpg.entity.npc.registry;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.rpg.RpgPerfection;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NpcModelRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger("rpg-npc-models");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public record NpcTextureOption(
        Identifier id,
        String displayName
    ) {
        public static NpcTextureOption of(Identifier id) {
            if (id == null) return new NpcTextureOption(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/npc/steve_npc.png"), "Default");
            String path = id.getPath();
            int lastSlash = path.lastIndexOf('/');
            String name = (lastSlash >= 0) ? path.substring(lastSlash + 1) : path;
            if (name.endsWith(".png")) name = name.substring(0, name.length() - 4);
            name = name.replace('_', ' ').replace('-', ' ');
            if (!name.isEmpty()) {
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            }
            return new NpcTextureOption(id, name);
        }

        public static NpcTextureOption of(Identifier id, String displayName) {
            return new NpcTextureOption(id, (displayName != null && !displayName.isBlank()) ? displayName : of(id).displayName());
        }
    }

    public record NpcModelDefinition(
        Identifier id,
        String displayName,
        Identifier geoLocation,
        Identifier animLocation,
        Identifier defaultTexture,
        List<NpcTextureOption> availableTextures,
        float scale,
        float shadowRadius,
        String defaultIdleAnimation,
        String interactionAnimation
    ) {
        public List<Identifier> getTextureIds() {
            List<Identifier> list = new ArrayList<>();
            for (NpcTextureOption opt : availableTextures) {
                list.add(opt.id());
            }
            return list;
        }

        public String getTextureDisplayName(String textureId) {
            if (textureId == null || textureId.isBlank()) return "Por Defecto";
            for (NpcTextureOption opt : availableTextures) {
                if (opt.id().toString().equalsIgnoreCase(textureId) || opt.id().getPath().equalsIgnoreCase(textureId)) {
                    return opt.displayName();
                }
            }
            Identifier parsed = Identifier.tryParse(textureId.contains(":") ? textureId : RpgPerfection.MOD_ID + ":" + textureId);
            return NpcTextureOption.of(parsed != null ? parsed : defaultTexture).displayName();
        }
    }

    private static final Map<Identifier, NpcModelDefinition> MODELS = new ConcurrentHashMap<>();
    private static final Map<String, NpcModelDefinition> BY_KEY = new ConcurrentHashMap<>();
    private static volatile boolean configLoaded = false;
    
    public static final Identifier FALLBACK_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "player");

    public static final NpcModelDefinition FALLBACK = new NpcModelDefinition(
        FALLBACK_ID,
        "Humanoide Base (Steve/Alex)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/player.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/player.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/npc/steve_npc.png"),
        List.of(
            NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/npc/steve_npc.png"), "Steve Clásico"),
            NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/npc/alex_npc.png"), "Alex Exploradora")
        ),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    public static final NpcModelDefinition BLACKSMITH = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blacksmith"),
        "Maestro Forjador (Herrero 3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/blacksmith.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/blacksmith.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/blacksmith.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/blacksmith.png"), "Herrero")),
        1.0f,
        0.6f,
        "idle",
        "work"
    );

    public static final NpcModelDefinition FARMER = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "farmer"),
        "Granjero / Agricultor (3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/farmer.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/farmer.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/farmer.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/farmer.png"), "Granjero")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    public static final NpcModelDefinition LUMBERJACK = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "lumberjack"),
        "Leñador (3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/lumberjack.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/lumberjack.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/lumberjack.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/lumberjack.png"), "Leñador")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    public static final NpcModelDefinition MINER = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "miner"),
        "Minero Excavador (3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/miner.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/miner.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/miner.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/miner.png"), "Minero")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    public static final NpcModelDefinition WARRIOR = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "warrior"),
        "Guerrero Arquero (3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/warrior.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/warrior.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/warrior.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/warrior.png"), "Guerrero")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );


    public static final NpcModelDefinition ENCHANTRESS = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchantress"),
        "Hechicera (3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/enchantress.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/enchantress.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/enchantress.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/enchantress.png"), "Hechicera (3D)")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    public static final NpcModelDefinition JESTER = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "jester"),
        "Bufón (3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/jester.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/jester.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/jester.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/jester.png"), "Bufón (3D)")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    public static final NpcModelDefinition KING = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "king"),
        "Rey (3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/king.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/king.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/king.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/king.png"), "Rey (3D)")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    public static final NpcModelDefinition KNIGHT = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "knight"),
        "Caballero (3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/knight.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/knight.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/knight.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/knight.png"), "Caballero (3D)")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    public static final NpcModelDefinition TAVERN = new NpcModelDefinition(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tavern"),
        "Posadero (3D)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/tavern.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/tavern.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/tavern.png"),
        List.of(NpcTextureOption.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/tavern.png"), "Posadero (3D)")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    static {
        registerDefaults();
        loadFromConfigDirectory();
    }

    public static void registerDefaults() {
        register(FALLBACK);
        register(BLACKSMITH);
        register(FARMER);
        register(LUMBERJACK);
        register(MINER);
        register(WARRIOR);
        register(ENCHANTRESS);
        register(JESTER);
        register(KING);
        register(KNIGHT);
        register(TAVERN);
    }

    public static void register(NpcModelDefinition definition) {
        if (definition != null && definition.id() != null) {
            MODELS.put(definition.id(), definition);
            BY_KEY.put(definition.id().toString().toLowerCase(Locale.ROOT), definition);
            BY_KEY.put(definition.id().getPath().toLowerCase(Locale.ROOT), definition);
        }
    }

    public static void clear() {
        MODELS.clear();
        BY_KEY.clear();
        configLoaded = false;
        registerDefaults();
    }

    public static Identifier parseSafeId(String str) {
        if (str == null || str.isBlank()) return FALLBACK_ID;
        Identifier id = Identifier.tryParse(str);
        if (id == null) {
            String[] parts = str.split(":", 2);
            return parts.length == 2
                ? Identifier.fromNamespaceAndPath(parts[0], parts[1])
                : Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, str);
        }
        return id;
    }

    public static NpcModelDefinition parseModelFromJson(JsonObject json) {
        if (json == null || !json.has("id")) return null;

        Identifier modelId = parseSafeId(json.get("id").getAsString());
        String displayName = json.has("display_name") ? json.get("display_name").getAsString() : modelId.getPath();

        Identifier geo = json.has("geo_path")
            ? parseSafeId(json.get("geo_path").getAsString())
            : FALLBACK.geoLocation();

        Identifier anim = json.has("animation_path")
            ? parseSafeId(json.get("animation_path").getAsString())
            : FALLBACK.animLocation();

        Identifier defTexture = json.has("default_texture")
            ? parseSafeId(json.get("default_texture").getAsString())
            : FALLBACK.defaultTexture();

        List<NpcTextureOption> textures = new ArrayList<>();
        if (json.has("available_textures") && json.get("available_textures").isJsonArray()) {
            JsonArray arr = json.getAsJsonArray("available_textures");
            for (JsonElement elem : arr) {
                if (elem.isJsonObject()) {
                    JsonObject obj = elem.getAsJsonObject();
                    if (obj.has("id")) {
                        Identifier texId = parseSafeId(obj.get("id").getAsString());
                        String name = obj.has("name") ? obj.get("name").getAsString() : null;
                        textures.add(NpcTextureOption.of(texId, name));
                    }
                } else if (elem.isJsonPrimitive()) {
                    Identifier texId = parseSafeId(elem.getAsString());
                    textures.add(NpcTextureOption.of(texId));
                }
            }
        }
        if (textures.isEmpty()) {
            textures.add(NpcTextureOption.of(defTexture));
        }

        float scale = json.has("scale") ? json.get("scale").getAsFloat() : 1.0f;
        float shadow = json.has("shadow_radius") ? json.get("shadow_radius").getAsFloat() : 0.5f;
        String idle = json.has("default_idle_animation") ? json.get("default_idle_animation").getAsString() : "idle";
        String wave = json.has("interaction_animation") ? json.get("interaction_animation").getAsString() : "wave";

        return new NpcModelDefinition(modelId, displayName, geo, anim, defTexture, textures, scale, shadow, idle, wave);
    }

    public static Path getConfigDirectory() {
        return FabricLoader.getInstance().getConfigDir().resolve("rpg-perfection").resolve("npc_models");
    }

    public static void loadFromConfigDirectory() {
        try {
            Path dir = getConfigDirectory();
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
                exportDefaultTemplates(dir);
            }

            int loaded = 0;
            try (var stream = Files.list(dir)) {
                for (Path file : stream.filter(p -> p.toString().endsWith(".json")).toList()) {
                    try (Reader reader = new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8)) {
                        JsonObject json = GSON.fromJson(reader, JsonObject.class);
                        NpcModelDefinition def = parseModelFromJson(json);
                        if (def != null) {
                            register(def);
                            loaded++;
                        }
                    } catch (Exception ex) {
                        LOGGER.error("Error al cargar modelo modular desde: {}", file, ex);
                    }
                }
            }
            configLoaded = true;
            if (loaded > 0) {
                LOGGER.info("Cargados {} modelos modulares de NPC desde config/rpg-perfection/npc_models/", loaded);
            }
        } catch (Exception e) {
            LOGGER.error("No se pudo escanear el directorio config/rpg-perfection/npc_models", e);
        }
    }

    private static void exportDefaultTemplates(Path dir) {
        List<NpcModelDefinition> defaults = List.of(FALLBACK, BLACKSMITH, FARMER, LUMBERJACK, MINER, WARRIOR);
        for (NpcModelDefinition def : defaults) {
            Path targetFile = dir.resolve(def.id().getPath() + ".json");
            if (!Files.exists(targetFile)) {
                try (Writer writer = new OutputStreamWriter(Files.newOutputStream(targetFile), StandardCharsets.UTF_8)) {
                    JsonObject root = new JsonObject();
                    root.addProperty("id", def.id().toString());
                    root.addProperty("display_name", def.displayName());
                    root.addProperty("geo_path", def.geoLocation().toString());
                    root.addProperty("animation_path", def.animLocation().toString());
                    root.addProperty("default_texture", def.defaultTexture().toString());

                    JsonArray textures = new JsonArray();
                    for (NpcTextureOption opt : def.availableTextures()) {
                        JsonObject tObj = new JsonObject();
                        tObj.addProperty("id", opt.id().toString());
                        tObj.addProperty("name", opt.displayName());
                        textures.add(tObj);
                    }
                    root.add("available_textures", textures);
                    root.addProperty("scale", def.scale());
                    root.addProperty("shadow_radius", def.shadowRadius());
                    root.addProperty("default_idle_animation", def.defaultIdleAnimation());
                    root.addProperty("interaction_animation", def.interactionAnimation());

                    GSON.toJson(root, writer);
                } catch (Exception ex) {
                    LOGGER.warn("No se pudo exportar plantilla {}", targetFile, ex);
                }
            }
        }
    }

    public static void ensureLoaded() {
        if (!configLoaded) {
            synchronized (NpcModelRegistry.class) {
                if (!configLoaded) {
                    if (MODELS.isEmpty()) {
                        registerDefaults();
                    }
                    loadFromConfigDirectory();
                }
            }
        }
    }

    public static void reloadModels() {
        clear();
        loadFromConfigDirectory();
    }

    public static NpcModelDefinition getModel(Identifier id) {
        if (id == null) return MODELS.getOrDefault(FALLBACK_ID, FALLBACK);
        NpcModelDefinition def = MODELS.get(id);
        if (def != null) return def;

        ensureLoaded();
        def = MODELS.get(id);
        if (def != null) return def;

        // Fallback por path si el namespace difiere
        String path = id.getPath().toLowerCase(Locale.ROOT);
        def = BY_KEY.get(path);
        if (def != null) return def;

        for (NpcModelDefinition d : MODELS.values()) {
            if (d.id().getPath().equalsIgnoreCase(path)) {
                return d;
            }
        }
        return MODELS.getOrDefault(FALLBACK_ID, FALLBACK);
    }

    public static NpcModelDefinition getModel(String idString) {
        if (idString == null || idString.isBlank()) return getModel(FALLBACK_ID);
        String key = idString.toLowerCase(Locale.ROOT);
        NpcModelDefinition cached = BY_KEY.get(key);
        if (cached != null) return cached;

        ensureLoaded();
        cached = BY_KEY.get(key);
        if (cached != null) return cached;

        try {
            Identifier id = idString.contains(":") ? Identifier.parse(idString) : Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, idString);
            return getModel(id);
        } catch (Exception e) {
            return getModel(FALLBACK_ID);
        }
    }

    public static Collection<NpcModelDefinition> getAllModels() {
        ensureLoaded();
        return Collections.unmodifiableCollection(MODELS.values());
    }
}
