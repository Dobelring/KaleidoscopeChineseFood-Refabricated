package com.bmt.kaleidoscope_chinesefood.crafting;

import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record MortarRecipe(List<Ingredient> ingredients, int poundCount, Optional<Ingredient> carrier,
                           ItemStack result, Optional<ItemStack> riceResult) implements Recipe<MortarInput> {
    public static final int CAPACITY = 4;
    public static final int MIX_COUNT = 2;
    public static final MapCodec<MortarRecipe> CODEC = RecordCodecBuilder.mapCodec(b -> b.group(
            Ingredient.CODEC_NONEMPTY.listOf(1, CAPACITY).fieldOf("ingredients").forGetter(MortarRecipe::ingredients),
            Codec.intRange(1, 64).fieldOf("pound_count").forGetter(MortarRecipe::poundCount),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("carrier").forGetter(MortarRecipe::carrier),
            ItemStack.CODEC.fieldOf("result").forGetter(MortarRecipe::result),
            ItemStack.CODEC.optionalFieldOf("rice_result").forGetter(MortarRecipe::riceResult)
    ).apply(b, MortarRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MortarRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(CAPACITY)), MortarRecipe::ingredients,
            ByteBufCodecs.VAR_INT, MortarRecipe::poundCount,
            ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), MortarRecipe::carrier,
            ItemStack.STREAM_CODEC, MortarRecipe::result,
            ByteBufCodecs.optional(ItemStack.STREAM_CODEC), MortarRecipe::riceResult,
            MortarRecipe::new);

    @Override
    public boolean matches(MortarInput input, Level level) {
        return input.size() == ingredients.size() && matchesAt(input, 0, 0);
    }

    // 标签和具体物品可能匹配同一份原料，需要回溯。
    private boolean matchesAt(MortarInput input, int index, int used) {
        if (index == ingredients.size()) return true;
        for (int slot = 0; slot < input.size(); slot++) {
            int bit = 1 << slot;
            if ((used & bit) == 0 && ingredients.get(index).test(input.getItem(slot))
                    && matchesAt(input, index + 1, used | bit)) return true;
        }
        return false;
    }

    @Override public ItemStack assemble(MortarInput input, HolderLookup.Provider registries) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result; }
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

    public static final class Serializer implements RecipeSerializer<MortarRecipe> {
        @Override public MapCodec<MortarRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, MortarRecipe> streamCodec() { return STREAM_CODEC; }
    }
}
