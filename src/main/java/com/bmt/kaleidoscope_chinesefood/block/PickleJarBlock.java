package com.bmt.kaleidoscope_chinesefood.block;

import com.bmt.kaleidoscope_chinesefood.api.blockentity.IPickleJar;
import com.bmt.kaleidoscope_chinesefood.block.entity.PickleJarBlockEntity;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class PickleJarBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
   public static final BooleanProperty OPEN = BooleanProperty.create("open");
   public static final BooleanProperty FERMENTING = BooleanProperty.create("fermenting");
   public static final BooleanProperty DONE = BooleanProperty.create("done");
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape JAR_BODY = Block.box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0);
   private static final VoxelShape JAR_TOP = Block.box(5.0, 10.0, 5.0, 11.0, 13.0, 11.0);
   private static final VoxelShape SHAPE = Shapes.or(JAR_BODY, JAR_TOP);
   private static final MapCodec<PickleJarBlock> CODEC = simpleCodec(PickleJarBlock::new);

   public PickleJarBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(OPEN, false)).setValue(FERMENTING, false))
               .setValue(DONE, false))
            .setValue(WATERLOGGED, false)
      );
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      } else {
         IPickleJar jar = this.getPickleJar(level, pos);
         if (jar == null) {
            return InteractionResult.PASS;
         } else if ((Boolean)state.getValue(FERMENTING)) {
            int remainingSeconds = Math.max(0, (jar.getMaxProgress() - jar.getProgress()) / 20);
            player.sendOverlayMessage(Component.translatable("message.kaleidoscope_chinesefood.fermenting_remaining", new Object[]{remainingSeconds}));
            return InteractionResult.CONSUME;
         } else if (player.isShiftKeyDown()) {
            boolean isOpen = (Boolean)state.getValue(OPEN);
            if (isOpen) {
               boolean hasValidRecipe = jar.tryStartFermenting(level);
               BlockState newState = (BlockState)((BlockState)((BlockState)state.setValue(OPEN, false)).setValue(FERMENTING, hasValidRecipe))
                  .setValue(DONE, false);
               level.setBlock(pos, newState, 3);
               if (hasValidRecipe) {
                  player.sendOverlayMessage(Component.translatable("message.kaleidoscope_chinesefood.start_fermenting"));
               }
            } else {
               jar.resetProgress();
               BlockState newState = (BlockState)((BlockState)((BlockState)state.setValue(OPEN, true)).setValue(FERMENTING, false)).setValue(DONE, false);
               level.setBlock(pos, newState, 3);
            }

            level.playSound(null, pos, isOpen ? SoundEvents.DECORATED_POT_PLACE : SoundEvents.DECORATED_POT_HIT, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.CONSUME;
         } else if ((Boolean)state.getValue(OPEN)) {
            // 1.2.0.3:空手入口——只做无容器产物的空手取出(手持物品走 useItemOn)
            boolean extracted = jar.extractItem(player, ItemStack.EMPTY);
            if (extracted) {
               level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 1.1F);
            }
            return InteractionResult.CONSUME;
         } else {
            return InteractionResult.PASS;
         }
      }
   }

   /** 1.2.0.3:手持物品入口(26.x 拆分 useItemOn/useWithoutItem——手持右键走本方法,缺失会导致无法放入原料/容器物品)。 */
   protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      }
      IPickleJar jar = this.getPickleJar(level, pos);
      if (jar == null) {
         return InteractionResult.PASS;
      }
      if ((Boolean)state.getValue(FERMENTING)) {
         int remainingSeconds = Math.max(0, (jar.getMaxProgress() - jar.getProgress()) / 20);
         player.sendOverlayMessage(Component.translatable("message.kaleidoscope_chinesefood.fermenting_remaining", new Object[]{remainingSeconds}));
         return InteractionResult.CONSUME;
      }
      if (player.isShiftKeyDown()) {
         boolean isOpen = (Boolean)state.getValue(OPEN);
         if (isOpen) {
            boolean hasValidRecipe = jar.tryStartFermenting(level);
            BlockState newState = (BlockState)((BlockState)((BlockState)state.setValue(OPEN, false)).setValue(FERMENTING, hasValidRecipe))
               .setValue(DONE, false);
            level.setBlock(pos, newState, 3);
            if (hasValidRecipe) {
               player.sendOverlayMessage(Component.translatable("message.kaleidoscope_chinesefood.start_fermenting"));
            }
         } else {
            jar.resetProgress();
            BlockState newState = (BlockState)((BlockState)((BlockState)state.setValue(OPEN, true)).setValue(FERMENTING, false)).setValue(DONE, false);
            level.setBlock(pos, newState, 3);
         }
         level.playSound(null, pos, isOpen ? SoundEvents.DECORATED_POT_PLACE : SoundEvents.DECORATED_POT_HIT, SoundSource.BLOCKS, 1.0F, 1.0F);
         return InteractionResult.CONSUME;
      }
      if ((Boolean)state.getValue(OPEN)) {
         boolean extracted = jar.extractItem(player, held);
         boolean inserted = !extracted && !held.isEmpty() && jar.insertItem(held, player);
         if (extracted) {
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 1.1F);
         } else if (inserted) {
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 1.1F);
         }
         return InteractionResult.CONSUME;
      }
      return InteractionResult.PASS;
   }

   @Nullable
   private IPickleJar getPickleJar(Level level, BlockPos pos) {
      BlockEntity be = level.getBlockEntity(pos);
      return be instanceof IPickleJar ? (IPickleJar)be : null;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new PickleJarBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(type, ModBlockEntities.PICKLE_JAR, PickleJarBlockEntity::tick);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{OPEN, FERMENTING, DONE, WATERLOGGED});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
      return (BlockState)this.defaultBlockState().setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(
      BlockState state,
      LevelReader level,
      ScheduledTickAccess tickAccess,
      BlockPos pos,
      Direction direction,
      BlockPos neighborPos,
      BlockState neighborState,
      RandomSource random
   ) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   /** 比较器输出 = 罐内非空槽位数（0-4） */
   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
      if (level.getBlockEntity(pos) instanceof PickleJarBlockEntity be) {
         int count = 0;

         for (int i = 0; i < 4; i++) {
            if (!be.inventory.getStackInSlot(i).isEmpty()) {
               count++;
            }
         }

         return count;
      } else {
         return 0;
      }
   }

   public boolean canBeReplaced(BlockState state, Fluid fluid) {
      return !(Boolean)state.getValue(WATERLOGGED) && fluid == Fluids.WATER;
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }
}
