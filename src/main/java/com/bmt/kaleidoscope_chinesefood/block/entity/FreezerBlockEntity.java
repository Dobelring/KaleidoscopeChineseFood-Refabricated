package com.bmt.kaleidoscope_chinesefood.block.entity;

import com.bmt.kaleidoscope_chinesefood.block.FreezerBlock;
import com.bmt.kaleidoscope_chinesefood.crafting.FreezerInput;
import com.bmt.kaleidoscope_chinesefood.crafting.FreezingRecipe;
import com.bmt.kaleidoscope_chinesefood.crafting.RefrigeratingRecipe;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.bmt.kaleidoscope_chinesefood.inventory.FreezerMenu;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
   private final SimpleContainer recipeContainer = new SimpleContainer(1);
   private final FreezerInput recipeInput = new FreezerInput(this.recipeContainer);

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

   public void loadAdditional(@NotNull ValueInput input) {
      super.loadAdditional(input);
      this.ensureInitialized();
      if (!this.tryLoadLootTable(input)) {
         ContainerHelper.loadAllItems(input, this.getItems());
      }

      int[] p = input.getIntArray("Progress").orElse(new int[0]);
      int[] t = input.getIntArray("TotalTime").orElse(new int[0]);
      System.arraycopy(p, 0, this.progress, 0, Math.min(p.length, this.getContainerSize()));
      System.arraycopy(t, 0, this.totalTime, 0, Math.min(t.length, this.getContainerSize()));
      // 已保存的进度属于同时加载的库存。
      for (int slot = 0; slot < this.processingInputs.size(); slot++) {
         this.processingInputs.set(slot, this.getItems().get(slot).copy());
      }
   }

   protected void saveAdditional(@NotNull ValueOutput output) {
      super.saveAdditional(output);
      this.ensureInitialized();
      if (!this.trySaveLootTable(output)) {
         ContainerHelper.saveAllItems(output, this.getItems());
      }

      for (int slot = 0; slot < this.processingInputs.size(); slot++) {
         this.resetProgressIfInputChanged(slot, this.getItems().get(slot));
      }
      output.putIntArray("Progress", this.progress);
      output.putIntArray("TotalTime", this.totalTime);
   }

   public void drops() {
      if (this.level != null && !this.level.isClientSide()) {
         for (ItemStack stack : this.getItems()) {
            if (!stack.isEmpty()) {
               Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), stack);
            }
         }
      }
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, FreezerBlockEntity be) {
      if (!level.isClientSide()) {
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
      if (!(this.level.recipeAccess() instanceof RecipeManager recipes)) {
         return new ProcessingResult(false);
      }
      this.recipeContainer.setItem(0, stack);
      FreezerInput input = this.recipeInput;
      boolean hasRecipe = false;
      int recipeTime = 100;
      if (isTop) {
         Optional<RecipeHolder<RefrigeratingRecipe>> recipe = findRecipe(slot, isTop, stack, recipes, () -> recipes.getRecipeFor(ModRecipes.REFRIGERATING_TYPE, input, this.level));
         if (recipe.isPresent()) {
            RefrigeratingRecipe r = (RefrigeratingRecipe)recipe.get().value();
            hasRecipe = true;
            recipeTime = r.calculateProcessingTime(stack.getCount());
            if (this.progress[slot] >= recipeTime) {
               ItemStack result = r.assemble(input);
               result.setCount(stack.getCount());
               this.getItems().set(slot, result);
               this.progress[slot] = 0;
               this.totalTime[slot] = 0;
               return new FreezerBlockEntity.ProcessingResult(true);
            }
         }
      } else {
         Optional<RecipeHolder<FreezingRecipe>> recipe = findRecipe(slot, isTop, stack, recipes, () -> recipes.getRecipeFor(ModRecipes.FREEZING_TYPE, input, this.level));
         if (recipe.isPresent()) {
            FreezingRecipe r = (FreezingRecipe)recipe.get().value();
            hasRecipe = true;
            recipeTime = r.calculateProcessingTime(stack.getCount());
            if (this.progress[slot] >= recipeTime) {
               ItemStack result = r.assemble(input);
               result.setCount(stack.getCount());
               this.getItems().set(slot, result);
               this.progress[slot] = 0;
               this.totalTime[slot] = 0;
               return new FreezerBlockEntity.ProcessingResult(true);
            }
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



    // 注意：1.21.11 的 Container.startOpen/stopOpen 参数是 ContainerUser，
    // 不要在此覆写 Player 版本（不构成覆写、永不执行）；开关状态与音效由 FreezerMenu 负责。

    private static class ProcessingResult {
      final boolean updated;

      ProcessingResult(boolean updated) {
         this.updated = updated;
      }
   }
}
