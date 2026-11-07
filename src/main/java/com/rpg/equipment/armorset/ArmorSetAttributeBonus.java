package com.rpg.equipment.armorset;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public record ArmorSetAttributeBonus(
    Holder<Attribute> attribute,
    Identifier modifierId,
    double amount,
    AttributeModifier.Operation operation,
    String translationKey
) {
    public Component getTooltipLine() {
        return Component.translatable(this.translationKey);
    }
}
