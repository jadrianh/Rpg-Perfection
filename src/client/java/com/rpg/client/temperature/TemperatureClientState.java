package com.rpg.client.temperature;

public final class TemperatureClientState {
    private static float target = 0f;
    private static float smoothed = 0f;

    private TemperatureClientState() {
    }

    public static void set(float value) {
        target = value;
    }

    public static void reset() {
        target = 0f;
        smoothed = 0f;
    }

    public static float get() {
        // Suavizado gradual para evitar cambios abruptos
        smoothed += (target - smoothed) * 0.05f;
        return smoothed;
    }

    public static float getTarget() {
        return target;
    }
}