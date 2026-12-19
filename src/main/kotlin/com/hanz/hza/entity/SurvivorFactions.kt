package com.hanz.hza.entity

import com.hanz.hza.compat.TaczCompat
import com.hanz.hza.config.HZAModConfig
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

object SurvivorFactions {

    fun factionFor(role: String?, random: RandomSource, banditChance: Double): String {
        if ("prisoner" == role || "biker" == role) return "bandit"
        if (random.nextFloat() < banditChance) return "bandit"
        if ("soldier" == role || "police" == role
            || "firefighter" == role || "hazmat" == role) {
            return "military"
        }
        return "civilian"
    }

    fun hostileTo(self: String?, other: String?): Boolean {
        if (self == null || other == null) return false
        if (self == other) return false
        if ("bandit" == self) return true
        return "bandit" == other
    }

    fun arm(survivor: SurvivorEntity, random: RandomSource) {
        if (HZAModConfig.enableSurvivorGuns.get()
            && random.nextFloat() < HZAModConfig.survivorGunChance.get()
            && armGun(survivor, random)) {
            return
        }

        val faction: String? = survivor.getFaction()
        var weapon: Item? = null
        if ("bandit" == faction) {
            val pool = arrayOf<Item>(Items.IRON_AXE, Items.IRON_SWORD, Items.STONE_AXE, Items.STONE_SWORD)
            weapon = pool[random.nextInt(pool.size)]
        } else if ("military" == faction) {
            weapon = Items.IRON_SWORD
        } else if (random.nextFloat() < 0.3f) {
            weapon = Items.STONE_SWORD
        }
        if (weapon != null) {
            survivor.setItemSlot(EquipmentSlot.MAINHAND, ItemStack(weapon))
            survivor.setDropChance(EquipmentSlot.MAINHAND, 1.0f)
        }
    }

    private fun armGun(survivor: SurvivorEntity, random: RandomSource): Boolean {
        val pair = TaczCompat.GUNS[random.nextInt(TaczCompat.GUNS.size)]

        val gun: ItemStack = TaczCompat.createGun(pair[0], 30)
        if (gun.isEmpty()) return false

        survivor.setItemSlot(EquipmentSlot.MAINHAND, gun)
        survivor.setDropChance(EquipmentSlot.MAINHAND, 1.0f)

        val ammo: ItemStack = TaczCompat.createAmmo(pair[1], 64)
        if (!ammo.isEmpty()) {
            for (i in 0 until 3) {
                survivor.getStash().addItem(ammo.copy())
            }
        }
        return true
    }
}
