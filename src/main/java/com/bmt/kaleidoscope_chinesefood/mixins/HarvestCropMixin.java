package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.effect.HarvestEffect;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.BaseCropBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.ChiliCropBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.TeaTreeBlock;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BaseCropBlock.class, TeaTreeBlock.class})
public abstract class HarvestCropMixin {
    @WrapWithCondition(method = "useItemOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"))
    private boolean kcf$dropRemaining(Level level, BlockPos pos, ItemStack stack, @Local(argsOnly = true) Player player) {
        return !HarvestEffect.canCollect(player) || !HarvestEffect.collect(player, stack);
    }

    // 辣椒沿用父类收获逻辑时，无需单独拦截。
    @Mixin(ChiliCropBlock.class)
    public abstract static class Chili {
        @WrapWithCondition(method = "useWithoutItem", require = 0, at = @At(value = "INVOKE",
                target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"))
        private boolean kcf$dropRemainingChili(Level level, BlockPos pos, ItemStack stack, @Local(argsOnly = true) Player player) {
            return !HarvestEffect.canCollect(player) || !HarvestEffect.collect(player, stack);
        }
    }
}
