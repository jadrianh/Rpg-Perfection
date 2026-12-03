package com.rpg.api.artifact;

import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.item.BackpackItem;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.BiConsumer;

public interface ArtifactItem {

    static ArtifactItem of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        if (stack.getItem() instanceof ArtifactItem direct) {
            return direct;
        }
        if (stack.getOrDefault(com.rpg.registry.ModDataComponents.IS_ARTIFACT, false)) {
            return com.rpg.equipment.artifact.VanillaArtifactRegistry.get(stack.getItem());
        }
        return null;
    }

    default Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.empty();
    }

    default void onEquip(ItemStack stack, Player player, int slotIndex) {}

    default void onUnequip(ItemStack stack, Player player, int slotIndex) {}

    default void artifactTick(ItemStack stack, Player player, int slotIndex) {}

    default void onKeyTriggered(ItemStack stack, ServerPlayer player, int slotIndex) {}

    default boolean hasActiveAbility(ItemStack stack) {
        return false;
    }

    default int getBaseCooldownTicks(ItemStack stack) {
        return 0;
    }

    default boolean canBeUpgradedInForge() {
        return true;
    }

    default void onKeyReleased(ItemStack stack, ServerPlayer player, int slotIndex) {}

    default void addAttributeModifiers(ItemStack stack, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {}

    default boolean canEquip(ItemStack stack, Player player, int targetSlotIndex) {
        if (stack.isEmpty()) {
            return false;
        }

        // 1. Ranura de Espalda dedicada (índice 4): Exclusiva para mochilas
        if (targetSlotIndex == ArtifactInventory.BACK_SLOT) {
            return stack.getItem() instanceof BackpackItem;
        }

        // 2. Las mochilas no pueden equiparse en ranuras de artefactos estándar (0..3)
        if (stack.getItem() instanceof BackpackItem) {
            return false;
        }

        if (!(player instanceof IArtifactHolder holder)) {
            return true;
        }
        ArtifactInventory inventory = holder.rpg$getArtifactInventory();
        if (inventory == null) {
            return true;
        }

        Identifier thisId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        for (int i = 0; i < ArtifactInventory.ARTIFACT_SLOTS; i++) {
            if (i == targetSlotIndex) {
                continue;
            }
            ItemStack inSlot = inventory.getItem(i);
            if (!inSlot.isEmpty()) {
                Identifier slotId = BuiltInRegistries.ITEM.getKey(inSlot.getItem());
                if (thisId.equals(slotId)) {
                    return false;
                }
            }
        }
        return true;
    }
}
