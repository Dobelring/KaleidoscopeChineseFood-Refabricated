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

/** 戴草帽且不用剪刀破坏草丛时，有 15% 的概率掉落茄子种子。 */
public class DataMapsEvents {
    private static final ResourceLocation SHORT_GRASS = ResourceLocation.withDefaultNamespace("blocks/short_grass");
    private static final ResourceLocation TALL_GRASS = ResourceLocation.withDefaultNamespace("blocks/tall_grass");
    /** 厨房的两种草帽。 */
    private static final TagKey<Item> STRAW_HATS = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("kaleidoscope_cookery", "straw_hat"));

    public static void register() {
        CompostingChanceRegistry.INSTANCE.add(ModItems.EGGPLANT, 0.65F);
        CompostingChanceRegistry.INSTANCE.add(ModItems.EGGPLANT_SEED, 0.3F);
        CompostingChanceRegistry.INSTANCE.add(ModItems.STRAW_BED, 0.65F);
        CompostingChanceRegistry.INSTANCE.add(com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.STRAW_BLOCK, 0.85F);

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (source.isBuiltin()) {
                ResourceLocation loc = key.location();
                if (SHORT_GRASS.equals(loc) || TALL_GRASS.equals(loc)) {
                    // 从重载时的注册表获取附魔。
                    Holder<Enchantment> fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
                    tableBuilder.withPool(LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            .when(LootItemRandomChanceCondition.randomChance(0.15F))
                            .when(InvertedLootItemCondition.invert(
                                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(Items.SHEARS))))
                            .when(wearingStrawHat(ItemPredicate.Builder.item().of(STRAW_HATS).build()))
                            .when(ExplosionCondition.survivesExplosion())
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
