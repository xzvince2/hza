package com.hanz.hza.init;

import com.hanz.hza.HZA;
import com.hanz.hza.entity.SurvivorEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class HzaEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HZA.MODID);

    public static final RegistryObject<EntityType<SurvivorEntity>> SURVIVOR =
            ENTITIES.register("survivor", () -> EntityType.Builder.of(SurvivorEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .setTrackingRange(64)
                    .setUpdateInterval(3)
                    .build("survivor"));

    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(SURVIVOR.get(), SurvivorEntity.createSurvivorAttributes().build());
    }
}