package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.crafting.CornRistraRecipes;
import com.bmt.kaleidoscope_chinesefood.mixins.accessor.RecipeMapInvoker;
import com.google.common.collect.ImmutableMultimap;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Shadow @Final @Mutable private RecipeMap recipes;
    @Shadow @Final @Mutable private Collection<RecipeHolder<?>> learnableRecipes;

    // 静态物品标签在这个阶段已经绑定，生成的配方随后进入配方书。
    @Inject(method = "finalizeRecipeLoading", at = @At("HEAD"))
    private void kaleidoscope_chinesefood$addCornRecipes(FeatureFlagSet features, CallbackInfo ci) {
        List<RecipeHolder<?>> additions = CornRistraRecipes.findMissing(this.recipes);
        if (additions.isEmpty()) {
            return;
        }
        List<RecipeHolder<?>> combined = new ArrayList<>(this.recipes.values());
        combined.addAll(additions);
        Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey = new LinkedHashMap<>();
        combined.forEach(recipe -> byKey.putIfAbsent(recipe.id(), recipe));
        var byType = ImmutableMultimap.<RecipeType<?>, RecipeHolder<?>>builder();
        byKey.values().forEach(recipe -> byType.put(recipe.value().getType(), recipe));
        this.recipes = RecipeMapInvoker.kaleidoscope_chinesefood$create(byType.build(), Collections.unmodifiableMap(byKey));
        List<RecipeHolder<?>> learnable = new ArrayList<>(this.learnableRecipes);
        learnable.addAll(additions);
        this.learnableRecipes = List.copyOf(learnable);
    }
}
