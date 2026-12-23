package com.gimer.gimerstrains.registration;

import com.gimer.gimerstrains.GimerTrains;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GimerTrains.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gimerstrains"))
                    .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
                    .icon(() -> ModItems.STEAM_LOCOMOTIVE.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.RAILWAY_MANUAL.get());
                        output.accept(ModItems.TRACK.get());
                        output.accept(ModItems.STATION_TRACK.get());
                        output.accept(ModItems.BRAKE_TRACK.get());
                        output.accept(ModItems.BOOSTER_TRACK.get());
                        output.accept(ModItems.STEAM_LOCOMOTIVE.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
