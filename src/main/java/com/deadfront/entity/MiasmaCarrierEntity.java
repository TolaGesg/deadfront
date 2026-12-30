package com.deadfront.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * 瘴气载体尸（deadfront:miasma_carrier）：
 * - 100% 原版僵尸骨骼与碰撞箱，昼夜不因阳光自燃，禁止破坏任何方块
 * - 死亡瞬间不毁地形，在原地生成持续 15 秒、半径 4.5 格的局部浓瘴云实体（deadfront:miasma_cloud）
 */
public class MiasmaCarrierEntity extends Zombie {

    public MiasmaCarrierEntity(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 50.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.MOVEMENT_SPEED, 0.21)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 36.0);
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    public boolean canBreakDoors() {
        return false;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        // 不装备任何工具或护甲
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        this.setBaby(false);
        this.setCanBreakDoors(false);
        return data;
    }

    @Override
    public void tick() {
        super.tick();
        // 客户端每 10 ticks 仅飘出 1 颗稀疏孢子粒子，零性能损耗
        if (this.level().isClientSide() && this.tickCount % 10 == 0 && this.isAlive()) {
            double px = this.getX() + (this.random.nextDouble() - 0.5) * 0.45;
            double py = this.getY() + 1.15 + this.random.nextDouble() * 0.35;
            double pz = this.getZ() + (this.random.nextDouble() - 0.5) * 0.45;
            this.level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, px, py, pz, 0.0, 0.015, 0.0);
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide()) {
            MiasmaCloudEntity cloud = new MiasmaCloudEntity(
                    this.level(), this.getX(), this.getY() + 0.1, this.getZ(), 4.5f, 300);
            this.level().addFreshEntity(cloud);
        }
    }
}
