package com.hanz.hza.events

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.entity.SurvivorEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraftforge.event.entity.living.LivingHurtEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object SurvivorPickpocketHandler {

    @JvmStatic
    @SubscribeEvent
    fun onHurt(event: LivingHurtEvent) {
        if (!HZAModConfig.enableBanditPickpocket.get()) return
        val player = event.entity as? Player ?: return
        if (player.level().isClientSide) return
        val bandit = event.source.entity as? SurvivorEntity ?: return
        if ("bandit" != bandit.getFaction()) return
        if (bandit.getRandom().nextFloat() >= HZAModConfig.banditPickpocketChance.get()) return

        val slot = bandit.getRandom().nextInt(player.inventory.containerSize)
        val stack: ItemStack = player.inventory.getItem(slot)
        if (stack.isEmpty) return

        bandit.getStash().addItem(stack.copy())
        player.inventory.setItem(slot, ItemStack.EMPTY)
    }
}
