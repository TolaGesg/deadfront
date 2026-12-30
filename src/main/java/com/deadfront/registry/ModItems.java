package com.deadfront.registry;

import com.deadfront.DeadFront;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 物品与专属创造模式标签页注册表：亡骸战线 (Dead Front)
 */
public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DeadFront.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DeadFront.MODID);

    // 矿工破拆尸刷怪蛋（深蓝灰工装底 + 工程安全帽暖黄斑点）
    public static final DeferredItem<Item> MINER_ZOMBIE_SPAWN_EGG = ITEMS.register("miner_zombie_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MINER_ZOMBIE, 0x354352, 0xD9A834, new Item.Properties()));

    // 瘴气载体尸刷怪蛋（暗黄防护服底 + 紫绿瘴气晶斑点）
    public static final DeferredItem<Item> MIASMA_CARRIER_SPAWN_EGG = ITEMS.register("miasma_carrier_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MIASMA_CARRIER, 0x7A6F3B, 0x6B3E8C, new Item.Properties()));

    // 专属创造模式物品栏
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> DEADFRONT_TAB = CREATIVE_TABS.register("deadfront_tab", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.deadfront"))
                    .icon(() -> new ItemStack(MINER_ZOMBIE_SPAWN_EGG.get()))
                    .displayItems((params, output) -> {
                        output.accept(MINER_ZOMBIE_SPAWN_EGG.get());
                        output.accept(MIASMA_CARRIER_SPAWN_EGG.get());
                    })
                    .build());
}
