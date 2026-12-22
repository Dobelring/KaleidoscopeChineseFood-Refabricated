package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.crafting.CornRistraRecipes;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.SimpleInput;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotInput;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeManager.class)
abstract class RecipeManagerMixin {
    @Shadow private RecipeMap recipes;

    @Inject(method = "finalizeRecipeLoading", at = @At("HEAD"))
    private void kcf$addCornRecipes(CallbackInfo ci) {
        var additions = CornRistraRecipes.findMissing(recipes);
        if (!additions.isEmpty()) {
            var combined = new ArrayList<>(recipes.values());
            combined.addAll(additions);
            recipes = RecipeMap.create(combined);
        }
    }

    // 1.3 的厨房没有独立 flex 类型。精确配方优先，只有国味模糊配方允许重复原料。
    @Inject(method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
            at = @At("RETURN"), cancellable = true)
    private <I extends RecipeInput, T extends Recipe<I>> void kcf$flexCooking(
            RecipeType<T> type, I input, Level level, CallbackInfoReturnable<Optional<RecipeHolder<T>>> cir) {
        if (!(input instanceof SimpleInput ingredients)
                || (type != ModRecipes.POT_RECIPE && type != ModRecipes.STOCKPOT_RECIPE)) {
            return;
        }
        String path = input instanceof StockpotInput ? "flex_stockpot/" : "flex_pot/";
        if (cir.getReturnValue().isPresent()) {
            if (kcf$isFlexible(cir.getReturnValue().get(), path)) {
                recipes.byType(type).stream()
                        .filter(holder -> !kcf$isFlexible(holder, path) && holder.value().matches(input, level))
                        .findFirst().ifPresent(holder -> cir.setReturnValue(Optional.of(holder)));
            }
            return;
        }
        var seen = new HashSet<Item>();
        var unique = ingredients.getInputs().stream()
                .filter(stack -> !stack.isEmpty() && seen.add(stack.getItem())).toList();
        if (unique.isEmpty() || unique.size() == ingredients.getNonEmptyCount()) {
            return;
        }
        SimpleInput merged = input instanceof StockpotInput soup
                ? new StockpotInput(unique, soup.getSoupBase()) : new SimpleInput(unique);
        for (RecipeHolder<T> holder : recipes.byType(type)) {
            if (!kcf$isFlexible(holder, path)) {
                continue;
            }
            Recipe<?> recipe = holder.value();
            boolean matches = merged instanceof StockpotInput stock
                    ? recipe instanceof StockpotRecipe soup && soup.matches(stock, level)
                    : recipe instanceof PotRecipe pot && pot.matches(merged, level);
            if (matches) {
                cir.setReturnValue(Optional.of(holder));
                return;
            }
        }
    }

    @Unique
    private static boolean kcf$isFlexible(RecipeHolder<?> holder, String path) {
        var id = holder.id().identifier();
        return id.getNamespace().equals(KaleidoscopeChineseFood.MODID) && id.getPath().startsWith(path);
    }
}
