package com.hanz.hza.ai;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class LightManager {

    private static final int STEP = 4;
    private static final int VERTICAL = 8;
    private static final int MAX_PER_PLAYER = 16;

    private static final int[][] NEIGHBOURS = {
            {0, 0, 0}, {0, 1, 0}, {0, -1, 0},
            {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}
    };

    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> LIGHTS = new HashMap<>();

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (!HZAModConfig.enableLightInvestigation.get()) return;
        if (level.getGameTime() % HZAModConfig.lightScanInterval.get() != 0) return;

        if (HZAModConfig.lightOnlyAtNight.get()) {
            long time = level.getDayTime() % 24000L;
            if (time < 13000L || time >= 23000L) return;
        }

        for (ServerPlayer player : level.players()) {
            scanAround(level, player);
        }
    }

    private static void scanAround(ServerLevel level, ServerPlayer player) {
        int radius = HZAModConfig.lightRadius.get();
        int minLight = HZAModConfig.lightMinLevel.get();
        int linger = HZAModConfig.lightLingerTicks.get();
        int px = player.getBlockX();
        int py = player.getBlockY();
        int pz = player.getBlockZ();

        Set<BlockPos> found = new java.util.HashSet<>();

        for (int x = px - radius; x <= px + radius; x += STEP) {
            for (int z = pz - radius; z <= pz + radius; z += STEP) {
                if (!level.hasChunk(x >> 4, z >> 4)) continue;
                for (int y = py - VERTICAL; y <= py + VERTICAL; y += STEP) {
                    BlockPos sample = BlockPos.containing(x, y, z);
                    int light = level.getBrightness(LightLayer.BLOCK, sample);
                    if (light < minLight) continue;

                    BlockPos peak = climb(level, sample, light);
                    BlockPos source = findLightBlock(level, peak);
                    if (source == null || !found.add(source)) continue;

                    addLight(level, source, linger);
                    if (found.size() >= MAX_PER_PLAYER) return;
                }
            }
        }
    }

    private static void addLight(ServerLevel level, BlockPos pos, int lingerTicks) {
        LIGHTS.computeIfAbsent(level.dimension(), k -> new HashMap<>())
                .put(pos.immutable(), level.getGameTime() + lingerTicks);
    }

    private static BlockPos climb(ServerLevel level, BlockPos start, int startLight) {
        BlockPos current = start;
        int light = startLight;
        for (int i = 0; i < 16; i++) {
            BlockPos best = null;
            int bestLight = light;
            for (int j = 1; j < NEIGHBOURS.length; j++) {
                int[] d = NEIGHBOURS[j];
                BlockPos next = current.offset(d[0], d[1], d[2]);
                int value = level.getBrightness(LightLayer.BLOCK, next);
                if (value > bestLight) {
                    bestLight = value;
                    best = next;
                }
            }
            if (best == null) break;
            current = best;
            light = bestLight;
        }
        return current;
    }

    private static BlockPos findLightBlock(ServerLevel level, BlockPos center) {
        for (int[] d : NEIGHBOURS) {
            BlockPos pos = center.offset(d[0], d[1], d[2]);
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            if (isLightBlock(state)) return pos;
        }
        return null;
    }

    private static boolean isLightBlock(BlockState state) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String id = key.toString();
        for (String rule : HZAModConfig.lightBlocks.get()) {
            if (rule == null || rule.isEmpty()) continue;
            if (rule.endsWith("*")) {
                if (id.startsWith(rule.substring(0, rule.length() - 1))) return true;
            } else if (rule.startsWith("*")) {
                if (id.endsWith(rule.substring(1))) return true;
            } else if (rule.equals(id)) {
                return true;
            }
        }
        return false;
    }

    public static BlockPos nearest(ServerLevel level, BlockPos from, int radius, Set<BlockPos> exclude) {
        Map<BlockPos, Long> lights = LIGHTS.get(level.dimension());
        if (lights == null || lights.isEmpty()) return null;
        long now = level.getGameTime();
        lights.values().removeIf(expiry -> expiry <= now);
        BlockPos best = null;
        double bestDist = radius * (double) radius;
        for (BlockPos pos : lights.keySet()) {
            if (exclude != null && exclude.contains(pos)) continue;
            double dist = from.distSqr(pos);
            if (dist <= bestDist) {
                bestDist = dist;
                best = pos;
            }
        }
        return best;
    }

    public static boolean isValid(ServerLevel level, BlockPos pos) {
        Map<BlockPos, Long> lights = LIGHTS.get(level.dimension());
        if (lights == null) return false;
        Long expiry = lights.get(pos);
        return expiry != null && expiry > level.getGameTime();
    }

    public static void remove(ServerLevel level, BlockPos pos) {
        Map<BlockPos, Long> lights = LIGHTS.get(level.dimension());
        if (lights != null) lights.remove(pos);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LIGHTS.clear();
    }
}