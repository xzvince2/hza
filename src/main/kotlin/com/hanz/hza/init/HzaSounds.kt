package com.hanz.hza.init

import com.hanz.hza.HZA
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

object HzaSounds {

    val SOUNDS: DeferredRegister<SoundEvent> =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, HZA.MODID)

    val HORDE_HOWL: RegistryObject<SoundEvent> = register("horde_howl")
    val BLOOD_MOON_HOWL: RegistryObject<SoundEvent> = register("blood_moon_howl")

    private fun register(name: String): RegistryObject<SoundEvent> {
        return SOUNDS.register(name) { SoundEvent.createVariableRangeEvent(ResourceLocation(HZA.MODID, name)) }
    }
}
