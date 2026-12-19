package com.hanz.hza.client

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.entity.SurvivorEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.PlayerModel
import net.minecraft.client.model.geom.ModelLayers
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.HumanoidMobRenderer
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import kotlin.math.abs

class SurvivorRenderer(context: EntityRendererProvider.Context) :
    HumanoidMobRenderer<SurvivorEntity, HumanoidModel<SurvivorEntity>>(
        context,
        object : PlayerModel<SurvivorEntity>(context.bakeLayer(ModelLayers.PLAYER), false) {
            override fun setupAnim(
                entity: SurvivorEntity, limbSwing: Float, limbSwingAmount: Float,
                ageInTicks: Float, netHeadYaw: Float, headPitch: Float
            ) {
                super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
                if (entity.isDowned() && !previewUpright) {
                    freezePart(this.head)
                    freezePart(this.hat)
                    freezePart(this.body)
                    freezePart(this.jacket)
                    freezePart(this.rightArm)
                    freezePart(this.leftArm)
                    freezePart(this.rightSleeve)
                    freezePart(this.leftSleeve)
                    freezePart(this.rightLeg)
                    freezePart(this.leftLeg)
                    freezePart(this.rightPants)
                    freezePart(this.leftPants)
                }
            }
        },
        0.5f
    ) {

    init {
        this.addLayer(HumanoidArmorLayer(this,
            HumanoidModel<SurvivorEntity>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
            HumanoidModel<SurvivorEntity>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
            context.modelManager))
    }

    override fun getTextureLocation(entity: SurvivorEntity): ResourceLocation {
        val skinOverrides: List<String> = HZAModConfig.survivorSkins.get()
        if (skinOverrides.isNotEmpty()) {
            var skin: String? = entity.getSkin()
            if (skin == null || skin.isEmpty()) {
                skin = skinOverrides[abs(entity.uuid.hashCode()) % skinOverrides.size]
            }
            val texture = ResourceLocation(HZA.MODID, "textures/entity/survivor/" + skin + ".png")
            if (Minecraft.getInstance().resourceManager.getResource(texture).isPresent) {
                return texture
            }
        }

        val all = discover()
        if (all.isEmpty()) return PLACEHOLDER
        return all[abs(entity.uuid.hashCode()) % all.size]
    }

    override fun setupRotations(entity: SurvivorEntity, pose: PoseStack, ageInTicks: Float, rotationYaw: Float, partialTick: Float) {
        super.setupRotations(entity, pose, ageInTicks, rotationYaw, partialTick)
        if ((entity.isDowned() || entity.isSleeping()) && !previewUpright) {
            // A downed body is centered on the entity position so it sits inside its hitbox (sleeping keeps its bed pivot).
            pose.translate(0.0, 0.13, if (entity.isDowned()) -1.0 else 0.0)
            pose.mulPose(Axis.XP.rotationDegrees(90.0f))
        }
    }

    companion object {
        var previewUpright = false

        private val PLACEHOLDER =
            ResourceLocation("minecraft", "textures/entity/zombie/zombie.png")

        private var cachedManager: ResourceManager? = null
        private var discovered: List<ResourceLocation> = emptyList()

        private fun freezePart(part: ModelPart) {
            part.xRot = 0.0f
            part.yRot = 0.0f
            part.zRot = 0.0f
        }

        private fun discover(): List<ResourceLocation> {
            val manager = Minecraft.getInstance().resourceManager
            if (manager === cachedManager) return discovered

            val found: MutableList<ResourceLocation> = ArrayList(
                manager.listResources("textures/entity/survivor") { path -> path.path.endsWith(".png") }.keys)
            found.sort()
            cachedManager = manager
            discovered = found
            return discovered
        }
    }
}
