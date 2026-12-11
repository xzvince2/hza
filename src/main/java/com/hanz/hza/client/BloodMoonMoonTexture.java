package com.hanz.hza.client;

import com.hanz.hza.HZA;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BloodMoonMoonTexture {

    private static final Logger LOGGER = LogManager.getLogger();
    private static final ResourceLocation VANILLA_MOON = new ResourceLocation("textures/environment/moon_phases.png");
    private static final ResourceLocation RED_MOON = new ResourceLocation(HZA.MODID, "textures/environment/moon_phases_red.png");

    public static void apply(boolean bloodMoon) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) return;
            TextureManager textures = mc.getTextureManager();
            if (bloodMoon) {
                if (mc.getResourceManager().getResource(RED_MOON).isEmpty()) {
                    LOGGER.warn("[HZA] Red moon texture not found at assets/hza/textures/environment/moon_phases_red.png");
                    return;
                }
                textures.register(VANILLA_MOON, new SimpleTexture(RED_MOON));
            } else {
                textures.release(VANILLA_MOON);
                textures.register(VANILLA_MOON, new SimpleTexture(VANILLA_MOON));
            }
        } catch (Throwable throwable) {
            LOGGER.error("[HZA] Failed to swap the moon texture", throwable);
        }
    }
}