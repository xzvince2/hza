package com.hanz.hza.entity;

import com.hanz.hza.compat.TaczCompat;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SurvivorFactions {

    private SurvivorFactions() {}

    public static String factionFor(String role, RandomSource random, double banditChance) {
        if ("prisoner".equals(role) || "biker".equals(role)) return "bandit";
        if (random.nextFloat() < banditChance) return "bandit";
        if ("soldier".equals(role) || "police".equals(role)
                || "firefighter".equals(role) || "hazmat".equals(role)) {
            return "military";
        }
        return "civilian";
    }

    public static boolean hostileTo(String self, String other) {
        if (self == null || other == null) return false;
        if (self.equals(other)) return false;
        if ("bandit".equals(self)) return true;
        return "bandit".equals(other);
    }

    public static void arm(SurvivorEntity survivor, RandomSource random) {
        if (HZAModConfig.enableSurvivorGuns.get()
                && random.nextFloat() < HZAModConfig.survivorGunChance.get()
                && armGun(survivor, random)) {
            return;
        }

        String faction = survivor.getFaction();
        Item weapon = null;
        if ("bandit".equals(faction)) {
            Item[] pool = {Items.IRON_AXE, Items.IRON_SWORD, Items.STONE_AXE, Items.STONE_SWORD};
            weapon = pool[random.nextInt(pool.length)];
        } else if ("military".equals(faction)) {
            weapon = Items.IRON_SWORD;
        } else if (random.nextFloat() < 0.3F) {
            weapon = Items.STONE_SWORD;
        }
        if (weapon != null) {
            survivor.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
            survivor.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
        }
    }

    private static boolean armGun(SurvivorEntity survivor, RandomSource random) {
        String[] pair = TaczCompat.GUNS[random.nextInt(TaczCompat.GUNS.length)];

        ItemStack gun = TaczCompat.createGun(pair[0], 30);
        if (gun.isEmpty()) return false;

        survivor.setItemSlot(EquipmentSlot.MAINHAND, gun);
        survivor.setDropChance(EquipmentSlot.MAINHAND, 1.0F);

        ItemStack ammo = TaczCompat.createAmmo(pair[1], 64);
        if (!ammo.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                survivor.getStash().addItem(ammo.copy());
            }
        }
        return true;
    }
}