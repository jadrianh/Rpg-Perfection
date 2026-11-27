package com.rpg.client.ui.shop;

import com.mojang.blaze3d.platform.InputConstants;
import com.rpg.RpgPerfection;
import com.rpg.client.economy.ClientBankData;
import com.rpg.client.ui.tooltip.ActionPromptTooltipComponent;
import com.rpg.netcode.Payloads;
import com.rpg.shop.ShopItemTrade;
import com.rpg.shop.menu.ShopMenu;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ShopScreen extends AbstractContainerScreen<ShopMenu> {

    private static final Identifier TEXTURE_MENU = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/shop/menu.png"
    );
    private static final Identifier TEXTURE_BTN = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/shop/button.png"
    );
    private static final Identifier TEXTURE_BTN_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/shop/button_hover.png"
    );
    private static final Identifier TEXTURE_BTN_DISABLED = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/shop/button_disabled.png"
    );
    private static final Identifier TEXTURE_BTN_BLOCKED = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/shop/button_blocked.png"
    );

    private static final Identifier TEXTURE_LOCK = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/lock.png"
    );

    private static final Identifier TEXTURE_EXIT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/exit.png"
    );
    private static final Identifier TEXTURE_EXIT_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/exit_hover.png"
    );
    private static final Identifier TEXTURE_EXIT_PRESSED = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/exit_pressed.png"
    );

    private static final Identifier TEXTURE_INFO = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/info.png"
    );
    private static final Identifier TEXTURE_INFO_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/info_hover.png"
    );

    private static final Identifier TEXTURE_EMERALD = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/emerald.png"
    );
    private static final Identifier TEXTURE_EMERALD_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/emerald_hover.png"
    );

    // Dimensiones del encabezado
    private static final int EXIT_X = 8;
    private static final int EXIT_Y = 7;
    private static final int EXIT_W = 17;
    private static final int EXIT_H = 16;

    private static final int EMERALD_BOX_X = 98;
    private static final int EMERALD_BOX_Y = 7;
    private static final int EMERALD_BOX_W = 54;
    private static final int EMERALD_BOX_H = 15;

    private static final int INFO_X = 156;
    private static final int INFO_Y = 9;
    private static final int INFO_W = 8;
    private static final int INFO_H = 11;

    // Grid de la tienda (8 columnas x 4 filas = 32 ranuras)
    private static final int GRID_START_X = 8;
    private static final int GRID_START_Y = 28;
    private static final int GRID_COLS = 8;
    private static final int GRID_ROWS = 4;
    private static final int SLOT_SIZE = 20;

    private int pressedExit = -1;

    // Variables de control para compra/venta continua al mantener pulsado el ratón
    private int heldSlotIndex = -1;
    private int heldButton = -1;
    private int holdTicks = 0;
    private boolean dragStartedFromInventory = false;

    public ShopScreen(ShopMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, sanitizeTitle(title), 176, 196);
        this.titleLabelX = 28;
        this.titleLabelY = 10;
        this.inventoryLabelY = 1000; // Desactivar texto superpuesto de vanilla
    }

    private static Component sanitizeTitle(Component original) {
        if (original == null) return Component.literal("Tienda");
        String s = original.getString().trim();
        if (s.matches("(?i)^(tienda|shop)\\s*:\\s*.*$")) {
            return Component.literal("Tienda");
        }
        return original;
    }

    @Override
    protected void init() {
        super.init();
        ClientBankData.ensureRequested();
    }

    @Override
    public void containerTick() {
        super.containerTick();

        // Manejo de cadencia de compra/venta continua: 8 ticks de retardo inicial, 4 ticks por repetición
        if (this.heldSlotIndex >= 0 && this.heldButton >= 0) {
            this.holdTicks++;
            if (this.holdTicks >= 8 && (this.holdTicks - 8) % 4 == 0) {
                ShopItemTrade trade = this.menu.getTrade(this.heldSlotIndex);
                if (trade != null && !trade.getItem().isEmpty() && !this.menu.isSlotLocked(this.heldSlotIndex)) {
                    if (this.heldButton == 0 && trade.canBuy()) {
                        ItemStack carried = this.menu.getCarried();
                        if (!carried.isEmpty()) {
                            if (!ItemStack.isSameItemSameComponents(carried, trade.getItem()) || carried.getCount() >= carried.getMaxStackSize()) {
                                this.heldSlotIndex = -1;
                                this.heldButton = -1;
                                return;
                            }
                        }
                        long totalEmeralds = ClientBankData.getBalance() + countClientPhysicalEmeralds();
                        if (totalEmeralds >= trade.getBuyPrice()) {
                            ClientPlayNetworking.send(new Payloads.ShopBuyPayload(this.menu.getShopId(), this.heldSlotIndex));
                        }
                    } else if (this.heldButton == 1 && trade.canSell()) {
                        ItemStack carried = this.menu.getCarried();
                        if (!carried.isEmpty() && carried.is(trade.getItem().getItem())) {
                            ClientPlayNetworking.send(new Payloads.ShopSellPayload(this.menu.getShopId(), this.heldSlotIndex, false));
                        } else if (carried.isEmpty() && hasMatchingItemInInventory(trade.getItem().getItem())) {
                            ClientPlayNetworking.send(new Payloads.ShopSellPayload(this.menu.getShopId(), this.heldSlotIndex, false));
                        }
                    }
                }
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        extractor.fill(0, 0, this.width, this.height, 0x66000000);

        // Blit del marco principal 176x196
        extractor.blit(
            TEXTURE_MENU,
            this.leftPos,
            this.topPos,
            this.leftPos + this.imageWidth,
            this.topPos + this.imageHeight,
            0.0f,
            176.0f / 256.0f,
            0.0f,
            196.0f / 256.0f
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        // 1. Renderizar contenidos base del contenedor (slots del inventario del jugador)
        this.extractContents(extractor, mouseX, mouseY, partialTick);

        List<ClientTooltipComponent> activeTooltip = null;
        long bankBalance = ClientBankData.getBalance();
        int physicalEmeralds = countClientPhysicalEmeralds();
        long totalAvailableEmeralds = bankBalance + physicalEmeralds;

        // 1. Botón Salir (8, 7)
        int ex = this.leftPos + EXIT_X;
        int ey = this.topPos + EXIT_Y;
        boolean exitHovered = mouseX >= ex && mouseX < ex + EXIT_W && mouseY >= ey && mouseY < ey + EXIT_H;
        Identifier exitTex = (this.pressedExit == 0)
            ? TEXTURE_EXIT_PRESSED
            : (exitHovered ? TEXTURE_EXIT_HOVER : TEXTURE_EXIT);
        extractor.blit(exitTex, ex, ey, ex + EXIT_W, ey + EXIT_H, 0.0f, 1.0f, 0.0f, 1.0f);

        if (exitHovered) {
            activeTooltip = List.of(
                ClientTooltipComponent.create(Component.literal("§c§lCerrar").getVisualOrderText()),
                ActionPromptTooltipComponent.leftClick("Salir de la tienda")
            );
        }

        // 2. Contador de Esmeraldas en Encabezado (98, 7)
        int emx = this.leftPos + EMERALD_BOX_X;
        int emy = this.topPos + EMERALD_BOX_Y;
        boolean emeraldHovered = mouseX >= emx && mouseX < emx + EMERALD_BOX_W && mouseY >= emy && mouseY < emy + EMERALD_BOX_H;

        Identifier emTex = emeraldHovered ? TEXTURE_EMERALD_HOVER : TEXTURE_EMERALD;
        extractor.blit(emTex, emx + 2, emy, emx + 17, emy + 15, 0.0f, 1.0f, 0.0f, 1.0f);

        String compactEmeralds = ClientBankData.formatCompact(bankBalance);
        extractor.text(this.font, Component.literal(compactEmeralds), emx + 19, emy + 4, 0xFFE0E0E0, true);

        if (emeraldHovered && activeTooltip == null) {
            activeTooltip = List.of(
                ClientTooltipComponent.create(Component.literal("§a§lBóveda de Esmeraldas").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7Saldo en banco: §f" + ClientBankData.formatFull(bankBalance) + " §aesmeraldas").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7En inventario: §f" + physicalEmeralds + " §aesmeraldas").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§8Las compras priorizan tu banco.").getVisualOrderText())
            );
        }

        // 3. Botón Info (156, 9)
        int ix = this.leftPos + INFO_X;
        int iy = this.topPos + INFO_Y;
        boolean infoHovered = mouseX >= ix && mouseX < ix + INFO_W && mouseY >= iy && mouseY < iy + INFO_H;
        Identifier infoTex = infoHovered ? TEXTURE_INFO_HOVER : TEXTURE_INFO;
        extractor.blit(infoTex, ix, iy, ix + INFO_W, iy + INFO_H, 0.0f, 1.0f, 0.0f, 1.0f);

        if (infoHovered && activeTooltip == null) {
            activeTooltip = List.of(
                ClientTooltipComponent.create(Component.literal("§6§lComercio del Reino").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7Guía de interacción con el ratón:").getVisualOrderText()),
                ActionPromptTooltipComponent.leftClick("Comprar 1 unidad"),
                ActionPromptTooltipComponent.leftClick("Mantener: Compra continua"),
                ActionPromptTooltipComponent.rightClick("Vender 1 unidad"),
                ActionPromptTooltipComponent.rightClick("Mantener: Venta continua"),
                ActionPromptTooltipComponent.rightClickShift("Vender todo del inventario"),
                ClientTooltipComponent.create(Component.literal("§e• Clic en Bloqueado: §7Pagar para desbloquear").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§8(Prioriza esmeraldas de tu banco)").getVisualOrderText())
            );
        }

        // 4. Grid de Ranuras de la Tienda (8x4 = 32 slots)
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int slotIdx = row * GRID_COLS + col;
                int sx = this.leftPos + GRID_START_X + col * SLOT_SIZE;
                int sy = this.topPos + GRID_START_Y + row * SLOT_SIZE;
                boolean isHovered = mouseX >= sx && mouseX < sx + SLOT_SIZE && mouseY >= sy && mouseY < sy + SLOT_SIZE;

                ShopItemTrade trade = this.menu.getTrade(slotIdx);
                // Observación 1: Sólo mostrar slots que tengan items asignados
                if (trade == null || trade.getItem().isEmpty()) {
                    continue;
                }

                boolean isLocked = this.menu.isSlotLocked(slotIdx);

                // Determinar el estado visual del botón según fondos y bloqueo
                Identifier btnTex;
                if (isLocked) {
                    btnTex = TEXTURE_BTN_BLOCKED;
                } else if (trade.canBuy() && totalAvailableEmeralds < trade.getBuyPrice()) {
                    btnTex = TEXTURE_BTN_DISABLED;
                } else if (isHovered) {
                    btnTex = TEXTURE_BTN_HOVER;
                } else {
                    btnTex = TEXTURE_BTN;
                }

                // Renderizar fondo del botón de la ranura
                extractor.blit(btnTex, sx, sy, sx + SLOT_SIZE, sy + SLOT_SIZE, 0.0f, 1.0f, 0.0f, 1.0f);

                // Dibujar el ítem asignado a esta ranura
                ItemStack itemStack = trade.getItem();
                extractor.item(itemStack, sx + 2, sy + 2);
                if (itemStack.getCount() > 1) {
                    extractor.itemDecorations(this.font, itemStack, sx + 2, sy + 2);
                }

                // Observación 4: Renderizar tinte y candado ENCIMA del ítem en una nueva capa
                if (isLocked) {
                    extractor.nextStratum();
                    extractor.fill(sx + 2, sy + 2, sx + 18, sy + 18, 0x881A0505);
                    extractor.blit(TEXTURE_LOCK, sx + 5, sy + 5, sx + 14, sy + 14, 0.0f, 1.0f, 0.0f, 1.0f);
                }

                // Tooltip rico para el ítem del comercio al posar el cursor
                if (isHovered && activeTooltip == null) {
                    List<ClientTooltipComponent> tooltipLines = new ArrayList<>();

                    // Líneas vanilla del ítem
                    List<Component> vanillaLines = Screen.getTooltipFromItem(this.minecraft, itemStack);
                    for (Component line : vanillaLines) {
                        tooltipLines.add(ClientTooltipComponent.create(line.getVisualOrderText()));
                    }

                    // Separador
                    tooltipLines.add(ClientTooltipComponent.create(Component.literal(" ").getVisualOrderText()));

                    if (isLocked) {
                        tooltipLines.add(ClientTooltipComponent.create(Component.literal("§c§lCOMERCIO BLOQUEADO").getVisualOrderText()));
                        tooltipLines.add(ClientTooltipComponent.create(Component.literal("§7Requisitos para desbloquear:").getVisualOrderText()));

                        if (trade.getUnlockEmeralds() > 0) {
                            boolean hasEm = totalAvailableEmeralds >= trade.getUnlockEmeralds();
                            String color = hasEm ? "§a" : "§c";
                            tooltipLines.add(ClientTooltipComponent.create(Component.literal(color + "• " + trade.getUnlockEmeralds() + " Esmeraldas").getVisualOrderText()));
                        }

                        if (trade.getUnlockXpLevels() > 0) {
                            int playerLvl = (this.minecraft.player != null) ? this.minecraft.player.experienceLevel : 0;
                            boolean hasXp = playerLvl >= trade.getUnlockXpLevels();
                            String color = hasXp ? "§a" : "§c";
                            tooltipLines.add(ClientTooltipComponent.create(Component.literal(color + "• " + trade.getUnlockXpLevels() + " Niveles de Experiencia").getVisualOrderText()));
                        }

                        tooltipLines.add(ActionPromptTooltipComponent.leftClick("Desbloquear comercio"));
                    } else {
                        if (trade.canBuy()) {
                            boolean canAfford = totalAvailableEmeralds >= trade.getBuyPrice();
                            String color = canAfford ? "§a" : "§c";
                            tooltipLines.add(ClientTooltipComponent.create(Component.literal("§7Precio de compra: " + color + trade.getBuyPrice() + " §7esmeraldas").getVisualOrderText()));
                        }
                        if (trade.canSell()) {
                            tooltipLines.add(ClientTooltipComponent.create(Component.literal("§7Precio de venta: §a" + trade.getSellPrice() + " §7esmeraldas").getVisualOrderText()));
                        }

                        ItemStack carried = this.menu.getCarried();
                        if (!carried.isEmpty() && carried.is(trade.getItem().getItem())) {
                            if (trade.canBuy()) {
                                tooltipLines.add(ActionPromptTooltipComponent.leftClick("Comprar más al ratón"));
                            }
                            if (trade.canSell()) {
                                tooltipLines.add(ActionPromptTooltipComponent.rightClick("Vender 1 del ratón"));
                                tooltipLines.add(ActionPromptTooltipComponent.rightClickShift("Vender todo del ratón"));
                            }
                        } else {
                            if (trade.canBuy()) {
                                tooltipLines.add(ActionPromptTooltipComponent.leftClick("Comprar al ratón"));
                            }
                            if (trade.canSell()) {
                                tooltipLines.add(ActionPromptTooltipComponent.rightClick("Vender 1"));
                                tooltipLines.add(ActionPromptTooltipComponent.rightClickShift("Vender todo"));
                            }
                        }
                    }

                    activeTooltip = tooltipLines;
                }
            }
        }

        // 5. Renderizar el ítem sostenido en el ratón (carried stack) en un estrato superior,
        // garantizando que SIEMPRE aparezca al frente de las ranuras de compra/venta de la tienda
        extractor.nextStratum();
        this.extractCarriedItem(extractor, mouseX, mouseY);

        // 6. Renderizado de tooltips en el estrato más alto
        if (activeTooltip != null && this.hoveredSlot == null) {
            extractor.nextStratum();
            extractor.tooltip(this.font, activeTooltip, mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null, false);
        } else {
            this.extractTooltip(extractor, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int btn = event.button();
        boolean isLeft = (btn == InputConstants.MOUSE_BUTTON_LEFT || btn == 0);
        boolean isRight = (btn == InputConstants.MOUSE_BUTTON_RIGHT);

        int mx = (int) event.x();
        int my = (int) event.y();

        this.dragStartedFromInventory = (my >= this.topPos + 114);

        if (isLeft) {
            // 1. Clic en Salir
            int ex = this.leftPos + EXIT_X;
            int ey = this.topPos + EXIT_Y;
            if (mx >= ex && mx < ex + EXIT_W && my >= ey && my < ey + EXIT_H) {
                this.pressedExit = 0;
                playClickSound();
                this.onClose();
                return true;
            }

            // 2. Clic en Info
            int ix = this.leftPos + INFO_X;
            int iy = this.topPos + INFO_Y;
            if (mx >= ix && mx < ix + INFO_W && my >= iy && my < iy + INFO_H) {
                playClickSound();
                return true;
            }

            // 3. Clic izquierdo en ranuras de la tienda (Comprar al ratón estilo creativo)
            for (int row = 0; row < GRID_ROWS; row++) {
                for (int col = 0; col < GRID_COLS; col++) {
                    int slotIdx = row * GRID_COLS + col;
                    int sx = this.leftPos + GRID_START_X + col * SLOT_SIZE;
                    int sy = this.topPos + GRID_START_Y + row * SLOT_SIZE;

                    if (mx >= sx && mx < sx + SLOT_SIZE && my >= sy && my < sy + SLOT_SIZE) {
                        ShopItemTrade trade = this.menu.getTrade(slotIdx);
                        if (trade == null || trade.getItem().isEmpty()) continue; // Omitir ranuras vacías

                        if (this.menu.isSlotLocked(slotIdx)) {
                            // Pagar para desbloquear
                            playClickSound();
                            ClientPlayNetworking.send(new Payloads.ShopUnlockPayload(this.menu.getShopId(), slotIdx));
                            return true;
                        }

                        // Comprar al ratón estilo creativo
                        if (trade.canBuy()) {
                            ItemStack carried = this.menu.getCarried();
                            if (!carried.isEmpty()) {
                                if (!ItemStack.isSameItemSameComponents(carried, trade.getItem()) || carried.getCount() >= carried.getMaxStackSize()) {
                                    return true; // Cursor ocupado con otro ítem o lleno
                                }
                            }
                            playClickSound();
                            ClientPlayNetworking.send(new Payloads.ShopBuyPayload(this.menu.getShopId(), slotIdx));
                            this.heldSlotIndex = slotIdx;
                            this.heldButton = 0;
                            this.holdTicks = 0;
                            return true;
                        }
                    }
                }
            }
        } else if (isRight) {
            // Clic derecho en ranuras de la tienda (Vender)
            for (int row = 0; row < GRID_ROWS; row++) {
                for (int col = 0; col < GRID_COLS; col++) {
                    int slotIdx = row * GRID_COLS + col;
                    int sx = this.leftPos + GRID_START_X + col * SLOT_SIZE;
                    int sy = this.topPos + GRID_START_Y + row * SLOT_SIZE;

                    if (mx >= sx && mx < sx + SLOT_SIZE && my >= sy && my < sy + SLOT_SIZE) {
                        ShopItemTrade trade = this.menu.getTrade(slotIdx);
                        if (trade == null || trade.getItem().isEmpty() || this.menu.isSlotLocked(slotIdx) || !trade.canSell()) continue;

                        ItemStack carried = this.menu.getCarried();
                        if (!carried.isEmpty()) {
                            if (carried.is(trade.getItem().getItem())) {
                                // Vender del ítem que tiene en el ratón
                                boolean shift = event.hasShiftDown();
                                playClickSound();
                                ClientPlayNetworking.send(new Payloads.ShopSellPayload(this.menu.getShopId(), slotIdx, shift));
                                if (!shift) {
                                    this.heldSlotIndex = slotIdx;
                                    this.heldButton = 1;
                                    this.holdTicks = 0;
                                }
                                return true;
                            }
                            return true; // Cursor tiene otro ítem diferente
                        }

                        // Vender directamente desde el inventario del jugador
                        boolean shift = event.hasShiftDown();
                        playClickSound();
                        ClientPlayNetworking.send(new Payloads.ShopSellPayload(this.menu.getShopId(), slotIdx, shift));

                        if (!shift) {
                            this.heldSlotIndex = slotIdx;
                            this.heldButton = 1;
                            this.holdTicks = 0;
                        }
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        int mx = (int) event.x();
        int my = (int) event.y();

        // Solo se permite vender al soltar si el arrastre INICIÓ en el inventario y no fue compra en la tienda
        if (this.dragStartedFromInventory && this.heldSlotIndex < 0) {
            ItemStack carried = this.menu.getCarried();
            if (!carried.isEmpty()) {
                for (int row = 0; row < GRID_ROWS; row++) {
                    for (int col = 0; col < GRID_COLS; col++) {
                        int slotIdx = row * GRID_COLS + col;
                        int sx = this.leftPos + GRID_START_X + col * SLOT_SIZE;
                        int sy = this.topPos + GRID_START_Y + row * SLOT_SIZE;

                        if (mx >= sx && mx < sx + SLOT_SIZE && my >= sy && my < sy + SLOT_SIZE) {
                            ShopItemTrade trade = this.menu.getTrade(slotIdx);
                            if (trade != null && !trade.getItem().isEmpty() && !this.menu.isSlotLocked(slotIdx) && trade.canSell()) {
                                if (carried.is(trade.getItem().getItem())) {
                                    playClickSound();
                                    ClientPlayNetworking.send(new Payloads.ShopSellPayload(this.menu.getShopId(), slotIdx, true));
                                    this.pressedExit = -1;
                                    this.heldSlotIndex = -1;
                                    this.heldButton = -1;
                                    this.holdTicks = 0;
                                    this.dragStartedFromInventory = false;
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }

        this.dragStartedFromInventory = false;
        this.pressedExit = -1;
        this.heldSlotIndex = -1;
        this.heldButton = -1;
        this.holdTicks = 0;
        return super.mouseReleased(event);
    }

    private int countClientPhysicalEmeralds() {
        if (this.minecraft == null || this.minecraft.player == null) return 0;
        var inv = this.minecraft.player.getInventory();
        int total = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(Items.EMERALD)) {
                total += s.getCount();
            } else if (s.is(Items.EMERALD_BLOCK)) {
                total += s.getCount() * 9;
            }
        }
        return total;
    }

    private boolean hasMatchingItemInInventory(Item targetItem) {
        if (this.minecraft == null || this.minecraft.player == null) return false;
        var inv = this.minecraft.player.getInventory();
        for (int i = 0; i < 36; i++) {
            if (inv.getItem(i).is(targetItem)) {
                return true;
            }
        }
        return false;
    }

    private void playClickSound() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.6f, 1.0f);
        }
    }
}
