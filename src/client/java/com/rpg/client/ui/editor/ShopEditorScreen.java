package com.rpg.client.ui.editor;

import com.mojang.blaze3d.platform.InputConstants;
import com.rpg.RpgPerfection;
import com.rpg.netcode.Payloads;
import com.rpg.shop.ShopConfig;
import com.rpg.shop.ShopItemTrade;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pantalla de configuración y administración para editar tiendas.
 * Permite seleccionar ítems desde el inventario del jugador, buscador tipo select con sugerencias (vanilla y mods),
 * ajuste rápido de precios/cantidades mediante botones +/- con multiplicadores Shift/Ctrl, y requisitos de desbloqueo.
 */
public class ShopEditorScreen extends Screen {

    private static final Identifier TEXTURE_LOCK = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/lock.png"
    );
    private static final Identifier TEXTURE_EMERALD = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/emerald.png"
    );

    public record ItemEntry(Item item, String id, String displayName, String searchKey) {}
    private static List<ItemEntry> ALL_ITEMS = null;

    private final String shopId;
    private String shopTitle;
    private final Map<Integer, ShopItemTrade> trades = new HashMap<>();
    private final Screen parentScreen;

    private int selectedSlot = 0;

    // Buscador y sugerencias select
    private String searchQuery = "";
    private List<ItemEntry> filteredItems = Collections.emptyList();
    private int searchScrollOffset = 0;

    // Widgets interactivos
    private EditBox titleBox;
    private EditBox searchBox;
    private EditBox buyPriceBox;
    private EditBox sellPriceBox;
    private EditBox countBox;
    private EditBox unlockEmeraldsBox;
    private EditBox unlockXpBox;
    private Button lockedToggleBtn;

    public ShopEditorScreen(String shopId, String initialTitle, List<ShopItemTrade> initialTrades) {
        this(shopId, initialTitle, initialTrades, null);
    }

    public ShopEditorScreen(String shopId, String initialTitle, List<ShopItemTrade> initialTrades, Screen parentScreen) {
        super(Component.literal("Configuración de Tienda"));
        this.shopId = (shopId != null && !shopId.isBlank()) ? shopId : "default";
        this.shopTitle = ShopConfig.cleanTitle(initialTitle);
        this.parentScreen = parentScreen;

        if (initialTrades != null) {
            for (ShopItemTrade t : initialTrades) {
                if (t != null) {
                    this.trades.put(t.getSlotIndex(), t.copy());
                }
            }
        }
    }

    private static synchronized List<ItemEntry> getAllItems() {
        if (ALL_ITEMS == null) {
            List<ItemEntry> list = new ArrayList<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (item == Items.AIR) continue;
                ItemStack stack = new ItemStack(item);
                if (stack.isEmpty()) continue;
                Identifier id = BuiltInRegistries.ITEM.getKey(item);
                if (id == null) continue;
                String idStr = id.toString();
                String name = stack.getHoverName().getString();
                String search = (idStr + " " + name).toLowerCase(Locale.ROOT);
                list.add(new ItemEntry(item, idStr, name, search));
            }
            list.sort((a, b) -> a.displayName().compareToIgnoreCase(b.displayName()));
            ALL_ITEMS = list;
        }
        return ALL_ITEMS;
    }

    @Override
    protected void init() {
        super.init();
        rebuildEditorWidgets();
    }

    private int getStep() {
        boolean shift = InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
        boolean ctrl = InputConstants.isKeyDown(InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);
        if (ctrl) return 50;
        if (shift) return 10;
        return 1;
    }

    private void updateFilteredItems() {
        if (this.searchQuery == null || this.searchQuery.isBlank()) {
            this.filteredItems = Collections.emptyList();
            this.searchScrollOffset = 0;
            return;
        }
        String query = this.searchQuery.trim().toLowerCase(Locale.ROOT);
        List<ItemEntry> results = new ArrayList<>();
        for (ItemEntry entry : getAllItems()) {
            if (entry.searchKey().contains(query)) {
                results.add(entry);
            }
        }
        this.filteredItems = results;
        this.searchScrollOffset = 0;
    }

    private void rebuildEditorWidgets() {
        this.clearWidgets();

        int panelW = 380;
        int panelH = 236;
        int startX = (this.width - panelW) / 2;
        int startY = (this.height - panelH) / 2;

        // 1. Título de la tienda (arriba a la izquierda)
        this.titleBox = new EditBox(this.font, startX + 160, startY + 4, 18, 14, Component.literal("ID"));
        this.titleBox.setMaxLength(64);
        this.titleBox.setValue(this.shopTitle);
        this.titleBox.setResponder(val -> this.shopTitle = val);
        this.titleBox.visible = false; // El nombre se edita si se requiere, mantenemos encabezado limpio

        // 2. Inspector panel a la derecha (startX + 190)
        int inspX = startX + 190;
        ShopItemTrade trade = this.trades.computeIfAbsent(this.selectedSlot, s -> new ShopItemTrade(s, ItemStack.EMPTY, 0, 0, false, 0, 0));

        // 2a. Barra de búsqueda tipo Select (con icono Spyglass a la izquierda y botón limpiar a la derecha)
        this.searchBox = new EditBox(this.font, inspX + 18, startY + 20, 144, 16, Component.literal("Buscar"));
        this.searchBox.setHint(Component.literal("Buscar item..."));
        this.searchBox.setValue(this.searchQuery);
        this.searchBox.setResponder(val -> {
            this.searchQuery = val;
            updateFilteredItems();
        });
        this.addRenderableWidget(this.searchBox);

        Button clearSearchBtn = Button.builder(Component.literal(this.searchQuery.isEmpty() ? " " : "x"), btn -> {
            this.searchQuery = "";
            this.searchBox.setValue("");
            updateFilteredItems();
        }).bounds(inspX + 164, startY + 20, 16, 16).build();
        this.addRenderableWidget(clearSearchBtn);

        // 2b. Filas de control numérico con botones [-] y [+] al lado de la previsualización (startY + 40)
        int fieldsX = inspX + 46;

        // Fila 1: Precio Compra
        Button buyMinus = Button.builder(Component.literal("-"), btn -> {
            trade.setBuyPrice(Math.max(0, trade.getBuyPrice() - getStep()));
            if (this.buyPriceBox != null) this.buyPriceBox.setValue(String.valueOf(trade.getBuyPrice()));
        }).bounds(fieldsX + 54, startY + 40, 14, 13).build();
        this.addRenderableWidget(buyMinus);

        this.buyPriceBox = new EditBox(this.font, fieldsX + 70, startY + 40, 36, 13, Component.literal("Compra"));
        this.buyPriceBox.setMaxLength(6);
        this.buyPriceBox.setValue(String.valueOf(trade.getBuyPrice()));
        this.buyPriceBox.setResponder(val -> {
            try {
                if (!val.isBlank()) trade.setBuyPrice(Math.max(0, Integer.parseInt(val.trim())));
            } catch (Exception ignored) {}
        });
        this.addRenderableWidget(this.buyPriceBox);

        Button buyPlus = Button.builder(Component.literal("+"), btn -> {
            trade.setBuyPrice(trade.getBuyPrice() + getStep());
            if (this.buyPriceBox != null) this.buyPriceBox.setValue(String.valueOf(trade.getBuyPrice()));
        }).bounds(fieldsX + 108, startY + 40, 14, 13).build();
        this.addRenderableWidget(buyPlus);

        // Fila 2: Precio Venta
        Button sellMinus = Button.builder(Component.literal("-"), btn -> {
            trade.setSellPrice(Math.max(0, trade.getSellPrice() - getStep()));
            if (this.sellPriceBox != null) this.sellPriceBox.setValue(String.valueOf(trade.getSellPrice()));
        }).bounds(fieldsX + 54, startY + 54, 14, 13).build();
        this.addRenderableWidget(sellMinus);

        this.sellPriceBox = new EditBox(this.font, fieldsX + 70, startY + 54, 36, 13, Component.literal("Venta"));
        this.sellPriceBox.setMaxLength(6);
        this.sellPriceBox.setValue(String.valueOf(trade.getSellPrice()));
        this.sellPriceBox.setResponder(val -> {
            try {
                if (!val.isBlank()) trade.setSellPrice(Math.max(0, Integer.parseInt(val.trim())));
            } catch (Exception ignored) {}
        });
        this.addRenderableWidget(this.sellPriceBox);

        Button sellPlus = Button.builder(Component.literal("+"), btn -> {
            trade.setSellPrice(trade.getSellPrice() + getStep());
            if (this.sellPriceBox != null) this.sellPriceBox.setValue(String.valueOf(trade.getSellPrice()));
        }).bounds(fieldsX + 108, startY + 54, 14, 13).build();
        this.addRenderableWidget(sellPlus);

        // Fila 3: Cantidad
        Button countMinus = Button.builder(Component.literal("-"), btn -> {
            int current = trade.getItem().isEmpty() ? 1 : trade.getItem().getCount();
            int next = Math.max(1, current - getStep());
            if (!trade.getItem().isEmpty()) trade.getItem().setCount(next);
            if (this.countBox != null) this.countBox.setValue(String.valueOf(next));
        }).bounds(fieldsX + 54, startY + 68, 14, 13).build();
        this.addRenderableWidget(countMinus);

        this.countBox = new EditBox(this.font, fieldsX + 70, startY + 68, 36, 13, Component.literal("Cantidad"));
        this.countBox.setMaxLength(3);
        int curCount = trade.getItem().isEmpty() ? 1 : trade.getItem().getCount();
        this.countBox.setValue(String.valueOf(curCount));
        this.countBox.setResponder(val -> {
            try {
                if (!val.isBlank()) {
                    int c = Math.max(1, Math.min(64, Integer.parseInt(val.trim())));
                    if (!trade.getItem().isEmpty()) trade.getItem().setCount(c);
                }
            } catch (Exception ignored) {}
        });
        this.addRenderableWidget(this.countBox);

        Button countPlus = Button.builder(Component.literal("+"), btn -> {
            int current = trade.getItem().isEmpty() ? 1 : trade.getItem().getCount();
            int max = trade.getItem().isEmpty() ? 64 : trade.getItem().getMaxStackSize();
            int next = Math.min(max, current + getStep());
            if (!trade.getItem().isEmpty()) trade.getItem().setCount(next);
            if (this.countBox != null) this.countBox.setValue(String.valueOf(next));
        }).bounds(fieldsX + 108, startY + 68, 14, 13).build();
        this.addRenderableWidget(countPlus);

        // 2c. Botón Bloqueado
        int lockY = startY + 86;
        this.lockedToggleBtn = Button.builder(
            Component.literal(trade.isLocked() ? "§cBloqueado: SI" : "§aBloqueado: NO"),
            btn -> {
                trade.setLocked(!trade.isLocked());
                rebuildEditorWidgets();
            }
        ).bounds(inspX, lockY, 180, 16).build();
        this.addRenderableWidget(this.lockedToggleBtn);

        // 2d. Requisitos si está bloqueado
        int nextY = lockY + 20;
        if (trade.isLocked()) {
            Button emMinus = Button.builder(Component.literal("-"), btn -> {
                trade.setUnlockEmeralds(Math.max(0, trade.getUnlockEmeralds() - getStep()));
                if (this.unlockEmeraldsBox != null) this.unlockEmeraldsBox.setValue(String.valueOf(trade.getUnlockEmeralds()));
            }).bounds(fieldsX + 54, nextY, 14, 13).build();
            this.addRenderableWidget(emMinus);

            this.unlockEmeraldsBox = new EditBox(this.font, fieldsX + 70, nextY, 36, 13, Component.literal("Esmeraldas"));
            this.unlockEmeraldsBox.setMaxLength(6);
            this.unlockEmeraldsBox.setValue(String.valueOf(trade.getUnlockEmeralds()));
            this.unlockEmeraldsBox.setResponder(val -> {
                try {
                    if (!val.isBlank()) trade.setUnlockEmeralds(Math.max(0, Integer.parseInt(val.trim())));
                } catch (Exception ignored) {}
            });
            this.addRenderableWidget(this.unlockEmeraldsBox);

            Button emPlus = Button.builder(Component.literal("+"), btn -> {
                trade.setUnlockEmeralds(trade.getUnlockEmeralds() + getStep());
                if (this.unlockEmeraldsBox != null) this.unlockEmeraldsBox.setValue(String.valueOf(trade.getUnlockEmeralds()));
            }).bounds(fieldsX + 108, nextY, 14, 13).build();
            this.addRenderableWidget(emPlus);

            nextY += 14;

            Button xpMinus = Button.builder(Component.literal("-"), btn -> {
                trade.setUnlockXpLevels(Math.max(0, trade.getUnlockXpLevels() - getStep()));
                if (this.unlockXpBox != null) this.unlockXpBox.setValue(String.valueOf(trade.getUnlockXpLevels()));
            }).bounds(fieldsX + 54, nextY, 14, 13).build();
            this.addRenderableWidget(xpMinus);

            this.unlockXpBox = new EditBox(this.font, fieldsX + 70, nextY, 36, 13, Component.literal("Niveles XP"));
            this.unlockXpBox.setMaxLength(4);
            this.unlockXpBox.setValue(String.valueOf(trade.getUnlockXpLevels()));
            this.unlockXpBox.setResponder(val -> {
                try {
                    if (!val.isBlank()) trade.setUnlockXpLevels(Math.max(0, Integer.parseInt(val.trim())));
                } catch (Exception ignored) {}
            });
            this.addRenderableWidget(this.unlockXpBox);

            Button xpPlus = Button.builder(Component.literal("+"), btn -> {
                trade.setUnlockXpLevels(trade.getUnlockXpLevels() + getStep());
                if (this.unlockXpBox != null) this.unlockXpBox.setValue(String.valueOf(trade.getUnlockXpLevels()));
            }).bounds(fieldsX + 108, nextY, 14, 13).build();
            this.addRenderableWidget(xpPlus);

            nextY += 18;
        }

        // 2e. Botón Vaciar Ranura
        Button clearSlotBtn = Button.builder(Component.literal("§6Vaciar Ranura"), btn -> {
            trade.setItem(ItemStack.EMPTY);
            trade.setBuyPrice(0);
            trade.setSellPrice(0);
            trade.setLocked(false);
            trade.setUnlockEmeralds(0);
            trade.setUnlockXpLevels(0);
            playClickSound();
            rebuildEditorWidgets();
        }).bounds(inspX, nextY, 180, 18).build();
        this.addRenderableWidget(clearSlotBtn);

        // 3. Botones inferiores Guardar y Volver
        int bottomY = startY + panelH - 26;
        Button saveBtn = Button.builder(Component.literal("§aGuardar Tienda"), btn -> {
            List<ShopItemTrade> tradesList = new ArrayList<>();
            for (ShopItemTrade t : this.trades.values()) {
                if (t != null && !t.getItem().isEmpty()) {
                    tradesList.add(t);
                }
            }
            ClientPlayNetworking.send(new Payloads.SaveShopConfigPayload(this.shopId, this.shopTitle, tradesList));
            this.onClose();
        }).bounds(startX + 10, bottomY, 88, 18).build();
        this.addRenderableWidget(saveBtn);

        Button cancelBtn = Button.builder(Component.literal("§fVolver"), btn -> {
            this.onClose();
        }).bounds(startX + 104, bottomY, 68, 18).build();
        this.addRenderableWidget(cancelBtn);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        extractor.fill(0, 0, this.width, this.height, 0x88000000);

        int panelW = 380;
        int panelH = 236;
        int startX = (this.width - panelW) / 2;
        int startY = (this.height - panelH) / 2;

        // Marco del panel principal
        extractor.fill(startX, startY, startX + panelW, startY + panelH, 0xEE1E1E1E);
        extractor.outline(startX, startY, panelW, panelH, 0xFF4A4A4A);

        // Separador vertical entre grid de tienda/inventario e inspector
        extractor.verticalLine(startX + 180, startY + 6, startY + panelH - 6, 0xFF353535);

        // Títulos de sección
        extractor.text(this.font, Component.literal("§6Configuración de Tienda"), startX + 10, startY + 6, 0xFFFFFFFF, true);

        int inspX = startX + 190;
        extractor.text(this.font, Component.literal("§eInspector de Ranura (Slot #" + this.selectedSlot + ")"), inspX, startY + 6, 0xFFFFFFFF, true);

        // Ícono Spyglass decorativo para la barra de búsqueda
        extractor.item(new ItemStack(Items.SPYGLASS), inspX + 1, startY + 20);

        // 1. Grid 8x4 de selección de la tienda
        int gridX = startX + 10;
        int gridY = startY + 20;
        int slotSize = 20;

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 8; c++) {
                int idx = r * 8 + c;
                int sx = gridX + c * slotSize;
                int sy = gridY + r * slotSize;

                boolean isSel = (idx == this.selectedSlot);
                boolean isHover = mouseX >= sx && mouseX < sx + slotSize && mouseY >= sy && mouseY < sy + slotSize;

                int bgColor = isSel ? 0xFF3A4B5C : (isHover ? 0xFF2B2B2B : 0xFF222222);
                extractor.fill(sx, sy, sx + slotSize, sy + slotSize, bgColor);
                extractor.outline(sx, sy, slotSize, slotSize, isSel ? 0xFF55FFFF : 0xFF3C3C3C);

                ShopItemTrade t = this.trades.get(idx);
                if (t != null && !t.getItem().isEmpty()) {
                    extractor.item(t.getItem(), sx + 2, sy + 2);
                    if (t.getItem().getCount() > 1) {
                        extractor.itemDecorations(this.font, t.getItem(), sx + 2, sy + 2);
                    }
                    if (t.isLocked()) {
                        extractor.nextStratum();
                        extractor.fill(sx + 2, sy + 2, sx + 18, sy + 18, 0x881A0505);
                        extractor.blit(TEXTURE_LOCK, sx + 5, sy + 5, sx + 14, sy + 14, 0.0f, 1.0f, 0.0f, 1.0f);
                    }
                }
            }
        }

        // 2. Sección del Inventario del Jugador
        extractor.text(this.font, Component.literal("§fInventory"), startX + 10, startY + 108, 0xFFFFFFFF, true);

        int invStartX = startX + 10;
        int invStartY = startY + 120;
        Inventory playerInv = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.getInventory() : null;

        // 2a. Inventario principal (3 filas de 9 ranuras)
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                int invSlot = 9 + r * 9 + c;
                int ix = invStartX + c * 18;
                int iy = invStartY + r * 18;
                boolean isHover = mouseX >= ix && mouseX < ix + 18 && mouseY >= iy && mouseY < iy + 18;

                extractor.fill(ix, iy, ix + 18, iy + 18, 0xFF222222);
                extractor.outline(ix, iy, 18, 18, 0xFF373737);
                if (isHover) {
                    extractor.fill(ix + 1, iy + 1, ix + 17, iy + 17, 0x44FFFFFF);
                }

                if (playerInv != null) {
                    ItemStack stack = playerInv.getItem(invSlot);
                    if (!stack.isEmpty()) {
                        extractor.item(stack, ix + 1, iy + 1);
                        if (stack.getCount() > 1) {
                            extractor.itemDecorations(this.font, stack, ix + 1, iy + 1);
                        }
                    }
                }
            }
        }

        // 2b. Hotbar del jugador (1 fila de 9 ranuras)
        int hotbarY = invStartY + 3 * 18 + 4;
        for (int c = 0; c < 9; c++) {
            int invSlot = c;
            int ix = invStartX + c * 18;
            int iy = hotbarY;
            boolean isHover = mouseX >= ix && mouseX < ix + 18 && mouseY >= iy && mouseY < iy + 18;

            extractor.fill(ix, iy, ix + 18, iy + 18, 0xFF222222);
            extractor.outline(ix, iy, 18, 18, 0xFF373737);
            if (isHover) {
                extractor.fill(ix + 1, iy + 1, ix + 17, iy + 17, 0x44FFFFFF);
            }

            if (playerInv != null) {
                ItemStack stack = playerInv.getItem(invSlot);
                if (!stack.isEmpty()) {
                    extractor.item(stack, ix + 1, iy + 1);
                    if (stack.getCount() > 1) {
                        extractor.itemDecorations(this.font, stack, ix + 1, iy + 1);
                    }
                }
            }
        }

        // 3. Cuadro de previsualización grande del ítem seleccionado en el inspector
        extractor.fill(inspX, startY + 40, inspX + 40, startY + 80, 0xFF181818);
        extractor.outline(inspX, startY + 40, 40, 40, 0xFF444444);

        ShopItemTrade selTrade = this.trades.get(this.selectedSlot);
        if (selTrade != null && !selTrade.getItem().isEmpty()) {
            extractor.item(selTrade.getItem(), inspX + 12, startY + 52);
            if (selTrade.getItem().getCount() > 1) {
                extractor.itemDecorations(this.font, selTrade.getItem(), inspX + 12, startY + 52);
            }
        }

        // Etiquetas del inspector
        int fieldsX = inspX + 46;
        extractor.text(this.font, Component.literal("Precio:"), fieldsX, startY + 43, 0xFFE0E0E0, true);
        extractor.blit(TEXTURE_EMERALD, fieldsX + 126, startY + 41, fieldsX + 137, startY + 52, 0.0f, 1.0f, 0.0f, 1.0f);

        extractor.text(this.font, Component.literal("Venta:"), fieldsX, startY + 57, 0xFFE0E0E0, true);
        extractor.blit(TEXTURE_EMERALD, fieldsX + 126, startY + 55, fieldsX + 137, startY + 66, 0.0f, 1.0f, 0.0f, 1.0f);

        extractor.text(this.font, Component.literal("Cantidad:"), fieldsX, startY + 71, 0xFFE0E0E0, true);

        if (selTrade != null && selTrade.isLocked()) {
            int lockReqY = startY + 106;
            extractor.text(this.font, Component.literal("Esmeraldas:"), fieldsX - 44, lockReqY + 2, 0xFFE0E0E0, true);
            extractor.blit(TEXTURE_EMERALD, fieldsX + 126, lockReqY, fieldsX + 137, lockReqY + 11, 0.0f, 1.0f, 0.0f, 1.0f);

            extractor.text(this.font, Component.literal("Niveles XP:"), fieldsX - 44, lockReqY + 16, 0xFFE0E0E0, true);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        super.extractRenderState(extractor, mouseX, mouseY, delta);

        int panelW = 380;
        int panelH = 236;
        int startX = (this.width - panelW) / 2;
        int startY = (this.height - panelH) / 2;
        int inspX = startX + 190;

        // Renderizado del menú flotante de sugerencias tipo Select si la búsqueda está activa
        if (!this.filteredItems.isEmpty()) {
            int maxVisible = Math.min(7, this.filteredItems.size());
            int dropX = inspX + 18;
            int dropY = startY + 38;
            int dropW = 162;
            int dropH = maxVisible * 20;

            extractor.fill(dropX, dropY, dropX + dropW, dropY + dropH, 0xFA141414);
            extractor.outline(dropX, dropY, dropW, dropH, 0xFF55FFFF);

            int startIdx = Math.max(0, Math.min(this.filteredItems.size() - maxVisible, this.searchScrollOffset));
            for (int i = 0; i < maxVisible; i++) {
                int itemIdx = startIdx + i;
                if (itemIdx >= this.filteredItems.size()) break;

                ItemEntry entry = this.filteredItems.get(itemIdx);
                int ry = dropY + i * 20;
                boolean isHover = mouseX >= dropX && mouseX < dropX + dropW && mouseY >= ry && mouseY < ry + 20;

                if (isHover) {
                    extractor.fill(dropX + 1, ry + 1, dropX + dropW - 1, ry + 19, 0xEE3A4B5C);
                }

                extractor.item(new ItemStack(entry.item()), dropX + 3, ry + 2);

                String name = entry.displayName();
                if (this.font.width(name) > 130) {
                    name = this.font.plainSubstrByWidth(name, 125) + "...";
                }
                extractor.text(this.font, Component.literal(name), dropX + 22, ry + 2, 0xFFFFFFFF, true);

                String id = entry.id();
                if (this.font.width(id) > 130) {
                    id = this.font.plainSubstrByWidth(id, 125) + "...";
                }
                extractor.text(this.font, Component.literal(id), dropX + 22, ry + 11, 0xFF888888, false);
            }
        } else {
            // Tooltip sobre cuadro de previsualización del ítem seleccionado
            if (mouseX >= inspX && mouseX < inspX + 40 && mouseY >= startY + 40 && mouseY < startY + 80) {
                ShopItemTrade sel = this.trades.get(this.selectedSlot);
                if (sel != null && !sel.getItem().isEmpty()) {
                    extractor.setTooltipForNextFrame(this.font, sel.getItem(), mouseX, mouseY);
                    return;
                }
            }

            // Tooltips sobre ranuras del grid de la tienda (8x4)
            int gridX = startX + 10;
            int gridY = startY + 20;
            int slotSize = 20;
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 8; c++) {
                    int idx = r * 8 + c;
                    int sx = gridX + c * slotSize;
                    int sy = gridY + r * slotSize;
                    if (mouseX >= sx && mouseX < sx + slotSize && mouseY >= sy && mouseY < sy + slotSize) {
                        ShopItemTrade t = this.trades.get(idx);
                        if (t != null && !t.getItem().isEmpty()) {
                            extractor.setTooltipForNextFrame(this.font, t.getItem(), mouseX, mouseY);
                            return;
                        }
                    }
                }
            }

            // Tooltips contextuales sobre ítems del inventario cuando no se busca
            int invStartX = startX + 10;
            int invStartY = startY + 120;
            Inventory playerInv = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.getInventory() : null;

            if (playerInv != null) {
                // Main inventory
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 9; c++) {
                        int invSlot = 9 + r * 9 + c;
                        int ix = invStartX + c * 18;
                        int iy = invStartY + r * 18;
                        if (mouseX >= ix && mouseX < ix + 18 && mouseY >= iy && mouseY < iy + 18) {
                            ItemStack stack = playerInv.getItem(invSlot);
                            if (!stack.isEmpty()) {
                                extractor.setTooltipForNextFrame(this.font, stack, mouseX, mouseY);
                                return;
                            }
                        }
                    }
                }
                // Hotbar
                int hotbarY = invStartY + 3 * 18 + 4;
                for (int c = 0; c < 9; c++) {
                    int invSlot = c;
                    int ix = invStartX + c * 18;
                    int iy = hotbarY;
                    if (mouseX >= ix && mouseX < ix + 18 && mouseY >= iy && mouseY < iy + 18) {
                        ItemStack stack = playerInv.getItem(invSlot);
                        if (!stack.isEmpty()) {
                            extractor.setTooltipForNextFrame(this.font, stack, mouseX, mouseY);
                            return;
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE || event.key() == 256) {
            if (!this.filteredItems.isEmpty()) {
                this.filteredItems = Collections.emptyList();
                this.searchScrollOffset = 0;
                if (this.searchBox != null) {
                    this.searchBox.setFocused(false);
                }
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int btn = event.button();
        boolean isLeft = (btn == InputConstants.MOUSE_BUTTON_LEFT || btn == 0);

        if (isLeft) {
            int mx = (int) event.x();
            int my = (int) event.y();

            int panelW = 380;
            int panelH = 236;
            int startX = (this.width - panelW) / 2;
            int startY = (this.height - panelH) / 2;
            int inspX = startX + 190;

            // 1. Clic dentro de la lista flotante de sugerencias tipo Select
            if (!this.filteredItems.isEmpty()) {
                int maxVisible = Math.min(7, this.filteredItems.size());
                int dropX = inspX + 18;
                int dropY = startY + 38;
                int dropW = 162;
                int dropH = maxVisible * 20;

                if (mx >= dropX && mx < dropX + dropW && my >= dropY && my < dropY + dropH) {
                    int clickedRow = (my - dropY) / 20;
                    int startIdx = Math.max(0, Math.min(this.filteredItems.size() - maxVisible, this.searchScrollOffset));
                    int itemIdx = startIdx + clickedRow;
                    if (itemIdx >= 0 && itemIdx < this.filteredItems.size()) {
                        ItemEntry chosen = this.filteredItems.get(itemIdx);
                        ShopItemTrade trade = this.trades.computeIfAbsent(this.selectedSlot, s -> new ShopItemTrade(s, ItemStack.EMPTY, 0, 0, false, 0, 0));
                        int count = trade.getItem().isEmpty() ? 1 : trade.getItem().getCount();
                        trade.setItem(new ItemStack(chosen.item(), count));

                        this.searchQuery = "";
                        this.filteredItems = Collections.emptyList();
                        this.searchScrollOffset = 0;
                        if (this.searchBox != null) this.searchBox.setValue("");

                        playClickSound();
                        rebuildEditorWidgets();
                        return true;
                    }
                } else {
                    // Clic fuera del desplegable de sugerencias
                    boolean overSearch = (mx >= inspX + 18 && mx <= inspX + 180 && my >= startY + 20 && my <= startY + 37);
                    if (!overSearch) {
                        this.filteredItems = Collections.emptyList();
                        this.searchScrollOffset = 0;
                    }
                }
            }

            // 2. Clic en el grid 8x4 de ranuras de la tienda
            int gridX = startX + 10;
            int gridY = startY + 20;
            int slotSize = 20;

            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 8; c++) {
                    int idx = r * 8 + c;
                    int sx = gridX + c * slotSize;
                    int sy = gridY + r * slotSize;

                    if (mx >= sx && mx < sx + slotSize && my >= sy && my < sy + slotSize) {
                        this.selectedSlot = idx;
                        this.filteredItems = Collections.emptyList();
                        this.searchScrollOffset = 0;
                        playClickSound();
                        rebuildEditorWidgets();
                        return true;
                    }
                }
            }

            // 3. Clic en las ranuras del inventario del jugador para seleccionar ítem
            int invStartX = startX + 10;
            int invStartY = startY + 120;
            Inventory playerInv = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.getInventory() : null;

            if (playerInv != null) {
                // Main inventory
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 9; c++) {
                        int invSlot = 9 + r * 9 + c;
                        int ix = invStartX + c * 18;
                        int iy = invStartY + r * 18;

                        if (mx >= ix && mx < ix + 18 && my >= iy && my < iy + 18) {
                            ItemStack stack = playerInv.getItem(invSlot);
                            if (!stack.isEmpty()) {
                                ShopItemTrade trade = this.trades.computeIfAbsent(this.selectedSlot, s -> new ShopItemTrade(s, ItemStack.EMPTY, 0, 0, false, 0, 0));
                                trade.setItem(stack.copy());
                                this.filteredItems = Collections.emptyList();
                                this.searchScrollOffset = 0;
                                playClickSound();
                                rebuildEditorWidgets();
                                return true;
                            }
                        }
                    }
                }
                // Hotbar
                int hotbarY = invStartY + 3 * 18 + 4;
                for (int c = 0; c < 9; c++) {
                    int invSlot = c;
                    int ix = invStartX + c * 18;
                    int iy = hotbarY;

                    if (mx >= ix && mx < ix + 18 && my >= iy && my < iy + 18) {
                        ItemStack stack = playerInv.getItem(invSlot);
                        if (!stack.isEmpty()) {
                            ShopItemTrade trade = this.trades.computeIfAbsent(this.selectedSlot, s -> new ShopItemTrade(s, ItemStack.EMPTY, 0, 0, false, 0, 0));
                            trade.setItem(stack.copy());
                            this.filteredItems = Collections.emptyList();
                            this.searchScrollOffset = 0;
                            playClickSound();
                            rebuildEditorWidgets();
                            return true;
                        }
                    }
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!this.filteredItems.isEmpty()) {
            int maxVisible = Math.min(7, this.filteredItems.size());
            int maxOffset = Math.max(0, this.filteredItems.size() - maxVisible);
            this.searchScrollOffset = Math.max(0, Math.min(maxOffset, this.searchScrollOffset - (int) Math.signum(verticalAmount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private void playClickSound() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.6f, 1.0f);
        }
    }

    @Override
    public void onClose() {
        if (this.parentScreen != null && this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parentScreen);
        } else {
            super.onClose();
        }
    }
}
