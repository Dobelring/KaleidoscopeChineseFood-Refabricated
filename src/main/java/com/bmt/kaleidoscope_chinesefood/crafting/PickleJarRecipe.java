package com.bmt.kaleidoscope_chinesefood.crafting;

import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class PickleJarRecipe implements Recipe<PickleJarInput> {
   public static final int DEFAULT_FERMENT_TIME = 200;
   private final NonNullList<Ingredient> inputs;
   private final ItemStack output;
   private final int fermentTime;
   public static final MapCodec<PickleJarRecipe> CODEC = RecordCodecBuilder.mapCodec(
      inst -> inst.group(
            // 输入列表只保存实际配料；matches() 按列表长度比较，无需占位填充
            Ingredient.CODEC
               .listOf(1, 4)
               .fieldOf("ingredients")
               .xmap(list -> {
                  NonNullList<Ingredient> inputs = NonNullList.create();
                  inputs.addAll(list);
                  return inputs;
               }, List::copyOf)
               .forGetter(r -> r.inputs),
            ItemStack.CODEC.validate(stack -> stack.getCount() <= Math.min(4, stack.getMaxStackSize())
                  ? com.mojang.serialization.DataResult.success(stack)
                  : com.mojang.serialization.DataResult.error(() -> "Pickle jar output exceeds capacity")).fieldOf("result").forGetter(r -> r.output),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("fermentTime", DEFAULT_FERMENT_TIME).forGetter(r -> r.fermentTime)
         )
         .apply(inst, PickleJarRecipe::new)
   );

   public PickleJarRecipe(NonNullList<Ingredient> inputs, ItemStack output, int fermentTime) {
      this.inputs = inputs;
      this.output = output;
      this.fermentTime = fermentTime;
   }

   public int getFermentTime() {
      return this.fermentTime;
   }

   public ItemStack getOutput() {
      return this.output;
   }

   public boolean matches(@NotNull PickleJarInput input, @NotNull Level level) {
      List<ItemStack> containerItems = new ArrayList<>();

      for (int i = 0; i < 4; i++) {
         ItemStack stack = input.getItem(i);
         if (!stack.isEmpty()) {
            if (stack.getCount() != 4) {
               return false;
            }

            containerItems.add(stack.copy());
         }
      }

      return containerItems.size() == inputs.size() && !inputs.isEmpty() && matchesRemaining(containerItems, 0, 0);
   }

   // 至多四格。宽标签可能匹配后续精确配料，必须允许回溯。
   private boolean matchesRemaining(List<ItemStack> items, int index, int used) {
      if (index == inputs.size()) {
         return true;
      }
      for (int slot = 0; slot < items.size(); slot++) {
         int bit = 1 << slot;
         if ((used & bit) == 0 && inputs.get(index).test(items.get(slot))
               && matchesRemaining(items, index + 1, used | bit)) {
            return true;
         }
      }
      return false;
   }

   @NotNull
   public ItemStack assemble(@NotNull PickleJarInput input, @NotNull Provider registries) {
      return this.output.copy();
   }

   public boolean canCraftInDimensions(int width, int height) {
      return true;
   }

   @NotNull
   public ItemStack getResultItem(@NotNull Provider registries) {
      return this.output;
   }

   @NotNull
   public RecipeSerializer<PickleJarRecipe> getSerializer() {
      return ModRecipes.PICKLE_JAR_SERIALIZER;
   }

   @NotNull
   public RecipeType<PickleJarRecipe> getType() {
      return ModRecipes.PICKLE_JAR_TYPE;
   }

   @NotNull
   public PlacementInfo placementInfo() {
      // 由真实配料构造 PlacementInfo，供原版 RecipeManager 使用
      return PlacementInfo.create(this.inputs);
   }

   public RecipeBookCategory recipeBookCategory() {
      return ModRecipes.PICKLE_JAR_CATEGORY;
   }

   @NotNull
   public NonNullList<Ingredient> getIngredients() {
      return this.inputs;
   }

   public static class Serializer implements RecipeSerializer<PickleJarRecipe> {
      @NotNull
      public MapCodec<PickleJarRecipe> codec() {
         return PickleJarRecipe.CODEC;
      }

      @NotNull
      public StreamCodec<RegistryFriendlyByteBuf, PickleJarRecipe> streamCodec() {
         return new StreamCodec<RegistryFriendlyByteBuf, PickleJarRecipe>() {
            public PickleJarRecipe decode(RegistryFriendlyByteBuf buf) {
               int size = buf.readVarInt();
               if (size < 1 || size > 4) {
                  throw new IllegalArgumentException("Invalid pickle jar ingredient count " + size);
               }
               NonNullList<Ingredient> inputs = NonNullList.create();

               for (int i = 0; i < size; i++) {
                  inputs.add((Ingredient)Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
               }

               ItemStack output = (ItemStack)ItemStack.STREAM_CODEC.decode(buf);
               int time = buf.readVarInt();
               return new PickleJarRecipe(inputs, output, time);
            }

            public void encode(RegistryFriendlyByteBuf buf, PickleJarRecipe recipe) {
               buf.writeVarInt(recipe.inputs.size());

               for (Ingredient ing : recipe.inputs) {
                  Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ing);
               }

               ItemStack.STREAM_CODEC.encode(buf, recipe.output);
               buf.writeVarInt(recipe.fermentTime);
            }
         };
      }
   }
}
