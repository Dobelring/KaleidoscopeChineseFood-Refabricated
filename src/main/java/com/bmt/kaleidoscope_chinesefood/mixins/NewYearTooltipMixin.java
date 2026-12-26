package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.crafting.NewYearFireworkStarRecipe;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.world.item.FireworkStarItem;

@Mixin(FireworkStarItem.class)
abstract class NewYearTooltipMixin {
    @ModifyExpressionValue(method = "appendHoverText(Lnet/minecraft/nbt/CompoundTag;Ljava/util/List;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/FireworkRocketItem$Shape;getName()Ljava/lang/String;"))
    private static String chinesefood$shape(String original, net.minecraft.nbt.CompoundTag explosion,
                                             java.util.List<Component> lines) {
        int[] colors = explosion.getIntArray("Colors");
        return colors.length > 0 && (colors[0] & 0xFF000000) == NewYearFireworkStarRecipe.MARKER
                ? "new_year" : original;
    }

    @ModifyVariable(method = "getColorName", at = @At("HEAD"), argsOnly = true)
    private static int chinesefood$rgb(int color) {
        return (color & 0xFF000000) == NewYearFireworkStarRecipe.MARKER ? color & 0xFFFFFF : color;
    }
}
