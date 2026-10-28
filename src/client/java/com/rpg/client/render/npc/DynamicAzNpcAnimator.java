package com.rpg.client.render.npc;

import com.rpg.entity.npc.NpcEntity;
import com.rpg.entity.npc.registry.NpcModelRegistry;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.controller.keyframe.AzKeyframeCallbacks;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.dispatch.command.sequence.AzSequence;
import mod.azure.azurelib.animation.event.AzCustomInstructionKeyframeEvent;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class DynamicAzNpcAnimator extends AzEntityAnimator<NpcEntity> {
    public static final String CONTROLLER_NAME = "base_controller";

    public DynamicAzNpcAnimator() {
        super();
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<NpcEntity> container) {
        var controller = AzAnimationController.builder(this, CONTROLLER_NAME)
            .setKeyframeCallbacks(
                AzKeyframeCallbacks.<NpcEntity>builder()
                    .setCustomInstructionKeyframeHandler(DynamicAzNpcAnimator::handleCustomKeyframe)
                    .build()
            )
            .build();

        container.add(controller);
    }

    @Override
    public @NotNull Identifier getAnimationLocation(NpcEntity entity) {
        return DynamicAzNpcModel.getAnimationLocation(entity);
    }

    @Override
    protected void onFirstAnimate(NpcEntity entity) {
        NpcModelRegistry.NpcModelDefinition def = NpcModelRegistry.getModel(entity.getModelId());
        String idleAnim = (def != null && def.defaultIdleAnimation() != null) 
            ? def.defaultIdleAnimation() 
            : "idle";

        AzCommand.create(CONTROLLER_NAME, idleAnim, AzPlayBehaviors.LOOP).sendForEntity(entity);
    }

    private static void handleCustomKeyframe(AzCustomInstructionKeyframeEvent<NpcEntity> event) {
        // Punto de anclaje para efectos o sonidos invocados directamente desde animaciones geo
    }

    public static void playInteractionAnimation(NpcEntity entity) {
        NpcModelRegistry.NpcModelDefinition def = NpcModelRegistry.getModel(entity.getModelId());
        String waveAnim = (def != null && def.interactionAnimation() != null) 
            ? def.interactionAnimation() 
            : "wave";
        String idleAnim = (def != null && def.defaultIdleAnimation() != null) 
            ? def.defaultIdleAnimation() 
            : "idle";

        AzCommand.controllerBuilder()
            .cancel(CONTROLLER_NAME)
            .playSequence(CONTROLLER_NAME, AzSequence.create().play(waveAnim).loop(idleAnim))
            .build()
            .sendForEntity(entity);
    }
}
