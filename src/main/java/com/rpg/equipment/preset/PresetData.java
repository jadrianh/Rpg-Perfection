package com.rpg.equipment.preset;

import com.rpg.inventory.artifact.ArtifactInventory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class PresetData {

    private ItemStack head = ItemStack.EMPTY;
    private ItemStack chest = ItemStack.EMPTY;
    private ItemStack legs = ItemStack.EMPTY;
    private ItemStack feet = ItemStack.EMPTY;
    private final ArtifactInventory artifacts;

    public PresetData(Player player) {
        // Almacén aislado para el preset (sin jugador asociado para evitar aplicar atributos o efectos en reposo)
        this.artifacts = new ArtifactInventory(null);
    }

    public ItemStack getArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> this.head;
            case CHEST -> this.chest;
            case LEGS -> this.legs;
            case FEET -> this.feet;
            default -> ItemStack.EMPTY;
        };
    }

    public void setArmor(EquipmentSlot slot, ItemStack stack) {
        ItemStack copy = stack == null ? ItemStack.EMPTY : stack.copy();
        switch (slot) {
            case HEAD -> this.head = copy;
            case CHEST -> this.chest = copy;
            case LEGS -> this.legs = copy;
            case FEET -> this.feet = copy;
            default -> {}
        }
    }

    public ArtifactInventory getArtifacts() {
        return this.artifacts;
    }

    public void save(ValueOutput output) {
        if (!this.head.isEmpty()) {
            output.store("Head", ItemStack.CODEC, this.head);
        }
        if (!this.chest.isEmpty()) {
            output.store("Chest", ItemStack.CODEC, this.chest);
        }
        if (!this.legs.isEmpty()) {
            output.store("Legs", ItemStack.CODEC, this.legs);
        }
        if (!this.feet.isEmpty()) {
            output.store("Feet", ItemStack.CODEC, this.feet);
        }
        this.artifacts.saveToOutput(output);
    }

    public void load(ValueInput input) {
        this.head = input.read("Head", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.chest = input.read("Chest", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.legs = input.read("Legs", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.feet = input.read("Feet", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.artifacts.loadFromInput(input);
    }

    public void copyFrom(PresetData other) {
        if (other == null) return;
        this.head = other.head.copy();
        this.chest = other.chest.copy();
        this.legs = other.legs.copy();
        this.feet = other.feet.copy();
        this.artifacts.copyFrom(other.artifacts);
    }

    public void clear() {
        this.head = ItemStack.EMPTY;
        this.chest = ItemStack.EMPTY;
        this.legs = ItemStack.EMPTY;
        this.feet = ItemStack.EMPTY;
        this.artifacts.clearContent();
    }
}
