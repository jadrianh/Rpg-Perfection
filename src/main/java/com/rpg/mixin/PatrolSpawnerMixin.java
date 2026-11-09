package com.rpg.mixin;

import com.rpg.entity.illager.EnchanterEntity;
import com.rpg.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PatrolSpawner.class)
public class PatrolSpawnerMixin {

    @Inject(method = "spawnPatrolMember", at = @At("HEAD"), cancellable = true)
    private void rpg$spawnEnchanterInPatrol(ServerLevel level, BlockPos pos, RandomSource random, boolean isLeader, CallbackInfoReturnable<Boolean> cir) {
        // Un 25% de los miembros que no son líderes en patrullas de saqueadores pueden ser un Enchanter
        if (!isLeader && random.nextFloat() < 0.25F) {
            BlockState state = level.getBlockState(pos);
            if (NaturalSpawner.isValidEmptySpawnBlock(level, pos, state, state.getFluidState(), ModEntities.ENCHANTER)
                && PatrollingMonster.checkPatrollingMonsterSpawnRules(ModEntities.ENCHANTER, level, EntitySpawnReason.PATROL, pos, random)) {
                EnchanterEntity enchanter = ModEntities.ENCHANTER.create(level, EntitySpawnReason.PATROL);
                if (enchanter != null) {
                    enchanter.setPos(pos.getX(), pos.getY(), pos.getZ());
                    enchanter.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
                    level.addFreshEntityWithPassengers(enchanter);
                    cir.setReturnValue(true);
                }
            }
        }
    }
}
