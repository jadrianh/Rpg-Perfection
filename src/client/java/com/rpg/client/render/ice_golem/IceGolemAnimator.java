package com.rpg.client.render.ice_golem;

import com.rpg.RpgPerfection;
import com.rpg.entity.miniboss.ice_golem.IceGolemEntity;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class IceGolemAnimator extends AzEntityAnimator<IceGolemEntity> {

    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/ice_golem.animation.json");
    private String currentMovementAnim = "";

    @Override
    public void registerControllers(AzAnimationControllerContainer<IceGolemEntity> container) {
        container.add(AzAnimationController.builder(this, IceGolemEntity.CONTROLLER_NAME).build());
    }

    @Override
    public @NotNull Identifier getAnimationLocation(IceGolemEntity entity) {
        return ANIM;
    }

    @Override
    protected void onFirstAnimate(IceGolemEntity entity) {
        AzCommand.create(IceGolemEntity.CONTROLLER_NAME, "animation.ice_golem.idle", AzPlayBehaviors.LOOP).sendForEntity(entity);
    }

    @Override
    public void animate(IceGolemEntity entity, float partialTicks, boolean updateTimer) {
        super.animate(entity, partialTicks, updateTimer);

        boolean isMoving = entity.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4;
        String targetAnim = isMoving ? "animation.ice_golem.walk" : "animation.ice_golem.idle";

        if (!targetAnim.equals(this.currentMovementAnim)) {
            this.currentMovementAnim = targetAnim;
            AzCommand.create(IceGolemEntity.CONTROLLER_NAME, targetAnim, AzPlayBehaviors.LOOP).sendForEntity(entity);
        }
    }
}
