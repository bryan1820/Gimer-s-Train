package com.gimer.gimerstrains.registration;

import com.gimer.gimerstrains.GimerTrains;
import com.gimer.gimerstrains.items.SteamLocomotiveItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GimerTrains.MOD_ID);

    public static final DeferredItem<Item> RAILWAY_MANUAL = ITEMS.registerSimpleItem("railway_manual");
    public static final DeferredItem<BlockItem> TRACK = ITEMS.registerSimpleBlockItem(ModBlocks.TRACK);
    public static final DeferredItem<BlockItem> STATION_TRACK = ITEMS.registerSimpleBlockItem(ModBlocks.STATION_TRACK);
    public static final DeferredItem<BlockItem> BRAKE_TRACK = ITEMS.registerSimpleBlockItem(ModBlocks.BRAKE_TRACK);
    public static final DeferredItem<BlockItem> BOOSTER_TRACK = ITEMS.registerSimpleBlockItem(ModBlocks.BOOSTER_TRACK);
    public static final DeferredItem<SteamLocomotiveItem> STEAM_LOCOMOTIVE = ITEMS.registerItem(
            "steam_locomotive",
            SteamLocomotiveItem::new,
            properties -> properties.stacksTo(1)
    );

    private ModItems() {
    }
}
