package com.rpg.mixin;

import com.rpg.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {

    @Inject(method = "getMobsAt", at = @At("RETURN"), cancellable = true)
    private void rpg$addEnchanterToOutpost(Level level, StructureManager structureManager, MobCategory category, BlockPos pos, CallbackInfoReturnable<WeightedList<MobSpawnSettings.SpawnerData>> cir) {
        if (category == MobCategory.MONSTER) {
            WeightedList<MobSpawnSettings.SpawnerData> list = cir.getReturnValue();
            if (list != null && !list.isEmpty()) {
                if (structureManager.getStructureWithPieceAt(pos, holder -> holder.is(BuiltinStructures.PILLAGER_OUTPOST)).isValid()) {
                    List<Weighted<MobSpawnSettings.SpawnerData>> unwrapped = list.unwrap();
                    boolean hasPillager = false;
                    for (Weighted<MobSpawnSettings.SpawnerData> entry : unwrapped) {
                        if (entry.value().type() == EntityTypes.PILLAGER) {
                            hasPillager = true;
                            break;
                        }
                    }

                    if (hasPillager) {
                        WeightedList.Builder<MobSpawnSettings.SpawnerData> builder = WeightedList.builder();
                        for (Weighted<MobSpawnSettings.SpawnerData> entry : unwrapped) {
                            builder.add(entry.value(), entry.weight() * 4);
                        }
                        builder.add(new MobSpawnSettings.SpawnerData(ModEntities.ENCHANTER, ConstantInt.of(1)), 1);
                        cir.setReturnValue(builder.build());
                    }
                }
            }
        }
    }
}
