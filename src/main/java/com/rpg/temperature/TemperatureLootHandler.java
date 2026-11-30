package com.rpg.temperature;

import com.rpg.registry.ModItems;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class TemperatureLootHandler {

    private TemperatureLootHandler() {
    }

    public static void init() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            Identifier id = key.identifier();
            if (id.equals(Identifier.fromNamespaceAndPath("minecraft", "entities/goat"))) {
                tableBuilder.pool(LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.GOAT_FUR)
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2)))
                        .when(LootItemRandomChanceCondition.randomChance(0.75f)))
                    .build());
            } else if (id.equals(Identifier.fromNamespaceAndPath("minecraft", "entities/hoglin"))) {
                tableBuilder.pool(LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.HOGLIN_HIDE)
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3)))
                        .when(LootItemRandomChanceCondition.randomChance(1.0f)))
                    .build());
            }
        });
    }
}