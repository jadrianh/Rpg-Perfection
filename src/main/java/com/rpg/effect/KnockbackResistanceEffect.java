package com.rpg.effect;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class KnockbackResistanceEffect extends MobEffect {

    private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath("rpg-perfection", "effect.knockback_resistance");

    public KnockbackResistanceEffect() {
        super(MobEffectCategory.BENEFICIAL, 8803127);
        this.addAttributeModifier(
            Attributes.KNOCKBACK_RESISTANCE,
            MODIFIER_ID,
            0.5,
            AttributeModifier.Operation.ADD_VALUE
        );
    }
}
