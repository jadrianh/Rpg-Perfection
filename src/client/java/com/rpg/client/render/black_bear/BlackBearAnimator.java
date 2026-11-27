package com.rpg.client.render.black_bear;

import com.rpg.RpgPerfection;
import com.rpg.entity.miniboss.black_bear.BlackBearEntity;
import mod.azure.azurelib.animation.controller.AzAnimationController;
import mod.azure.azurelib.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.animation.impl.AzEntityAnimator;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class BlackBearAnimator extends AzEntityAnimator<BlackBearEntity> {

    public static final Identifier ANIM = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "animations/black_bear.animation.json");

    @Override
    public void registerControllers(AzAnimationControllerContainer<BlackBearEntity> container) {
        container.add(AzAnimationController.builder(this, BlackBearEntity.CONTROLLER_NAME).build());
    }

    @Override
    public @NotNull Identifier getAnimationLocation(BlackBearEntity entity) {
        return ANIM;
    }
}
