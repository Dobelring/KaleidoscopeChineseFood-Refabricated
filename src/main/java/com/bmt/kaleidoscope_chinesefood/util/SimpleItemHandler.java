package com.bmt.kaleidoscope_chinesefood.util;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Minimal Fabric replacement for NeoForge's {@code ItemStackHandler}.
 * Implements {@link Container} so hoppers can interact with the owning block entity.
 */
public class SimpleItemHandler implements Container {
    private final NonNullList<ItemStack> stacks;
    private final int size;

    public SimpleItemHandler(int size) {
        this.size = size;
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    // ----- Container -----
    @Override
    public int getContainerSize() {
        return this.size;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.stacks) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return this.stacks.get(slot);
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(this.stacks, slot, amount);
        if (!result.isEmpty()) {
            this.onContentsChanged(slot);
        }
        return result;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        ItemStack taken = ContainerHelper.takeItem(this.stacks, slot);
        if (!taken.isEmpty()) {
            this.onContentsChanged(slot);
        }
        return taken;
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        this.stacks.set(slot, stack);
        this.onContentsChanged(slot);
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        // 逐槽置空并走 setItem 以触发 onContentsChanged 通知
        for (int i = 0; i < this.size; i++) {
            this.setItem(i, ItemStack.EMPTY);
        }
    }

    // ----- ItemStackHandler-like API -----
    public int getSlots() {
        return this.getContainerSize();
    }

    public @NotNull ItemStack getStackInSlot(int slot) {
        return this.getItem(slot);
    }

    public void setStackInSlot(int slot, @NotNull ItemStack stack) {
        this.setItem(slot, stack);
    }

    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !this.isItemValid(slot, stack)) {
            return stack;
        }
        ItemStack existing = this.stacks.get(slot);
        int limit = Math.min(this.getSlotLimit(slot), stack.getMaxStackSize());
        if (!existing.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(existing, stack)) {
                return stack;
            }
            int space = limit - existing.getCount();
            if (space <= 0) {
                return stack;
            }
            int add = Math.min(space, stack.getCount());
            if (!simulate) {
                existing.grow(add);
                this.onContentsChanged(slot);
            }
            ItemStack remaining = stack.copy();
            remaining.shrink(add);
            return remaining;
        } else {
            int add = Math.min(limit, stack.getCount());
            if (!simulate) {
                this.stacks.set(slot, stack.copyWithCount(add));
                this.onContentsChanged(slot);
            }
            ItemStack remaining = stack.copy();
            remaining.shrink(add);
            return remaining;
        }
    }

    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack existing = this.stacks.get(slot);
        if (existing.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int take = Math.min(amount, existing.getCount());
        ItemStack result = existing.copyWithCount(take);
        if (!simulate) {
            ItemStack remaining = existing.copy();
            remaining.shrink(take);
            this.stacks.set(slot, remaining);
            this.onContentsChanged(slot);
        }
        return result;
    }

    public int getSlotLimit(int slot) {
        return 64;
    }

    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return true;
    }

    protected void onContentsChanged(int slot) {
    }

    public Storage<ItemVariant> createStorage() {
        List<SingleStackStorage> slots = new ArrayList<>(this.size);
        for (int slot = 0; slot < this.size; slot++) {
            slots.add(new TransferSlot(slot));
        }
        return new CombinedSlottedStorage<>(slots);
    }

    private final class TransferSlot extends SingleStackStorage {
        private final int slot;

        TransferSlot(int slot) {
            this.slot = slot;
        }

        @Override
        protected ItemStack getStack() {
            return SimpleItemHandler.this.getItem(this.slot);
        }

        @Override
        protected void setStack(ItemStack stack) {
            SimpleItemHandler.this.stacks.set(this.slot, stack);
        }

        @Override
        protected void onFinalCommit() {
            SimpleItemHandler.this.onContentsChanged(this.slot);
        }

        @Override
        protected int getCapacity(ItemVariant variant) {
            int limit = SimpleItemHandler.this.getSlotLimit(this.slot);
            return variant.isBlank() ? limit : Math.min(limit, variant.toStack().getMaxStackSize());
        }

        @Override
        protected boolean canInsert(ItemVariant variant) {
            return SimpleItemHandler.this.isItemValid(this.slot, variant.toStack());
        }

        @Override
        protected boolean canExtract(ItemVariant variant) {
            return !SimpleItemHandler.this.extractItem(this.slot, 1, true).isEmpty();
        }
    }

    // ----- NBT -----
    // 只写入非空槽，读取时也接受旧版的空条目。
    public void serializeNBT(net.minecraft.world.level.storage.ValueOutput output) {
        net.minecraft.world.level.storage.ValueOutput.ValueOutputList items = output.childrenList("Items");
        for (int i = 0; i < this.size; i++) {
            ItemStack stack = this.stacks.get(i);
            // 空槽不落条目：只有 Slot 的条目在读取侧会让 ItemStack 解码报错刷屏
            if (stack.isEmpty()) {
                continue;
            }
            net.minecraft.world.level.storage.ValueOutput entry = items.addChild();
            entry.putByte("Slot", (byte) i);
            entry.store(ItemStack.MAP_CODEC, stack);
        }
    }

    public void deserializeNBT(net.minecraft.world.level.storage.ValueInput input) {
        for (int i = 0; i < this.size; i++) {
            this.stacks.set(i, ItemStack.EMPTY);
        }
        for (net.minecraft.world.level.storage.ValueInput entry : input.childrenListOrEmpty("Items")) {
            // 兼容旧存档里"只有 Slot 的空槽条目"，跳过以免 ItemStack 解码报错刷屏
            if (entry.getStringOr("id", "").isEmpty()) {
                continue;
            }
            int slot = entry.getByteOr("Slot", (byte) 0) & 255;
            if (slot < this.size) {
                this.stacks.set(slot, entry.read(ItemStack.MAP_CODEC).orElse(ItemStack.EMPTY));
            }
        }
    }
}
