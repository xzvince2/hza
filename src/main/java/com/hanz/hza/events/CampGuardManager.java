package com.hanz.hza.events;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.data.HzaStructureData;
import com.hanz.hza.entity.SurvivorEntity;
import com.hanz.hza.init.HzaEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class CampGuardManager {

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getChunk() instanceof LevelChunk chunk)) return;
        if (!HZAModConfig.enableCampGuards.get()) return;

        Map<Structure, StructureStart> starts = chunk.getAllStarts();
        if (starts.isEmpty()) return;

        for (Map.Entry<Structure, StructureStart> entry : starts.entrySet()) {
            StructureStart start = entry.getValue();
            if (start == null || !start.isValid()) continue;
            ResourceLocation id = level.registryAccess()
                    .registryOrThrow(Registries.STRUCTURE).getKey(entry.getKey());
            if (id == null || !HZAModConfig.campGuardStructures.get().contains(id.toString())) continue;

            BoundingBox bb = start.getBoundingBox();
            String key = id + "|" + bb.minX() + "," + bb.minY() + "," + bb.minZ();
            HzaStructureData data = level.getDataStorage()
                    .computeIfAbsent(HzaStructureData::load, HzaStructureData::new, "hza_structures");
            if (!data.populated.add(key)) continue;
            data.setDirty();
            spawnGuards(level, bb);
        }
    }

    private static void spawnGuards(ServerLevel level, BoundingBox bb) {
        int count = HZAModConfig.campGuardCount.get();
        for (int i = 0; i < count; i++) {
            int x = bb.minX() + 1 + level.random.nextInt(Math.max(1, bb.getXSpan() - 2));
            int z = bb.minZ() + 1 + level.random.nextInt(Math.max(1, bb.getZSpan() - 2));
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            SurvivorEntity guard = new SurvivorEntity(HzaEntities.SURVIVOR.get(), level);
            guard.moveTo(x + 0.5D, y, z + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            guard.setGuard(true);
            level.addFreshEntityWithPassengers(guard);
        }
    }
}