package com.hanz.hza.ai

import com.hanz.hza.config.HZAModConfig
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.monster.Zombie
import java.util.UUID

object VariantManager {

    private val TANK_SPEED_UUID: UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000001")
    private val TANK_HEALTH_UUID: UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000002")
    private val TANK_DAMAGE_UUID: UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000003")
    private val TANK_KB_UUID: UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000004")
    private val RUNNER_SPEED_UUID: UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000005")
    private val ANGER_SPEED_UUID: UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000006")
    private val ANGER_DAMAGE_UUID: UUID = UUID.fromString("7a1b2c3d-1111-4aaa-8bbb-000000000007")

    fun assign(zombie: Zombie, level: ServerLevel) {
        if (!HZAModConfig.enableVariants.get()) return
        val tag = zombie.persistentData
        if (tag.contains("hza_variant")) return

        val roll = level.random.nextDouble()
        val tank: Double = HZAModConfig.variantTankChance.get()
        val runner: Double = HZAModConfig.variantRunnerChance.get()
        val angry: Double = HZAModConfig.variantAngryChance.get()

        val variant: String
        if (roll < tank) {
            variant = "tank"
        } else if (roll < tank + runner) {
            variant = "runner"
        } else if (roll < tank + runner + angry) {
            variant = "angry"
        } else {
            variant = "normal"
        }

        tag.putString("hza_variant", variant)
        applyVariantStats(zombie, variant)
    }

    private fun applyVariantStats(zombie: Zombie, variant: String) {
        when (variant) {
            "tank" -> {
                applyModifier(zombie, Attributes.MOVEMENT_SPEED, TANK_SPEED_UUID, "hza_variant_tank_speed", HZAModConfig.tankSpeedMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE)
                applyModifier(zombie, Attributes.MAX_HEALTH, TANK_HEALTH_UUID, "hza_variant_tank_health", HZAModConfig.tankHealthBonus.get(), AttributeModifier.Operation.ADDITION)
                applyModifier(zombie, Attributes.ATTACK_DAMAGE, TANK_DAMAGE_UUID, "hza_variant_tank_damage", HZAModConfig.tankDamageMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE)
                applyModifier(zombie, Attributes.KNOCKBACK_RESISTANCE, TANK_KB_UUID, "hza_variant_tank_kb", HZAModConfig.tankKnockbackResistance.get(), AttributeModifier.Operation.ADDITION)
                zombie.health = zombie.maxHealth
            }
            "runner" -> {
                applyModifier(zombie, Attributes.MOVEMENT_SPEED, RUNNER_SPEED_UUID, "hza_variant_runner_speed", HZAModConfig.runnerSpeedMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE)
            }
            else -> {
            }
        }
    }

    fun isAngryVariant(zombie: Zombie): Boolean {
        return "angry" == zombie.persistentData.getString("hza_variant")
    }

    fun enrage(zombie: Zombie) {
        val tag = zombie.persistentData
        if (tag.contains("hza_enraged")) return
        tag.putBoolean("hza_enraged", true)
        applyModifier(zombie, Attributes.MOVEMENT_SPEED, ANGER_SPEED_UUID, "hza_variant_anger_speed", HZAModConfig.angerSpeedBoost.get(), AttributeModifier.Operation.MULTIPLY_BASE)
        applyModifier(zombie, Attributes.ATTACK_DAMAGE, ANGER_DAMAGE_UUID, "hza_variant_anger_damage", HZAModConfig.angerDamageBoost.get(), AttributeModifier.Operation.MULTIPLY_BASE)
    }

    private fun applyModifier(zombie: Zombie, attribute: Attribute, uuid: UUID, name: String, amount: Double, operation: AttributeModifier.Operation) {
        val instance = zombie.getAttribute(attribute) ?: return
        instance.removeModifier(uuid)
        if (amount != 0.0) {
            instance.addPermanentModifier(AttributeModifier(uuid, name, amount, operation))
        }
    }
}
