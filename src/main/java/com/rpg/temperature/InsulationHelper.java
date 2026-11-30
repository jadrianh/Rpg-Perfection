package com.rpg.temperature;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import com.rpg.registry.ModItems;
import net.minecraft.world.item.Items;

public final class InsulationHelper {

    private InsulationHelper() {
    }

    /** Puntos de aislamiento al frío (0..100). */
    public static float getColdInsulation(Player player) {
        float total = 0f;
        int pieces = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            pieces++;
            if (stack.is(Items.LEATHER_HELMET) || stack.is(Items.LEATHER_CHESTPLATE)
                    || stack.is(Items.LEATHER_LEGGINGS) || stack.is(Items.LEATHER_BOOTS)) {
                total += 3f;
            }
            if (stack.is(ModItems.GOAT_FUR_HELMET) || stack.is(ModItems.GOAT_FUR_CHESTPLATE)
                    || stack.is(ModItems.GOAT_FUR_LEGGINGS) || stack.is(ModItems.GOAT_FUR_BOOTS)) {
                total += 8f;
            }
        }
        // Bonus por set completo (4 piezas)
        if (pieces == 4) total += 4f;
        return total;
    }

    /** Puntos de aislamiento al calor (0..100). */
    public static float getHeatInsulation(Player player) {
        float total = 0f;
        int pieces = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            pieces++;
            if (stack.is(Items.NETHERITE_HELMET) || stack.is(Items.NETHERITE_CHESTPLATE)
                    || stack.is(Items.NETHERITE_LEGGINGS) || stack.is(Items.NETHERITE_BOOTS)) {
                total += 5f;
            }
            if (stack.is(ModItems.HOGLIN_HELMET) || stack.is(ModItems.HOGLIN_CHESTPLATE)
                    || stack.is(ModItems.HOGLIN_LEGGINGS) || stack.is(ModItems.HOGLIN_BOOTS)) {
                total += 4f;
            }
        }
        if (pieces == 4) total += 4f;
        return total;
    }

    /** Factor de dampening adaptativo (0..0.8) para frío. */
    public static float getColdDampening(Player player) {
        float ins = getColdInsulation(player);
        return Math.min(ins / (ins + 10f), 0.8f);
    }

    /** Factor de dampening adaptativo (0..0.8) para calor. */
    public static float getHeatDampening(Player player) {
        float ins = getHeatInsulation(player);
        return Math.min(ins / (ins + 10f), 0.8f);
    }
}