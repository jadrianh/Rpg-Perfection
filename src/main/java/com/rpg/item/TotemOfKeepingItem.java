package com.rpg.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class TotemOfKeepingItem extends Item {

    public TotemOfKeepingItem(Properties properties) {
        super(properties);
    }

    /**
     * Busca y consume un Totem of Keeping en cualquier ranura del inventario del jugador.
     * @param player Jugador que está sufriendo daño letal.
     * @return true si se encontró y consumió el tótem, false en caso contrario.
     */
    public static boolean tryConsume(ServerPlayer player) {
        if (player == null) return false;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.is(RpgItems.TOTEM_OF_KEEPING)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }
}
