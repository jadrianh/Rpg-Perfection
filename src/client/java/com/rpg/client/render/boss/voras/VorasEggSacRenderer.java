package com.rpg.client.render.boss.voras;

import com.rpg.RpgPerfection;
import com.rpg.entity.boss.voras.VorasEggSacEntity;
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

public class VorasEggSacRenderer extends AzEntityRenderer<VorasEggSacEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/voras_eggsac.geo.json");
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/boss/voras/voras_eggsac.png");
    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/voras_eggsac.animation.json");

    public VorasEggSacRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<VorasEggSacEntity> createConfig() {
        return AzEntityRendererConfig.<VorasEggSacEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(Animator::new)
        .setShadowRadius(entity -> 0.4F)
        .build();
    }

    public static class Animator extends AzEntityAnimator<VorasEggSacEntity> {
        public static final String CONTROLLER_NAME = "base_controller";

        @Override
        public void registerControllers(AzAnimationControllerContainer<VorasEggSacEntity> container) {
            container.add(AzAnimationController.builder(this, CONTROLLER_NAME).build());
        }

        @Override
        public @NotNull Identifier getAnimationLocation(VorasEggSacEntity entity) {
            return ANIM;
        }

        @Override
        protected void onFirstAnimate(VorasEggSacEntity entity) {
            AzCommand.create(CONTROLLER_NAME, "idle", AzPlayBehaviors.LOOP).sendForEntity(entity);
        }
    }
}
