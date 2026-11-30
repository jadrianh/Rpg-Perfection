package com.rpg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Monster.class)
public abstract class MonsterMixin {

    @Inject(method = "checkSurfaceMonstersSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void rpg$allowSurfaceMonstersInDesertCave(
        EntityType<? extends Mob> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random,
        CallbackInfoReturnable<Boolean> cir
    ) {
        Holder<Biome> biome = level.getBiome(pos);
        if (biome.is(com.rpg.caves.worldgen.DesertCaveGeneration.DESERT_CAVE_BIOME)) {
            // En cuevas del desierto, los monstruos adaptados al desierto (Husk, Parched, etc.)
            // deben poder spawnear en la oscuridad subterránea sin requerir ver el cielo.
            // Respetar dificultad Pacífica y reglas estándar de monstruo (luz/oscuridad).
            if (level.getLevel().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
                cir.setReturnValue(false);
                return;
            }
            cir.setReturnValue(Monster.checkMonsterSpawnRules(type, level, reason, pos, random));
        }
    }
}
