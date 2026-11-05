package com.rpg.client.render.boss.voras;

import com.rpg.RpgPerfection;
import com.rpg.entity.boss.voras.VorasUndeadBossEntity;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class VorasUndeadBossAnimator extends AzEntityAnimator<VorasUndeadBossEntity> {

    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/voras.animation.json");
    private boolean wasRising = true;

    @Override
    public void registerControllers(AzAnimationControllerContainer<VorasUndeadBossEntity> container) {
        container.add(AzAnimationController.builder(this, VorasUndeadBossEntity.CONTROLLER_NAME).build());
    }

    @Override
    public @NotNull Identifier getAnimationLocation(VorasUndeadBossEntity entity) {
        return ANIM;
    }

    @Override
    protected void onFirstAnimate(VorasUndeadBossEntity entity) {
        if (entity.isRising()) {
            AzCommand.create(VorasUndeadBossEntity.CONTROLLER_NAME, "death", AzPlayBehaviors.HOLD_ON_LAST_FRAME).sendForEntity(entity);
            this.wasRising = true;
        } else {
            AzCommand.create(VorasUndeadBossEntity.CONTROLLER_NAME, "walk_dead", AzPlayBehaviors.LOOP).sendForEntity(entity);
            this.wasRising = false;
        }
    }

    @Override
    public void animate(VorasUndeadBossEntity entity, float partialTicks, boolean updateTimer) {
        super.animate(entity, partialTicks, updateTimer);

        boolean currentRising = entity.isRising();
        if (this.wasRising && !currentRising) {
            this.wasRising = false;
            AzCommand.create(VorasUndeadBossEntity.CONTROLLER_NAME, "walk_dead", AzPlayBehaviors.LOOP).sendForEntity(entity);
        }
    }
}
