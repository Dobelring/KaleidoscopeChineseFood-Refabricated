package com.bmt.kaleidoscope_chinesefood.init;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.block.entity.BowlStackBlockEntity;
import com.bmt.kaleidoscope_chinesefood.block.entity.CoupletBlockEntity;
import com.bmt.kaleidoscope_chinesefood.block.entity.EnchantedPlateBlockEntity;
import com.bmt.kaleidoscope_chinesefood.block.entity.FirecrackerBlockEntity;
import com.bmt.kaleidoscope_chinesefood.block.entity.FreezerBlockEntity;
import com.bmt.kaleidoscope_chinesefood.block.entity.HorizontalScrollBlockEntity;
import com.bmt.kaleidoscope_chinesefood.block.entity.PickleJarBlockEntity;
import com.bmt.kaleidoscope_chinesefood.block.entity.MortarBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {
    public static BlockEntityType<FreezerBlockEntity> FREEZER;
    public static BlockEntityType<MortarBlockEntity> MORTAR;
    public static BlockEntityType<PickleJarBlockEntity> PICKLE_JAR;
    public static BlockEntityType<BowlStackBlockEntity> BOWL_STACK;
    public static BlockEntityType<FirecrackerBlockEntity> FIRECRACKER;
    public static BlockEntityType<CoupletBlockEntity> COUPLET_BLOCK_ENTITY;
    public static BlockEntityType<HorizontalScrollBlockEntity> HORIZONTAL_BANNER;
    public static BlockEntityType<EnchantedPlateBlockEntity> ENCHANTED_PLATE;

    public static void register() {
        FREEZER = register("freezer", FabricBlockEntityTypeBuilder.create(FreezerBlockEntity::new, ModBlocks.FREEZER, ModBlocks.FREEZER_GREEN, ModBlocks.FREEZER_ORANGE, ModBlocks.FREEZER_PINK, ModBlocks.FREEZER_LIGHT_BLUE, ModBlocks.FREEZER_YELLOW));
        MORTAR = register("mortar", FabricBlockEntityTypeBuilder.create(MortarBlockEntity::new, ModBlocks.MORTAR));
        PICKLE_JAR = register("pickle_jar", FabricBlockEntityTypeBuilder.create(PickleJarBlockEntity::new, ModBlocks.PICKLE_JAR));
        BOWL_STACK = register("bowl_stack", FabricBlockEntityTypeBuilder.create(BowlStackBlockEntity::new, ModBlocks.BOWL_STACK));
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemStorage(), PICKLE_JAR);
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.getItemStorage(), BOWL_STACK);
        FIRECRACKER = register("firecracker", FabricBlockEntityTypeBuilder.create(FirecrackerBlockEntity::new, ModBlocks.FIRECRACKER));
        COUPLET_BLOCK_ENTITY = register("couplet", FabricBlockEntityTypeBuilder.create(CoupletBlockEntity::new, ModBlocks.COUPLET));
        HORIZONTAL_BANNER = register("horizontal_scroll", FabricBlockEntityTypeBuilder.create(HorizontalScrollBlockEntity::new, ModBlocks.HORIZONTAL_BANNER));
    }

    /** 须在 {@link ModPlateRegistry#init()} 注册拼盘方块后调用。 */
    public static void registerEnchantedPlate() {
        if (ENCHANTED_PLATE != null) {
            return;
        }
        Block plate = BuiltInRegistries.BLOCK.getValue(ModPlateRegistry.ENCHANTED_GOLDEN_APPLE_PLATTER);
        ENCHANTED_PLATE = register("enchanted_plate", FabricBlockEntityTypeBuilder.create(EnchantedPlateBlockEntity::new, plate));
    }

    private static <T extends BlockEntity> BlockEntityType<T> register(String name, FabricBlockEntityTypeBuilder<T> builder) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, KaleidoscopeChineseFood.id(name), builder.build());
    }
}
