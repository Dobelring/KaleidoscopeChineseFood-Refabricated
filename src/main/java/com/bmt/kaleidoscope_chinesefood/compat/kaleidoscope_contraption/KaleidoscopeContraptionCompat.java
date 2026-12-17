package com.bmt.kaleidoscope_chinesefood.compat.kaleidoscope_contraption;

import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModCookeryBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModFoodBiteRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KaleidoscopeContraptionCompat {
    private static final Logger LOGGER = LoggerFactory.getLogger(KaleidoscopeContraptionCompat.class);
    private static final String ADDON = "com.sshakusora.kaleidoscope_contraption.";

    private KaleidoscopeContraptionCompat() {
    }

    public static void register() {
        try {
            var interaction = newInteraction("FoodBiteBlockMovingInteraction");
            register(ModFoodBiteRegistry.SICHUAN_BOILED_FISH, interaction);
            register(ModFoodBiteRegistry.SICHUAN_BOILED_PORK_SLICES, interaction);
            register(ModFoodBiteRegistry.YELLOW_CROAKER_SOUP, interaction);
            register(ModFoodBiteRegistry.RED_RICE_ROLL, interaction);
            register(ModFoodBiteRegistry.YELLOW_CROAKER_TOFU_SOUP, interaction);
            register(ModFoodBiteRegistry.STEAMED_RICE_ROLLS, interaction);
            register(ModFoodBiteRegistry.FOUR_JOY_MEATBALLS, interaction);
            register(ModFoodBiteRegistry.STUFFED_EGGPLANT, interaction);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            LOGGER.warn("无法注册装置上的可食用菜品", ex);
        }

        try {
            registerBlock(ModBlocks.BAMBOO_STEAMED_EGG, newInteraction("StackableFoodBlockMovingInteraction"));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            LOGGER.warn("无法注册装置上的竹筒蒸蛋", ex);
        }

        try {
            registerBench();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            LOGGER.warn("无法注册装置上的竹躺椅", ex);
        }
    }

    private static MovingInteractionBehaviour newInteraction(String name) throws ReflectiveOperationException {
        return Class.forName(ADDON + "content.behaviour.interaction." + name)
                .asSubclass(MovingInteractionBehaviour.class).getConstructor().newInstance();
    }

    private static void register(ResourceLocation id, MovingInteractionBehaviour interaction) {
        if (id != null) {
            Block block = FoodBiteRegistry.getBlock(id);
            if (block != null) {
                registerBlock(block, interaction);
            }
        }
    }

    private static void registerBlock(Block block, MovingInteractionBehaviour interaction) {
        MovingInteractionBehaviour.REGISTRY.register(block, interaction);
    }

    private static void registerBench() throws ReflectiveOperationException {
        Block bench = ModCookeryBlocks.STRIPPED_BAMBOO_BENCH;
        Class<?> registry = Class.forName(ADDON + "api.seat.ContraptionSeatRegistry");
        Object backend = Class.forName(ADDON + "api.seat.ContraptionSeatBackends").getField("COOKERY").get(null);
        Method standard = registry.getMethod("registerStandardBehaviours", Block.class);
        for (Method method : registry.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (!method.getName().equals("register") || types.length != 3
                    || !types[0].isInstance(bench) || !types[1].isInstance(backend) || !types[2].isInterface()) {
                continue;
            }
            Class<?> heightType = types[2];
            Object height = Proxy.newProxyInstance(heightType.getClassLoader(), new Class<?>[]{heightType},
                    (proxy, fn, args) -> switch (fn.getName()) {
                        case "equals" -> proxy == args[0];
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "toString" -> "Bamboo bench height";
                        default -> 0.5D;
                    });
            method.invoke(null, bench, backend, height);
            standard.invoke(null, bench);
            return;
        }
        throw new NoSuchMethodException("ContraptionSeatRegistry.register");
    }
}
