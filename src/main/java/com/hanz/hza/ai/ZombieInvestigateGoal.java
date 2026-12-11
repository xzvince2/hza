package com.hanz.hza.ai;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class ZombieInvestigateGoal extends Goal {

    private final Mob mob;
    private BlockPos target;
    private int nextCheck;
    private int repathTimer;
    private int activeTicks;
    private int signalHops;

    public ZombieInvestigateGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableHearing.get()) return false;
        if (mob.getTarget() != null) return false;
        if (mob.tickCount < nextCheck) return false;
        nextCheck = mob.tickCount + 40 + mob.getRandom().nextInt(40);
        if (!(mob.level() instanceof ServerLevel level)) return false;

        NoiseManager.HordeHit hit = NoiseManager.nearestHorde(level, mob.blockPosition());
        if (hit != null) {
            target = hit.destination;
            signalHops = hit.hops;
            return true;
        }

        int radius = HZAModConfig.noiseHearRadius.get();
        if (HZAModConfig.enableWeatherEffects.get() && level.isRaining()) {
            radius = (int) (radius * HZAModConfig.rainNoiseMuffle.get());
        }
        BlockPos found = NoiseManager.nearest(level, mob.blockPosition(), radius);
        if (found == null) return false;
        target = found;
        signalHops = 0;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!HZAModConfig.enableHearing.get()) return false;
        if (mob.getTarget() != null) return false;
        if (target == null || !(mob.level() instanceof ServerLevel level)) return false;
        if (++activeTicks > 600) return false;
        if (!NoiseManager.isValid(level, target)) return false;
        double maxDist = HZAModConfig.noiseHearRadius.get() * 1.5;
        return mob.blockPosition().distSqr(target) <= maxDist * maxDist;
    }

    @Override
    public void start() {
        activeTicks = 0;
        repathTimer = 0;
        if (signalHops > 0 && target != null
                && mob.level() instanceof ServerLevel level
                && mob.blockPosition().distSqr(target) > 4.0) {
            NoiseManager.relayHorde(level, mob.blockPosition(), target, signalHops - 1);
        }
        moveToTarget();
    }

    @Override
    public void stop() {
        target = null;
        signalHops = 0;
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (target == null) return;
        mob.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        if (mob.blockPosition().distSqr(target) <= 4.0) {
            mob.getNavigation().stop();
        } else if (--repathTimer <= 0 || mob.getNavigation().isDone()) {
            repathTimer = 20 + mob.getRandom().nextInt(20);
            moveToTarget();
        }
    }

    private void moveToTarget() {
        if (target == null) return;
        mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, HZAModConfig.noiseWalkSpeed.get());
    }
}