package com.rpg.caves.worldgen.structure;

import com.rpg.RpgPerfection;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.StructureType;

public class ModStructureTypes {

    public static final StructureType<CaveJigsawStructure> CAVE_JIGSAW = () -> CaveJigsawStructure.CODEC;

    public static void init() {
        Registry.register(
            BuiltInRegistries.STRUCTURE_TYPE,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cave_jigsaw"),
            CAVE_JIGSAW
        );
        RpgPerfection.LOGGER.info("ModStructureTypes inicializado: tipo cave_jigsaw registrado para colocacion subterranea en recamaras.");
    }
}
