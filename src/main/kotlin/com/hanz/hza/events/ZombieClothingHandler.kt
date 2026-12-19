package com.hanz.hza.events

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.entity.FazClothing
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.monster.Zombie
import net.minecraftforge.event.entity.living.LivingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object ZombieClothingHandler {

    @JvmStatic
    @SubscribeEvent
    fun onLivingTick(event: LivingEvent.LivingTickEvent) {
        if (!HZAModConfig.enableZombieClothing.get()) return
        val zombie = event.entity as? Zombie ?: return
        if (zombie.level().isClientSide()) return
        if (zombie.tickCount < 5) return

        val tag: CompoundTag = zombie.persistentData
        if (tag.contains("hza_clothed")) return
        tag.putBoolean("hza_clothed", true)

        if (zombie.getRandom().nextFloat() >= HZAModConfig.zombieClothingChance.get()) return

        FazClothing.dress(zombie, zombie.getRandom(), true,
            HZAModConfig.archetypeDropChance.get().toFloat())
    }
}
