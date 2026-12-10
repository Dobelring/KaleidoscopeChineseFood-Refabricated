package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 岩浆畅游期间允许沿用水中的潜行下沉和游泳疾跑输入。
 * 26.4 的疾跑维持判定使用 {@code isInSwimmableLiquid()}，下沉判定仍使用 {@code isInWater()}。
 */
@Mixin({LocalPlayer.class})
public abstract class LocalPlayerMixin {
    public LocalPlayerMixin() {
    }

    @ModifyExpressionValue(
        method = {"aiStep"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isInWater()Z"
        )}
    )
    private boolean kaleidoscope$aiStepInWater(boolean original) {
        return original || this.kaleidoscope$lavaSwimming();
    }

    @ModifyExpressionValue(
        method = {"shouldStopSwimSprinting"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isInSwimmableLiquid()Z"
        )}
    )
    private boolean kaleidoscope$swimSprintMaintain(boolean original) {
        return original || this.kaleidoscope$lavaSwimming();
    }

    private boolean kaleidoscope$lavaSwimming() {
        LocalPlayer self = (LocalPlayer) (Object) this;
        return self.isInLava() && self.hasEffect(ModEffects.LAVA_SWIM);
    }
}
