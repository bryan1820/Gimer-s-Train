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
import net.minecraft.util.Mth;

public class SteamLocomotiveModel extends EntityModel<SteamLocomotiveRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(GimerTrains.MOD_ID, "steam_locomotive"),
            "main"
    );

    private final ModelPart wheel_front_left;
    private final ModelPart wheel_front_right;
    private final ModelPart wheel_mid_left;
    private final ModelPart wheel_mid_right;
    private final ModelPart wheel_rear_left;
    private final ModelPart wheel_rear_right;
    private final ModelPart rod_left;
    private final ModelPart rod_right;

    public SteamLocomotiveModel(ModelPart root) {
        super(root);
        this.wheel_front_left = root.getChild("wheel_front_left");
        this.wheel_front_right = root.getChild("wheel_front_right");
        this.wheel_mid_left = root.getChild("wheel_mid_left");
        this.wheel_mid_right = root.getChild("wheel_mid_right");
        this.wheel_rear_left = root.getChild("wheel_rear_left");
        this.wheel_rear_right = root.getChild("wheel_rear_right");
        this.rod_left = root.getChild("rod_left");
        this.rod_right = root.getChild("rod_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("frame", CubeListBuilder.create().texOffs(0, 0).addBox(-7F, -2F, -15F, 14F, 2F, 30F), PartPose.offset(0F, 21F, 0F));
        root.addOrReplaceChild("buffer_front", CubeListBuilder.create().texOffs(89, 0).addBox(-7F, -2F, -17F, 14F, 2F, 2F), PartPose.offset(0F, 21F, 0F));
        root.addOrReplaceChild("buffer_rear", CubeListBuilder.create().texOffs(122, 0).addBox(-7F, -2F, 15F, 14F, 2F, 2F), PartPose.offset(0F, 21F, 0F));
        root.addOrReplaceChild("boiler", CubeListBuilder.create().texOffs(155, 0).addBox(-4.5F, -7F, -8F, 9F, 7F, 16F), PartPose.offset(0F, 18F, -2F));
        root.addOrReplaceChild("smokebox", CubeListBuilder.create().texOffs(206, 0).addBox(-5F, -7.5F, -2F, 10F, 8F, 4F), PartPose.offset(0F, 18F, -11F));
        root.addOrReplaceChild("chimney", CubeListBuilder.create().texOffs(235, 0).addBox(-1.5F, -6F, -1.5F, 3F, 6F, 3F), PartPose.offset(0F, 10F, -11F));
        root.addOrReplaceChild("chimney_cap", CubeListBuilder.create().texOffs(0, 33).addBox(-2F, -1F, -2F, 4F, 1F, 4F), PartPose.offset(0F, 4F, -11F));
        root.addOrReplaceChild("dome", CubeListBuilder.create().texOffs(17, 33).addBox(-2F, -3F, -2F, 4F, 3F, 4F), PartPose.offset(0F, 11F, -2F));
        root.addOrReplaceChild("sandbox", CubeListBuilder.create().texOffs(34, 33).addBox(-1.5F, -2F, -1.5F, 3F, 2F, 3F), PartPose.offset(0F, 11F, 3F));
        root.addOrReplaceChild("tank_left", CubeListBuilder.create().texOffs(47, 33).addBox(-1.5F, -5F, -6F, 3F, 5F, 13F), PartPose.offset(-6F, 16F, -1F));
        root.addOrReplaceChild("tank_right", CubeListBuilder.create().texOffs(80, 33).addBox(-1.5F, -5F, -6F, 3F, 5F, 13F), PartPose.offset(6F, 16F, -1F));
        root.addOrReplaceChild("cab_back", CubeListBuilder.create().texOffs(0, 96).addBox(-6F, -31F, -1F, 12F, 31F, 2F), PartPose.offset(0F, 19F, 15.5F));
        root.addOrReplaceChild("cab_left", CubeListBuilder.create().texOffs(32, 96).addBox(-0.5F, -11F, -5.5F, 1F, 11F, 11F), PartPose.offset(-5.5F, 19F, 10F));
        root.addOrReplaceChild("cab_right", CubeListBuilder.create().texOffs(58, 96).addBox(-0.5F, -11F, -5.5F, 1F, 11F, 11F), PartPose.offset(5.5F, 19F, 10F));
        root.addOrReplaceChild("cab_left_front", CubeListBuilder.create().texOffs(84, 96).addBox(-0.5F, -20F, -0.5F, 1F, 20F, 1F), PartPose.offset(-5.5F, 8F, 5F));
        root.addOrReplaceChild("cab_left_rear", CubeListBuilder.create().texOffs(84, 96).addBox(-0.5F, -20F, -0.5F, 1F, 20F, 1F), PartPose.offset(-5.5F, 8F, 15F));
        root.addOrReplaceChild("cab_right_front", CubeListBuilder.create().texOffs(84, 96).addBox(-0.5F, -20F, -0.5F, 1F, 20F, 1F), PartPose.offset(5.5F, 8F, 5F));
        root.addOrReplaceChild("cab_right_rear", CubeListBuilder.create().texOffs(84, 96).addBox(-0.5F, -20F, -0.5F, 1F, 20F, 1F), PartPose.offset(5.5F, 8F, 15F));
        root.addOrReplaceChild("cab_front", CubeListBuilder.create().texOffs(92, 96).addBox(-6F, -8F, -0.5F, 12F, 8F, 1F), PartPose.offset(0F, 19F, 4.5F));
        root.addOrReplaceChild("roof", CubeListBuilder.create().texOffs(0, 132).addBox(-7F, -1F, -6.5F, 14F, 2F, 13F), PartPose.offset(0F, -13F, 10.5F));
        root.addOrReplaceChild("lamp", CubeListBuilder.create().texOffs(51, 53).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F), PartPose.offset(0F, 12F, -13.5F));
        root.addOrReplaceChild("coupler_front", CubeListBuilder.create().texOffs(60, 53).addBox(-1F, -1.5F, -2F, 2F, 2F, 2F), PartPose.offset(0F, 21F, -17F));
        root.addOrReplaceChild("coupler_rear", CubeListBuilder.create().texOffs(69, 53).addBox(-1F, -1.5F, 0F, 2F, 2F, 2F), PartPose.offset(0F, 21F, 17F));
        addWheel(root, "wheel_front_left", -7F, -9F, 78, 53);
        addWheel(root, "wheel_front_right", 7F, -9F, 95, 53);
        addWheel(root, "wheel_mid_left", -7F, -1F, 112, 53);
        addWheel(root, "wheel_mid_right", 7F, -1F, 129, 53);
        addWheel(root, "wheel_rear_left", -7F, 7F, 146, 53);
        addWheel(root, "wheel_rear_right", 7F, 7F, 163, 53);
        root.addOrReplaceChild("rod_left", CubeListBuilder.create().texOffs(180, 53).addBox(-0.4F, -0.6F, -9F, 1F, 1F, 18F), PartPose.offset(-8.2F, 21F, -1F));
        root.addOrReplaceChild("rod_right", CubeListBuilder.create().texOffs(0, 73).addBox(-0.6F, -0.6F, -9F, 1F, 1F, 18F), PartPose.offset(8.2F, 21F, -1F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void addWheel(PartDefinition root, String name, float x, float z, int u, int v) {
        PartDefinition wheel = root.addOrReplaceChild(name, wheelCube(u, v), PartPose.offset(x, 21.0F, z));
        wheel.addOrReplaceChild("cross", wheelCube(u, v), PartPose.rotation((float) (Math.PI / 4.0D), 0.0F, 0.0F));
    }

    private static CubeListBuilder wheelCube(int u, int v) {
        return CubeListBuilder.create().texOffs(u, v).addBox(-1.0F, -2.5F, -2.5F, 2.0F, 5.0F, 5.0F);
    }

    @Override
    public void setupAnim(SteamLocomotiveRenderState state) {
        super.setupAnim(state);
        this.wheel_front_left.xRot = state.wheelAngle;
        this.wheel_front_right.xRot = state.wheelAngle;
        this.wheel_mid_left.xRot = state.wheelAngle;
        this.wheel_mid_right.xRot = state.wheelAngle;
        this.wheel_rear_left.xRot = state.wheelAngle;
        this.wheel_rear_right.xRot = state.wheelAngle;
        float swing = Mth.sin(state.wheelAngle) * 1.4F;
        float reach = Mth.cos(state.wheelAngle) * 1.4F;
        this.rod_left.y = 21.0F + swing;
        this.rod_right.y = 21.0F + swing;
        this.rod_left.z = -1.0F + reach;
        this.rod_right.z = -1.0F + reach;
    }
}
