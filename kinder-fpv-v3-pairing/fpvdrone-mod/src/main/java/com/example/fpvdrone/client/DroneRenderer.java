package com.example.fpvdrone.client;

import com.example.fpvdrone.FpvDroneMod;
import com.example.fpvdrone.entity.DroneEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class DroneRenderer extends EntityRenderer<DroneEntity> {
    private final DroneModel model;
    private final ResourceLocation texture;
    private final float scale;

    public DroneRenderer(EntityRendererProvider.Context context, String variant, float scale) {
        super(context);
        this.texture = new ResourceLocation(FpvDroneMod.MODID, "textures/entity/" + variant + ".png");
        this.scale = scale;
        this.model = new DroneModel(context.bakeLayer(DroneModel.LAYER_LOCATION));
    }

    @Override
    public void render(DroneEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
        poseStack.translate(0.0D, -1.35D * this.scale, 0.0D);
        poseStack.scale(this.scale, this.scale, this.scale);

        this.model.setupAnim(entity, 0, 0, entity.tickCount + partialTicks, 0, 0);
        this.model.renderToBuffer(poseStack, buffer.getBuffer(this.model.renderType(this.texture)),
                packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(DroneEntity entity) {
        return this.texture;
    }
}
