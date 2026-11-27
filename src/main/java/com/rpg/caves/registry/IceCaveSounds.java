package com.rpg.caves.registry;

import com.rpg.RpgPerfection;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class IceCaveSounds {

    public static final Identifier YAK_IDLE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "yak_idle");
    public static final SoundEvent YAK_IDLE = SoundEvent.createVariableRangeEvent(YAK_IDLE_ID);

    public static final Identifier YAK_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "yak_hurt");
    public static final SoundEvent YAK_HURT = SoundEvent.createVariableRangeEvent(YAK_HURT_ID);

    public static void init() {
        Registry.register(BuiltInRegistries.SOUND_EVENT, YAK_IDLE_ID, YAK_IDLE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, YAK_HURT_ID, YAK_HURT);

        RpgPerfection.LOGGER.info("IceCaveSounds inicializado: Sonidos de Ice Cave registrados.");
    }
}
