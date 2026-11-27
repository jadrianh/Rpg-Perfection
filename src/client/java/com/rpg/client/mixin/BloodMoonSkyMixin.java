package com.rpg.client.mixin;

import com.rpg.world.BloodMoonManager;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Atmósfera carmesí del cielo y de la luna durante la Luna Sangrienta.
 */
@Mixin(SkyRenderer.class)
public abstract class BloodMoonSkyMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void rpg$bloodMoonSkyColor(ClientLevel level, float partialTick, Camera camera,
                                       SkyRenderState state, CallbackInfo ci) {
        if (isBloodMoon(level)) {
            state.skyColor = new Vector3f(74.0F / 255.0F, 4.0F / 255.0F, 4.0F / 255.0F);
        }
    }

    @Redirect(
        method = "renderMoon",
        at = @At(value = "NEW", target = "(FFFF)Lorg/joml/Vector4f;")
    )
    private Vector4f rpg$bloodMoonMoonTint(float red, float green, float blue, float alpha) {
        if (isBloodMoon(Minecraft.getInstance().level)) {
            return new Vector4f(1.0F, 0.2F, 0.2F, alpha);
        }
        return new Vector4f(red, green, blue, alpha);
    }

    private static boolean isBloodMoon(Level level) {
        return level != null
            && level.dimension() == Level.OVERWORLD
            && BloodMoonManager.isBloodMoonActive(level);
    }
}
