package com.rpg.item.weapon;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;

/**
 * Maza medieval con púas / mangual (Mace).
 * Arma contundente a una mano. Inflige trauma por impacto y conmoción leve contra objetivos con armadura.
 * Presentación 100% vanilla (sin tooltips invasivos, estadísticas nativas en mano principal).
 */
public class MaceItem extends Item {

    private final ToolMaterial material;

    public MaceItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        super(material.applySwordProperties(properties, attackDamage, attackSpeed));
        this.material = material;
    }

    public ToolMaterial getMaterial() {
        return this.material;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);

        // Trauma por impacto contra objetivos protegidos por armadura
        if (target.getArmorValue() > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0));
        }

        // Efecto visual de golpe contundente
        if (attacker.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.CRIT,
                target.getX(),
                target.getY() + 0.8,
                target.getZ(),
                6,
                0.2,
                0.2,
                0.2,
                0.05
            );
        }
    }
}
