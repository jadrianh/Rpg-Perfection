package com.rpg.inventory.artifact;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.rpg.api.artifact.ArtifactItem;
import com.rpg.config.RpgConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ArtifactInventory extends SimpleContainer {

    public static final int ARTIFACT_SLOTS = 3;
    public static final int BACK_SLOT = 3;
    public static final int TOTAL_SLOTS = 4;

    private final Player player;
    private final int[] cooldownTicks;
    private final int[] maxCooldownTicks;

    public ArtifactInventory(Player player) {
        super(TOTAL_SLOTS);
        this.player = player;
        this.cooldownTicks = new int[this.getContainerSize()];
        this.maxCooldownTicks = new int[this.getContainerSize()];
    }

    public ItemStack getBackpack() {
        return this.getItem(BACK_SLOT);
    }

    public boolean hasBackpack() {
        ItemStack stack = getBackpack();
        return !stack.isEmpty() && stack.getItem() instanceof com.rpg.item.BackpackItem;
    }

    public boolean hasSatchel() {
        ItemStack stack = getItem(BACK_SLOT);
        return !stack.isEmpty() && stack.getItem() instanceof com.rpg.item.SatchelItem;
    }

    public ItemStack getSatchel() {
        ItemStack stack = getItem(BACK_SLOT);
        return (!stack.isEmpty() && stack.getItem() instanceof com.rpg.item.SatchelItem) ? stack : ItemStack.EMPTY;
    }

    public boolean isCoolingDown(int slot) {
        return slot >= 0 && slot < this.cooldownTicks.length && this.cooldownTicks[slot] > 0;
    }

    public int getCooldown(int slot) {
        return (slot >= 0 && slot < this.cooldownTicks.length) ? this.cooldownTicks[slot] : 0;
    }

    public int getMaxCooldown(int slot) {
        return (slot >= 0 && slot < this.maxCooldownTicks.length) ? this.maxCooldownTicks[slot] : 0;
    }

    public void setCooldown(int slot, int durationTicks) {
        if (slot >= 0 && slot < this.cooldownTicks.length) {
            this.cooldownTicks[slot] = durationTicks;
            this.maxCooldownTicks[slot] = durationTicks;
        }
    }

    public void tickCooldowns() {
        for (int i = 0; i < this.cooldownTicks.length; i++) {
            if (this.cooldownTicks[i] > 0) {
                this.cooldownTicks[i]--;
            }
        }
    }

    public Player getPlayer() {
        return this.player;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        ArtifactItem artifact = ArtifactItem.of(stack);
        if (artifact != null) {
            return artifact.canEquip(stack, this.player, slot);
        }
        return false;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        ItemStack previous = this.getItem(slot);
        if (ItemStack.matches(previous, stack)) {
            super.setItem(slot, stack);
            return;
        }

        // Sincronización del Morral (Satchel) tanto en cliente como en servidor
        if (slot == BACK_SLOT && this.player instanceof com.rpg.inventory.satchel.IHaveSatchelData satchelHolder) {
            com.rpg.inventory.satchel.SatchelData data = satchelHolder.rpg$getSatchelData();
            if (data != null) {
                if (!previous.isEmpty() && previous.getItem() instanceof com.rpg.item.SatchelItem) {
                    data.getSatchelInventory().saveToSatchelStack(previous);
                }
                if (!stack.isEmpty() && stack.getItem() instanceof com.rpg.item.SatchelItem) {
                    data.getSatchelInventory().syncFromSatchelStack(stack);
                } else {
                    data.getSatchelInventory().clearContent();
                    data.setActive(false, false);
                }
            }
        }

        ArtifactItem oldArtifact = ArtifactItem.of(previous);
        if (!previous.isEmpty() && oldArtifact != null && this.player != null && !this.player.level().isClientSide()) {
            oldArtifact.onUnequip(previous, this.player, slot);
            Multimap<Holder<Attribute>, AttributeModifier> modifiers = ArrayListMultimap.create();
            oldArtifact.addAttributeModifiers(previous, modifiers::put);
            if (!modifiers.isEmpty()) {
                this.player.getAttributes().removeAttributeModifiers(modifiers);
            }
        }

        super.setItem(slot, stack);

        ArtifactItem newArtifact = ArtifactItem.of(stack);
        if (!stack.isEmpty() && newArtifact != null && this.player != null && !this.player.level().isClientSide()) {
            newArtifact.onEquip(stack, this.player, slot);
            Multimap<Holder<Attribute>, AttributeModifier> modifiers = ArrayListMultimap.create();
            newArtifact.addAttributeModifiers(stack, modifiers::put);
            if (!modifiers.isEmpty()) {
                this.player.getAttributes().addTransientAttributeModifiers(modifiers);
            }
        }
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack previous = this.getItem(slot).copy();
        ItemStack result = super.removeItem(slot, amount);
        if (slot == BACK_SLOT && this.player instanceof com.rpg.inventory.satchel.IHaveSatchelData satchelHolder) {
            com.rpg.inventory.satchel.SatchelData data = satchelHolder.rpg$getSatchelData();
            if (data != null) {
                if (!result.isEmpty() && result.getItem() instanceof com.rpg.item.SatchelItem) {
                    data.getSatchelInventory().saveToSatchelStack(result);
                }
                if (this.getItem(BACK_SLOT).isEmpty()) {
                    data.getSatchelInventory().clearContent();
                    data.setActive(false, false);
                }
            }
        }
        ArtifactItem oldArtifact = ArtifactItem.of(previous);
        if (!result.isEmpty() && this.getItem(slot).isEmpty() && oldArtifact != null && this.player != null && !this.player.level().isClientSide()) {
            oldArtifact.onUnequip(previous, this.player, slot);
            Multimap<Holder<Attribute>, AttributeModifier> modifiers = ArrayListMultimap.create();
            oldArtifact.addAttributeModifiers(previous, modifiers::put);
            if (!modifiers.isEmpty()) {
                this.player.getAttributes().removeAttributeModifiers(modifiers);
            }
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack previous = this.getItem(slot).copy();
        ItemStack result = super.removeItemNoUpdate(slot);
        if (slot == BACK_SLOT && this.player instanceof com.rpg.inventory.satchel.IHaveSatchelData satchelHolder) {
            com.rpg.inventory.satchel.SatchelData data = satchelHolder.rpg$getSatchelData();
            if (data != null) {
                if (!result.isEmpty() && result.getItem() instanceof com.rpg.item.SatchelItem) {
                    data.getSatchelInventory().saveToSatchelStack(result);
                }
                data.getSatchelInventory().clearContent();
                data.setActive(false, false);
            }
        }
        ArtifactItem oldArtifact = ArtifactItem.of(previous);
        if (!result.isEmpty() && oldArtifact != null && this.player != null && !this.player.level().isClientSide()) {
            oldArtifact.onUnequip(previous, this.player, slot);
            Multimap<Holder<Attribute>, AttributeModifier> modifiers = ArrayListMultimap.create();
            oldArtifact.addAttributeModifiers(previous, modifiers::put);
            if (!modifiers.isEmpty()) {
                this.player.getAttributes().removeAttributeModifiers(modifiers);
            }
        }
        return result;
    }

    @Override
    public void clearContent() {
        if (this.player instanceof com.rpg.inventory.satchel.IHaveSatchelData satchelHolder) {
            com.rpg.inventory.satchel.SatchelData data = satchelHolder.rpg$getSatchelData();
            if (data != null) {
                data.getSatchelInventory().clearContent();
                data.setActive(false, false);
            }
        }
        super.clearContent();
    }

    public void loadFromInput(ValueInput input) {
        this.clearContent();
        ValueInput.TypedInputList<ItemStackWithSlot> list = input.listOrEmpty("ArtifactInventory", ItemStackWithSlot.CODEC);
        for (ItemStackWithSlot entry : list) {
            if (entry.isValidInContainer(this.getContainerSize())) {
                this.setItem(entry.slot(), entry.stack());
            }
        }
    }

    public void saveToOutput(ValueOutput output) {
        ValueOutput.TypedOutputList<ItemStackWithSlot> list = output.list("ArtifactInventory", ItemStackWithSlot.CODEC);
        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack stack = this.getItem(i);
            if (!stack.isEmpty()) {
                list.add(new ItemStackWithSlot(i, stack));
            }
        }
    }

    public void copyFrom(ArtifactInventory other) {
        if (other == null) return;
        int max = Math.min(this.getContainerSize(), other.getContainerSize());
        for (int i = 0; i < max; i++) {
            this.setItem(i, other.getItem(i).copy());
        }
    }

    public void removeAllModifiers() {
        if (this.player == null || this.player.level().isClientSide()) return;
        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack stack = this.getItem(i);
            ArtifactItem artifact = ArtifactItem.of(stack);
            if (!stack.isEmpty() && artifact != null) {
                artifact.onUnequip(stack, this.player, i);
                Multimap<Holder<Attribute>, AttributeModifier> modifiers = ArrayListMultimap.create();
                artifact.addAttributeModifiers(stack, modifiers::put);
                if (!modifiers.isEmpty()) {
                    this.player.getAttributes().removeAttributeModifiers(modifiers);
                }
            }
        }
    }

    public void reapplyModifiers() {
        if (this.player == null || this.player.level().isClientSide()) return;
        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack stack = this.getItem(i);
            ArtifactItem artifact = ArtifactItem.of(stack);
            if (!stack.isEmpty() && artifact != null) {
                Multimap<Holder<Attribute>, AttributeModifier> modifiers = ArrayListMultimap.create();
                artifact.addAttributeModifiers(stack, modifiers::put);
                if (!modifiers.isEmpty()) {
                    this.player.getAttributes().addTransientAttributeModifiers(modifiers);
                }
            }
        }
    }
}
