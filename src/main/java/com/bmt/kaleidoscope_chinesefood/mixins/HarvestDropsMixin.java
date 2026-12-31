package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.effect.HarvestEffect;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Block.class)
public abstract class HarvestDropsMixin {
    // 等时运、精准采集和即时熔炼结算后再收取，查询掉落表时不会发放物品。
    @ModifyArg(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V"))
    private static Consumer<ItemStack> kcf$collectDrops(Consumer<ItemStack> drop, @Local(argsOnly = true) Entity breaker,
            @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) BlockState state) {
        var player = HarvestEffect.collector(breaker, level, pos, state);
        if (player == null) return drop;
        return stack -> {
            if (!HarvestEffect.collect(player, stack)) drop.accept(stack);
        };
    }

    @ModifyVariable(method = "dropFromBlockInteractLootTable", at = @At("HEAD"), argsOnly = true)
    private static BiConsumer<ServerLevel, ItemStack> kcf$collectBerries(BiConsumer<ServerLevel, ItemStack> drop,
            @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) Entity picker) {
        if (!(state.getBlock() instanceof SweetBerryBushBlock || state.getBlock() instanceof CaveVines)
                || !HarvestEffect.canCollect(picker)) return drop;
        return (level, stack) -> {
            if (!HarvestEffect.collect((Player) picker, stack)) drop.accept(level, stack);
        };
    }
}
