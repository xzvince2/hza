package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Zombie;

import java.util.EnumSet;

public class SurvivorSleepGoal extends Goal {

    private final SurvivorEntity survivor;
    private BlockPos bed;
    private int nextCheck;

    public SurvivorSleepGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableSurvivorSleep.get()) return false;
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        if (!(survivor.level() instanceof ServerLevel level) || level.isDay()) return false;
        if (survivor.tickCount < nextCheck) return false;
        nextCheck = survivor.tickCount + 100;
        bed = findBed(level);
        return bed != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        if (!(survivor.level() instanceof ServerLevel level)) return false;
        return !level.isDay() && !threatNear(level);
    }

    @Override
    public void start() {
        if (bed != null) {
            survivor.getNavigation().moveTo(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        survivor.setSleeping(false);
        survivor.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (bed == null || !(survivor.level() instanceof ServerLevel level)) return;
        if (threatNear(level)) {
            survivor.setSleeping(false);
            bed = null;
            return;
        }
        if (survivor.blockPosition().distSqr(bed) <= 4.0) {
            survivor.getNavigation().stop();
            survivor.setSleeping(true);
        } else if (survivor.getNavigation().isDone()) {
            survivor.getNavigation().moveTo(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5, 1.0);
        }
    }

    private boolean threatNear(ServerLevel level) {
        return !level.getEntitiesOfClass(Zombie.class,
                survivor.getBoundingBox().inflate(HZAModConfig.survivorWakeRadius.get())).isEmpty();
    }

    private BlockPos findBed(ServerLevel level) {
        int r = HZAModConfig.survivorBedSearchRadius.get();
        BlockPos base = survivor.blockPosition();
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                for (int y = -2; y <= 2; y++) {
                    BlockPos p = base.offset(x, y, z);
                    if (level.getBlockState(p).is(BlockTags.BEDS)) return p;
                }
            }
        }
        return null;
    }
}