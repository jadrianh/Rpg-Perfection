package com.rpg.handler;

import com.rpg.registry.ModBlocks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Handler desacoplado para gestionar las propiedades mgicas y afinidades del oro:
 * 1. Bono de Experiencia urea (+10% por pieza de armadura, +15% por herramienta/arma).
 * 2. Potencia de Encantamiento Superior (+10 a la encantabilidad base en la mesa de encantamientos).
 * 3. Afinidad en Yunque (30% de descuento en coste de niveles y sin lmite de "Too Expensive").
 * 4. Fsicas de trepado acelerado (+50% velocidad) en la Escalera Rpida de Oro.
 */
public final class GoldAffinityHandler {

    private GoldAffinityHandler() {}

    /**
     * Comprueba si el ItemStack es una pieza de armadura de oro vanilla.
     */
    public static boolean isGoldArmor(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.is(Items.GOLDEN_HELMET)
            || stack.is(Items.GOLDEN_CHESTPLATE)
            || stack.is(Items.GOLDEN_LEGGINGS)
            || stack.is(Items.GOLDEN_BOOTS);
    }

    /**
     * Comprueba si el ItemStack es una herramienta o arma de oro vanilla.
     */
    public static boolean isGoldToolOrWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.is(Items.GOLDEN_SWORD)
            || stack.is(Items.GOLDEN_PICKAXE)
            || stack.is(Items.GOLDEN_AXE)
            || stack.is(Items.GOLDEN_SHOVEL)
            || stack.is(Items.GOLDEN_HOE);
    }

    /**
     * Comprueba si el ItemStack es cualquier equipamiento de oro (armadura, arma o herramienta).
     */
    public static boolean isGoldEquipment(ItemStack stack) {
        return isGoldArmor(stack) || isGoldToolOrWeapon(stack);
    }

    private static final net.minecraft.world.entity.EquipmentSlot[] ARMOR_SLOTS = {
        net.minecraft.world.entity.EquipmentSlot.HEAD,
        net.minecraft.world.entity.EquipmentSlot.CHEST,
        net.minecraft.world.entity.EquipmentSlot.LEGS,
        net.minecraft.world.entity.EquipmentSlot.FEET
    };

    /**
     * Calcula el multiplicador total de experiencia para el jugador:
     * +10% por cada pieza de armadura de oro (hasta +40%).
     * +15% adicional si sostiene una herramienta o arma de oro.
     */
    public static float getGoldXpMultiplier(Player player) {
        if (player == null) return 1.0F;

        float bonus = 0.0F;
        for (net.minecraft.world.entity.EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = player.getItemBySlot(slot);
            if (isGoldArmor(armor)) {
                bonus += 0.10F;
            }
        }

        if (isGoldToolOrWeapon(player.getMainHandItem()) || isGoldToolOrWeapon(player.getOffhandItem())) {
            bonus += 0.15F;
        }

        return 1.0F + bonus;
    }

    /**
     * Aplica el bono de experiencia urea a los puntos de experiencia obtenidos.
     */
    public static int applyGoldXpBonus(Player player, int amount) {
        if (amount <= 0 || player == null) {
            return amount;
        }
        float multiplier = getGoldXpMultiplier(player);
        if (multiplier <= 1.0F) {
            return amount;
        }
        int bonus = Math.round(amount * (multiplier - 1.0F));
        if (bonus == 0 && amount > 0) {
            bonus = 1;
        }
        return amount + bonus;
    }

    /**
     * Retorna los puntos adicionales de encantabilidad (+10) para equipamiento de oro.
     */
    public static int getBonusEnchantability(ItemStack stack) {
        return isGoldEquipment(stack) ? 10 : 0;
    }

    /**
     * Aplica el 30% de reduccin de coste de niveles en el Yunque para equipamiento de oro (mnimo 1 nivel).
     */
    public static int applyAnvilGoldCost(ItemStack input, int originalCost) {
        if (!isGoldEquipment(input) || originalCost <= 0) {
            return originalCost;
        }
        int reduced = Math.round(originalCost * 0.70F);
        return Math.max(1, reduced);
    }

    /**
     * Comprueba si el estado de bloque es la Escalera Rpida de Oro.
     */
    public static boolean isGoldenLadder(BlockState state) {
        return state != null && state.is(ModBlocks.GOLDEN_LADDER);
    }

    /**
     * Gestiona la fsica acelerada (+50% de velocidad vertical) al trepar o descender en la Escalera de Oro.
     */
    public static void handleGoldenLadderMovement(LivingEntity entity) {
        if (entity.onClimbable() && isGoldenLadder(entity.getInBlockState())) {
            Vec3 motion = entity.getDeltaMovement();
            if (motion.y > 0.001D) {
                // Ascenso rpido (+50%)
                entity.setDeltaMovement(motion.x, motion.y * 1.5D, motion.z);
            } else if (motion.y < -0.001D && !entity.isSuppressingSlidingDownLadder()) {
                // Descenso rpido (+50%)
                entity.setDeltaMovement(motion.x, motion.y * 1.5D, motion.z);
            }
        }
    }
}
