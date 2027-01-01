package com.bmt.kaleidoscope_chinesefood.init;

import com.bmt.kaleidoscope_chinesefood.init.kaleidoscope_twilight.KTItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.PlateRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.slf4j.LoggerFactory;

public class ModCreativeModeTabs {
    private static final ResourceKey<CreativeModeTab> KALEIDOSCOPE_SICHUAN_CUISINE_TAB_KEY = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB, new ResourceLocation("kaleidoscope_chinesefood", "kaleidoscope_chinesefood_tab")
    );
    public static final CreativeModeTab KALEIDOSCOPE_SICHUAN_CUISINE_TAB = FabricItemGroup.builder()
        .icon(() -> new ItemStack(ModItems.SICHUAN_WONTON))
        .title(Component.translatable("itemGroup.kaleidoscope_chinesefood_tab"))
        .displayItems((pParameters, pOutput) -> {
            acceptValid(pOutput, ModItems.YELLOW_CROAKER_BUCKET);
            acceptValid(pOutput, ModItems.SALT_BUCKET);
            acceptValid(pOutput, ModItems.DIANHONG_TEA_BAG);
            acceptValid(pOutput, ModBlocks.SALT_BLOCK);
            acceptValid(pOutput, ModItems.RAW_STEAMED_RICE_ROLLS);
            acceptValid(pOutput, ModItems.RAW_MOONCAKE);
            acceptValid(pOutput, ModItems.RAW_BAMBOO_STEAMED_EGG);
            acceptValid(pOutput, ModItems.SALTED_EGG);
            acceptValid(pOutput, ModItems.CENTURY_EGG);
            acceptValid(pOutput, ModItems.CHINESE_SAUERKRAUT);
            acceptValid(pOutput, ModItems.ROASTED_GREEN_CHILI);
            acceptValid(pOutput, ModItems.STEAMED_EGGPLANT);
            acceptValid(pOutput, ModItems.EGGPLANT);
            acceptValid(pOutput, ModItems.YELLOW_CROAKER);
            acceptValid(pOutput, ModItems.MOONCAKE);
            acceptValid(pOutput, ModItems.BAMBOO_STEAMED_EGG);
            acceptValid(pOutput, ModItems.GOLDEN_APPLE_SKEWER);
            acceptValid(pOutput, ModItems.CANDIED_GOLDEN_APPLE_SKEWER);
            acceptValid(pOutput, ModItems.POUNDED_CHILI);
            acceptValid(pOutput, ModItems.POUNDED_CHILI_EGG);
            acceptValid(pOutput, ModItems.POUNDED_CHILI_AND_EGGPLANT);
            acceptValid(pOutput, ModItems.POUNDED_CHILI_EGGPLANT);
            acceptValid(pOutput, ModItems.POUNDED_CHILI_POTATO);
            acceptValid(pOutput, ModItems.POUNDED_CHILI_BEEF);
            acceptValid(pOutput, ModItems.POUNDED_CHILI_EGGPLANT_RICE);
            acceptValid(pOutput, ModItems.SICHUAN_WONTON);
            acceptValid(pOutput, ModItems.WONTON_NOODLES);
            acceptValid(pOutput, ModItems.YANGROU_PAOMO);
            acceptValid(pOutput, ModItems.SAUERKRAUT_BEEF_NOODLES);
            acceptValid(pOutput, ModItems.MAOCAI);
            acceptValid(pOutput, ModItems.SEAWEED_EGG_DROP_SOUP);
            acceptValid(pOutput, ModItems.TOMATO_EGG_DROP_SOUP);
            acceptValid(pOutput, ModItems.CENTURY_EGG_CONGEE);
            acceptValid(pOutput, ModItems.PUMPKIN_PORRIDGE);
            acceptValid(pOutput, ModItems.DOUZHI);
            acceptValid(pOutput, ModItems.TWICE_COOKED_PORK);
            acceptValid(pOutput, ModItems.TWICE_COOKED_PORK_RICE);
            acceptValid(pOutput, ModItems.STIR_FRIED_YELLOW_BEEF);
            acceptValid(pOutput, ModItems.STIR_FRIED_YELLOW_BEEF_RICE);
            acceptValid(pOutput, ModItems.BEEF_WITH_SCRAMBLED_EGGS);
            acceptValid(pOutput, ModItems.BEEF_WITH_SCRAMBLED_EGGS_RICE);
            acceptValid(pOutput, ModItems.STIR_FRIED_THREE_FRESH_VEGETABLES);
            acceptValid(pOutput, ModItems.STIR_FRIED_THREE_FRESH_VEGETABLES_RICE);
            acceptValid(pOutput, ModItems.BIG_PLATE_CHICKEN);
            acceptValid(pOutput, ModItems.BIG_PLATE_CHICKEN_NOODLES);
            acceptValid(pOutput, ModItems.TOMATO_EGG_NOODLES);
            acceptValid(pOutput, ModItems.PORK_CHILI_NOODLES);
            acceptValid(pOutput, ModItems.DRY_POT_POTATOES);
            acceptValid(pOutput, ModItems.DRY_POT_CHICKEN);
            acceptValid(pOutput, ModItems.DRY_POT_SPARE_RIBS);
            acceptValid(pOutput, ModItems.YANGZHOU_FRIED_RICE);
            acceptValid(pOutput, ModItems.LAMB_PILAF);
            FoodBiteRegistry.FOOD_DATA_MAP.forEach((resourceLocation, foodData) -> {
                if (resourceLocation.getNamespace().equals("kaleidoscope_chinesefood")) {
                    Item item = BuiltInRegistries.ITEM.get(resourceLocation);
                    acceptValid(pOutput, item, resourceLocation);
                }
            });
            acceptValid(pOutput, TeacupRegistry.getItem(ModTea.DIANHONG_TEA), ModTea.DIANHONG_TEA);
            acceptValid(pOutput, TeacupRegistry.getItem(ModTea.HK_MILK_TEA), ModTea.HK_MILK_TEA);
            PlateRegistry.PLATE_DATA_MAP.forEach((resourceLocation, plateData) -> {
                if (resourceLocation.getNamespace().equals("kaleidoscope_chinesefood")) {
                    Item item = BuiltInRegistries.ITEM.get(resourceLocation);
                    acceptValid(pOutput, item, resourceLocation);
                }
            });
            acceptValid(pOutput, ModBlocks.BOWL_STACK);
            acceptValid(pOutput, ModBlocks.MORTAR);
            acceptValid(pOutput, ModBlocks.PICKLE_JAR);
            acceptValid(pOutput, ModBlocks.FREEZER);
            acceptValid(pOutput, ModBlocks.FREEZER_GREEN);
            acceptValid(pOutput, ModBlocks.FREEZER_ORANGE);
            acceptValid(pOutput, ModBlocks.FREEZER_PINK);
            acceptValid(pOutput, ModBlocks.FREEZER_LIGHT_BLUE);
            acceptValid(pOutput, ModBlocks.FREEZER_YELLOW);
            acceptValid(pOutput, ModBlocks.CORN_RISTRA);
            acceptValid(pOutput, ModItems.EGGPLANT_SEED);
            acceptValid(pOutput, ModItems.MOONCAKE_MOLD);
            acceptValid(pOutput, ModItems.FIRECRACKER);
            acceptValid(pOutput, ModBlocks.FU_CHARACTER);
            acceptValid(pOutput, ModBlocks.COUPLET);
            acceptValid(pOutput, ModBlocks.HORIZONTAL_BANNER);
            acceptValid(pOutput, ModBlocks.KONGMING_LANTERN);
            acceptValid(pOutput, ModItems.STRAW_BED);
            acceptValid(pOutput, ModCookeryBlocks.STRIPPED_BAMBOO_EIGHT_IMMORTALS_TABLE);
            acceptValid(pOutput, ModCookeryBlocks.STRIPPED_BAMBOO_BENCH);
            if (!FabricLoader.getInstance().isModLoaded("kaleidoscope_twilight")) {
                acceptValid(pOutput, KTItems.FROZEN_BUN);
            }
        })
        .build();

    public ModCreativeModeTabs() {
    }

    public static void registerCreativeModeTabs() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, KALEIDOSCOPE_SICHUAN_CUISINE_TAB_KEY, KALEIDOSCOPE_SICHUAN_CUISINE_TAB);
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
            LoggerFactory.getLogger(ModCreativeModeTabs.class).warn("Skipping invalid creative tab entry: {}", id);
            return;
        }
        output.accept(stack);
    }
}
