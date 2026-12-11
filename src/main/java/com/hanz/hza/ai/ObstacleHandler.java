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
import net.minecraft.world.phys.Vec3;

public class ObstacleHandler {

    private final Mob mob;
    private BlockPos lastPos;
    private int stuckTicks;
    private int cooldown;
    private BlockPos breakingPos;
    private int breakTicks;
    private int lastStage = -1;

    public ObstacleHandler(Mob mob) {
        this.mob = mob;
    }

    public boolean isBreaking() {
        return breakingPos != null;
    }

    public boolean tick(ServerLevel level) {
        if (!HZAModConfig.enableObstacleHandling.get()) return false;
        if (breakingPos != null) return continueBreaking(level);
        if (cooldown > 0) {
            cooldown--;
            return false;
        }

        boolean tryingToMove = !mob.getNavigation().isDone();

        if (HZAModConfig.smartAiMode.get() && HZAModConfig.enableLadderClimbing.get()
                && tryingToMove && mob.onClimbable()) {
            Vec3 motion = mob.getDeltaMovement();
            if (mob.getRandom().nextFloat() >= HZAModConfig.ladderSlipChance.get()) {
                mob.setDeltaMovement(motion.x, 0.18D, motion.z);
            }
            mob.fallDistance = 0.0F;
            stuckTicks = 0;
            return true;
        }

        BlockPos now = mob.blockPosition();
        if (tryingToMove && lastPos != null && now.distSqr(lastPos) <= 2.0) {
            stuckTicks++;
        } else {
            stuckTicks = 0;
            lastPos = now;
        }

        if (stuckTicks < HZAModConfig.obstacleStuckTicks.get()) return false;
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return false;

        BlockPos block = findBreakable(level);
        if (block == null) {
            cooldown = 20;
            stuckTicks = 0;
            return false;
        }

        breakingPos = block;
        breakTicks = 0;
        lastStage = -1;
        return true;
    }

    public void moveTo(ServerLevel level, BlockPos target, double speed) {
        if (breakingPos != null) return;
        mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, speed);
    }

    public void reset(ServerLevel level) {
        clearBreaking(level);
        stuckTicks = 0;
        cooldown = 0;
        lastPos = null;
    }

    private boolean continueBreaking(ServerLevel level) {
        BlockState state = level.getBlockState(breakingPos);
        if (state.isAir() || !isBreakable(state)
                || mob.blockPosition().distSqr(breakingPos) > 9.0
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            clearBreaking(level);
            cooldown = 20;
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
            cooldown = 10;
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
        stuckTicks = 0;
    }

    private BlockPos findBreakable(ServerLevel level) {
        BlockPos origin = mob.blockPosition();
        Vec3 look = mob.getLookAngle();
        int radius = Math.max(1, Math.min(4, HZAModConfig.obstacleSearchRadius.get()));

        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = 0; dy <= 1; dy++) {
                    if (dx == 0 && dz == 0 && dy == 0) continue;
                    BlockPos pos = origin.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || !isBreakable(state)) continue;
                    if (level.getBlockState(pos.below()).is(state.getBlock())) pos = pos.below();

                    double dist = Math.sqrt(dx * dx + dz * dz);
                    double ahead = (dx * look.x + dz * look.z) / Math.max(0.001, dist);
                    double score = dist - ahead;
                    if (score < bestScore) {
                        bestScore = score;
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