package com.rpg.mixin;

import com.rpg.entity.illager.EnchanterEntity;
import com.rpg.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Raid.class)
public abstract class RaidMixin {

    @Shadow
    private int groupsSpawned;

    @Shadow
    public abstract void joinRaid(ServerLevel level, int wave, Raider raider, BlockPos pos, boolean isLeader);

    @Inject(method = "spawnGroup", at = @At("TAIL"))
    private void rpg$spawnEnchanterInRaid(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        // Los Enchanters aparecen a partir de la oleada 2 para dar soporte al escuadrón de asalto
        if (this.groupsSpawned >= 2) {
            int count = (this.groupsSpawned >= 5 && level.getDifficulty() == Difficulty.HARD) ? 2 : 1;
            for (int i = 0; i < count; i++) {
                EnchanterEntity enchanter = ModEntities.ENCHANTER.create(level, EntitySpawnReason.EVENT);
                if (enchanter != null) {
                    this.joinRaid(level, this.groupsSpawned, enchanter, pos, false);
                }
            }
        }
    }
}
