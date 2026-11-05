package com.rpg.client.render.boss.voras;

import com.rpg.RpgPerfection;
import com.rpg.entity.boss.voras.VorasTombstoneEntity;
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

public class VorasTombstoneRenderer extends AzEntityRenderer<VorasTombstoneEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/voras_tombstone.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/boss/voras/voras_tombstone.png");
    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/voras_tombstone.animation.json");

    public VorasTombstoneRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<VorasTombstoneEntity> createConfig() {
        return AzEntityRendererConfig.<VorasTombstoneEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(Animator::new)
        .setShadowRadius(entity -> 0.5F)
        .build();
    }

    public static class Animator extends AzEntityAnimator<VorasTombstoneEntity> {
        public static final String CONTROLLER_NAME = "base_controller";

        @Override
        public void registerControllers(AzAnimationControllerContainer<VorasTombstoneEntity> container) {
            container.add(AzAnimationController.builder(this, CONTROLLER_NAME).build());
        }

        @Override
        public @NotNull Identifier getAnimationLocation(VorasTombstoneEntity entity) {
            return ANIM;
        }

        @Override
        protected void onFirstAnimate(VorasTombstoneEntity entity) {
            AzCommand.create(CONTROLLER_NAME, "idle", AzPlayBehaviors.LOOP).sendForEntity(entity);
        }
    }
}
