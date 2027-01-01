package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.effect.SpicyEffect;
import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(MobEffectTextureManager.class)
public abstract class SpicyIconMixin {
    @Unique
    private static final ResourceLocation KCF_SPICY_ACTIVE = KaleidoscopeChineseFood.id("spicy_active");

    @ModifyArg(method = "get", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/MobEffectTextureManager;getSprite(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"))
    private ResourceLocation kcf$spicyIcon(ResourceLocation original, @Local(argsOnly = true) Holder<MobEffect> effect) {
        if (effect != ModEffects.SPICY) return original;
        var player = Minecraft.getInstance().player;
        return player != null && SpicyEffect.isActive(player) ? KCF_SPICY_ACTIVE : original;
    }
}
