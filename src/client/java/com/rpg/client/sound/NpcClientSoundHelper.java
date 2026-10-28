package com.rpg.client.sound;

import com.rpg.entity.npc.registry.NpcSoundRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;

public final class NpcClientSoundHelper {

    private NpcClientSoundHelper() {}

    public static void playPreview(NpcSoundRegistry.SoundEntry entry) {
        if (entry == null || "none".equalsIgnoreCase(entry.id())) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            SoundEvent sound = NpcSoundRegistry.resolveSound(entry.soundEventId());
            if (sound != null) {
                mc.player.playSound(sound, 1.0f, 1.0f);
            }
        }
    }
}
