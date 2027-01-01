package com.bmt.kaleidoscope_chinesefood.init;

import com.github.ysbbbbbb.kaleidoscopecookery.item.CandiedSkewerItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.FruitSkewerItem;
import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.item.BambooSteamedEggBlockItem;
import com.bmt.kaleidoscope_chinesefood.item.FirecrackerItem;
import com.bmt.kaleidoscope_chinesefood.item.MooncakeItem;
import com.bmt.kaleidoscope_chinesefood.item.MooncakeMoldItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.BowlFoodOnlyItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.FoodWithEffectsItem;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;

public class ModItems {
    public static Item ROASTED_GREEN_CHILI;
    public static Item STEAMED_EGGPLANT;
    public static Item POUNDED_CHILI;
    public static Item POUNDED_CHILI_EGG;
    public static Item POUNDED_CHILI_AND_EGGPLANT;
    public static Item POUNDED_CHILI_EGGPLANT;
    public static Item POUNDED_CHILI_POTATO;
    public static Item POUNDED_CHILI_BEEF;
    public static Item POUNDED_CHILI_EGGPLANT_RICE;
    public static Item RAW_STEAMED_RICE_ROLLS;
    public static Item RAW_MOONCAKE;
    public static Item SALT_BUCKET;
    public static Item SALT;
    public static Item SICHUAN_WONTON;
    public static Item WONTON_NOODLES;
    public static Item YANGROU_PAOMO;
    public static Item MAOCAI;
    public static Item SEAWEED_EGG_DROP_SOUP;
    public static Item TOMATO_EGG_DROP_SOUP;
    public static Item DOUZHI;
    public static Item CENTURY_EGG_CONGEE;
    public static Item PUMPKIN_PORRIDGE;
    public static Item TWICE_COOKED_PORK;
    public static Item TWICE_COOKED_PORK_RICE;
    public static Item STIR_FRIED_YELLOW_BEEF;
    public static Item STIR_FRIED_YELLOW_BEEF_RICE;
    public static Item BEEF_WITH_SCRAMBLED_EGGS;
    public static Item BEEF_WITH_SCRAMBLED_EGGS_RICE;
    public static Item STIR_FRIED_THREE_FRESH_VEGETABLES;
    public static Item STIR_FRIED_THREE_FRESH_VEGETABLES_RICE;
    public static Item BIG_PLATE_CHICKEN;
    public static Item BIG_PLATE_CHICKEN_NOODLES;
    public static Item TOMATO_EGG_NOODLES;
    public static Item PORK_CHILI_NOODLES;
    public static Item DRY_POT_POTATOES;
    public static Item DRY_POT_CHICKEN;
    public static Item DRY_POT_SPARE_RIBS;
    public static Item YANGZHOU_FRIED_RICE;
    public static Item LAMB_PILAF;
    public static Item SAUERKRAUT_BEEF_NOODLES;
    public static Item SALTED_EGG;
    public static Item CENTURY_EGG;
    public static Item CHINESE_SAUERKRAUT;
    public static Item EGGPLANT;
    public static Item EGGPLANT_SEED;
    public static Item YELLOW_CROAKER;
    public static Item YELLOW_CROAKER_BUCKET;
    public static Item YELLOW_CROAKER_SPAWN_EGG;
    public static Item GOLDEN_APPLE_SKEWER;
    public static Item CANDIED_GOLDEN_APPLE_SKEWER;
    public static Item MOONCAKE;
    public static Item RAW_BAMBOO_STEAMED_EGG;
    public static Item BAMBOO_STEAMED_EGG;
    public static Item CORN_RISTRA;
    public static Item MOONCAKE_MOLD;
    public static Item FIRECRACKER;
    public static Item DIANHONG_TEA_BAG;
    public static Item STRAW_BED;

    public static void register() {
        ROASTED_GREEN_CHILI = register("roasted_green_chili", () -> new Item(new Item.Properties().food(ModFoods.MORTAR_VEGETABLE)));
        STEAMED_EGGPLANT = register("steamed_eggplant", () -> new Item(new Item.Properties().food(ModFoods.MORTAR_VEGETABLE)));
        POUNDED_CHILI = register("pounded_chili", () -> new BowlFoodOnlyItem(ModFoods.POUNDED_CHILI));
        POUNDED_CHILI_EGG = register("pounded_chili_egg", () -> new BowlFoodOnlyItem(ModFoods.MORTAR_SIDE));
        POUNDED_CHILI_AND_EGGPLANT = register("pounded_chili_and_eggplant", () -> new BowlFoodOnlyItem(ModFoods.MORTAR_SIDE));
        POUNDED_CHILI_EGGPLANT = register("pounded_chili_eggplant", () -> new BowlFoodOnlyItem(ModFoods.MORTAR_MEAL));
        POUNDED_CHILI_POTATO = register("pounded_chili_potato", () -> new BowlFoodOnlyItem(ModFoods.POUNDED_CHILI_POTATO));
        POUNDED_CHILI_BEEF = register("pounded_chili_beef", () -> new BowlFoodOnlyItem(ModFoods.POUNDED_CHILI_BEEF));
        POUNDED_CHILI_EGGPLANT_RICE = register("pounded_chili_eggplant_rice", () -> new BowlFoodOnlyItem(ModFoods.MORTAR_RICE));
        RAW_STEAMED_RICE_ROLLS = register("raw_steamed_rice_rolls", () -> new Item(new Item.Properties()));
        RAW_MOONCAKE = register("raw_mooncake", () -> new Item(new Item.Properties()));
        SALT_BUCKET = register("salt_bucket", () -> new Item(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
        SALT = register("salt", () -> new BlockItem(ModBlocks.SALT_BLOCK, new Item.Properties()));
        SICHUAN_WONTON = register("sichuan_wonton", () -> new BowlFoodOnlyItem(ModFoods.SICHUAN_WONTON));
        WONTON_NOODLES = register("wonton_noodles", () -> new BowlFoodOnlyItem(ModFoods.WONTON_NOODLES));
        YANGROU_PAOMO = register("yangrou_paomo", () -> new BowlFoodOnlyItem(ModFoods.YANGROU_PAOMO));
        MAOCAI = register("maocai", () -> new BowlFoodOnlyItem(ModFoods.MAOCAI));
        SEAWEED_EGG_DROP_SOUP = register("seaweed_egg_drop_soup", () -> new BowlFoodOnlyItem(ModFoods.SEAWEED_EGG_DROP_SOUP));
        TOMATO_EGG_DROP_SOUP = register("tomato_egg_drop_soup", () -> new BowlFoodOnlyItem(ModFoods.TOMATO_EGG_DROP_SOUP));
        DOUZHI = register("douzhi", () -> new BowlFoodOnlyItem(ModFoods.DOUZHI));
        CENTURY_EGG_CONGEE = register("century_egg_congee", () -> new BowlFoodOnlyItem(ModFoods.CENTURY_EGG_CONGEE));
        PUMPKIN_PORRIDGE = register("pumpkin_porridge", () -> new BowlFoodOnlyItem(ModFoods.PUMPKIN_PORRIDGE));
        TWICE_COOKED_PORK = register("twice_cooked_pork", () -> new BowlFoodOnlyItem(ModFoods.TWICE_COOKED_PORK));
        TWICE_COOKED_PORK_RICE = register("twice_cooked_pork_rice", () -> new BowlFoodOnlyItem(ModFoods.TWICE_COOKED_PORK_RICE));
        STIR_FRIED_YELLOW_BEEF = register("stir_fried_yellow_beef", () -> new BowlFoodOnlyItem(ModFoods.STIR_FRIED_YELLOW_BEEF));
        STIR_FRIED_YELLOW_BEEF_RICE = register("stir_fried_yellow_beef_rice", () -> new BowlFoodOnlyItem(ModFoods.STIR_FRIED_YELLOW_BEEF_RICE));
        BEEF_WITH_SCRAMBLED_EGGS = register("beef_with_scrambled_eggs", () -> new BowlFoodOnlyItem(ModFoods.BEEF_WITH_SCRAMBLED_EGGS));
        BEEF_WITH_SCRAMBLED_EGGS_RICE = register("beef_with_scrambled_eggs_rice", () -> new BowlFoodOnlyItem(ModFoods.BEEF_WITH_SCRAMBLED_EGGS_RICE));
        STIR_FRIED_THREE_FRESH_VEGETABLES = register("stir_fried_three_fresh_vegetables", () -> new BowlFoodOnlyItem(ModFoods.STIR_FRIED_THREE_FRESH_VEGETABLES));
        STIR_FRIED_THREE_FRESH_VEGETABLES_RICE = register("stir_fried_three_fresh_vegetables_rice", () -> new BowlFoodOnlyItem(ModFoods.STIR_FRIED_THREE_FRESH_VEGETABLES_RICE));
        BIG_PLATE_CHICKEN = register("big_plate_chicken", () -> new BowlFoodOnlyItem(ModFoods.BIG_PLATE_CHICKEN));
        BIG_PLATE_CHICKEN_NOODLES = register("big_plate_chicken_noodles", () -> new BowlFoodOnlyItem(ModFoods.BIG_PLATE_CHICKEN_NOODLES));
        TOMATO_EGG_NOODLES = register("tomato_egg_noodles", () -> new BowlFoodOnlyItem(ModFoods.TOMATO_EGG_NOODLES));
        PORK_CHILI_NOODLES = register("pork_chili_noodles", () -> new BowlFoodOnlyItem(ModFoods.PORK_CHILI_NOODLES));
        DRY_POT_POTATOES = register("dry_pot_potatoes", () -> new BowlFoodOnlyItem(ModFoods.DRY_POT_POTATOES));
        DRY_POT_CHICKEN = register("dry_pot_chicken", () -> new BowlFoodOnlyItem(ModFoods.DRY_POT_CHICKEN));
        DRY_POT_SPARE_RIBS = register("dry_pot_spare_ribs", () -> new BowlFoodOnlyItem(ModFoods.DRY_POT_SPARE_RIBS));
        YANGZHOU_FRIED_RICE = register("yangzhou_fried_rice", () -> new BowlFoodOnlyItem(ModFoods.YANGZHOU_FRIED_RICE));
        LAMB_PILAF = register("lamb_pilaf", () -> new BowlFoodOnlyItem(ModFoods.LAMB_PILAF));
        SAUERKRAUT_BEEF_NOODLES = register("sauerkraut_beef_noodles", () -> new BowlFoodOnlyItem(ModFoods.SAUERKRAUT_BEEF_NOODLES));
        SALTED_EGG = register("salted_egg", () -> new FoodWithEffectsItem(ModFoods.SALTED_EGG));
        CENTURY_EGG = register("century_egg", () -> new FoodWithEffectsItem(ModFoods.CENTURY_EGG));
        CHINESE_SAUERKRAUT = register("chinese_sauerkraut", () -> new FoodWithEffectsItem(ModFoods.CHINESE_SAUERKRAUT));
        EGGPLANT = register("eggplant", () -> new Item(new Item.Properties().food(ModFoods.EGGPLANT)));
        EGGPLANT_SEED = register("eggplant_seed", () -> new ItemNameBlockItem(ModBlocks.EGGPLANT_CROP, new Item.Properties()));
        YELLOW_CROAKER = register("yellow_croaker", () -> new Item(new Item.Properties().food(ModFoods.YELLOW_CROAKER)));
        YELLOW_CROAKER_BUCKET = register(
                "yellow_croaker_bucket",
                () -> new MobBucketItem(ModEntities.YELLOW_CROAKER, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, new Item.Properties().stacksTo(1))
        );
        YELLOW_CROAKER_SPAWN_EGG = register(
                "yellow_croaker_spawn_egg", () -> new SpawnEggItem(ModEntities.YELLOW_CROAKER, 15651692, 11511423, new Item.Properties())
        );
        GOLDEN_APPLE_SKEWER = register("golden_apple_skewer", () -> new FruitSkewerItem(ModFoods.GOLDEN_APPLE_SKEWER));
        CANDIED_GOLDEN_APPLE_SKEWER = register(
                "candied_golden_apple_skewer", () -> new CandiedSkewerItem(
                        "candied_golden_apple_skewer",
                        ModBlocks.CANDIED_GOLDEN_APPLE_SKEWER_UPRIGHT, ModBlocks.CANDIED_GOLDEN_APPLE_SKEWER_SIDE,
                        ModFoods.CANDIED_GOLDEN_APPLE_SKEWER)
        );
        MOONCAKE = register("mooncake", () -> new MooncakeItem(ModBlocks.MOONCAKE_BLOCK, new Item.Properties().food(ModFoods.MOONCAKE)));
        RAW_BAMBOO_STEAMED_EGG = register("raw_bamboo_steamed_egg", () -> new Item(new Item.Properties()));
        BAMBOO_STEAMED_EGG = register(
                "bamboo_steamed_egg", () -> new BambooSteamedEggBlockItem(ModBlocks.BAMBOO_STEAMED_EGG, ModFoods.BAMBOO_STEAMED_EGG)
        );
        CORN_RISTRA = register("corn_ristra", () -> new BlockItem(ModBlocks.CORN_RISTRA, new Item.Properties()));
        MOONCAKE_MOLD = register("mooncake_mold", () -> new MooncakeMoldItem(new Item.Properties().stacksTo(1)));
        FIRECRACKER = register("firecracker", () -> new FirecrackerItem(new Item.Properties()));
        DIANHONG_TEA_BAG = register("dianhong_tea_bag", () -> new Item(new Item.Properties()));
        STRAW_BED = register("straw_bed", () -> new BedItem(ModBlocks.STRAW_BED, new Item.Properties().stacksTo(16)));

        // 普通方块物品
        registerBlockItem("freezer", ModBlocks.FREEZER);
        registerBlockItem("freezer_green", ModBlocks.FREEZER_GREEN);
        registerBlockItem("freezer_orange", ModBlocks.FREEZER_ORANGE);
        registerBlockItem("freezer_pink", ModBlocks.FREEZER_PINK);
        registerBlockItem("freezer_light_blue", ModBlocks.FREEZER_LIGHT_BLUE);
        registerBlockItem("freezer_yellow", ModBlocks.FREEZER_YELLOW);
        registerBlockItem("mortar", ModBlocks.MORTAR);
        registerBlockItem("pickle_jar", ModBlocks.PICKLE_JAR);
        registerBlockItem("bowl_stack", ModBlocks.BOWL_STACK);
        registerBlockItem("fu_character", ModBlocks.FU_CHARACTER);
        registerBlockItem("couplet", ModBlocks.COUPLET);
        registerBlockItem("horizontal_scroll", ModBlocks.HORIZONTAL_SCROLL);
        // 月饼和盐沿用已有物品。
        registerBlockItem("kongming_lantern", ModBlocks.KONGMING_LANTERN);
    }

    private static Item registerBlockItem(String name, Block block) {
        return register(name, () -> new BlockItem(block, new Item.Properties()));
    }

    private static Item register(String name, Supplier<Item> supplier) {
        return Registry.register(BuiltInRegistries.ITEM, KaleidoscopeChineseFood.id(name), supplier.get());
    }
}
