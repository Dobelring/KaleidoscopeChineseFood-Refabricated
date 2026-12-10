package com.bmt.kaleidoscope_chinesefood.block.dispenser;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.entity.KongmingLanternEntity;
import com.bmt.kaleidoscope_chinesefood.init.ModEntities;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;

public final class KongmingLanternDispenseBehavior implements DispenseBehavior {
    public static final ResourceKey<List<DispenseBehavior>> KEY =
            ResourceKey.create(Registries.DISPENSE_BEHAVIOR, KaleidoscopeChineseFood.id("kongming_lantern"));
    private static final MapCodec<KongmingLanternDispenseBehavior> CODEC =
            MapCodec.unit(new KongmingLanternDispenseBehavior());

    private KongmingLanternDispenseBehavior() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, KEY.identifier(), CODEC);
    }

    @Override
    public DispenseResult execute(BlockSource source, ItemStack stack) {
        ServerLevel level = source.level();
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos pos = source.pos().relative(facing);
        KongmingLanternEntity lantern = ModEntities.KONGMING_LANTERN.create(level, EntitySpawnReason.DISPENSER);
        if (lantern == null) {
            return DispenseResult.stoppingFailure();
        }
        lantern.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        lantern.setDeltaMovement(facing.getStepX() * 0.3, 0.1, facing.getStepZ() * 0.3);
        if (!level.addFreshEntity(lantern)) {
            return DispenseResult.stoppingFailure();
        }
        level.levelEvent(null, LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
        stack.shrink(1);
        return DispenseResult.success(stack);
    }

    @Override
    public MapCodec<KongmingLanternDispenseBehavior> codec() {
        return CODEC;
    }
}
