package com.hanz.hza.ai;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class MigrationManager {

    private static final Logger LOGGER = LogManager.getLogger();

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (!HZAModConfig.enableMigration.get()) return;
        if (level.getGameTime() % HZAModConfig.migrationCheckInterval.get() != 0) return;

        int threshold = HZAModConfig.migrationPopulationThreshold.get();
        for (ServerPlayer player : level.players()) {
            List<Zombie> nearby = level.getEntitiesOfClass(Zombie.class, player.getBoundingBox().inflate(64.0));
            if (nearby.size() < threshold) continue;
            double scale = Math.min(3.0, nearby.size() / (double) threshold);
            if (level.random.nextDouble() >= HZAModConfig.migrationBaseChance.get() * scale) continue;
            startMigration(level, nearby);
        }
    }

    private static void startMigration(ServerLevel level, List<Zombie> nearby) {
        Zombie leader = null;
        for (Zombie zombie : nearby) {
            if (zombie.getTarget() != null) continue;
            if (zombie.getPersistentData().contains("hza_migrate_until")) continue;
            leader = zombie;
            break;
        }
        if (leader == null) return;

        int distance = HZAModConfig.migrationDistance.get();
        double angle = level.random.nextDouble() * Math.PI * 2.0;
        int x = leader.getBlockX() + (int) Math.round(Math.cos(angle) * distance);
        int z = leader.getBlockZ() + (int) Math.round(Math.sin(angle) * distance);
        if (!level.hasChunk(x >> 4, z >> 4)) return;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos destination = BlockPos.containing(x, y, z);

        double radius = HZAModConfig.migrationGroupRadius.get();
        int max = HZAModConfig.migrationMaxGroupSize.get();
        long until = level.getGameTime() + HZAModConfig.migrationDurationTicks.get();
        int count = 0;

        for (Zombie zombie : level.getEntitiesOfClass(Zombie.class, leader.getBoundingBox().inflate(radius))) {
            if (count >= max) break;
            if (zombie.getTarget() != null) continue;
            CompoundTag tag = zombie.getPersistentData();
            if (tag.contains("hza_migrate_until")) continue;
            tag.putDouble("hza_migrate_x", destination.getX() + 0.5);
            tag.putDouble("hza_migrate_y", destination.getY());
            tag.putDouble("hza_migrate_z", destination.getZ() + 0.5);
            tag.putLong("hza_migrate_until", until);
            count++;
        }

        if (count > 0 && HZAModConfig.archetypeDebugLogging.get()) {
            LOGGER.info("[HZA] Migration: {} zombies heading to {}, {}, {}", count,
                    destination.getX(), destination.getY(), destination.getZ());
        }
    }
}