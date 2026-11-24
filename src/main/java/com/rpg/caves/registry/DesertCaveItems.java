package com.rpg.caves.registry;

import com.rpg.RpgPerfection;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.TypedEntityData;

public class DesertCaveItems {

    public static final ResourceKey<Item> DESERT_CREEPER_SPAWN_EGG_KEY = itemKey("desert_creeper_spawn_egg");
    public static final Item DESERT_CREEPER_SPAWN_EGG = registerSpawnEgg(
        DESERT_CREEPER_SPAWN_EGG_KEY,
        DesertCaveEntities.DESERT_CREEPER
    );

    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, name));
    }

    private static Item registerSpawnEgg(ResourceKey<Item> key, EntityType<?> entityType) {
        return Registry.register(
            BuiltInRegistries.ITEM,
            key,
            new SpawnEggItem(
                new Item.Properties()
                    .setId(key)
                    .component(DataComponents.ENTITY_DATA, TypedEntityData.of(entityType, new CompoundTag()))
            )
        );
    }

    public static void init() {
        RpgPerfection.LOGGER.info("DesertCaveItems inicializado: items de fauna de Desert Cave registrados.");
    }
}
