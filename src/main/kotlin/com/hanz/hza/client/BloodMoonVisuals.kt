package com.hanz.hza.client

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ViewportEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import kotlin.math.abs

@Mod.EventBusSubscriber(modid = HZA.MODID, value = [Dist.CLIENT])
object BloodMoonVisuals {

    @JvmField
    var active = false
    var intensity = 0f

    fun setActive(value: Boolean) {
        active = value
        BloodMoonMoonTexture.apply(value)
    }

    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val target = if (active) 1f else 0f
        intensity += (target - intensity) * 0.025f
        if (abs(target - intensity) < 0.001f) intensity = target
    }

    @SubscribeEvent
    fun onFogColor(event: ViewportEvent.ComputeFogColor) {
        val strength = intensity * HZAModConfig.bloodMoonVisualIntensity.get().toFloat()
        if (strength <= 0.001f) return
        val mix = strength * 0.85f
        event.setRed(lerp(event.getRed(), 0.16f, mix))
        event.setGreen(lerp(event.getGreen(), 0.015f, mix))
        event.setBlue(lerp(event.getBlue(), 0.015f, mix))
    }

    private fun lerp(from: Float, to: Float, t: Float): Float {
        return from + (to - from) * t
    }
}
