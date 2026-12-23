package com.gimer.gimerstrains.client;

import com.gimer.gimerstrains.GimerTrains;
import com.gimer.gimerstrains.locomotives.SteamLocomotiveEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class SteamLocomotiveRenderer extends EntityRenderer<SteamLocomotiveEntity, SteamLocomotiveRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GimerTrains.MOD_ID, "textures/entity/steam_locomotive.png");
    private final SteamLocomotiveModel model;

    public SteamLocomotiveRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SteamLocomotiveModel(context.bakeLayer(SteamLocomotiveModel.LAYER));
        this.shadowRadius = 0.7F;
    }

    @Override
    public SteamLocomotiveRenderState createRenderState() {
        return new SteamLocomotiveRenderState();
    }

    @Override
    public void extractRenderState(SteamLocomotiveEntity entity, SteamLocomotiveRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.yRot = entity.getYRot(partialTicks);
        state.xRot = entity.getXRot(partialTicks);
        state.wheelAngle = (entity.tickCount + partialTicks) * entity.getSpeed() * 4.0F;
    }

    @Override
    public void submit(SteamLocomotiveRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.yRot));
        poseStack.mulPose(Axis.XP.rotationDegrees(state.xRot));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.5F, 0.0F);
        collector.submitModel(this.model, state, poseStack, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
