package com.hanz.hza.events

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.entity.SurvivorEntity
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.item.ItemStack
import net.minecraftforge.event.entity.living.LivingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object SurvivorConversionHandler {

    private val SLOTS = arrayOf(
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
        EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    )

    @SubscribeEvent
    fun onLivingTick(event: LivingEvent.LivingTickEvent) {
        val survivor = event.getEntity()
        if (survivor !is SurvivorEntity) return
        if (!survivor.isDowned()) return
        val level = survivor.level()
        if (level !is ServerLevel) return

        if (survivor.tickCount % 20 == 0 && survivor.getPersistentData().getBoolean("hza_infected")) {
            for (z in level.getEntitiesOfClass(Zombie::class.java, survivor.getBoundingBox().inflate(12.0))) {
                if (z.getTarget() == survivor) {
                    z.setTarget(null)
                }
            }
        }

        val now = level.getGameTime()
        if (survivor.getDownedTick() < 0) {
            survivor.setDownedTick(now)
            return
        }
        if (now - survivor.getDownedTick() < HZAModConfig.survivorConvertDelay.get()) return

        if (!survivor.getPersistentData().getBoolean("hza_infected")) {
            return
        }

        if (!HZAModConfig.enableSurvivorConversion.get()) return

        val zombie: Zombie = EntityType.ZOMBIE.create(level) ?: return

        zombie.moveTo(survivor.getX(), survivor.getY(), survivor.getZ(),
            survivor.getYRot(), survivor.getXRot())
        for (slot in SLOTS) {
            val stack: ItemStack = survivor.getItemBySlot(slot)
            if (!stack.isEmpty()) {
                zombie.setItemSlot(slot, stack.copy())
                zombie.setDropChance(slot, 0.5f)
            }
        }
        zombie.getPersistentData().putBoolean("hza_archetype", true)
        zombie.getPersistentData().putBoolean("hza_clothed", true)

        for (i in 0 until survivor.getStash().getContainerSize()) {
            val stack: ItemStack = survivor.getStash().getItem(i)
            if (!stack.isEmpty()) survivor.spawnAtLocation(stack)
        }

        level.addFreshEntity(zombie)
        survivor.discard()
    }

    private fun dropEverything(survivor: SurvivorEntity) {
        for (slot in SLOTS) {
            val stack: ItemStack = survivor.getItemBySlot(slot)
            if (!stack.isEmpty()) {
                survivor.spawnAtLocation(stack.copy())
                survivor.setItemSlot(slot, ItemStack.EMPTY)
            }
        }
        for (i in 0 until survivor.getStash().getContainerSize()) {
            val stack: ItemStack = survivor.getStash().getItem(i)
            if (!stack.isEmpty()) survivor.spawnAtLocation(stack)
        }
        survivor.getStash().clearContent()
    }
}
