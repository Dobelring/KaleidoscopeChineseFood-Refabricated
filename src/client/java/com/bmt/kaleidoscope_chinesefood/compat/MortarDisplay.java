package com.bmt.kaleidoscope_chinesefood.compat;

import com.bmt.kaleidoscope_chinesefood.crafting.MortarRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

/** 用碗盛出和加饭拌匀分别展示。 */
public record MortarDisplay(Identifier id, List<Ingredient> inputs, int ingredientCount, ItemStack output, Component steps) {
    public static final Component TITLE = Component.translatable("jei.kaleidoscope_chinesefood.mortar");

    public static Stream<MortarDisplay> of(RecipeHolder<MortarRecipe> holder) {
        var id = holder.id().identifier();
        var r = holder.value();
        var inputs = new ArrayList<>(r.ingredients());
        r.carrier().ifPresent(inputs::add);
        var normal = new MortarDisplay(id, inputs, r.ingredients().size(), r.result().create(),
                Component.translatable("jei.kaleidoscope_chinesefood.pound_count", r.poundCount()));
        if (r.riceResult().isEmpty()) return Stream.of(normal);
        var rice = new ArrayList<>(r.ingredients());
        rice.add(Ingredient.of(ModItems.COOKED_RICE));
        return Stream.of(normal, new MortarDisplay(id.withPrefix("rice/"), rice, r.ingredients().size(), r.riceResult().get().create(),
                Component.translatable("jei.kaleidoscope_chinesefood.mix_count", r.poundCount(), MortarRecipe.MIX_COUNT)));
    }
}
