package com.rpg.client.render.boss.voras;

import com.rpg.RpgPerfection;
import com.rpg.entity.boss.voras.VorasLegEntity;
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

public class VorasLegRenderer extends AzEntityRenderer<VorasLegEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/voras_leg.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/boss/voras/voras_leg.png");
    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/voras_leg.animation.json");

    public VorasLegRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<VorasLegEntity> createConfig() {
        return AzEntityRendererConfig.<VorasLegEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(Animator::new)
        .addRenderLayer(new AzAutoGlowingLayer<>())
        .setShadowRadius(entity -> 0.4F)
        .build();
    }

    public static class Animator extends AzEntityAnimator<VorasLegEntity> {
        public static final String CONTROLLER_NAME = "base_controller";
        private boolean wasLanded = false;

        @Override
        public void registerControllers(AzAnimationControllerContainer<VorasLegEntity> container) {
            container.add(AzAnimationController.builder(this, CONTROLLER_NAME).build());
        }

        @Override
        public @NotNull Identifier getAnimationLocation(VorasLegEntity entity) {
            return ANIM;
        }

        @Override
        protected void onFirstAnimate(VorasLegEntity entity) {
            String initialAnim = entity.isLanded() ? "death" : "idle";
            AzCommand.create(CONTROLLER_NAME, initialAnim, entity.isLanded() ? AzPlayBehaviors.HOLD_ON_LAST_FRAME : AzPlayBehaviors.LOOP).sendForEntity(entity);
            this.wasLanded = entity.isLanded();
        }

        @Override
        public void animate(VorasLegEntity entity, float partialTicks, boolean updateTimer) {
            super.animate(entity, partialTicks, updateTimer);

            if (entity.isLanded() && !this.wasLanded) {
                this.wasLanded = true;
                AzCommand.create(CONTROLLER_NAME, "death", AzPlayBehaviors.HOLD_ON_LAST_FRAME).sendForEntity(entity);
            }
        }
    }
}
