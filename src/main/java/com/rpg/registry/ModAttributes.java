package com.rpg.registry;

import com.rpg.RpgPerfection;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public class ModAttributes {

    public static final ResourceKey<Attribute> ARTIFACT_COOLDOWN_REDUCTION_KEY = ResourceKey.create(
        Registries.ATTRIBUTE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "artifact_cooldown_reduction")
    );

    public static final Holder<Attribute> ARTIFACT_COOLDOWN_REDUCTION = Registry.registerForHolder(
        BuiltInRegistries.ATTRIBUTE,
        ARTIFACT_COOLDOWN_REDUCTION_KEY,
        new RangedAttribute("attribute.name.rpg.artifact_cooldown_reduction", 0.0, 0.0, 0.75).setSyncable(true)
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModAttributes inicializado: artifact_cooldown_reduction registrado.");
    }
}
