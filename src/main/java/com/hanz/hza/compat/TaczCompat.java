package com.hanz.hza.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.function.Supplier;

public final class TaczCompat {

    private static final org.apache.logging.log4j.Logger LOGGER =
            org.apache.logging.log4j.LogManager.getLogger("HZA-Tacz");

    public static final String[][] GUNS = {
            {"ak47", "762x39"},
            {"ak74m", "545x39"},
            {"m4a1", "556x45"},
            {"m16a4", "556x45"},
            {"hk416d", "556x45"},
            {"scar_l", "556x45"},
            {"g36k", "556x45"},
            {"aug", "556x45"},
            {"scar_h", "308"},
            {"fn_fal", "308"},
            {"sks_tactical", "762x39"},
            {"glock_17", "9mm"},
            {"m1911", "45acp"},
            {"cz75", "9mm"},
            {"p320", "9mm"},
            {"uzi", "9mm"},
            {"hk_mp5a5", "9mm"},
            {"ump45", "45acp"},
            {"vector45", "45acp"},
            {"p90", "57x28"},
            {"m870", "12g"},
            {"m1014", "12g"}
    };

    private static boolean checked;
    private static boolean available;
    private static Method fromLivingEntity;
    private static Method drawMethod;
    private static Method shootMethod;
    private static Method reloadMethod;

    private static boolean itemChecked;
    private static Item gunItem;
    private static Item ammoItem;

    private TaczCompat() {}

    private static void resolveItems() {
        if (itemChecked) return;
        itemChecked = true;
        gunItem = BuiltInRegistries.ITEM.getOptional(new ResourceLocation("tacz", "modern_kinetic_gun")).orElse(null);
        ammoItem = BuiltInRegistries.ITEM.getOptional(new ResourceLocation("tacz", "ammo")).orElse(null);
        LOGGER.info("[HZA] TACZ items -> gun: {}, ammo: {}",
                gunItem == null ? "MISSING" : "ok",
                ammoItem == null ? "MISSING" : "ok");
    }

    public static ItemStack createGun(String gunId, int loadedAmmo) {
        resolveItems();
        if (gunItem == null) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(gunItem);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString("GunId", "tacz:" + gunId);
        tag.putInt("GunCurrentAmmoCount", loadedAmmo);
        tag.putString("GunFireMode", "AUTO");
        return stack;
    }

    public static ItemStack createAmmo(String caliber, int count) {
        resolveItems();
        if (ammoItem == null) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(ammoItem, count);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString("AmmoId", "tacz:" + caliber);
        return stack;
    }

    public static boolean isGun(ItemStack stack) {
        resolveItems();
        return gunItem != null && !stack.isEmpty() && stack.is(gunItem);
    }

    public static boolean available() {
        if (!checked) {
            checked = true;
            available = resolveApi();
        }
        return available;
    }

    private static boolean resolveApi() {
        if (!ModList.get().isLoaded("tacz")) return false;
        try {
            Class<?> op = Class.forName("com.tacz.guns.api.entity.IGunOperator");
            fromLivingEntity = op.getMethod("fromLivingEntity", LivingEntity.class);
            drawMethod = op.getMethod("draw", Supplier.class);
            shootMethod = op.getMethod("shoot", Supplier.class, Supplier.class);
            reloadMethod = op.getMethod("reload");
            LOGGER.info("[HZA] TACZ gun operator API bound successfully.");
            return true;
        } catch (Throwable t) {
            LOGGER.warn("[HZA] TACZ present but gun API binding failed: {}", t.toString());
            return false;
        }
    }

    private static Object operator(LivingEntity entity) {
        if (!available()) return null;
        try {
            return fromLivingEntity.invoke(null, entity);
        } catch (Throwable t) {
            return null;
        }
    }

    public static void draw(LivingEntity entity) {
        Object op = operator(entity);
        if (op == null) return;
        ItemStack gun = entity.getMainHandItem();
        try {
            drawMethod.invoke(op, (Supplier<ItemStack>) () -> gun);
        } catch (Throwable ignored) {}
    }

    public static boolean shoot(LivingEntity entity, float yaw, float pitch) {
        Object op = operator(entity);
        if (op == null) return false;
        try {
            Supplier<Float> pitchSup = () -> pitch;
            Supplier<Float> yawSup = () -> yaw;
            Object result = shootMethod.invoke(op, pitchSup, yawSup);
            return result != null && "SUCCESS".equals(String.valueOf(result));
        } catch (Throwable t) {
            return false;
        }
    }

    public static void reload(LivingEntity entity) {
        Object op = operator(entity);
        if (op == null) return;
        try {
            reloadMethod.invoke(op);
        } catch (Throwable ignored) {}
    }
    
    public static boolean isAmmo(ItemStack stack) {
        resolveItems();
        return ammoItem != null && !stack.isEmpty() && stack.is(ammoItem);
    }
}