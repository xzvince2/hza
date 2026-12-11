package com.hanz.hza.client;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HZA.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class BloodMoonOverlay {

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hza_bloodmoon_vignette", (forgeGui, gui, partialTick, width, height) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) return;
            float strength = BloodMoonVisuals.intensity * HZAModConfig.bloodMoonVisualIntensity.get().floatValue();
            if (strength <= 0.001f) return;

            float pulse = 0.85f + 0.15f * (float) Math.sin((mc.level.getGameTime() + partialTick) / 14.0);

            int gradeAlpha = (int) (24 * strength * pulse);
            gui.fill(0, 0, width, height, (gradeAlpha << 24) | 0x360202);

            int edgeAlpha = (int) (110 * strength * pulse);
            int edgeColor = (edgeAlpha << 24) | 0x2A0000;
            int band = (int) (height * 0.22);
            gui.fillGradient(0, 0, width, band, edgeColor, 0x002A0000);
            gui.fillGradient(0, height - band, width, height, 0x002A0000, edgeColor);
        });
    }
}