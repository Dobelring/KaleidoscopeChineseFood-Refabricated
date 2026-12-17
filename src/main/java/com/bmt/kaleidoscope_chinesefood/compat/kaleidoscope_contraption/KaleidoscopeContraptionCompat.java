package com.bmt.kaleidoscope_chinesefood.compat.kaleidoscope_contraption;

import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModCookeryBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModFoodBiteRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import com.zurrtum.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.minecraft.resources.Identifier;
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

    private static void register(Identifier id, MovingInteractionBehaviour interaction) {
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

    private static void registerLegacyBench(Block bench) throws ReflectiveOperationException {
        Class<?> registry = Class.forName(ADDON + "api.seat.CookeryContraptionSeatRegistry");
        var movement = Class.forName(ADDON + "content.behaviour.movement.ChairBlockMovementBehaviour")
                .asSubclass(MovementBehaviour.class).getConstructor().newInstance();
        var interaction = newInteraction("CookerySeatMovingInteraction");
        for (Method method : registry.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (method.getName().equals("register") && types.length == 2
                    && types[0].isInstance(bench) && types[1].isInterface()) {
                method.invoke(null, bench, benchHeight(types[1]));
                MovementBehaviour.REGISTRY.register(bench, movement);
                registerBlock(bench, interaction);
                return;
            }
        }
        throw new NoSuchMethodException("CookeryContraptionSeatRegistry.register");
    }

    private static void registerBench() throws ReflectiveOperationException {
        Block bench = ModCookeryBlocks.STRIPPED_BAMBOO_BENCH;
        Class<?> registry;
        try {
            registry = Class.forName(ADDON + "api.seat.ContraptionSeatRegistry");
        } catch (ClassNotFoundException legacy) {
            registerLegacyBench(bench);
            return;
        }
        Object backend = Class.forName(ADDON + "api.seat.ContraptionSeatBackends").getField("COOKERY").get(null);
        Method standard = registry.getMethod("registerStandardBehaviours", Block.class);
        for (Method method : registry.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (!method.getName().equals("register") || types.length != 3
                    || !types[0].isInstance(bench) || !types[1].isInstance(backend) || !types[2].isInterface()) {
                continue;
            }
            method.invoke(null, bench, backend, benchHeight(types[2]));
            standard.invoke(null, bench);
            return;
        }
        throw new NoSuchMethodException("ContraptionSeatRegistry.register");
    }

    private static Object benchHeight(Class<?> heightType) {
        return Proxy.newProxyInstance(heightType.getClassLoader(), new Class<?>[]{heightType},
                (proxy, fn, args) -> switch (fn.getName()) {
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "toString" -> "Bamboo bench height";
                    default -> 0.5D;
                });
    }
}
