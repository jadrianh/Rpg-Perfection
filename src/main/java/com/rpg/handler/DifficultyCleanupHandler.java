package com.rpg.handler;

import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;

/**
 * Limpieza de mobs hostiles del mod cuando la dificultad cambia a Pacífica.
 */
public final class DifficultyCleanupHandler {

    private static final Map<ServerLevel, Difficulty> LAST_DIFFICULTY = new HashMap<>();
    private static final AABB WORLD_AABB = new AABB(-3.0E7, -64.0, -3.0E7, 3.0E7, 320.0, 3.0E7);

    private DifficultyCleanupHandler() {
    }

    public static void init() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level instanceof ServerLevel serverLevel) {
                tick(serverLevel);
            }
        });
    }

    private static void tick(ServerLevel level) {
        Difficulty current = level.getDifficulty();
        Difficulty previous = LAST_DIFFICULTY.put(level, current);
        if (previous == null || previous == current) {
            return;
        }
        if (current == Difficulty.PEACEFUL) {
            for (Mob mob : level.getEntitiesOfClass(Mob.class, WORLD_AABB)) {
                if (mob.getType().builtInRegistryHolder().key().identifier().getNamespace().equals(RpgPerfection.MOD_ID)
                        && mob.getType().getCategory() == MobCategory.MONSTER) {
                    mob.discard();
                }
            }
            RpgPerfection.LOGGER.info("Dificultad cambiada a Pacífica: mobs hostiles del mod eliminados en {}.", level.dimension().identifier());
        }
    }
}