package com.hanz.hza.client;

import com.hanz.hza.HZA;
import com.hanz.hza.config.HZAModConfig;
import com.hanz.hza.entity.SurvivorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SurvivorRenderer extends HumanoidMobRenderer<SurvivorEntity, HumanoidModel<SurvivorEntity>> {

    private static final ResourceLocation PLACEHOLDER =
            new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");

    private static ResourceManager cachedManager;
    private static List<ResourceLocation> discovered = Collections.emptyList();
    public static boolean previewUpright;

    public SurvivorRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<SurvivorEntity>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidModel<SurvivorEntity>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<SurvivorEntity>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()));
    }

    @Override
    public ResourceLocation getTextureLocation(SurvivorEntity entity) {
        List<? extends String> override = HZAModConfig.survivorSkins.get();
        if (!override.isEmpty()) {
            String skin = entity.getSkin();
            if (skin == null || skin.isEmpty()) {
                skin = override.get(Math.abs(entity.getUUID().hashCode()) % override.size());
            }
            ResourceLocation texture = new ResourceLocation(HZA.MODID, "textures/entity/survivor/" + skin + ".png");
            if (Minecraft.getInstance().getResourceManager().getResource(texture).isPresent()) {
                return texture;
            }
        }

        List<ResourceLocation> all = discover();
        if (all.isEmpty()) return PLACEHOLDER;
        return all.get(Math.abs(entity.getUUID().hashCode()) % all.size());
    }

    private static List<ResourceLocation> discover() {
        ResourceManager manager = Minecraft.getInstance().getResourceManager();
        if (manager == cachedManager) return discovered;

        List<ResourceLocation> found = new ArrayList<>(
                manager.listResources("textures/entity/survivor", path -> path.getPath().endsWith(".png")).keySet());
        Collections.sort(found);
        cachedManager = manager;
        discovered = found;
        return discovered;
    }

    @Override
    protected void setupRotations(SurvivorEntity entity, PoseStack pose, float ageInTicks, float rotationYaw, float partialTick) {
        super.setupRotations(entity, pose, ageInTicks, rotationYaw, partialTick);
        if ((entity.isDowned() || entity.isSleeping()) && !previewUpright) {
            pose.translate(0.0D, 0.13D, 0.0D);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        }
    }
}