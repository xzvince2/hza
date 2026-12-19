package com.hanz.hza.ai

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.phys.AABB
import net.minecraftforge.event.entity.living.LivingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object PileManager {

    @SubscribeEvent
    fun onLivingTick(event: LivingEvent.LivingTickEvent) {
        val zombie = event.entity as? Zombie ?: return
        if (zombie.level().isClientSide) return

        val tag = zombie.persistentData
        if (tag.contains("hza_pile_until")) {
            tag.remove("hza_pile_until")
            tag.remove("hza_pile_layer")
            tag.remove("hza_pile_base")
            zombie.setNoGravity(false)
        }

        if (!HZAModConfig.smartAiMode.get() || !HZAModConfig.enablePiling.get()) return

        val center = zombie.position()
        val contact = AABB(center, center).inflate(0.225)

        for (other in zombie.level().getEntitiesOfClass(Entity::class.java, contact)) {
            if (other === zombie || other !is Zombie) continue

            var rand = zombie.random.nextDouble()
            val cap: Double = HZAModConfig.pileBoost.get()
            if (rand > cap) rand = cap

            val jitter = rand / 20.0
            val up = if (zombie.isBaby) rand * 2.0 else rand
            val motion = zombie.deltaMovement

            zombie.setDeltaMovement(
                motion.x + jitter * (zombie.random.nextInt(3) - 1),
                up,
                motion.z + jitter * (zombie.random.nextInt(3) - 1))
            zombie.fallDistance = 0.0f

            if (!zombie.isBaby) {
                zombie.addEffect(MobEffectInstance(MobEffects.SLOW_FALLING, 5, 0, false, false))
            }
            zombie.swing(InteractionHand.MAIN_HAND)
            break
        }
    }
}
