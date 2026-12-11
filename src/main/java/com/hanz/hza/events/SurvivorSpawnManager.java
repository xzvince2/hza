package com.hanz.hza.events;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.entity.SurvivorEntity;
import com.hanz.hza.init.HzaEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.entity.Entity;
import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class SurvivorSpawnManager {

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (!HZAModConfig.enableSurvivorSpawning.get()) return;

        if (level.getGameTime() % HZAModConfig.survivorSpawnInterval.get() == 0) {
            for (ServerPlayer player : level.players()) {
                if (player.isSpectator()) continue;
                trySpawn(level, player);
            }
        }

        if (level.getGameTime() % 600 == 0) {
            purge(level);
        }
    }

    private static void trySpawn(ServerLevel level, ServerPlayer player) {
        if (level.random.nextFloat() >= HZAModConfig.survivorSpawnChance.get()) return;

        int count = level.getEntitiesOfClass(SurvivorEntity.class, player.getBoundingBox().inflate(48.0)).size();
        if (count >= HZAModConfig.survivorMaxPerPlayer.get()) return;

        double angle = level.random.nextDouble() * Math.PI * 2.0;
        int dist = 16 + level.random.nextInt(16);
        int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
        int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
        if (!level.hasChunk(x >> 4, z >> 4)) return;

        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = BlockPos.containing(x, y, z);

        SurvivorEntity survivor = HzaEntities.SURVIVOR.get().create(level);
        if (survivor == null) return;
        survivor.moveTo(x + 0.5, y, z + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
        survivor.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
        level.addFreshEntity(survivor);
    }

    private static void purge(ServerLevel level) {
        double dist = HZAModConfig.survivorPurgeDistance.get();
        List<SurvivorEntity> candidates = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            if (e instanceof SurvivorEntity s) candidates.add(s);
        }
        for (SurvivorEntity survivor : candidates) {
            if (survivor.isRecruited() || survivor.isDowned() || survivor.isGuard()) continue;
            if (level.getNearestPlayer(survivor, dist) == null) {
                survivor.discard();
            }
        }
    }
}