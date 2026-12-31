package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.effect.HarvestEffect;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayerGameMode.class)
public abstract class HarvestBreakMixin {
    @Shadow @Final protected ServerPlayer player;

    @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean kcf$trackOtherPart(ServerLevel level, BlockPos pos, boolean moving, Operation<Boolean> remove) {
        if (!player.preventsBlockDrops() && HarvestEffect.canCollect(player)) {
            var other = HarvestEffect.otherPart(player, pos, level.getBlockState(pos));
            if (other != null) {
                return ScopedValue.where(HarvestEffect.OTHER_PART, other).call(() -> remove.call(level, pos, moving));
            }
        }
        return remove.call(level, pos, moving);
    }
}
