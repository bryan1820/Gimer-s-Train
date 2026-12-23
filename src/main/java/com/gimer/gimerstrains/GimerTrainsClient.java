package com.gimer.gimerstrains;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = GimerTrains.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = GimerTrains.MOD_ID, value = Dist.CLIENT)
public class GimerTrainsClient {
    public GimerTrainsClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        GimerTrains.LOGGER.info("Gimer's Trains client setup complete");
    }
}
