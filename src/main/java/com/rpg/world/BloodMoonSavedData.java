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

/**
 * Estado persistente del evento global "Luna Sangrienta" para el Overworld.
 */
public class BloodMoonSavedData extends SavedData {

    public static final Codec<BloodMoonSavedData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.BOOL.fieldOf("is_active").forGetter(BloodMoonSavedData::isActive),
            Codec.BOOL.fieldOf("was_active_last_night").forGetter(BloodMoonSavedData::wasActiveLastNight),
            Codec.LONG.fieldOf("day_counter").forGetter(BloodMoonSavedData::getDayCounter),
            Codec.LONG.fieldOf("last_evaluated_day").forGetter(BloodMoonSavedData::getLastEvaluatedDay),
            Codec.LONG.fieldOf("last_cleared_day").forGetter(BloodMoonSavedData::getLastClearedDay),
            Codec.LONG.optionalFieldOf("next_blood_moon_day", 0L).forGetter(BloodMoonSavedData::getNextBloodMoonDay)
        ).apply(instance, BloodMoonSavedData::new)
    );

    public static final SavedDataType<BloodMoonSavedData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blood_moon"),
        BloodMoonSavedData::new,
        CODEC,
        DataFixTypes.SAVED_DATA_COMMAND_STORAGE
    );

    private boolean active;
    private boolean wasActiveLastNight;
    private long dayCounter;
    private long lastEvaluatedDay;
    private long lastClearedDay;
    private long nextBloodMoonDay;

    public BloodMoonSavedData() {
        this(false, false, 0L, -1L, -1L, 8L);
    }

    public BloodMoonSavedData(boolean active, boolean wasActiveLastNight, long dayCounter,
                              long lastEvaluatedDay, long lastClearedDay, long nextBloodMoonDay) {
        this.active = active;
        this.wasActiveLastNight = wasActiveLastNight;
        this.dayCounter = dayCounter;
        this.lastEvaluatedDay = lastEvaluatedDay;
        this.lastClearedDay = lastClearedDay;
        this.nextBloodMoonDay = nextBloodMoonDay;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        setDirty();
    }

    public boolean wasActiveLastNight() {
        return wasActiveLastNight;
    }

    public void setWasActiveLastNight(boolean wasActiveLastNight) {
        this.wasActiveLastNight = wasActiveLastNight;
        setDirty();
    }

    public long getDayCounter() {
        return dayCounter;
    }

    public void setDayCounter(long dayCounter) {
        this.dayCounter = dayCounter;
        setDirty();
    }

    public long getLastEvaluatedDay() {
        return lastEvaluatedDay;
    }

    public void setLastEvaluatedDay(long lastEvaluatedDay) {
        this.lastEvaluatedDay = lastEvaluatedDay;
        setDirty();
    }

    public long getLastClearedDay() {
        return lastClearedDay;
    }

    public void setLastClearedDay(long lastClearedDay) {
        this.lastClearedDay = lastClearedDay;
        setDirty();
    }

    public long getNextBloodMoonDay() {
        return nextBloodMoonDay;
    }

    public void setNextBloodMoonDay(long nextBloodMoonDay) {
        this.nextBloodMoonDay = nextBloodMoonDay;
        setDirty();
    }

    public static BloodMoonSavedData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getDataStorage().computeIfAbsent(TYPE);
        }
        return null;
    }
}
