package com.rpg.shop;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShopConfig {
    public static final int MAX_SLOTS = 32;

    private String id;
    private String title;
    private final Map<Integer, ShopItemTrade> trades = new HashMap<>();

    public ShopConfig(String id, String title) {
        this.id = id != null ? id : "default";
        this.title = cleanTitle(title);
    }

    public static String cleanTitle(String rawTitle) {
        if (rawTitle == null || rawTitle.isBlank()) return "Tienda";
        String t = rawTitle.trim();
        if (t.matches("(?i)^(tienda|shop)\\s*:\\s*.*$")) {
            return "Tienda";
        }
        return t;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = cleanTitle(title);
    }

    public Map<Integer, ShopItemTrade> getTrades() {
        return trades;
    }

    public ShopItemTrade getTrade(int slotIndex) {
        return trades.get(slotIndex);
    }

    public void setTrade(int slotIndex, ShopItemTrade trade) {
        if (slotIndex >= 0 && slotIndex < MAX_SLOTS) {
            if (trade == null || trade.getItem().isEmpty()) {
                trades.remove(slotIndex);
            } else {
                trade.setSlotIndex(slotIndex);
                trades.put(slotIndex, trade);
            }
        }
    }

    public void removeTrade(int slotIndex) {
        trades.remove(slotIndex);
    }

    public List<ShopItemTrade> getTradesList() {
        return new ArrayList<>(trades.values());
    }

    public void setTradesFromList(List<ShopItemTrade> list) {
        this.trades.clear();
        if (list != null) {
            for (ShopItemTrade trade : list) {
                if (trade != null && trade.getSlotIndex() >= 0 && trade.getSlotIndex() < MAX_SLOTS && !trade.getItem().isEmpty()) {
                    this.trades.put(trade.getSlotIndex(), trade);
                }
            }
        }
    }
}
