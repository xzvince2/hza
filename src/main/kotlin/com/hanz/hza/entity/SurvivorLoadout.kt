package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.util.RandomSource

object SurvivorLoadout {

    fun assign(survivor: SurvivorEntity, random: RandomSource) {
        if (!HZAModConfig.enableSurvivorClothing.get()) {
            survivor.setRole("civilian")
            return
        }
        val role: String = FazClothing.dress(survivor, random, false, 1.0f)
        survivor.setRole(role)
    }
}
