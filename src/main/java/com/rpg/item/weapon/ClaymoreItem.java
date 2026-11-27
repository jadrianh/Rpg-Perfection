package com.rpg.item.weapon;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;

/**
 * Mandoble a dos manos (Claymore).
 * Destaca por un amplio rango de barrido (sweep) y un balance de daño elevado con velocidad contenida.
 * Presentación 100% vanilla (sin tooltips invasivos, estadísticas nativas en mano principal).
 */
public class ClaymoreItem extends Item {

    private final ToolMaterial material;

    public ClaymoreItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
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

        // Efecto visual de barrido amplio
        if (attacker.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.SWEEP_ATTACK,
                target.getX(),
                target.getY() + 0.5,
                target.getZ(),
                1,
                0.0,
                0.0,
                0.0,
                0.0
            );
        }
    }
}
