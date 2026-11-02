package com.rpg.registry;

import com.rpg.RpgPerfection;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class ModSoundEvents {
    public static final Identifier TIGER_IDLE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tiger_idle");
    public static final SoundEvent TIGER_IDLE = SoundEvent.createVariableRangeEvent(TIGER_IDLE_ID);

    public static final Identifier TIGER_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tiger_hurt");
    public static final SoundEvent TIGER_HURT = SoundEvent.createVariableRangeEvent(TIGER_HURT_ID);

    public static final Identifier TIGER_ANGRY_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tiger_angry");
    public static final SoundEvent TIGER_ANGRY = SoundEvent.createVariableRangeEvent(TIGER_ANGRY_ID);

    public static final Identifier GRIZZLY_BEAR_IDLE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grizzly_bear_idle");
    public static final SoundEvent GRIZZLY_BEAR_IDLE = SoundEvent.createVariableRangeEvent(GRIZZLY_BEAR_IDLE_ID);

    public static final Identifier GRIZZLY_BEAR_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grizzly_bear_hurt");
    public static final SoundEvent GRIZZLY_BEAR_HURT = SoundEvent.createVariableRangeEvent(GRIZZLY_BEAR_HURT_ID);

    public static final Identifier GRIZZLY_BEAR_DIE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grizzly_bear_die");
    public static final SoundEvent GRIZZLY_BEAR_DIE = SoundEvent.createVariableRangeEvent(GRIZZLY_BEAR_DIE_ID);

    public static final Identifier CROCODILE_IDLE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crocodile_idle");
    public static final SoundEvent CROCODILE_IDLE = SoundEvent.createVariableRangeEvent(CROCODILE_IDLE_ID);

    public static final Identifier CROCODILE_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crocodile_hurt");
    public static final SoundEvent CROCODILE_HURT = SoundEvent.createVariableRangeEvent(CROCODILE_HURT_ID);

    public static final Identifier CROCODILE_BITE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crocodile_bite");
    public static final SoundEvent CROCODILE_BITE = SoundEvent.createVariableRangeEvent(CROCODILE_BITE_ID);

    public static final Identifier CROCODILE_BABY_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crocodile_baby");
    public static final SoundEvent CROCODILE_BABY = SoundEvent.createVariableRangeEvent(CROCODILE_BABY_ID);

    public static final Identifier BOOTS_OF_SWIFTNESS_USE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "boots_of_swiftness_use");
    public static final SoundEvent BOOTS_OF_SWIFTNESS_USE = SoundEvent.createVariableRangeEvent(BOOTS_OF_SWIFTNESS_USE_ID);

    public static final Identifier BOOTS_OF_SWIFTNESS_EQUIP_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "boots_of_swiftness_equip");
    public static final SoundEvent BOOTS_OF_SWIFTNESS_EQUIP = SoundEvent.createVariableRangeEvent(BOOTS_OF_SWIFTNESS_EQUIP_ID);

    public static final Identifier SOUL_LANTERN_USE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "soul_lantern_use");
    public static final SoundEvent SOUL_LANTERN_USE = SoundEvent.createVariableRangeEvent(SOUL_LANTERN_USE_ID);

    public static final Identifier SOUL_LANTERN_EQUIP_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "soul_lantern_equip");
    public static final SoundEvent SOUL_LANTERN_EQUIP = SoundEvent.createVariableRangeEvent(SOUL_LANTERN_EQUIP_ID);

    public static final Identifier ARTIFACT_LEVEL_UP_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "artifact_level_up");
    public static final SoundEvent ARTIFACT_LEVEL_UP = SoundEvent.createVariableRangeEvent(ARTIFACT_LEVEL_UP_ID);

    public static void init() {
        Registry.register(BuiltInRegistries.SOUND_EVENT, TIGER_IDLE_ID, TIGER_IDLE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, TIGER_HURT_ID, TIGER_HURT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, TIGER_ANGRY_ID, TIGER_ANGRY);

        Registry.register(BuiltInRegistries.SOUND_EVENT, GRIZZLY_BEAR_IDLE_ID, GRIZZLY_BEAR_IDLE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, GRIZZLY_BEAR_HURT_ID, GRIZZLY_BEAR_HURT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, GRIZZLY_BEAR_DIE_ID, GRIZZLY_BEAR_DIE);

        Registry.register(BuiltInRegistries.SOUND_EVENT, CROCODILE_IDLE_ID, CROCODILE_IDLE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, CROCODILE_HURT_ID, CROCODILE_HURT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, CROCODILE_BITE_ID, CROCODILE_BITE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, CROCODILE_BABY_ID, CROCODILE_BABY);

        Registry.register(BuiltInRegistries.SOUND_EVENT, BOOTS_OF_SWIFTNESS_USE_ID, BOOTS_OF_SWIFTNESS_USE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, BOOTS_OF_SWIFTNESS_EQUIP_ID, BOOTS_OF_SWIFTNESS_EQUIP);
        Registry.register(BuiltInRegistries.SOUND_EVENT, SOUL_LANTERN_USE_ID, SOUL_LANTERN_USE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, SOUL_LANTERN_EQUIP_ID, SOUL_LANTERN_EQUIP);
        Registry.register(BuiltInRegistries.SOUND_EVENT, ARTIFACT_LEVEL_UP_ID, ARTIFACT_LEVEL_UP);

        RpgPerfection.LOGGER.info("ModSoundEvents inicializado: Sonidos registrados.");
    }
}
