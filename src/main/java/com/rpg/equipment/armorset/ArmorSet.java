package com.rpg.equipment.armorset;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;

import java.util.*;

public class ArmorSet {

    private final Identifier id;
    private final String titleKey;
    private final int requiredPieces;
    private final Item rune;
    private final Map<EquipmentSlot, Item> pieces;
    private final List<ArmorSetAttributeBonus> attributeBonuses;
    private final List<ArmorSetDamageModifier> damageModifiers;
    private final List<String> perkTooltipKeys;

    private ArmorSet(Builder builder) {
        this.id = builder.id;
        this.titleKey = builder.titleKey;
        this.requiredPieces = builder.requiredPieces;
        this.rune = builder.rune;
        this.pieces = Collections.unmodifiableMap(new LinkedHashMap<>(builder.pieces));
        this.attributeBonuses = Collections.unmodifiableList(new ArrayList<>(builder.attributeBonuses));
        this.damageModifiers = Collections.unmodifiableList(new ArrayList<>(builder.damageModifiers));
        this.perkTooltipKeys = Collections.unmodifiableList(new ArrayList<>(builder.perkTooltipKeys));
    }

    public static Builder builder(Identifier id) {
        return new Builder(id);
    }

    public Identifier getId() {
        return this.id;
    }

    public String getTitleKey() {
        return this.titleKey;
    }

    public int getRequiredPieces() {
        return this.requiredPieces;
    }

    public Item getRune() {
        return this.rune;
    }

    public Map<EquipmentSlot, Item> getPieces() {
        return this.pieces;
    }

    public boolean isSetPiece(Item item) {
        return this.pieces.containsValue(item);
    }

    public Item getPieceForSlot(EquipmentSlot slot) {
        return this.pieces.get(slot);
    }

    public Set<EquipmentSlot> getRequiredSlots() {
        return this.pieces.keySet();
    }

    public List<ArmorSetAttributeBonus> getAttributeBonuses() {
        return this.attributeBonuses;
    }

    public List<ArmorSetDamageModifier> getDamageModifiers() {
        return this.damageModifiers;
    }

    public List<String> getPerkTooltipKeys() {
        return this.perkTooltipKeys;
    }

    public static class Builder {
        private final Identifier id;
        private String titleKey;
        private int requiredPieces = 2;
        private Item rune;
        private final Map<EquipmentSlot, Item> pieces = new LinkedHashMap<>();
        private final List<ArmorSetAttributeBonus> attributeBonuses = new ArrayList<>();
        private final List<ArmorSetDamageModifier> damageModifiers = new ArrayList<>();
        private final List<String> perkTooltipKeys = new ArrayList<>();

        public Builder(Identifier id) {
            this.id = id;
            this.titleKey = "armorset." + id.getNamespace() + "." + id.getPath() + ".title";
        }

        public Builder titleKey(String titleKey) {
            this.titleKey = titleKey;
            return this;
        }

        public Builder requiredPieces(int requiredPieces) {
            this.requiredPieces = requiredPieces;
            return this;
        }

        public Builder rune(Item rune) {
            this.rune = rune;
            return this;
        }

        public Builder piece(EquipmentSlot slot, Item piece) {
            this.pieces.put(slot, piece);
            return this;
        }

        public Builder attributeBonus(Holder<Attribute> attribute, Identifier modifierId, double amount, AttributeModifier.Operation operation, String translationKey) {
            this.attributeBonuses.add(new ArmorSetAttributeBonus(attribute, modifierId, amount, operation, translationKey));
            return this;
        }

        public Builder damageModifier(ArmorSetDamageModifier damageModifier) {
            this.damageModifiers.add(damageModifier);
            return this;
        }

        public Builder perkTooltipKey(String translationKey) {
            this.perkTooltipKeys.add(translationKey);
            return this;
        }

        public ArmorSet build() {
            if (this.rune == null) {
                throw new IllegalStateException("ArmorSet " + this.id + " must specify a rune item!");
            }
            if (this.pieces.isEmpty()) {
                throw new IllegalStateException("ArmorSet " + this.id + " must define at least one armor piece!");
            }
            return new ArmorSet(this);
        }
    }
}
