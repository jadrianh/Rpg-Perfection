package com.rpg.mixin;

import com.rpg.handler.GoldAffinityHandler;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @Redirect(
        method = "selectEnchantment",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
        )
    )
    private static Object rpg$boostGoldEnchantability(ItemStack stack, DataComponentType<?> type) {
        Object result = stack.get(type);
        if (type == DataComponents.ENCHANTABLE && result instanceof Enchantable enchantable && GoldAffinityHandler.isGoldEquipment(stack)) {
            return new Enchantable(enchantable.value() + GoldAffinityHandler.getBonusEnchantability(stack));
        }
        return result;
    }
}
