package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.effect.HarvestEffect;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.BaseCropBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.ChiliCropBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.TeaTreeBlock;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BaseCropBlock.class, TeaTreeBlock.class})
public abstract class HarvestCropMixin {
    @WrapWithCondition(method = "useItemOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"))
    private boolean kcf$dropRemaining(Level level, BlockPos pos, ItemStack stack, @Local(argsOnly = true) Player player) {
        return !HarvestEffect.canCollect(player) || !HarvestEffect.collect(player, stack);
    }

    // 厨房将辣椒采收合并到基类后，仅在仍有独立采收方法时注入。
    @Mixin(ChiliCropBlock.class)
    public abstract static class Chili {
        @WrapWithCondition(require = 0, method = "useWithoutItem", at = @At(value = "INVOKE",
                target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"))
        private boolean kcf$dropRemainingChili(Level level, BlockPos pos, ItemStack stack, @Local(argsOnly = true) Player player) {
            return !HarvestEffect.canCollect(player) || !HarvestEffect.collect(player, stack);
        }
    }

    @Mixin(SweetBerryBushBlock.class)
    public abstract static class Berries {
        @WrapWithCondition(method = "useWithoutItem", at = @At(value = "INVOKE",
                target = "Lnet/minecraft/world/level/block/SweetBerryBushBlock;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"))
        private boolean kcf$dropBerries(Level level, BlockPos pos, ItemStack stack, @Local(argsOnly = true) Player player) {
            return !HarvestEffect.canCollect(player) || !HarvestEffect.collect(player, stack);
        }
    }

    @Mixin(CaveVines.class)
    public interface Vines {
        @WrapWithCondition(method = "use", at = @At(value = "INVOKE",
                target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"))
        private static boolean kcf$dropGlowBerries(Level level, BlockPos pos, ItemStack stack, @Local(argsOnly = true) Entity picker) {
            return !HarvestEffect.canCollect(picker) || !HarvestEffect.collect((Player) picker, stack);
        }
    }
}
