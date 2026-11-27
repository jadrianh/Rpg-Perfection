package com.rpg.client.ui.backpack;

import com.rpg.RpgPerfection;
import com.rpg.cosmetics.backpack.BackpackCosmetics;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.mutable.MutableInt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BackpackCustomiseScreen extends Screen {

    private static final Identifier BACKPACK_BACKGROUND = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/background");
    private static final Identifier LABEL_BACKGROUND = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/label");
    private static final Identifier CHECKERS = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/checkers");
    private static final Identifier ROUNDED_BOX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/rounded_box");
    private static final Identifier ARROW_LEFT = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/arrow_left");

    private static final Component SAVE = Component.translatable("gui.rpg-perfection.backpack.equip");
    private static final Component BACK_TO_INVENTORY = Component.translatable("gui.rpg-perfection.backpack.close");

    private static final int WINDOW_WIDTH = 260;
    private static final int WINDOW_HEIGHT = 174;
    private static final int VISIBLE_ITEMS = 5;
    private static final int ITEM_ROW_HEIGHT = 26;
    private static final int ITEM_LIST_LEFT = 96;
    private static final int ITEM_LIST_TOP = 30;
    private static final int ITEM_LIST_WIDTH = 133;
    private static final int ITEM_LIST_HEIGHT = 129;

    private final Identifier initialCosmetic;
    private Identifier selectedCosmetic;
    private final Set<Identifier> unlockedCosmetics = new HashSet<>();
    private final Map<Identifier, Integer> progressMap = new HashMap<>();

    private int windowLeft;
    private int windowTop;

    private PlayerDisplay playerDisplay;
    private ScrollBar scrollBar;
    private BackpackButton saveButton;
    private BackpackButton backButton;

    private final MutableInt scroll = new MutableInt(0);
    private final List<BackpackModelItem> items = new ArrayList<>();
    private int tickCount = 0;

    public BackpackCustomiseScreen(Identifier initialCosmetic, List<Identifier> unlocked, Map<Identifier, Integer> progress) {
        super(Component.translatable("gui.rpg-perfection.backpack.wardrobe_title"));
        this.initialCosmetic = BackpackCosmetics.normalize(initialCosmetic);
        this.selectedCosmetic = this.initialCosmetic;

        if (unlocked != null) {
            for (Identifier id : unlocked) {
                this.unlockedCosmetics.add(BackpackCosmetics.normalize(id));
            }
        }
        this.unlockedCosmetics.addAll(BackpackCosmetics.DEFAULT_UNLOCKED);

        if (progress != null) {
            for (Map.Entry<Identifier, Integer> entry : progress.entrySet()) {
                this.progressMap.put(BackpackCosmetics.normalize(entry.getKey()), entry.getValue());
            }
        }

        this.rebuildItemsList();

        // Auto-scroll para enfocar el cosmético equipado actualmente
        int idx = -1;
        for (int i = 0; i < this.items.size(); i++) {
            if (this.items.get(i).getCosmeticId().equals(this.selectedCosmetic)) {
                idx = i;
                break;
            }
        }
        if (idx >= 0) {
            int maxScroll = Math.max(0, this.items.size() - VISIBLE_ITEMS);
            double ratio = maxScroll > 0 ? (double) Math.min(idx, maxScroll) / maxScroll : 0.0;
            this.scroll.setValue((int) Math.round(ratio * (130 - 15)));
        }
    }

    public BackpackCustomiseScreen(Identifier initialCosmetic, List<Identifier> unlocked) {
        this(initialCosmetic, unlocked, Collections.emptyMap());
    }

    public BackpackCustomiseScreen(Identifier initialCosmetic) {
        this(initialCosmetic, Collections.emptyList(), Collections.emptyMap());
    }

    private void rebuildItemsList() {
        this.items.clear();
        for (Identifier id : BackpackCosmetics.ALL) {
            int prog = this.progressMap.getOrDefault(id, 0);
            this.items.add(new BackpackModelItem(id, prog));
        }

        // Ordenar: primero los cosméticos desbloqueados alfabéticamente, luego los bloqueados alfabéticamente
        this.items.sort((a, b) -> {
            boolean aUnlocked = isCosmeticUnlocked(a.getCosmeticId());
            boolean bUnlocked = isCosmeticUnlocked(b.getCosmeticId());
            if (aUnlocked != bUnlocked) {
                return aUnlocked ? -1 : 1;
            }
            return a.getLabel().getString().compareToIgnoreCase(b.getLabel().getString());
        });
    }

    public Identifier getSelectedCosmetic() {
        return this.selectedCosmetic;
    }

    public boolean isCosmeticUnlocked(Identifier cosmetic) {
        if (this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative()) {
            return true;
        }
        Identifier norm = BackpackCosmetics.normalize(cosmetic);
        if (BackpackCosmetics.isDefaultUnlocked(norm)) {
            return true;
        }
        return this.unlockedCosmetics.contains(norm);
    }

    @Override
    protected void init() {
        super.init();

        this.windowLeft = (this.width - WINDOW_WIDTH) / 2;
        this.windowTop = (this.height - WINDOW_HEIGHT) / 2;
        int contentHeight = WINDOW_HEIGHT - 27 - 13;

        // 1. Maniquí 3D interactivo del jugador
        this.playerDisplay = this.addRenderableWidget(
            new PlayerDisplay(
                this.minecraft.player,
                this.windowLeft + 10,
                this.windowTop + 27,
                80,
                contentHeight - 1 - 20,
                () -> this.selectedCosmetic
            )
        );

        // 2. Botón Guardar / Equipar (madera temática)
        this.saveButton = this.addRenderableWidget(
            new BackpackButton(
                this.windowLeft + 10,
                this.playerDisplay.getY() + this.playerDisplay.getHeight() + 1,
                80,
                20,
                SAVE,
                btn -> {
                    if (isCosmeticUnlocked(this.selectedCosmetic)) {
                        ClientPlayNetworking.send(new Payloads.SelectBackpackCosmeticPayload(this.selectedCosmetic));
                        this.onClose();
                    }
                }
            )
        );

        // 3. Barra de Scroll estilizada
        this.scrollBar = this.addRenderableWidget(
            new ScrollBar(
                this.windowLeft + WINDOW_WIDTH - 24,
                this.windowTop + 29,
                contentHeight - 4,
                this.scroll
            )
        );
        this.scrollBar.active = this.items.size() > VISIBLE_ITEMS;

        // 4. Botón Atrás (flecha a la izquierda)
        this.backButton = this.addRenderableWidget(
            new BackpackButton(
                this.windowLeft - 20,
                this.windowTop + (WINDOW_HEIGHT - 17 - 20) / 2 + 17,
                16,
                16,
                null,
                btn -> this.onClose()
            ).setIcon(ARROW_LEFT, 4, 6)
        );

        this.updateButtons();
    }

    private void updateButtons() {
        if (this.saveButton != null) {
            boolean unlocked = isCosmeticUnlocked(this.selectedCosmetic);
            boolean changed = !this.selectedCosmetic.equals(this.initialCosmetic);
            this.saveButton.active = unlocked && changed;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        this.tickCount++;
        if (this.playerDisplay != null) {
            this.playerDisplay.tick();
        }
        this.updateButtons();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        // Atenuado suave del mundo
        super.extractTransparentBackground(extractor);

        // Ventana de madera, insignias superiores y damero
        this.extractBackgroundWindow(extractor, this.windowLeft, this.windowTop, WINDOW_WIDTH, WINDOW_HEIGHT);

        // Fondo de la barra de scroll (rounded_box)
        int scrollBarBgX = this.scrollBar.getX() - 2;
        int scrollBarBgY = this.scrollBar.getY() - 2;
        int scrollBarBgWidth = this.scrollBar.getWidth() + 4;
        int scrollBarBgHeight = this.scrollBar.getHeight() + 4;
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, ROUNDED_BOX, scrollBarBgX, scrollBarBgY, scrollBarBgWidth, scrollBarBgHeight);

        // Fondo del área de cosméticos (rounded_box)
        int itemBgX = this.playerDisplay.getX() + this.playerDisplay.getWidth() + 3;
        int itemBgWidth = this.scrollBar.getX() - 2 - 2 - itemBgX;
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, ROUNDED_BOX, itemBgX, this.windowTop + 27, itemBgWidth, scrollBarBgHeight);

        // Tooltip del botón de retroceso
        if (this.backButton.isHovered()) {
            extractor.setComponentTooltipForNextFrame(this.font, List.of(BACK_TO_INVENTORY), mouseX, mouseY);
        }
    }

    private void extractBackgroundWindow(GuiGraphicsExtractor extractor, int x, int y, int width, int height) {
        // 1. Badge superior para el título
        int titleWidth = this.font.width(this.title);
        int labelWidth = 20 + titleWidth + 20;
        int labelX = x + (WINDOW_WIDTH - labelWidth) / 2;
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, LABEL_BACKGROUND, labelX, y, labelWidth, 21);

        // 2. Damero decorativo a los lados del título
        int titleX = x + (WINDOW_WIDTH - titleWidth) / 2;
        int checkersX = labelX + 5;
        int checkersWidth = titleX - checkersX - 2;
        if (checkersWidth > 0) {
            extractor.blitSprite(RenderPipelines.GUI_TEXTURED, CHECKERS, checkersX, y + 7, checkersWidth, 5);
            extractor.blitSprite(RenderPipelines.GUI_TEXTURED, CHECKERS, titleX + titleWidth + 1, y + 7, checkersWidth, 5);
        }

        // 3. Panel de soporte detrás del botón Atrás
        int backPanelX = this.backButton.getX() - 6;
        int backPanelY = this.backButton.getY() - 5;
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, LABEL_BACKGROUND, backPanelX, backPanelY, 50, 26);

        // 4. Fondo principal de la mochila (9-slice)
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, BACKPACK_BACKGROUND, x, y + 17, width, height - 17);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        // 1. Renderizar widgets base (PlayerDisplay, ScrollBar, SaveButton, BackButton)
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);

        // 2. Extraer primer plano (título centrado e ítems scissoreados)
        this.extractForeground(extractor, mouseX, mouseY, partialTick);
    }

    private void extractForeground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        // 1. Título centrado en la marquesina de madera
        int titleWidth = this.font.width(this.title);
        int titleX = this.windowLeft + (WINDOW_WIDTH - titleWidth) / 2;
        extractor.text(this.font, this.title, titleX, this.windowTop + 6, 0xFF3E2723, false);

        // 2. Renderizado de ítems visibles
        int maxScrollIndex = Math.max(0, this.items.size() - VISIBLE_ITEMS);
        int startIndex = (int) Math.round(maxScrollIndex * this.scrollBar.getScroll(mouseY));
        startIndex = Mth.clamp(startIndex, 0, maxScrollIndex);

        BackpackModelItem hoveredItem = null;
        int hoveredItemX = 0;
        int hoveredItemY = 0;

        for (int i = startIndex; i < this.items.size() && i < startIndex + VISIBLE_ITEMS; i++) {
            int itemX = this.windowLeft + ITEM_LIST_LEFT;
            int itemY = this.windowTop + ITEM_LIST_TOP + (i - startIndex) * ITEM_ROW_HEIGHT;

            extractor.enableScissor(itemX, itemY, itemX + ITEM_LIST_WIDTH, itemY + BackpackModelItem.ITEM_HEIGHT);

            BackpackModelItem item = this.items.get(i);
            boolean isSelected = item.getCosmeticId().equals(this.selectedCosmetic);
            boolean isUnlocked = this.isCosmeticUnlocked(item.getCosmeticId());

            item.extract(extractor, itemX, itemY, mouseX, mouseY, partialTick, this.minecraft, isSelected, isUnlocked);
            extractor.disableScissor();

            if (PlayerDisplay.isPointInArea(mouseX, mouseY, itemX, itemY, ITEM_LIST_WIDTH, BackpackModelItem.ITEM_HEIGHT)) {
                hoveredItem = item;
                hoveredItemX = itemX;
                hoveredItemY = itemY;
            }
        }

        // 3. Tooltip sobre el ítem enfocado
        if (hoveredItem != null) {
            boolean isSelected = hoveredItem.getCosmeticId().equals(this.selectedCosmetic);
            boolean isUnlocked = this.isCosmeticUnlocked(hoveredItem.getCosmeticId());
            hoveredItem.onMouseHover(extractor, this.minecraft, hoveredItemX, hoveredItemY, mouseX, mouseY, isUnlocked, isSelected);
        }
    }

    private int getHoveredIndex(int mouseX, int mouseY) {
        if (PlayerDisplay.isPointInArea(mouseX, mouseY, this.windowLeft + ITEM_LIST_LEFT, this.windowTop + ITEM_LIST_TOP, ITEM_LIST_WIDTH, ITEM_LIST_HEIGHT)) {
            int maxScrollIndex = Math.max(0, this.items.size() - VISIBLE_ITEMS);
            int startIndex = (int) Math.round(maxScrollIndex * this.scrollBar.getScroll(mouseY));
            startIndex = Mth.clamp(startIndex, 0, maxScrollIndex);
            int offsetIndex = (mouseY - this.windowTop - ITEM_LIST_TOP) / ITEM_ROW_HEIGHT;
            int hoveredIndex = startIndex + offsetIndex;
            if (hoveredIndex >= 0 && hoveredIndex < this.items.size()) {
                return hoveredIndex;
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int mx = (int) event.x();
        int my = (int) event.y();

        // 1. Clic en los cosméticos de la lista
        if (PlayerDisplay.isPointInArea(mx, my, this.windowLeft + ITEM_LIST_LEFT, this.windowTop + ITEM_LIST_TOP, ITEM_LIST_WIDTH, ITEM_LIST_HEIGHT)) {
            int hoveredIndex = this.getHoveredIndex(mx, my);
            if (hoveredIndex != -1) {
                BackpackModelItem item = this.items.get(hoveredIndex);
                boolean unlocked = this.isCosmeticUnlocked(item.getCosmeticId());
                if (item.onMouseClicked(event, this.minecraft, unlocked)) {
                    this.selectedCosmetic = item.getCosmeticId();
                    this.updateButtons();
                    return true;
                }
            }
        }

        // 2. Delegar a widgets (PlayerDisplay, ScrollBar, SaveButton, BackButton)
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!this.scrollBar.isGrabbed() && PlayerDisplay.isPointInArea((int) mouseX, (int) mouseY, this.windowLeft + ITEM_LIST_LEFT, this.windowTop + ITEM_LIST_TOP, ITEM_LIST_WIDTH, ITEM_LIST_HEIGHT)) {
            int maxScrollIndex = Math.max(0, this.items.size() - VISIBLE_ITEMS);
            if (maxScrollIndex > 0) {
                double scrollNormal = this.scrollBar.getScroll((int) mouseY);
                int currentIndex = (int) Math.round(maxScrollIndex * scrollNormal);
                int nextIndex = Mth.clamp(currentIndex - (int) Math.signum(verticalAmount), 0, maxScrollIndex);
                double amount = (double) nextIndex / maxScrollIndex;
                this.scrollBar.scrollTo(amount);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (this.playerDisplay != null && this.playerDisplay.isGrabbed()) {
            return this.playerDisplay.mouseDragged(event, deltaX, deltaY);
        }
        if (this.scrollBar != null && this.scrollBar.isGrabbed()) {
            return this.scrollBar.mouseDragged(event, deltaX, deltaY);
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.playerDisplay != null && this.playerDisplay.isGrabbed()) {
            this.playerDisplay.mouseReleased(event);
        }
        if (this.scrollBar != null && this.scrollBar.isGrabbed()) {
            this.scrollBar.mouseReleased(event);
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) {
            return true;
        }
        if (this.minecraft != null && this.minecraft.options.keyInventory.matches(event)) {
            this.onClose();
            return true;
        }
        return false;
    }
}
