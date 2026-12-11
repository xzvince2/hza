package com.hanz.hza.entity;

import com.hanz.hza.compat.TaczCompat;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public class SurvivorLoot {

    public static void rollStash(SurvivorEntity survivor, RandomSource random) {
        SimpleContainer stash = survivor.getStash();

        for (int i = 0; i < stash.getContainerSize(); i++) {
            ItemStack stack = stash.getItem(i);
            if (!stack.isEmpty() && TaczCompat.isAmmo(stack)) {
                stack.setCount(8 + random.nextInt(41));
            }
        }

        int foodRolls = 1 + random.nextInt(3);
        for (int i = 0; i < foodRolls; i++) {
            addRandom(stash, HZAModConfig.survivorLootFoods.get(), 1 + random.nextInt(4), random);
        }

        int miscRolls = random.nextInt(4);
        for (int i = 0; i < miscRolls; i++) {
            addRandom(stash, HZAModConfig.survivorLootMisc.get(), 1 + random.nextInt(3), random);
        }

        if (random.nextFloat() < 0.5F) {
            addRandom(stash, HZAModConfig.survivorLootTools.get(), 1, random);
        }
    }

    private static void addRandom(SimpleContainer stash, List<? extends String> ids, int count, RandomSource random) {
        if (ids.isEmpty()) return;
        String id = ids.get(random.nextInt(ids.size()));
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(new ResourceLocation(id));
        if (item.isEmpty()) return;
        stash.addItem(new ItemStack(item.get(), count));
    }
}