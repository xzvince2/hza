package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class SurvivorGuardGoal extends Goal {

    private final SurvivorEntity survivor;

    public SurvivorGuardGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!survivor.isGuard() || survivor.isRecruited()) return false;
        if (survivor.isDowned() || survivor.isSleeping()) return false;
        if (survivor.getTarget() != null) return false;
        BlockPos home = survivor.getGuardHome();
        if (home == null) return false;
        return survivor.distanceToSqr(Vec3.atCenterOf(home)) > radiusSq();
    }

    @Override
    public boolean canContinueToUse() {
        if (survivor.getTarget() != null) return false;
        BlockPos home = survivor.getGuardHome();
        if (home == null) return false;
        return survivor.distanceToSqr(Vec3.atCenterOf(home)) > radiusSq() * 0.25D;
    }

    @Override
    public void start() {
        BlockPos home = survivor.getGuardHome();
        survivor.getNavigation().moveTo(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D, 1.1D);
    }

    @Override
    public void stop() {
        survivor.getNavigation().stop();
    }

    private double radiusSq() {
        double r = HZAModConfig.campGuardRadius.get();
        return r * r;
    }
}