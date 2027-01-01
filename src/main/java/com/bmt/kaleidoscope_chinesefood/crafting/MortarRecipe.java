package com.bmt.kaleidoscope_chinesefood.crafting;

import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

public record MortarRecipe(ResourceLocation id, List<Ingredient> ingredients, int poundCount, Optional<Ingredient> carrier,
                           ItemStack result, Optional<ItemStack> riceResult) implements Recipe<SimpleContainer> {
    public static final int CAPACITY = 4;
    public static final int MIX_COUNT = 2;

    @Override
    public boolean matches(SimpleContainer input, Level level) {
        return input.getContainerSize() == ingredients.size() && matchesAt(input, 0, 0);
    }

    // 标签和具体物品可能匹配同一份原料，需要回溯。
    private boolean matchesAt(SimpleContainer input, int index, int used) {
        if (index == ingredients.size()) return true;
        for (int slot = 0; slot < input.getContainerSize(); slot++) {
            int bit = 1 << slot;
            if ((used & bit) == 0 && ingredients.get(index).test(input.getItem(slot))
                    && matchesAt(input, index + 1, used | bit)) return true;
        }
        return false;
    }

    @Override public ItemStack assemble(SimpleContainer input, RegistryAccess registries) { return result.copy(); }
    @Override public ItemStack getResultItem(RegistryAccess registries) { return result; }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public boolean showNotification() { return false; }
    @Override public RecipeSerializer<MortarRecipe> getSerializer() { return ModRecipes.MORTAR_SERIALIZER; }
    @Override public RecipeType<MortarRecipe> getType() { return ModRecipes.MORTAR_TYPE; }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        var list = NonNullList.<Ingredient>create();
        list.addAll(ingredients);
        return list;
    }

    @Override public ResourceLocation getId() { return id; }

    public static final class Serializer implements RecipeSerializer<MortarRecipe> {
        @Override
        public MortarRecipe fromJson(ResourceLocation id, JsonObject json) {
            var entries = GsonHelper.getAsJsonArray(json, "ingredients");
            int count = GsonHelper.getAsInt(json, "pound_count");
            if (entries.size() < 1 || entries.size() > CAPACITY || count < 1 || count > 64) {
                throw new JsonSyntaxException("Invalid mortar ingredient or pound count");
            }
            var inputs = new ArrayList<Ingredient>();
            for (var entry : entries) inputs.add(Ingredient.fromJson(entry, false));
            return new MortarRecipe(id, inputs, count,
                    Optional.ofNullable(json.get("carrier")).map(e -> Ingredient.fromJson(e, false)),
                    ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")),
                    Optional.ofNullable(json.getAsJsonObject("rice_result")).map(ShapedRecipe::itemStackFromJson));
        }

        @Override
        public MortarRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new MortarRecipe(id, buf.readList(Ingredient::fromNetwork), buf.readVarInt(),
                    buf.readOptional(Ingredient::fromNetwork), buf.readItem(), buf.readOptional(FriendlyByteBuf::readItem));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, MortarRecipe recipe) {
            buf.writeCollection(recipe.ingredients, (b, i) -> i.toNetwork(b));
            buf.writeVarInt(recipe.poundCount);
            buf.writeOptional(recipe.carrier, (b, i) -> i.toNetwork(b));
            buf.writeItem(recipe.result);
            buf.writeOptional(recipe.riceResult, FriendlyByteBuf::writeItem);
        }
    }
}
