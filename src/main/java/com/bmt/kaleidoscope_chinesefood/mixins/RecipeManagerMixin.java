package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.crafting.CornRistraRecipes;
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
    @Shadow private RecipeMap recipes;

    // 静态物品标签在这个阶段已经绑定，生成的配方随后进入配方书。
    @Inject(method = "finalizeRecipeLoading", at = @At("HEAD"))
    private void kaleidoscope_chinesefood$addCornRecipes(FeatureFlagSet features, CallbackInfo ci) {
        List<RecipeHolder<?>> additions = CornRistraRecipes.findMissing(this.recipes);
        if (additions.isEmpty()) {
            return;
        }
        List<RecipeHolder<?>> combined = new ArrayList<>(this.recipes.values());
        combined.addAll(additions);
        this.recipes = RecipeMap.create(combined);
    }
}
