package com.deadfront.registry;

import com.deadfront.DeadFront;
import com.deadfront.entity.MiasmaCarrierEntity;
import com.deadfront.entity.MiasmaCloudEntity;
import com.deadfront.entity.MinerZombieEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 实体注册表：矿工破拆尸、瘴气载体尸、局部浓瘴云
 */
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, DeadFront.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<MinerZombieEntity>> MINER_ZOMBIE =
            ENTITIES.register("miner_zombie", () ->
                    EntityType.Builder.of(MinerZombieEntity::new, MobCategory.MONSTER)
                            .sized(0.6f, 1.95f)
                            .eyeHeight(1.74f)
                            .clientTrackingRange(8)
                            .build("miner_zombie"));

    public static final DeferredHolder<EntityType<?>, EntityType<MiasmaCarrierEntity>> MIASMA_CARRIER =
            ENTITIES.register("miasma_carrier", () ->
                    EntityType.Builder.of(MiasmaCarrierEntity::new, MobCategory.MONSTER)
                            .sized(0.6f, 1.95f)
                            .eyeHeight(1.74f)
                            .clientTrackingRange(8)
                            .build("miasma_carrier"));

    public static final DeferredHolder<EntityType<?>, EntityType<MiasmaCloudEntity>> MIASMA_CLOUD =
            ENTITIES.register("miasma_cloud", () ->
                    EntityType.Builder.<MiasmaCloudEntity>of(MiasmaCloudEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .fireImmune()
                            .clientTrackingRange(10)
                            .updateInterval(20)
                            .build("miasma_cloud"));
}
