package com.deadfront;

import com.deadfront.entity.MiasmaCarrierEntity;
import com.deadfront.entity.MinerZombieEntity;
import com.deadfront.registry.ModEntities;
import com.deadfront.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * 亡骸战线（Dead Front）独立原创怪物模组主入口
 */
@Mod(DeadFront.MODID)
public class DeadFront {
    public static final String MODID = "deadfront";

    public DeadFront(IEventBus modEventBus, ModContainer modContainer) {
        ModEntities.ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModItems.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(this::registerAttributes);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.MINER_ZOMBIE.get(), MinerZombieEntity.createAttributes().build());
        event.put(ModEntities.MIASMA_CARRIER.get(), MiasmaCarrierEntity.createAttributes().build());
    }
}
