package com.rpg.client.mixin;

import com.rpg.client.gui.widget.ArmorVisibilityButton;
import com.rpg.client.gui.widget.ArtifactExpandButton;
import com.rpg.client.gui.widget.PresetTabButton;
import com.rpg.client.state.ArtifactClientState;
import com.rpg.config.RpgConfig;
import com.rpg.inventory.artifact.ArtifactSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenArtifactMixin {

    @Unique
    private final List<PresetTabButton> rpg$presetButtons = new ArrayList<>();
    @Unique
    private ArtifactExpandButton rpg$expandButton;
    @Unique
    private ArmorVisibilityButton rpg$armorButton;

    @Inject(method = "init", at = @At("RETURN"))
    private void rpg$addArtifactExpandButton(CallbackInfo ci) {
        InventoryScreen screen = (InventoryScreen) (Object) this;
        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) screen;

        int leftPos = accessor.getLeftPos();
        int topPos = accessor.getTopPos();

        int btnX = leftPos + 64;
        int btnY = topPos + 9;
        int armorBtnX = leftPos + 28;
        int armorBtnY = topPos + 9;

        this.rpg$presetButtons.clear();
        for (int i = 0; i < 3; i++) {
            int tabX = (leftPos - 32) + (i * 11);
            int tabY = topPos - 12;
            PresetTabButton tabBtn = new PresetTabButton(tabX, tabY, 10, 11, i);
            tabBtn.visible = ArtifactClientState.isExpanded();
            tabBtn.active = ArtifactClientState.isExpanded();
            this.rpg$presetButtons.add(tabBtn);
            ((ScreenInvoker) screen).invokeAddRenderableWidget(tabBtn);
        }

        this.rpg$armorButton = new ArmorVisibilityButton(armorBtnX, armorBtnY, 10, 10, null);
        ((ScreenInvoker) screen).invokeAddRenderableWidget(this.rpg$armorButton);

        this.rpg$expandButton = new ArtifactExpandButton(btnX, btnY, 10, 10, btn -> {
            boolean expanded = btn.isExpanded();
            ArtifactClientState.setExpanded(expanded);
            for (PresetTabButton tab : this.rpg$presetButtons) {
                tab.visible = expanded;
                tab.active = expanded;
            }
            rpg$updateArtifactSlotsVisibility(screen, expanded);
        });
        this.rpg$expandButton.setExpanded(ArtifactClientState.isExpanded());
        ((ScreenInvoker) screen).invokeAddRenderableWidget(this.rpg$expandButton);

        rpg$updateArtifactSlotsVisibility(screen, ArtifactClientState.isExpanded());
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void rpg$renderArtifactPanel(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) this;
        int leftPos = accessor.getLeftPos();
        int topPos = accessor.getTopPos();

        // Sincronizar el estado expandido (puede cambiar desde fuera: recuperación de presets)
        boolean expanded = ArtifactClientState.isExpanded();
        if (this.rpg$expandButton != null) {
            this.rpg$expandButton.setPosition(leftPos + 64, topPos + 9);
            this.rpg$expandButton.setExpanded(expanded);
        }
        if (this.rpg$armorButton != null) {
            this.rpg$armorButton.setPosition(leftPos + 28, topPos + 9);
        }
        for (int i = 0; i < this.rpg$presetButtons.size(); i++) {
            PresetTabButton tab = this.rpg$presetButtons.get(i);
            tab.setPosition((leftPos - 32) + (i * 11), topPos - 12);
            tab.visible = expanded;
            tab.active = expanded;
        }
        rpg$updateArtifactSlotsVisibility((InventoryScreen) (Object) this, expanded);

        // Renderizado del overlay del morral sobre la hotbar del inventario cuando está activo
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player != null) {
            com.rpg.inventory.satchel.SatchelData satchelData = com.rpg.inventory.satchel.SatchelData.get(mc.player);
            if (satchelData != null && satchelData.canAccess() && satchelData.isActive()) {
                int dyeColor = com.rpg.item.SatchelItem.getColor(satchelData.getSatchelStack());
                int hotbarX = leftPos + 7 + (satchelData.getHotbarOffset() * 18);
                int hotbarY = topPos + 141;
                extractor.blitSprite(
                    net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    com.rpg.client.render.satchel.SatchelHotbarOverlay.SATCHEL_HOTBAR,
                    hotbarX,
                    hotbarY,
                    109,
                    20,
                    dyeColor | 0xFF000000
                );
            }
        }

        if (!ArtifactClientState.isExpanded()) {
            return;
        }

        int slotCount = com.rpg.inventory.artifact.ArtifactInventory.TOTAL_SLOTS;

        int panelX = leftPos - 32;
        int panelY = topPos;
        int panelWidth = 32;
        int panelHeight = Math.max(76, 8 + (slotCount * 18) + 8);

        // 1. Marco exterior negro
        extractor.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF000000);
        // 2. Bisel superior e izquierdo blanco
        extractor.fill(panelX + 1, panelY + 1, panelX + panelWidth - 1, panelY + panelHeight - 1, 0xFFFFFFFF);
        // 3. Bisel inferior y derecho oscuro
        extractor.fill(panelX + 2, panelY + 2, panelX + panelWidth - 1, panelY + panelHeight - 1, 0xFF555555);
        // 4. Superficie del contenedor Vanilla (#C6C6C6)
        extractor.fill(panelX + 2, panelY + 2, panelX + panelWidth - 2, panelY + panelHeight - 2, 0xFFC6C6C6);
        // Conexión limpia con la interfaz principal
        extractor.fill(panelX + panelWidth - 2, panelY + 2, panelX + panelWidth, panelY + panelHeight - 2, 0xFFC6C6C6);

        // 5. Cajas ranuradas para cada ranura de artefacto activa
        for (int i = 0; i < slotCount; i++) {
            int slotX = leftPos - 26;
            int slotY = topPos + 7 + (i * 18);

            // Bisel interior oscuro (sombra)
            extractor.fill(slotX, slotY, slotX + 18, slotY + 1, 0xFF373737);
            extractor.fill(slotX, slotY, slotX + 1, slotY + 18, 0xFF373737);
            // Bisel inferior y derecho (resaltado)
            extractor.fill(slotX + 1, slotY + 17, slotX + 18, slotY + 18, 0xFFFFFFFF);
            extractor.fill(slotX + 17, slotY + 1, slotX + 18, slotY + 18, 0xFFFFFFFF);
            // Fondo de la ranura (#8B8B8B)
            extractor.fill(slotX + 1, slotY + 1, slotX + 17, slotY + 17, 0xFF8B8B8B);
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void rpg$renderPresetTooltips(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        // Banner de feedback de presets: se dibuja dentro de la pantalla del inventario,
        // por encima del fondo, para que no lo tape la interfaz como ocurre con la action bar.
        Component feedback = ArtifactClientState.getPresetFeedback();
        if (feedback != null) {
            Minecraft mc = Minecraft.getInstance();
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int textWidth = mc.font.width(feedback);
            int x = (screenWidth - textWidth) / 2;
            int y = 8;
            extractor.fill(x - 4, y - 4, x + textWidth + 4, y + 11, 0xD0000000);
            extractor.text(mc.font, feedback, x, y, 0xFFFFFFFF, true);
        }

        if (!ArtifactClientState.isExpanded()) {
            return;
        }

        // Renderizado del barrido oscurecido de enfriamiento sobre slots de artefacto
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player instanceof com.rpg.inventory.artifact.IArtifactHolder holder) {
            var inv = holder.rpg$getArtifactInventory();
            if (inv != null) {
                AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) this;
                int leftPos = accessor.getLeftPos();
                int topPos = accessor.getTopPos();
                int slotCount = com.rpg.inventory.artifact.ArtifactInventory.TOTAL_SLOTS;
                for (int i = 0; i < slotCount; i++) {
                    if (inv.isCoolingDown(i)) {
                        int slotX = leftPos - 26;
                        int slotY = topPos + 7 + (i * 18);
                        int cd = inv.getCooldown(i);
                        int maxCd = inv.getMaxCooldown(i);
                        float progress = (maxCd > 0) ? (cd / (float) maxCd) : 0f;
                        int h = (int) Math.ceil(progress * 16);
                        extractor.fill(slotX + 1, slotY + 17 - h, slotX + 17, slotY + 17, 0xAA000000);
                    }
                }
            }
        }

        for (PresetTabButton tab : this.rpg$presetButtons) {
            if (tab.isHovered()) {
                tab.extractTooltip(extractor, mouseX, mouseY);
                break;
            }
        }

        // Tooltip indicativo sobre la ranura trasera de morral
        if (mc.player instanceof com.rpg.inventory.artifact.IArtifactHolder holder) {
            var inv = holder.rpg$getArtifactInventory();
            if (inv != null && inv.hasSatchel()) {
                AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) this;
                int leftPos = accessor.getLeftPos();
                int topPos = accessor.getTopPos();
                int backSlotX = leftPos - 26;
                int backSlotY = topPos + 7 + (com.rpg.inventory.artifact.ArtifactInventory.BACK_SLOT * 18);
                if (mouseX >= backSlotX && mouseX < backSlotX + 18 && mouseY >= backSlotY && mouseY < backSlotY + 18) {
                    var key = com.rpg.client.key.SatchelKeyBinding.TOGGLE_SATCHEL != null
                        ? com.rpg.client.key.SatchelKeyBinding.TOGGLE_SATCHEL.getTranslatedKeyMessage()
                        : net.minecraft.network.chat.Component.literal("B");
                    extractor.tooltip(
                        mc.font,
                        List.of(
                            net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.create(
                                net.minecraft.network.chat.Component.translatable("gui.rpg-perfection.satchel.open_hint", key)
                                    .withStyle(net.minecraft.ChatFormatting.YELLOW).getVisualOrderText()
                            )
                        ),
                        mouseX,
                        mouseY,
                        net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE,
                        null,
                        false
                    );
                }
            }
        }
    }

    @Unique
    private static void rpg$updateArtifactSlotsVisibility(InventoryScreen screen, boolean visible) {
        if (screen.getMenu() != null) {
            for (Slot slot : screen.getMenu().slots) {
                if (slot instanceof ArtifactSlot artifactSlot) {
                    artifactSlot.setVisible(visible);
                }
            }
        }
    }
}
