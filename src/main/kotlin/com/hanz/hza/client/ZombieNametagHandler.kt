package com.hanz.hza.client

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.monster.Zombie
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderNameTagEvent
import net.minecraftforge.eventbus.api.Event
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID, value = [Dist.CLIENT])
object ZombieNametagHandler {

    @SubscribeEvent
    fun onRenderNameTag(event: RenderNameTagEvent) {
        if (event.entity !is Zombie) return
        val configured: String? = HZAModConfig.zombieDisplayName.get()
        if (configured == null || configured.isBlank()) return
        val name: Component? = event.entity.customName
        if (name != null && configured == name.string) {
            event.setResult(Event.Result.DENY)
        }
    }
}
