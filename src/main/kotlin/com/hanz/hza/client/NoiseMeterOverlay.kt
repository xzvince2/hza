package com.hanz.hza.client

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent
import net.minecraftforge.client.gui.overlay.IGuiOverlay
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Live "microphone" noise meter. The level reacts instantly when noise rises (jumping, sprinting, shooting...)
 * and falls back smoothly. Look is configurable: style, color theme, size, position, sensitivity.
 *
 * Styles: bars, horizontal, waveform, equalizer, gauge, minimal.
 * Themes: classic, heat, ice, blood, neon, mono.
 */
@Mod.EventBusSubscriber(modid = HZA.MODID, value = [Dist.CLIENT], bus = Mod.EventBusSubscriber.Bus.MOD)
object NoiseMeterOverlay {

    private const val HISTORY = 32
    private const val EQ_COLUMNS = 9

    private var displayed = 0.0f
    private var peak = 0.0f
    private var peakHold = 0.0f
    private var visibility = 0.0f
    private var lastNanos = 0L
    private var historyTimer = 0.0f

    private val history = FloatArray(HISTORY)
    private val eq = FloatArray(EQ_COLUMNS)

    @SubscribeEvent
    fun registerOverlays(event: RegisterGuiOverlaysEvent) {
        event.registerAboveAll("hza_noise_meter", IGuiOverlay { gui, g, partialTick, screenWidth, screenHeight ->
            if (!HZAModConfig.enableNoiseMeter.get()) return@IGuiOverlay
            val mc = Minecraft.getInstance()
            if (mc.level == null || mc.player == null || mc.options.hideGui) return@IGuiOverlay

            val now = System.nanoTime()
            val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1.0E9f).coerceIn(0.0f, 0.1f)
            lastNanos = now

            update(dt)

            val always = HZAModConfig.noiseMeterAlwaysVisible.get()
            val active = always || displayed > 0.3f || peak > 0.3f
            visibility += ((if (active) 1.0f else 0.0f) - visibility) * (1.0f - exp(-10.0f * dt))
            if (visibility < 0.02f) return@IGuiOverlay

            val style = HZAModConfig.noiseMeterStyle.get().lowercase(Locale.ROOT)
            val scale = HZAModConfig.noiseMeterScale.get().toFloat()
            val (bw, bh) = sizeOf(style)
            val pos = HZAModConfig.noiseMeterPosition.get().lowercase(Locale.ROOT)

            val sw = bw * scale
            val sh = bh * scale
            var x = 10.0f
            var y = screenHeight - sh - 24.0f
            if (pos.contains("right")) x = screenWidth - sw - 10.0f
            if (pos.contains("top")) y = 12.0f
            if (pos.contains("center") && !pos.contains("bottom") && !pos.contains("top")) {
                x = (screenWidth - sw) / 2.0f
            }
            if (pos.contains("center") && (pos.contains("top") || pos.contains("bottom"))) {
                x = (screenWidth - sw) / 2.0f
            }

            g.pose().pushPose()
            g.pose().translate(x, y, 0.0f)
            g.pose().scale(scale, scale, 1.0f)
            val theme = HZAModConfig.noiseMeterTheme.get().lowercase(Locale.ROOT)
            when (style) {
                "horizontal" -> drawHorizontal(g, theme)
                "waveform" -> drawWaveform(g, theme)
                "equalizer" -> drawEqualizer(g, theme)
                "gauge" -> drawGauge(g, theme)
                "minimal" -> drawMinimal(g, theme)
                else -> drawBars(g, theme)
            }
            if (HZAModConfig.noiseMeterShowValue.get()) {
                val text = "${Math.round(displayed)}"
                val tw = mc.font.width(text)
                g.drawString(mc.font, text, ((bw - tw) / 2), bh + 2, withAlpha(0xFFFFFFFF.toInt(), 0.9f), true)
            }
            g.pose().popPose()
        })
    }

    // ---------------------------------------------------------------- state

    private fun update(dt: Float) {
        val sens = HZAModConfig.noiseMeterSensitivity.get().toFloat()
        val target = ClientNoiseState.currentNoise.coerceIn(0.0f, 100.0f)

        // Fast attack so a jump or shot registers immediately, smoother release.
        val rate = (if (target > displayed) 28.0f else 3.5f) * sens
        displayed += (target - displayed) * (1.0f - exp(-rate * dt))
        if (kotlin.math.abs(target - displayed) < 0.15f) displayed = target

        if (displayed >= peak) {
            peak = displayed
            peakHold = 0.7f
        } else if (peakHold > 0.0f) {
            peakHold -= dt
        } else {
            peak = max(displayed, peak - 45.0f * dt)
        }

        // Waveform history: a new sample every 50 ms with a little life in it, like a mic trace.
        historyTimer += dt
        while (historyTimer >= 0.05f) {
            historyTimer -= 0.05f
            for (i in 0 until HISTORY - 1) history[i] = history[i + 1]
            val jitter = if (displayed > 0.5f) 0.72f + 0.28f * Math.random().toFloat() else 0.0f
            history[HISTORY - 1] = displayed * jitter
        }

        // Equalizer columns: each reacts a bit differently, which gives the bouncing look.
        val t = (System.nanoTime() / 1.0E9).toFloat()
        for (i in 0 until EQ_COLUMNS) {
            val wobble = 0.5f + 0.5f * sin(t * (7.0f + i * 1.7f) + i * 2.1f) * sin(t * (3.0f + i * 0.9f) + i)
            val centerBoost = 1.0f - 0.35f * kotlin.math.abs(i - (EQ_COLUMNS - 1) / 2.0f) / ((EQ_COLUMNS - 1) / 2.0f)
            val colTarget = if (displayed > 0.5f) min(100.0f, displayed * (0.45f + 0.55f * wobble) * (0.7f + 0.3f * centerBoost) * 1.15f) else 0.0f
            val colRate = (if (colTarget > eq[i]) 30.0f else 7.0f) * sens
            eq[i] += (colTarget - eq[i]) * (1.0f - exp(-colRate * dt))
        }
    }

    private fun sizeOf(style: String): Pair<Int, Int> = when (style) {
        "horizontal" -> Pair(80, 8)
        "waveform" -> Pair(64, 24)
        "equalizer" -> Pair(EQ_COLUMNS * 5 - 1, 32)
        "gauge" -> Pair(64, 36)
        "minimal" -> Pair(64, 3)
        else -> Pair(8, 80)
    }

    // ---------------------------------------------------------------- colors

    private fun withAlpha(argb: Int, extra: Float): Int {
        val a = (((argb ushr 24) and 0xFF) * extra * visibility).toInt().coerceIn(0, 255)
        return (a shl 24) or (argb and 0xFFFFFF)
    }

    private fun stops(theme: String): Array<IntArray> = when (theme) {
        "heat" -> arrayOf(intArrayOf(0, 0xFFD23C), intArrayOf(60, 0xFF7A1A), intArrayOf(100, 0xFF2A1A))
        "ice" -> arrayOf(intArrayOf(0, 0x66E0FF), intArrayOf(60, 0x4DA6FF), intArrayOf(100, 0xFFFFFF))
        "blood" -> arrayOf(intArrayOf(0, 0x8A1A1A), intArrayOf(60, 0xD42A2A), intArrayOf(100, 0xFF8080))
        "neon" -> arrayOf(intArrayOf(0, 0x00FFC8), intArrayOf(50, 0xB44DFF), intArrayOf(100, 0xFF2D8A))
        "mono" -> arrayOf(intArrayOf(0, 0xAAAAAA), intArrayOf(100, 0xFFFFFF))
        else -> arrayOf(intArrayOf(0, 0x44FF66), intArrayOf(50, 0xFFDD33), intArrayOf(80, 0xFF4444), intArrayOf(100, 0xFF4444))
    }

    /** Color for a level 0..100 on the theme's gradient. */
    private fun colorAt(theme: String, level: Float, alpha: Float = 1.0f): Int {
        val s = stops(theme)
        val v = level.coerceIn(0.0f, 100.0f)
        var lo = s[0]
        var hi = s[s.size - 1]
        for (i in 0 until s.size - 1) {
            if (v >= s[i][0] && v <= s[i + 1][0]) {
                lo = s[i]
                hi = s[i + 1]
                break
            }
        }
        val span = max(1, hi[0] - lo[0])
        val f = ((v - lo[0]) / span).coerceIn(0.0f, 1.0f)
        val r = (((lo[1] shr 16) and 0xFF) * (1 - f) + ((hi[1] shr 16) and 0xFF) * f).toInt()
        val gr = (((lo[1] shr 8) and 0xFF) * (1 - f) + ((hi[1] shr 8) and 0xFF) * f).toInt()
        val b = ((lo[1] and 0xFF) * (1 - f) + (hi[1] and 0xFF) * f).toInt()
        return withAlpha((0xFF shl 24) or (r shl 16) or (gr shl 8) or b, alpha)
    }

    /** Darkened version of a level color, used for unlit segments. */
    private fun dimAt(theme: String, level: Float): Int {
        val c = colorAt(theme, level)
        val a = (c ushr 24) and 0xFF
        val r = ((c shr 16) and 0xFF) / 5
        val g = ((c shr 8) and 0xFF) / 5
        val b = (c and 0xFF) / 5
        return ((a * 0.85f).toInt() shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun panel(g: GuiGraphics, w: Int, h: Int) {
        g.fill(-3, -3, w + 3, h + 3, withAlpha(0xB0000000.toInt(), 1.0f))
        g.fill(-3, -3, w + 3, -2, withAlpha(0x40FFFFFF, 1.0f))
        g.fill(-3, h + 2, w + 3, h + 3, withAlpha(0x60000000, 1.0f))
    }

    // ---------------------------------------------------------------- styles

    /** Vertical segmented bar with a peak tick. */
    private fun drawBars(g: GuiGraphics, theme: String) {
        val segs = 20
        val segH = 3
        val gap = 1
        val w = 8
        val h = segs * (segH + gap) - gap
        panel(g, w, h)
        val lit = displayed / 100.0f * segs
        for (i in 0 until segs) {
            val top = h - (i + 1) * (segH + gap) + gap
            val level = (i + 1) * 100.0f / segs
            val on = i < lit
            g.fill(0, top, w, top + segH, if (on) colorAt(theme, level) else dimAt(theme, level))
        }
        val ps = min(segs - 1, (peak / 100.0f * segs).toInt())
        if (peak > 1.0f) {
            val py = h - (ps + 1) * (segH + gap) + gap
            g.fill(-1, py, w + 1, py + 1, withAlpha(0xFFFFFFFF.toInt(), 1.0f))
        }
    }

    /** Same idea laid on its side. */
    private fun drawHorizontal(g: GuiGraphics, theme: String) {
        val segs = 20
        val segW = 3
        val gap = 1
        val h = 8
        val w = segs * (segW + gap) - gap
        panel(g, w, h)
        val lit = displayed / 100.0f * segs
        for (i in 0 until segs) {
            val left = i * (segW + gap)
            val level = (i + 1) * 100.0f / segs
            g.fill(left, 0, left + segW, h, if (i < lit) colorAt(theme, level) else dimAt(theme, level))
        }
        if (peak > 1.0f) {
            val ps = min(segs - 1, (peak / 100.0f * segs).toInt())
            val px = ps * (segW + gap)
            g.fill(px, -1, px + segW, 0, withAlpha(0xFFFFFFFF.toInt(), 1.0f))
            g.fill(px, h, px + segW, h + 1, withAlpha(0xFFFFFFFF.toInt(), 1.0f))
        }
    }

    /** Scrolling mic trace: the last couple of seconds of loudness, mirrored around a center line. */
    private fun drawWaveform(g: GuiGraphics, theme: String) {
        val w = 64
        val h = 24
        panel(g, w, h)
        val mid = h / 2
        g.fill(0, mid, w, mid + 1, withAlpha(0x40FFFFFF, 1.0f))
        for (i in 0 until HISTORY) {
            val v = history[i]
            val amp = max(0, Math.round(v / 100.0f * (h / 2 - 1)))
            val x = i * 2
            val c = colorAt(theme, v, 0.35f + 0.65f * (i / (HISTORY - 1.0f)))
            g.fill(x, mid - amp, x + 1, mid + amp + 1, c)
        }
    }

    /** Bouncing equalizer columns, like a level display on audio gear. */
    private fun drawEqualizer(g: GuiGraphics, theme: String) {
        val colW = 4
        val gap = 1
        val blocks = 8
        val blockH = 3
        val bgap = 1
        val w = EQ_COLUMNS * (colW + gap) - gap
        val h = blocks * (blockH + bgap) - bgap
        panel(g, w, h)
        for (c in 0 until EQ_COLUMNS) {
            val lit = eq[c] / 100.0f * blocks
            for (b in 0 until blocks) {
                val top = h - (b + 1) * (blockH + bgap) + bgap
                val level = (b + 1) * 100.0f / blocks
                val left = c * (colW + gap)
                g.fill(left, top, left + colW, top + blockH, if (b < lit) colorAt(theme, level) else dimAt(theme, level))
            }
        }
    }

    /** Half-circle dial with a needle. */
    private fun drawGauge(g: GuiGraphics, theme: String) {
        val w = 64
        val h = 36
        panel(g, w, h)
        val cx = w / 2.0f
        val cy = h - 4.0f
        val radius = 27.0f
        val n = 24
        val lit = displayed / 100.0f * n
        for (i in 0 until n) {
            val a = PI.toFloat() - i / (n - 1.0f) * PI.toFloat()
            val px = (cx + cos(a) * radius).toInt()
            val py = (cy - sin(a) * radius).toInt()
            val level = (i + 1) * 100.0f / n
            g.fill(px - 1, py - 1, px + 2, py + 2, if (i < lit) colorAt(theme, level) else dimAt(theme, level))
        }
        // needle
        val na = PI.toFloat() - displayed / 100.0f * PI.toFloat()
        val needle = colorAt(theme, displayed)
        for (s in 0..20) {
            val r = s.toFloat()
            g.fill((cx + cos(na) * r).toInt(), (cy - sin(na) * r).toInt(),
                (cx + cos(na) * r).toInt() + 1, (cy - sin(na) * r).toInt() + 1, needle)
        }
        g.fill(cx.toInt() - 1, cy.toInt() - 1, cx.toInt() + 2, cy.toInt() + 2, withAlpha(0xFFFFFFFF.toInt(), 1.0f))
        // peak dot
        if (peak > 1.0f) {
            val pa = PI.toFloat() - peak / 100.0f * PI.toFloat()
            val px = (cx + cos(pa) * (radius + 4)).toInt()
            val py = (cy - sin(pa) * (radius + 4)).toInt()
            g.fill(px, py, px + 2, py + 2, withAlpha(0xFFFFFFFF.toInt(), 1.0f))
        }
    }

    /** Thin unobtrusive line. */
    private fun drawMinimal(g: GuiGraphics, theme: String) {
        val w = 64
        val h = 3
        g.fill(0, 0, w, h, withAlpha(0x70000000, 1.0f))
        val fill = (displayed / 100.0f * w).toInt()
        if (fill > 0) {
            for (x in 0 until fill) {
                g.fill(x, 0, x + 1, h, colorAt(theme, x * 100.0f / w))
            }
        }
        if (peak > 1.0f) {
            val px = min(w - 1, (peak / 100.0f * w).toInt())
            g.fill(px, -1, px + 1, h + 1, withAlpha(0xFFFFFFFF.toInt(), 1.0f))
        }
    }
}
