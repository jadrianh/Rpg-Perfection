package com.rpg.shop;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public class ShopItemTrade {
    public static final StreamCodec<RegistryFriendlyByteBuf, ShopItemTrade> STREAM_CODEC = StreamCodec.of(
        (buf, trade) -> {
            buf.writeVarInt(trade.slotIndex);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, trade.item);
            buf.writeVarInt(trade.buyPrice);
            buf.writeVarInt(trade.sellPrice);
            buf.writeBoolean(trade.locked);
            buf.writeVarInt(trade.unlockEmeralds);
            buf.writeVarInt(trade.unlockXpLevels);
        },
        buf -> {
            int slot = buf.readVarInt();
            ItemStack item = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            int buy = buf.readVarInt();
            int sell = buf.readVarInt();
            boolean locked = buf.readBoolean();
            int unlockEm = buf.readVarInt();
            int unlockXp = buf.readVarInt();
            return new ShopItemTrade(slot, item, buy, sell, locked, unlockEm, unlockXp);
        }
    );

    private int slotIndex;
    private ItemStack item;
    private int buyPrice;
    private int sellPrice;
    private boolean locked;
    private int unlockEmeralds;
    private int unlockXpLevels;

    public ShopItemTrade(int slotIndex, ItemStack item, int buyPrice, int sellPrice, boolean locked, int unlockEmeralds, int unlockXpLevels) {
        this.slotIndex = slotIndex;
        this.item = (item == null) ? ItemStack.EMPTY : item;
        this.buyPrice = Math.max(0, buyPrice);
        this.sellPrice = Math.max(0, sellPrice);
        this.locked = locked;
        this.unlockEmeralds = Math.max(0, unlockEmeralds);
        this.unlockXpLevels = Math.max(0, unlockXpLevels);
    }

    public int getSlotIndex() {
        return slotIndex;
    }

    public void setSlotIndex(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    public ItemStack getItem() {
        return item;
    }

    public void setItem(ItemStack item) {
        this.item = (item == null) ? ItemStack.EMPTY : item;
    }

    public int getBuyPrice() {
        return buyPrice;
    }

    public void setBuyPrice(int buyPrice) {
        this.buyPrice = Math.max(0, buyPrice);
    }

    public int getSellPrice() {
        return sellPrice;
    }

    public void setSellPrice(int sellPrice) {
        this.sellPrice = Math.max(0, sellPrice);
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public int getUnlockEmeralds() {
        return unlockEmeralds;
    }

    public void setUnlockEmeralds(int unlockEmeralds) {
        this.unlockEmeralds = Math.max(0, unlockEmeralds);
    }

    public int getUnlockXpLevels() {
        return unlockXpLevels;
    }

    public void setUnlockXpLevels(int unlockXpLevels) {
        this.unlockXpLevels = Math.max(0, unlockXpLevels);
    }

    public boolean canBuy() {
        return !item.isEmpty() && buyPrice > 0;
    }

    public boolean canSell() {
        return !item.isEmpty() && sellPrice > 0;
    }

    public ShopItemTrade copy() {
        return new ShopItemTrade(
            this.slotIndex,
            this.item.copy(),
            this.buyPrice,
            this.sellPrice,
            this.locked,
            this.unlockEmeralds,
            this.unlockXpLevels
        );
    }
}
