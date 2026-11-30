package com.rpg.client.mixin;

import com.rpg.client.temperature.TemperatureClientState;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraShakeMixin {

    @Shadow
    protected void setRotation(float xRot, float yRot) {
    }

    @Shadow
    public float xRot() {
        return 0f;
    }

    @Shadow
    public float yRot() {
        return 0f;
    }

    @Inject(method = "update", at = @At("TAIL"))
    private void rpg$coldShake(net.minecraft.client.DeltaTracker deltaTracker, CallbackInfo ci) {
        float t = TemperatureClientState.get();
        if (t <= -50f) {
            float intensity = (Math.abs(t) - 50f) / 50f;
            float shake = (float) (Math.sin(System.currentTimeMillis() / 80.0) * 0.8 * intensity);
            this.setRotation(this.xRot() + shake, this.yRot() + shake * 0.5f);
        }
    }
}