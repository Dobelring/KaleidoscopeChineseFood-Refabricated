package com.bmt.kaleidoscope_chinesefood.block.entity;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.block.BowlStackBlock;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.util.forge.ItemStackHandler;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("UnstableApiUsage")
public class BowlStackBlockEntity extends BlockEntity {
    public static final TagKey<Block> PULL_BLACKLIST = TagKey.create(Registries.BLOCK, KaleidoscopeChineseFood.id("bowl_stack_pull_blacklist"));
    public static final int MAX_BOWL_COUNT = 3;
    private static final int AUTO_PULL_INTERVAL = 10;
    private int pullCooldown = 0;
    private boolean shouldCheckBelow = true;
    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return stack.is(Items.BOWL);
        }

        public int getSlotLimit(int slot) {
            return 3;
        }

        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);
            BowlStackBlockEntity.this.setChanged();
            if (BowlStackBlockEntity.this.level != null && !BowlStackBlockEntity.this.level.isClientSide) {
                BlockState currentState = BowlStackBlockEntity.this.level.getBlockState(BowlStackBlockEntity.this.worldPosition);
                int newCount = this.getStackInSlot(0).getCount();
                int currentCount = (Integer)currentState.getValue(BowlStackBlock.BOWL_COUNT);
                if (newCount != currentCount) {
                    BowlStackBlockEntity.this.level
                        .setBlock(BowlStackBlockEntity.this.worldPosition, (BlockState)currentState.setValue(BowlStackBlock.BOWL_COUNT, newCount), 3);
                }
            }
        }
    };

    private final Storage<ItemVariant> itemStorage = ModBlockEntities.createItemStorage(this.itemHandler);

    public Storage<ItemVariant> getItemStorage() {
        return this.itemStorage;
    }

    public BowlStackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOWL_STACK, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, BowlStackBlockEntity be) {
        if (!level.isClientSide) {
            if (be.shouldCheckBelow) {
                if (be.pullCooldown > 0) {
                    be.pullCooldown--;
                } else {
                    be.pullCooldown = AUTO_PULL_INTERVAL;
                    if (!be.hasContainerBelow()) {
                        be.shouldCheckBelow = false;
                    } else {
                        be.tryPullBowlFromBelow();
                    }
                }
            }
        }
    }

    public void onBelowChanged() {
        this.shouldCheckBelow = true;
        this.pullCooldown = 0;
    }

    private boolean hasContainerBelow() {
        BlockPos below = this.worldPosition.below();
        return !this.level.getBlockState(below).is(PULL_BLACKLIST)
                && ItemStorage.SIDED.find(this.level, below, Direction.UP) != null;
    }

    private void tryPullBowlFromBelow() {
        BlockPos below = this.worldPosition.below();
        if (this.getBowlCount() < MAX_BOWL_COUNT && !this.level.getBlockState(below).is(PULL_BLACKLIST)) {
            this.pullBowlFromStorage(ItemStorage.SIDED.find(this.level, below, Direction.UP));
        }
    }

    private void pullBowlFromStorage(@Nullable Storage<ItemVariant> storage) {
        if (storage == null) {
            return;
        }

        for (StorageView<ItemVariant> view : storage) {
            ItemVariant resource = view.getResource();
            if (!resource.isOf(Items.BOWL) || view.getAmount() < 1) {
                continue;
            }


            try (Transaction transaction = Transaction.openOuter()) {
                if (view.extract(resource, 1, transaction) == 1 && this.itemStorage.insert(resource, 1, transaction) == 1) {
                    transaction.commit();
                    break;
                }
            }
        }
    }

    public ItemStackHandler getItemHandler() {
        return this.itemHandler;
    }

    public void initializeFromBlockState(BlockState state) {
        int count = (Integer)state.getValue(BowlStackBlock.BOWL_COUNT);
        this.itemHandler.setStackInSlot(0, new ItemStack(Items.BOWL, count));
    }

    public void load(CompoundTag tag) {
        super.load(tag);
        this.itemHandler.deserializeNBT(tag.getCompound("Inventory"));
        this.pullCooldown = tag.getInt("PullCooldown");
    }

    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", this.itemHandler.serializeNBT());
        tag.putInt("PullCooldown", this.pullCooldown);
    }

    public int getBowlCount() {
        return this.itemHandler.getStackInSlot(0).getCount();
    }

    public boolean addBowl() {
        return this.itemHandler.insertItem(0, new ItemStack(Items.BOWL), false).isEmpty();
    }

    public ItemStack removeBowl() {
        return this.itemHandler.extractItem(0, 1, false);
    }
}
