package com.bmt.kaleidoscope_chinesefood.item;

import com.github.ysbbbbbb.kaleidoscopecookery.api.item.IHasContainer;
import net.minecraft.world.item.Items;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/** 将效果和容器交给原版消耗流程，最后一份也应用同一套效果。 */
public final class KCFBowlFoodItem extends Item implements IHasContainer {
    private final List<MobEffectInstance> effects;

    public KCFBowlFoodItem(Properties properties, FoodProperties food, Consumable consumable) {
        super(properties.food(food, consumable).usingConvertsTo(Items.BOWL));
        effects = consumable.onConsumeEffects().stream()
                .filter(ApplyStatusEffectsConsumeEffect.class::isInstance)
                .map(ApplyStatusEffectsConsumeEffect.class::cast)
                .flatMap(effect -> effect.effects().stream())
                .toList();
    }

    @Override
    public Item getContainerItem() {
        return Items.BOWL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> consumer, TooltipFlag flag) {
        KCFBowlFoodBlockItem.appendFoodTooltip(stack, context, consumer, effects);
    }
}
