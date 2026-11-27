package com.rpg.client.mixin;

import com.rpg.world.BloodMoonManager;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.Level;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Niebla carmesí y distancia de visión reducida durante la Luna Sangrienta.
 */
@Mixin(FogRenderer.class)
public abstract class BloodMoonFogMixin {

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void rpg$bloodMoonFog(Camera camera, int renderDistance, DeltaTracker deltaTracker,
                                  float partialTick, ClientLevel level,
                                  CallbackInfoReturnable<FogData> cir) {
        if (level == null || level.dimension() != Level.OVERWORLD || !BloodMoonManager.isBloodMoonActive(level)) {
            return;
        }

        FogData data = cir.getReturnValue();
        if (data.color == null) {
            data.color = new Vector4f();
        }
        data.color.set(102.0F / 255.0F, 10.0F / 255.0F, 10.0F / 255.0F, 1.0F);

        data.environmentalEnd *= 0.65F;
        data.renderDistanceEnd *= 0.75F;
        data.skyEnd *= 0.75F;
        data.cloudEnd *= 0.75F;
    }
}
