package com.hanz.hza.client

import com.hanz.hza.HZA
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.SimpleTexture
import net.minecraft.client.renderer.texture.TextureManager
import net.minecraft.resources.ResourceLocation
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object BloodMoonMoonTexture {

    private val LOGGER: Logger = LogManager.getLogger()
    private val VANILLA_MOON = ResourceLocation("textures/environment/moon_phases.png")
    private val RED_MOON = ResourceLocation(HZA.MODID, "textures/environment/moon_phases_red.png")

    fun apply(bloodMoon: Boolean) {
        try {
            val mc: Minecraft? = Minecraft.getInstance()
            if (mc == null) return
            val textures: TextureManager = mc.textureManager
            if (bloodMoon) {
                if (mc.resourceManager.getResource(RED_MOON).isEmpty()) {
                    LOGGER.warn("[HZA] Red moon texture not found at assets/hza/textures/environment/moon_phases_red.png")
                    return
                }
                textures.register(VANILLA_MOON, SimpleTexture(RED_MOON))
            } else {
                textures.release(VANILLA_MOON)
                textures.register(VANILLA_MOON, SimpleTexture(VANILLA_MOON))
            }
        } catch (throwable: Throwable) {
            LOGGER.error("[HZA] Failed to swap the moon texture", throwable)
        }
    }
}
