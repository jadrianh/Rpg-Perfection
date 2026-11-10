package com.rpg.client.combat;

import com.rpg.network.payload.RageSyncS2CPayload;
import net.minecraft.util.Mth;

/**
 * Estado del sistema de Furia en el cliente.
 * Almacena bajas, duración restante, fase actual y maneja la transición suave del overlay visual.
 */
public final class ClientRageState {

    private static int killCount = 0;
    private static int remainingTicks = 0;
    private static int maxTicks = 160;
    private static int phase = 0;
    private static boolean active = false;

    private static float overlayAlpha = 0.0f;

    private ClientRageState() {}

    public static void update(RageSyncS2CPayload payload) {
        killCount = payload.killCount();
        remainingTicks = payload.remainingTicks();
        maxTicks = Math.max(1, payload.maxTicks());
        phase = payload.phase();
        active = payload.active();

        if (!active) {
            killCount = 0;
            phase = 0;
        }
    }

    public static void clientTick() {
        if (active) {
            if (remainingTicks > 0) {
                remainingTicks--;
            } else {
                active = false;
                phase = 0;
                killCount = 0;
            }
        }

        // Cálculo del alpha objetivo según la fase de combate activa
        float targetAlpha = 0.0f;
        if (active && phase > 0) {
            targetAlpha = switch (phase) {
                case 1 -> 0.22f;
                case 2 -> 0.42f;
                case 3 -> 0.65f;
                default -> 0.0f;
            };
        }

        // Interpolación suave del vignette
        if (overlayAlpha < targetAlpha) {
            overlayAlpha += (targetAlpha - overlayAlpha) * 0.08f;
        } else if (overlayAlpha > targetAlpha) {
            overlayAlpha = Math.max(0.0f, overlayAlpha - 0.015f);
        }

        if (overlayAlpha < 0.002f) {
            overlayAlpha = 0.0f;
        }
    }

    public static boolean isActive() {
        return active && remainingTicks > 0;
    }

    public static int getKillCount() {
        return killCount;
    }

    public static int getRemainingTicks() {
        return remainingTicks;
    }

    public static int getMaxTicks() {
        return maxTicks;
    }

    public static int getPhase() {
        return phase;
    }

    public static float getOverlayAlpha() {
        return overlayAlpha;
    }

    public static float getProgress() {
        if (maxTicks <= 0) return 0.0f;
        return Mth.clamp((float) remainingTicks / (float) maxTicks, 0.0f, 1.0f);
    }

    public static void reset() {
        killCount = 0;
        remainingTicks = 0;
        phase = 0;
        active = false;
        overlayAlpha = 0.0f;
    }
}
