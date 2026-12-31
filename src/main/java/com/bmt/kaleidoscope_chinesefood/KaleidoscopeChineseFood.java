package com.bmt.kaleidoscope_chinesefood;

import com.bmt.kaleidoscope_chinesefood.block.FirecrackerBlock;
import com.bmt.kaleidoscope_chinesefood.block.KongmingLanternBlock;
import com.bmt.kaleidoscope_chinesefood.compat.carryon.CarryOnCompat;
import com.bmt.kaleidoscope_chinesefood.compat.create.CreateMovementChecks;
import com.bmt.kaleidoscope_chinesefood.compat.kaleidoscope_contraption.KaleidoscopeContraptionCompat;
import com.bmt.kaleidoscope_chinesefood.config.ModConfig;
import com.bmt.kaleidoscope_chinesefood.event.CreativeTabEventHandler;
import com.bmt.kaleidoscope_chinesefood.event.InstantSmeltingEventHandler;
import com.bmt.kaleidoscope_chinesefood.event.MidAutumnEventHandler;
import com.bmt.kaleidoscope_chinesefood.event.LavaSwimDamageEvents;
import com.bmt.kaleidoscope_chinesefood.event.ModTriggerEvents;
import com.bmt.kaleidoscope_chinesefood.event.YellowCroakerEvents;
import com.bmt.kaleidoscope_chinesefood.event.LootTableEvents;
import com.bmt.kaleidoscope_chinesefood.event.StrawBedSleepEvents;
import com.bmt.kaleidoscope_chinesefood.event.VillagerTradeEvents;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModCompostables;
import com.bmt.kaleidoscope_chinesefood.init.ModCookeryBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModCreativeModeTabs;
import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.bmt.kaleidoscope_chinesefood.init.ModEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import com.bmt.kaleidoscope_chinesefood.init.ModMenuTypes;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.bmt.kaleidoscope_chinesefood.init.ModStats;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.bmt.kaleidoscope_chinesefood.init.ModSounds;
import com.bmt.kaleidoscope_chinesefood.init.registry.YellowCroakerBucketRegister;
import com.bmt.kaleidoscope_chinesefood.init.ModTriggers;
import com.bmt.kaleidoscope_chinesefood.init.kaleidoscope_twilight.KTItems;
import com.bmt.kaleidoscope_chinesefood.integration.KaleidoscopeDollIntegration;
import com.bmt.kaleidoscope_chinesefood.network.ModNetwork;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.config.ModConfig.Type;

public class KaleidoscopeChineseFood implements ModInitializer {
    public static final String MODID = "kaleidoscope_chinesefood";

    public static final String MOD_ID = MODID;

    @Override
    public void onInitialize() {
        ForgeConfigRegistry.INSTANCE.register(MODID, Type.COMMON, ModConfig.SPEC);

        ModBuiltInResourcePacks.register();

        // 物品初始化依赖已注册的方块。
        ModBlocks.registerBlocks();
        ModItems.registerItems();
        ModCookeryBlocks.registerCookeryBlocks();
        // 拼盘方块须先于方块实体注册。
        ModBlockEntities.registerBlockEntities();
        ModMenuTypes.registerMenuTypes();
        ModCreativeModeTabs.registerCreativeModeTabs();
        ModSounds.registerSounds();
        ModRecipes.registerAll();
        ModEffects.registerEffects();
        ModEntities.registerEntities();
        ModStats.register();
        ModTriggers.register();
        ModCompostables.init();
        if (!FabricLoader.getInstance().isModLoaded("kaleidoscope_twilight")) {
            KTItems.registerKTItems();
        }

        KongmingLanternBlock.onCommonSetup();
        FirecrackerBlock.registerDispenserBehavior();
        YellowCroakerBucketRegister.register();

        ModNetwork.init();
        CreativeTabEventHandler.register();
        LavaSwimDamageEvents.register();
        ModTriggerEvents.register();
        YellowCroakerEvents.register();
        LootTableEvents.register();
        StrawBedSleepEvents.register();
        VillagerTradeEvents.register();
        MidAutumnEventHandler.register();
        KaleidoscopeDollIntegration.register();
        InstantSmeltingEventHandler.register();

        SoupBaseManager.registerMobSoupBase(id("yellow_croaker_bucket"), ModItems.YELLOW_CROAKER_BUCKET);

        CarryOnCompat.registerBlacklist();
        if (FabricLoader.getInstance().isModLoaded("create")) {
            CreateMovementChecks.register();
            // 让装置上的冰箱、泡菜坛和碗架继续运作。
            com.bmt.kaleidoscope_chinesefood.compat.create.CreateCompat.register();
            if (FabricLoader.getInstance().isModLoaded("kaleidoscope_contraption")) {
                KaleidoscopeContraptionCompat.register();
            }
        }
    }

    public static ResourceLocation id(String name) {
        return new ResourceLocation(MODID, name);
    }

    public static ResourceLocation fromNamespaceAndPath(String namespace, String id) {
        return new ResourceLocation(namespace, id);
    }
}
