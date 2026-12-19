package com.hanz.hza.entity

import com.hanz.hza.compat.TaczCompat
import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.minecraft.world.SimpleContainer
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

import java.util.Optional

object SurvivorLoot {

    fun rollStash(survivor: SurvivorEntity, random: RandomSource) {
        val stash: SimpleContainer = survivor.getStash()

        for (i in 0 until stash.getContainerSize()) {
            val stack: ItemStack = stash.getItem(i)
            if (!stack.isEmpty() && TaczCompat.isAmmo(stack)) {
                stack.setCount(8 + random.nextInt(41))
            }
        }

        val foodRolls = 1 + random.nextInt(3)
        for (i in 0 until foodRolls) {
            addRandom(stash, HZAModConfig.survivorLootFoods.get(), 1 + random.nextInt(4), random)
        }

        val miscRolls = random.nextInt(4)
        for (i in 0 until miscRolls) {
            addRandom(stash, HZAModConfig.survivorLootMisc.get(), 1 + random.nextInt(3), random)
        }

        if (random.nextFloat() < 0.5f) {
            addRandom(stash, HZAModConfig.survivorLootTools.get(), 1, random)
        }
    }

    private fun addRandom(stash: SimpleContainer, ids: List<out String>, count: Int, random: RandomSource) {
        if (ids.isEmpty()) return
        val id: String = ids[random.nextInt(ids.size)]
        val item: Optional<Item> = BuiltInRegistries.ITEM.getOptional(ResourceLocation(id))
        if (item.isEmpty()) return
        stash.addItem(ItemStack(item.get(), count))
    }
}
