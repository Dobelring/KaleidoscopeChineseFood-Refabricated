package com.bmt.kaleidoscope_chinesefood.effect;

import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.RiceCropBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteOneByTwoBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;

public final class HarvestEffect extends MobEffect {
    // 另一部分随邻接更新掉落时，原版不再传递破坏者。只在本次移除期间匹配目标方块。
    public record OtherPart(Player player, BlockPos pos, Block block) {}
    public static final ScopedValue<OtherPart> OTHER_PART = ScopedValue.newInstance();

    public HarvestEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE2AE3D);
    }

    public static @Nullable OtherPart otherPart(Player player, BlockPos pos, BlockState state) {
        BlockPos target;
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            target = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos.above();
        } else if (state.getBlock() instanceof AbstractBedBlock) {
            target = pos.relative(AbstractBedBlock.getConnectedDirection(state));
        } else if (state.getBlock() instanceof RiceCropBlock) {
            target = pos.below(state.getValue(RiceCropBlock.LOCATION));
        } else if (state.getBlock() instanceof FoodBiteOneByTwoBlock && state.getValue(FoodBiteOneByTwoBlock.POSITION) == FoodBiteOneByTwoBlock.LEFT) {
            target = pos.relative(state.getValue(FoodBiteOneByTwoBlock.FACING).getCounterClockWise());
        } else {
            return null;
        }
        return target.equals(pos) ? null : new OtherPart(player, target, state.getBlock());
    }

    public static @Nullable Player collector(@Nullable Entity breaker, Level level, BlockPos pos, BlockState state) {
        if (breaker instanceof Player player && canCollect(player)) return player;
        if (breaker != null || !OTHER_PART.isBound()) return null;
        var part = OTHER_PART.get();
        return part.player().level() == level && part.pos().equals(pos) && state.is(part.block()) ? part.player() : null;
    }

    public static boolean canCollect(@Nullable Entity entity) {
        return entity instanceof Player player && player.level() instanceof ServerLevel level
                && player.hasEffect(ModEffects.HARVEST) && level.getGameRules().get(GameRules.BLOCK_DROPS);
    }

    public static void dropOrCollect(Level level, BlockPos pos, @Nullable Player player, ItemStack stack) {
        if (player == null || !canCollect(player) || !collect(player, stack)) Block.popResource(level, pos, stack);
    }

    public static boolean collect(Player player, ItemStack stack) {
        var inventory = player.getInventory();
        // 创造模式的背包满时，原版会直接清空传入的物品栈。
        if (player.hasInfiniteMaterials() && inventory.getFreeSlot() < 0 && inventory.getSlotWithRemainingSpace(stack) < 0) {
            return false;
        }
        // 部分装入时，原物品栈保留剩余数量，交给原掉落逻辑处理。
        inventory.add(stack);
        return stack.isEmpty();
    }
}
