package com.rpg.client.render.boss.voras;

import com.rpg.RpgPerfection;
import com.rpg.entity.boss.voras.VorasBossEntity;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class VorasBossAnimator extends AzEntityAnimator<VorasBossEntity> {

    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/voras.animation.json");
    private String currentMovementAnim = "";

    @Override
    public void registerControllers(AzAnimationControllerContainer<VorasBossEntity> container) {
        container.add(AzAnimationController.builder(this, VorasBossEntity.CONTROLLER_NAME).build());
    }

    @Override
    public @NotNull Identifier getAnimationLocation(VorasBossEntity entity) {
        return ANIM;
    }

    @Override
    protected void onFirstAnimate(VorasBossEntity entity) {
        if (entity.isCinematicSpawning()) {
            AzCommand.create(VorasBossEntity.CONTROLLER_NAME, "drop_loop", AzPlayBehaviors.LOOP).sendForEntity(entity);
        } else {
            AzCommand.create(VorasBossEntity.CONTROLLER_NAME, "idle", AzPlayBehaviors.LOOP).sendForEntity(entity);
        }
    }

    @Override
    public void animate(VorasBossEntity entity, float partialTicks, boolean updateTimer) {
        super.animate(entity, partialTicks, updateTimer);

        // Si está en medio de una habilidad o estado especial, no sobrescribir con movimiento base
        if (entity.getAttackState() != VorasBossEntity.STATE_IDLE || entity.isStunned() || entity.isCinematicSpawning()) {
            this.currentMovementAnim = "";
            return;
        }

        boolean isMoving = entity.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4;
        int dismember = entity.getDismemberState();

        String targetAnim;
        if (dismember >= 2) {
            targetAnim = isMoving ? "walk_missing_2" : "idle_missing_2";
        } else if (dismember == 1) {
            targetAnim = isMoving ? "walk_missing_1" : "idle_missing_1";
        } else {
            targetAnim = isMoving ? "walk" : "idle";
        }

        if (!targetAnim.equals(this.currentMovementAnim)) {
            this.currentMovementAnim = targetAnim;
            AzCommand.create(VorasBossEntity.CONTROLLER_NAME, targetAnim, AzPlayBehaviors.LOOP).sendForEntity(entity);
        }
    }
}
