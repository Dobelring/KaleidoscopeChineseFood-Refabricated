package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.effect.SpicyEffect;
import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class SpicyDamageMixin {
    // 完全格挡或吸收的伤害会在扣血前返回。
    @Inject(method = "actuallyHurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V", shift = At.Shift.AFTER))
    private void kcf$activateSpicy(DamageSource source, float damage, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.level() instanceof ServerLevel level) SpicyEffect.onDamage(level, player);
    }

    @ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
    private float kcf$spicyMining(float speed) {
        Player player = (Player) (Object) this;
        var effect = player.getEffect(ModEffects.SPICY);
        if (effect == null || !SpicyEffect.isActive(player)) return speed;
        return speed * (effect.getAmplifier() == 0 ? 2 : 3);
    }
}
