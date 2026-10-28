package com.rpg.entity.npc.registry;

import com.rpg.RpgPerfection;
import net.minecraft.resources.Identifier;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NpcModelRegistry {

    public record NpcModelDefinition(
        Identifier id,
        String displayName,
        Identifier geoLocation,
        Identifier animLocation,
        Identifier defaultTexture,
        List<Identifier> availableTextures,
        float scale,
        float shadowRadius,
        String defaultIdleAnimation,
        String interactionAnimation
    ) {}

    private static final Map<Identifier, NpcModelDefinition> MODELS = new ConcurrentHashMap<>();
    
    public static final Identifier FALLBACK_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "player");

    public static final NpcModelDefinition FALLBACK = new NpcModelDefinition(
        FALLBACK_ID,
        "Humanoide Base (Steve/Alex)",
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/player.geo.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/player.animation.json"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/npc/steve_npc.png"),
        List.of(
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/npc/steve_npc.png"),
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/npc/alex_npc.png")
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
        List.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/blacksmith.png")),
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
        List.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/farmer.png")),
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
        List.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/lumberjack.png")),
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
        List.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/miner.png")),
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
        List.of(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/warrior.png")),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    static {
        registerDefaults();
    }

    private static void registerDefaults() {
        register(FALLBACK);
        register(BLACKSMITH);
        register(FARMER);
        register(LUMBERJACK);
        register(MINER);
        register(WARRIOR);
    }

    public static void register(NpcModelDefinition definition) {
        if (definition != null && definition.id() != null) {
            MODELS.put(definition.id(), definition);
        }
    }

    public static void clear() {
        MODELS.clear();
        registerDefaults();
    }

    public static NpcModelDefinition getModel(Identifier id) {
        if (id == null) return MODELS.getOrDefault(FALLBACK_ID, FALLBACK);
        NpcModelDefinition def = MODELS.get(id);
        if (def != null) return def;

        // Fallback por path si el namespace difiere (e.g. rpg_core o minecraft vs rpg-perfection)
        for (NpcModelDefinition d : MODELS.values()) {
            if (d.id().getPath().equalsIgnoreCase(id.getPath())) {
                return d;
            }
        }
        return MODELS.getOrDefault(FALLBACK_ID, FALLBACK);
    }

    public static NpcModelDefinition getModel(String idString) {
        if (idString == null || idString.isBlank()) return getModel(FALLBACK_ID);
        try {
            Identifier id = idString.contains(":") ? Identifier.parse(idString) : Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, idString);
            return getModel(id);
        } catch (Exception e) {
            return getModel(FALLBACK_ID);
        }
    }

    public static Collection<NpcModelDefinition> getAllModels() {
        if (MODELS.isEmpty()) {
            registerDefaults();
        }
        return Collections.unmodifiableCollection(MODELS.values());
    }
}
