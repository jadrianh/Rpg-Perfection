package com.rpg.client.gui.widget;

import com.rpg.RpgPerfection;
import com.rpg.client.state.ArtifactClientState;
import com.rpg.client.ui.tooltip.ActionPromptTooltipComponent;
import com.rpg.network.payload.SwitchPresetC2SPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PresetTabButton extends AbstractWidget {

    private final int presetIndex;
    private final Identifier normalTexture;
    private final Identifier hoverTexture;
    private final Identifier activeTexture;

    public PresetTabButton(int x, int y, int width, int height, int presetIndex) {
        super(x, y, width, height, Component.literal("Preset " + (presetIndex + 1)));
        this.presetIndex = presetIndex;
        int tabNumber = presetIndex + 1;
        this.normalTexture = Identifier.fromNamespaceAndPath(
            RpgPerfection.MOD_ID,
            "textures/gui/inventory/preset_tab_" + tabNumber + ".png"
        );
        this.hoverTexture = Identifier.fromNamespaceAndPath(
            RpgPerfection.MOD_ID,
            "textures/gui/inventory/preset_tab_" + tabNumber + "_hover.png"
        );
        this.activeTexture = Identifier.fromNamespaceAndPath(
            RpgPerfection.MOD_ID,
            "textures/gui/inventory/preset_tab_" + tabNumber + "_active.png"
        );
    }

    public int getPresetIndex() {
        return this.presetIndex;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        int btn = event.button();
        boolean isClick = (btn == 0 || btn == 1 || (event.buttonInfo() != null && (event.buttonInfo().button() == 0 || event.buttonInfo().button() == 1)));
        if (!isClick) {
            return;
        }

        if (ArtifactClientState.getActivePresetIndex() == this.presetIndex) {
            return;
        }

        if (ArtifactClientState.getCombatLockTicks() > 0 || ArtifactClientState.getSwitchCooldownTicks() > 0) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.containerMenu != null && !mc.player.containerMenu.getCarried().isEmpty()) {
            return;
        }

        playButtonClickSound(Minecraft.getInstance().getSoundManager());
        ClientPlayNetworking.send(new SwitchPresetC2SPayload(this.presetIndex));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        boolean isActive = (ArtifactClientState.getActivePresetIndex() == this.presetIndex);
        boolean isHovered = this.isHovered();
        int combatTicks = ArtifactClientState.getCombatLockTicks();
        int cooldownTicks = ArtifactClientState.getSwitchCooldownTicks();

        // 1. Renderizar textura según estado
        Identifier texture = isActive ? this.activeTexture : (isHovered ? this.hoverTexture : this.normalTexture);
        int x0 = this.getX();
        int y0 = this.getY();
        int x1 = x0 + this.getWidth();
        int y1 = y0 + this.getHeight();

        extractor.blit(texture, x0, y0, x1, y1, 0.0f, 1.0f, 0.0f, 1.0f);

        // Indicador de bloqueo
        if (combatTicks > 0) {
            extractor.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, 0x44FF0000);
        } else if (cooldownTicks > 0) {
            extractor.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, 0x44FFAA00);
        }
    }

    public void extractTooltip(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        if (!this.isHovered() || !this.visible) {
            return;
        }

        boolean isActive = (ArtifactClientState.getActivePresetIndex() == this.presetIndex);
        int combatTicks = ArtifactClientState.getCombatLockTicks();
        int cooldownTicks = ArtifactClientState.getSwitchCooldownTicks();

        List<ClientTooltipComponent> components = new ArrayList<>();
        String title = "§6§lPreset " + (this.presetIndex + 1);
        if (isActive) {
            title += " §a(Activo)";
        }
        components.add(ClientTooltipComponent.create(Component.literal(title).getVisualOrderText()));

        if (combatTicks > 0) {
            double seconds = combatTicks / 20.0;
            components.add(ClientTooltipComponent.create(Component.literal(
                String.format(Locale.ROOT, "§cBloqueado en combate (§e%.1f s§c)", seconds)
            ).getVisualOrderText()));
        } else if (cooldownTicks > 0) {
            double seconds = cooldownTicks / 20.0;
            components.add(ClientTooltipComponent.create(Component.literal(
                String.format(Locale.ROOT, "§6Enfriamiento activo (§e%.1f s§6)", seconds)
            ).getVisualOrderText()));
        } else if (isActive) {
            components.add(ClientTooltipComponent.create(
                Component.literal("§7Perfil de equipamiento activo").getVisualOrderText()
            ));
        } else {
            components.add(new ActionPromptTooltipComponent(
                ActionPromptTooltipComponent.TEXTURE_L_CLICK,
                Component.literal("§eEquipar perfil")
            ));
        }

        extractor.tooltip(
            Minecraft.getInstance().font,
            components,
            mouseX,
            mouseY,
            DefaultTooltipPositioner.INSTANCE,
            null,
            false
        );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {
        this.defaultButtonNarrationText(narration);
    }
}
