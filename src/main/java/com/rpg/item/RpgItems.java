package com.rpg.item;

import com.rpg.RpgPerfection;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class RpgItems {

    public static final ResourceKey<Item> NPC_AXE_KEY = ResourceKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "npc_axe")
    );

    public static final Item NPC_AXE = registerItem(
        NPC_AXE_KEY,
        new NpcAxeItem(new Item.Properties().setId(NPC_AXE_KEY).stacksTo(1).rarity(Rarity.EPIC))
    );

    private static Item registerItem(ResourceKey<Item> key, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void init() {
        RpgPerfection.LOGGER.info("RpgItems inicializado: npc_axe registrado.");
    }

    public static boolean isNpcAxe(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(NPC_AXE);
    }
}