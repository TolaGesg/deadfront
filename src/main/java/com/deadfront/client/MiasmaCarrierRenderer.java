package com.deadfront.client;

import com.deadfront.DeadFront;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import org.joml.Matrix4f;

/**
 * 瘴气载体尸渲染器：
 * - 复用原版 ZombieRenderer 人形骨骼与破损暗黄生化防护服皮肤
 * - 在 body 骨骼背部挂载双平面正交十字交叉（Crossed Quads）紫绿瘴气晶簇微光挂件
 */
public class MiasmaCarrierRenderer extends ZombieRenderer {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DeadFront.MODID, "textures/entity/miasma_carrier.png");
    private static final ResourceLocation CLUSTER_TEX =
            ResourceLocation.fromNamespaceAndPath(DeadFront.MODID, "textures/entity/miasma_cluster.png");

    public MiasmaCarrierRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new MiasmaClusterLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(Zombie entity) {
        return TEXTURE;
    }

    private static class MiasmaClusterLayer extends RenderLayer<Zombie, ZombieModel<Zombie>> {

        public MiasmaClusterLayer(RenderLayerParent<Zombie, ZombieModel<Zombie>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Zombie entity,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                           float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;

            poseStack.pushPose();
            // 绑定至躯干骨骼背部，向后上方自然破衣生出
            this.getParentModel().body.translateAndRotate(poseStack);
            poseStack.translate(0.0f, 0.28f, 0.16f);
            poseStack.mulPose(Axis.XP.rotationDegrees(62.0f));
            poseStack.scale(0.58f, 0.58f, 0.58f);

            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(CLUSTER_TEX));
            // 渲染两片相互垂直 90° 的正交十字平面（与原版紫水晶簇同款结构）
            drawCrossQuad(poseStack, vc, 45.0f);
            drawCrossQuad(poseStack, vc, 135.0f);

            poseStack.popPose();
        }

        private static void drawCrossQuad(PoseStack poseStack, VertexConsumer vc, float yRotDeg) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(yRotDeg));
            PoseStack.Pose pose = poseStack.last();
            Matrix4f mat = pose.pose();
            int light = LightTexture.FULL_BRIGHT;
            int overlay = OverlayTexture.NO_OVERLAY;

            // 在 X-Y 平面上绘制 [-0.5, 0.5] x [-0.5, 0.5] 四边形
            vc.addVertex(mat, -0.5f, 0.5f, 0.0f).setColor(255, 255, 255, 255).setUv(0.0f, 1.0f).setOverlay(overlay).setLight(light).setNormal(pose, 0.0f, 0.0f, 1.0f);
            vc.addVertex(mat,  0.5f, 0.5f, 0.0f).setColor(255, 255, 255, 255).setUv(1.0f, 1.0f).setOverlay(overlay).setLight(light).setNormal(pose, 0.0f, 0.0f, 1.0f);
            vc.addVertex(mat,  0.5f, -0.5f, 0.0f).setColor(255, 255, 255, 255).setUv(1.0f, 0.0f).setOverlay(overlay).setLight(light).setNormal(pose, 0.0f, 0.0f, 1.0f);
            vc.addVertex(mat, -0.5f, -0.5f, 0.0f).setColor(255, 255, 255, 255).setUv(0.0f, 0.0f).setOverlay(overlay).setLight(light).setNormal(pose, 0.0f, 0.0f, 1.0f);
            poseStack.popPose();
        }
    }
}
