package com.hanz.hza.client;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class NoiseMeterOverlay {

    private static final int SEGMENTS = 20;
    private static final int SEG_HEIGHT = 3;
    private static final int GAP = 1;
    private static final int BAR_WIDTH = 8;

    private static float displayed = 0.0F;
    private static float peak = 0.0F;

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hza_noise_meter", (gui, graphics, partialTick, screenWidth, screenHeight) -> {
            if (!HZAModConfig.enableNoiseMeter.get()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || mc.options.hideGui) return;

            float target = ClientNoiseState.currentNoise;
            displayed += (target - displayed) * 0.45F;
            if (Math.abs(target - displayed) < 0.2F) displayed = target;

            if (displayed > peak) peak = displayed;
            else peak = Math.max(displayed, peak - 0.35F);

            if (displayed <= 0.3F && peak <= 0.3F) return;

            int barHeight = SEGMENTS * (SEG_HEIGHT + GAP);
            String pos = HZAModConfig.noiseMeterPosition.get().toLowerCase();

            int x = 10;
            int y = screenHeight - barHeight - 24;
            if (pos.contains("right")) x = screenWidth - BAR_WIDTH - 10;
            if (pos.contains("top")) y = 12;
            if (pos.contains("center") && !pos.contains("bottom") && !pos.contains("top")) {
                x = (screenWidth - BAR_WIDTH) / 2;
            }

            graphics.fill(x - 2, y - 2, x + BAR_WIDTH + 2, y + barHeight + 2, 0xB0000000);

            float lit = displayed / 100.0F * SEGMENTS;
            for (int i = 0; i < SEGMENTS; i++) {
                int segTop = y + barHeight - (i + 1) * (SEG_HEIGHT + GAP);
                float fraction = (i + 1) / (float) SEGMENTS;

                int color;
                if (i < lit) {
                    if (fraction > 0.80F) color = 0xFFFF4444;
                    else if (fraction > 0.50F) color = 0xFFFFDD33;
                    else color = 0xFF44FF66;
                } else {
                    if (fraction > 0.80F) color = 0xFF3A1B1B;
                    else if (fraction > 0.50F) color = 0xFF3A351B;
                    else color = 0xFF1B3A22;
                }
                graphics.fill(x, segTop, x + BAR_WIDTH, segTop + SEG_HEIGHT, color);
            }

            int peakSeg = Math.min(SEGMENTS - 1, (int) (peak / 100.0F * SEGMENTS));
            int peakY = y + barHeight - (peakSeg + 1) * (SEG_HEIGHT + GAP);
            graphics.fill(x - 1, peakY, x + BAR_WIDTH + 1, peakY + 1, 0xFFFFFFFF);
        });
    }
}