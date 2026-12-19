package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.Mob
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

import java.util.Optional

object FazClothing {

    private const val FAZ = "faz_roleplay_plus"
    private const val SA = "sa_combat"

    private val SLOTS = arrayOf(
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    )
    private val PIECE = arrayOf("helmet", "chestplate", "leggings", "boots")

    private val FAMILIES = arrayOf(
        arrayOf("soldier_suit", "soldier"),
        arrayOf("camo_hoodie_suit", "soldier"),
        arrayOf("policeman_suit", "police"),
        arrayOf("firefighter_suit", "firefighter"),
        arrayOf("hazmat_suit", "hazmat"),
        arrayOf("astronaut_suit", "hazmat"),
        arrayOf("doctor_outfit", "medic"),
        arrayOf("chef_suit", "cook"),
        arrayOf("builder_suit", "worker"),
        arrayOf("prisoner_suit", "prisoner"),
        arrayOf("priest_robes", "clergy"),
        arrayOf("nun_cosplay", "clergy"),
        arrayOf("judge_cosplay", "formal"),
        arrayOf("graduation_suit", "formal"),
        arrayOf("black_suit", "formal"),
        arrayOf("white_suit", "formal"),
        arrayOf("king_costume", "formal"),
        arrayOf("gray_hoodie_suit", "civilian"),
        arrayOf("red_hoodie_suit", "civilian"),
        arrayOf("jeans_suit", "civilian"),
        arrayOf("blue_sweater", "civilian"),
        arrayOf("pink_jacket", "civilian"),
        arrayOf("leather_jacket", "civilian"),
        arrayOf("football_jacket", "civilian"),
        arrayOf("football_shirt", "civilian"),
        arrayOf("flower_shirt", "civilian"),
        arrayOf("summer_shirt", "civilian"),
        arrayOf("white_shirt", "civilian"),
        arrayOf("tetris_shirt", "civilian"),
        arrayOf("ugly_sweater", "civilian"),
        arrayOf("green_kimono", "civilian"),
        arrayOf("light_blue_kimono", "civilian"),
        arrayOf("orange_kimono", "civilian"),
        arrayOf("purple_kimono", "civilian"),
        arrayOf("red_kimono", "civilian"),
        arrayOf("yellow_kimono", "civilian"),
        arrayOf("dress", "civilian"),
        arrayOf("maiden_dress", "civilian"),
        arrayOf("bikini", "civilian"),
        arrayOf("party_clothes", "civilian"),
        arrayOf("caveman_robes", "civilian"),
        arrayOf("plumber_cosplay", "civilian"),
        arrayOf("squid_cosplay", "civilian"),
        arrayOf("santa_costume", "civilian"),
        arrayOf("mummy_costume", "civilian"),
        arrayOf("hot_dog_cosplay", "civilian"),
        arrayOf("alien_abduction_cosplay", "civilian")
    )

    private val MASKS = arrayOf(
        "bunny_mask_helmet", "chicken_mask_helmet", "clown_hair_helmet", "creeper_mask_helmet", "fox_mask_helmet", "hacker_mask_helmet", "pumpkin_mask_helmet", "eyepatch_helmet", "sunglasses_helmet"
    )

    private val SHOES = arrayOf("blue_shoes_boots", "green_shoes_boots", "red_shoes_boots")

    fun dress(mob: Mob, random: RandomSource, allowMasks: Boolean, dropChance: Float): String {
        val family = FAMILIES[random.nextInt(FAMILIES.size)]
        val outfit = family[0]
        val role = family[1]
        val sa = saSet(role)

        for (i in SLOTS.indices) {
            if (!HZAModConfig.clothingOverwriteArchetypes.get()
                && !mob.getItemBySlot(SLOTS[i]).isEmpty()) continue

            var picked: Item? = null

            if (sa != null && sa[i] != null && random.nextFloat() < 0.4f) {
                picked = resolve(SA, sa[i]!!)
            }
            if (picked == null && i < 3) {
                picked = resolve(FAZ, outfit + "_" + PIECE[i])
            }
            if (picked == null && i == 3) {
                picked = resolve(FAZ, SHOES[random.nextInt(SHOES.size)])
            }
            if (picked == null && sa != null && sa[i] != null) {
                picked = resolve(SA, sa[i]!!)
            }
            if (picked == null) continue

            mob.setItemSlot(SLOTS[i], ItemStack(picked))
            mob.setDropChance(SLOTS[i], dropChance)
        }

        if (mob.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            equip(mob, EquipmentSlot.CHEST, Items.LEATHER_CHESTPLATE, dropChance)
        }
        if (mob.getItemBySlot(EquipmentSlot.LEGS).isEmpty()) {
            equip(mob, EquipmentSlot.LEGS, Items.LEATHER_LEGGINGS, dropChance)
        }
        if (mob.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
            equip(mob, EquipmentSlot.FEET, Items.LEATHER_BOOTS, dropChance)
        }

        if (allowMasks && mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
            && random.nextFloat() < HZAModConfig.zombieMaskChance.get()) {
            val mask: Item? = resolve(FAZ, MASKS[random.nextInt(MASKS.size)])
            if (mask != null) {
                equip(mob, EquipmentSlot.HEAD, mask, dropChance)
            }
        }

        return role
    }

    private fun equip(mob: Mob, slot: EquipmentSlot, item: Item, dropChance: Float) {
        mob.setItemSlot(slot, ItemStack(item))
        mob.setDropChance(slot, dropChance)
    }

    private fun resolve(namespace: String, path: String): Item? {
        val item: Optional<Item> = BuiltInRegistries.ITEM.getOptional(ResourceLocation(namespace, path))
        return item.orElse(null)
    }

    private fun saSet(role: String): Array<String?>? {
        return when (role) {
            "police" -> arrayOf<String?>("rpd_police_hat", "rpd_police_uniform", "rpd_police_pants", "rpd_police_boots")
            "firefighter" -> arrayOf<String?>("firefighter_helmet", "firefighter_jacket", "firefighter_pants", "firefighter_boots")
            "hazmat" -> arrayOf<String?>("improvised_hazmat_helmet", "improvised_hazmat_suit", "improvised_hazmat_pants", "improvised_hazmat_boots")
            "soldier" -> arrayOf<String?>("umbrella_corp_helmet", "umbrella_corp_uniform", "umbrella_corp_pants", "umbrella_corp_boots")
            "civilian" -> arrayOf<String?>(null, "green_t_shirt", "blue_jeans", null)
            else -> null
        }
    }
}
