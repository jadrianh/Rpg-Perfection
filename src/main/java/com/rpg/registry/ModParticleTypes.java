package com.rpg.registry;

import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class ModParticleTypes {

    public static final SimpleParticleType SOUL_ASCENDING = FabricParticleTypes.simple(true);
    public static final SimpleParticleType CRIMSON_ASCENDING = FabricParticleTypes.simple(true);

    public static void init() {
        Registry.register(
            BuiltInRegistries.PARTICLE_TYPE,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "soul_ascending"),
            SOUL_ASCENDING
        );
        Registry.register(
            BuiltInRegistries.PARTICLE_TYPE,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crimson_ascending"),
            CRIMSON_ASCENDING
        );
    }
}
