package com.hanz.hza.entity

import com.hanz.hza.init.HzaMenus
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.InventoryMenu
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

class SurvivorInventoryMenu(id: Int, playerInv: Inventory, @JvmField val survivor: SurvivorEntity) :
    AbstractContainerMenu(HzaMenus.SURVIVOR_INVENTORY.get(), id) {

    constructor(id: Int, playerInv: Inventory, buf: FriendlyByteBuf) :
        this(id, playerInv, playerInv.player.level().getEntity(buf.readVarInt()) as SurvivorEntity)

    init {
        for (i in GEAR_ORDER.indices) {
            this.addSlot(GearSlot(survivor, GEAR_ORDER[i], 8 + i * 18, 20))
        }

        val stash: Container = survivor.getStash()
        for (row in 0 until 3) {
            for (col in 0 until 9) {
                this.addSlot(Slot(stash, col + row * 9, 8 + col * 18, 84 + row * 18))
            }
        }

        for (row in 0 until 3) {
            for (col in 0 until 9) {
                this.addSlot(Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 156 + row * 18))
            }
        }

        for (col in 0 until 9) {
            this.addSlot(Slot(playerInv, col, 8 + col * 18, 216))
        }
    }

    override fun stillValid(player: Player): Boolean {
        return !survivor.isRemoved() && player.distanceToSqr(survivor) < 64.0
    }

    override fun quickMoveStack(player: Player, index: Int): ItemStack {
        val slot: Slot = this.slots[index]
        if (!slot.hasItem()) return ItemStack.EMPTY
        val stack: ItemStack = slot.getItem()
        val copy: ItemStack = stack.copy()

        if (index < 33) {
            if (!this.moveItemStackTo(stack, 33, 69, true)) return ItemStack.EMPTY
        } else {
            if (!this.moveItemStackTo(stack, 6, 33, false)) return ItemStack.EMPTY
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY)
        } else {
            slot.setChanged()
        }
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY
        slot.onTake(player, stack)
        return copy
    }

    private class GearSlot(
        private val survivor: SurvivorEntity,
        private val gearSlot: EquipmentSlot,
        x: Int,
        y: Int
    ) : Slot(DUMMY, 0, x, y) {

        init {
            // Same ghost icons the player's own armor slots show when empty
            val sprite = when (gearSlot) {
                EquipmentSlot.HEAD -> InventoryMenu.EMPTY_ARMOR_SLOT_HELMET
                EquipmentSlot.CHEST -> InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE
                EquipmentSlot.LEGS -> InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS
                EquipmentSlot.FEET -> InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
                EquipmentSlot.OFFHAND -> InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD
                else -> null
            }
            if (sprite != null) this.setBackground(InventoryMenu.BLOCK_ATLAS, sprite)
        }

        override fun getItem(): ItemStack {
            return survivor.getItemBySlot(gearSlot)
        }

        override fun set(stack: ItemStack) {
            survivor.setItemSlot(gearSlot, stack)
        }

        override fun remove(amount: Int): ItemStack {
            val current: ItemStack = survivor.getItemBySlot(gearSlot)
            if (current.isEmpty()) return ItemStack.EMPTY
            val split: ItemStack = current.split(amount)
            survivor.setItemSlot(gearSlot, current)
            return split
        }

        override fun setChanged() {
        }

        override fun mayPlace(stack: ItemStack): Boolean {
            if (gearSlot == EquipmentSlot.MAINHAND || gearSlot == EquipmentSlot.OFFHAND) return true
            return stack.canEquip(gearSlot, survivor)
        }

        override fun getMaxStackSize(): Int {
            return 1
        }

        override fun getMaxStackSize(stack: ItemStack): Int {
            return 1
        }
    }

    companion object {
        private val DUMMY: Container = SimpleContainer(0)
        private val GEAR_ORDER = arrayOf(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
        )
    }
}
