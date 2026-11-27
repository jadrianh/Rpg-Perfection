package com.rpg.handler;

import com.rpg.world.BloodMoonManager;
import net.minecraft.world.level.Level;

public class BloodMoonHandler {
    /**
     * Compatibilidad con el helper existente. El estado real lo gestiona BloodMoonManager.
     */
    public static boolean isBloodMoon(Level level) {
        return BloodMoonManager.isBloodMoonActive(level);
    }

    public static boolean isDay(Level level) {
        if (level == null) return true;
        long timeInDay = level.getOverworldClockTime() % 24000L;
        return timeInDay < 13000L || timeInDay > 23000L;
    }
}
