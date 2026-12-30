package com.deadfront.client;

import com.deadfront.DeadFront;
import com.deadfront.registry.ModEntities;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * 客户端实体渲染器注册
 */
@EventBusSubscriber(modid = DeadFront.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class DeadFrontClientEvents {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MINER_ZOMBIE.get(), MinerZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.MIASMA_CARRIER.get(), MiasmaCarrierRenderer::new);
        event.registerEntityRenderer(ModEntities.MIASMA_CLOUD.get(), NoopRenderer::new);
    }
}
