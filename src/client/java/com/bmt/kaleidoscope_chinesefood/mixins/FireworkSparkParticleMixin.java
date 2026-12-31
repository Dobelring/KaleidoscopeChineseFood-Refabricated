package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.client.NewYearShape;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.particle.FireworkParticles$SparkParticle")
public abstract class FireworkSparkParticleMixin extends SimpleAnimatedParticle {
    protected FireworkSparkParticleMixin(ClientLevel level, double x, double y, double z, SpriteSet sprites, float gravity) {
        super(level, x, y, z, sprites, gravity);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void chinesefood$extendNewYearLifetime(CallbackInfo ci) {
        // 初速度由 NewYearStarterMixin 设置，后续沿用原版运动逻辑。
        if (NewYearShape.creating) lifetime += 40;
    }
}
