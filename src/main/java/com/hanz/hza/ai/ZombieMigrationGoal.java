package com.hanz.hza.ai;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class ZombieMigrationGoal extends Goal {

    private final Mob mob;
    private BlockPos target;
    private int nextCheck;
    private int repathTimer;

    public ZombieMigrationGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableMigration.get()) return false;
        if (mob.getTarget() != null) return false;
        if (mob.tickCount < nextCheck) return false;
        nextCheck = mob.tickCount + 40 + mob.getRandom().nextInt(40);
        if (!(mob.level() instanceof ServerLevel level)) return false;
        if (distracted(level)) return false;

        CompoundTag tag = mob.getPersistentData();
        if (!tag.contains("hza_migrate_until")) return false;
        if (tag.getLong("hza_migrate_until") <= level.getGameTime()) {
            tag.remove("hza_migrate_until");
            return false;
        }

        target = BlockPos.containing(tag.getDouble("hza_migrate_x"), tag.getDouble("hza_migrate_y"), tag.getDouble("hza_migrate_z"));
        if (mob.blockPosition().distSqr(target) <= 9.0) {
            tag.remove("hza_migrate_until");
            target = null;
            return false;
        }
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!HZAModConfig.enableMigration.get()) return false;
        if (mob.getTarget() != null) return false;
        if (target == null || !(mob.level() instanceof ServerLevel level)) return false;
        if (mob.getPersistentData().getLong("hza_migrate_until") <= level.getGameTime()) return false;
        if (distracted(level)) return false;
        return mob.blockPosition().distSqr(target) > 9.0;
    }

    private boolean distracted(ServerLevel level) {
        if (NoiseManager.nearest(level, mob.blockPosition(), HZAModConfig.noiseHearRadius.get()) != null) return true;
        return ScentManager.nearest(level, mob.blockPosition(), HZAModConfig.scentRadius.get()) != null;
    }

    @Override
    public void start() {
        repathTimer = 0;
        moveToTarget();
    }

    @Override
    public void stop() {
        target = null;
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (target == null) return;
        mob.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5);
        if (--repathTimer <= 0 || mob.getNavigation().isDone()) {
            repathTimer = 40 + mob.getRandom().nextInt(40);
            moveToTarget();
        }
    }

    private void moveToTarget() {
        if (target == null) return;
        mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, HZAModConfig.migrationWalkSpeed.get());
    }
}