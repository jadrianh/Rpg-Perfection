package com.rpg.item.weapon;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;

/**
 * Gran Martillo de Guerra (Great Hammer).
 * Destaca por su daño contundente colosal a cambio de una velocidad de ataque muy lenta.
 * Capaz de deshabilitar escudos mediante impacto aplastante.
 * Presentación 100% vanilla (sin tooltips invasivos, estadísticas nativas en mano principal).
 */
public class GreatHammerItem extends Item {

    private final ToolMaterial material;

    public GreatHammerItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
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

        // Mecánica de ruptura de bloqueo con escudo
        if (target.isBlocking()) {
            ItemStack useItem = target.getUseItem();
            target.stopUsingItem();
            if (target instanceof Player player) {
                player.getCooldowns().addCooldown(useItem, 100);
            }
        }

        // Efecto visual de golpe aplastante
        if (attacker.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.CRIT,
                target.getX(),
                target.getY() + 0.8,
                target.getZ(),
                12,
                0.25,
                0.25,
                0.25,
                0.1
            );
        }
    }
}
