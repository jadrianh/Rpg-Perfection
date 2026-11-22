package com.rpg.handler;

import com.rpg.entity.cave.DeeperEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Handler desacoplado para gestionar la destrucción de bloques producida por explosiones de Creepers.
 * - Creepers clásicos (vanilla): reducen notablemente la destrucción de bloques para proteger el terreno.
 * - Deeper: explosión estándar vanilla con destrucción normal (radio 3).
 * - Evendeeper: explosión abisal masiva y destructiva (radio 5).
 */
public final class CreeperExplosionHandler {

    private CreeperExplosionHandler() {}

    public static void handleExplosionBlocks(Entity source, Vec3 center, List<BlockPos> blocks) {
        if (blocks == null || blocks.isEmpty() || !(source instanceof Creeper)) {
            return;
        }

        // Si es un Creeper clásico vanilla (no Deeper ni Evendeeper):
        // Reducir la destrucción de bloques drásticamente, manteniendo intacto el daño a entidades.
        // Solo rompe los bloques más inmediatos bajo sus pies (distancia <= 1.5 bloques del centro).
        if (!(source instanceof DeeperEntity)) {
            blocks.removeIf(pos -> pos.distToCenterSqr(center) > 2.25D);
        }
    }
}
