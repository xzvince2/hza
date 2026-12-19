package com.hanz.hza.ai

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.Goal
import java.util.EnumSet

class ZombieMigrationGoal(private val mob: Mob) : Goal() {

    private var target: BlockPos? = null
    private var nextCheck: Int = 0
    private var repathTimer: Int = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableMigration.get()) return false
        if (mob.target != null) return false
        if (mob.tickCount < nextCheck) return false
        nextCheck = mob.tickCount + 40 + mob.random.nextInt(40)
        val level = mob.level() as? ServerLevel ?: return false
        if (distracted(level)) return false

        val tag = mob.persistentData
        if (!tag.contains("hza_migrate_until")) return false
        if (tag.getLong("hza_migrate_until") <= level.gameTime) {
            tag.remove("hza_migrate_until")
            return false
        }

        val t = BlockPos.containing(tag.getDouble("hza_migrate_x"), tag.getDouble("hza_migrate_y"), tag.getDouble("hza_migrate_z"))
        target = t
        if (mob.blockPosition().distSqr(t) <= 9.0) {
            tag.remove("hza_migrate_until")
            target = null
            return false
        }
        return true
    }

    override fun canContinueToUse(): Boolean {
        if (!HZAModConfig.enableMigration.get()) return false
        if (mob.target != null) return false
        val t = target ?: return false
        val level = mob.level() as? ServerLevel ?: return false
        if (mob.persistentData.getLong("hza_migrate_until") <= level.gameTime) return false
        if (distracted(level)) return false
        return mob.blockPosition().distSqr(t) > 9.0
    }

    private fun distracted(level: ServerLevel): Boolean {
        if (NoiseManager.nearest(level, mob.blockPosition(), HZAModConfig.noiseHearRadius.get()) != null) return true
        return ScentManager.nearest(level, mob.blockPosition(), HZAModConfig.scentRadius.get()) != null
    }

    override fun start() {
        repathTimer = 0
        moveToTarget()
    }

    override fun stop() {
        target = null
        mob.navigation.stop()
    }

    override fun tick() {
        val t = target ?: return
        mob.lookControl.setLookAt(t.x + 0.5, t.y + 1.0, t.z + 0.5)
        if (--repathTimer <= 0 || mob.navigation.isDone) {
            repathTimer = 40 + mob.random.nextInt(40)
            moveToTarget()
        }
    }

    private fun moveToTarget() {
        val t = target ?: return
        mob.navigation.moveTo(t.x + 0.5, t.y.toDouble(), t.z + 0.5, HZAModConfig.migrationWalkSpeed.get())
    }
}
