package com.hanz.hza.events

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.entity.SurvivorEntity
import com.hanz.hza.entity.SurvivorFactions
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object SurvivorSenseHandler {

    @JvmStatic
    @SubscribeEvent
    fun onLevelTick(event: TickEvent.LevelTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        if (!HZAModConfig.enableSurvivorSenses.get()) return
        val level = event.level as? ServerLevel ?: return
        if (level.gameTime % HZAModConfig.survivorSenseInterval.get() != 0L) return

        for (e in level.allEntities) {
            if (e !is SurvivorEntity) continue
            if (e.isDowned() || e.isSleeping()) continue
            val threat = findThreat(level, e)
            if (threat != null) {
                if (e.target == null) e.setTarget(threat)
                e.persistentData.putDouble("hza_sk_x", threat.x)
                e.persistentData.putDouble("hza_sk_y", threat.y)
                e.persistentData.putDouble("hza_sk_z", threat.z)
                e.persistentData.putLong("hza_sk_time", level.gameTime)
            }
        }
    }

    private fun findThreat(level: ServerLevel, s: SurvivorEntity): LivingEntity? {
        val range: Double = HZAModConfig.survivorSightRange.get()
        var best: LivingEntity? = null
        var bestDist = range * range

        for (e in level.getEntitiesOfClass(LivingEntity::class.java, s.boundingBox.inflate(range))) {
            if (e === s || !e.isAlive) continue
            if (!isThreat(s, e)) continue
            val d = s.distanceToSqr(e)
            if (d < bestDist && inCone(s, e) && hasSight(level, s, e)) {
                bestDist = d
                best = e
            }
        }
        return best
    }

    private fun isThreat(s: SurvivorEntity, e: LivingEntity): Boolean {
        if (e is Zombie) return true
        if (e is SurvivorEntity) {
            return SurvivorFactions.hostileTo(s.getFaction(), e.getFaction())
        }
        return false
    }

    private fun inCone(s: SurvivorEntity, e: LivingEntity): Boolean {
        val look: Vec3 = s.getViewVector(1.0f)
        val lx = look.x
        val lz = look.z
        val ll = Math.sqrt(lx * lx + lz * lz)
        if (ll < 1.0E-4) return true
        val tx = e.x - s.x
        val tz = e.z - s.z
        val tl = Math.sqrt(tx * tx + tz * tz)
        if (tl < 1.0E-4) return true
        val halfCos = Math.cos(Math.toRadians(HZAModConfig.survivorFovDegrees.get() * 0.5))
        return (lx * tx + lz * tz) / (ll * tl) >= halfCos
    }

    private fun hasSight(level: ServerLevel, from: LivingEntity, to: LivingEntity): Boolean {
        val start = Vec3(from.x, from.eyeY, from.z)
        val end = Vec3(to.x, to.eyeY, to.z)
        val delta = end.subtract(start)
        val len = delta.length()
        if (len < 0.5) return true
        val steps = Math.ceil(len / 0.5).toInt()
        val step = delta.scale(0.5 / len)
        var last: BlockPos? = null
        for (i in 1 until steps) {
            val p = start.add(step.scale(i.toDouble()))
            val pos = BlockPos.containing(p.x, p.y, p.z)
            if (pos == last) continue
            last = pos
            val state: BlockState = level.getBlockState(pos)
            if (state.isAir) continue
            if (state.isSolidRender(level, pos)) return false
        }
        return true
    }
}
