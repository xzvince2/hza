package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Optional;

public final class FazClothing {

    private static final String FAZ = "faz_roleplay_plus";
    private static final String SA = "sa_combat";

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final String[] PIECE = {"helmet", "chestplate", "leggings", "boots"};

    private static final String[][] FAMILIES = {
            {"soldier_suit", "soldier"},
            {"camo_hoodie_suit", "soldier"},
            {"policeman_suit", "police"},
            {"firefighter_suit", "firefighter"},
            {"hazmat_suit", "hazmat"},
            {"astronaut_suit", "hazmat"},
            {"doctor_outfit", "medic"},
            {"chef_suit", "cook"},
            {"builder_suit", "worker"},
            {"prisoner_suit", "prisoner"},
            {"priest_robes", "clergy"},
            {"nun_cosplay", "clergy"},
            {"judge_cosplay", "formal"},
            {"graduation_suit", "formal"},
            {"black_suit", "formal"},
            {"white_suit", "formal"},
            {"king_costume", "formal"},
            {"gray_hoodie_suit", "civilian"},
            {"red_hoodie_suit", "civilian"},
            {"jeans_suit", "civilian"},
            {"blue_sweater", "civilian"},
            {"pink_jacket", "civilian"},
            {"leather_jacket", "civilian"},
            {"football_jacket", "civilian"},
            {"football_shirt", "civilian"},
            {"flower_shirt", "civilian"},
            {"summer_shirt", "civilian"},
            {"white_shirt", "civilian"},
            {"tetris_shirt", "civilian"},
            {"ugly_sweater", "civilian"},
            {"green_kimono", "civilian"},
            {"light_blue_kimono", "civilian"},
            {"orange_kimono", "civilian"},
            {"purple_kimono", "civilian"},
            {"red_kimono", "civilian"},
            {"yellow_kimono", "civilian"},
            {"dress", "civilian"},
            {"maiden_dress", "civilian"},
            {"bikini", "civilian"},
            {"party_clothes", "civilian"},
            {"caveman_robes", "civilian"},
            {"plumber_cosplay", "civilian"},
            {"squid_cosplay", "civilian"},
            {"santa_costume", "civilian"},
            {"mummy_costume", "civilian"},
            {"hot_dog_cosplay", "civilian"},
            {"alien_abduction_cosplay", "civilian"}
    };

    private static final String[] MASKS = {
            "bunny_mask_helmet", "chicken_mask_helmet", "clown_hair_helmet", "creeper_mask_helmet",
            "fox_mask_helmet", "hacker_mask_helmet", "pumpkin_mask_helmet", "eyepatch_helmet", "sunglasses_helmet"
    };

    private static final String[] SHOES = {"blue_shoes_boots", "green_shoes_boots", "red_shoes_boots"};

    private FazClothing() {}

    public static String dress(Mob mob, RandomSource random, boolean allowMasks, float dropChance) {
        String[] family = FAMILIES[random.nextInt(FAMILIES.length)];
        String outfit = family[0];
        String role = family[1];
        String[] sa = saSet(role);

        for (int i = 0; i < SLOTS.length; i++) {
            if (!HZAModConfig.clothingOverwriteArchetypes.get()
                    && !mob.getItemBySlot(SLOTS[i]).isEmpty()) continue;

            Item picked = null;

            if (sa != null && sa[i] != null && random.nextFloat() < 0.4F) {
                picked = resolve(SA, sa[i]);
            }
            if (picked == null && i < 3) {
                picked = resolve(FAZ, outfit + "_" + PIECE[i]);
            }
            if (picked == null && i == 3) {
                picked = resolve(FAZ, SHOES[random.nextInt(SHOES.length)]);
            }
            if (picked == null && sa != null && sa[i] != null) {
                picked = resolve(SA, sa[i]);
            }
            if (picked == null) continue;

            mob.setItemSlot(SLOTS[i], new ItemStack(picked));
            mob.setDropChance(SLOTS[i], dropChance);
        }

        if (mob.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            equip(mob, EquipmentSlot.CHEST, Items.LEATHER_CHESTPLATE, dropChance);
        }
        if (mob.getItemBySlot(EquipmentSlot.LEGS).isEmpty()) {
            equip(mob, EquipmentSlot.LEGS, Items.LEATHER_LEGGINGS, dropChance);
        }
        if (mob.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
            equip(mob, EquipmentSlot.FEET, Items.LEATHER_BOOTS, dropChance);
        }

        if (allowMasks && mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                && random.nextFloat() < HZAModConfig.zombieMaskChance.get()) {
            Item mask = resolve(FAZ, MASKS[random.nextInt(MASKS.length)]);
            if (mask != null) {
                equip(mob, EquipmentSlot.HEAD, mask, dropChance);
            }
        }

        return role;
    }

    private static void equip(Mob mob, EquipmentSlot slot, Item item, float dropChance) {
        mob.setItemSlot(slot, new ItemStack(item));
        mob.setDropChance(slot, dropChance);
    }

    private static Item resolve(String namespace, String path) {
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(new ResourceLocation(namespace, path));
        return item.orElse(null);
    }

    private static String[] saSet(String role) {
        return switch (role) {
            case "police" -> new String[]{"rpd_police_hat", "rpd_police_uniform", "rpd_police_pants", "rpd_police_boots"};
            case "firefighter" -> new String[]{"firefighter_helmet", "firefighter_jacket", "firefighter_pants", "firefighter_boots"};
            case "hazmat" -> new String[]{"improvised_hazmat_helmet", "improvised_hazmat_suit", "improvised_hazmat_pants", "improvised_hazmat_boots"};
            case "soldier" -> new String[]{"umbrella_corp_helmet", "umbrella_corp_uniform", "umbrella_corp_pants", "umbrella_corp_boots"};
            case "civilian" -> new String[]{null, "green_t_shirt", "blue_jeans", null};
            default -> null;
        };
    }
}