package com.bmt.kaleidoscope_chinesefood.block.entity;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.block.BowlStackBlock;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.util.SimpleItemHandler;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class BowlStackBlockEntity extends BlockEntity implements Container {
    public static final int MAX_BOWL_COUNT = 3;
    // 1.2.0:新增拉碗黑名单方块 tag(排除合成炉等),且任意容器(含漏斗)都可拉
    public static final TagKey<Block> PULL_BLACKLIST = TagKey.create(Registries.BLOCK, KaleidoscopeChineseFood.id("bowl_stack_pull_blacklist"));
    private static final int AUTO_PULL_INTERVAL = 10;
    private int pullCooldown = 0;
    private boolean shouldCheckBelow = true;
    private final SimpleItemHandler itemHandler = new SimpleItemHandler(1) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return stack.is(Items.BOWL);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 3;
        }

        @Override
        protected void onContentsChanged(int slot) {
            BowlStackBlockEntity.this.setChanged();
        }
    };

    private final Storage<ItemVariant> itemStorage = this.itemHandler.createStorage();

    public Storage<ItemVariant> getItemStorage() {
        return this.itemStorage;
    }

    public BowlStackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOWL_STACK, pos, state);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        BlockState state = this.getBlockState();
        if (this.level == null || this.level.isClientSide || !state.hasProperty(BowlStackBlock.BOWL_COUNT)) {
            return;
        }
        int visibleCount = Math.min(this.getBowlCount(), MAX_BOWL_COUNT);
        if (state.getValue(BowlStackBlock.BOWL_COUNT) != visibleCount) {
            this.level.setBlock(this.worldPosition, state.setValue(BowlStackBlock.BOWL_COUNT, visibleCount), 3);
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, BowlStackBlockEntity be) {
        if (!level.isClientSide) {
            if (be.shouldCheckBelow) {
                if (be.pullCooldown > 0) {
                    be.pullCooldown--;
                } else {
                    be.pullCooldown = AUTO_PULL_INTERVAL;
                    be.tryPullBowlFromBelow();
                }
            }
        }
    }

    public void onBelowChanged() {
        this.shouldCheckBelow = true;
        this.pullCooldown = 0;
    }

    private void tryPullBowlFromBelow() {
        BlockPos below = this.worldPosition.below();
        if (this.level.getBlockState(below).is(PULL_BLACKLIST)) {
            this.shouldCheckBelow = false;
            return;
        }
        Storage<ItemVariant> source = ItemStorage.SIDED.find(this.level, below, Direction.UP);
        if (source == null) {
            this.shouldCheckBelow = false;
            return;
        }
        if (this.getBowlCount() >= MAX_BOWL_COUNT) {
            return;
        }
        for (StorageView<ItemVariant> view : source) {
            ItemVariant variant = view.getResource();
            if (!variant.isOf(Items.BOWL)) {
                continue;
            }
            try (Transaction transaction = Transaction.openOuter()) {
                if (view.extract(variant, 1, transaction) == 1 && this.itemStorage.insert(variant, 1, transaction) == 1) {
                    transaction.commit();
                    return;
                }
            }
        }
    }

    public void initializeFromBlockState(BlockState state) {
        int count = state.getValue(BowlStackBlock.BOWL_COUNT);
        this.itemHandler.setStackInSlot(0, new ItemStack(Items.BOWL, count));
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        this.pullCooldown = tag.getInt("PullCooldown");
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, @NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", this.itemHandler.serializeNBT(registries));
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

    // ----- Container delegation (enables hopper interaction) -----
    @Override
    public int getContainerSize() {
        return this.itemHandler.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.itemHandler.isEmpty();
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return this.itemHandler.getItem(slot);
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        return this.itemHandler.removeItem(slot, amount);
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return this.itemHandler.removeItemNoUpdate(slot);
    }

    @Override
    public int getMaxStackSize() {
        return MAX_BOWL_COUNT;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return this.itemHandler.isItemValid(slot, stack)
                && stack.getCount() <= this.getMaxStackSize(stack) - this.getItem(slot).getCount();
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        this.itemHandler.setItem(slot, stack);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.itemHandler.stillValid(player);
    }

    @Override
    public void clearContent() {
        this.itemHandler.clearContent();
    }
}
