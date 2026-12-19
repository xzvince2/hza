package com.hanz.hza.data

import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.saveddata.SavedData

class ApocalypseSavedData : SavedData() {
    @JvmField var daysElapsed: Int = 0
    @JvmField var lastDayTime: Int = 0
    @JvmField var lastAnnouncedDay: Int = -1
    @JvmField var forcedBloodMoon: Int = -1
    @JvmField var suppressedDay: Int = -1
    @JvmField var bloodMoonActive: Boolean = false

    override fun save(tag: CompoundTag): CompoundTag {
        tag.putInt("DaysElapsed", daysElapsed)
        tag.putInt("LastDayTime", lastDayTime)
        tag.putInt("LastAnnouncedDay", lastAnnouncedDay)
        tag.putInt("ForcedBloodMoon", forcedBloodMoon)
        tag.putInt("SuppressedDay", suppressedDay)
        tag.putBoolean("BloodMoonActive", bloodMoonActive)
        return tag
    }

    companion object {
        private const val DATA_NAME = "hza_apocalypse_data"

        @JvmStatic
        fun get(level: ServerLevel): ApocalypseSavedData {
            // Single authoritative dataset stored in the overworld, shared by all dimensions.
            val overworld = level.server.overworld()
            return overworld.dataStorage.computeIfAbsent({ tag: CompoundTag? ->
                val data = ApocalypseSavedData()
                if (tag != null) {
                    data.daysElapsed = tag.getInt("DaysElapsed")
                    data.lastDayTime = tag.getInt("LastDayTime")
                    data.lastAnnouncedDay = tag.getInt("LastAnnouncedDay")
                    data.forcedBloodMoon = tag.getInt("ForcedBloodMoon")
                    data.suppressedDay = tag.getInt("SuppressedDay")
                    data.bloodMoonActive = tag.getBoolean("BloodMoonActive")
                }
                data
            }, { ApocalypseSavedData() }, DATA_NAME)
        }
    }
}
