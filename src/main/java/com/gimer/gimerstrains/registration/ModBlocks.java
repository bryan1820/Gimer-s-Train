package com.gimer.gimerstrains.registration;

import com.gimer.gimerstrains.GimerTrains;
import com.gimer.gimerstrains.rails.TrackBlock;
import com.gimer.gimerstrains.rails.TrackKind;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GimerTrains.MOD_ID);

    public static final DeferredBlock<TrackBlock> TRACK = track("track", TrackKind.STANDARD);
    public static final DeferredBlock<TrackBlock> STATION_TRACK = track("station_track", TrackKind.STATION);
    public static final DeferredBlock<TrackBlock> BRAKE_TRACK = track("brake_track", TrackKind.BRAKE);
    public static final DeferredBlock<TrackBlock> BOOSTER_TRACK = track("booster_track", TrackKind.BOOSTER);

    private static DeferredBlock<TrackBlock> track(String name, TrackKind kind) {
        return BLOCKS.registerBlock(name, properties -> new TrackBlock(kind, properties), ModBlocks::trackProperties);
    }

    private static BlockBehaviour.Properties trackProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .noCollision()
                .noOcclusion()
                .strength(0.7F)
                .sound(SoundType.METAL);
    }

    private ModBlocks() {
    }
}
