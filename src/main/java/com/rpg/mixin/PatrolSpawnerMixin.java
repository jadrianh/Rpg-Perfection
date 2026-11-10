package com.rpg.mixin;

import com.rpg.entity.illager.EnchanterEntity;
import com.rpg.entity.illager.IceologerEntity;
import com.rpg.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.monster.illager.Illusioner;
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
    private void rpg$spawnIllagersInPatrol(ServerLevel level, BlockPos pos, RandomSource random, boolean isLeader, CallbackInfoReturnable<Boolean> cir) {
        if (!isLeader) {
            float roll = random.nextFloat();
            BlockState state = level.getBlockState(pos);

            // 20% probabilidad: Enchanter (apoyo arcano en patrulla)
            if (roll < 0.20F) {
                if (NaturalSpawner.isValidEmptySpawnBlock(level, pos, state, state.getFluidState(), ModEntities.ENCHANTER)
                    && PatrollingMonster.checkPatrollingMonsterSpawnRules(ModEntities.ENCHANTER, level, EntitySpawnReason.PATROL, pos, random)) {
                    EnchanterEntity enchanter = ModEntities.ENCHANTER.create(level, EntitySpawnReason.PATROL);
                    if (enchanter != null) {
                        enchanter.setPos(pos.getX(), pos.getY(), pos.getZ());
                        enchanter.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
                        level.addFreshEntityWithPassengers(enchanter);
                        cir.setReturnValue(true);
                        return;
                    }
                }
            }
            // 15% probabilidad: Iceologer (control helado)
            else if (roll < 0.35F) {
                if (NaturalSpawner.isValidEmptySpawnBlock(level, pos, state, state.getFluidState(), ModEntities.ICEOLOGER)
                    && PatrollingMonster.checkPatrollingMonsterSpawnRules(ModEntities.ICEOLOGER, level, EntitySpawnReason.PATROL, pos, random)) {
                    IceologerEntity iceologer = ModEntities.ICEOLOGER.create(level, EntitySpawnReason.PATROL);
                    if (iceologer != null) {
                        iceologer.setPos(pos.getX(), pos.getY(), pos.getZ());
                        iceologer.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
                        level.addFreshEntityWithPassengers(iceologer);
                        cir.setReturnValue(true);
                        return;
                    }
                }
            }
            // 10% probabilidad: Ilusionista (francotirador con clones)
            else if (roll < 0.45F) {
                if (NaturalSpawner.isValidEmptySpawnBlock(level, pos, state, state.getFluidState(), EntityTypes.ILLUSIONER)
                    && PatrollingMonster.checkPatrollingMonsterSpawnRules(EntityTypes.ILLUSIONER, level, EntitySpawnReason.PATROL, pos, random)) {
                    Illusioner illusioner = EntityTypes.ILLUSIONER.create(level, EntitySpawnReason.PATROL);
                    if (illusioner != null) {
                        illusioner.setPos(pos.getX(), pos.getY(), pos.getZ());
                        illusioner.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
                        level.addFreshEntityWithPassengers(illusioner);
                        cir.setReturnValue(true);
                        return;
                    }
                }
            }
        }
    }
}
