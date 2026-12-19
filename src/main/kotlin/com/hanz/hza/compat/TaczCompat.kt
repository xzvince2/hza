package com.hanz.hza.compat

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraftforge.fml.ModList
import java.lang.reflect.Method
import java.util.function.Supplier

object TaczCompat {

    private val LOGGER: org.apache.logging.log4j.Logger =
        org.apache.logging.log4j.LogManager.getLogger("HZA-Tacz")

    @JvmField
    val GUNS: Array<Array<String>> = arrayOf(
        arrayOf("ak47", "762x39"),
        arrayOf("ak74m", "545x39"),
        arrayOf("m4a1", "556x45"),
        arrayOf("m16a4", "556x45"),
        arrayOf("hk416d", "556x45"),
        arrayOf("scar_l", "556x45"),
        arrayOf("g36k", "556x45"),
        arrayOf("aug", "556x45"),
        arrayOf("scar_h", "308"),
        arrayOf("fn_fal", "308"),
        arrayOf("sks_tactical", "762x39"),
        arrayOf("glock_17", "9mm"),
        arrayOf("m1911", "45acp"),
        arrayOf("cz75", "9mm"),
        arrayOf("p320", "9mm"),
        arrayOf("uzi", "9mm"),
        arrayOf("hk_mp5a5", "9mm"),
        arrayOf("ump45", "45acp"),
        arrayOf("vector45", "45acp"),
        arrayOf("p90", "57x28"),
        arrayOf("m870", "12g"),
        arrayOf("m1014", "12g")
    )

    private var checked = false
    private var available = false
    private var fromLivingEntity: Method? = null
    private var drawMethod: Method? = null
    private var shootMethod: Method? = null
    private var reloadMethod: Method? = null

    private var itemChecked = false
    private var gunItem: Item? = null
    private var ammoItem: Item? = null

    private fun resolveItems() {
        if (itemChecked) return
        itemChecked = true
        gunItem = BuiltInRegistries.ITEM.getOptional(ResourceLocation("tacz", "modern_kinetic_gun")).orElse(null)
        ammoItem = BuiltInRegistries.ITEM.getOptional(ResourceLocation("tacz", "ammo")).orElse(null)
        LOGGER.info("[HZA] TACZ items -> gun: {}, ammo: {}",
            if (gunItem == null) "MISSING" else "ok",
            if (ammoItem == null) "MISSING" else "ok")
    }

    fun createGun(gunId: String, loadedAmmo: Int): ItemStack {
        resolveItems()
        val gun = gunItem ?: return ItemStack.EMPTY
        val stack = ItemStack(gun)
        val tag: CompoundTag = stack.orCreateTag
        tag.putString("GunId", "tacz:" + gunId)
        tag.putInt("GunCurrentAmmoCount", loadedAmmo)
        tag.putString("GunFireMode", "AUTO")
        return stack
    }

    fun createAmmo(caliber: String, count: Int): ItemStack {
        resolveItems()
        val ammo = ammoItem ?: return ItemStack.EMPTY
        val stack = ItemStack(ammo, count)
        val tag: CompoundTag = stack.orCreateTag
        tag.putString("AmmoId", "tacz:" + caliber)
        return stack
    }

    fun isGun(stack: ItemStack): Boolean {
        resolveItems()
        val gun = gunItem
        return gun != null && !stack.isEmpty && stack.`is`(gun)
    }

    fun available(): Boolean {
        if (!checked) {
            checked = true
            available = resolveApi()
        }
        return available
    }

    private fun resolveApi(): Boolean {
        if (!ModList.get().isLoaded("tacz")) return false
        try {
            val op: Class<*> = Class.forName("com.tacz.guns.api.entity.IGunOperator")
            fromLivingEntity = op.getMethod("fromLivingEntity", LivingEntity::class.java)
            drawMethod = op.getMethod("draw", Supplier::class.java)
            shootMethod = op.getMethod("shoot", Supplier::class.java, Supplier::class.java)
            reloadMethod = op.getMethod("reload")
            LOGGER.info("[HZA] TACZ gun operator API bound successfully.")
            return true
        } catch (t: Throwable) {
            LOGGER.warn("[HZA] TACZ present but gun API binding failed: {}", t.toString())
            return false
        }
    }

    private fun operator(entity: LivingEntity): Any? {
        if (!available()) return null
        return try {
            fromLivingEntity!!.invoke(null, entity)
        } catch (t: Throwable) {
            null
        }
    }

    fun draw(entity: LivingEntity) {
        val op = operator(entity) ?: return
        val gun: ItemStack = entity.mainHandItem
        try {
            drawMethod!!.invoke(op, Supplier<ItemStack> { gun })
        } catch (ignored: Throwable) {}
    }

    fun shoot(entity: LivingEntity, yaw: Float, pitch: Float): Boolean {
        val op = operator(entity) ?: return false
        return try {
            val pitchSup = Supplier<Float> { pitch }
            val yawSup = Supplier<Float> { yaw }
            val result = shootMethod!!.invoke(op, pitchSup, yawSup)
            result != null && "SUCCESS" == result.toString()
        } catch (t: Throwable) {
            false
        }
    }

    fun reload(entity: LivingEntity) {
        val op = operator(entity) ?: return
        try {
            reloadMethod!!.invoke(op)
        } catch (ignored: Throwable) {}
    }

    fun isAmmo(stack: ItemStack): Boolean {
        resolveItems()
        val ammo = ammoItem
        return ammo != null && !stack.isEmpty && stack.`is`(ammo)
    }
}
