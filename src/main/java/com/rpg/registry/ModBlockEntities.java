package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.cooking.block.entity.GrillBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

public class ModBlockEntities {
    public static final ResourceKey<BlockEntityType<?>> GRILL_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grill")
    );

    public static final BlockEntityType<GrillBlockEntity> GRILL_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        GRILL_BE_KEY,
        new BlockEntityType<>(GrillBlockEntity::new, Set.of(ModBlocks.GRILL))
    );

    public static final ResourceKey<BlockEntityType<?>> DUNGEON_GATEWAY_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dungeon_gateway")
    );

    public static final BlockEntityType<com.rpg.dungeon.block.entity.DungeonGatewayBlockEntity> DUNGEON_GATEWAY_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        DUNGEON_GATEWAY_BE_KEY,
        new BlockEntityType<>(com.rpg.dungeon.block.entity.DungeonGatewayBlockEntity::new, Set.of(ModBlocks.DUNGEON_GATEWAY))
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModBlockEntities inicializado.");
    }
}
