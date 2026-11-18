package com.rpg.client.render.caves.ice;

import com.rpg.RpgPerfection;
import com.rpg.caves.entity.ice.YakEntity;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class YakAnimator extends AzEntityAnimator<YakEntity> {

    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "animations/caves/ice/yak.animation.json"
    );
    private String currentAnim = "";

    @Override
    public void registerControllers(AzAnimationControllerContainer<YakEntity> container) {
        container.add(AzAnimationController.builder(this, YakEntity.CONTROLLER_NAME).build());
    }

    @Override
    public @NotNull Identifier getAnimationLocation(YakEntity entity) {
        return ANIM;
    }

    @Override
    protected void onFirstAnimate(YakEntity entity) {
        AzCommand.create(YakEntity.CONTROLLER_NAME, "idle", AzPlayBehaviors.LOOP).sendForEntity(entity);
    }

    @Override
    public void animate(YakEntity entity, float partialTicks, boolean updateTimer) {
        super.animate(entity, partialTicks, updateTimer);

        boolean isMoving = entity.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4;
        String targetAnim = isMoving ? "walk" : "idle";

        if (!targetAnim.equals(this.currentAnim)) {
            this.currentAnim = targetAnim;
            AzCommand.create(YakEntity.CONTROLLER_NAME, targetAnim, AzPlayBehaviors.LOOP).sendForEntity(entity);
        }
    }
}
