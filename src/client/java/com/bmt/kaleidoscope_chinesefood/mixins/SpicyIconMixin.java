package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.effect.SpicyEffect;
import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Gui.class)
public abstract class SpicyIconMixin {
    @Unique
    private static final Identifier KCF_SPICY_ACTIVE = KaleidoscopeChineseFood.id("mob_effect/spicy_active");

    @ModifyReturnValue(method = "getMobEffectSprite", at = @At("RETURN"))
    private static Identifier kcf$spicyIcon(Identifier original, Holder<MobEffect> effect) {
        if (effect != ModEffects.SPICY) return original;
        var player = Minecraft.getInstance().player;
        return player != null && SpicyEffect.isActive(player) ? KCF_SPICY_ACTIVE : original;
    }
}
