package com.bmt.kaleidoscope_chinesefood.crafting;

import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagCommon;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

/** 使用原版无序配方的展示与匹配，额外返还盛米饭的碗。 */
public record RiceBowlRecipe(ShapelessRecipe recipe) implements CraftingRecipe {
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remaining = recipe.getRemainingItems(input);
        for (int slot = 0; slot < input.size(); slot++) {
            if (input.getItem(slot).is(TagCommon.COOKED_RICE) && remaining.get(slot).isEmpty()) {
                remaining.set(slot, new ItemStack(Items.BOWL));
            }
        }
        return remaining;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return recipe.matches(input, level);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return recipe.assemble(input, registries);
    }

    @Override
    public PlacementInfo placementInfo() {
        return recipe.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return recipe.display();
    }

    @Override
    public CraftingBookCategory category() {
        return recipe.category();
    }

    @Override
    public RecipeSerializer<RiceBowlRecipe> getSerializer() {
        return ModRecipes.RICE_BOWL_SERIALIZER;
    }

    public static final class Serializer implements RecipeSerializer<RiceBowlRecipe> {
        @Override
        public MapCodec<RiceBowlRecipe> codec() {
            return SHAPELESS_RECIPE.codec().xmap(RiceBowlRecipe::new, RiceBowlRecipe::recipe);
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, RiceBowlRecipe> streamCodec() {
            return SHAPELESS_RECIPE.streamCodec().map(RiceBowlRecipe::new, RiceBowlRecipe::recipe);
        }
    }
}
