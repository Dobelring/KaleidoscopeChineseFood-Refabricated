package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.crafting.NewYearFireworkStarRecipe;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.world.item.component.FireworkExplosion;

@Mixin(FireworkExplosion.class)
abstract class NewYearTooltipMixin {
    @ModifyExpressionValue(method = "addShapeNameTooltip",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/FireworkExplosion$Shape;getName()Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent chinesefood$shape(MutableComponent original) {
        var colors = ((FireworkExplosion)(Object)this).colors();
        return !colors.isEmpty() && (colors.getInt(0) & 0xFF000000) == NewYearFireworkStarRecipe.MARKER
                ? Component.translatable("item.minecraft.firework_star.shape.kaleidoscope_chinesefood:new_year") : original;
    }

    @ModifyVariable(method = "getColorName", at = @At("HEAD"), argsOnly = true)
    private static int chinesefood$rgb(int color) {
        return (color & 0xFF000000) == NewYearFireworkStarRecipe.MARKER ? color & 0xFFFFFF : color;
    }
}
