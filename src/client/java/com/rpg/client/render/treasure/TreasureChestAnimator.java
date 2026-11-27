package com.rpg.client.render.treasure;

import com.rpg.RpgPerfection;
import com.rpg.treasure.TreasureChestVariant;
import com.rpg.treasure.block.TreasureChestBlock;
import com.rpg.treasure.block.entity.TreasureChestBlockEntity;
import mod.azure.azurelib.animation.AzAnimatorConfig;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.impl.AzBlockAnimator;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Animador AzureLib por bloque que mantiene el estado de apertura individual para el jugador local.
 */
@Environment(EnvType.CLIENT)
public class TreasureChestAnimator extends AzBlockAnimator<TreasureChestBlockEntity> {

    public static final String CONTROLLER_NAME = "chest";
    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "animations/block/treasure_chest.animation.json"
    );

    private boolean localOpenedApplied = false;

    public TreasureChestAnimator() {
        super(AzAnimatorConfig.defaultConfig());
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<TreasureChestBlockEntity> container) {
        container.add(AzAnimationController.builder(this, CONTROLLER_NAME).build());
    }

    @Override
    public @NotNull Identifier getAnimationLocation(TreasureChestBlockEntity animatable) {
        return ANIM;
    }

    @Override
    public void animate(TreasureChestBlockEntity blockEntity, float partialTicks, boolean updateTimer) {
        super.animate(blockEntity, partialTicks, updateTimer);

        LocalPlayer player = Minecraft.getInstance().player;
        boolean openedForLocal = player != null && blockEntity.hasPlayerOpened(player.getUUID());
        if (openedForLocal && !this.localOpenedApplied) {
            this.localOpenedApplied = true;
            TreasureChestVariant variant = blockEntity.getBlockState().hasProperty(TreasureChestBlock.VARIANT)
                ? blockEntity.getBlockState().getValue(TreasureChestBlock.VARIANT)
                : TreasureChestVariant.WOODEN;
            AzCommand.create(CONTROLLER_NAME, variant.getOpenAnimationName(), AzPlayBehaviors.HOLD_ON_LAST_FRAME)
                .sendForBlockEntity(blockEntity);
        } else if (!openedForLocal && this.localOpenedApplied) {
            this.localOpenedApplied = false;
        }
    }

}
