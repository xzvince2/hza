package com.hanz.hza.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class ApocalypseSavedData extends SavedData {
    private static final String DATA_NAME = "hza_apocalypse_data";

    public int daysElapsed = 0;
    public int lastDayTime = 0;
    public int lastAnnouncedDay = -1;
    public int forcedBloodMoon = -1;
    public int suppressedDay = -1;
    public boolean bloodMoonActive = false;

    public static ApocalypseSavedData get(ServerLevel level) {
        // Single authoritative dataset stored in the overworld, shared by all dimensions.
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(tag -> {
            ApocalypseSavedData data = new ApocalypseSavedData();
            if (tag != null) {
                data.daysElapsed = tag.getInt("DaysElapsed");
                data.lastDayTime = tag.getInt("LastDayTime");
                data.lastAnnouncedDay = tag.getInt("LastAnnouncedDay");
                data.forcedBloodMoon = tag.getInt("ForcedBloodMoon");
                data.suppressedDay = tag.getInt("SuppressedDay");
                data.bloodMoonActive = tag.getBoolean("BloodMoonActive");
            }
            return data;
        }, ApocalypseSavedData::new, DATA_NAME);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("DaysElapsed", daysElapsed);
        tag.putInt("LastDayTime", lastDayTime);
        tag.putInt("LastAnnouncedDay", lastAnnouncedDay);
        tag.putInt("ForcedBloodMoon", forcedBloodMoon);
        tag.putInt("SuppressedDay", suppressedDay);
        tag.putBoolean("BloodMoonActive", bloodMoonActive);
        return tag;
    }
}