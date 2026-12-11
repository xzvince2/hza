package com.hanz.hza.events;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.entity.SurvivorEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class SurvivorGroupHandler {

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!HZAModConfig.enableSurvivorGroups.get()) return;
        if (!(event.getEntity() instanceof SurvivorEntity survivor)) return;
        if (!(survivor.level() instanceof ServerLevel level)) return;
        if (survivor.tickCount % 20 != 0) return;
        if (survivor.getGroupId() != 0) return;
        if (survivor.isLoner()) return;
        if (survivor.getRandom().nextFloat() >= HZAModConfig.survivorGroupChance.get()) return;

        double radius = HZAModConfig.survivorGroupRadius.get();
        int max = HZAModConfig.survivorGroupMax.get();
        int id = survivor.getUUID().hashCode();
        if (id == 0) id = 1;
        int members = 1;

        for (SurvivorEntity other : level.getEntitiesOfClass(SurvivorEntity.class, survivor.getBoundingBox().inflate(radius))) {
            if (members >= max) break;
            if (other == survivor) continue;
            if (other.getGroupId() != 0) continue;
            if (!other.getFaction().equals(survivor.getFaction())) continue;
            other.setGroupId(id);
            members++;
        }

        if (members > 1) {
            survivor.setGroupId(id);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!HZAModConfig.survivorGroupAggro.get()) return;
        if (!(event.getEntity() instanceof SurvivorEntity victim)) return;
        if (!(victim.level() instanceof ServerLevel level)) return;
        if (victim.getGroupId() == 0) return;

        LivingEntity attacker = victim.getLastHurtByMob();
        if (attacker == null) return;

        double radius = HZAModConfig.survivorGroupRadius.get() * 2.0;
        for (SurvivorEntity other : level.getEntitiesOfClass(SurvivorEntity.class, victim.getBoundingBox().inflate(radius))) {
            if (other.isRecruited()) continue;
            if (other.getTarget() != null) continue;
            if (attacker instanceof Player player && (player.isCreative() || player.isSpectator())) continue;
            other.setTarget(attacker);
        }
    }
}