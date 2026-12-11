package com.hanz.hza.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

public class HzaStructureData extends SavedData {

    public final Set<String> populated = new HashSet<>();

    public HzaStructureData() {
    }

    public static HzaStructureData load(CompoundTag tag) {
        HzaStructureData data = new HzaStructureData();
        ListTag list = tag.getList("populated", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            data.populated.add(list.getString(i));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String key : populated) {
            list.add(StringTag.valueOf(key));
        }
        tag.put("populated", list);
        return tag;
    }
}