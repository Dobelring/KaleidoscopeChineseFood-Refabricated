package com.bmt.kaleidoscope_chinesefood.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import com.bmt.kaleidoscope_chinesefood.event.FoodEventHandler;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @WrapOperation(method = "completeUsingItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack kcf$eat(ItemStack stack, Level level, LivingEntity entity, Operation<ItemStack> original) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null || level.isClientSide() || !(entity instanceof Player player)) {
            return original.call(stack, level, entity);
        }
        int before = player.getFoodData().getFoodLevel();
        ItemStack result = original.call(stack, level, entity);
        FoodEventHandler.onFinishEating(player, before, food.nutrition());
        return result;
    }
}
