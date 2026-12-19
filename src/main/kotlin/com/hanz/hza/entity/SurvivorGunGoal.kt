package com.hanz.hza.entity

import com.hanz.hza.compat.TaczCompat
import com.hanz.hza.config.HZAModConfig
import net.minecraft.util.Mth
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.goal.Goal

import java.util.EnumSet

class SurvivorGunGoal(private val survivor: SurvivorEntity) : Goal() {

    private var target: LivingEntity? = null
    private var seeTime = 0
    private var drawTimer = 0
    private var failures = 0
    private var reloadPause = 0
    private var commitTimer = 0
    private var firstReloadDone = false
    private var aimYaw = 0.0f
    private var aimPitch = 0.0f

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableSurvivorGuns.get()) return false
        if (!TaczCompat.available()) return false
        if (survivor.isDowned()) return false
        if (survivor.isDry()) return false
        if (!TaczCompat.isGun(survivor.getMainHandItem())) return false
        val t: LivingEntity? = survivor.getTarget()
        if (t == null || !t.isAlive()) return false
        this.target = t
        return true
    }

    override fun canContinueToUse(): Boolean {
        return !survivor.isDowned() && survivor.getTarget() != null
                && !survivor.isDry()
                && TaczCompat.isGun(survivor.getMainHandItem())
    }

    override fun start() {
        seeTime = 0
        drawTimer = 0
        failures = 0
        reloadPause = 0
        commitTimer = 20
        firstReloadDone = false
        TaczCompat.draw(survivor)
    }

    override fun stop() {
        target = null
        survivor.getNavigation().stop()
    }

    override fun tick() {
        val current: LivingEntity? = survivor.getTarget()
        if (current == null) {
            target = null
            return
        }
        if (commitTimer > 0) commitTimer--
        var tgt: LivingEntity = target!!
        if (!tgt.isAlive() || (tgt !== current && commitTimer <= 0)) {
            target = current
            tgt = current
            commitTimer = 20
        }

        val distSqr = survivor.distanceToSqr(tgt)
        seeTime = if (survivor.getSensing().hasLineOfSight(tgt)) seeTime + 1 else 0

        val reloading = reloadPause > 0

        if (reloading || distSqr < 64.0) {
            kiteAway()
        } else if (distSqr > 196.0) {
            survivor.getNavigation().moveTo(tgt, 1.1)
        } else {
            survivor.getNavigation().stop()
        }

        aim()

        if (--drawTimer <= 0) {
            drawTimer = 60
            TaczCompat.draw(survivor)
        }

        if (reloading) {
            reloadPause--
            return
        }

        if (!firstReloadDone) {
            firstReloadDone = true
            TaczCompat.reload(survivor)
            reloadPause = 40
            return
        }

        if (seeTime < 3 || distSqr > 400.0) return

        if (TaczCompat.shoot(survivor, aimYaw, aimPitch)) {
            failures = 0
        } else {
            failures++
            if (failures >= 40) {
                failures = 0
                if (!survivor.hasAmmo()) {
                    survivor.setDry(true)
                } else {
                    TaczCompat.reload(survivor)
                    reloadPause = 40
                }
            }
        }
    }

    private fun kiteAway() {
        val tgt: LivingEntity = target!!
        var dx = survivor.getX() - tgt.getX()
        var dz = survivor.getZ() - tgt.getZ()
        var len = Math.sqrt(dx * dx + dz * dz)
        if (len < 1.0E-4) {
            dx = 1.0
            dz = 0.0
            len = 1.0
        }
        survivor.getNavigation().moveTo(
            survivor.getX() + dx / len * 6.0,
            survivor.getY(),
            survivor.getZ() + dz / len * 6.0,
            1.25)
    }

    private fun aim() {
        val tgt: LivingEntity = target!!
        val dx = tgt.getX() - survivor.getX()
        val dy = tgt.getY(0.5) - survivor.getEyeY()
        val dz = tgt.getZ() - survivor.getZ()
        val horizontal = Math.sqrt(dx * dx + dz * dz)
        aimYaw = (Mth.atan2(dz, dx) * (180.0 / Math.PI)).toFloat() - 90.0f
        aimPitch = (-(Mth.atan2(dy, horizontal) * (180.0 / Math.PI))).toFloat()
        survivor.getLookControl().setLookAt(tgt, 90.0f, 90.0f)
    }
}
