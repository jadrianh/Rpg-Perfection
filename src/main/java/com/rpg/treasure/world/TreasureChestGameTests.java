package com.rpg.treasure.world;

import com.rpg.registry.ModBlocks;
import com.rpg.treasure.TreasureChestVariant;
import com.rpg.treasure.TreasureChestBiomeLoot;
import com.rpg.treasure.block.TreasureChestBlock;
import com.rpg.treasure.block.entity.TreasureChestBlockEntity;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootTable;

public class TreasureChestGameTests {

    @GameTest
    public void spawnsAllTreasureChestVariants(GameTestHelper helper) {
        TreasureChestVariant[] variants = TreasureChestVariant.values();
        for (int index = 0; index < variants.length; index++) {
            BlockPos localPos = new BlockPos(1 + index * 2, 1, 1);
            helper.setBlock(localPos.below(), Blocks.STONE);
            BlockPos pos = helper.absolutePos(localPos);

            helper.assertTrue(
                TreasureChestSpawnManager.placeChestAt(
                    helper.getLevel(),
                    TreasureChestSavedData.get(helper.getLevel().getServer()),
                    pos,
                    variants[index],
                    Direction.NORTH,
                    helper.getLevel().getGameTime()
                ),
                "Treasure chest placement failed for variant " + variants[index].getSerializedName()
            );
            helper.assertBlockPresent(ModBlocks.TREASURE_CHEST, localPos);
            helper.assertTrue(
                helper.getLevel().getBlockState(pos).getValue(TreasureChestBlock.VARIANT) == variants[index],
                "Wrong variant placed at " + pos
            );
            helper.assertTrue(
                helper.getLevel().getBlockEntity(pos) instanceof TreasureChestBlockEntity chest && chest.isNaturalSpawn(),
                "Natural-spawn metadata missing at " + pos
            );
        }
        helper.succeed();
    }

    @GameTest
    public void resolvesBiomeSpecificLootTable(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        Holder<Biome> biomeHolder = helper.getLevel().getBiome(pos);
        ResourceKey<Biome> biome = biomeHolder.unwrapKey().orElseThrow();
        ResourceKey<LootTable> exactLootTable = ResourceKey.create(
            Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath("rpg-perfection", "gametest/exact_biome_treasure")
        );
        ResourceKey<LootTable> taggedLootTable = ResourceKey.create(
            Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath("rpg-perfection", "gametest/tagged_biome_treasure")
        );
        TagKey<Biome> biomeTag = biomeHolder.tags().findFirst().orElseThrow();

        TreasureChestBiomeLoot.registerBiomeTagTable(biomeTag, TreasureChestVariant.FANCY, taggedLootTable);
        TreasureChestBiomeLoot.registerBiomeTable(biome, TreasureChestVariant.WOODEN, exactLootTable);
        helper.assertTrue(
            TreasureChestBiomeLoot.resolve(biomeHolder, TreasureChestVariant.WOODEN)
                .filter(exactLootTable::equals)
                .isPresent(),
            "Exact-biome loot table was not selected"
        );
        helper.assertTrue(
            TreasureChestBiomeLoot.resolve(biomeHolder, TreasureChestVariant.FANCY)
                .filter(taggedLootTable::equals)
                .isPresent(),
            "Biome-tag loot table was not selected"
        );
        helper.succeed();
    }
}
