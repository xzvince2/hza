package com.hanz.hza.ai;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class PileManager {

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Zombie zombie)) return;
        if (zombie.level().isClientSide()) return;

        CompoundTag tag = zombie.getPersistentData();
        if (tag.contains("hza_pile_until")) {
            tag.remove("hza_pile_until");
            tag.remove("hza_pile_layer");
            tag.remove("hza_pile_base");
            zombie.setNoGravity(false);
        }

        if (!HZAModConfig.smartAiMode.get() || !HZAModConfig.enablePiling.get()) return;

        Vec3 center = zombie.position();
        AABB contact = new AABB(center, center).inflate(0.225);

        for (Entity other : zombie.level().getEntitiesOfClass(Entity.class, contact)) {
            if (other == zombie || !(other instanceof Zombie)) continue;

            double rand = zombie.getRandom().nextDouble();
            double cap = HZAModConfig.pileBoost.get();
            if (rand > cap) rand = cap;

            double jitter = rand / 20.0;
            double up = zombie.isBaby() ? rand * 2.0 : rand;
            Vec3 motion = zombie.getDeltaMovement();

            zombie.setDeltaMovement(
                    motion.x + jitter * (zombie.getRandom().nextInt(3) - 1),
                    up,
                    motion.z + jitter * (zombie.getRandom().nextInt(3) - 1));
            zombie.fallDistance = 0.0F;

            if (!zombie.isBaby()) {
                zombie.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 5, 0, false, false));
            }
            zombie.swing(InteractionHand.MAIN_HAND);
            break;
        }
    }
}