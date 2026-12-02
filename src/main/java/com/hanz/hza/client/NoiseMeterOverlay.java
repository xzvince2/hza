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

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hza_noise_meter", (gui, graphics, partialTick, screenWidth, screenHeight) -> {
            if (!HZAModConfig.enableNoiseMeter.get()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || mc.options.hideGui) return;
            
            float noise = ClientNoiseState.currentNoise;
            if (noise <= 0.5F) return; // Hide when completely silent

            int barWidth = 6;
            int barHeight = 60;
            String pos = HZAModConfig.noiseMeterPosition.get().toLowerCase();
            
            int x = 10;
            int y = screenHeight - barHeight - 10; // default bottom left

            if (pos.contains("right")) x = screenWidth - barWidth - 10;
            if (pos.contains("top")) y = 10;
            if (pos.contains("center") && !pos.contains("bottom") && !pos.contains("top")) {
                x = (screenWidth - barWidth) / 2;
            }

            // Background with slight border
            graphics.fill(x - 1, y - 1, x + barWidth + 1, y + barHeight + 1, 0xAA000000);
            graphics.fill(x, y, x + barWidth, y + barHeight, 0xFF222222);

            // Fill bar based on noise
            int fillHeight = (int) ((noise / 100.0F) * barHeight);
            if (fillHeight > 0) {
                int fillColor = 0xFF55FF55; // Green
                if (noise > 75) fillColor = 0xFFFF5555; // Red
                else if (noise > 40) fillColor = 0xFFFFFF55; // Yellow
                
                // Draw from bottom up
                graphics.fill(x, y + barHeight - fillHeight, x + barWidth, y + barHeight, fillColor);
            }
        });
    }
}