package com.hanz.hza.ai;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class ScentManager {

    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> SCENTS = new HashMap<>();

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (!HZAModConfig.enableFoodScent.get()) return;

        long now = level.getGameTime();
        Map<BlockPos, Long> scents = SCENTS.get(level.dimension());
        if (scents != null && !scents.isEmpty()) {
            scents.values().removeIf(lastSeen -> now - lastSeen > HZAModConfig.scentLingerTicks.get());
        }

        if (now % HZAModConfig.scentScanInterval.get() != 0) return;

        int radius = HZAModConfig.scentRadius.get();
        int chunkRadius = (radius >> 4) + 1;
        for (ServerPlayer player : level.players()) {
            int pcx = player.getBlockX() >> 4;
            int pcz = player.getBlockZ() >> 4;
            for (int cx = pcx - chunkRadius; cx <= pcx + chunkRadius; cx++) {
                for (int cz = pcz - chunkRadius; cz <= pcz + chunkRadius; cz++) {
                    LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                    if (chunk == null) continue;
                    for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                        BlockPos pos = entry.getKey();
                        if (Math.abs(pos.getX() - player.getBlockX()) > radius) continue;
                        if (Math.abs(pos.getZ() - player.getBlockZ()) > radius) continue;
                        if (Math.abs(pos.getY() - player.getBlockY()) > 16) continue;
                        if (!hasFood(entry.getValue())) continue;
                        SCENTS.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(pos.immutable(), now);
                    }
                }
            }

            if (HZAModConfig.thiefEatDroppedFood.get()) {
                for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(radius))) {
                    if (!isFood(item.getItem())) continue;
                    SCENTS.computeIfAbsent(level.dimension(), k -> new HashMap<>())
                            .put(item.blockPosition().immutable(), now);
                }
            }
        }
    }

    private static boolean hasFood(BlockEntity be) {
        boolean allowAny = HZAModConfig.thiefRaidContainers.get() || be instanceof AbstractFurnaceBlockEntity;
        if (allowAny && be instanceof Container container) {
            for (int i = 0; i < container.getContainerSize(); i++) {
                if (isFood(container.getItem(i))) return true;
            }
        }
        if (be instanceof CampfireBlockEntity campfire) {
            for (ItemStack stack : campfire.getItems()) {
                if (isFood(stack)) return true;
            }
        }
        return false;
    }

    private static boolean isFood(ItemStack stack) {
        return !stack.isEmpty() && stack.isEdible();
    }

    public static BlockPos nearest(ServerLevel level, BlockPos from, int radius) {
        Map<BlockPos, Long> scents = SCENTS.get(level.dimension());
        if (scents == null || scents.isEmpty()) return null;
        long now = level.getGameTime();
        scents.values().removeIf(lastSeen -> now - lastSeen > HZAModConfig.scentLingerTicks.get());
        BlockPos best = null;
        double bestDist = radius * (double) radius;
        for (BlockPos pos : scents.keySet()) {
            double dist = from.distSqr(pos);
            if (dist <= bestDist) {
                bestDist = dist;
                best = pos;
            }
        }
        return best;
    }

    public static boolean isValid(ServerLevel level, BlockPos pos) {
        Map<BlockPos, Long> scents = SCENTS.get(level.dimension());
        return scents != null && scents.containsKey(pos);
    }

    public static void remove(ServerLevel level, BlockPos pos) {
        Map<BlockPos, Long> scents = SCENTS.get(level.dimension());
        if (scents != null) scents.remove(pos);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        SCENTS.clear();
    }
}