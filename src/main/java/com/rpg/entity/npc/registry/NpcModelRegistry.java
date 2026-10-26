package com.rpg.entity.npc.registry;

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
    
    public static final Identifier FALLBACK_ID = Identifier.fromNamespaceAndPath("rpg_perfection", "player");

    public static final NpcModelDefinition FALLBACK = new NpcModelDefinition(
        FALLBACK_ID,
        "Humanoide Base (Steve)",
        Identifier.fromNamespaceAndPath("rpg_perfection", "geo/player.geo.json"),
        Identifier.fromNamespaceAndPath("rpg_perfection", "animations/player.animation.json"),
        Identifier.fromNamespaceAndPath("rpg_perfection", "textures/entity/npc/steve_npc.png"),
        List.of(
            Identifier.fromNamespaceAndPath("rpg_perfection", "textures/entity/npc/steve_npc.png"),
            Identifier.fromNamespaceAndPath("rpg_perfection", "textures/entity/npc/alex_npc.png")
        ),
        1.0f,
        0.5f,
        "idle",
        "wave"
    );

    public static void register(NpcModelDefinition definition) {
        if (definition != null && definition.id() != null) {
            MODELS.put(definition.id(), definition);
        }
    }

    public static void clear() {
        MODELS.clear();
        register(FALLBACK);
    }

    public static NpcModelDefinition getModel(Identifier id) {
        if (id == null) return MODELS.getOrDefault(FALLBACK_ID, FALLBACK);
        return MODELS.getOrDefault(id, MODELS.getOrDefault(FALLBACK_ID, FALLBACK));
    }

    public static NpcModelDefinition getModel(String idString) {
        if (idString == null || idString.isBlank()) return getModel(FALLBACK_ID);
        try {
            return getModel(Identifier.parse(idString.contains(":") ? idString : "rpg_perfection:" + idString));
        } catch (Exception e) {
            return getModel(FALLBACK_ID);
        }
    }

    public static Collection<NpcModelDefinition> getAllModels() {
        if (MODELS.isEmpty()) {
            register(FALLBACK);
        }
        return Collections.unmodifiableCollection(MODELS.values());
    }
}