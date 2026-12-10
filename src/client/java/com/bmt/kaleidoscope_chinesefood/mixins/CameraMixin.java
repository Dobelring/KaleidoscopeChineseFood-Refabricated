package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 相机在岩浆中时，若玩家有岩浆畅游效果，在雾类型写入渲染状态前将其改为 NONE。
 */
@Mixin({Camera.class})
public abstract class CameraMixin {
    public CameraMixin() {
    }

    @Inject(
        method = {"calculateFogType"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void kaleidoscope$removeLavaFog(CallbackInfoReturnable<FogType> cir) {
        if (cir.getReturnValue() == FogType.LAVA
            && ((Camera) (Object) this).entity() instanceof Player player
            && player.hasEffect(ModEffects.LAVA_SWIM)) {
            cir.setReturnValue(FogType.NONE);
        }
    }
}
