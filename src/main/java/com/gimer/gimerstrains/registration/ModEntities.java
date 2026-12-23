package com.gimer.gimerstrains.registration;

import com.gimer.gimerstrains.GimerTrains;
import com.gimer.gimerstrains.locomotives.SteamLocomotiveEntity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(GimerTrains.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SteamLocomotiveEntity>> STEAM_LOCOMOTIVE =
            ENTITIES.registerEntityType(
                    "steam_locomotive",
                    SteamLocomotiveEntity::new,
                    MobCategory.MISC,
                    builder -> builder.sized(0.98F, 2.3F).eyeHeight(1.6F).clientTrackingRange(10).updateInterval(1)
            );

    private ModEntities() {
    }
}
