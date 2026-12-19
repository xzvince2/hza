package com.hanz.hza.client

import com.hanz.hza.entity.SurvivorEntity
import com.hanz.hza.entity.SurvivorInventoryMenu
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.entity.player.Inventory
import org.joml.Quaternionf

class SurvivorInventoryScreen(menu: SurvivorInventoryMenu, inv: Inventory, title: Component) :
    AbstractContainerScreen<SurvivorInventoryMenu>(menu, inv, title) {

    init {
        this.imageWidth = 176
        this.imageHeight = 242
        this.titleLabelX = 8
        this.titleLabelY = 6
        this.inventoryLabelX = 8
        this.inventoryLabelY = 146
    }

    override fun renderBg(g: GuiGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        val x = this.leftPos
        val y = this.topPos
        g.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6.toInt())
        g.fill(x, y, x + this.imageWidth, y + 1, 0xFFFFFFFF.toInt())
        g.fill(x, y, x + 1, y + this.imageHeight, 0xFFFFFFFF.toInt())
        g.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, 0xFF555555.toInt())
        g.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, 0xFF555555.toInt())

        for (slot in this.menu.slots) {
            slotBg(g, x + slot.x, y + slot.y)
        }

        g.fill(x + 120, y + 20, x + 170, y + 84, 0xFF8B8B8B.toInt())
        g.fill(x + 121, y + 21, x + 169, y + 83, 0xFF000000.toInt())
        val ex = x + 145
        val ey = y + 78
        val pose = Quaternionf().rotationXYZ(0.0f, 0.0f, Math.PI.toFloat())
        val camera = Quaternionf().rotationXYZ(0.0f, 0.0f, Math.PI.toFloat())
        val s: SurvivorEntity = this.menu.survivor
        val bO = s.yBodyRotO
        val b = s.yBodyRot
        val hO = s.yHeadRotO
        val h = s.yHeadRot
        val rO = s.yRotO
        val r = s.getYRot()
        val xO = s.xRotO
        val xr = s.getXRot()
        s.yBodyRotO = 180.0f; s.yBodyRot = 180.0f
        s.yHeadRotO = 180.0f; s.yHeadRot = 180.0f
        s.yRotO = 180.0f; s.setYRot(180.0f)
        s.xRotO = 0.0f; s.setXRot(0.0f)
        SurvivorRenderer.previewUpright = true
        InventoryScreen.renderEntityInInventory(g, ex, ey, 25, pose, camera, s)
        SurvivorRenderer.previewUpright = false
        s.yBodyRotO = bO; s.yBodyRot = b
        s.yHeadRotO = hO; s.yHeadRot = h
        s.yRotO = rO; s.setYRot(r)
        s.xRotO = xO; s.setXRot(xr)
    }

    private fun slotBg(g: GuiGraphics, x: Int, y: Int) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B.toInt())
        g.fill(x - 1, y - 1, x + 17, y, 0xFF373737.toInt())
        g.fill(x - 1, y - 1, x, y + 17, 0xFF373737.toInt())
        g.fill(x - 1, y + 16, x + 17, y + 17, 0xFFFFFFFF.toInt())
        g.fill(x + 16, y - 1, x + 17, y + 17, 0xFFFFFFFF.toInt())
    }

    override fun renderLabels(g: GuiGraphics, mouseX: Int, mouseY: Int) {
        super.renderLabels(g, mouseX, mouseY)
        g.drawString(this.font, "Stash", 8, 74, 0x404040, false)
    }

    override fun render(g: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(g, mouseX, mouseY, partialTick)

        // Ghost sword in the empty main-hand slot (vanilla has no sprite for it)
        val main = this.menu.slots[GEAR_MAINHAND]
        if (!main.hasItem()) {
            val sx = this.leftPos + main.x
            val sy = this.topPos + main.y
            g.renderFakeItem(ItemStack(Items.IRON_SWORD), sx, sy)
            g.fill(sx, sy, sx + 16, sy + 16, 0xA08B8B8B.toInt())
        }

        this.renderTooltip(g, mouseX, mouseY)

        // Name empty gear slots on hover so it's clear what goes where
        val hovered = this.hoveredSlot
        if (hovered != null && !hovered.hasItem() && this.menu.carried.isEmpty) {
            val idx = this.menu.slots.indexOf(hovered)
            if (idx in GEAR_NAMES.indices) {
                g.renderTooltip(this.font, Component.literal(GEAR_NAMES[idx]), mouseX, mouseY)
            }
        }
    }

    companion object {
        private const val GEAR_MAINHAND = 4
        private val GEAR_NAMES = arrayOf("Helmet", "Chestplate", "Leggings", "Boots", "Main hand", "Off hand")
    }
}
