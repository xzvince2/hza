package com.hanz.hza.client

import com.hanz.hza.network.HzaDialogueNetwork
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.LivingEntity
import kotlin.math.max
import kotlin.math.min

class SurvivorDialogueScreen(
    private val entityId: Int,
    opening: String,
    private val options: List<Array<String>>
) : Screen(Component.literal("Survivor")) {

    private var answered = false
    private var currentText: String = opening

    // Panel geometry, recomputed in rebuild()
    private var panelX = 0
    private var panelY = 0
    private var panelW = 0
    private var panelH = 0
    private var textX = 0
    private var textW = 0

    override fun init() {
        rebuild()
    }

    private fun speaker(): LivingEntity? {
        val level = this.minecraft?.level ?: return null
        return level.getEntity(this.entityId) as? LivingEntity
    }

    private fun speakerName(): String {
        val e = speaker()
        val name = e?.name?.string
        return if (name.isNullOrBlank()) "Survivor" else name
    }

    private fun rebuild() {
        this.clearWidgets()

        panelW = min(this.width - 24, 500)
        panelX = (this.width - panelW) / 2
        val portraitW = PORTRAIT_W
        textX = panelX + PAD + portraitW + PAD
        textW = panelX + panelW - PAD - textX

        val lines = this.font.split(Component.literal(currentText), textW)
        val textH = max(1, lines.size) * LINE_H
        val optionsH = if (!answered) options.size * (OPTION_H + 2) else 0

        // header + text + gap + options + gap + action row
        val contentH = HEADER_H + textH + 6 + optionsH + (if (optionsH > 0) 4 else 0) + ACTION_H
        panelH = max(contentH + PAD * 2, PORTRAIT_H + PAD * 2)
        panelY = this.height - panelH - 10

        var oy = panelY + PAD + HEADER_H + textH + 6
        if (!answered) {
            for (i in options.indices) {
                val index = i
                this.addRenderableWidget(Button.builder(Component.literal("${i + 1}. ${options[i][0]}")) { choose(index) }.bounds(textX, oy, textW, OPTION_H).build())
                oy += OPTION_H + 2
            }
            oy += 4
        }

        // Action row along the bottom of the panel
        val labels = arrayOf("Follow me", "Stay here", "Set home", "Gift", "Talk again", "Close")
        val gap = 3
        val bw = (textW - gap * (labels.size - 1)) / labels.size
        val by = panelY + panelH - PAD - ACTION_H
        for (i in labels.indices) {
            val action = i
            this.addRenderableWidget(Button.builder(Component.literal(labels[i])) {
                if (action == 5) this.onClose() else send(action)
            }.bounds(textX + i * (bw + gap), by, bw, ACTION_H).build())
        }
    }

    private fun choose(index: Int) {
        if (this.answered || index < 0 || index >= this.options.size) return
        this.answered = true
        this.currentText = this.options[index][1]
        rebuild()
    }

    /** Called when the server answers an action (follow, stay, gift...). */
    fun showReply(text: String) {
        this.answered = true
        this.currentText = text
        rebuild()
    }

    private fun send(action: Int) {
        HzaDialogueNetwork.CHANNEL.sendToServer(HzaDialogueNetwork.ActionPacket(this.entityId, action))
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (!this.answered && keyCode >= 49 && keyCode <= 57) {
            val index = keyCode - 49
            if (index < this.options.size) {
                choose(index)
                return true
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers)
    }

    override fun render(g: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        // Vanilla-style panel (same bevel as the inventory screens)
        g.fill(panelX - 1, panelY - 1, panelX + panelW + 1, panelY + panelH + 1, 0xFF000000.toInt())
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xFFC6C6C6.toInt())
        g.fill(panelX, panelY, panelX + panelW, panelY + 2, 0xFFFFFFFF.toInt())
        g.fill(panelX, panelY, panelX + 2, panelY + panelH, 0xFFFFFFFF.toInt())
        g.fill(panelX, panelY + panelH - 2, panelX + panelW, panelY + panelH, 0xFF555555.toInt())
        g.fill(panelX + panelW - 2, panelY, panelX + panelW, panelY + panelH, 0xFF555555.toInt())

        // Portrait: inset box like the inventory's entity preview
        val px = panelX + PAD
        val py = panelY + PAD
        g.fill(px - 1, py - 1, px + PORTRAIT_W + 1, py + PORTRAIT_H + 1, 0xFF8B8B8B.toInt())
        g.fill(px, py, px + PORTRAIT_W, py + PORTRAIT_H, 0xFF000000.toInt())
        val e = speaker()
        if (e != null) {
            SurvivorRenderer.previewUpright = true
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                g, px + PORTRAIT_W / 2, py + PORTRAIT_H - 6, 30,
                (px + PORTRAIT_W / 2 - mouseX).toFloat(), (py + 20 - mouseY).toFloat(), e
            )
            SurvivorRenderer.previewUpright = false
        }

        // Name + text in vanilla dark-gray, no shadow
        g.drawString(this.font, speakerName(), textX, panelY + PAD, 0x404040, false)
        g.fill(textX, panelY + PAD + 10, textX + textW, panelY + PAD + 11, 0xFF8B8B8B.toInt())
        var ty = panelY + PAD + HEADER_H
        for (line in this.font.split(Component.literal(currentText), textW)) {
            g.drawString(this.font, line, textX, ty, 0x202020, false)
            ty += LINE_H
        }

        // Widgets on top
        super.render(g, mouseX, mouseY, partialTick)

        if (!this.answered && options.isNotEmpty()) {
            val hint = "Press 1-${min(options.size, 9)} or click"
            g.drawString(this.font, hint, panelX + panelW - PAD - this.font.width(hint), panelY - 11, 0xFFFFFFFF.toInt(), true)
        }
    }

    // Keep the world visible behind the panel
    override fun renderBackground(g: GuiGraphics) {
    }

    override fun isPauseScreen(): Boolean {
        return false
    }

    companion object {
        private const val PAD = 8
        private const val PORTRAIT_W = 56
        private const val PORTRAIT_H = 74
        private const val HEADER_H = 14
        private const val LINE_H = 10
        private const val OPTION_H = 20
        private const val ACTION_H = 20
    }
}
