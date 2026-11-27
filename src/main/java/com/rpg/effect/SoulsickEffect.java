package com.rpg.effect;

import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class SoulsickEffect extends MobEffect {
    private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath("rpg-perfection", "effect.soulsick");

    public SoulsickEffect() {
        super(MobEffectCategory.HARMFUL, 0x3ab8b8);
        this.addAttributeModifier(
            Attributes.MAX_HEALTH,
            MODIFIER_ID,
            -4.0,
            AttributeModifier.Operation.ADD_VALUE
        );
    }
}
