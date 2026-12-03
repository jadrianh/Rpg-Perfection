package com.rpg.item.artifact;

import com.rpg.RpgPerfection;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.registry.ModDataComponents;
import com.rpg.item.RpgItems;
import com.rpg.treasure.TreasureChestBiomeLoot;
import com.rpg.treasure.TreasureChestVariant;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class ArtifactLootHandler {

    private static final TagKey<Biome> FORESTED_BIOMES = TagKey.create(
        Registries.BIOME,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "forested_treasure_chests")
    );
    private static final Identifier MINESHAFT_LOOT = Identifier.fromNamespaceAndPath("minecraft", "chests/abandoned_mineshaft");
    private static final Identifier OUTPOST_LOOT = Identifier.fromNamespaceAndPath("minecraft", "chests/pillager_outpost");
    private static final Identifier MANSION_LOOT = Identifier.fromNamespaceAndPath("minecraft", "chests/woodland_mansion");

    private ArtifactLootHandler() {
    }

    public static void init() {
        for (TreasureChestVariant variant : TreasureChestVariant.values()) {
            TreasureChestBiomeLoot.registerBiomeTagTable(FORESTED_BIOMES, variant, forestLootTable(variant));
        }

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            Identifier id = key.identifier();
            if (id.equals(MINESHAFT_LOOT)) {
                tableBuilder.pool(LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(0.02F))
                    .add(LootItem.lootTableItem(RpgItems.LOST_SHAFT_CHISEL))
                    .build());
                return;
            }

            if (id.equals(OUTPOST_LOOT) || id.equals(MANSION_LOOT) || isForestedTreasureTable(id)) {
                tableBuilder.pool(mapleSyrupPool());
            }
        });
    }

    private static LootPool mapleSyrupPool() {
        return LootPool.lootPool()
            .setRolls(ContextIntProviders.exactly(1))
            .when(LootItemRandomChanceCondition.randomChance(0.05F))
            .add(mapleSyrupEntry(ArtifactRarity.COMMON, 70))
            .add(mapleSyrupEntry(ArtifactRarity.RARE, 20))
            .add(mapleSyrupEntry(ArtifactRarity.SPECIAL, 8))
            .add(mapleSyrupEntry(ArtifactRarity.UNIQUE, 2))
            .build();
    }

    private static net.minecraft.world.level.storage.loot.entries.UniformContainerBase.Builder<?> mapleSyrupEntry(
        ArtifactRarity rarity,
        int weight
    ) {
        return LootItem.lootTableItem(RpgItems.BOTTLE_OF_MAPPLE_SYRUP)
            .setWeight(weight)
            .apply(SetComponentsFunction.setComponent(ModDataComponents.RARITY, rarity));
    }

    private static boolean isForestedTreasureTable(Identifier id) {
        for (TreasureChestVariant variant : TreasureChestVariant.values()) {
            if (id.equals(forestLootTable(variant).identifier())) {
                return true;
            }
        }
        return false;
    }

    private static ResourceKey<LootTable> forestLootTable(TreasureChestVariant variant) {
        return ResourceKey.create(
            Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "chests/forest_treasure_chest_" + variant.getSerializedName())
        );
    }
}
