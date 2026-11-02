package com.rpg.client.render.zoom;

import net.minecraft.util.Mth;

public final class SpyglassZoomHandler {

    private static boolean zooming = false;
    private static float currentZoomMultiplier = 1.0f;
    private static final float TARGET_ZOOM_MULTIPLIER = 0.2f;

    private SpyglassZoomHandler() {}

    public static boolean isZooming() {
        return zooming;
    }

    public static void setZooming(boolean value) {
        zooming = value;
    }

    public static void clientTick() {
        float target = zooming ? TARGET_ZOOM_MULTIPLIER : 1.0f;
        currentZoomMultiplier = Mth.lerp(0.35f, currentZoomMultiplier, target);
    }

    public static float getFovMultiplier() {
        return currentZoomMultiplier;
    }
}
