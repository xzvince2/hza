package com.hanz.hza.entity;

import com.hanz.hza.compat.TaczCompat;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class SurvivorGunGoal extends Goal {

    private final SurvivorEntity survivor;
    private LivingEntity target;
    private int seeTime;
    private int drawTimer;
    private int failures;
    private int reloadPause;
    private int commitTimer;
    private boolean firstReloadDone;
    private float aimYaw;
    private float aimPitch;

    public SurvivorGunGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableSurvivorGuns.get()) return false;
        if (!TaczCompat.available()) return false;
        if (survivor.isDowned()) return false;
        if (survivor.isDry()) return false;
        if (!TaczCompat.isGun(survivor.getMainHandItem())) return false;
        LivingEntity t = survivor.getTarget();
        if (t == null || !t.isAlive()) return false;
        this.target = t;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !survivor.isDowned() && survivor.getTarget() != null
                && !survivor.isDry()
                && TaczCompat.isGun(survivor.getMainHandItem());
    }

    @Override
    public void start() {
        seeTime = 0;
        drawTimer = 0;
        failures = 0;
        reloadPause = 0;
        commitTimer = 20;
        firstReloadDone = false;
        TaczCompat.draw(survivor);
    }

    @Override
    public void stop() {
        target = null;
        survivor.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity current = survivor.getTarget();
        if (current == null) {
            target = null;
            return;
        }
        if (commitTimer > 0) commitTimer--;
        if (!target.isAlive() || (target != current && commitTimer <= 0)) {
            target = current;
            commitTimer = 20;
        }

        double distSqr = survivor.distanceToSqr(target);
        seeTime = survivor.getSensing().hasLineOfSight(target) ? seeTime + 1 : 0;

        boolean reloading = reloadPause > 0;

        if (reloading || distSqr < 64.0D) {
            kiteAway();
        } else if (distSqr > 196.0D) {
            survivor.getNavigation().moveTo(target, 1.1D);
        } else {
            survivor.getNavigation().stop();
        }

        aim();

        if (--drawTimer <= 0) {
            drawTimer = 60;
            TaczCompat.draw(survivor);
        }

        if (reloading) {
            reloadPause--;
            return;
        }

        if (!firstReloadDone) {
            firstReloadDone = true;
            TaczCompat.reload(survivor);
            reloadPause = 40;
            return;
        }

        if (seeTime < 3 || distSqr > 400.0D) return;

        if (TaczCompat.shoot(survivor, aimYaw, aimPitch)) {
            failures = 0;
        } else {
            failures++;
            if (failures >= 40) {
                failures = 0;
                if (!survivor.hasAmmo()) {
                    survivor.setDry(true);
                } else {
                    TaczCompat.reload(survivor);
                    reloadPause = 40;
                }
            }
        }
    }

    private void kiteAway() {
        double dx = survivor.getX() - target.getX();
        double dz = survivor.getZ() - target.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) {
            dx = 1.0D;
            dz = 0.0D;
            len = 1.0D;
        }
        survivor.getNavigation().moveTo(
                survivor.getX() + dx / len * 6.0D,
                survivor.getY(),
                survivor.getZ() + dz / len * 6.0D,
                1.25D);
    }

    private void aim() {
        double dx = target.getX() - survivor.getX();
        double dy = target.getY(0.5D) - survivor.getEyeY();
        double dz = target.getZ() - survivor.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        aimYaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        aimPitch = (float) (-(Mth.atan2(dy, horizontal) * (180.0D / Math.PI)));
        survivor.getLookControl().setLookAt(target, 90.0F, 90.0F);
    }
}