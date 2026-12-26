package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.crafting.NewYearFireworkStarRecipe;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;

@Mixin(Fireworks.class)
abstract class NewYearRocketTooltipMixin {
    @ModifyExpressionValue(method = "addExplosionTooltip",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/FireworkExplosion$Shape;getName()Lnet/minecraft/network/chat/MutableComponent;"))
    private static MutableComponent chinesefood$shape(MutableComponent original,
            java.util.function.Consumer<Component> output, FireworkExplosion explosion, int count) {
        var colors = explosion.colors();
        return !colors.isEmpty() && (colors.getInt(0) & 0xFF000000) == NewYearFireworkStarRecipe.MARKER
                ? Component.translatable("item.minecraft.firework_star.shape.kaleidoscope_chinesefood:new_year") : original;
    }
}
