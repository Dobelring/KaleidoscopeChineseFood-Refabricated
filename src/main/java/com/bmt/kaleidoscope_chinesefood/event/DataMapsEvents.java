package com.bmt.kaleidoscope_chinesefood.event;

import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.trinkets.aglets.StrawHatTrinketsLootCondition;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.trinkets.init.TrinketsCompatServer;
import com.github.ysbbbbbb.kaleidoscopecookery.loot.AdvanceBlockMatchTool;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Item;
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
    private static final ResourceLocation SHORT_GRASS = ResourceLocation.withDefaultNamespace("blocks/short_grass");
    private static final ResourceLocation TALL_GRASS = ResourceLocation.withDefaultNamespace("blocks/tall_grass");
    /** 厨房乐事草帽标签（straw_hat / straw_hat_flower），等价于原版条件里的两顶草帽 */
    private static final TagKey<Item> STRAW_HATS = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("kaleidoscope_cookery", "straw_hat"));

    public static void register() {
        CompostingChanceRegistry.INSTANCE.add(ModItems.EGGPLANT, 0.65F);
        CompostingChanceRegistry.INSTANCE.add(ModItems.EGGPLANT_SEED, 0.3F);
        CompostingChanceRegistry.INSTANCE.add(ModItems.STRAW_BED, 0.65F);
        // 1.2.0:麦秆块可堆肥 0.85(对齐官方)
        CompostingChanceRegistry.INSTANCE.add(com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.STRAW_BLOCK, 0.85F);

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (source.isBuiltin()) {
                ResourceLocation loc = key.location();
                if (SHORT_GRASS.equals(loc) || TALL_GRASS.equals(loc)) {
                    // 1.21 附魔为数据驱动注册表，Holder 需从 reload 提供的 registries 查询
                    Holder<Enchantment> fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
                    tableBuilder.withPool(LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            // 15% 概率
                            .when(LootItemRandomChanceCondition.randomChance(0.15F))
                            // 剪刀剪下的草不掉种子（原版 inverted match_tool shears）
                            .when(InvertedLootItemCondition.invert(
                                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(Items.SHEARS))))
                            .when(wearingStrawHat(ItemPredicate.Builder.item().of(STRAW_HATS).build()))
                            .when(ExplosionCondition.survivesExplosion())
                            // 原版 loot JSON 的 apply_bonus fortune uniform_bonus_count ×2
                            .apply(ApplyBonusCount.addUniformBonusCount(fortune, 2))
                            .add(LootItem.lootTableItem(ModItems.EGGPLANT_SEED)));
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
