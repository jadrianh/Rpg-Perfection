package com.rpg.mixin;

import com.rpg.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {

    @Inject(method = "getMobsAt", at = @At("RETURN"), cancellable = true)
    private void rpg$addIllagersToOutpost(Level level, StructureManager structureManager, MobCategory category, BlockPos pos, CallbackInfoReturnable<WeightedList<MobSpawnSettings.SpawnerData>> cir) {
        if (category == MobCategory.MONSTER) {
            WeightedList<MobSpawnSettings.SpawnerData> list = cir.getReturnValue();
            if (list != null && !list.isEmpty()) {
                List<Weighted<MobSpawnSettings.SpawnerData>> unwrapped = list.unwrap();
                boolean isOutpost = false;
                for (Weighted<MobSpawnSettings.SpawnerData> entry : unwrapped) {
                    if (entry.value().type() == EntityTypes.PILLAGER) {
                        isOutpost = true;
                        break;
                    }
                }

                if (isOutpost) {
                    WeightedList.Builder<MobSpawnSettings.SpawnerData> builder = WeightedList.builder();
                    // Saqueadores clásicos: patrulla de infantería
                    builder.add(new MobSpawnSettings.SpawnerData(EntityTypes.PILLAGER, UniformInt.of(1, 2)), 6);
                    // Encantador: soporte arcano
                    builder.add(new MobSpawnSettings.SpawnerData(ModEntities.ENCHANTER, ConstantInt.of(1)), 4);
                    // Iceologer: control de hielo y témpanos
                    builder.add(new MobSpawnSettings.SpawnerData(ModEntities.ICEOLOGER, ConstantInt.of(1)), 3);
                    // Ilusionista: tirador y señor de los reflejos
                    builder.add(new MobSpawnSettings.SpawnerData(EntityTypes.ILLUSIONER, ConstantInt.of(1)), 3);
                    cir.setReturnValue(builder.build());
                }
            }
        }
    }
}
