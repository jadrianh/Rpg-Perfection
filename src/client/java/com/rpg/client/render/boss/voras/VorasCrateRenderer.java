package com.rpg.client.render.boss.voras;

import com.rpg.RpgPerfection;
import com.rpg.entity.boss.voras.VorasCrateEntity;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.render.layer.AzAutoGlowingLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class VorasCrateRenderer extends AzEntityRenderer<VorasCrateEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/voras_crate.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/boss/voras/voras_chest.png");
    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/voras_crate.animation.json");

    public VorasCrateRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<VorasCrateEntity> createConfig() {
        return AzEntityRendererConfig.<VorasCrateEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(Animator::new)
        .addRenderLayer(new AzAutoGlowingLayer<>())
        .setShadowRadius(entity -> 0.5F)
        .build();
    }

    public static class Animator extends AzEntityAnimator<VorasCrateEntity> {

        @Override
        public void registerControllers(AzAnimationControllerContainer<VorasCrateEntity> container) {
            container.add(AzAnimationController.builder(this, VorasCrateEntity.CONTROLLER_NAME).build());
        }

        @Override
        public @NotNull Identifier getAnimationLocation(VorasCrateEntity entity) {
            return ANIM;
        }

        @Override
        protected void onFirstAnimate(VorasCrateEntity entity) {
            if (!entity.isOpened()) {
                AzCommand.create(VorasCrateEntity.CONTROLLER_NAME, "idle", AzPlayBehaviors.LOOP).sendForEntity(entity);
            }
        }
    }
}
