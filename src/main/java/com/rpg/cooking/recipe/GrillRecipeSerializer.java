package com.rpg.cooking.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class GrillRecipeSerializer {
    public static final MapCodec<GrillRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(GrillRecipe::ingredients),
        ItemStackTemplate.CODEC.fieldOf("result").forGetter(GrillRecipe::result),
        ItemStackTemplate.CODEC.optionalFieldOf("special_result").forGetter(GrillRecipe::specialResult),
        Codec.INT.optionalFieldOf("cooking_time", 200).forGetter(GrillRecipe::cookingTime)
    ).apply(instance, GrillRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrillRecipe> STREAM_CODEC = StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()),
        GrillRecipe::ingredients,
        ItemStackTemplate.STREAM_CODEC,
        GrillRecipe::result,
        ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC),
        GrillRecipe::specialResult,
        ByteBufCodecs.VAR_INT,
        GrillRecipe::cookingTime,
        GrillRecipe::new
    );

    public static final RecipeSerializer<GrillRecipe> INSTANCE = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private GrillRecipeSerializer() {}
}
