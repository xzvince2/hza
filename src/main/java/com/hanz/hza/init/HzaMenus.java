package com.hanz.hza.init;

import com.hanz.hza.HZA;
import com.hanz.hza.entity.SurvivorInventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class HzaMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, HZA.MODID);

    public static final RegistryObject<MenuType<SurvivorInventoryMenu>> SURVIVOR_INVENTORY =
            MENUS.register("survivor_inventory", () -> IForgeMenuType.create(SurvivorInventoryMenu::new));
}