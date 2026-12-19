package com.hanz.hza.init

import com.hanz.hza.HZA
import com.hanz.hza.entity.SurvivorInventoryMenu
import net.minecraft.world.inventory.MenuType
import net.minecraftforge.common.extensions.IForgeMenuType
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

object HzaMenus {

    val MENUS: DeferredRegister<MenuType<*>> =
        DeferredRegister.create(ForgeRegistries.MENU_TYPES, HZA.MODID)

    val SURVIVOR_INVENTORY: RegistryObject<MenuType<SurvivorInventoryMenu>> =
        MENUS.register("survivor_inventory") {
            IForgeMenuType.create { id, inv, buf -> SurvivorInventoryMenu(id, inv, buf) }
        }
}
