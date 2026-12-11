package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.LightLayer;

import java.util.EnumSet;

public class SurvivorCaveGoal extends Goal {

    private final SurvivorEntity survivor;
    private BlockPos target;
    private int nextCheck;
    private int hideTicks;

    public SurvivorCaveGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableSurvivorCaveHiding.get()) return false;
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        if (survivor.tickCount < nextCheck) return false;
        nextCheck = survivor.tickCount + 300 + survivor.getRandom().nextInt(300);
        if (!(survivor.level() instanceof ServerLevel level)) return false;
        target = findDarkSpot(level);
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        return target != null && hideTicks < 400;
    }

    @Override
    public void start() {
        hideTicks = 0;
        move();
    }

    @Override
    public void stop() {
        target = null;
        survivor.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (target == null) return;
        hideTicks++;
        if (survivor.blockPosition().distSqr(target) <= 4.0D) {
            survivor.getNavigation().stop();
        } else if (hideTicks % 20 == 0) {
            move();
        }
    }

    private void move() {
        if (target != null) {
            survivor.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0D);
        }
    }

    private BlockPos findDarkSpot(ServerLevel level) {
        BlockPos origin = survivor.blockPosition();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (int x = -8; x <= 8; x += 2) {
            for (int z = -8; z <= 8; z += 2) {
                for (int y = 2; y >= -12; y -= 2) {
                    BlockPos pos = origin.offset(x, y, z);
                    if (!level.getBlockState(pos).isAir()) continue;
                    if (!level.getBlockState(pos.above()).isAir()) continue;
                    if (level.getBrightness(LightLayer.BLOCK, pos) > 3) continue;
                    if (level.canSeeSky(pos)) continue;
                    if (!level.getBlockState(pos.below()).isSolidRender(level, pos.below())) continue;
                    double dist = origin.distSqr(pos);
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }
}