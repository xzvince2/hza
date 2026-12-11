package com.hanz.hza.ai;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;

import java.util.UUID;

public final class VariantManager {

    private static final UUID TANK_SPEED_UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000001");
    private static final UUID TANK_HEALTH_UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000002");
    private static final UUID TANK_DAMAGE_UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000003");
    private static final UUID TANK_KB_UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000004");
    private static final UUID RUNNER_SPEED_UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000005");
    private static final UUID ANGER_SPEED_UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000006");
    private static final UUID ANGER_DAMAGE_UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000007");

    private VariantManager() {}

    public static void assign(Zombie zombie, ServerLevel level) {
        if (!HZAModConfig.enableVariants.get()) return;
        CompoundTag tag = zombie.getPersistentData();
        if (tag.contains("hza_variant")) return;

        double roll = level.random.nextDouble();
        double tank = HZAModConfig.variantTankChance.get();
        double runner = HZAModConfig.variantRunnerChance.get();
        double angry = HZAModConfig.variantAngryChance.get();

        String variant;
        if (roll < tank) {
            variant = "tank";
        } else if (roll < tank + runner) {
            variant = "runner";
        } else if (roll < tank + runner + angry) {
            variant = "angry";
        } else {
            variant = "normal";
        }

        tag.putString("hza_variant", variant);
        applyVariantStats(zombie, variant);
    }

    private static void applyVariantStats(Zombie zombie, String variant) {
        switch (variant) {
            case "tank" -> {
                applyModifier(zombie, Attributes.MOVEMENT_SPEED, TANK_SPEED_UUID, "hza_variant_tank_speed", HZAModConfig.tankSpeedMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE);
                applyModifier(zombie, Attributes.MAX_HEALTH, TANK_HEALTH_UUID, "hza_variant_tank_health", HZAModConfig.tankHealthBonus.get(), AttributeModifier.Operation.ADDITION);
                applyModifier(zombie, Attributes.ATTACK_DAMAGE, TANK_DAMAGE_UUID, "hza_variant_tank_damage", HZAModConfig.tankDamageMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE);
                applyModifier(zombie, Attributes.KNOCKBACK_RESISTANCE, TANK_KB_UUID, "hza_variant_tank_kb", HZAModConfig.tankKnockbackResistance.get(), AttributeModifier.Operation.ADDITION);
                zombie.setHealth(zombie.getMaxHealth());
            }
            case "runner" -> {
                applyModifier(zombie, Attributes.MOVEMENT_SPEED, RUNNER_SPEED_UUID, "hza_variant_runner_speed", HZAModConfig.runnerSpeedMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE);
            }
            default -> {
            }
        }
    }

    public static boolean isAngryVariant(Zombie zombie) {
        return "angry".equals(zombie.getPersistentData().getString("hza_variant"));
    }

    public static void enrage(Zombie zombie) {
        CompoundTag tag = zombie.getPersistentData();
        if (tag.contains("hza_enraged")) return;
        tag.putBoolean("hza_enraged", true);
        applyModifier(zombie, Attributes.MOVEMENT_SPEED, ANGER_SPEED_UUID, "hza_variant_anger_speed", HZAModConfig.angerSpeedBoost.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        applyModifier(zombie, Attributes.ATTACK_DAMAGE, ANGER_DAMAGE_UUID, "hza_variant_anger_damage", HZAModConfig.angerDamageBoost.get(), AttributeModifier.Operation.MULTIPLY_BASE);
    }

    private static void applyModifier(Zombie zombie, Attribute attribute, UUID uuid, String name, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = zombie.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(uuid);
        if (amount != 0) {
            instance.addPermanentModifier(new AttributeModifier(uuid, name, amount, operation));
        }
    }
}