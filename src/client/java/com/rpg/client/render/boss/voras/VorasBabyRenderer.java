package com.rpg.client.render.boss.voras;

import com.rpg.RpgPerfection;
import com.rpg.entity.boss.voras.VorasBabyEntity;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class VorasBabyRenderer extends AzEntityRenderer<VorasBabyEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/voras_baby.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/boss/voras/voras_baby.png");
    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/voras_baby.animation.json");

    public VorasBabyRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<VorasBabyEntity> createConfig() {
        return AzEntityRendererConfig.<VorasBabyEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(Animator::new)
        .setShadowRadius(entity -> 0.3F)
        .build();
    }

    public static class Animator extends AzEntityAnimator<VorasBabyEntity> {
        public static final String CONTROLLER_NAME = "base_controller";

        @Override
        public void registerControllers(AzAnimationControllerContainer<VorasBabyEntity> container) {
            container.add(AzAnimationController.builder(this, CONTROLLER_NAME).build());
        }

        @Override
        public @NotNull Identifier getAnimationLocation(VorasBabyEntity entity) {
            return ANIM;
        }

        @Override
        protected void onFirstAnimate(VorasBabyEntity entity) {
            AzCommand.create(CONTROLLER_NAME, "idle", AzPlayBehaviors.LOOP).sendForEntity(entity);
        }

        @Override
        public void animate(VorasBabyEntity entity, float partialTicks, boolean updateTimer) {
            super.animate(entity, partialTicks, updateTimer);

            // Transición automática entre caminar y reposo
            boolean isMoving = entity.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4;
            String targetAnim = isMoving ? "walk" : "idle";
            AzCommand.create(CONTROLLER_NAME, targetAnim, AzPlayBehaviors.LOOP).sendForEntity(entity);
        }
    }
}
