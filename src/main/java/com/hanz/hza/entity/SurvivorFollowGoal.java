package com.hanz.hza.entity;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

public class SurvivorFollowGoal extends Goal {

    private final SurvivorEntity survivor;
    private Player owner;
    private int repathTimer;

    public SurvivorFollowGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!survivor.isRecruited() || survivor.isDowned()) return false;
        Player player = survivor.getOwner();
        if (player == null || player.isSpectator()) return false;
        if (survivor.distanceToSqr(player) < 9.0D) return false;
        this.owner = player;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!survivor.isRecruited() || survivor.isDowned()) return false;
        if (owner == null || owner.isSpectator()) return false;
        return survivor.distanceToSqr(owner) > 9.0D;
    }

    @Override
    public void start() {
        repathTimer = 0;
    }

    @Override
    public void stop() {
        owner = null;
        survivor.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (owner == null) return;
        survivor.getLookControl().setLookAt(owner, 10.0F, survivor.getMaxHeadXRot());
        if (--repathTimer <= 0) {
            repathTimer = 10;
            survivor.getNavigation().moveTo(owner, 1.1D);
        }
    }
}