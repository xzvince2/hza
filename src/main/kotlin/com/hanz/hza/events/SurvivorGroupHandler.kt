package com.hanz.hza.events

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.entity.SurvivorEntity
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraftforge.event.entity.living.LivingHurtEvent
import net.minecraftforge.event.entity.living.LivingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object SurvivorGroupHandler {

    @JvmStatic
    @SubscribeEvent
    fun onLivingTick(event: LivingEvent.LivingTickEvent) {
        if (!HZAModConfig.enableSurvivorGroups.get()) return
        val survivor = event.entity as? SurvivorEntity ?: return
        val level = survivor.level() as? ServerLevel ?: return
        if (survivor.tickCount % 20 != 0) return
        if (survivor.getGroupId() != 0) return
        if (survivor.isLoner()) return
        if (survivor.getRandom().nextFloat() >= HZAModConfig.survivorGroupChance.get()) return

        val radius: Double = HZAModConfig.survivorGroupRadius.get().toDouble()
        val max: Int = HZAModConfig.survivorGroupMax.get()
        var id = survivor.uuid.hashCode()
        if (id == 0) id = 1
        var members = 1

        for (other in level.getEntitiesOfClass(SurvivorEntity::class.java, survivor.boundingBox.inflate(radius))) {
            if (members >= max) break
            if (other === survivor) continue
            if (other.getGroupId() != 0) continue
            if (other.getFaction() != survivor.getFaction()) continue
            other.setGroupId(id)
            members++
        }

        if (members > 1) {
            survivor.setGroupId(id)
        }
    }

    @JvmStatic
    @SubscribeEvent
    fun onHurt(event: LivingHurtEvent) {
        if (!HZAModConfig.survivorGroupAggro.get()) return
        val victim = event.entity as? SurvivorEntity ?: return
        val level = victim.level() as? ServerLevel ?: return
        if (victim.getGroupId() == 0) return

        val attacker: LivingEntity = victim.lastHurtByMob ?: return

        val radius: Double = HZAModConfig.survivorGroupRadius.get().toDouble() * 2.0
        for (other in level.getEntitiesOfClass(SurvivorEntity::class.java, victim.boundingBox.inflate(radius))) {
            if (other.isRecruited()) continue
            if (other.target != null) continue
            if (attacker is Player && (attacker.isCreative() || attacker.isSpectator())) continue
            other.setTarget(attacker)
        }
    }
}
