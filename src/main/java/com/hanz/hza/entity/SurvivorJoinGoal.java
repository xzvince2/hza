package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class SurvivorJoinGoal extends Goal {

    private final SurvivorEntity survivor;
    private SurvivorEntity leader;
    private int nextCheck;
    private int repathTimer;

    public SurvivorJoinGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableSurvivorMutualRecruitment.get()) return false;
        if (survivor.isDowned() || survivor.isRecruited() || survivor.isLoner()) return false;
        if (survivor.getGroupId() != 0 || survivor.getTarget() != null) return false;
        if ("bandit".equals(survivor.getFaction())) return false;
        if (survivor.tickCount < nextCheck) return false;
        nextCheck = survivor.tickCount + 100 + survivor.getRandom().nextInt(100);
        if (!(survivor.level() instanceof ServerLevel level)) return false;

        double radius = HZAModConfig.survivorGroupRadius.get();
        SurvivorEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (SurvivorEntity other : level.getEntitiesOfClass(SurvivorEntity.class, survivor.getBoundingBox().inflate(radius))) {
            if (other == survivor || other.getGroupId() == 0) continue;
            if (!other.getFaction().equals(survivor.getFaction())) continue;
            double dist = survivor.distanceToSqr(other);
            if (dist < bestDist) {
                bestDist = dist;
                best = other;
            }
        }
        if (best == null) return false;
        leader = best;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (survivor.isDowned() || survivor.getTarget() != null) return false;
        return leader != null && leader.isAlive() && leader.getGroupId() != 0 && survivor.getGroupId() == 0;
    }

    @Override
    public void start() {
        repathTimer = 0;
    }

    @Override
    public void stop() {
        leader = null;
        survivor.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (leader == null) return;
        survivor.getLookControl().setLookAt(leader, 10.0F, survivor.getMaxHeadXRot());
        if (survivor.distanceToSqr(leader) <= 4.0D) {
            survivor.setGroupId(leader.getGroupId());
            leader = null;
        } else if (--repathTimer <= 0) {
            repathTimer = 10;
            survivor.getNavigation().moveTo(leader, 1.0D);
        }
    }
}