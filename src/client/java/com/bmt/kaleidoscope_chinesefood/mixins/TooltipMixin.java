package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.client.event.TooltipEvents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Tooltip.class)
public abstract class TooltipMixin {
    @ModifyVariable(
            method = "createForItem(Ljava/util/List;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;",
            at = @At("HEAD"),
            argsOnly = true
    )
    private static List<Component> kaleidoscope_chinesefood$deduplicateAttribution(List<Component> lines) {
        // Jade adds a full name to creative inventory tooltips before Minecraft wraps the text.
        List<Component> filtered = lines;
        boolean foundAttribution = false;
        for (int i = lines.size() - 1; i > 0; i--) {
            if (!TooltipEvents.isModAttribution(lines.get(i).getString())) {
                continue;
            }
            if (!foundAttribution) {
                foundAttribution = true;
                continue;
            }
            if (filtered == lines) {
                filtered = new ArrayList<>(lines);
            }
            filtered.remove(i);
        }
        return filtered;
    }
}
