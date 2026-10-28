package com.rpg.entity.npc.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

public class NpcSoundRegistry {

    public record SoundEntry(String id, String label, String soundEventId) {
        @Override
        public String toString() {
            return label;
        }
    }

    public static final List<SoundEntry> PRESETS = List.of(
        new SoundEntry("default", "§ePredeterminado", "minecraft:entity.villager.ambient"),
        new SoundEntry("none", "§7Silencio (Ninguno)", "none"),
        new SoundEntry("villager_ambient", "§fAldeano (Hmm)", "minecraft:entity.villager.ambient"),
        new SoundEntry("villager_yes", "§aAldeano (Aprobación)", "minecraft:entity.villager.yes"),
        new SoundEntry("villager_no", "§cAldeano (Negación)", "minecraft:entity.villager.no"),
        new SoundEntry("villager_trade", "§2Aldeano (Comercio)", "minecraft:entity.villager.trade"),
        new SoundEntry("anvil_step", "§6Yunque (Paso)", "minecraft:block.anvil.step"),
        new SoundEntry("anvil_use", "§6Yunque (Golpe)", "minecraft:block.anvil.use"),
        new SoundEntry("bell", "§eCampana", "minecraft:block.bell.use"),
        new SoundEntry("chime", "§dCampanilla (Chime)", "minecraft:block.note_block.chime"),
        new SoundEntry("flute", "§bFlauta", "minecraft:block.note_block.flute"),
        new SoundEntry("experience", "§aExperiencia", "minecraft:entity.experience_orb.pickup"),
        new SoundEntry("levelup", "§6Subida de Nivel", "minecraft:entity.player.levelup"),
        new SoundEntry("enchant", "§5Mesa de Encantos", "minecraft:block.enchantment_table.use"),
        new SoundEntry("chest_open", "§eApertura de Cofre", "minecraft:block.chest.open"),
        new SoundEntry("wood_break", "§6Madera", "minecraft:block.wood.break"),
        new SoundEntry("stone_break", "§7Piedra", "minecraft:block.stone.break"),
        new SoundEntry("arrow_hit", "§cImpacto de Flecha", "minecraft:entity.arrow.hit_player"),
        new SoundEntry("portal", "§5Portal Mágico", "minecraft:block.portal.travel"),
        new SoundEntry("allay", "§bEspíritu Allay", "minecraft:entity.allay.ambient_with_item")
    );

    public static SoundEntry getById(String id) {
        if (id == null || id.isBlank()) return PRESETS.get(0);
        for (SoundEntry entry : PRESETS) {
            if (entry.id().equalsIgnoreCase(id) || entry.soundEventId().equalsIgnoreCase(id)) {
                return entry;
            }
        }
        return new SoundEntry(id, id, id);
    }

    public static SoundEvent resolveSound(String soundEventId) {
        if (soundEventId == null || soundEventId.isBlank() || "default".equalsIgnoreCase(soundEventId)) {
            return SoundEvents.VILLAGER_AMBIENT;
        }
        if ("none".equalsIgnoreCase(soundEventId) || "silent".equalsIgnoreCase(soundEventId)) {
            return null;
        }

        try {
            Identifier id = Identifier.parse(soundEventId.contains(":") ? soundEventId : "minecraft:" + soundEventId);
            SoundEvent event = BuiltInRegistries.SOUND_EVENT.getValue(id);
            if (event != null) return event;
            return SoundEvent.createVariableRangeEvent(id);
        } catch (Exception e) {
            return SoundEvents.VILLAGER_AMBIENT;
        }
    }
}
