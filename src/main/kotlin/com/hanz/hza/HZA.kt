package com.hanz.hza

import com.hanz.hza.archetype.ArchetypeManager
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.events.ApocalypseEventManager
import com.hanz.hza.init.HzaEntities
import com.hanz.hza.init.HzaMenus
import com.hanz.hza.init.HzaSounds
import com.hanz.hza.network.HzaDialogueNetwork
import com.hanz.hza.network.HzaNetwork
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.entity.EntityAttributeCreationEvent
import net.minecraftforge.fml.ModLoadingContext
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.config.ModConfig
import thedarkcolour.kotlinforforge.forge.MOD_BUS

@Mod(HZA.MODID)
object HZA {
    const val MODID = "hza"

    init {
        // Changed to COMMON for global config folder generation
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, HZAModConfig.SPEC, "hza-common.toml")
        HzaEntities.ENTITIES.register(MOD_BUS)
        HzaMenus.MENUS.register(MOD_BUS)
        HzaSounds.SOUNDS.register(MOD_BUS)
        MOD_BUS.addListener { event: EntityAttributeCreationEvent -> HzaEntities.onAttributes(event) }
        MinecraftForge.EVENT_BUS.register(ApocalypseEventManager())
        MinecraftForge.EVENT_BUS.register(ArchetypeManager())
        HzaNetwork.init()
        HzaDialogueNetwork.init()
    }
}
