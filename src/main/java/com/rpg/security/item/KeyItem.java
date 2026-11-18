package com.rpg.security.item;

import com.rpg.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;

import java.util.Random;
import java.util.function.Consumer;

public class KeyItem extends Item {
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final Random RANDOM = new Random();

    public KeyItem(Properties properties) {
        super(properties);
    }

    public static boolean isAssigned(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        String customCode = stack.get(ModDataComponents.KEY_CODE);
        if (customCode != null && !customCode.isBlank()) {
            return true;
        }
        return stack.has(DataComponents.CUSTOM_NAME);
    }

    public static String getPassword(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        String customCode = stack.get(ModDataComponents.KEY_CODE);
        if (customCode != null && !customCode.isBlank()) {
            return customCode.trim();
        }
        if (stack.has(DataComponents.CUSTOM_NAME)) {
            return stack.getHoverName().getString().trim();
        }
        return "";
    }

    public static void setPassword(ItemStack stack, String code) {
        if (stack != null && !stack.isEmpty()) {
            stack.set(ModDataComponents.KEY_CODE, code);
        }
    }

    public static String generateUniqueCode() {
        StringBuilder sb = new StringBuilder("SAFE-");
        for (int i = 0; i < 4; i++) {
            sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        if (stack.has(ModDataComponents.KEY_CODE)) {
            tooltip.accept(Component.translatable("item.rpg-perfection.key.code", stack.get(ModDataComponents.KEY_CODE)).withStyle(ChatFormatting.DARK_GRAY));
        } else if (stack.has(DataComponents.CUSTOM_NAME)) {
            tooltip.accept(Component.translatable("item.rpg-perfection.key.bound_name", stack.getHoverName().getString()).withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.accept(Component.translatable("item.rpg-perfection.key.unassigned").withStyle(ChatFormatting.GRAY));
        }
    }
}
