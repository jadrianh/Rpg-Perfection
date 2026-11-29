package com.rpg.world;

import com.rpg.network.payload.BloodMoonSyncPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.level.Level;

/**
 * Ciclo global de la Luna Sangrienta y sincronización con los clientes.
 */
public final class BloodMoonManager {

    public static final long DAY_LENGTH = 24000L;
    public static final long START_TIME = 13000L;
    public static final long END_TIME = 23000L;
    private static final float NATURAL_CHANCE = 0.125F;

    private static volatile boolean clientActive;

    private BloodMoonManager() {
    }

    public static void init() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.dimension() == Level.OVERWORLD) {
                tick(level);
            }
        });
    }

    /**
     * Consulta universal: funciona tanto en servidor como en cliente.
     * Fuera del Overworld el evento nunca está activo.
     */
    public static boolean isBloodMoonActive(Level level) {
        if (level == null) {
            return false;
        }
        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }
        if (level.isClientSide()) {
            return clientActive;
        }
        BloodMoonSavedData data = BloodMoonSavedData.get(level);
        return data != null && data.isActive();
    }

    public static void setClientActive(boolean active) {
        clientActive = active;
    }

    private static final long FREQUENCY = 8L;

    public static void tick(ServerLevel level) {
        BloodMoonSavedData data = BloodMoonSavedData.get(level);
        if (data == null) {
            return;
        }

        long dayTime = level.getOverworldClockTime();
        long currentDay = dayTime / DAY_LENGTH;
        long timeOfDay = dayTime % DAY_LENGTH;
        boolean isNight = timeOfDay >= START_TIME && timeOfDay < END_TIME;

        if (data.isActive() && !isNight) {
            data.setActive(false);
            data.setWasActiveLastNight(true);
            data.setDirty();
            broadcast(level, false);
        }

        if (isNight && currentDay != data.getLastEvaluatedDay()) {
            data.setLastEvaluatedDay(currentDay);

            // Inicializar proxima luna si aun no se ha establecido
            if (data.getNextBloodMoonDay() <= 0) {
                long _bmDay = level.getOverworldClockTime() / DAY_LENGTH;
        data.setNextBloodMoonDay(_bmDay + 8 + level.getRandom().nextInt(6) + 1);
            }

            if (!data.isActive() && currentDay >= data.getNextBloodMoonDay()) {
                activate(level, true);
            } else {
                data.setDirty();
            }
        }

        if (!isNight && currentDay != data.getLastClearedDay()) {
            data.setLastClearedDay(currentDay);
            data.setWasActiveLastNight(data.isActive() ? true : data.wasActiveLastNight());
            if (data.isActive()) {
                data.setActive(false);
                data.setDirty();
                broadcast(level, false);
            } else {
                data.setDirty();
            }
        }
    }

    /**
     * Activa el evento. Devuelve false si ya estaba activo.
     */
    public static boolean activate(ServerLevel level, boolean announce) {
        BloodMoonSavedData data = BloodMoonSavedData.get(level);
        if (data == null || data.isActive()) {
            return false;
        }

        data.setActive(true);
        data.setDayCounter(Math.max(1L, data.getDayCounter()));
        long _bmDay = level.getOverworldClockTime() / DAY_LENGTH;
        data.setNextBloodMoonDay(_bmDay + 8 + level.getRandom().nextInt(6) + 1);
        data.setDirty();

        broadcast(level, true);

        if (announce) {
            Component message = Component.translatable("bloodmoon.start")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
            for (ServerPlayer player : level.players()) {
                player.sendSystemMessage(message, false);
                player.playSound(SoundEvents.WITHER_SPAWN, 1.0F, 0.55F);
            }
        }
        return true;
    }

    public static void deactivate(ServerLevel level) {
        BloodMoonSavedData data = BloodMoonSavedData.get(level);
        if (data == null || !data.isActive()) {
            return;
        }

        data.setActive(false);
        data.setDirty();
        broadcast(level, false);
    }

    /**
     * Adelanta el reloj del mundo al anochecer conservando el día actual.
     */
    public static void advanceClockToDusk(ServerLevel level) {
        MinecraftServer server = level.getServer();
        Holder<net.minecraft.world.clock.WorldClock> clock = server.registryAccess()
            .get(WorldClocks.OVERWORLD)
            .orElse(null);
        if (clock == null) {
            return;
        }

        long totalTicks = server.clockManager().getInstance(clock).totalTicks();
        long currentDayTime = Math.floorMod(totalTicks, DAY_LENGTH);
        long target = totalTicks - currentDayTime + START_TIME;
        if (target != totalTicks) {
            server.clockManager().setTotalTicks(clock, target);
        }
    }

    public static void syncToPlayer(ServerPlayer player) {
        syncToPlayer(player, player.level());
    }

    public static void syncToPlayer(ServerPlayer player, Level level) {
        ServerPlayNetworking.send(player, new BloodMoonSyncPayload(isBloodMoonActive(level)));
    }

    public static void broadcast(ServerLevel level, boolean active) {
        BloodMoonSyncPayload payload = new BloodMoonSyncPayload(active);
        for (ServerPlayer player : level.players()) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
