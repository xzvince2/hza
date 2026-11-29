package com.hanz.hza;

import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.events.ApocalypseEventManager;
import com.hanz.hza.archetype.ArchetypeManager;
import com.hanz.hza.network.HzaNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HZA.MODID)
public class HZA {
    public static final String MODID = "hza";

    public HZA() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        // Changed to COMMON for global config folder generation
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, HZAModConfig.SPEC, "hza-common.toml");
        MinecraftForge.EVENT_BUS.register(new ApocalypseEventManager());
        MinecraftForge.EVENT_BUS.register(new ArchetypeManager());
        HzaNetwork.init();
    }
}