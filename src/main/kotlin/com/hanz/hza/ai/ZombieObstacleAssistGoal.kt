package com.hanz.hza.ai

import com.hanz.hza.config.HZAModConfig
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.Goal
import java.util.EnumSet

class ZombieObstacleAssistGoal(private val mob: Mob) : Goal() {

    private val obstacle: ObstacleHandler = ObstacleHandler(mob)

    init {
        this.setFlags(EnumSet.noneOf(Goal.Flag::class.java))
    }

    override fun canUse(): Boolean {
        return HZAModConfig.enableObstacleHandling.get() && mob.level() is ServerLevel
    }

    override fun canContinueToUse(): Boolean {
        return canUse()
    }

    override fun tick() {
        val level = mob.level() as? ServerLevel ?: return
        obstacle.tick(level)
    }

    override fun stop() {
        val level = mob.level()
        if (level is ServerLevel) {
            obstacle.reset(level)
        }
    }
}
