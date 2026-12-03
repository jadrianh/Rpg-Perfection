package com.rpg.treasure;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Loot selector extensible: los biomas exactos tienen prioridad sobre etiquetas; la primera
 * etiqueta coincidente registrada gana y la tabla de la variante sigue siendo el fallback.
 */
public final class TreasureChestBiomeLoot {

    private static final Map<ResourceKey<Biome>, EnumMap<TreasureChestVariant, ResourceKey<LootTable>>> BIOME_TABLES =
        new LinkedHashMap<>();
    private static final Map<TagKey<Biome>, EnumMap<TreasureChestVariant, ResourceKey<LootTable>>> TAG_TABLES =
        new LinkedHashMap<>();

    private TreasureChestBiomeLoot() {
    }

    /** Registers a mapping that takes precedence over every biome-tag mapping. */
    public static synchronized void registerBiomeTable(
        ResourceKey<Biome> biome,
        TreasureChestVariant variant,
        ResourceKey<LootTable> lootTable
    ) {
        register(BIOME_TABLES, biome, variant, lootTable);
    }

    /** Registers a tag mapping; when multiple tags match, the first registered mapping is used. */
    public static synchronized void registerBiomeTagTable(
        TagKey<Biome> biomeTag,
        TreasureChestVariant variant,
        ResourceKey<LootTable> lootTable
    ) {
        register(TAG_TABLES, biomeTag, variant, lootTable);
    }

    public static synchronized Optional<ResourceKey<LootTable>> resolve(
        Holder<Biome> biome,
        TreasureChestVariant variant
    ) {
        ResourceKey<Biome> biomeKey = biome.unwrapKey().orElse(null);
        if (biomeKey != null) {
            ResourceKey<LootTable> exactMatch = get(BIOME_TABLES.get(biomeKey), variant);
            if (exactMatch != null) {
                return Optional.of(exactMatch);
            }
        }

        for (Map.Entry<TagKey<Biome>, EnumMap<TreasureChestVariant, ResourceKey<LootTable>>> entry : TAG_TABLES.entrySet()) {
            if (biome.is(entry.getKey())) {
                ResourceKey<LootTable> tagMatch = get(entry.getValue(), variant);
                if (tagMatch != null) {
                    return Optional.of(tagMatch);
                }
            }
        }
        return Optional.empty();
    }

    private static <T> void register(
        Map<T, EnumMap<TreasureChestVariant, ResourceKey<LootTable>>> mappings,
        T selector,
        TreasureChestVariant variant,
        ResourceKey<LootTable> lootTable
    ) {
        Objects.requireNonNull(selector, "selector");
        Objects.requireNonNull(variant, "variant");
        Objects.requireNonNull(lootTable, "lootTable");
        mappings.computeIfAbsent(selector, ignored -> new EnumMap<>(TreasureChestVariant.class))
            .put(variant, lootTable);
    }

    private static @Nullable ResourceKey<LootTable> get(
        @Nullable EnumMap<TreasureChestVariant, ResourceKey<LootTable>> tables,
        TreasureChestVariant variant
    ) {
        return tables == null ? null : tables.get(variant);
    }
}
