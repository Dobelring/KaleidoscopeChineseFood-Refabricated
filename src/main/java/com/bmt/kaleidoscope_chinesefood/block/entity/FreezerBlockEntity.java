package com.bmt.kaleidoscope_chinesefood.block.entity;

import com.bmt.kaleidoscope_chinesefood.block.FreezerBlock;
import com.bmt.kaleidoscope_chinesefood.crafting.BaseProcessingRecipe;
import com.bmt.kaleidoscope_chinesefood.crafting.FreezerInput;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.bmt.kaleidoscope_chinesefood.init.ModSounds;
import com.bmt.kaleidoscope_chinesefood.inventory.FreezerMenu;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FreezerBlockEntity extends RandomizableContainerBlockEntity implements MenuProvider {
   private NonNullList<ItemStack> items;
   private int[] progress;
   private NonNullList<ItemStack> processingInputs;
   private int[] totalTime;
   private boolean initialized = false;
    private record CachedRecipe(Object manager, ItemStack input, boolean top, Optional<?> result) {}
    private CachedRecipe[] cachedRecipes;

    @SuppressWarnings("unchecked")
    private <T> Optional<T> findRecipe(int slot, boolean top, ItemStack stack, Object manager,
                                       java.util.function.Supplier<Optional<T>> lookup) {
        CachedRecipe cached = cachedRecipes[slot];
        if (cached == null || cached.manager() != manager || cached.top() != top || !ItemStack.matches(cached.input(), stack)) {
            cached = new CachedRecipe(manager, stack.copy(), top, lookup.get());
            cachedRecipes[slot] = cached;
        }
        // A slot always uses the same recipe type for a given half.
        return (Optional<T>) cached.result();
    }
   // 1.2.0:每槽缓存 RecipeManager.CachedCheck,避免每 tick 重建查询
   private final SimpleContainer recipeContainer = new SimpleContainer(1);
   private final FreezerInput recipeInput = new FreezerInput(this.recipeContainer);
   private RecipeManager.CachedCheck<FreezerInput, ? extends BaseProcessingRecipe>[] slotChecks;

   public FreezerBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.FREEZER, pos, state);
   }

   public void clearRemoved() {
      super.clearRemoved();
      if (this.level != null && !this.initialized) {
         this.initializeCapacity();
         this.initialized = true;
      }
   }

   private void initializeCapacity() {
      int size = this.isTop() ? 36 : 54;
      this.items = NonNullList.withSize(size, ItemStack.EMPTY);
      this.progress = new int[size];
      this.cachedRecipes = new CachedRecipe[size];
      this.processingInputs = NonNullList.withSize(size, ItemStack.EMPTY);
      this.totalTime = new int[size];
      this.slotChecks = new RecipeManager.CachedCheck[size];
   }

   private void ensureInitialized() {
      if (!this.initialized) {
         this.initializeCapacity();
         this.initialized = true;
      }
   }

   public boolean isTop() {
      return (Boolean)this.getBlockState().getValue(FreezerBlock.TOP);
   }

   @NotNull
   protected NonNullList<ItemStack> getItems() {
      if (this.items == null) {
         this.ensureInitialized();
      }

      return this.items;
   }

   protected void setItems(@NotNull NonNullList<ItemStack> items) {
      this.ensureInitialized();

      for (int i = 0; i < items.size() && i < this.items.size(); i++) {
         this.items.set(i, (ItemStack)items.get(i));
      }
   }

   @NotNull
   protected Component getDefaultName() {
      return Component.translatable(this.isTop() ? "container.kaleidoscope_chinesefood.freezer_top" : "container.kaleidoscope_chinesefood.freezer_bottom");
   }

   @Nullable
   protected AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pPlayerInventory) {
      return new FreezerMenu(pContainerId, pPlayerInventory, this);
   }

   public int getContainerSize() {
      if (this.initialized && this.items != null) {
         return this.items.size();
      } else {
         return this.isTop() ? 36 : 54;
      }
   }

   public void loadAdditional(@NotNull CompoundTag tag, @NotNull Provider registries) {
      super.loadAdditional(tag, registries);
      this.ensureInitialized();
      if (!this.tryLoadLootTable(tag)) {
         ContainerHelper.loadAllItems(tag, this.getItems(), registries);
      }

      int[] p = tag.getIntArray("Progress");
      int[] t = tag.getIntArray("TotalTime");
      System.arraycopy(p, 0, this.progress, 0, Math.min(p.length, this.getContainerSize()));
      System.arraycopy(t, 0, this.totalTime, 0, Math.min(t.length, this.getContainerSize()));
      // 已保存的进度属于同时加载的库存。
      for (int slot = 0; slot < this.processingInputs.size(); slot++) {
         this.processingInputs.set(slot, this.getItems().get(slot).copy());
      }
   }

   protected void saveAdditional(@NotNull CompoundTag tag, @NotNull Provider registries) {
      super.saveAdditional(tag, registries);
      this.ensureInitialized();
      if (!this.trySaveLootTable(tag)) {
         ContainerHelper.saveAllItems(tag, this.getItems(), registries);
      }

      for (int slot = 0; slot < this.processingInputs.size(); slot++) {
         this.resetProgressIfInputChanged(slot, this.getItems().get(slot));
      }
      tag.putIntArray("Progress", this.progress);
      tag.putIntArray("TotalTime", this.totalTime);
   }

   public void drops() {
      if (this.level != null && !this.level.isClientSide) {
         for (ItemStack stack : this.getItems()) {
            if (!stack.isEmpty()) {
               Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), stack);
            }
         }
      }
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, FreezerBlockEntity be) {
      if (!level.isClientSide) {
         boolean dirty = false;
         boolean isTop = be.isTop();

         for (int i = 0; i < be.getItems().size(); i++) {
            ItemStack stack = be.getItems().get(i);
            dirty |= be.resetProgressIfInputChanged(i, stack);
            if (stack.isEmpty()) {
               if (be.progress[i] != 0 || be.totalTime[i] != 0) {
                  be.progress[i] = 0;
                  be.totalTime[i] = 0;
                  dirty = true;
               }
            } else {
               FreezerBlockEntity.ProcessingResult result = be.processSlot(stack, i, isTop);
               if (result.updated) {
                  dirty = true;
               }
            }
         }

         if (dirty) {
            be.setChanged();
         }


      }
   }

   private boolean resetProgressIfInputChanged(int slot, ItemStack stack) {
      ItemStack previous = this.processingInputs.get(slot);
      if (ItemStack.matches(previous, stack)) {
         return false;
      }
      this.processingInputs.set(slot, stack.copy());
      this.progress[slot] = 0;
      this.totalTime[slot] = 0;
      return true;
   }

    public net.minecraft.world.inventory.DataSlot processingSlot(int index, boolean total) {
        return new net.minecraft.world.inventory.DataSlot() {
            public int get() { return (total ? totalTime : progress)[index]; }
            public void set(int value) { (total ? totalTime : progress)[index] = value; }
        };
    }

   private FreezerBlockEntity.ProcessingResult processSlot(ItemStack stack, int slot, boolean isTop) {
      this.recipeContainer.setItem(0, stack);
      boolean hasRecipe = false;
      int recipeTime = 100;
      Optional<? extends RecipeHolder<? extends BaseProcessingRecipe>> recipe = findRecipe(slot, isTop, stack, this.level.getRecipeManager(), () -> this.getCheck(slot, isTop).getRecipeFor(this.recipeInput, this.level));
      if (recipe.isPresent()) {
         BaseProcessingRecipe r = (BaseProcessingRecipe)recipe.get().value();
         hasRecipe = true;
         recipeTime = r.calculateProcessingTime(stack.getCount());
         if (this.progress[slot] >= recipeTime) {
            ItemStack result = r.assemble(this.recipeInput, this.level.registryAccess());
            result.setCount(stack.getCount());
            this.getItems().set(slot, result);
            this.progress[slot] = 0;
            this.totalTime[slot] = 0;
            return new FreezerBlockEntity.ProcessingResult(true);
         }
      }

      if (hasRecipe) {
         this.totalTime[slot] = recipeTime;
         this.progress[slot]++;
         return new FreezerBlockEntity.ProcessingResult(true);
      } else if (this.progress[slot] == 0 && this.totalTime[slot] == 0) {
         return new FreezerBlockEntity.ProcessingResult(false);
      } else {
         this.progress[slot] = 0;
         this.totalTime[slot] = 0;
         return new FreezerBlockEntity.ProcessingResult(true);
      }
   }

   @SuppressWarnings("unchecked")
   private RecipeManager.CachedCheck<FreezerInput, ? extends BaseProcessingRecipe> getCheck(int slot, boolean isTop) {
      if (this.slotChecks == null || slot < 0 || slot >= this.slotChecks.length) {
         return this.createCheck(isTop);
      }

      RecipeManager.CachedCheck<FreezerInput, ? extends BaseProcessingRecipe> check = this.slotChecks[slot];
      if (check == null) {
         this.slotChecks[slot] = check = this.createCheck(isTop);
      }

      return check;
   }

   private RecipeManager.CachedCheck<FreezerInput, ? extends BaseProcessingRecipe> createCheck(boolean isTop) {
      return isTop
         ? RecipeManager.createCheck(ModRecipes.REFRIGERATING_TYPE)
         : RecipeManager.createCheck(ModRecipes.FREEZING_TYPE);
   }



   public void startOpen(Player player) {
      super.startOpen(player);
      if (this.level != null && !this.level.isClientSide) {
         BlockState state = this.getBlockState();
         boolean isTop = (Boolean)state.getValue(FreezerBlock.TOP);
         if (isTop) {
            if (!(Boolean)state.getValue(FreezerBlock.UPPER_OPEN)) {
               this.level.setBlock(this.worldPosition, (BlockState)state.setValue(FreezerBlock.UPPER_OPEN, true), 3);
               this.level.playSound(null, this.worldPosition, ModSounds.FREEZER_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
         } else if (!(Boolean)state.getValue(FreezerBlock.LOWER_OPEN)) {
            this.level.setBlock(this.worldPosition, (BlockState)state.setValue(FreezerBlock.LOWER_OPEN, true), 3);
            BlockPos upperPos = this.worldPosition.above();
            BlockState upperState = this.level.getBlockState(upperPos);
            if (upperState.getBlock() instanceof FreezerBlock && (Boolean)upperState.getValue(FreezerBlock.TOP)) {
               this.level.setBlock(upperPos, (BlockState)upperState.setValue(FreezerBlock.LOWER_OPEN, true), 3);
            }

            this.level.playSound(null, this.worldPosition, ModSounds.FREEZER_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      }
   }

   public void stopOpen(Player player) {
      super.stopOpen(player);
      if (this.level != null && !this.level.isClientSide) {
         BlockState state = this.getBlockState();
         boolean isTop = (Boolean)state.getValue(FreezerBlock.TOP);
         if (isTop) {
            if ((Boolean)state.getValue(FreezerBlock.UPPER_OPEN)) {
               this.level.setBlock(this.worldPosition, (BlockState)state.setValue(FreezerBlock.UPPER_OPEN, false), 3);
               this.level.playSound(null, this.worldPosition, ModSounds.FREEZER_CLOSE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
         } else if ((Boolean)state.getValue(FreezerBlock.LOWER_OPEN)) {
            this.level.setBlock(this.worldPosition, (BlockState)state.setValue(FreezerBlock.LOWER_OPEN, false), 3);
            BlockPos upperPos = this.worldPosition.above();
            BlockState upperState = this.level.getBlockState(upperPos);
            if (upperState.getBlock() instanceof FreezerBlock && (Boolean)upperState.getValue(FreezerBlock.TOP)) {
               this.level.setBlock(upperPos, (BlockState)upperState.setValue(FreezerBlock.LOWER_OPEN, false), 3);
            }

            this.level.playSound(null, this.worldPosition, ModSounds.FREEZER_CLOSE, SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      }
   }

   private static class ProcessingResult {
      final boolean updated;

      ProcessingResult(boolean updated) {
         this.updated = updated;
      }
   }
}
