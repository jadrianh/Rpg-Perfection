package com.rpg.client.render.light;

import com.rpg.api.artifact.IDynamicLightHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class DynamicLightingEngine {

    public record LightSource(double x, double y, double z, int level, double radius) {}

    private static volatile LightSource[] ACTIVE_SOURCES = new LightSource[0];

    private record TrackedPlayer(
        double x, double y, double z,
        int lightLevel,
        int minSecX, int minSecY, int minSecZ,
        int maxSecX, int maxSecY, int maxSecZ
    ) {}

    private static final Map<UUID, TrackedPlayer> TRACKED = new HashMap<>();

    private DynamicLightingEngine() {}

    public static void clientTick(Minecraft mc) {
        if (mc.level == null) {
            if (!TRACKED.isEmpty()) {
                TRACKED.clear();
                ACTIVE_SOURCES = new LightSource[0];
            }
            return;
        }

        List<LightSource> currentSources = new ArrayList<>();

        for (Player player : mc.level.players()) {
            if (player instanceof IDynamicLightHolder holder) {
                int light = holder.rpg$getDynamicLightLevel();
                UUID uuid = player.getUUID();
                TrackedPlayer prev = TRACKED.get(uuid);

                if (light > 0) {
                    double px = player.getX();
                    double py = player.getY() + 0.65;
                    double pz = player.getZ();
                    double radius = (light >= 15) ? 8.0 : (light >= 14 ? 7.0 : 6.0);

                    currentSources.add(new LightSource(px, py, pz, light, radius));

                    int minSecX = SectionPos.blockToSectionCoord((int) Math.floor(px - radius));
                    int maxSecX = SectionPos.blockToSectionCoord((int) Math.floor(px + radius));
                    int minSecY = SectionPos.blockToSectionCoord((int) Math.floor(py - radius));
                    int maxSecY = SectionPos.blockToSectionCoord((int) Math.floor(py + radius));
                    int minSecZ = SectionPos.blockToSectionCoord((int) Math.floor(pz - radius));
                    int maxSecZ = SectionPos.blockToSectionCoord((int) Math.floor(pz + radius));

                    boolean shouldUpdate = false;
                    if (prev == null || prev.lightLevel != light) {
                        shouldUpdate = true;
                    } else {
                        // Solo al cruzar a otro bloque (evita reconstruir chunks en cada paso)
                        if ((int) Math.floor(px) != (int) Math.floor(prev.x) || (int) Math.floor(py) != (int) Math.floor(prev.y) || (int) Math.floor(pz) != (int) Math.floor(prev.z)) {
                            shouldUpdate = true;
                        }
                    }

                    if (shouldUpdate) {
                        int dirtyMinX = (prev != null) ? Math.min(minSecX, prev.minSecX) : minSecX;
                        int dirtyMaxX = (prev != null) ? Math.max(maxSecX, prev.maxSecX) : maxSecX;
                        int dirtyMinY = (prev != null) ? Math.min(minSecY, prev.minSecY) : minSecY;
                        int dirtyMaxY = (prev != null) ? Math.max(maxSecY, prev.maxSecY) : maxSecY;
                        int dirtyMinZ = (prev != null) ? Math.min(minSecZ, prev.minSecZ) : minSecZ;
                        int dirtyMaxZ = (prev != null) ? Math.max(maxSecZ, prev.maxSecZ) : maxSecZ;

                        markRangeDirty(mc, dirtyMinX, dirtyMinY, dirtyMinZ, dirtyMaxX, dirtyMaxY, dirtyMaxZ);
                        TRACKED.put(uuid, new TrackedPlayer(px, py, pz, light, minSecX, minSecY, minSecZ, maxSecX, maxSecY, maxSecZ));
                    }
                } else if (prev != null) {
                    markRangeDirty(mc, prev.minSecX, prev.minSecY, prev.minSecZ, prev.maxSecX, prev.maxSecY, prev.maxSecZ);
                    TRACKED.remove(uuid);
                }
            }
        }

        java.util.Set<UUID> present = new java.util.HashSet<>();
        for (Player p : mc.level.players()) present.add(p.getUUID());
        TRACKED.keySet().removeIf(id -> !present.contains(id));

        ACTIVE_SOURCES = currentSources.toArray(new LightSource[0]);
    }

    private static void markRangeDirty(Minecraft mc, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        if (mc.level != null) {
            mc.level.setSectionRangeDirty(minX, minY, minZ, maxX, maxY, maxZ);
        }
    }

    public static int getDynamicBlockLight(BlockPos pos) {
        if (pos == null) {
            return 0;
        }

        LightSource[] sources = ACTIVE_SOURCES;
        if (sources.length == 0) {
            return 0;
        }

        int maxLight = 0;
        double bx = pos.getX() + 0.5;
        double by = pos.getY() + 0.5;
        double bz = pos.getZ() + 0.5;

        for (LightSource source : sources) {
            double dx = bx - source.x();
            double dy = by - source.y();
            double dz = bz - source.z();
            double distSq = dx * dx + dy * dy + dz * dz;
            double radius = source.radius();
            if (distSq <= radius * radius) {
                double dist = Math.sqrt(distSq);
                int light = (int) Math.round(source.level() * (1.0 - (dist / radius)));
                if (light > maxLight) {
                    maxLight = light;
                }
            }
        }
        return Math.clamp(maxLight, 0, 15);
    }
}
