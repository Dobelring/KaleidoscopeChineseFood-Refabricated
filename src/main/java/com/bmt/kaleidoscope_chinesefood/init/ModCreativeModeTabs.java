package com.bmt.kaleidoscope_chinesefood.init;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.init.kaleidoscope_twilight.KTItems;
import com.bmt.kaleidoscope_chinesefood.integration.KaleidoscopeDollIntegration;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.PlateRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class ModCreativeModeTabs {
    public static CreativeModeTab KALEIDOSCOPE_SICHUAN_CUISINE_TAB;

    public static void register() {
        KALEIDOSCOPE_SICHUAN_CUISINE_TAB = Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                KaleidoscopeChineseFood.id("kaleidoscope_chinesefood_tab"),
                CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                        .icon(() -> new ItemStack(ModItems.SICHUAN_WONTON))
                        .title(Component.translatable("itemGroup.kaleidoscope_chinesefood_tab"))
                        .displayItems((parameters, output) -> {
                            acceptValid(output, ModItems.YELLOW_CROAKER_BUCKET);
                            acceptValid(output, ModItems.SALT_BUCKET);
                            acceptValid(output, ModItems.DIANHONG_TEA_BAG);
                            acceptValid(output, ModItems.SALT);
                            acceptValid(output, ModItems.RAW_STEAMED_RICE_ROLLS);
                            acceptValid(output, ModItems.RAW_MOONCAKE);
                            acceptValid(output, ModItems.RAW_BAMBOO_STEAMED_EGG);
                            acceptValid(output, ModItems.SALTED_EGG);
                            acceptValid(output, ModItems.CENTURY_EGG);
                            acceptValid(output, ModItems.CHINESE_SAUERKRAUT);
                            acceptValid(output, ModItems.EGGPLANT);
                            acceptValid(output, ModItems.ROASTED_GREEN_CHILI);
                            acceptValid(output, ModItems.STEAMED_EGGPLANT);
                            acceptValid(output, ModItems.YELLOW_CROAKER);
                            acceptValid(output, ModItems.MOONCAKE);
                            acceptValid(output, ModItems.BAMBOO_STEAMED_EGG);
                            acceptValid(output, ModItems.GOLDEN_APPLE_SKEWER);
                            acceptValid(output, ModItems.CANDIED_GOLDEN_APPLE_SKEWER);
                            acceptValid(output, ModItems.POUNDED_CHILI);
                            acceptValid(output, ModItems.POUNDED_CHILI_EGG);
                            acceptValid(output, ModItems.POUNDED_CHILI_AND_EGGPLANT);
                            acceptValid(output, ModItems.POUNDED_CHILI_EGGPLANT);
                            acceptValid(output, ModItems.POUNDED_CHILI_POTATO);
                            acceptValid(output, ModItems.POUNDED_CHILI_BEEF);
                            acceptValid(output, ModItems.POUNDED_CHILI_EGGPLANT_RICE);
                            acceptValid(output, ModItems.SICHUAN_WONTON);
                            acceptValid(output, ModItems.WONTON_NOODLES);
                            acceptValid(output, ModItems.YANGROU_PAOMO);
                            acceptValid(output, ModItems.SAUERKRAUT_BEEF_NOODLES);
                            acceptValid(output, ModItems.MAOCAI);
                            acceptValid(output, ModItems.SEAWEED_EGG_DROP_SOUP);
                            acceptValid(output, ModItems.TOMATO_EGG_DROP_SOUP);
                            acceptValid(output, ModItems.CENTURY_EGG_CONGEE);
                            acceptValid(output, ModItems.PUMPKIN_PORRIDGE);
                            acceptValid(output, ModItems.DOUZHI);
                            acceptValid(output, ModItems.TWICE_COOKED_PORK);
                            acceptValid(output, ModItems.TWICE_COOKED_PORK_RICE);
                            acceptValid(output, ModItems.STIR_FRIED_YELLOW_BEEF);
                            acceptValid(output, ModItems.STIR_FRIED_YELLOW_BEEF_RICE);
                            acceptValid(output, ModItems.BEEF_WITH_SCRAMBLED_EGGS);
                            acceptValid(output, ModItems.BEEF_WITH_SCRAMBLED_EGGS_RICE);
                            acceptValid(output, ModItems.STIR_FRIED_THREE_FRESH_VEGETABLES);
                            acceptValid(output, ModItems.STIR_FRIED_THREE_FRESH_VEGETABLES_RICE);
                            acceptValid(output, ModItems.BIG_PLATE_CHICKEN);
                            acceptValid(output, ModItems.BIG_PLATE_CHICKEN_NOODLES);
                            acceptValid(output, ModItems.TOMATO_EGG_NOODLES);
                            acceptValid(output, ModItems.PORK_CHILI_NOODLES);
                            acceptValid(output, ModItems.DRY_POT_POTATOES);
                            acceptValid(output, ModItems.DRY_POT_CHICKEN);
                            acceptValid(output, ModItems.DRY_POT_SPARE_RIBS);
                            acceptValid(output, ModItems.YANGZHOU_FRIED_RICE);
                            acceptValid(output, ModItems.LAMB_PILAF);
                            // 可放置的菜品统一从厨房的食物表中添加。
                            FoodBiteRegistry.FOOD_DATA_MAP.forEach((resourceLocation, foodData) -> {
                                if (resourceLocation.getNamespace().equals("kaleidoscope_chinesefood")) {
                                    Item item = BuiltInRegistries.ITEM.getValue(resourceLocation);
                                    acceptValid(output, item, resourceLocation);
                                }
                            });
                            acceptValid(output, TeacupRegistry.getItem(ModTea.DIANHONG_TEA), ModTea.DIANHONG_TEA);
                            acceptValid(output, TeacupRegistry.getItem(ModTea.HK_MILK_TEA), ModTea.HK_MILK_TEA);
                            PlateRegistry.PLATE_DATA_MAP.forEach((resourceLocation, plateData) -> {
                                if (resourceLocation.getNamespace().equals(KaleidoscopeChineseFood.MODID)) {
                                    Item plateItem = BuiltInRegistries.ITEM.getValue(resourceLocation);
                                    acceptValid(output, plateItem, resourceLocation);
                                }
                            });
                            acceptValid(output, ModBlocks.BOWL_STACK);
                            acceptValid(output, ModBlocks.PICKLE_JAR);
                            acceptValid(output, ModBlocks.MORTAR);
                            acceptValid(output, ModBlocks.FREEZER);
                            acceptValid(output, ModBlocks.FREEZER_GREEN);
                            acceptValid(output, ModBlocks.FREEZER_ORANGE);
                            acceptValid(output, ModBlocks.FREEZER_PINK);
                            acceptValid(output, ModBlocks.FREEZER_LIGHT_BLUE);
                            acceptValid(output, ModBlocks.FREEZER_YELLOW);
                            acceptValid(output, ModItems.CORN_RISTRA);
                            acceptValid(output, ModItems.EGGPLANT_SEED);
                            acceptValid(output, ModItems.MOONCAKE_MOLD);
                            acceptValid(output, ModItems.FIRECRACKER);
                            acceptValid(output, ModBlocks.FU_CHARACTER);
                            acceptValid(output, ModBlocks.COUPLET);
                            acceptValid(output, ModBlocks.HORIZONTAL_BANNER);
                            acceptValid(output, ModBlocks.KONGMING_LANTERN);
                            acceptValid(output, ModItems.STRAW_BED);
                            // 竹家具沿用厨房的命名空间。
                            acceptValid(output, ModCookeryBlocks.STRIPPED_BAMBOO_EIGHT_IMMORTALS_TABLE_ITEM);
                            acceptValid(output, ModCookeryBlocks.STRIPPED_BAMBOO_BENCH_ITEM);
                            // 贡献者玩偶（1.21.11 无 doll 模组，代注册进本模组物品栏）
                            KaleidoscopeDollIntegration.DOLL_BLOCKS.forEach(block -> acceptValid(output, block));
                            if (!FabricLoader.getInstance().isModLoaded("kaleidoscope_twilight")) {
                                acceptValid(output, KTItems.FROZEN_BUN);
                            }
                        })
                        .build()
        );
    }

    public static void acceptValid(CreativeModeTab.Output output, ItemLike source) {
        acceptValid(output, source, source);
    }

    private static void acceptValid(CreativeModeTab.Output output, ItemLike source, Object id) {
        Item item = source == null ? null : source.asItem();
        ItemStack stack = item == null ? ItemStack.EMPTY : new ItemStack(item);
        if (stack.isEmpty() || stack.getCount() != 1) {
            if (id instanceof Block block) {
                id = BuiltInRegistries.BLOCK.getKey(block);
            }
            KaleidoscopeChineseFood.LOGGER.warn("Skipping invalid creative tab entry: {}", id);
            return;
        }
        output.accept(stack);
    }
}
