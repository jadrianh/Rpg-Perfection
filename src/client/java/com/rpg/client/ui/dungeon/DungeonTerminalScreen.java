package com.rpg.client.ui.dungeon;

import com.rpg.dungeon.data.DifficultyModifier;
import com.rpg.dungeon.data.LootPreviewData;
import com.rpg.dungeon.network.OpenDungeonTerminalS2CPayload;
import com.rpg.dungeon.network.StartDungeonC2SPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class DungeonTerminalScreen extends Screen {

    private static final int PANEL_W = 430;
    private static final int PANEL_H = 260;
    private static final int ITEMS_PER_PAGE = 4;

    private static final String[] TAB_LABELS = { "Jefe", "Minijefe", "Cofres", "Comunes" };

    private final OpenDungeonTerminalS2CPayload payload;
    private String selectedDifficulty;
    private int selectedLootTab = 0;
    private int lootPage = 0;
    private int pressedButton = -1; // 1 = cerrar, 2 = cancelar, 3 = entrar, 10+ = dificultad, 20+ = pestaña, 30 = ant, 31 = sig

    public DungeonTerminalScreen(OpenDungeonTerminalS2CPayload payload) {
        super(Component.translatable("dungeon.rpg-perfection.terminal_title"));
        this.payload = payload;
        if (payload.availableDifficulties() != null && !payload.availableDifficulties().isEmpty()) {
            this.selectedDifficulty = payload.availableDifficulties().get(0);
        } else {
            this.selectedDifficulty = "NORMAL";
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        // Fondo oscurecido
        extractor.fill(0, 0, this.width, this.height, 0xB0000000);

        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;

        // 1. Marco principal (Vanilla Dark HUD)
        extractor.fill(px, py, px + PANEL_W, py + PANEL_H, 0xF0101014);
        extractor.outline(px, py, PANEL_W, PANEL_H, 0xFF383842);
        // Biseles internos de profundidad
        extractor.fill(px + 1, py + 1, px + PANEL_W - 1, py + 2, 0x2560606E);
        extractor.fill(px + 1, py + 1, px + 2, py + PANEL_H - 1, 0x2560606E);
        extractor.fill(px + 1, py + PANEL_H - 2, px + PANEL_W - 1, py + PANEL_H - 1, 0x4008080C);

        // 2. Encabezado / Banner
        renderHeader(extractor, px, py, mouseX, mouseY);

        // 3. Panel Izquierdo: Selector de Dificultad
        renderDifficultyPanel(extractor, px + 12, py + 52, mouseX, mouseY);

        // 4. Panel Derecho: Botín por Pestañas
        renderLootPanel(extractor, px + 165, py + 52, mouseX, mouseY);

        // 5. Pie de Página: Grupo Cercano y Botones de Acción
        renderFooter(extractor, px, py, mouseX, mouseY);

        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }

    private void renderHeader(GuiGraphicsExtractor extractor, int px, int py, int mouseX, int mouseY) {
        // Título de la Mazmorra
        String title = (payload.dungeonName() != null && !payload.dungeonName().isBlank())
            ? payload.dungeonName()
            : "Mazmorra Desconocida";
        extractor.text(this.font, Component.literal("§6§l" + title), px + 14, py + 10, 0xFFFFA834);

        // Badges informativos (Jugadores y Tiempo)
        String playersBadge = "§b" + payload.minPlayers() + "-" + payload.maxPlayers() + " Jugadores";
        String timeBadge = "§e" + formatTime(payload.timeLimitSeconds());
        int badgeX = px + PANEL_W - 170;
        int badgeW = (px + PANEL_W - 28) - badgeX;
        extractor.fill(badgeX, py + 8, badgeX + badgeW, py + 22, 0x40000000);
        extractor.outline(badgeX, py + 8, badgeW, 14, 0x30FFFFFF);
        extractor.text(this.font, Component.literal(playersBadge + "  " + timeBadge), badgeX + 6, py + 11, 0xFFE0E0E0);

        // Botón Cerrar (✕)
        int closeX = px + PANEL_W - 22;
        int closeY = py + 8;
        boolean closeHover = mouseX >= closeX && mouseX < closeX + 14 && mouseY >= closeY && mouseY < closeY + 14;
        boolean closePressed = (this.pressedButton == 1);
        int closeBg = closePressed ? 0x90FF2222 : (closeHover ? 0x60FF4444 : 0x20FFFFFF);
        int closeBorder = (closePressed || closeHover) ? 0xFFFF4444 : 0x40FFFFFF;
        extractor.fill(closeX, closeY, closeX + 14, closeY + 14, closeBg);
        extractor.outline(closeX, closeY, 14, 14, closeBorder);
        extractor.centeredText(this.font, Component.literal((closeHover || closePressed) ? "§c✕" : "§7✕"), closeX + 7, closeY + 3, 0xFFFFFFFF);

        // Descripción de la mazmorra (máximo 2 líneas envueltas)
        String desc = (payload.dungeonDescription() != null && !payload.dungeonDescription().isBlank())
            ? payload.dungeonDescription()
            : "Una peligrosa expedición subterránea te espera.";
        List<FormattedCharSequence> lines = this.font.split(Component.literal("§7" + desc), PANEL_W - 40);
        if (!lines.isEmpty()) {
            extractor.text(this.font, lines.get(0), px + 14, py + 26, 0xFFAAAAAA);
            if (lines.size() > 1) {
                extractor.text(this.font, lines.get(1), px + 14, py + 37, 0xFFAAAAAA);
            }
        }

        // Divisor horizontal
        extractor.fill(px + 10, py + 48, px + PANEL_W - 10, py + 49, 0x24FFFFFF);
    }

    private void renderDifficultyPanel(GuiGraphicsExtractor extractor, int x, int y, int mouseX, int mouseY) {
        int w = 145;
        int h = 152;
        extractor.fill(x, y, x + w, y + h, 0xD00A0A0D);
        extractor.outline(x, y, w, h, 0xFF2A2A33);

        extractor.text(this.font, Component.literal("§e§lDIFICULTAD"), x + 8, y + 6, 0xFFFFA834);

        int diffY = y + 20;
        int btnH = 18;
        for (int i = 0; i < payload.availableDifficulties().size(); i++) {
            String diff = payload.availableDifficulties().get(i);
            boolean selected = diff.equalsIgnoreCase(this.selectedDifficulty);
            boolean hovered = mouseX >= x + 6 && mouseX < x + w - 6 && mouseY >= diffY && mouseY < diffY + btnH;
            boolean pressed = (this.pressedButton == 10 + i);

            int bg = pressed ? 0x70FFA834 : (selected ? 0x50FFA834 : (hovered ? 0x30FFFFFF : 0x15FFFFFF));
            int border = (selected || pressed) ? 0xFFFFA834 : (hovered ? 0x60FFFFFF : 0x25FFFFFF);

            extractor.fill(x + 6, diffY, x + w - 6, diffY + btnH, bg);
            extractor.outline(x + 6, diffY, w - 12, btnH, border);

            String prefix = selected ? "§6▶ §f§l" : (hovered ? "§f " : "§7 ");
            extractor.text(this.font, Component.literal(prefix + diff), x + 10, diffY + 5, 0xFFFFFFFF);

            diffY += btnH + 4;
        }

        // Multiplicadores de la dificultad seleccionada
        DifficultyModifier mod = payload.difficultyModifiers().getOrDefault(this.selectedDifficulty, DifficultyModifier.DEFAULT);
        int statY = y + 84;
        extractor.fill(x + 6, statY - 4, x + w - 6, statY - 3, 0x20FFFFFF);

        extractor.text(this.font, Component.literal("§8Multiplicadores:"), x + 8, statY, 0xFF888888);
        extractor.text(this.font, Component.literal("§7Vida:  §c" + String.format("%.1fx", mod.healthMultiplier())), x + 8, statY + 13, 0xFFE0E0E0);
        extractor.text(this.font, Component.literal("§7Daño:  §4" + String.format("%.1fx", mod.damageMultiplier())), x + 8, statY + 25, 0xFFE0E0E0);
        extractor.text(this.font, Component.literal("§7Botín: §e" + String.format("%.1fx", mod.lootMultiplier())), x + 8, statY + 37, 0xFFE0E0E0);
        extractor.text(this.font, Component.literal("§7EXP:   §a" + String.format("%.1fx", mod.xpMultiplier())), x + 8, statY + 49, 0xFFE0E0E0);
    }

    private void renderLootPanel(GuiGraphicsExtractor extractor, int x, int y, int mouseX, int mouseY) {
        int w = 253;
        int h = 152;

        extractor.text(this.font, Component.literal("§e§lBOTÍN DESTACADO"), x + 4, y - 1, 0xFFFFA834);

        // Pestañas superiores de categoría
        int tabY = y + 12;
        int tabW = 60;
        int tabH = 16;
        for (int i = 0; i < TAB_LABELS.length; i++) {
            int tx = x + i * (tabW + 3);
            boolean active = (i == this.selectedLootTab);
            boolean hover = mouseX >= tx && mouseX < tx + tabW && mouseY >= tabY && mouseY < tabY + tabH;
            boolean pressed = (this.pressedButton == 20 + i);

            int bg = pressed ? 0xF0202028 : (active ? 0xD0181820 : (hover ? 0x60121216 : 0x9008080B));
            int border = (active || pressed) ? 0xFFFFA834 : (hover ? 0x50FFFFFF : 0x20FFFFFF);

            extractor.fill(tx, tabY, tx + tabW, tabY + tabH, bg);
            extractor.outline(tx, tabY, tabW, tabH, border);
            String label = (active ? "§f§l" : (hover ? "§e" : "§7")) + TAB_LABELS[i];
            extractor.centeredText(this.font, Component.literal(label), tx + (tabW / 2), tabY + 4, 0xFFFFFFFF);
        }

        // Contenedor principal de botín
        int boxY = tabY + tabH + 2;
        int boxH = h - (tabH + 14);
        extractor.fill(x, boxY, x + w, boxY + boxH, 0xD00A0A0D);
        extractor.outline(x, boxY, w, boxH, 0xFF2A2A33);

        List<LootPreviewData.LootItemEntry> currentList = getActiveLootList();

        if (currentList == null || currentList.isEmpty()) {
            extractor.centeredText(this.font, Component.literal("§8(Sin botín configurado en esta categoría)"), x + (w / 2), boxY + (boxH / 2) - 4, 0xFF888888);
            return;
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) currentList.size() / ITEMS_PER_PAGE));
        if (this.lootPage >= totalPages) {
            this.lootPage = totalPages - 1;
        }

        int startIdx = this.lootPage * ITEMS_PER_PAGE;
        int endIdx = Math.min(startIdx + ITEMS_PER_PAGE, currentList.size());
        int rowH = 26;

        for (int i = startIdx; i < endIdx; i++) {
            LootPreviewData.LootItemEntry entry = currentList.get(i);
            int ry = boxY + 4 + (i - startIdx) * rowH;

            boolean rowHover = mouseX >= x + 4 && mouseX < x + w - 4 && mouseY >= ry && mouseY < ry + rowH - 2;
            if (rowHover) {
                extractor.fill(x + 4, ry, x + w - 4, ry + rowH - 2, 0x20FFFFFF);
            }

            // Casilla de Item
            int slotX = x + 6;
            int slotY = ry + 2;
            extractor.fill(slotX, slotY, slotX + 20, slotY + 20, 0xF0141418);
            extractor.outline(slotX, slotY, 20, 20, 0xFF353540);

            ItemStack stack = resolveItemStack(entry);
            extractor.item(stack, slotX + 2, slotY + 2);
            extractor.itemDecorations(this.font, stack, slotX + 2, slotY + 2);

            // Nombre y Rareza
            String displayName = (entry.displayName() != null && !entry.displayName().isBlank())
                ? entry.displayName()
                : stack.getHoverName().getString();
            extractor.text(this.font, Component.literal("§f" + displayName), slotX + 24, slotY + 2, 0xFFFFFFFF);

            String rarityBadge = "§8" + (entry.rarity() != null ? entry.rarity() : "COMÚN");
            String chanceBadge = "§e" + (entry.dropChance() != null ? entry.dropChance() : "100%");
            extractor.text(this.font, Component.literal(rarityBadge + "  " + chanceBadge), slotX + 24, slotY + 11, 0xFFAAAAAA);

            // Tooltip nativo al pasar el mouse
            if (rowHover) {
                extractor.setTooltipForNextFrame(this.font, stack, mouseX, mouseY);
            }
        }

        // Paginación si hay más de 4 items
        if (totalPages > 1) {
            int pageY = boxY + boxH - 12;
            extractor.centeredText(this.font, Component.literal("§7" + (this.lootPage + 1) + "/" + totalPages), x + (w / 2), pageY, 0xFFAAAAAA);

            int prevX = x + (w / 2) - 30;
            int nextX = x + (w / 2) + 22;
            boolean prevHover = mouseX >= prevX - 3 && mouseX < prevX + 15 && mouseY >= pageY - 2 && mouseY < pageY + 12;
            boolean nextHover = mouseX >= nextX - 3 && mouseX < nextX + 15 && mouseY >= pageY - 2 && mouseY < pageY + 12;
            boolean prevPressed = (this.pressedButton == 30);
            boolean nextPressed = (this.pressedButton == 31);

            extractor.text(this.font, Component.literal((prevHover || prevPressed) ? "§e§l◀" : "§7◀"), prevX, pageY, 0xFFFFFFFF);
            extractor.text(this.font, Component.literal((nextHover || nextPressed) ? "§e§l▶" : "§7▶"), nextX, pageY, 0xFFFFFFFF);
        }
    }

    private void renderFooter(GuiGraphicsExtractor extractor, int px, int py, int mouseX, int mouseY) {
        // Línea divisoria
        extractor.fill(px + 10, py + 210, px + PANEL_W - 10, py + 211, 0x24FFFFFF);

        // Miembros de Grupo Cercanos
        int partyCount = payload.nearbyPartyMemberNames().size();
        extractor.text(this.font, Component.literal("§b👥 Grupo detectado §7(" + partyCount + "):"), px + 14, py + 217, 0xFF55FFFF);

        String partyStr = payload.nearbyPartyMemberNames().isEmpty()
            ? "§8(Solo tú)"
            : ("§f" + String.join(", ", payload.nearbyPartyMemberNames()));
        if (this.font.width(partyStr) > 210) {
            partyStr = this.font.plainSubstrByWidth(partyStr, 200) + "...";
        }
        extractor.text(this.font, Component.literal(partyStr), px + 14, py + 229, 0xFFE0E0E0);
        extractor.text(this.font, Component.literal("§8Los jugadores en el portal entrarán juntos"), px + 14, py + 240, 0xFF888888);

        // Botón Cancelar
        int cancelX = px + PANEL_W - 195;
        int btnY = py + 222;
        int cancelW = 60;
        int btnH = 22;
        boolean cancelHover = mouseX >= cancelX && mouseX < cancelX + cancelW && mouseY >= btnY && mouseY < btnY + btnH;
        boolean cancelPressed = (this.pressedButton == 2);
        int cancelBg = cancelPressed ? 0x60FFFFFF : (cancelHover ? 0x40FFFFFF : 0x1AFFFFFF);
        int cancelBorder = (cancelPressed || cancelHover) ? 0x80FFFFFF : 0x30FFFFFF;
        extractor.fill(cancelX, btnY, cancelX + cancelW, btnY + btnH, cancelBg);
        extractor.outline(cancelX, btnY, cancelW, btnH, cancelBorder);
        extractor.centeredText(this.font, Component.literal((cancelHover || cancelPressed) ? "§fCerrar" : "§7Cerrar"), cancelX + (cancelW / 2), btnY + 7, 0xFFFFFFFF);

        // Botón Iniciar Expedición (Entrar)
        int startX = px + PANEL_W - 128;
        int startW = 114;
        boolean startHover = mouseX >= startX && mouseX < startX + startW && mouseY >= btnY && mouseY < btnY + btnH;
        boolean startPressed = (this.pressedButton == 3);
        int startBg = startPressed ? 0xFF145220 : (startHover ? 0xEE1E7E34 : 0xCC155724);
        int startBorder = (startPressed || startHover) ? 0xFF2ECC71 : 0xFF28A745;
        extractor.fill(startX, btnY, startX + startW, btnY + btnH, startBg);
        extractor.outline(startX, btnY, startW, btnH, startBorder);
        extractor.centeredText(this.font, Component.literal((startPressed || startHover) ? "§a§l▶ ENTRAR" : "§2§l▶ ENTRAR"), startX + (startW / 2), btnY + 7, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int btn = event.button();
        boolean isLeft = (btn == 0 || btn == 1 || (event.buttonInfo() != null && event.buttonInfo().button() == 1));
        if (!isLeft) {
            return super.mouseClicked(event, doubleClick);
        }

        int mx = (int) event.x();
        int my = (int) event.y();
        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;

        // 1. Botón Cerrar (✕)
        int closeX = px + PANEL_W - 22;
        int closeY = py + 8;
        if (mx >= closeX && mx < closeX + 14 && my >= closeY && my < closeY + 14) {
            this.pressedButton = 1;
            playClickSound();
            this.onClose();
            return true;
        }

        // 2. Selección de Dificultad
        int diffX = px + 12;
        int diffY = py + 72;
        int btnH = 18;
        for (int i = 0; i < payload.availableDifficulties().size(); i++) {
            String diff = payload.availableDifficulties().get(i);
            if (mx >= diffX + 6 && mx < diffX + 145 - 6 && my >= diffY && my < diffY + btnH) {
                this.selectedDifficulty = diff;
                this.pressedButton = 10 + i;
                playClickSound();
                return true;
            }
            diffY += btnH + 4;
        }

        // 3. Pestañas de Botín
        int tabY = py + 64;
        int tabW = 60;
        int tabH = 16;
        for (int i = 0; i < TAB_LABELS.length; i++) {
            int tx = px + 165 + i * (tabW + 3);
            if (mx >= tx && mx < tx + tabW && my >= tabY && my < tabY + tabH) {
                this.selectedLootTab = i;
                this.lootPage = 0;
                this.pressedButton = 20 + i;
                playClickSound();
                return true;
            }
        }

        // 4. Paginación de Botín
        List<LootPreviewData.LootItemEntry> currentList = getActiveLootList();
        int totalPages = currentList != null ? Math.max(1, (int) Math.ceil((double) currentList.size() / ITEMS_PER_PAGE)) : 1;
        if (totalPages > 1) {
            int pageY = py + 52 + 152 - 12;
            int prevX = px + 165 + (253 / 2) - 30;
            int nextX = px + 165 + (253 / 2) + 22;
            if (mx >= prevX - 3 && mx < prevX + 15 && my >= pageY - 2 && my < pageY + 12 && this.lootPage > 0) {
                this.lootPage--;
                this.pressedButton = 30;
                playClickSound();
                return true;
            }
            if (mx >= nextX - 3 && mx < nextX + 15 && my >= pageY - 2 && my < pageY + 12 && this.lootPage < totalPages - 1) {
                this.lootPage++;
                this.pressedButton = 31;
                playClickSound();
                return true;
            }
        }

        // 5. Botón Cancelar
        int cancelX = px + PANEL_W - 195;
        int btnY = py + 222;
        if (mx >= cancelX && mx < cancelX + 60 && my >= btnY && my < btnY + 22) {
            this.pressedButton = 2;
            playClickSound();
            this.onClose();
            return true;
        }

        // 6. Botón Iniciar Expedición (Entrar)
        int startX = px + PANEL_W - 128;
        if (mx >= startX && mx < startX + 114 && my >= btnY && my < btnY + 22) {
            this.pressedButton = 3;
            playClickSound();
            ClientPlayNetworking.send(new StartDungeonC2SPayload(
                payload.gatewayPos(),
                payload.dungeonId(),
                this.selectedDifficulty
            ));
            this.onClose();
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.pressedButton = -1;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 256) { // ESC
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    private List<LootPreviewData.LootItemEntry> getActiveLootList() {
        if (payload.lootPreview() == null) {
            return List.of();
        }
        return switch (this.selectedLootTab) {
            case 0 -> payload.lootPreview().bossLoot();
            case 1 -> payload.lootPreview().minibossLoot();
            case 2 -> payload.lootPreview().chestLoot();
            default -> payload.lootPreview().mobLoot();
        };
    }

    private ItemStack resolveItemStack(LootPreviewData.LootItemEntry entry) {
        if (entry.itemId() != null && BuiltInRegistries.ITEM.containsKey(entry.itemId())) {
            Item item = BuiltInRegistries.ITEM.getValue(entry.itemId());
            return new ItemStack(item, Math.max(1, entry.count()));
        }
        return new ItemStack(Items.BARRIER, Math.max(1, entry.count()));
    }

    private static String formatTime(int seconds) {
        if (seconds <= 0) return "Ilimitado";
        int m = seconds / 60;
        int s = seconds % 60;
        if (m > 0 && s > 0) return m + "m " + s + "s";
        if (m > 0) return m + "m";
        return s + "s";
    }

    private void playClickSound() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 1.0f);
        } else {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }
}
