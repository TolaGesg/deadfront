package com.deadfront.entity;

import com.deadfront.registry.ModEntities;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;
import java.util.Optional;

/**
 * 局部浓瘴云实体（deadfront:miasma_cloud）：
 * - 瘴气载体尸死亡瞬间原地生成，持续 15 秒（300 ticks），水平半径 4.5 格，不破坏地形
 * - 零耦合联动 miasmafront 防毒面具（通过注册表 DataComponentType 动态读写 filter_charge / filter_tier）：
 *   1) 佩戴有余量防毒面具：按 160 点/秒剧烈腐蚀滤芯并播放气流过载声
 *   2) 未戴面具或滤芯耗尽：每秒造成 3.0 点魔法侵蚀伤害并附加短暂缓慢
 */
public class MiasmaCloudEntity extends Entity {

    private static final EntityDataAccessor<Float> DATA_RADIUS =
            SynchedEntityData.defineId(MiasmaCloudEntity.class, EntityDataSerializers.FLOAT);

    private static final DustParticleOptions DUST_PURPLE =
            new DustParticleOptions(new Vector3f(0.46f, 0.25f, 0.56f), 1.25f);
    private static final DustParticleOptions DUST_GREEN =
            new DustParticleOptions(new Vector3f(0.35f, 0.60f, 0.32f), 1.15f);

    private static final ResourceLocation COMP_FILTER_CHARGE_ID =
            ResourceLocation.fromNamespaceAndPath("miasmafront", "filter_charge");
    private static final ResourceLocation COMP_FILTER_TIER_ID =
            ResourceLocation.fromNamespaceAndPath("miasmafront", "filter_tier");

    private float radius = 4.5f;
    private int remainingTicks = 300;

    public MiasmaCloudEntity(EntityType<? extends MiasmaCloudEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public MiasmaCloudEntity(Level level, double x, double y, double z, float radius, int durationTicks) {
        this(ModEntities.MIASMA_CLOUD.get(), level);
        this.setPos(x, y, z);
        this.radius = radius;
        this.remainingTicks = durationTicks;
        this.entityData.set(DATA_RADIUS, radius);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RADIUS, 4.5f);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            spawnClientParticles();
            return;
        }

        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        // 初次生成释放泄压音效
        if (this.tickCount == 1) {
            serverLevel.playSound(null, getX(), getY(), getZ(),
                    SoundEvents.BREEZE_IDLE_AIR, SoundSource.HOSTILE, 0.9f, 0.75f);
        }

        // 每 10 ticks（0.5 秒）检测范围内玩家
        if (this.tickCount % 10 == 0) {
            applyCloudEffect(serverLevel);
        }

        this.remainingTicks--;
        if (this.remainingTicks <= 0) {
            this.discard();
        }
    }

    private void applyCloudEffect(ServerLevel level) {
        AABB box = new AABB(
                getX() - radius, getY() - 1.5, getZ() - radius,
                getX() + radius, getY() + 3.5, getZ() + radius
        );
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, box,
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
        if (players.isEmpty()) return;

        double rSq = (double) radius * (double) radius;
        for (ServerPlayer player : players) {
            double dx = player.getX() - getX();
            double dz = player.getZ() - getZ();
            if (dx * dx + dz * dz > rSq) continue;

            if (!tryCorrodeMiasmaMask(level, player)) {
                // 未戴面具或滤芯耗尽：每秒 3.0 点魔法侵蚀伤害（每 0.5 秒 1.5 点）+ 短暂缓慢
                player.hurt(level.damageSources().magic(), 1.5f);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false));
            }
        }
    }

    /**
     * 零耦合联动 miasmafront 防毒面具：
     * 检索 Curios 槽位或头盔栏中的 miasmafront:gas_mask_*，若有余量则按 160 点/秒（80 点/0.5秒）剧烈腐蚀
     */
    @SuppressWarnings("unchecked")
    private boolean tryCorrodeMiasmaMask(ServerLevel level, ServerPlayer player) {
        DataComponentType<?> rawCharge = BuiltInRegistries.DATA_COMPONENT_TYPE.get(COMP_FILTER_CHARGE_ID);
        if (rawCharge == null) return false;
        DataComponentType<Float> chargeComp = (DataComponentType<Float>) rawCharge;

        ItemStack mask = findMiasmaMask(player);
        if (mask.isEmpty()) return false;

        Float charge = mask.get(chargeComp);
        if (charge == null || charge <= 0.0f) return false;

        // 160 点/秒 = 80 点 / 10 ticks
        float next = Math.max(0.0f, charge - 80.0f);
        mask.set(chargeComp, next);
        if (next <= 0.0f) {
            DataComponentType<?> rawTier = BuiltInRegistries.DATA_COMPONENT_TYPE.get(COMP_FILTER_TIER_ID);
            if (rawTier != null) {
                mask.set((DataComponentType<String>) rawTier, "NONE");
            }
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BREEZE_IDLE_AIR, SoundSource.PLAYERS, 0.5f, 1.7f);
        return true;
    }

    private static boolean isMiasmaMaskStack(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals("miasmafront") && id.getPath().startsWith("gas_mask_");
    }

    private static ItemStack findMiasmaMask(ServerPlayer player) {
        Optional<SlotResult> curio = CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findFirstCurio(MiasmaCloudEntity::isMiasmaMaskStack));
        if (curio.isPresent()) {
            return curio.get().stack();
        }
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (isMiasmaMaskStack(head)) {
            return head;
        }
        return ItemStack.EMPTY;
    }

    private void spawnClientParticles() {
        // 每 3 ticks 仅贴地飘散少量紫绿雾粒，严控粒子总量保帧率
        if (this.tickCount % 3 != 0) return;
        float r = this.entityData.get(DATA_RADIUS);
        for (int i = 0; i < 5; i++) {
            double ang = this.random.nextDouble() * Math.PI * 2.0;
            double dist = (i < 2) ? r : (Math.sqrt(this.random.nextDouble()) * r * 0.9);
            double px = getX() + Math.cos(ang) * dist;
            double py = getY() + 0.1 + this.random.nextDouble() * 0.7;
            double pz = getZ() + Math.sin(ang) * dist;
            DustParticleOptions dust = (i % 2 == 0) ? DUST_PURPLE : DUST_GREEN;
            this.level().addParticle(dust, px, py, pz, 0.0, 0.012, 0.0);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.radius = tag.contains("Radius") ? tag.getFloat("Radius") : 4.5f;
        this.remainingTicks = tag.contains("RemainingTicks") ? tag.getInt("RemainingTicks") : 300;
        this.entityData.set(DATA_RADIUS, this.radius);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Radius", this.radius);
        tag.putInt("RemainingTicks", this.remainingTicks);
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
