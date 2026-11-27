package com.rpg.shop.menu;

import com.rpg.registry.ModMenuTypes;
import com.rpg.shop.ShopConfig;
import com.rpg.shop.ShopItemTrade;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ShopMenu extends AbstractContainerMenu {

    public static final int INV_SLOT_START = 0;
    public static final int INV_SLOT_END = 27;
    public static final int HOTBAR_SLOT_START = 27;
    public static final int HOTBAR_SLOT_END = 36;

    private String shopId = "default";
    private String shopTitle = "Tienda";
    private final Map<Integer, ShopItemTrade> trades = new HashMap<>();
    private final Set<Integer> unlockedSlots = new HashSet<>();
    private final Player player;

    public ShopMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, "default", "Tienda", Collections.emptyList(), Collections.emptySet());
    }

    public ShopMenu(int containerId, Inventory playerInventory, ShopConfig config, Set<Integer> unlocked) {
        this(
            containerId,
            playerInventory,
            config != null ? config.getId() : "default",
            config != null ? config.getTitle() : "Tienda",
            config != null ? config.getTradesList() : Collections.emptyList(),
            unlocked
        );
    }

    public ShopMenu(
        int containerId,
        Inventory playerInventory,
        String shopId,
        String shopTitle,
        List<ShopItemTrade> tradesList,
        Set<Integer> unlocked
    ) {
        super(ModMenuTypes.SHOP_MENU, containerId);
        this.player = playerInventory.player;
        this.shopId = shopId;
        this.shopTitle = shopTitle;

        if (tradesList != null) {
            for (ShopItemTrade trade : tradesList) {
                if (trade != null) {
                    this.trades.put(trade.getSlotIndex(), trade);
                }
            }
        }
        if (unlocked != null) {
            this.unlockedSlots.addAll(unlocked);
        }

        // 1. Inventario del Jugador: 3 filas de 9 en (8, 114)
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 114 + row * 18));
            }
        }

        // 2. Hotbar del Jugador: 1 fila de 9 en (8, 172)
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 172));
        }
    }

    public String getShopId() {
        return shopId;
    }

    public String getShopTitle() {
        return shopTitle;
    }

    public Map<Integer, ShopItemTrade> getTrades() {
        return trades;
    }

    public ShopItemTrade getTrade(int slotIndex) {
        return trades.get(slotIndex);
    }

    public Set<Integer> getUnlockedSlots() {
        return unlockedSlots;
    }

    public boolean isSlotLocked(int slotIndex) {
        ShopItemTrade trade = trades.get(slotIndex);
        if (trade == null) return false;
        return trade.isLocked() && !unlockedSlots.contains(slotIndex);
    }

    public void setShopData(String shopId, String title, List<ShopItemTrade> tradesList, Set<Integer> unlocked) {
        this.shopId = shopId;
        this.shopTitle = title;
        this.trades.clear();
        if (tradesList != null) {
            for (ShopItemTrade trade : tradesList) {
                if (trade != null) {
                    this.trades.put(trade.getSlotIndex(), trade);
                }
            }
        }
        this.unlockedSlots.clear();
        if (unlocked != null) {
            this.unlockedSlots.addAll(unlocked);
        }
    }

    public void updateUnlockedSlots(Set<Integer> unlocked) {
        this.unlockedSlots.clear();
        if (unlocked != null) {
            this.unlockedSlots.addAll(unlocked);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            itemStack = slotStack.copy();

            // Mover entre inventario principal y hotbar
            if (index < INV_SLOT_END) {
                if (!this.moveItemStackTo(slotStack, HOTBAR_SLOT_START, HOTBAR_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < HOTBAR_SLOT_END) {
                if (!this.moveItemStackTo(slotStack, INV_SLOT_START, INV_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (slotStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return itemStack;
    }
}
