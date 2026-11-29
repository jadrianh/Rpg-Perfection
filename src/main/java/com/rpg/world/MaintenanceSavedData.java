package com.rpg.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rpg.RpgPerfection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class MaintenanceSavedData extends SavedData {
    public static final String DEFAULT_REASON = "Servidor en mantenimiento. Estamos configurando el mundo y los NPCs, vuelve en unos minutos.";

    public static final Codec<MaintenanceSavedData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.BOOL.fieldOf("enabled").forGetter(MaintenanceSavedData::isEnabled),
            Codec.STRING.fieldOf("reason").forGetter(MaintenanceSavedData::getReason)
        ).apply(instance, MaintenanceSavedData::new)
    );

    public static final SavedDataType<MaintenanceSavedData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "maintenance"),
        MaintenanceSavedData::new,
        CODEC,
        DataFixTypes.SAVED_DATA_COMMAND_STORAGE
    );

    private boolean enabled;
    private String reason;

    public MaintenanceSavedData() {
        this(false, DEFAULT_REASON);
    }

    public MaintenanceSavedData(boolean enabled, String reason) {
        this.enabled = enabled;
        this.reason = (reason == null || reason.isBlank()) ? DEFAULT_REASON : reason;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        setDirty();
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = (reason == null || reason.isBlank()) ? DEFAULT_REASON : reason;
        setDirty();
    }

    public static MaintenanceSavedData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getDataStorage().computeIfAbsent(TYPE);
        }
        return null;
    }
}