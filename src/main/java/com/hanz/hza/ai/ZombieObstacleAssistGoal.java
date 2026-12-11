package com.hanz.hza.ai;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class ZombieObstacleAssistGoal extends Goal {

    private final Mob mob;
    private final ObstacleHandler obstacle;

    public ZombieObstacleAssistGoal(Mob mob) {
        this.mob = mob;
        this.obstacle = new ObstacleHandler(mob);
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        return HZAModConfig.enableObstacleHandling.get() && mob.level() instanceof ServerLevel;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void tick() {
        if (!(mob.level() instanceof ServerLevel level)) return;
        obstacle.tick(level);
    }

    @Override
    public void stop() {
        if (mob.level() instanceof ServerLevel level) {
            obstacle.reset(level);
        }
    }
}