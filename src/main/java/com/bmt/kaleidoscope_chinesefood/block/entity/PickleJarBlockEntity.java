package com.bmt.kaleidoscope_chinesefood.block.entity;

import com.bmt.kaleidoscope_chinesefood.crafting.PickleJarInput;
import com.bmt.kaleidoscope_chinesefood.crafting.PickleJarRecipe;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import java.util.Optional;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.world.Containers;
import com.bmt.kaleidoscope_chinesefood.api.blockentity.IPickleJar;
import com.bmt.kaleidoscope_chinesefood.block.PickleJarBlock;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.util.SimpleItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class PickleJarBlockEntity extends BlockEntity implements IPickleJar, Container {
    public static final int SLOT_LIMIT = 4;
    public static final int TOTAL_SLOTS = 4;
    private boolean hasValidRecipe = false;
    // 区块加载（setBlockEntity→clearRemoved）期间对世界的同步 getChunk 可能永久阻塞（watchdog 死锁），
    // clearRemoved 只打标记，延迟到下一个 tick 再查配方
    private boolean pendingRecipeCheck = false;

    public final SimpleItemHandler inventory = new SimpleItemHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            PickleJarBlockEntity.this.setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            BlockState state = PickleJarBlockEntity.this.getBlockState();
            return !state.getValue(PickleJarBlock.FERMENTING);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 4;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return locked() ? ItemStack.EMPTY : super.extractItem(slot, amount, simulate);
        }
    };
    private final Storage<ItemVariant> storage = inventory.createStorage();

    public Storage<ItemVariant> getItemStorage() {
        return storage;
    }

    private boolean locked() {
        return getBlockState().getValue(PickleJarBlock.FERMENTING);
    }

    // 原版漏斗合并堆叠时仅调用 setChanged。等整次转移提交后再启动发酵。
    @Override
    public void setChanged() {
        super.setChanged();
        if (level instanceof ServerLevel && !isRemoved()) {
            pendingRecipeCheck = true;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private int progress = 0;
    private int maxProgress = 0;

    public PickleJarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PICKLE_JAR, pos, state);
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        // clearRemoved 在区块加载（setBlockEntity）期间被调用，此时对世界的任何同步 getChunk
        // 都可能永久阻塞（watchdog 死锁崩溃），因此只打标记，延迟到下一个 tick 再查配方
        if (this.level != null && !this.level.isClientSide()) {
            this.pendingRecipeCheck = true;
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PickleJarBlockEntity be) {
        if (!level.isClientSide()) {
            if (be.pendingRecipeCheck) {
                be.pendingRecipeCheck = false;
                for (int slot = 0; slot < TOTAL_SLOTS; slot++) {
                    ItemStack stack = be.getItem(slot);
                    int excess = stack.getCount() - be.getMaxStackSize(stack);
                    if (excess > 0) {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack.split(excess));
                        be.setChanged();
                    }
                }
                be.checkForValidRecipeAndTryStartFermenting();
            }
            if (!state.getValue(PickleJarBlock.OPEN) && state.getValue(PickleJarBlock.FERMENTING)) {
                be.progress++;
                if (be.progress >= be.maxProgress) {
                    be.finishFermenting(state, level, pos);
                    return;
                }

                if (be.progress % 20 == 0) {
                    setChanged(level, pos, state);
                    level.sendBlockUpdated(pos, state, state, 3);
                }
            }
        }
    }

    public void checkForValidRecipe() {
        if (this.level != null && !this.level.isClientSide()) {
            boolean oldHasValidRecipe = this.hasValidRecipe;
            this.hasValidRecipe = this.getCurrentRecipe().isPresent();
            if (oldHasValidRecipe != this.hasValidRecipe) {
                this.setChanged();
                this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
            }
        }
    }

    public void checkForValidRecipeAndTryStartFermenting() {
        if (this.level != null && !this.level.isClientSide()) {
            this.checkForValidRecipe();
            BlockState state = this.getBlockState();
            if (!state.getValue(PickleJarBlock.OPEN) && !state.getValue(PickleJarBlock.FERMENTING) && this.hasValidRecipe) {
                this.getCurrentRecipe()
                        .ifPresent(
                                recipe -> {
                                    this.maxProgress = recipe.getFermentTime();
                                    this.progress = 0;
                                    this.level
                                            .setBlock(
                                                    this.worldPosition,
                                                    state.setValue(PickleJarBlock.FERMENTING, true).setValue(PickleJarBlock.DONE, false),
                                                    3
                                            );
                                    this.setChanged();
                                }
                        );
            }
        }
    }

    private Optional<PickleJarRecipe> getCurrentRecipe() {
        if (this.level == null) {
            return Optional.empty();
        } else {
            SimpleContainer container = new SimpleContainer(4);

            for (int i = 0; i < 4; i++) {
                container.setItem(i, this.inventory.getStackInSlot(i));
            }

            PickleJarInput input = new PickleJarInput(container);
            return ((ServerLevel)this.level).recipeAccess().getRecipeFor(ModRecipes.PICKLE_JAR_TYPE, input, this.level).map(RecipeHolder::value);
        }
    }

    @Override
    public boolean tryStartFermenting(Level level) {
        this.checkForValidRecipe();
        return this.hasValidRecipe
                ? this.getCurrentRecipe()
                        .map(recipe -> {
                            this.maxProgress = recipe.getFermentTime();
                            this.progress = 0;
                            this.setChanged();
                            return true;
                        })
                        .orElse(false)
                : false;
    }

    private void finishFermenting(BlockState state, Level level, BlockPos pos) {
        Optional<PickleJarRecipe> recipe = this.getCurrentRecipe();
        this.progress = 0;
        this.maxProgress = 0;
        if (recipe.isPresent()) {
            PickleJarRecipe r = recipe.get();

            for (int i = 0; i < 4; i++) {
                this.inventory.setStackInSlot(i, ItemStack.EMPTY);
            }

            ItemStack baseResult = r.getResultItem(level.registryAccess()).copy();
            // 总产出 = 单次配方产出 × 4（每格最多 4），上限 16，按槽位分配
            int totalOutput = Math.min(baseResult.getCount() * 4, 16);
            int remaining = totalOutput;

            for (int slot = 0; remaining > 0 && slot < 4; slot++) {
                int count = Math.min(remaining, Math.min(SLOT_LIMIT, baseResult.getMaxStackSize()));
                this.inventory.setStackInSlot(slot, baseResult.copyWithCount(count));
                remaining -= count;
            }
        }

        level.setBlock(pos, state.setValue(PickleJarBlock.FERMENTING, false).setValue(PickleJarBlock.DONE, recipe.isPresent()), 3);
        setChanged(level, pos, state);
        level.sendBlockUpdated(pos, state, this.getBlockState(), 3);
        level.updateNeighborsAt(pos, state.getBlock());
        this.checkForValidRecipeAndTryStartFermenting();
    }

    @Override
    public void resetProgress() {
        this.progress = this.maxProgress = 0;
        this.setChanged();
    }

    @Override
    public void insertItem(ItemStack stack, Player player) {
        if (stack.isEmpty() || locked()) {
            return;
        }
        int budget = Math.min(stack.getCount(), SLOT_LIMIT);
        ItemStack remaining = stack.copyWithCount(budget);
        int empty = -1;
        for (int slot = 0; slot < TOTAL_SLOTS && !remaining.isEmpty(); slot++) {
            if (!getItem(slot).isEmpty()) {
                remaining = inventory.insertItem(slot, remaining, false);
            } else if (empty == -1) {
                empty = slot;
            }
        }
        if (remaining.getCount() == budget && empty >= 0) {
            remaining = inventory.insertItem(empty, remaining, false);
        }
        if (!player.isCreative()) {
            stack.shrink(budget - remaining.getCount());
        }
    }

    @Override
    public void extractItem(Player player) {
        if (locked()) {
            return;
        }
        for (int slot = TOTAL_SLOTS - 1; slot >= 0; slot--) {
            ItemStack stack = getItem(slot);
            if (!stack.isEmpty()) {
                ItemStack remainder = stack.copy();
                player.addItem(remainder);
                inventory.setStackInSlot(slot, remainder);
                return;
            }
        }
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < 4; i++) {
            if (!this.inventory.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int getProgress() {
        return this.progress;
    }

    @Override
    public int getMaxProgress() {
        return this.maxProgress;
    }

    @NotNull
    public CompoundTag getUpdateTag(@NotNull Provider registries) {
        return this.saveCustomOnly(registries);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }


    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        this.inventory.serializeNBT(output.child("Inventory"));
        output.putInt("Progress", this.progress);
        output.putInt("MaxProgress", this.maxProgress);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        this.inventory.deserializeNBT(input.childOrEmpty("Inventory"));
        this.progress = input.getIntOr("Progress", 0);
        this.maxProgress = input.getIntOr("MaxProgress", 0);
        this.pendingRecipeCheck = true;
    }

    public void setProgress(int progress) {
        this.progress = progress;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public void setMaxProgress(int maxProgress) {
        this.maxProgress = maxProgress;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    // ---- Container (hopper support) ----
    @Override
    public int getContainerSize() {
        return this.inventory.getContainerSize();
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return this.inventory.getItem(slot);
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        return inventory.extractItem(slot, amount, false);
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return locked() ? ItemStack.EMPTY : inventory.removeItemNoUpdate(slot);
    }

    @Override
    public int getMaxStackSize() {
        return SLOT_LIMIT;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !locked() && getItem(slot).getCount() + stack.getCount() <= getMaxStackSize(stack);
    }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return !locked();
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        if (!locked() && stack.getCount() <= getMaxStackSize(stack)) {
            inventory.setItem(slot, stack);
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        this.inventory.clearContent();
    }
}
