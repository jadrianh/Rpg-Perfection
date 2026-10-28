package com.rpg.client.ui.util;

import java.util.List;

public record TextColorOption(String code, String name) {
    public static final List<TextColorOption> PALETTE = List.of(
        new TextColorOption("§f", "Blanco"),
        new TextColorOption("§a", "Verde"),
        new TextColorOption("§e", "Amarillo"),
        new TextColorOption("§6", "Dorado"),
        new TextColorOption("§b", "Celeste"),
        new TextColorOption("§c", "Rojo"),
        new TextColorOption("§d", "Rosa"),
        new TextColorOption("§3", "Cian"),
        new TextColorOption("§9", "Azul"),
        new TextColorOption("§5", "Morado"),
        new TextColorOption("§7", "Gris")
    );

    public static TextColorOption fromText(String text) {
        if (text != null && text.startsWith("§") && text.length() >= 2) {
            String prefix = text.substring(0, 2).toLowerCase();
            for (TextColorOption opt : PALETTE) {
                if (opt.code().equalsIgnoreCase(prefix)) return opt;
            }
        }
        return PALETTE.get(0); // Blanco por defecto
    }

    public static String applyTo(String text, TextColorOption option) {
        if (text == null) text = "";
        while (text.startsWith("§") && text.length() >= 2) {
            text = text.substring(2);
        }
        return option.code() + text;
    }

    public static TextColorOption next(TextColorOption current) {
        int idx = PALETTE.indexOf(current);
        if (idx < 0) return PALETTE.get(0);
        return PALETTE.get((idx + 1) % PALETTE.size());
    }
}
