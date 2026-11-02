package com.rpg.registry;

import com.rpg.item.RpgItems;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

public class ModItemGroups {

    public static final ResourceKey<CreativeModeTab> FOOD_AND_DRINKS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("food_and_drinks")
    );

    public static final ResourceKey<CreativeModeTab> NATURAL_BLOCKS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("natural_blocks")
    );

    public static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("functional_blocks")
    );

    public static final ResourceKey<CreativeModeTab> SPAWN_EGGS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("spawn_eggs")
    );

    public static final ResourceKey<CreativeModeTab> INGREDIENTS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("ingredients")
    );

    public static final ResourceKey<CreativeModeTab> COMBAT = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("combat")
    );

    public static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("tools_and_utilities")
    );

    public static void init() {
        // Alimentos en Comida y Bebida
        CreativeModeTabEvents.modifyOutputEvent(FOOD_AND_DRINKS).register(output -> {
            output.accept(RpgItems.TOMATO);
            output.accept(RpgItems.LETTUCE);
            output.accept(RpgItems.ONION);
            output.accept(RpgItems.CHILI);
            output.accept(RpgItems.EGGPLANT);
            output.accept(RpgItems.CORN);
            output.accept(RpgItems.PINEAPPLE);
            output.accept(RpgItems.ORANGE);
            output.accept(RpgItems.BANANA);

            // Platos preparados y banquetes
            output.accept(ModItems.FRIED_EGG);
            output.accept(ModItems.APPLE_PIE);
            output.accept(ModItems.CHOCOLATE_PIE);
            output.accept(ModItems.SWEET_BERRY_CHEESECAKE);
            output.accept(ModItems.ONION_SOUP);
            output.accept(ModItems.NETHER_SALAD);
            output.accept(ModItems.STEAK_AND_POTATOES);
            output.accept(ModItems.ROASTED_MUTTON_CHOPS);
            output.accept(ModItems.SQUID_INK_PASTA);
            output.accept(ModItems.ROAST_CHICKEN);
            output.accept(ModItems.ROAST_CHICKEN_SPECIAL);
            output.accept(ModItems.GRILLED_SALMON);
            output.accept(ModItems.HONEY_GLAZED_HAM);
            output.accept(ModItems.HONEY_GLAZED_HAM_SPECIAL);
            output.accept(ModItems.GLEAMING_SALAD);
            output.accept(ModItems.GLEAMING_SALAD_SPECIAL);
            output.accept(ModItems.STUFFED_PUMPKIN);
            output.accept(ModItems.STUFFED_PUMPKIN_SPECIAL);
        });

        // Bloques funcionales (Parrilla)
        CreativeModeTabEvents.modifyOutputEvent(FUNCTIONAL_BLOCKS).register(output -> {
            output.accept(ModItems.GRILL);
        });

        // Semillas y plantones ÃšNICAMENTE en Bloques Naturales (comportamiento idÃ©ntico a Vanilla: trigo, saplings, etc.)
        CreativeModeTabEvents.modifyOutputEvent(NATURAL_BLOCKS).register(output -> {
            output.accept(RpgItems.TOMATO_SEEDS);
            output.accept(RpgItems.CHILI_SEEDS);
            output.accept(RpgItems.LETTUCE_SEEDS);
            output.accept(RpgItems.EGGPLANT_SEEDS);
            output.accept(RpgItems.ONION_SEEDS);
            output.accept(RpgItems.PINEAPPLE_SEEDS);
            output.accept(RpgItems.CORN_SEEDS);
            output.accept(RpgItems.ORANGE_SEEDS);
            output.accept(RpgItems.BANANA_SEEDS);
            output.accept(ModItems.CROCODILE_EGG);
        });

        CreativeModeTabEvents.modifyOutputEvent(SPAWN_EGGS).register(output -> {
            output.accept(ModItems.TIGER_SPAWN_EGG);
            output.accept(ModItems.GRIZZLY_BEAR_SPAWN_EGG);
            output.accept(ModItems.CROCODILE_SPAWN_EGG);
        });

        CreativeModeTabEvents.modifyOutputEvent(INGREDIENTS).register(output -> {
            output.accept(ModItems.TIGER_FUR);
            output.accept(ModItems.BEAR_FUR);
            output.accept(ModItems.CROCODILE_SCUTE);
        });

        CreativeModeTabEvents.modifyOutputEvent(COMBAT).register(output -> {
            output.accept(ModItems.CROCODILE_CHESTPLATE);
        });

        CreativeModeTabEvents.modifyOutputEvent(TOOLS_AND_UTILITIES).register(output -> {
            output.accept(ModItems.COPPER_SPYGLASS);
            output.accept(ModItems.BOOTS_OF_SWIFTNESS);
            output.accept(ModItems.SOUL_LANTERN);
            output.accept(ModItems.TOTEM_OF_KEEPING);
        });
    }
}
