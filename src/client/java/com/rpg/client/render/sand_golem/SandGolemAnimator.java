package com.rpg.client.render.sand_golem;

import com.rpg.RpgPerfection;
import com.rpg.entity.miniboss.sand_golem.SandGolemEntity;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class SandGolemAnimator extends AzEntityAnimator<SandGolemEntity> {

    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/sand_golem.animation.json");
    private String currentMovementAnim = "";

    @Override
    public void registerControllers(AzAnimationControllerContainer<SandGolemEntity> container) {
        container.add(AzAnimationController.builder(this, SandGolemEntity.CONTROLLER_NAME).setTransitionLength(3).build());
    }

    @Override
    public @NotNull Identifier getAnimationLocation(SandGolemEntity entity) {
        return ANIM;
    }

    @Override
    public void animate(SandGolemEntity entity, float partialTicks, boolean updateTimer) {
        super.animate(entity, partialTicks, updateTimer);

        // Si está en medio de un ataque (attack_basic, attack_smash, attack_ranged), no interferir con la animación activa
        if (entity.getAttackState() != SandGolemEntity.STATE_IDLE) {
            this.currentMovementAnim = "";
            return;
        }

        // Detección de movimiento tanto por velocidad de pasos de LivingEntity como por delta horizontal
        boolean isMoving = entity.walkAnimation.speed() > 0.05F || entity.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4;
        String targetAnim = isMoving ? SandGolemEntity.ANIM_WALK : "";

        if (!targetAnim.equals(this.currentMovementAnim)) {
            this.currentMovementAnim = targetAnim;
            if (isMoving) {
                AzCommand.create(SandGolemEntity.CONTROLLER_NAME, SandGolemEntity.ANIM_WALK, AzPlayBehaviors.LOOP).sendForEntity(entity);
            } else {
                // Cancela la animación para retornar fluidamente a la pose base de reposo de Blockbench
                AzCommand.controllerBuilder().cancel(SandGolemEntity.CONTROLLER_NAME).build().sendForEntity(entity);
            }
        }
    }
}
