package com.bmt.kaleidoscope_chinesefood;

import com.bmt.kaleidoscope_chinesefood.block.KongmingLanternBlock;
import com.bmt.kaleidoscope_chinesefood.config.ModConfig;
import com.bmt.kaleidoscope_chinesefood.event.CreativeTabEvents;
import com.bmt.kaleidoscope_chinesefood.event.DataMapsEvents;
import com.bmt.kaleidoscope_chinesefood.event.LavaSwimDamageEvents;
import com.bmt.kaleidoscope_chinesefood.event.ModTriggerEvents;
import com.bmt.kaleidoscope_chinesefood.event.YellowCroakerEvents;
import com.bmt.kaleidoscope_chinesefood.event.ModLootTableEvents;
import com.bmt.kaleidoscope_chinesefood.event.StrawBedSleepEvents;
import com.bmt.kaleidoscope_chinesefood.init.ModStats;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModCookeryBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModCreativeModeTabs;
import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.bmt.kaleidoscope_chinesefood.init.ModEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModFoodBiteRegistry;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import com.bmt.kaleidoscope_chinesefood.init.ModMenuTypes;
import com.bmt.kaleidoscope_chinesefood.init.ModPlateRegistry;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.bmt.kaleidoscope_chinesefood.init.ModSounds;
import com.bmt.kaleidoscope_chinesefood.init.ModTriggers;
import com.bmt.kaleidoscope_chinesefood.init.ModTea;
import com.bmt.kaleidoscope_chinesefood.init.kaleidoscope_twilight.KTItems;
import com.bmt.kaleidoscope_chinesefood.integration.KaleidoscopeDollIntegration;
import com.bmt.kaleidoscope_chinesefood.network.ModNetwork;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KaleidoscopeChineseFood implements ModInitializer {
    public static final String MODID = "kaleidoscope_chinesefood";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    private static volatile boolean foodPhaseDone = false;

    @Override
    public void onInitialize() {
        ModConfig.init();
        ModEffects.register();
        ModTea.init(); // 茶饮效果在创建茶杯时才解析。
        com.bmt.kaleidoscope_chinesefood.event.InstantSmeltingEventHandler.register();

        ModBlocks.register();
        ModBlockEntities.register();
        ModEntities.register();
        ModMenuTypes.register();
        ModSounds.register();
        ModRecipes.register();
        ModCreativeModeTabs.register();
        ModNetwork.register();

        KaleidoscopeDollIntegration.register();
        ModBuiltInResourcePacks.register();
        LavaSwimDamageEvents.register();
        ModTriggerEvents.register();
        YellowCroakerEvents.register();
        // 向厨房的隐藏箱、主厨礼物和钓鱼战利品表追加物品。
        ModLootTableEvents.register();
        // 调整刷怪蛋和厨房食物页的归属。
        CreativeTabEvents.register();
        com.bmt.kaleidoscope_chinesefood.event.MidAutumnEventHandler.register();

        BiomeModifications.addSpawn(
                context -> context.getBiomeKey().equals(Biomes.OCEAN)
                        || context.getBiomeKey().equals(Biomes.COLD_OCEAN)
                        || context.getBiomeKey().equals(Biomes.LUKEWARM_OCEAN),
                MobCategory.WATER_AMBIENT,
                ModEntities.YELLOW_CROAKER,
                10,
                3,
                6
        );


        RecipeSynchronization.synchronizeRecipeSerializer(ModRecipes.MORTAR_SERIALIZER);
        RecipeSynchronization.synchronizeRecipeSerializer(ModRecipes.PICKLE_JAR_SERIALIZER);
        RecipeSynchronization.synchronizeRecipeSerializer(ModRecipes.FREEZING_SERIALIZER);
        RecipeSynchronization.synchronizeRecipeSerializer(ModRecipes.REFRIGERATING_SERIALIZER);
    }

    /** 由客户端或服务端入口调用，确保厨房已注册效果和食物数据。 */
    public static void runFoodPhase() {
        if (foodPhaseDone) {
            return;
        }
        synchronized (KaleidoscopeChineseFood.class) {
            if (foodPhaseDone) {
                return;
            }
            ModFoodBiteRegistry.init();
            ModItems.register();
            com.bmt.kaleidoscope_chinesefood.init.ModStats.register();
            // 在厨房初始化后注册，保留国味的拼盘命名空间。
            ModPlateRegistry.init();
            ModBlockEntities.registerEnchantedPlate();
            // 竹家具沿用厨房的命名空间。
            ModCookeryBlocks.register();
            SoupBaseManager.registerMobSoupBase(KaleidoscopeChineseFood.id("yellow_croaker_bucket"), ModItems.YELLOW_CROAKER_BUCKET);
            ModTea.registerTeacupBlocksAndItems();
            // 方块物品注册后才能通过 asItem() 获取。
            KongmingLanternBlock.registerDispenserBehavior(ModBlocks.KONGMING_LANTERN.asItem());
            com.bmt.kaleidoscope_chinesefood.block.FirecrackerBlock.registerDispenserBehavior();
            com.bmt.kaleidoscope_chinesefood.init.registry.YellowCroakerBucketRegister.register();
            if (!FabricLoader.getInstance().isModLoaded("kaleidoscope_twilight")) {
                KTItems.register();
            }
            DataMapsEvents.register();
        ModTriggers.register();
            StrawBedSleepEvents.register();
            if (FabricLoader.getInstance().isModLoaded("create")) {
                com.bmt.kaleidoscope_chinesefood.compat.create.CreateMovementChecks.register();
                com.bmt.kaleidoscope_chinesefood.compat.create.CreateCompat.register();
                // 未安装装置模组时，由 Create 提供竹躺椅座位。
                if (!FabricLoader.getInstance().isModLoaded("kaleidoscope_contraption")) {
                    com.bmt.kaleidoscope_chinesefood.compat.create.BenchSeatChecks.register();
                }
            }

            if (FabricLoader.getInstance().isModLoaded("create")
                    && FabricLoader.getInstance().isModLoaded("kaleidoscope_contraption")) {
                com.bmt.kaleidoscope_chinesefood.compat.kaleidoscope_contraption.KaleidoscopeContraptionCompat.register();
            }
            foodPhaseDone = true;
        }
    }

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(MODID, name);
    }

    public static Identifier fromNamespaceAndPath(String namespace, String id) {
        return Identifier.fromNamespaceAndPath(namespace, id);
    }
}
