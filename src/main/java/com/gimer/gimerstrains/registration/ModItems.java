package com.gimer.gimerstrains.registration;

import com.gimer.gimerstrains.GimerTrains;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GimerTrains.MOD_ID);

    public static final DeferredItem<Item> RAILWAY_MANUAL = ITEMS.registerSimpleItem("railway_manual");

    private ModItems() {
    }
}
