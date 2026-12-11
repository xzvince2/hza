package com.hanz.hza.ai;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class ZombieLastKnownPositionGoal extends Goal {

    private final Mob mob;
    private BlockPos target;
    private int nextCheck;
    private int repathTimer;
    private int searchTicks;
    private int activeTicks;

    public ZombieLastKnownPositionGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableLastKnownPosition.get()) return false;
        if (mob.getTarget() != null) return false;
        if (mob.tickCount < nextCheck) return false;
        nextCheck = mob.tickCount + 20 + mob.getRandom().nextInt(20);
        if (!(mob.level() instanceof ServerLevel level)) return false;

        CompoundTag tag = mob.getPersistentData();
        if (!tag.contains("hza_lkp_time")) return false;
        if (level.getGameTime() - tag.getLong("hza_lkp_time") > HZAModConfig.lkpMemoryTicks.get()) return false;

        BlockPos pos = BlockPos.containing(tag.getDouble("hza_lkp_x"), tag.getDouble("hza_lkp_y"), tag.getDouble("hza_lkp_z"));
        double maxDist = HZAModConfig.lkpSearchRadius.get();
        if (mob.blockPosition().distSqr(pos) > maxDist * maxDist) return false;

        target = pos;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!HZAModConfig.enableLastKnownPosition.get()) return false;
        if (mob.getTarget() != null) return false;
        if (target == null) return false;
        if (++activeTicks > 400) return false;
        double maxDist = HZAModConfig.lkpSearchRadius.get() * 1.5;
        return mob.blockPosition().distSqr(target) <= maxDist * maxDist;
    }

    @Override
    public void start() {
        activeTicks = 0;
        searchTicks = 0;
        repathTimer = 0;
        moveToTarget();
    }

    @Override
    public void stop() {
        target = null;
        searchTicks = 0;
        mob.getNavigation().stop();
        mob.getPersistentData().remove("hza_lkp_time");
    }

    @Override
    public void tick() {
        if (target == null) return;

        if (mob.blockPosition().distSqr(target) <= 4.0) {
            mob.getNavigation().stop();
            searchTicks++;
            if (searchTicks % 20 == 0) {
                double lx = target.getX() + 0.5 + (mob.getRandom().nextDouble() - 0.5) * 6.0;
                double lz = target.getZ() + 0.5 + (mob.getRandom().nextDouble() - 0.5) * 6.0;
                mob.getLookControl().setLookAt(lx, target.getY() + 1.0, lz);
            }
            if (searchTicks >= HZAModConfig.lkpSearchTicks.get()) {
                target = null;
            }
        } else {
            searchTicks = 0;
            mob.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5);
            if (--repathTimer <= 0 || mob.getNavigation().isDone()) {
                repathTimer = 20 + mob.getRandom().nextInt(20);
                moveToTarget();
            }
        }
    }

    private void moveToTarget() {
        if (target == null) return;
        mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, HZAModConfig.lkpWalkSpeed.get());
    }
}