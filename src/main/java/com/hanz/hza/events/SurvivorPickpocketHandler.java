package com.hanz.hza.events;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.entity.SurvivorEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID)
public class SurvivorPickpocketHandler {

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!HZAModConfig.enableBanditPickpocket.get()) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide) return;
        if (!(event.getSource().getEntity() instanceof SurvivorEntity bandit)) return;
        if (!"bandit".equals(bandit.getFaction())) return;
        if (bandit.getRandom().nextFloat() >= HZAModConfig.banditPickpocketChance.get()) return;

        int slot = bandit.getRandom().nextInt(player.getInventory().getContainerSize());
        ItemStack stack = player.getInventory().getItem(slot);
        if (stack.isEmpty()) return;

        bandit.getStash().addItem(stack.copy());
        player.getInventory().setItem(slot, ItemStack.EMPTY);
    }
}