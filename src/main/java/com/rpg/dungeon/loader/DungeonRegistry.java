package com.rpg.dungeon.loader;

import com.rpg.dungeon.data.DungeonDefinition;
import net.minecraft.resources.Identifier;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class DungeonRegistry {
    private static final Map<Identifier, DungeonDefinition> DUNGEONS = new ConcurrentHashMap<>();

    private DungeonRegistry() {}

    public static void register(DungeonDefinition definition) {
        if (definition != null && definition.id() != null) {
            DUNGEONS.put(definition.id(), definition);
        }
    }

    public static Optional<DungeonDefinition> get(Identifier id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(DUNGEONS.get(id));
    }

    public static boolean has(Identifier id) {
        return id != null && DUNGEONS.containsKey(id);
    }

    public static Collection<DungeonDefinition> getAll() {
        return Collections.unmodifiableCollection(DUNGEONS.values());
    }

    public static void clear() {
        DUNGEONS.clear();
    }
}
