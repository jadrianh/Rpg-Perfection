package com.rpg.client.ui.tooltip;

import com.rpg.RpgPerfection;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.RarityTagTooltipData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.Identifier;

public class ClientRarityTagTooltipComponent implements ClientTooltipComponent {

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

    private final ArtifactRarity rarity;

    public ClientRarityTagTooltipComponent(RarityTagTooltipData data) {
        this.rarity = data.rarity();
    }

    private Identifier getTagTexture() {
        return switch (this.rarity) {
            case RARE -> TEXTURE_TAG_RARE;
            case SPECIAL -> TEXTURE_TAG_SPECIAL;
            case UNIQUE -> TEXTURE_TAG_UNIQUE;
            default -> TEXTURE_TAG_COMMON;
        };
    }

    private int getTagWidth() {
        return switch (this.rarity) {
            case RARE -> 27;
            case SPECIAL -> 45;
            case UNIQUE -> 39;
            default -> 39;
        };
    }

    @Override
    public int getHeight(Font font) {
        return 12; // 9px tag + 3px gap
    }

    @Override
    public int getWidth(Font font) {
        return getTagWidth();
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor extractor) {
        int tagW = getTagWidth();
        extractor.blit(getTagTexture(), x, y + 1, x + tagW, y + 10, 0.0f, 1.0f, 0.0f, 1.0f);
    }
}
