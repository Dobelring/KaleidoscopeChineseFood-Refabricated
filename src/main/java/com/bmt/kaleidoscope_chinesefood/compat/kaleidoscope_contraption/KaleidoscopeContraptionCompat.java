package com.bmt.kaleidoscope_chinesefood.compat.kaleidoscope_contraption;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.block.FreezerBlock;
import com.zurrtum.create.api.contraption.BlockMovementChecks;
import com.zurrtum.create.api.contraption.BlockMovementChecks.CheckResult;
import com.zurrtum.create.api.behaviour.interaction.MovingInteractionBehaviour;
import net.minecraft.core.Direction;
import net.fabricmc.loader.api.FabricLoader;
import com.bmt.kaleidoscope_chinesefood.init.ModFoodBiteRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import net.minecraft.resources.Identifier;

/** 仅在加载 Create Fly 后调用，机械动力附属为可选依赖。 */
public final class KaleidoscopeContraptionCompat {
    public static void register() {
        BlockMovementChecks.registerAttachedCheck((state, level, pos, direction) -> {
            if (!(state.getBlock() instanceof FreezerBlock)) {
                return CheckResult.PASS;
            }
            Direction partner = state.getValue(FreezerBlock.TOP) ? Direction.DOWN : Direction.UP;
            return direction == partner ? CheckResult.SUCCESS : CheckResult.FAIL;
        });
        BlockMovementChecks.registerBrittleCheck(state ->
                state.getBlock() instanceof FreezerBlock ? CheckResult.SUCCESS : CheckResult.PASS);

        if (!FabricLoader.getInstance().isModLoaded("kaleidoscope_contraption")) {
            return;
        }
        try {
            var interaction = Class.forName(
                    "com.sshakusora.kaleidoscope_contraption.content.behaviour.interaction.FoodBiteBlockMovingInteraction")
                    .asSubclass(MovingInteractionBehaviour.class).getConstructor().newInstance();
            for (Identifier id : new Identifier[]{ModFoodBiteRegistry.SICHUAN_BOILED_FISH,
                    ModFoodBiteRegistry.SICHUAN_BOILED_PORK_SLICES, ModFoodBiteRegistry.YELLOW_CROAKER_SOUP,
                    ModFoodBiteRegistry.RED_RICE_ROLL, ModFoodBiteRegistry.YELLOW_CROAKER_TOFU_SOUP}) {
                MovingInteractionBehaviour.REGISTRY.register(FoodBiteRegistry.getBlock(id), interaction);
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
            KaleidoscopeChineseFood.LOGGER.warn("Could not register moving dishes with Kaleidoscope Contraption", error);
        }
    }
}
