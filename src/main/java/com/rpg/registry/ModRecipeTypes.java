package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.cooking.recipe.GrillRecipe;
import com.rpg.cooking.recipe.GrillRecipeSerializer;
import com.rpg.security.recipe.KeyCloningRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class ModRecipeTypes {
    public static final RecipeType<GrillRecipe> GRILL_TYPE = Registry.register(
        BuiltInRegistries.RECIPE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grill"),
        new RecipeType<>() {
            @Override
            public String toString() {
                return RpgPerfection.MOD_ID + ":grill";
            }
        }
    );

    public static final RecipeSerializer<GrillRecipe> GRILL_SERIALIZER = Registry.register(
        BuiltInRegistries.RECIPE_SERIALIZER,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grill"),
        GrillRecipeSerializer.INSTANCE
    );

    public static final RecipeSerializer<KeyCloningRecipe> KEY_CLONING_SERIALIZER = Registry.register(
        BuiltInRegistries.RECIPE_SERIALIZER,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "key_cloning"),
        new RecipeSerializer<>(KeyCloningRecipe.MAP_CODEC, KeyCloningRecipe.STREAM_CODEC)
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModRecipeTypes inicializado para {}", RpgPerfection.MOD_ID);
    }
}
