package com.rpg.gravestone;

import com.rpg.config.RpgConfig;
import com.rpg.equipment.preset.PresetData;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class PresetSnapshot {

    public static final int SLOT_HEAD = 0;
    public static final int SLOT_CHEST = 1;
    public static final int SLOT_LEGS = 2;
    public static final int SLOT_FEET = 3;

    private final NonNullList<ItemStack> armorItems;
    private final NonNullList<ItemStack> artifactItems;

    public PresetSnapshot() {
        this.armorItems = NonNullList.withSize(4, ItemStack.EMPTY);
        this.artifactItems = NonNullList.withSize(com.rpg.inventory.artifact.ArtifactInventory.ARTIFACT_SLOTS, ItemStack.EMPTY);
    }

    public NonNullList<ItemStack> getArmorItems() {
        return this.armorItems;
    }

    public NonNullList<ItemStack> getArtifactItems() {
        return this.artifactItems;
    }

    public ItemStack getArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> this.armorItems.get(SLOT_HEAD);
            case CHEST -> this.armorItems.get(SLOT_CHEST);
            case LEGS -> this.armorItems.get(SLOT_LEGS);
            case FEET -> this.armorItems.get(SLOT_FEET);
            default -> ItemStack.EMPTY;
        };
    }

    public void setArmor(EquipmentSlot slot, ItemStack stack) {
        ItemStack copy = (stack == null) ? ItemStack.EMPTY : stack.copy();
        switch (slot) {
            case HEAD -> this.armorItems.set(SLOT_HEAD, copy);
            case CHEST -> this.armorItems.set(SLOT_CHEST, copy);
            case LEGS -> this.armorItems.set(SLOT_LEGS, copy);
            case FEET -> this.armorItems.set(SLOT_FEET, copy);
            default -> {}
        }
    }

    public void copyFrom(PresetData preset) {
        this.clear();
        if (preset == null) return;
        this.setArmor(EquipmentSlot.HEAD, preset.getArmor(EquipmentSlot.HEAD));
        this.setArmor(EquipmentSlot.CHEST, preset.getArmor(EquipmentSlot.CHEST));
        this.setArmor(EquipmentSlot.LEGS, preset.getArmor(EquipmentSlot.LEGS));
        this.setArmor(EquipmentSlot.FEET, preset.getArmor(EquipmentSlot.FEET));

        var artifacts = preset.getArtifacts();
        for (int i = 0; i < Math.min(this.artifactItems.size(), artifacts.getContainerSize()); i++) {
            this.artifactItems.set(i, artifacts.getItem(i).copy());
        }
    }

    public void applyTo(PresetData preset) {
        if (preset == null) return;
        preset.setArmor(EquipmentSlot.HEAD, this.getArmor(EquipmentSlot.HEAD));
        preset.setArmor(EquipmentSlot.CHEST, this.getArmor(EquipmentSlot.CHEST));
        preset.setArmor(EquipmentSlot.LEGS, this.getArmor(EquipmentSlot.LEGS));
        preset.setArmor(EquipmentSlot.FEET, this.getArmor(EquipmentSlot.FEET));

        var artifacts = preset.getArtifacts();
        artifacts.clearContent();
        for (int i = 0; i < Math.min(this.artifactItems.size(), artifacts.getContainerSize()); i++) {
            artifacts.setItem(i, this.artifactItems.get(i).copy());
        }
    }

    public void save(ValueOutput output) {
        ValueOutput.TypedOutputList<ItemStackWithSlot> armorList = output.list("Armor", ItemStackWithSlot.CODEC);
        for (int i = 0; i < this.armorItems.size(); i++) {
            ItemStack stack = this.armorItems.get(i);
            if (!stack.isEmpty()) {
                armorList.add(new ItemStackWithSlot(i, stack));
            }
        }

        ValueOutput.TypedOutputList<ItemStackWithSlot> artifactList = output.list("Artifacts", ItemStackWithSlot.CODEC);
        for (int i = 0; i < this.artifactItems.size(); i++) {
            ItemStack stack = this.artifactItems.get(i);
            if (!stack.isEmpty()) {
                artifactList.add(new ItemStackWithSlot(i, stack));
            }
        }
    }

    public void load(ValueInput input) {
        this.clear();
        for (ItemStackWithSlot entry : input.listOrEmpty("Armor", ItemStackWithSlot.CODEC)) {
            if (entry.isValidInContainer(this.armorItems.size())) {
                this.armorItems.set(entry.slot(), entry.stack());
            }
        }

        for (ItemStackWithSlot entry : input.listOrEmpty("Artifacts", ItemStackWithSlot.CODEC)) {
            if (entry.isValidInContainer(this.artifactItems.size())) {
                this.artifactItems.set(entry.slot(), entry.stack());
            }
        }
    }

    public void clear() {
        for (int i = 0; i < this.armorItems.size(); i++) {
            this.armorItems.set(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < this.artifactItems.size(); i++) {
            this.artifactItems.set(i, ItemStack.EMPTY);
        }
    }

    public boolean isEmpty() {
        for (ItemStack stack : this.armorItems) {
            if (!stack.isEmpty()) return false;
        }
        for (ItemStack stack : this.artifactItems) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }
}
