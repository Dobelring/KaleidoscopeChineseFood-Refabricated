package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.client.NewYearShape;
import com.bmt.kaleidoscope_chinesefood.crafting.NewYearFireworkStarRecipe;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.particle.FireworkParticles$Starter")
abstract class NewYearStarterMixin extends NoRenderParticle {
    protected NewYearStarterMixin(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Shadow
    private void createParticle(double x, double y, double z, double dx, double dy, double dz,
                                            IntList colors, IntList fade, boolean trail, boolean flicker) { throw new AssertionError(); }

    @Inject(method = "createParticleBurst", at = @At("HEAD"), cancellable = true)
    private void chinesefood$newYear(IntList colors, IntList fade, boolean trail, boolean flicker, CallbackInfo ci) {
        if (colors.isEmpty() || (colors.getInt(0) & 0xFF000000) != NewYearFireworkStarRecipe.MARKER) return;
        ci.cancel();
        int[] rgb = colors.toIntArray();
        rgb[0] &= 0xFFFFFF;
        IntList palette = IntList.of(rgb);
        double angle = random.nextDouble() * Math.PI * 2;
        double cos = Math.cos(angle), sin = Math.sin(angle);
        String[][] text = NewYearShape.GLYPHS;
        NewYearShape.creating = true;
        try {
            for (int layer = 0; layer < 2; layer++) {
                double depth = (layer - 0.5) * 0.05;
                for (int g = 0; g < text.length; g++) {
                    for (int row = 0; row < text[g].length; row++) {
                        for (int col = 0; col < 16; col++) {
                            if (text[g][row].charAt(col) != '#') continue;
                            double horizontal = (g * 17 + col - (text.length * 17 - 2) / 2.0) * 0.03;
                            double vertical = ((text[g].length - 1) / 2.0 - row) * 0.03;
                            createParticle(x - sin * depth, y, z + cos * depth, horizontal * cos, vertical,
                                    horizontal * sin, palette, fade, trail, flicker);
                        }
                    }
                }
            }
        } finally {
            NewYearShape.creating = false;
        }
    }
}
