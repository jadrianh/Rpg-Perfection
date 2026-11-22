package com.rpg.handler;

import net.minecraft.world.level.Level;

public class BloodMoonHandler {
    /**
     * Determina si actualmente está activa la Luna Sangrienta.
     * En Vanilla / RPG Perfection corresponde a la noche de luna llena (fase lunar 0).
     */
    public static boolean isBloodMoon(Level level) {
        if (level == null) {
            return false;
        }
        long time = level.getOverworldClockTime();
        long timeInDay = time % 24000L;
        boolean isNight = timeInDay >= 13000L && timeInDay <= 23000L;
        int moonPhase = (int) ((time / 24000L) % 8L);
        return isNight && moonPhase == 0;
    }

    public static boolean isDay(Level level) {
        if (level == null) return true;
        long timeInDay = level.getOverworldClockTime() % 24000L;
        return timeInDay < 13000L || timeInDay > 23000L;
    }
}
