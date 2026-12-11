package com.hanz.hza.events;

import com.hanz.hza.HZA;
import com.hanz.hza.entity.SurvivorEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class SurvivorDownHandler {

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof SurvivorEntity survivor)) return;
        if (survivor.level().isClientSide) return;
        if (survivor.isDowned()) return;

        if (survivor.getHealth() - event.getAmount() <= 0.0F) {
            event.setCanceled(true);

            boolean infected = event.getSource().getEntity() instanceof Zombie;
            survivor.getPersistentData().putBoolean("hza_infected", infected);

            survivor.enterDowned();

            if (infected) {
                for (Zombie z : survivor.level().getEntitiesOfClass(Zombie.class, survivor.getBoundingBox().inflate(16.0))) {
                    if (z.getTarget() == survivor) {
                        z.setTarget(null);
                    }
                }
            }
        }
    }
}