package com.amphibicar.client.renderer;

import com.amphibicar.AmphibiCarMod;
import com.amphibicar.client.model.AmphibiousCarModel;
import com.amphibicar.entity.AmphibiousCarEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class AmphibiousCarRenderer extends EntityRenderer<AmphibiousCarEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AmphibiCarMod.MODID, "textures/entity/amphibious_car.png");

    private final AmphibiousCarModel model;

    public AmphibiousCarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.15F;
        this.model = new AmphibiousCarModel(context.bakeLayer(AmphibiousCarModel.LAYER_LOCATION));
    }

    @Override
    public void render(AmphibiousCarEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();

        // Position model ground plane (y = 24) cleanly at entity feet
        poseStack.translate(0.0F, 1.501F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));

        // Subtle buoyant bobbing & speedboat planing nose-lift in water mode
        float transform = entity.getTransformProgress(partialTick);
        float speed = entity.isControlledByLocalInstance()
                ? entity.getCurrentForwardSpeed()
                : entity.getSyncedForwardSpeed();

        if (transform > 0.01F) {
            float wave = Mth.sin((entity.tickCount + partialTick) * 0.14F) * 0.045F * transform;
            poseStack.translate(0.0F, wave, 0.0F);
            float planingPitch = Mth.clamp(speed, -0.4F, 1.35F) * 5.0F * transform;
            poseStack.mulPose(Axis.XP.rotationDegrees(planingPitch));
        }

        // Body lean when cornering
        float bodyRoll = entity.getVisualSteer(partialTick) * Mth.clamp(Math.abs(speed), 0.0F, 1.0F) * 3.5F;
        poseStack.mulPose(Axis.ZP.rotationDegrees(bodyRoll));

        // Vanilla vehicle hurt wobble
        float hurtTime = (float) entity.getHurtTime() - partialTick;
        float damage = Math.max(0.0F, entity.getDamage() - partialTick);
        if (hurtTime > 0.0F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(
                    Mth.sin(hurtTime) * hurtTime * damage / 10.0F * (float) entity.getHurtDir()
            ));
        }

        poseStack.scale(-1.0F, -1.0F, 1.0F);

        this.model.setupCarAnim(entity, partialTick);
        VertexConsumer consumer = bufferSource.getBuffer(this.model.renderType(this.getTextureLocation(entity)));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(AmphibiousCarEntity entity) {
        return TEXTURE;
    }
}
