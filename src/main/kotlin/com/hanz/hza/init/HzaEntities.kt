package com.hanz.hza.init

import com.hanz.hza.HZA
import com.hanz.hza.entity.SurvivorEntity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraftforge.event.entity.EntityAttributeCreationEvent
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

object HzaEntities {

    val ENTITIES: DeferredRegister<EntityType<*>> =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HZA.MODID)

    val SURVIVOR: RegistryObject<EntityType<SurvivorEntity>> =
        ENTITIES.register("survivor") {
            EntityType.Builder.of({ type, level -> SurvivorEntity(type, level) }, MobCategory.CREATURE)
                .sized(0.6f, 1.95f)
                .setTrackingRange(64)
                .setUpdateInterval(3)
                .build("survivor")
        }

    fun onAttributes(event: EntityAttributeCreationEvent) {
        event.put(SURVIVOR.get(), SurvivorEntity.createSurvivorAttributes().build())
    }
}
