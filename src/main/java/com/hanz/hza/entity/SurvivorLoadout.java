package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.util.RandomSource;

public final class SurvivorLoadout {

    private SurvivorLoadout() {}

    public static void assign(SurvivorEntity survivor, RandomSource random) {
        if (!HZAModConfig.enableSurvivorClothing.get()) {
            survivor.setRole("civilian");
            return;
        }
        String role = FazClothing.dress(survivor, random, false, 1.0F);
        survivor.setRole(role);
    }
}