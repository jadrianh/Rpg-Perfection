package com.rpg.client.ui.tooltip;

import com.rpg.RpgPerfection;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class ClientArtifactTooltipComponent implements ClientTooltipComponent {

    public static final Identifier TEXTURE_TAG_ARTIFACT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/gui/tooltip/artifact_tag.png"
    );
    public static final Identifier TEXTURE_ARTIFACT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/gui/tooltip/artifact.png"
    );
    public static final Identifier TEXTURE_WINTER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/gui/tooltip/winter.png"
    );
    public static final Identifier TEXTURE_TAG_COMMON = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/gui/tooltip/common_tag.png"
    );
    public static final Identifier TEXTURE_TAG_RARE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/gui/tooltip/rare_tag.png"
    );
    public static final Identifier TEXTURE_TAG_SPECIAL = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/gui/tooltip/special_tag.png"
    );
    public static final Identifier TEXTURE_TAG_UNIQUE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/gui/tooltip/unique_tag.png"
    );
    public static final Identifier TEXTURE_XP_CONTAINER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/gui/tooltip/xp_container.png"
    );
    public static final Identifier TEXTURE_XP_BAR = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/gui/tooltip/xp_length.png"
    );

    private final ArtifactTooltipData data;
    private final Component propertyComponent;
    private final Component cooldownComponent;
    private final Component levelComponent;
    private final boolean hasLevel;

    public ClientArtifactTooltipComponent(ArtifactTooltipData data) {
        this.data = data;
        this.propertyComponent = Component.literal("§a" + data.propertyText());
        this.cooldownComponent = (data.cooldownSeconds() > 0)
            ? Component.literal("§b" + data.cooldownSeconds() + "s de recarga")
            : Component.empty();
        this.hasLevel = data.level() > 0;
        if (this.hasLevel) {
            if (data.level() >= 3) {
                this.levelComponent = Component.literal("§6Lv. 3 §e(Máx)");
            } else {
                this.levelComponent = Component.literal("§aLv. " + data.level());
            }
        } else {
            this.levelComponent = Component.empty();
        }
    }

    private Identifier getTagTexture() {
        return switch (this.data.rarity()) {
            case RARE -> TEXTURE_TAG_RARE;
            case SPECIAL -> TEXTURE_TAG_SPECIAL;
            case UNIQUE -> TEXTURE_TAG_UNIQUE;
            default -> TEXTURE_TAG_COMMON;
        };
    }

    private int getTagWidth() {
        return switch (this.data.rarity()) {
            case RARE -> 27;
            case SPECIAL -> 45;
            case UNIQUE -> 39;
            default -> 39;
        };
    }

    @Override
    public int getHeight(Font font) {
        int height = 12; // Tag rareza (9px + 3px gap)
        if (this.hasLevel) {
            height += 11; // Contenedor XP (6px) + gap (5px)
        }
        height += 12; // Propiedad (9px + 3px gap)
        if (this.data.cooldownSeconds() > 0) {
            height += 12; // Cooldown (9px + 3px gap)
        }
        return height;
    }

    @Override
    public int getWidth(Font font) {
        int tagsW = 51 + 3 + getTagWidth();
        int maxW = tagsW;
        if (this.hasLevel) {
            int levelW = 20 + 4 + font.width(this.levelComponent);
            if (levelW > maxW) {
                maxW = levelW;
            }
        }
        int propW = 14 + font.width(this.propertyComponent);
        if (propW > maxW) {
            maxW = propW;
        }
        if (this.data.cooldownSeconds() > 0) {
            int cdW = 14 + font.width(this.cooldownComponent);
            if (cdW > maxW) {
                maxW = cdW;
            }
        }
        return maxW;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor extractor) {
        int artifactTagW = 51;
        extractor.blit(TEXTURE_TAG_ARTIFACT, x, y, x + artifactTagW, y + 9, 0.0f, 1.0f, 0.0f, 1.0f);

        int tagW = getTagWidth();
        int rarityX = x + artifactTagW + 3;
        extractor.blit(getTagTexture(), rarityX, y, rarityX + tagW, y + 9, 0.0f, 1.0f, 0.0f, 1.0f);

        int currentY = y + 12;

        if (this.hasLevel) {
            // Contenedor de la barra de XP (20x6)
            int containerW = 20;
            int containerH = 6;
            extractor.blit(TEXTURE_XP_CONTAINER, x, currentY, x + containerW, currentY + containerH, 0.0f, 1.0f, 0.0f, 1.0f);

            // Barra interna proporcional (18x4, offset 1px dentro del contenedor)
            int barX = x + 1;
            int barY = currentY + 1;
            int barW = 18;
            int barH = 4;

            int fillWidth;
            if (this.data.level() >= 3) {
                fillWidth = barW;
            } else {
                float progress = (float) this.data.xp() / (float) Math.max(1, this.data.xpNeeded());
                progress = Math.clamp(progress, 0.0f, 1.0f);
                fillWidth = Math.round(progress * (float) barW);
            }

            if (fillWidth > 0) {
                float u1 = (float) fillWidth / (float) barW;
                extractor.blit(TEXTURE_XP_BAR, barX, barY, barX + fillWidth, barY + barH, 0.0f, u1, 0.0f, 1.0f);
            }

            currentY += 11;
        }

        extractor.blit(TEXTURE_ARTIFACT, x, currentY, x + 9, currentY + 9, 0.0f, 1.0f, 0.0f, 1.0f);

        if (this.data.cooldownSeconds() > 0) {
            currentY += 12;
            extractor.blit(TEXTURE_WINTER, x, currentY, x + 9, currentY + 9, 0.0f, 1.0f, 0.0f, 1.0f);
        }
    }

    @Override
    public void extractText(GuiGraphicsExtractor extractor, Font font, int x, int y) {
        int currentY = y + 12;

        if (this.hasLevel) {
            int textX = x + 20 + 4;
            extractor.text(font, this.levelComponent, textX, currentY - 1, 0xFFFFFFFF, true);
            currentY += 11;
        }

        extractor.text(font, this.propertyComponent, x + 13, currentY + 1, 0xFFFFFFFF, true);

        if (this.data.cooldownSeconds() > 0) {
            currentY += 12;
            extractor.text(font, this.cooldownComponent, x + 13, currentY + 1, 0xFFFFFFFF, true);
        }
    }
}
