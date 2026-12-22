package com.bmt.kaleidoscope_chinesefood.block;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class GoldenApplePlatterBlock extends Block {
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 4);
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 7, 15);

    public GoldenApplePlatterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SERVINGS, 4));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING, SERVINGS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        int count = state.getValue(SERVINGS);
        if (count < 4 && ItemStack.isSameItemSameComponents(held, Items.GOLDEN_APPLE.getDefaultInstance())) {
            if (!level.isClientSide() && level.setBlockAndUpdate(pos, state.setValue(SERVINGS, count + 1))) {
                held.consume(1, player);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1, 1);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        int count = state.getValue(SERVINGS);
        if (count == 0) {
            level.destroyBlock(pos, true, player);
        } else if (level.setBlockAndUpdate(pos, state.setValue(SERVINGS, count - 1))) {
            ItemStack apple = new ItemStack(Items.GOLDEN_APPLE);
            if (player.getMainHandItem().isEmpty()) {
                player.getInventory().placeItemBackInInventory(apple);
            } else {
                popResourceFromFace(level, pos, Direction.UP, apple);
            }
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1, 1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = new ArrayList<>(super.getDrops(state, builder));
        int count = state.getValue(SERVINGS);
        if (count > 0) {
            drops.add(new ItemStack(Items.GOLDEN_APPLE, count));
        }
        return drops;
    }
}
