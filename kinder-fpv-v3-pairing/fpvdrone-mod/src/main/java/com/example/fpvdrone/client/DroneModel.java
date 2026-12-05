package com.example.fpvdrone.client;

import com.example.fpvdrone.entity.DroneEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class DroneModel extends EntityModel<DroneEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation("fpvdrone", "fpv_drone"), "main");

    private final ModelPart root;
    private final ModelPart prop1;
    private final ModelPart prop2;

    public DroneModel(ModelPart root) {
        this.root = root;
        this.prop1 = root.getChild("prop1");
        this.prop2 = root.getChild("prop2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        // корпус
        part.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -3.0F, -6.0F, 8, 5, 12,
                                CubeDeformation.NONE),
                PartPose.offset(0.0F, 20.0F, 0.0F));

        // винты — крутятся в анимации
        part.addOrReplaceChild("prop1",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-5.0F, -1.0F, -0.5F, 10, 1, 1),
                PartPose.offset(-3.0F, 17.5F, -4.0F));

        part.addOrReplaceChild("prop2",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-5.0F, -1.0F, -0.5F, 10, 1, 1),
                PartPose.offset(3.0F, 17.5F, -4.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(DroneEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.prop1.yRot = ageInTicks * 0.9F;
        this.prop2.yRot = -ageInTicks * 0.9F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay,
                               float r, float g, float b, float a) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
