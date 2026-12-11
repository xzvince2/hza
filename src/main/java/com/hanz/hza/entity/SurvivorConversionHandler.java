package com.hanz.hza.events;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.entity.SurvivorEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class SurvivorConversionHandler {

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
            EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof SurvivorEntity survivor)) return;
        if (!survivor.isDowned()) return;
        if (!(survivor.level() instanceof ServerLevel level)) return;

        if (survivor.tickCount % 20 == 0 && survivor.getPersistentData().getBoolean("hza_infected")) {
            for (Zombie z : level.getEntitiesOfClass(Zombie.class, survivor.getBoundingBox().inflate(12.0))) {
                if (z.getTarget() == survivor) {
                    z.setTarget(null);
                }
            }
        }

        long now = level.getGameTime();
        if (survivor.getDownedTick() < 0) {
            survivor.setDownedTick(now);
            return;
        }
        if (now - survivor.getDownedTick() < HZAModConfig.survivorConvertDelay.get()) return;

        if (!survivor.getPersistentData().getBoolean("hza_infected")) {
            return;
        }

        if (!HZAModConfig.enableSurvivorConversion.get()) return;

        Zombie zombie = EntityType.ZOMBIE.create(level);
        if (zombie == null) return;

        zombie.moveTo(survivor.getX(), survivor.getY(), survivor.getZ(),
                survivor.getYRot(), survivor.getXRot());
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = survivor.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                zombie.setItemSlot(slot, stack.copy());
                zombie.setDropChance(slot, 0.5F);
            }
        }
        zombie.getPersistentData().putBoolean("hza_archetype", true);
        zombie.getPersistentData().putBoolean("hza_clothed", true);

        for (int i = 0; i < survivor.getStash().getContainerSize(); i++) {
            ItemStack stack = survivor.getStash().getItem(i);
            if (!stack.isEmpty()) survivor.spawnAtLocation(stack);
        }

        level.addFreshEntity(zombie);
        survivor.discard();
    }

    private static void dropEverything(SurvivorEntity survivor) {
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = survivor.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                survivor.spawnAtLocation(stack.copy());
                survivor.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
        for (int i = 0; i < survivor.getStash().getContainerSize(); i++) {
            ItemStack stack = survivor.getStash().getItem(i);
            if (!stack.isEmpty()) survivor.spawnAtLocation(stack);
        }
        survivor.getStash().clearContent();
    }
}