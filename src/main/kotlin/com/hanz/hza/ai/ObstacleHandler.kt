package com.hanz.hza.ai

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Mob
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.block.state.BlockState

class ObstacleHandler(private val mob: Mob) {

    private var lastPos: BlockPos? = null
    private var stuckTicks: Int = 0
    private var cooldown: Int = 0
    private var breakingPos: BlockPos? = null
    private var breakTicks: Int = 0
    private var lastStage: Int = -1

    fun isBreaking(): Boolean {
        return breakingPos != null
    }

    fun tick(level: ServerLevel): Boolean {
        if (!HZAModConfig.enableObstacleHandling.get()) return false
        if (breakingPos != null) return continueBreaking(level)
        if (cooldown > 0) {
            cooldown--
            return false
        }

        val tryingToMove = !mob.navigation.isDone

        if (HZAModConfig.smartAiMode.get() && HZAModConfig.enableLadderClimbing.get()
            && tryingToMove && mob.onClimbable()) {
            val motion = mob.deltaMovement
            if (mob.random.nextFloat() >= HZAModConfig.ladderSlipChance.get()) {
                mob.setDeltaMovement(motion.x, 0.18, motion.z)
            }
            mob.fallDistance = 0.0f
            stuckTicks = 0
            return true
        }

        val now = mob.blockPosition()
        val lp = lastPos
        if (tryingToMove && lp != null && now.distSqr(lp) <= 2.0) {
            stuckTicks++
        } else {
            stuckTicks = 0
            lastPos = now
        }

        if (stuckTicks < HZAModConfig.obstacleStuckTicks.get()) return false
        if (!level.gameRules.getBoolean(GameRules.RULE_MOBGRIEFING)) return false

        val block = findBreakable(level)
        if (block == null) {
            cooldown = 20
            stuckTicks = 0
            return false
        }

        breakingPos = block
        breakTicks = 0
        lastStage = -1
        return true
    }

    fun moveTo(level: ServerLevel, target: BlockPos, speed: Double) {
        if (breakingPos != null) return
        mob.navigation.moveTo(target.x + 0.5, target.y.toDouble(), target.z + 0.5, speed)
    }

    fun reset(level: ServerLevel) {
        clearBreaking(level)
        stuckTicks = 0
        cooldown = 0
        lastPos = null
    }

    private fun continueBreaking(level: ServerLevel): Boolean {
        val bp = breakingPos!!
        val state = level.getBlockState(bp)
        if (state.isAir || !isBreakable(state)
            || mob.blockPosition().distSqr(bp) > 9.0
            || !level.gameRules.getBoolean(GameRules.RULE_MOBGRIEFING)) {
            clearBreaking(level)
            cooldown = 20
            return false
        }

        mob.navigation.stop()
        mob.lookControl.setLookAt(bp.x + 0.5, bp.y + 0.5, bp.z + 0.5)
        breakTicks++

        val total = Math.max(1, HZAModConfig.obstacleBreakTicks.get())
        val stage = Math.min(9, breakTicks * 10 / total)
        if (stage != lastStage) {
            level.destroyBlockProgress(mob.id, bp, stage)
            lastStage = stage
        }

        if (breakTicks % 20 == 0) {
            mob.swing(InteractionHand.MAIN_HAND)
            mob.playSound(hitSound(state), 1.0f, 1.0f)
        }

        if (breakTicks >= total) {
            level.destroyBlockProgress(mob.id, bp, -1)
            level.destroyBlock(bp, true)
            clearBreaking(level)
            cooldown = 10
            return false
        }
        return true
    }

    private fun clearBreaking(level: ServerLevel) {
        val bp = breakingPos
        if (bp != null) {
            level.destroyBlockProgress(mob.id, bp, -1)
        }
        breakingPos = null
        breakTicks = 0
        lastStage = -1
        stuckTicks = 0
    }

    private fun findBreakable(level: ServerLevel): BlockPos? {
        val origin = mob.blockPosition()
        val look = mob.lookAngle
        val radius = Math.max(1, Math.min(4, HZAModConfig.obstacleSearchRadius.get()))

        var best: BlockPos? = null
        var bestScore = Double.MAX_VALUE

        for (dx in -radius..radius) {
            for (dz in -radius..radius) {
                for (dy in 0..1) {
                    if (dx == 0 && dz == 0 && dy == 0) continue
                    var pos = origin.offset(dx, dy, dz)
                    val state = level.getBlockState(pos)
                    if (state.isAir || !isBreakable(state)) continue
                    if (level.getBlockState(pos.below()).`is`(state.block)) pos = pos.below()

                    val dist = Math.sqrt((dx * dx + dz * dz).toDouble())
                    val ahead = (dx * look.x + dz * look.z) / Math.max(0.001, dist)
                    val score = dist - ahead
                    if (score < bestScore) {
                        bestScore = score
                        best = pos
                    }
                }
            }
        }
        return best
    }

    private fun isBreakable(state: BlockState): Boolean {
        val key = BuiltInRegistries.BLOCK.getKey(state.block)
        val id = key.toString()
        for (rule in HZAModConfig.obstacleBreakBlocks.get()) {
            if (rule.isNullOrEmpty()) continue
            if (rule.endsWith("*")) {
                if (id.startsWith(rule.substring(0, rule.length - 1))) return true
            } else if (rule.startsWith("*")) {
                if (id.endsWith(rule.substring(1))) return true
            } else if (rule == id) {
                return true
            }
        }
        return false
    }

    private fun hitSound(state: BlockState): SoundEvent {
        val key = BuiltInRegistries.BLOCK.getKey(state.block)
        return if (key.path.contains("glass")) SoundEvents.GLASS_HIT else SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR
    }
}
