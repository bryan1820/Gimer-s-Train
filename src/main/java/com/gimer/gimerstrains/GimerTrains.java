package com.gimer.gimerstrains;

import org.slf4j.Logger;

import com.gimer.gimerstrains.gametest.ModGameTests;
import com.gimer.gimerstrains.registration.ModBlocks;
import com.gimer.gimerstrains.registration.ModCreativeTabs;
import com.gimer.gimerstrains.registration.ModEntities;
import com.gimer.gimerstrains.registration.ModItems;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(GimerTrains.MOD_ID)
public class GimerTrains {
    public static final String MOD_ID = "gimerstrains";
    public static final Logger LOGGER = LogUtils.getLogger();

    public GimerTrains(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModGameTests.TEST_FUNCTIONS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, GimerTrainsConfig.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Gimer's Trains loaded for Minecraft 26.1.2");
    }
}
