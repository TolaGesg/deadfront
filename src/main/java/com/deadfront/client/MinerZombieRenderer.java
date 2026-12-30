package com.deadfront.client;

import com.deadfront.DeadFront;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

/**
 * 矿工破拆尸渲染器：
 * - 复用原版 ZombieRenderer 双层人形皮肤（安全帽在 Hat Overlay 层）
 * - 挂载 EyesLayer 自发光层，使额头 2x2 暖黄矿工头灯在黑夜浓雾中清晰亮起
 */
public class MinerZombieRenderer extends ZombieRenderer {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(DeadFront.MODID, "textures/entity/miner_zombie.png");
    private static final RenderType HEADLAMP_EYES =
            RenderType.eyes(ResourceLocation.fromNamespaceAndPath(DeadFront.MODID, "textures/entity/miner_zombie_eyes.png"));

    public MinerZombieRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return HEADLAMP_EYES;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(Zombie entity) {
        return TEXTURE;
    }
}
