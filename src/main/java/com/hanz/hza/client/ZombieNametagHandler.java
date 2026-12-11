package com.hanz.hza.client;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID, value = Dist.CLIENT)
public class ZombieNametagHandler {

    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (!(event.getEntity() instanceof Zombie)) return;
        String configured = HZAModConfig.zombieDisplayName.get();
        if (configured == null || configured.isBlank()) return;
        Component name = event.getEntity().getCustomName();
        if (name != null && configured.equals(name.getString())) {
            event.setResult(Event.Result.DENY);
        }
    }
}