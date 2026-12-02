package com.hanz.hza.ai;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public class ObstacleHandler {

    private final Mob mob;
    private double bestDist = Double.MAX_VALUE;
    private int noProgressTicks;
    private int alternateAttempts;
    private BlockPos breakingPos;
    private int breakTicks;
    private int lastStage = -1;

    public ObstacleHandler(Mob mob) {
        this.mob = mob;
    }

    public boolean isBreaking() {
        return breakingPos != null;
    }

    public boolean tick(ServerLevel level, BlockPos target) {
        if (!HZAModConfig.enableObstacleHandling.get()) return false;
        if (breakingPos != null) return continueBreaking(level);

        double dist = mob.blockPosition().distSqr(target);
        if (dist < bestDist - 1.0) {
            bestDist = dist;
            noProgressTicks = 0;
            alternateAttempts = 0;
        } else {
            noProgressTicks++;
        }

        if (noProgressTicks < HZAModConfig.obstacleStuckTicks.get()) return false;
        if (alternateAttempts < HZAModConfig.obstacleMaxAttempts.get()) return false;
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return false;

        BlockPos obstacle = findBreakable(level, target);
        if (obstacle == null) return false;
        breakingPos = obstacle;
        breakTicks = 0;
        lastStage = -1;
        return true;
    }

    public void moveTo(ServerLevel level, BlockPos target, double speed) {
        if (breakingPos != null) return;

        if (noProgressTicks >= HZAModConfig.obstacleStuckTicks.get()
                && alternateAttempts < HZAModConfig.obstacleMaxAttempts.get()) {
            alternateAttempts++;
            int radius = HZAModConfig.obstacleSearchRadius.get();
            BlockPos origin = mob.blockPosition();
            for (int i = 0; i < 6; i++) {
                int x = origin.getX() + mob.getRandom().nextInt(radius * 2 + 1) - radius;
                int z = origin.getZ() + mob.getRandom().nextInt(radius * 2 + 1) - radius;
                if (!level.hasChunk(x >> 4, z >> 4)) continue;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (mob.getNavigation().moveTo(x + 0.5, y, z + 0.5, speed)) return;
            }
        }

        mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, speed);
    }

    public void reset(ServerLevel level) {
        clearBreaking(level);
        bestDist = Double.MAX_VALUE;
        noProgressTicks = 0;
        alternateAttempts = 0;
    }

    private boolean continueBreaking(ServerLevel level) {
        BlockState state = level.getBlockState(breakingPos);
        if (state.isAir() || !isBreakable(state)
                || mob.blockPosition().distSqr(breakingPos) > 25.0
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            clearBreaking(level);
            return false;
        }

        mob.getNavigation().stop();
        mob.getLookControl().setLookAt(breakingPos.getX() + 0.5, breakingPos.getY() + 0.5, breakingPos.getZ() + 0.5);
        breakTicks++;

        int total = Math.max(1, HZAModConfig.obstacleBreakTicks.get());
        int stage = Math.min(9, breakTicks * 10 / total);
        if (stage != lastStage) {
            level.destroyBlockProgress(mob.getId(), breakingPos, stage);
            lastStage = stage;
        }

        if (breakTicks % 20 == 0) {
            mob.swing(InteractionHand.MAIN_HAND);
            mob.playSound(hitSound(state), 1.0F, 1.0F);
        }

        if (breakTicks >= total) {
            level.destroyBlockProgress(mob.getId(), breakingPos, -1);
            level.destroyBlock(breakingPos, true);
            clearBreaking(level);
            return false;
        }
        return true;
    }

    private void clearBreaking(ServerLevel level) {
        if (breakingPos != null) {
            level.destroyBlockProgress(mob.getId(), breakingPos, -1);
        }
        breakingPos = null;
        breakTicks = 0;
        lastStage = -1;
        noProgressTicks = 0;
        alternateAttempts = 0;
    }

    private BlockPos findBreakable(ServerLevel level, BlockPos target) {
        BlockPos origin = mob.blockPosition();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 0; dy <= 1; dy++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || !isBreakable(state)) continue;
                    if (level.getBlockState(pos.below()).is(state.getBlock())) pos = pos.below();
                    double d = pos.distSqr(target);
                    if (d < bestDist) {
                        bestDist = d;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private static boolean isBreakable(BlockState state) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String id = key.toString();
        for (String rule : HZAModConfig.obstacleBreakBlocks.get()) {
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

    private static SoundEvent hitSound(BlockState state) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key.getPath().contains("glass") ? SoundEvents.GLASS_HIT : SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR;
    }
}