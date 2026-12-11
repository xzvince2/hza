package com.hanz.hza.events;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.entity.FazClothing;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class ZombieClothingHandler {

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!HZAModConfig.enableZombieClothing.get()) return;
        if (!(event.getEntity() instanceof Zombie zombie)) return;
        if (zombie.level().isClientSide()) return;
        if (zombie.tickCount < 5) return;

        CompoundTag tag = zombie.getPersistentData();
        if (tag.contains("hza_clothed")) return;
        tag.putBoolean("hza_clothed", true);

        if (zombie.getRandom().nextFloat() >= HZAModConfig.zombieClothingChance.get()) return;

        FazClothing.dress(zombie, zombie.getRandom(), true,
                HZAModConfig.archetypeDropChance.get().floatValue());
    }
}