package com.rpg.security.recipe;

import com.mojang.serialization.MapCodec;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModRecipeTypes;
import com.rpg.security.item.KeyItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class KeyCloningRecipe extends CustomRecipe {
    public static final KeyCloningRecipe INSTANCE = new KeyCloningRecipe();
    public static final MapCodec<KeyCloningRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, KeyCloningRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    public KeyCloningRecipe() {
        super();
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int keyWithCodeCount = 0;
        int blankKeySlotCount = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.is(ModItems.KEY)) {
                    if (KeyItem.isAssigned(stack)) {
                        keyWithCodeCount++;
                    } else {
                        blankKeySlotCount++;
                    }
                } else {
                    return false;
                }
            }
        }
        return keyWithCodeCount == 1 && blankKeySlotCount >= 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack sourceKey = ItemStack.EMPTY;
        int blankKeySlotCount = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty() && stack.is(ModItems.KEY)) {
                if (KeyItem.isAssigned(stack)) {
                    sourceKey = stack;
                } else {
                    blankKeySlotCount++;
                }
            }
        }

        if (!sourceKey.isEmpty() && blankKeySlotCount > 0) {
            return sourceKey.copyWithCount(blankKeySlotCount + 1);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<KeyCloningRecipe> getSerializer() {
        return ModRecipeTypes.KEY_CLONING_SERIALIZER;
    }
}
