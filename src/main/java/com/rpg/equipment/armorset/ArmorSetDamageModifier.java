package com.rpg.equipment.armorset;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;

@FunctionalInterface
public interface ArmorSetDamageModifier {
    float modifyIncomingDamage(Player player, DamageSource source, float amount);
}
