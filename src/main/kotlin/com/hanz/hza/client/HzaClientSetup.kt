package com.hanz.hza.client

import com.hanz.hza.HZA
import com.hanz.hza.init.HzaMenus
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent

@Mod.EventBusSubscriber(modid = HZA.MODID, value = [Dist.CLIENT], bus = Mod.EventBusSubscriber.Bus.MOD)
object HzaClientSetup {

    @SubscribeEvent
    fun onClientSetup(event: FMLClientSetupEvent) {
        event.enqueueWork(Runnable {
            MenuScreens.register(HzaMenus.SURVIVOR_INVENTORY.get(), ::SurvivorInventoryScreen)
        })
    }
}
