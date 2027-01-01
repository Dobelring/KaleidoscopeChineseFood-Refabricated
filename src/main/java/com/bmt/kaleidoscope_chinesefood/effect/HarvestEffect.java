package com.bmt.kaleidoscope_chinesefood.effect;

import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.RiceCropBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteOneByTwoBlock;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.Nullable;

public final class HarvestEffect extends MobEffect {
    // 另一部分随邻接更新掉落时，原版不再传递破坏者。只在本次移除期间匹配目标方块。
    public record OtherPart(Player player, BlockPos pos, Block block) {}
    private static final ThreadLocal<OtherPart> OTHER_PART = new ThreadLocal<>();

    public static <T> T withOtherPart(OtherPart part, Supplier<T> action) {
        var previous = OTHER_PART.get();
        OTHER_PART.set(part);
        try {
            return action.get();
        } finally {
            if (previous == null) OTHER_PART.remove();
            else OTHER_PART.set(previous);
        }
    }

    public HarvestEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE2AE3D);
    }

    public static @Nullable OtherPart otherPart(Player player, BlockPos pos, BlockState state) {
        BlockPos target;
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            target = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos.above();
        } else if (state.getBlock() instanceof BedBlock) {
            target = pos.relative(BedBlock.getConnectedDirection(state));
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
        var part = OTHER_PART.get();
        if (breaker != null || part == null) return null;
        return part.player().level() == level && part.pos().equals(pos) && state.is(part.block()) ? part.player() : null;
    }

    public static boolean canCollect(@Nullable Entity entity) {
        return entity instanceof Player player && player.level() instanceof ServerLevel level
                && player.hasEffect(ModEffects.HARVEST) && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS);
    }

    public static void dropOrCollect(Level level, BlockPos pos, @Nullable Player player, ItemStack stack) {
        if (player == null || !canCollect(player) || !collect(player, stack)) Block.popResource(level, pos, stack);
    }

    public static boolean collect(Player player, ItemStack stack) {
        var inventory = player.getInventory();
        // 创造模式的背包满时，原版会直接清空传入的物品栈。
        if (player.getAbilities().instabuild && inventory.getFreeSlot() < 0 && inventory.getSlotWithRemainingSpace(stack) < 0) {
            return false;
        }
        // 部分装入时，原物品栈保留剩余数量，交给原掉落逻辑处理。
        inventory.add(stack);
        return stack.isEmpty();
    }
}
