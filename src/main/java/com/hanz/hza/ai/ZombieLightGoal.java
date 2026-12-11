package com.hanz.hza.ai;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ZombieLightGoal extends Goal {

    private final Mob mob;
    private final Map<BlockPos, Long> visited = new HashMap<>();
    private BlockPos target;
    private int nextCheck;
    private int repathTimer;
    private int arriveTicks;
    private long boredomUntil;

    public ZombieLightGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableLightInvestigation.get()) return false;
        if (mob.getTarget() != null) return false;
        if (mob.tickCount < nextCheck) return false;
        nextCheck = mob.tickCount + 40 + mob.getRandom().nextInt(40);
        if (!(mob.level() instanceof ServerLevel level)) return false;
        if (level.getGameTime() < boredomUntil) return false;

        pruneVisited(level);
        BlockPos found = LightManager.nearest(level, mob.blockPosition(), HZAModConfig.lightRadius.get(), visited.keySet());
        if (found == null) return false;
        target = found;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!HZAModConfig.enableLightInvestigation.get()) return false;
        if (mob.getTarget() != null) return false;
        if (target == null || !(mob.level() instanceof ServerLevel level)) return false;
        if (!LightManager.isValid(level, target)) return false;
        if (NoiseManager.nearest(level, mob.blockPosition(), HZAModConfig.noiseHearRadius.get()) != null) return false;
        if (NoiseManager.nearestHorde(level, mob.blockPosition()) != null) return false;
        double maxDist = HZAModConfig.lightRadius.get() * 1.5;
        return mob.blockPosition().distSqr(target) <= maxDist * maxDist;
    }

    @Override
    public void start() {
        arriveTicks = 0;
        repathTimer = 0;
        moveToTarget();
    }

    @Override
    public void stop() {
        target = null;
        arriveTicks = 0;
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (target == null || !(mob.level() instanceof ServerLevel level)) return;
        mob.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);

        if (mob.blockPosition().distSqr(target) <= 4.0) {
            mob.getNavigation().stop();
            arriveTicks++;
            if (arriveTicks >= HZAModConfig.lightStareTicks.get()) {
                long now = level.getGameTime();
                visited.put(target, now + HZAModConfig.lightRevisitTicks.get());
                LightManager.remove(level, target);
                boredomUntil = now + HZAModConfig.lightBoredomTicks.get();
                target = null;
            }
        } else {
            arriveTicks = 0;
            if (--repathTimer <= 0 || mob.getNavigation().isDone()) {
                repathTimer = 20 + mob.getRandom().nextInt(20);
                moveToTarget();
            }
        }
    }

    private void moveToTarget() {
        if (target == null || !(mob.level() instanceof ServerLevel level)) return;
        mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, HZAModConfig.lightWalkSpeed.get());
    }

    private void pruneVisited(ServerLevel level) {
        long now = level.getGameTime();
        Iterator<Map.Entry<BlockPos, Long>> it = visited.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue() <= now) it.remove();
        }
    }
}