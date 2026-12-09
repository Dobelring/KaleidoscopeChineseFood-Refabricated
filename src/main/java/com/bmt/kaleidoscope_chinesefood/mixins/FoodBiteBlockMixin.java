package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.item.KCFBowlFoodBlockItem;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.Quality;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FoodBiteBlock.class)
public abstract class FoodBiteBlockMixin {
    // Cookery 1.7.0.3 and 1.7.0.4 use the base effect duration when eating a placed dish.
    @WrapOperation(
            method = "eat",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"),
            require = 0
    )
    private boolean kaleidoscope$scalePlacedDishEffect(Player player, MobEffectInstance effect,
                                                     Operation<Boolean> original, @Local(argsOnly = true) BlockState state) {
        int qualityId = state.getValue(FoodBiteBlock.QUALITY);
        if (!(state.getBlock().asItem() instanceof KCFBowlFoodBlockItem) || qualityId == FoodBiteBlock.DEFAULT_QUALITY) {
            return original.call(player, effect);
        }

        double ratio = Quality.BY_ID.apply(qualityId).getRatio();
        int duration = (int) Math.round(ratio * effect.getDuration());
        return duration > 0 && original.call(player, new MobEffectInstance(effect.getEffect(), duration,
                effect.getAmplifier(), effect.isAmbient(), effect.isVisible(), effect.showIcon()));
    }
}
