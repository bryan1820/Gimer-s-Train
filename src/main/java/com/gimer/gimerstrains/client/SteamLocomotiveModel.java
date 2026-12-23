package com.gimer.gimerstrains.client;

import com.gimer.gimerstrains.GimerTrains;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

public class SteamLocomotiveModel extends EntityModel<SteamLocomotiveRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(GimerTrains.MOD_ID, "steam_locomotive"),
            "main"
    );

    private final ModelPart wheelFrontLeft;
    private final ModelPart wheelFrontRight;
    private final ModelPart wheelRearLeft;
    private final ModelPart wheelRearRight;

    public SteamLocomotiveModel(ModelPart root) {
        super(root);
        this.wheelFrontLeft = root.getChild("wheel_front_left");
        this.wheelFrontRight = root.getChild("wheel_front_right");
        this.wheelRearLeft = root.getChild("wheel_rear_left");
        this.wheelRearRight = root.getChild("wheel_rear_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("frame", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -3.0F, -14.0F, 12.0F, 2.0F, 28.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("boiler", CubeListBuilder.create().texOffs(0, 30).addBox(-4.0F, -10.0F, -12.0F, 8.0F, 7.0F, 16.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("cab", CubeListBuilder.create().texOffs(32, 30).addBox(-5.0F, -14.0F, 4.0F, 10.0F, 11.0F, 8.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("roof", CubeListBuilder.create().texOffs(0, 53).addBox(-6.0F, -16.0F, 3.0F, 12.0F, 2.0F, 10.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("chimney", CubeListBuilder.create().texOffs(48, 0).addBox(-1.5F, -16.0F, -11.0F, 3.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("dome", CubeListBuilder.create().texOffs(48, 10).addBox(-2.0F, -13.0F, -4.0F, 4.0F, 3.0F, 4.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("coupler_front", CubeListBuilder.create().texOffs(48, 18).addBox(-1.0F, -2.0F, -16.0F, 2.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("coupler_rear", CubeListBuilder.create().texOffs(48, 18).addBox(-1.0F, -2.0F, 14.0F, 2.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 20.0F, 0.0F));

        root.addOrReplaceChild("wheel_front_left", wheel(), PartPose.offset(-6.0F, 21.0F, -8.0F));
        root.addOrReplaceChild("wheel_front_right", wheel(), PartPose.offset(5.0F, 21.0F, -8.0F));
        root.addOrReplaceChild("wheel_rear_left", wheel(), PartPose.offset(-6.0F, 21.0F, 7.0F));
        root.addOrReplaceChild("wheel_rear_right", wheel(), PartPose.offset(5.0F, 21.0F, 7.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static CubeListBuilder wheel() {
        return CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, -3.0F, -3.0F, 2.0F, 6.0F, 6.0F);
    }

    @Override
    public void setupAnim(SteamLocomotiveRenderState state) {
        super.setupAnim(state);
        this.wheelFrontLeft.xRot = state.wheelAngle;
        this.wheelFrontRight.xRot = state.wheelAngle;
        this.wheelRearLeft.xRot = state.wheelAngle;
        this.wheelRearRight.xRot = state.wheelAngle;
    }
}
