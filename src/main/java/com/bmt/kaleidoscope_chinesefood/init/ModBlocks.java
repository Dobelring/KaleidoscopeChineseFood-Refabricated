package com.bmt.kaleidoscope_chinesefood.init;

import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.CandiedSkewerBlock;
import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.block.BowlStackBlock;
import com.bmt.kaleidoscope_chinesefood.block.CoupletBlock;
import com.bmt.kaleidoscope_chinesefood.block.FirecrackerBlock;
import com.bmt.kaleidoscope_chinesefood.block.FreezerBlock;
import com.bmt.kaleidoscope_chinesefood.block.FuCharacterBlock;
import com.bmt.kaleidoscope_chinesefood.block.HorizontalScrollBlock;
import com.bmt.kaleidoscope_chinesefood.block.KongmingLanternBlock;
import com.bmt.kaleidoscope_chinesefood.block.MooncakeBlock;
import com.bmt.kaleidoscope_chinesefood.block.MortarBlock;
import com.bmt.kaleidoscope_chinesefood.block.PickleJarBlock;
import com.bmt.kaleidoscope_chinesefood.block.StrawBedBlock;
import com.bmt.kaleidoscope_chinesefood.block.SaltBlock;
import com.bmt.kaleidoscope_chinesefood.block.crop.EggplantCropBlock;
import com.bmt.kaleidoscope_chinesefood.block.misc.CornBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.StackableFoodBlock;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;

public class ModBlocks {
    public static CornBlock CORN_RISTRA;
    public static FreezerBlock FREEZER;
    public static FreezerBlock FREEZER_GREEN;
    public static FreezerBlock FREEZER_ORANGE;
    public static FreezerBlock FREEZER_PINK;
    public static FreezerBlock FREEZER_LIGHT_BLUE;
    public static FreezerBlock FREEZER_YELLOW;
    public static MortarBlock MORTAR;
    public static PickleJarBlock PICKLE_JAR;
    public static BowlStackBlock BOWL_STACK;
    public static SaltBlock SALT_BLOCK;
    public static FirecrackerBlock FIRECRACKER;
    public static FuCharacterBlock FU_CHARACTER;
    public static CoupletBlock COUPLET;
    public static HorizontalScrollBlock HORIZONTAL_BANNER;
    public static Block CANDIED_GOLDEN_APPLE_SKEWER_UPRIGHT;
    public static Block CANDIED_GOLDEN_APPLE_SKEWER_SIDE;
    public static MooncakeBlock MOONCAKE_BLOCK;
    public static KongmingLanternBlock KONGMING_LANTERN;
    public static StrawBedBlock STRAW_BED;
    public static EggplantCropBlock EGGPLANT_CROP;
    public static Block BAMBOO_STEAMED_EGG;

    public static void register() {
        CORN_RISTRA = register(
                "corn_ristra",
                p -> new CornBlock(
                        p.mapColor(MapColor.COLOR_YELLOW).noCollision().instabreak().sound(SoundType.GRASS)
                                .pushReaction(PushReaction.DESTROY)
                )
        );
        FREEZER = registerFreezer("freezer");
        FREEZER_GREEN = registerFreezer("freezer_green");
        FREEZER_ORANGE = registerFreezer("freezer_orange");
        FREEZER_PINK = registerFreezer("freezer_pink");
        FREEZER_LIGHT_BLUE = registerFreezer("freezer_light_blue");
        FREEZER_YELLOW = registerFreezer("freezer_yellow");
        MORTAR = register("mortar", p -> new MortarBlock(p.mapColor(MapColor.TERRACOTTA_RED)
                .strength(1.0F, 3.0F).sound(SoundType.DECORATED_POT).noOcclusion().pushReaction(PushReaction.BLOCK)));
        PICKLE_JAR = register(
                "pickle_jar",
                p -> new PickleJarBlock(p.mapColor(MapColor.TERRACOTTA_RED).strength(1.5F, 3.0F).sound(SoundType.DECORATED_POT).noOcclusion())
        );
        BOWL_STACK = register(
                "bowl_stack", p -> new BowlStackBlock(p.mapColor(MapColor.WOOD).strength(1.0F, 3.0F).sound(SoundType.WOOD).noOcclusion())
        );
        SALT_BLOCK = register(
                "salt", p -> new SaltBlock(p.mapColor(MapColor.TERRACOTTA_WHITE).strength(0.1F).noOcclusion().sound(SoundType.GLASS))
        );
        FIRECRACKER = register(
                "firecracker", p -> new FirecrackerBlock(p.mapColor(MapColor.FIRE).strength(0.1F).sound(SoundType.CANDLE).noOcclusion())
        );
        FU_CHARACTER = register(
                "fu_character", p -> new FuCharacterBlock(p.mapColor(MapColor.FIRE).strength(0.0F).noOcclusion().sound(SoundType.WOOL))
        );
        COUPLET = register(
                "couplet", p -> new CoupletBlock(p.mapColor(MapColor.FIRE).strength(0.0F).noOcclusion().sound(SoundType.WOOL))
        );
        HORIZONTAL_BANNER = register(
                "horizontal_scroll", p -> new HorizontalScrollBlock(p.mapColor(MapColor.FIRE).strength(0.0F).noOcclusion().sound(SoundType.WOOL))
        );
        CANDIED_GOLDEN_APPLE_SKEWER_UPRIGHT = register(
                "candied_golden_apple_skewer_upright",
                p -> new CandiedSkewerBlock(p, 5, () -> ModItems.CANDIED_GOLDEN_APPLE_SKEWER, 0, true)
        );
        CANDIED_GOLDEN_APPLE_SKEWER_SIDE = register(
                "candied_golden_apple_skewer_side",
                p -> new CandiedSkewerBlock(p, 4, () -> ModItems.CANDIED_GOLDEN_APPLE_SKEWER, 0, false)
        );
        MOONCAKE_BLOCK = register(
                "mooncake", p -> new MooncakeBlock(p.mapColor(MapColor.WOOD).strength(0.1F).noOcclusion().sound(SoundType.WOOD))
        );
        KONGMING_LANTERN = register(
                "kongming_lantern", p -> new KongmingLanternBlock(p.mapColor(MapColor.FIRE).strength(0.1F, 0.8F).noOcclusion().sound(SoundType.WOOL))
        );
        STRAW_BED = register(
                "straw_bed",
                p -> new StrawBedBlock(p.mapColor(MapColor.COLOR_YELLOW).strength(0.2F).sound(SoundType.GRASS).noOcclusion().ignitedByLava().bounceRestitution(0.75F))
        );
        // 作物不能阻挡下方的耕地。
        EGGPLANT_CROP = register(
                "eggplant_crop",
                p -> new EggplantCropBlock(
                        p.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak()
                                .sound(SoundType.CROP).pushReaction(PushReaction.DESTROY),
                        () -> ModItems.EGGPLANT,
                        () -> ModItems.EGGPLANT_SEED
                )
        );
        // 竹筒蒸蛋由厨房代为注册，最多堆叠四份。
        BAMBOO_STEAMED_EGG = register(
                "bamboo_steamed_egg",
                p -> StackableFoodBlock.create(p)
                        .maxCount(4)
                        .item(() -> ModItems.BAMBOO_STEAMED_EGG)
                        .shapes(
                                Block.box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0),
                                Shapes.or(Block.box(7.0, 0.0, 1.0, 15.0, 8.0, 9.0), Block.box(1.0, 0.0, 7.0, 9.0, 8.0, 15.0)),
                                Shapes.or(Block.box(0.0, 0.0, 6.0, 16.0, 8.0, 15.0), Block.box(4.0, 0.0, 0.0, 12.0, 8.0, 15.0)),
                                Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
                        )
                        .build()
        );
    }

    private static FreezerBlock registerFreezer(String name) {
        return register(
                name,
                p -> new FreezerBlock(
                        p.mapColor(MapColor.METAL).strength(5.0F, 1200.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()
                )
        );
    }

    private static <T extends Block> T register(String name, Function<Properties, T> factory) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, KaleidoscopeChineseFood.id(name));
        T block = factory.apply(Properties.of().setId(key));
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }
}
