package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.effect.KnockbackResistanceEffect;
import com.rpg.effect.SoulsickEffect;
import com.rpg.effect.TigersBlessingEffect;
import com.rpg.effect.WebbedEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;

public class ModEffects {
    public static final ResourceKey<MobEffect> TIGERS_BLESSING_KEY = ResourceKey.create(
        Registries.MOB_EFFECT,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tigers_blessing")
    );

    public static final Holder<MobEffect> TIGERS_BLESSING = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT,
        TIGERS_BLESSING_KEY.identifier(),
        new TigersBlessingEffect()
    );

    public static final ResourceKey<MobEffect> KNOCKBACK_RESISTANCE_KEY = ResourceKey.create(
        Registries.MOB_EFFECT,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "knockback_resistance")
    );

    public static final Holder<MobEffect> KNOCKBACK_RESISTANCE = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT,
        KNOCKBACK_RESISTANCE_KEY.identifier(),
        new KnockbackResistanceEffect()
    );

    public static final ResourceKey<MobEffect> SOULSICK_KEY = ResourceKey.create(
        Registries.MOB_EFFECT,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "soulsick")
    );

    public static final Holder<MobEffect> SOULSICK = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT,
        SOULSICK_KEY.identifier(),
        new SoulsickEffect()
    );

    public static final ResourceKey<MobEffect> WEBBED_KEY = ResourceKey.create(
        Registries.MOB_EFFECT,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "webbed")
    );

    public static final Holder<MobEffect> WEBBED = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT,
        WEBBED_KEY.identifier(),
        new WebbedEffect()
    );

    public static final ResourceKey<MobEffect> FREEZING_KEY = ResourceKey.create(
        Registries.MOB_EFFECT,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "freezing")
    );

    public static final Holder<MobEffect> FREEZING = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT,
        FREEZING_KEY.identifier(),
        new com.rpg.effect.FreezingEffect()
    );

    public static final ResourceKey<MobEffect> BLEEDING_KEY = ResourceKey.create(
        Registries.MOB_EFFECT,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bleeding")
    );

    public static final Holder<MobEffect> BLEEDING = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT,
        BLEEDING_KEY.identifier(),
        new com.rpg.effect.BleedingEffect()
    );

    public static final ResourceKey<MobEffect> HONEYED_KEY = ResourceKey.create(
        Registries.MOB_EFFECT,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "honeyed")
    );

    public static final Holder<MobEffect> HONEYED = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT,
        HONEYED_KEY.identifier(),
        new com.rpg.effect.HoneyedEffect()
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModEffects inicializado: Efectos nativos registrados.");
    }
}
