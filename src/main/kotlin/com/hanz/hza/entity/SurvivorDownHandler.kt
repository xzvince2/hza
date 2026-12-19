package com.hanz.hza.events

import com.hanz.hza.HZA
import com.hanz.hza.entity.SurvivorEntity
import net.minecraft.world.entity.monster.Zombie
import net.minecraftforge.event.entity.living.LivingHurtEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object SurvivorDownHandler {

    @SubscribeEvent
    fun onHurt(event: LivingHurtEvent) {
        val survivor = event.getEntity()
        if (survivor !is SurvivorEntity) return
        if (survivor.level().isClientSide) return
        if (survivor.isDowned()) return

        if (survivor.getHealth() - event.getAmount() <= 0.0f) {
            event.setCanceled(true)

            val infected = event.getSource().getEntity() is Zombie
            survivor.getPersistentData().putBoolean("hza_infected", infected)

            survivor.enterDowned()

            if (infected) {
                for (z in survivor.level().getEntitiesOfClass(Zombie::class.java, survivor.getBoundingBox().inflate(16.0))) {
                    if (z.getTarget() == survivor) {
                        z.setTarget(null)
                    }
                }
            }
        }
    }
}
