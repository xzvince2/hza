package com.hanz.hza.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Zombie;

import java.util.EnumSet;
import java.util.List;

public class SurvivorFleeGoal extends Goal {

    private final SurvivorEntity survivor;
    private LivingEntity threat;
    private int repath;

    public SurvivorFleeGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!survivor.isDry() || survivor.isDowned()) return false;
        LivingEntity t = survivor.getTarget();
        if (t == null && survivor.level() instanceof ServerLevel level) {
            List<Zombie> zs = level.getEntitiesOfClass(Zombie.class, survivor.getBoundingBox().inflate(16.0));
            t = zs.isEmpty() ? null : zs.get(0);
        }
        if (t == null) return false;
        threat = t;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return survivor.isDry() && !survivor.isDowned() && threat != null && threat.isAlive()
                && survivor.distanceToSqr(threat) < 576.0D;
    }

    @Override
    public void start() {
        repath = 0;
    }

    @Override
    public void stop() {
        threat = null;
        survivor.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (threat == null) return;
        if (--repath <= 0) {
            repath = 10;
            double dx = survivor.getX() - threat.getX();
            double dz = survivor.getZ() - threat.getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1.0E-4D) {
                dx = 1.0D;
                dz = 0.0D;
                len = 1.0D;
            }
            survivor.getNavigation().moveTo(
                    survivor.getX() + dx / len * 8.0D,
                    survivor.getY(),
                    survivor.getZ() + dz / len * 8.0D,
                    1.35D);
        }
        survivor.getLookControl().setLookAt(threat, 30.0F, 30.0F);
    }
}