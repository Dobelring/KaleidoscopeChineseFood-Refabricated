package com.bmt.kaleidoscope_chinesefood.event;

import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.trinkets.aglets.StrawHatTrinketsLootCondition;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.trinkets.init.TrinketsCompatServer;
import com.github.ysbbbbbb.kaleidoscopecookery.loot.AdvanceBlockMatchTool;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.registry.CompostableRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

/**
 * Fabric replacements for the NeoForge data maps / global loot modifiers:
 * - compostables data map (eggplant, eggplant seeds)
 * - "add_grass_drops" loot modifier (eggplant seeds from short/tall grass)
 * <p>
 * 与原版行为对齐（NeoForge loot_modifiers/add_grass_drops + blocks/grass_extra_drops）：
 * 破坏草丛掉落茄子种子需要：非剪刀工具、头戴厨房乐事草帽、15% 概率。
 */
public class DataMapsEvents {
    private static final Identifier SHORT_GRASS = Identifier.withDefaultNamespace("blocks/short_grass");
    private static final Identifier TALL_GRASS = Identifier.withDefaultNamespace("blocks/tall_grass");

    public static void register() {
        CompostableRegistry.INSTANCE.add(ModItems.EGGPLANT, 0.65F);
        CompostableRegistry.INSTANCE.add(ModItems.EGGPLANT_SEED, 0.3F);
        CompostableRegistry.INSTANCE.add(ModItems.STRAW_BED, 0.65F);
        // 1.2.0：麦秆块可堆肥（对齐官方 cookery STRAW 0.85）
        CompostableRegistry.INSTANCE.add(com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.STRAW_BLOCK, 0.85F);

        LootTableEvents.MODIFY.register((key, tableBuilder, source, conditions) -> {
            if (source.isBuiltin()) {
                Identifier loc = key.identifier();
                if (SHORT_GRASS.equals(loc) || TALL_GRASS.equals(loc)) {
                    tableBuilder.withPool(LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            // 15% 概率
                            .when(LootItemRandomChanceCondition.randomChance(0.15F))
                            // 剪刀剪下的草不掉种子（原版 inverted match_tool shears）
                            .when(InvertedLootItemCondition.invert(
                                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, Items.SHEARS))))
                            .when(wearingStrawHat(ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM,
                                    com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.STRAW_HAT.get(),
                                    com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.STRAW_HAT_FLOWER.get()).build()))
                            .when(ExplosionCondition.survivesExplosion())
                            .add(LootItem.lootTableItem(ModItems.EGGPLANT_SEED)
                                    // 原版 apply_bonus fortune uniform_bonus_count bonusMultiplier 2
                                    .apply(ApplyBonusCount.addUniformBonusCount(
                                            conditions.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), 2))));
                }
            }
        });
    }

    // 两个槽共用一次掉落判定，未安装饰品模组时只检查头盔槽。
    private static LootItemCondition.Builder wearingStrawHat(ItemPredicate hat) {
        var helmet = AdvanceBlockMatchTool.toolMatches(EquipmentSlot.HEAD, hat);
        if (FabricLoader.getInstance().isModLoaded(TrinketsCompatServer.ID)) {
            return helmet.or(StrawHatTrinketsLootCondition.toolMatches(hat));
        }
        return helmet;
    }
}
