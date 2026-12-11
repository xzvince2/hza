package com.hanz.hza.client;

import com.hanz.hza.entity.SurvivorInventoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.joml.Quaternionf;

public class SurvivorInventoryScreen extends AbstractContainerScreen<SurvivorInventoryMenu> {

    public SurvivorInventoryScreen(SurvivorInventoryMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 242;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 146;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        g.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6);
        g.fill(x, y, x + this.imageWidth, y + 1, 0xFFFFFFFF);
        g.fill(x, y, x + 1, y + this.imageHeight, 0xFFFFFFFF);
        g.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, 0xFF555555);
        g.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, 0xFF555555);

        for (Slot slot : this.menu.slots) {
            slotBg(g, x + slot.x, y + slot.y);
        }

        g.fill(x + 120, y + 20, x + 170, y + 84, 0xFF8B8B8B);
        g.fill(x + 121, y + 21, x + 169, y + 83, 0xFF000000);
        int ex = x + 145;
        int ey = y + 78;
        float yaw = (float) Math.atan((ex - mouseX) / 40.0F);
        float pitch = (float) Math.atan((ey - 50 - mouseY) / 40.0F);
        Quaternionf pose = new Quaternionf().rotationXYZ(pitch, yaw, (float) Math.PI);
        Quaternionf camera = new Quaternionf().rotationXYZ(-pitch, -yaw, (float) Math.PI);
        SurvivorRenderer.previewUpright = true;
        InventoryScreen.renderEntityInInventory(g, ex, ey, 25, pose, camera, this.menu.survivor);
        SurvivorRenderer.previewUpright = false;
    }

    private void slotBg(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
        g.fill(x - 1, y - 1, x + 17, y, 0xFF373737);
        g.fill(x - 1, y - 1, x, y + 17, 0xFF373737);
        g.fill(x - 1, y + 16, x + 17, y + 17, 0xFFFFFFFF);
        g.fill(x + 16, y - 1, x + 17, y + 17, 0xFFFFFFFF);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        g.drawString(this.font, "Stash", 8, 74, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
    }
}