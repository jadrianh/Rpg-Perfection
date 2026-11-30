package com.rpg.temperature;

import com.rpg.network.payload.TemperatureSyncPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TemperatureManager {

    private static final Map<UUID, Float> WORLD_TEMPS = new HashMap<>();
    private static final Map<UUID, Float> BODY_TEMPS = new HashMap<>();
    private static final Map<UUID, Long> LAST_DAMAGE = new HashMap<>();
    private static final Map<UUID, Long> COOLDOWN_UNTIL = new HashMap<>();
    /** Temperatura mínima a la que el agua puede enfriar. 10 si el jugador entra ardiendo, 0 si no. */
    private static final Map<UUID, Float> WATER_FLOORS = new HashMap<>();

    private TemperatureManager() {
    }

    public static void init() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level instanceof ServerLevel sl) {
                tick(sl);
            }
        });
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer p) {
                WORLD_TEMPS.remove(p.getUUID());
                BODY_TEMPS.remove(p.getUUID());
                LAST_DAMAGE.remove(p.getUUID());
                WATER_FLOORS.remove(p.getUUID());
                COOLDOWN_UNTIL.put(p.getUUID(), p.level().getGameTime() + 1200L);
                ServerPlayNetworking.send(p, new TemperatureSyncPayload(0f));
            }
        });
    }

    private static void tick(ServerLevel level) {
        if (level.getGameTime() % 20L != 0L) return;
        long gameTime = level.getGameTime();
        for (ServerPlayer player : level.players()) {
            UUID id = player.getUUID();
            // Cooldown post-muerte: 1 minuto con la temperatura fijada a 0
            if (gameTime < COOLDOWN_UNTIL.getOrDefault(id, 0L)) {
                WORLD_TEMPS.put(id, 0f);
                BODY_TEMPS.put(id, 0f);
                ServerPlayNetworking.send(player, new TemperatureSyncPayload(0f));
                continue;
            }

            float worldTemp = WORLD_TEMPS.getOrDefault(id, 0f);
            float bodyTemp = BODY_TEMPS.getOrDefault(id, 0f);
            boolean inWater = player.isInWater();
            boolean inLava = player.isInLava();
            boolean extremeExposure = TemperatureCalculator.isExtremeExposure(player, level);
            NearbySources nearby = null;

            if (!inWater && !inLava) {
                WATER_FLOORS.remove(id);
                nearby = scanNearbySources(player);
                // La lava cercana también cuenta como fuente de calor
                if (!extremeExposure && nearby.lava() == 0) {
                    // Fuera de desierto/helado/Nether la temperatura vuelve a 0
                    worldTemp *= 0.9f;
                }
                worldTemp = Mth.clamp(worldTemp + TemperatureCalculator.computeDelta(player, level), -100f, 100f);
                worldTemp = applyNearbySources(nearby, worldTemp);
            } else {
                worldTemp = applyWaterOrLava(id, worldTemp, bodyTemp, inWater, inLava);
            }

            // La temperatura corporal se acerca gradualmente a la ambiental
            float dampening = worldTemp < 0f
                    ? InsulationHelper.getColdDampening(player)
                    : InsulationHelper.getHeatDampening(player);
            float rate = (inWater || inLava) ? 0.5f : 0.08f * (1f - dampening);
            bodyTemp += (worldTemp - bodyTemp) * rate;
            bodyTemp = Mth.clamp(bodyTemp, -100f, 100f);

            WORLD_TEMPS.put(id, worldTemp);
            BODY_TEMPS.put(id, bodyTemp);

            // Efectos y daño solo dentro de las zonas térmicas y fuera de agua/lava
            boolean dangerousExposure = extremeExposure || (nearby != null && nearby.lava() > 0);
            if (dangerousExposure && !inWater && !inLava) {
                TemperatureEffects.apply(player, bodyTemp);
                applyDamage(player, bodyTemp, gameTime);
            }

            ServerPlayNetworking.send(player, new TemperatureSyncPayload(bodyTemp));
        }
    }

    private static float applyWaterOrLava(UUID id, float worldTemp, float bodyTemp,
                                          boolean inWater, boolean inLava) {
        if (inLava) {
            WATER_FLOORS.remove(id);
            return Mth.clamp(worldTemp + 4f, -100f, 100f);
        }
        if (inWater) {
            // Si entra ardiendo (>50), el agua lo deja entre 5 y 15; si no, como máximo en 0
            Float floor = WATER_FLOORS.get(id);
            if (floor == null) {
                floor = Math.max(worldTemp, bodyTemp) > 50f ? 10f : 0f;
                WATER_FLOORS.put(id, floor);
            }
            if (worldTemp > floor) {
                worldTemp = Math.max(worldTemp - 4f, floor);
            } else if (worldTemp < 0f) {
                worldTemp = Math.min(worldTemp + 1.5f, 0f);
            }
        }
        return Mth.clamp(worldTemp, -100f, 100f);
    }

    private record NearbySources(int water, int lava) {
    }

    /** Agua y lava cercanas: únicos bloques que modifican la temperatura. */
    private static NearbySources scanNearbySources(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        int water = 0;
        int lava = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    var state = player.level().getBlockState(pos.offset(dx, dy, dz));
                    if (state.is(Blocks.WATER)) {
                        water++;
                    } else if (state.is(Blocks.LAVA)) {
                        lava++;
                    }
                }
            }
        }
        return new NearbySources(water, lava);
    }

    private static float applyNearbySources(NearbySources nearby, float worldTemp) {
        if (nearby.water() > 0) {
            float amount = Math.min(1.5f, nearby.water() * 0.15f);
            if (worldTemp > 0f) {
                worldTemp = Math.max(0f, worldTemp - amount);
            } else if (worldTemp < 0f) {
                worldTemp = Math.min(0f, worldTemp + amount);
            }
        }
        if (nearby.lava() > 0) {
            worldTemp += Math.min(2f, nearby.lava() * 0.25f);
        }
        return Mth.clamp(worldTemp, -100f, 100f);
    }

    private static void applyDamage(ServerPlayer player, float bodyTemp, long gameTime) {
        float absTemp = Math.abs(bodyTemp);
        if (absTemp < 50f) return;
        // El intervalo baja conforme sube la temperatura: 10s -> 5s -> 2s -> 1s
        int intervalTicks;
        if (absTemp >= 90f) intervalTicks = 20;
        else if (absTemp >= 80f) intervalTicks = 40;
        else if (absTemp >= 70f) intervalTicks = 100;
        else intervalTicks = 200;
        if (gameTime - LAST_DAMAGE.getOrDefault(player.getUUID(), 0L) < intervalTicks) return;
        // Empieza con 1 corazón y sube hasta 2 corazones; máximo 2 corazones/segundo
        float damage = Mth.clamp((absTemp - 50f) / 10f + 2f, 2f, 4f);
        player.hurt(player.damageSources().generic(), damage);
        LAST_DAMAGE.put(player.getUUID(), gameTime);
    }

    public static void onDisconnect(ServerPlayer player) {
        UUID id = player.getUUID();
        WORLD_TEMPS.remove(id);
        BODY_TEMPS.remove(id);
        LAST_DAMAGE.remove(id);
        WATER_FLOORS.remove(id);
    }
}
