package com.bmt.kaleidoscope_chinesefood.mixins.tavern;

import com.bmt.kaleidoscope_chinesefood.effect.HarvestEffect;
import com.github.ysbbbbbb.kaleidoscopetavern.block.brew.BarrelBlock;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BarrelBlock.class)
public abstract class BarrelBlockMixin {
    // 酒桶自行拆除全部 27 格，只有底层中心格掉落，拆除时未传递玩家。
    @WrapMethod(method = "handleRemove")
    private static void kcf$collectBarrel(Level level, BlockPos pos, BlockState state, @Nullable Player player,
            Operation<Void> original) {
        if (player == null || player.isCreative() || !HarvestEffect.canCollect(player)) {
            original.call(level, pos, state, player);
            return;
        }
        var origin = new HarvestEffect.OtherPart(player, BarrelBlock.getOriginPos(pos, state), state.getBlock());
        ScopedValue.where(HarvestEffect.OTHER_PART, origin).run(() -> original.call(level, pos, state, player));
    }
}
