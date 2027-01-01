package com.bmt.kaleidoscope_chinesefood.compat.jade.block;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.block.entity.MortarBlockEntity;
import com.bmt.kaleidoscope_chinesefood.crafting.MortarRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum MortarComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof MortarBlockEntity be)) return;
        if (be.ready()) {
            tooltip.add(be.preview().getHoverName());
            return;
        }
        for (var input : be.ingredients()) tooltip.add(input.getHoverName());
        if (!be.rice().isEmpty()) tooltip.add(be.rice().getHoverName());
        if (be.target() > 0) {
            tooltip.add(Component.translatable("message.kaleidoscope_chinesefood.mortar.progress",
                    be.hits(), be.rice().isEmpty() ? be.target() : MortarRecipe.MIX_COUNT));
        }
    }

    @Override public ResourceLocation getUid() { return KaleidoscopeChineseFood.id("mortar"); }
}
