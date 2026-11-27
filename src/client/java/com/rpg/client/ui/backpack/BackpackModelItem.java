package com.rpg.client.ui.backpack;

import com.rpg.RpgPerfection;
import com.rpg.cosmetics.backpack.BackpackCosmetics;
import com.rpg.cosmetics.backpack.BackpackUnlockTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class BackpackModelItem {

    private static final Identifier LIST_ITEM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/list_item");
    private static final Identifier LIST_ITEM_FOCUSED = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/list_item_focused");
    private static final Identifier LIST_ITEM_SELECTED = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/list_item_selected");
    private static final Identifier LIST_ITEM_LOCKED = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/list_item_locked");
    private static final Identifier ICON_LOCK = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/lock");
    private static final Identifier UNLOCK_PROGRESS_BAR = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/unlock_progress_bar");
    private static final Identifier UNLOCK_PROGRESS_BAR_INNER = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/unlock_progress_bar_inner");

    public static final int ITEM_WIDTH = 133;
    public static final int ITEM_HEIGHT = 24;

    private final Identifier cosmeticId;
    private final Component label;
    private final int currentProgress;
    private final double completionProgress;

    public BackpackModelItem(Identifier cosmeticId, int currentProgress) {
        this.cosmeticId = BackpackCosmetics.normalize(cosmeticId);
        this.label = BackpackCosmetics.getDisplayName(this.cosmeticId);
        this.currentProgress = currentProgress;
        this.completionProgress = BackpackUnlockTracker.getProgressRatio(this.cosmeticId, currentProgress);
    }

    public Identifier getCosmeticId() {
        return this.cosmeticId;
    }

    public Component getLabel() {
        return this.label;
    }

    public void extract(GuiGraphicsExtractor extractor, int x, int y, int mouseX, int mouseY, float partialTick, Minecraft mc, boolean isSelected, boolean isUnlocked) {
        boolean isHovered = PlayerDisplay.isPointInArea(mouseX, mouseY, x, y, ITEM_WIDTH, ITEM_HEIGHT);

        Identifier itemTexture;
        if (isSelected) {
            itemTexture = LIST_ITEM_SELECTED;
        } else if (!isUnlocked) {
            itemTexture = LIST_ITEM_LOCKED;
        } else if (isHovered) {
            itemTexture = LIST_ITEM_FOCUSED;
        } else {
            itemTexture = LIST_ITEM;
        }

        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, itemTexture, x, y, ITEM_WIDTH, ITEM_HEIGHT);

        // 1. Icono de la mochila en el extremo izquierdo
        ItemStack iconStack = BackpackCosmetics.getIconStack(this.cosmeticId);
        extractor.item(iconStack, x + 4, y + 4);

        // 2. Si está bloqueada, barra de progreso y candado
        if (!isUnlocked) {
            int progressBarX = x + 24;
            int progressBarY = y + ITEM_HEIGHT - 5 - 4;
            extractor.blitSprite(RenderPipelines.GUI_TEXTURED, UNLOCK_PROGRESS_BAR, progressBarX, progressBarY, 89, 5);

            int progressWidth = (int) Math.round(87.0 * this.completionProgress);
            if (progressWidth > 0) {
                extractor.blitSprite(RenderPipelines.GUI_TEXTURED, UNLOCK_PROGRESS_BAR_INNER, progressBarX + 1, progressBarY + 1, progressWidth, 3);
            }

            extractor.blitSprite(RenderPipelines.GUI_TEXTURED, ICON_LOCK, x + ITEM_WIDTH - 16, y + 6, 12, 12);
        }

        // 3. Título del cosmético
        int textColour = isSelected ? 0xFFFFFFFF : (isUnlocked ? (isHovered ? 0xFFFFFFA0 : 0xFF333333) : 0xFF777777);
        int textY = isUnlocked ? y + 8 : y + 4;
        extractor.text(mc.font, this.label, x + 24, textY, textColour, isSelected);
    }

    public void onMouseHover(GuiGraphicsExtractor extractor, Minecraft mc, int x, int y, int mouseX, int mouseY, boolean isUnlocked, boolean isSelected) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(this.label.copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

        if (isUnlocked) {
            tooltip.add(Component.translatable("backpack.rpg-perfection.unlocked").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        } else {
            tooltip.add(Component.translatable("backpack.rpg-perfection.locked").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        }

        tooltip.add(BackpackCosmetics.getUnlockDescription(this.cosmeticId).copy().withStyle(ChatFormatting.GRAY));

        if (!isUnlocked) {
            Component progComp = BackpackUnlockTracker.getFormattedProgress(this.cosmeticId, this.currentProgress);
            tooltip.add(progComp.copy().withStyle(ChatFormatting.YELLOW));
        }

        if (isSelected) {
            tooltip.add(Component.translatable("backpack.rpg-perfection.currently_selected").withStyle(ChatFormatting.AQUA));
        } else if (isUnlocked) {
            tooltip.add(Component.translatable("backpack.rpg-perfection.click_to_select").withStyle(ChatFormatting.YELLOW));
        } else {
            tooltip.add(Component.translatable("backpack.rpg-perfection.cannot_equip").withStyle(ChatFormatting.DARK_RED));
        }

        extractor.setComponentTooltipForNextFrame(mc.font, tooltip, mouseX, mouseY);
    }

    public boolean onMouseClicked(MouseButtonEvent event, Minecraft mc, boolean isUnlocked) {
        if (PlayerDisplay.isLeftClick(event) && isUnlocked) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        return false;
    }
}
