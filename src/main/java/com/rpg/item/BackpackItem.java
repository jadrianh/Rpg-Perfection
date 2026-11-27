package com.rpg.item;

import com.rpg.RpgPerfection;
import com.rpg.api.artifact.ArtifactItem;
import com.rpg.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class BackpackItem extends Item implements ArtifactItem {

    public static final int MIN_SLOTS = 9;
    public static final int MAX_SLOTS = 27;
    public static final int COLUMNS = 9;
    public static final Identifier DEFAULT_COSMETIC = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "classic");

    public BackpackItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public boolean canEquip(ItemStack stack, Player player, int targetSlotIndex) {
        // La mochila solo puede equiparse en la ranura de espalda dedicada (índice 4)
        return targetSlotIndex == com.rpg.inventory.artifact.ArtifactInventory.BACK_SLOT;
    }

    @Override
    public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                int sourceSlot = (hand == net.minecraft.world.InteractionHand.MAIN_HAND) ? player.getInventory().getSelectedSlot() : 40;
                serverPlayer.openMenu(new net.minecraft.world.SimpleMenuProvider(
                    (containerId, playerInventory, p) -> new com.rpg.inventory.backpack.BackpackMenu(containerId, playerInventory, stack, sourceSlot),
                    stack.getHoverName()
                ));
                serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.85F, 1.1F);
            }
        }
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    public static int getUnlockedSlots(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BackpackItem)) {
            return MIN_SLOTS;
        }
        return stack.getOrDefault(ModDataComponents.BACKPACK_SLOTS, MIN_SLOTS);
    }

    public static void setUnlockedSlots(ItemStack stack, int slots) {
        stack.set(ModDataComponents.BACKPACK_SLOTS, Math.clamp(slots, MIN_SLOTS, MAX_SLOTS));
    }

    public static Identifier getCosmetic(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BackpackItem)) {
            return DEFAULT_COSMETIC;
        }
        return stack.getOrDefault(ModDataComponents.BACKPACK_COSMETIC, DEFAULT_COSMETIC);
    }

    public static void setCosmetic(ItemStack stack, Identifier cosmetic) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BackpackItem)) {
            return;
        }
        stack.set(ModDataComponents.BACKPACK_COSMETIC, cosmetic != null ? cosmetic : DEFAULT_COSMETIC);
    }

    public static int getNextSlotTier(int currentSlots) {
        if (currentSlots < 18) {
            return 18;
        } else if (currentSlots < 27) {
            return 27;
        }
        return 27;
    }

    public static int getUpgradeCost(int currentSlots) {
        if (currentSlots < 18) {
            return 50;
        } else if (currentSlots < 27) {
            return 125;
        }
        return -1;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        int slots = getUnlockedSlots(stack);
        tooltip.accept(Component.translatable("item.rpg-perfection.backpack.capacity", slots, MAX_SLOTS).withStyle(ChatFormatting.GRAY));
        Identifier cosmetic = getCosmetic(stack);
        tooltip.accept(Component.translatable("item.rpg-perfection.backpack.cosmetic", com.rpg.cosmetics.backpack.BackpackCosmetics.getDisplayName(cosmetic)).withStyle(ChatFormatting.DARK_GRAY));
    }
}
