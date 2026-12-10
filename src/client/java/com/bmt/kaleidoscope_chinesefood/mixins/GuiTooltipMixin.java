package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.client.event.TooltipEvents;
import com.bmt.kaleidoscope_chinesefood.mixins.accessor.ClientTextTooltipAccessor;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiTooltipMixin {
    @WrapMethod(method = "tooltip")
    private void kaleidoscope_chinesefood$deduplicateAttribution(
            Font font, List<ClientTooltipComponent> components, int x, int y,
            ClientTooltipPositioner positioner, @Nullable Identifier style, int firstSectionSize,
            Operation<Void> original
    ) {
        // Jade can append an abbreviated name after ItemTooltipCallback has finished.
        List<Integer> duplicates = new ArrayList<>();
        int fullAttribution = -1;
        for (int i = components.size() - 1; i > 0; i--) {
            if (!(components.get(i) instanceof ClientTextTooltip text)) {
                continue;
            }
            String label = kaleidoscope_chinesefood$tooltipText(text);
            if (TooltipEvents.isModAttribution(label)) {
                if (fullAttribution == -1) {
                    fullAttribution = i;
                } else {
                    duplicates.add(i);
                }
            } else if (TooltipEvents.isAbbreviatedModAttribution(label)) {
                duplicates.add(i);
            }
        }

        List<ClientTooltipComponent> filtered = components;
        int filteredSectionSize = firstSectionSize;
        if (fullAttribution != -1 && !duplicates.isEmpty()) {
            filtered = new ArrayList<>(components);
            for (int i : duplicates) {
                filtered.remove(i);
                if (i < firstSectionSize) {
                    filteredSectionSize--;
                }
            }
        }
        original.call(font, filtered, x, y, positioner, style, filteredSectionSize);
    }

    @Unique
    private static String kaleidoscope_chinesefood$tooltipText(ClientTextTooltip text) {
        StringBuilder content = new StringBuilder();
        ((ClientTextTooltipAccessor) text).kaleidoscope_chinesefood$getText().accept((index, style, codePoint) -> {
            content.appendCodePoint(codePoint);
            return true;
        });
        return content.toString();
    }
}
