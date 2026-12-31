package com.bmt.kaleidoscope_chinesefood;

import com.bmt.kaleidoscope_chinesefood.block.KongmingLanternBlock;
import com.bmt.kaleidoscope_chinesefood.config.ModConfig;
import com.bmt.kaleidoscope_chinesefood.event.CreativeTabEventHandler;
import com.bmt.kaleidoscope_chinesefood.event.DataMapsEvents;
import com.bmt.kaleidoscope_chinesefood.event.LavaSwimDamageEvents;
import com.bmt.kaleidoscope_chinesefood.event.MidAutumnEventHandler;
import com.bmt.kaleidoscope_chinesefood.event.ModTriggerEvents;
import com.bmt.kaleidoscope_chinesefood.event.YellowCroakerEvents;
import com.bmt.kaleidoscope_chinesefood.event.ModLootTableEvents;
import com.bmt.kaleidoscope_chinesefood.event.StrawBedSleepEvents;
import com.bmt.kaleidoscope_chinesefood.event.VillagerTradeEvents;
import com.bmt.kaleidoscope_chinesefood.init.CookerySelfRegistration;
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
import com.bmt.kaleidoscope_chinesefood.init.ModStats;
import com.bmt.kaleidoscope_chinesefood.init.ModSounds;
import com.bmt.kaleidoscope_chinesefood.init.ModTriggers;
import com.bmt.kaleidoscope_chinesefood.init.ModTea;
import com.bmt.kaleidoscope_chinesefood.init.kaleidoscope_twilight.KTItems;
import com.bmt.kaleidoscope_chinesefood.integration.KaleidoscopeDollIntegration;
import com.bmt.kaleidoscope_chinesefood.network.ModNetwork;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KaleidoscopeChineseFood implements ModInitializer {
    public static final String MODID = "kaleidoscope_chinesefood";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    @Override
    public void onInitialize() {
        // 食物属性依赖厨房的效果，提前注册并由混入防止重复注册。
        com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.registerEffects();

        ModConfig.init();
        ModEffects.register();
        ModTea.init();
        ModFoodBiteRegistry.init();
        ModPlateRegistry.init();
        // 若厨房已完成注册，补注册遗漏的条目。
        CookerySelfRegistration.registerBlocksIfCookeryAlreadyInitialized();
        if (!FabricLoader.getInstance().isModLoaded("kaleidoscope_twilight")) {
            KTItems.register();
        }

        // 黄花鱼桶和刷怪蛋需要已注册的实体类型。
        ModEntities.register();
        ModBlocks.register();
        ModItems.register();
        // 竹家具沿用厨房的命名空间。
        ModCookeryBlocks.register();
        ModBlockEntities.register();
        ModMenuTypes.register();
        ModSounds.register();
        ModRecipes.register();
        ModCreativeModeTabs.register();
        ModStats.register();
        ModTriggers.register();

        KaleidoscopeDollIntegration.register();
        ModBuiltInResourcePacks.register();
        ModNetwork.register();
        LavaSwimDamageEvents.register();
        ModTriggerEvents.register();
        YellowCroakerEvents.register();
        DataMapsEvents.register();
        StrawBedSleepEvents.register();
        ModLootTableEvents.register();
        VillagerTradeEvents.register();
        CreativeTabEventHandler.register();
        MidAutumnEventHandler.register();
        com.bmt.kaleidoscope_chinesefood.event.InstantSmeltingEventHandler.register();

        if (FabricLoader.getInstance().isModLoaded("create")
                && FabricLoader.getInstance().isModLoaded("kaleidoscope_contraption")) {
            com.bmt.kaleidoscope_chinesefood.compat.kaleidoscope_contraption.KaleidoscopeContraptionCompat.register();
        }

        KongmingLanternBlock.registerDispenserBehavior(ModBlocks.KONGMING_LANTERN.asItem());
        com.bmt.kaleidoscope_chinesefood.block.FirecrackerBlock.registerDispenserBehavior();
        com.bmt.kaleidoscope_chinesefood.init.registry.YellowCroakerBucketRegister.register();

        SoupBaseManager.registerMobSoupBase(KaleidoscopeChineseFood.id("yellow_croaker_bucket"), ModItems.YELLOW_CROAKER_BUCKET);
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
    }

    public static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(MODID, name);
    }

    public static ResourceLocation fromNamespaceAndPath(String namespace, String id) {
        return ResourceLocation.fromNamespaceAndPath(namespace, id);
    }
}
