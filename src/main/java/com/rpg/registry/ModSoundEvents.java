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

    public static final Identifier ARTIFACT_LEVEL_UP_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "artifact_level_up");
    public static final SoundEvent ARTIFACT_LEVEL_UP = SoundEvent.createVariableRangeEvent(ARTIFACT_LEVEL_UP_ID);

    // --- Voras Boss Sounds ---
    public static final Identifier VORAS_DEATH_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_death");
    public static final SoundEvent VORAS_DEATH = SoundEvent.createVariableRangeEvent(VORAS_DEATH_ID);

    public static final Identifier VORAS_EGGSAC_BREAK_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_eggsac_break");
    public static final SoundEvent VORAS_EGGSAC_BREAK = SoundEvent.createVariableRangeEvent(VORAS_EGGSAC_BREAK_ID);

    public static final Identifier VORAS_EGGSAC_LAND_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_eggsac_land");
    public static final SoundEvent VORAS_EGGSAC_LAND = SoundEvent.createVariableRangeEvent(VORAS_EGGSAC_LAND_ID);

    public static final Identifier VORAS_LEG_IMPACT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_leg_impact");
    public static final SoundEvent VORAS_LEG_IMPACT = SoundEvent.createVariableRangeEvent(VORAS_LEG_IMPACT_ID);

    public static final Identifier VORAS_LEG_REMOVE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_leg_remove");
    public static final SoundEvent VORAS_LEG_REMOVE = SoundEvent.createVariableRangeEvent(VORAS_LEG_REMOVE_ID);

    public static final Identifier VORAS_RUMBLE_NEAR_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_rumble_near");
    public static final SoundEvent VORAS_RUMBLE_NEAR = SoundEvent.createVariableRangeEvent(VORAS_RUMBLE_NEAR_ID);

    public static final Identifier VORAS_RUMBLE_FAR_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_rumble_far");
    public static final SoundEvent VORAS_RUMBLE_FAR = SoundEvent.createVariableRangeEvent(VORAS_RUMBLE_FAR_ID);

    public static final Identifier VORAS_MAGIC_POOF_LARGE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_magic_poof_large");
    public static final SoundEvent VORAS_MAGIC_POOF_LARGE = SoundEvent.createVariableRangeEvent(VORAS_MAGIC_POOF_LARGE_ID);

    public static final Identifier VORAS_MAGIC_POOF_SMALL_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_magic_poof_small");
    public static final SoundEvent VORAS_MAGIC_POOF_SMALL = SoundEvent.createVariableRangeEvent(VORAS_MAGIC_POOF_SMALL_ID);

    public static final Identifier VORAS_DEATH_SCREAM_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_death_scream");
    public static final SoundEvent VORAS_DEATH_SCREAM = SoundEvent.createVariableRangeEvent(VORAS_DEATH_SCREAM_ID);

    public static final Identifier VORAS_DEATH_SCREAM2_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_death_scream2");
    public static final SoundEvent VORAS_DEATH_SCREAM2 = SoundEvent.createVariableRangeEvent(VORAS_DEATH_SCREAM2_ID);

    public static final Identifier VORAS_IDLE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_idle");
    public static final SoundEvent VORAS_IDLE = SoundEvent.createVariableRangeEvent(VORAS_IDLE_ID);

    public static final Identifier VORAS_SCREAM_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_scream");
    public static final SoundEvent VORAS_SCREAM = SoundEvent.createVariableRangeEvent(VORAS_SCREAM_ID);

    public static final Identifier VORAS_ACID_BURN_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_acid_burn");
    public static final SoundEvent VORAS_ACID_BURN = SoundEvent.createVariableRangeEvent(VORAS_ACID_BURN_ID);

    public static final Identifier VORAS_SWING_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_swing");
    public static final SoundEvent VORAS_SWING = SoundEvent.createVariableRangeEvent(VORAS_SWING_ID);

    public static final Identifier VORAS_WEBS_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_webs");
    public static final SoundEvent VORAS_WEBS = SoundEvent.createVariableRangeEvent(VORAS_WEBS_ID);

    // --- Dungeon Spider Sounds ---
    public static final Identifier WEB_THROW_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "web_throw");
    public static final SoundEvent WEB_THROW = SoundEvent.createVariableRangeEvent(WEB_THROW_ID);

    public static final Identifier WEB_LAND_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "web_land");
    public static final SoundEvent WEB_LAND = SoundEvent.createVariableRangeEvent(WEB_LAND_ID);

    // --- Enchanter Illager Sounds ---
    public static final Identifier ENCHANTER_IDLE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter_idle");
    public static final SoundEvent ENCHANTER_IDLE = SoundEvent.createVariableRangeEvent(ENCHANTER_IDLE_ID);

    public static final Identifier ENCHANTER_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter_hurt");
    public static final SoundEvent ENCHANTER_HURT = SoundEvent.createVariableRangeEvent(ENCHANTER_HURT_ID);

    public static final Identifier ENCHANTER_DEATH_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter_death");
    public static final SoundEvent ENCHANTER_DEATH = SoundEvent.createVariableRangeEvent(ENCHANTER_DEATH_ID);

    public static final Identifier ENCHANTER_ATTACK_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter_attack");
    public static final SoundEvent ENCHANTER_ATTACK = SoundEvent.createVariableRangeEvent(ENCHANTER_ATTACK_ID);

    public static final Identifier ENCHANTER_PRE_ATTACK_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter_pre_attack");
    public static final SoundEvent ENCHANTER_PRE_ATTACK = SoundEvent.createVariableRangeEvent(ENCHANTER_PRE_ATTACK_ID);

    public static final Identifier ENCHANTER_SPELL_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter_spell");
    public static final SoundEvent ENCHANTER_SPELL = SoundEvent.createVariableRangeEvent(ENCHANTER_SPELL_ID);

    public static final Identifier ENCHANTER_BEAM_START_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter_beam_start");
    public static final SoundEvent ENCHANTER_BEAM_START = SoundEvent.createVariableRangeEvent(ENCHANTER_BEAM_START_ID);

    public static final Identifier ENCHANTER_BEAM_LOOP_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter_beam_loop");
    public static final SoundEvent ENCHANTER_BEAM_LOOP = SoundEvent.createVariableRangeEvent(ENCHANTER_BEAM_LOOP_ID);

    // --- Iceologer / Ice Chunk Sounds ---
    public static final Identifier ICECHUNK_HIT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "icechunk_hit");
    public static final SoundEvent ICECHUNK_HIT = SoundEvent.createVariableRangeEvent(ICECHUNK_HIT_ID);

    public static final Identifier ICECHUNK_SUMMON_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "icechunk_summon");
    public static final SoundEvent ICECHUNK_SUMMON = SoundEvent.createVariableRangeEvent(ICECHUNK_SUMMON_ID);

    // --- Treasure Balloon Sounds ---
    public static final Identifier WIND_BLOW_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "wind_blow");
    public static final SoundEvent WIND_BLOW = SoundEvent.createVariableRangeEvent(WIND_BLOW_ID);

    public static final Identifier BALLOON_CHEST_OPEN_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "balloon_chest_open");
    public static final SoundEvent BALLOON_CHEST_OPEN = SoundEvent.createVariableRangeEvent(BALLOON_CHEST_OPEN_ID);

    // --- Satchel Sounds ---
    public static final Identifier SATCHEL_OPEN_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_open");
    public static final SoundEvent SATCHEL_OPEN = SoundEvent.createVariableRangeEvent(SATCHEL_OPEN_ID);

    public static final Identifier SATCHEL_CLOSE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_close");
    public static final SoundEvent SATCHEL_CLOSE = SoundEvent.createVariableRangeEvent(SATCHEL_CLOSE_ID);

    public static final Identifier SATCHEL_EQUIP_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_equip");
    public static final SoundEvent SATCHEL_EQUIP = SoundEvent.createVariableRangeEvent(SATCHEL_EQUIP_ID);

    // --- Marine Mobs Sounds ---
    public static final Identifier CRAB_IDLE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crab_idle");
    public static final SoundEvent CRAB_IDLE = SoundEvent.createVariableRangeEvent(CRAB_IDLE_ID);

    public static final Identifier CRAB_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crab_hurt");
    public static final SoundEvent CRAB_HURT = SoundEvent.createVariableRangeEvent(CRAB_HURT_ID);

    public static final Identifier CRAB_DEATH_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crab_death");
    public static final SoundEvent CRAB_DEATH = SoundEvent.createVariableRangeEvent(CRAB_DEATH_ID);

    public static final Identifier JELLYFISH_IDLE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "jellyfish_idle");
    public static final SoundEvent JELLYFISH_IDLE = SoundEvent.createVariableRangeEvent(JELLYFISH_IDLE_ID);

    public static final Identifier JELLYFISH_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "jellyfish_hurt");
    public static final SoundEvent JELLYFISH_HURT = SoundEvent.createVariableRangeEvent(JELLYFISH_HURT_ID);

    public static final Identifier JELLYFISH_DEATH_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "jellyfish_death");
    public static final SoundEvent JELLYFISH_DEATH = SoundEvent.createVariableRangeEvent(JELLYFISH_DEATH_ID);

    // --- Rat Sounds ---
    public static final Identifier RAT_AMBIENT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rat_ambient");
    public static final SoundEvent RAT_AMBIENT = SoundEvent.createVariableRangeEvent(RAT_AMBIENT_ID);

    public static final Identifier RAT_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rat_hurt");
    public static final SoundEvent RAT_HURT = SoundEvent.createVariableRangeEvent(RAT_HURT_ID);

    public static final Identifier RAT_DEATH_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rat_death");
    public static final SoundEvent RAT_DEATH = SoundEvent.createVariableRangeEvent(RAT_DEATH_ID);

    public static final Identifier RAT_ATTACK_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rat_attack");
    public static final SoundEvent RAT_ATTACK = SoundEvent.createVariableRangeEvent(RAT_ATTACK_ID);

    public static final Identifier RAT_LATCH_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rat_latch");
    public static final SoundEvent RAT_LATCH = SoundEvent.createVariableRangeEvent(RAT_LATCH_ID);

    // --- Deeper Sounds ---
    public static final Identifier DEEPER_PRIMED_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "deeper_primed");
    public static final SoundEvent DEEPER_PRIMED = SoundEvent.createVariableRangeEvent(DEEPER_PRIMED_ID);

    public static final Identifier DEEPER_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "deeper_hurt");
    public static final SoundEvent DEEPER_HURT = SoundEvent.createVariableRangeEvent(DEEPER_HURT_ID);

    public static final Identifier DEEPER_DEATH_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "deeper_death");
    public static final SoundEvent DEEPER_DEATH = SoundEvent.createVariableRangeEvent(DEEPER_DEATH_ID);

    // --- Evendeeper Sounds ---
    public static final Identifier EVENDEEPER_PRIMED_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "evendeeper_primed");
    public static final SoundEvent EVENDEEPER_PRIMED = SoundEvent.createVariableRangeEvent(EVENDEEPER_PRIMED_ID);

    public static final Identifier EVENDEEPER_HURT_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "evendeeper_hurt");
    public static final SoundEvent EVENDEEPER_HURT = SoundEvent.createVariableRangeEvent(EVENDEEPER_HURT_ID);

    public static final Identifier EVENDEEPER_DEATH_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "evendeeper_death");
    public static final SoundEvent EVENDEEPER_DEATH = SoundEvent.createVariableRangeEvent(EVENDEEPER_DEATH_ID);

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
        Registry.register(BuiltInRegistries.SOUND_EVENT, ARTIFACT_LEVEL_UP_ID, ARTIFACT_LEVEL_UP);

        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_DEATH_ID, VORAS_DEATH);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_EGGSAC_BREAK_ID, VORAS_EGGSAC_BREAK);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_EGGSAC_LAND_ID, VORAS_EGGSAC_LAND);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_LEG_IMPACT_ID, VORAS_LEG_IMPACT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_LEG_REMOVE_ID, VORAS_LEG_REMOVE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_RUMBLE_NEAR_ID, VORAS_RUMBLE_NEAR);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_RUMBLE_FAR_ID, VORAS_RUMBLE_FAR);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_MAGIC_POOF_LARGE_ID, VORAS_MAGIC_POOF_LARGE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_MAGIC_POOF_SMALL_ID, VORAS_MAGIC_POOF_SMALL);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_DEATH_SCREAM_ID, VORAS_DEATH_SCREAM);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_DEATH_SCREAM2_ID, VORAS_DEATH_SCREAM2);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_IDLE_ID, VORAS_IDLE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_SCREAM_ID, VORAS_SCREAM);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_ACID_BURN_ID, VORAS_ACID_BURN);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_SWING_ID, VORAS_SWING);
        Registry.register(BuiltInRegistries.SOUND_EVENT, VORAS_WEBS_ID, VORAS_WEBS);

        Registry.register(BuiltInRegistries.SOUND_EVENT, WEB_THROW_ID, WEB_THROW);
        Registry.register(BuiltInRegistries.SOUND_EVENT, WEB_LAND_ID, WEB_LAND);

        Registry.register(BuiltInRegistries.SOUND_EVENT, ENCHANTER_IDLE_ID, ENCHANTER_IDLE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, ENCHANTER_HURT_ID, ENCHANTER_HURT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, ENCHANTER_DEATH_ID, ENCHANTER_DEATH);
        Registry.register(BuiltInRegistries.SOUND_EVENT, ENCHANTER_ATTACK_ID, ENCHANTER_ATTACK);
        Registry.register(BuiltInRegistries.SOUND_EVENT, ENCHANTER_PRE_ATTACK_ID, ENCHANTER_PRE_ATTACK);
        Registry.register(BuiltInRegistries.SOUND_EVENT, ENCHANTER_SPELL_ID, ENCHANTER_SPELL);
        Registry.register(BuiltInRegistries.SOUND_EVENT, ENCHANTER_BEAM_START_ID, ENCHANTER_BEAM_START);
        Registry.register(BuiltInRegistries.SOUND_EVENT, ENCHANTER_BEAM_LOOP_ID, ENCHANTER_BEAM_LOOP);

        Registry.register(BuiltInRegistries.SOUND_EVENT, ICECHUNK_HIT_ID, ICECHUNK_HIT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, ICECHUNK_SUMMON_ID, ICECHUNK_SUMMON);

        Registry.register(BuiltInRegistries.SOUND_EVENT, WIND_BLOW_ID, WIND_BLOW);
        Registry.register(BuiltInRegistries.SOUND_EVENT, BALLOON_CHEST_OPEN_ID, BALLOON_CHEST_OPEN);

        Registry.register(BuiltInRegistries.SOUND_EVENT, SATCHEL_OPEN_ID, SATCHEL_OPEN);
        Registry.register(BuiltInRegistries.SOUND_EVENT, SATCHEL_CLOSE_ID, SATCHEL_CLOSE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, SATCHEL_EQUIP_ID, SATCHEL_EQUIP);

        Registry.register(BuiltInRegistries.SOUND_EVENT, CRAB_IDLE_ID, CRAB_IDLE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, CRAB_HURT_ID, CRAB_HURT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, CRAB_DEATH_ID, CRAB_DEATH);

        Registry.register(BuiltInRegistries.SOUND_EVENT, JELLYFISH_IDLE_ID, JELLYFISH_IDLE);
        Registry.register(BuiltInRegistries.SOUND_EVENT, JELLYFISH_HURT_ID, JELLYFISH_HURT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, JELLYFISH_DEATH_ID, JELLYFISH_DEATH);

        Registry.register(BuiltInRegistries.SOUND_EVENT, RAT_AMBIENT_ID, RAT_AMBIENT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, RAT_HURT_ID, RAT_HURT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, RAT_DEATH_ID, RAT_DEATH);
        Registry.register(BuiltInRegistries.SOUND_EVENT, RAT_ATTACK_ID, RAT_ATTACK);
        Registry.register(BuiltInRegistries.SOUND_EVENT, RAT_LATCH_ID, RAT_LATCH);

        Registry.register(BuiltInRegistries.SOUND_EVENT, DEEPER_PRIMED_ID, DEEPER_PRIMED);
        Registry.register(BuiltInRegistries.SOUND_EVENT, DEEPER_HURT_ID, DEEPER_HURT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, DEEPER_DEATH_ID, DEEPER_DEATH);

        Registry.register(BuiltInRegistries.SOUND_EVENT, EVENDEEPER_PRIMED_ID, EVENDEEPER_PRIMED);
        Registry.register(BuiltInRegistries.SOUND_EVENT, EVENDEEPER_HURT_ID, EVENDEEPER_HURT);
        Registry.register(BuiltInRegistries.SOUND_EVENT, EVENDEEPER_DEATH_ID, EVENDEEPER_DEATH);

        RpgPerfection.LOGGER.info("ModSoundEvents inicializado: Sonidos registrados.");
    }
}
