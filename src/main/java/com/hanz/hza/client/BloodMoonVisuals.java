package com.hanz.hza.client;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID, value = Dist.CLIENT)
public class BloodMoonVisuals {

    public static boolean active = false;
    public static float intensity = 0f;

    public static void setActive(boolean value) {
        active = value;
        BloodMoonMoonTexture.apply(value);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        float target = active ? 1f : 0f;
        intensity += (target - intensity) * 0.025f;
        if (Math.abs(target - intensity) < 0.001f) intensity = target;
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float strength = intensity * HZAModConfig.bloodMoonVisualIntensity.get().floatValue();
        if (strength <= 0.001f) return;
        float mix = strength * 0.85f;
        event.setRed(lerp(event.getRed(), 0.16f, mix));
        event.setGreen(lerp(event.getGreen(), 0.015f, mix));
        event.setBlue(lerp(event.getBlue(), 0.015f, mix));
    }

    private static float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }
}