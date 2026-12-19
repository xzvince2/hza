package com.hanz.hza.client

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent
import net.minecraftforge.client.gui.overlay.IGuiOverlay
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID, value = [Dist.CLIENT], bus = Mod.EventBusSubscriber.Bus.MOD)
object BloodMoonOverlay {

    @SubscribeEvent
    fun registerOverlays(event: RegisterGuiOverlaysEvent) {
        event.registerAboveAll("hza_bloodmoon_vignette", IGuiOverlay { forgeGui, gui, partialTick, width, height ->
            val mc = Minecraft.getInstance()
            val level = mc.level
            if (level == null || mc.player == null) return@IGuiOverlay
            val strength = BloodMoonVisuals.intensity * HZAModConfig.bloodMoonVisualIntensity.get().toFloat()
            if (strength <= 0.001f) return@IGuiOverlay

            val pulse = 0.85f + 0.15f * Math.sin((level.gameTime + partialTick) / 14.0).toFloat()

            val gradeAlpha = (24 * strength * pulse).toInt()
            gui.fill(0, 0, width, height, (gradeAlpha shl 24) or 0x360202)

            val edgeAlpha = (110 * strength * pulse).toInt()
            val edgeColor = (edgeAlpha shl 24) or 0x2A0000
            val band = (height * 0.22).toInt()
            gui.fillGradient(0, 0, width, band, edgeColor, 0x002A0000)
            gui.fillGradient(0, height - band, width, height, 0x002A0000, edgeColor)
        })
    }
}
