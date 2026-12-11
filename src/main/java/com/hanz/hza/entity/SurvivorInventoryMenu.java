package com.hanz.hza.entity;

import com.hanz.hza.init.HzaMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SurvivorInventoryMenu extends AbstractContainerMenu {

    private static final Container DUMMY = new SimpleContainer(0);
    private static final EquipmentSlot[] GEAR_ORDER = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };

    public final SurvivorEntity survivor;

    public SurvivorInventoryMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, (SurvivorEntity) playerInv.player.level().getEntity(buf.readVarInt()));
    }

    public SurvivorInventoryMenu(int id, Inventory playerInv, SurvivorEntity survivor) {
        super(HzaMenus.SURVIVOR_INVENTORY.get(), id);
        this.survivor = survivor;

        for (int i = 0; i < GEAR_ORDER.length; i++) {
            this.addSlot(new GearSlot(survivor, GEAR_ORDER[i], 8 + i * 18, 20));
        }

        Container stash = survivor.getStash();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(stash, col + row * 9, 8 + col * 18, 84 + row * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 156 + row * 18));
            }
        }

        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 216));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !survivor.isRemoved() && player.distanceToSqr(survivor) < 64.0D;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < 33) {
            if (!this.moveItemStackTo(stack, 33, 69, true)) return ItemStack.EMPTY;
        } else {
            if (!this.moveItemStackTo(stack, 6, 33, false)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    private static class GearSlot extends Slot {

        private final SurvivorEntity survivor;
        private final EquipmentSlot gearSlot;

        GearSlot(SurvivorEntity survivor, EquipmentSlot gearSlot, int x, int y) {
            super(DUMMY, 0, x, y);
            this.survivor = survivor;
            this.gearSlot = gearSlot;
        }

        @Override
        public ItemStack getItem() {
            return survivor.getItemBySlot(gearSlot);
        }

        @Override
        public void set(ItemStack stack) {
            survivor.setItemSlot(gearSlot, stack);
        }

        @Override
        public ItemStack remove(int amount) {
            ItemStack current = survivor.getItemBySlot(gearSlot);
            if (current.isEmpty()) return ItemStack.EMPTY;
            ItemStack split = current.split(amount);
            survivor.setItemSlot(gearSlot, current);
            return split;
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (gearSlot == EquipmentSlot.MAINHAND || gearSlot == EquipmentSlot.OFFHAND) return true;
            return stack.canEquip(gearSlot, survivor);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return 1;
        }
    }
}