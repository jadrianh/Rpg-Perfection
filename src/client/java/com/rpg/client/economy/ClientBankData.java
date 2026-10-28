package com.rpg.client.economy;

import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

import java.util.Locale;

public final class ClientBankData {
    private static long balance = 0L;
    private static boolean requestedInitial = false;

    private ClientBankData() {}

    public static long getBalance() {
        return balance;
    }

    public static void setBalance(long newBalance) {
        balance = Math.max(0L, newBalance);
        requestedInitial = true;
    }

    public static void reset() {
        balance = 0L;
        requestedInitial = false;
    }

    public static void ensureRequested() {
        Minecraft mc = Minecraft.getInstance();
        if (!requestedInitial && mc.player != null) {
            requestedInitial = true;
            ClientPlayNetworking.send(new Payloads.RequestBalancePayload());
        }
    }

    public static String formatCompact(long amount) {
        if (amount >= 1_000_000_000) {
            return formatDecimal(amount / 1_000_000_000.0, "B");
        } else if (amount >= 1_000_000) {
            return formatDecimal(amount / 1_000_000.0, "M");
        } else if (amount >= 10_000) {
            return formatDecimal(amount / 1_000.0, "k");
        } else {
            return String.format(Locale.US, "%,d", amount);
        }
    }

    public static String formatFull(long amount) {
        return String.format(Locale.US, "%,d", amount);
    }

    private static String formatDecimal(double val, String suffix) {
        String s = String.format(Locale.US, "%.1f", val);
        if (s.endsWith(".0")) {
            s = s.substring(0, s.length() - 2);
        }
        return s + suffix;
    }
}
