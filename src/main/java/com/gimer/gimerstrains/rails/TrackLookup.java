package com.gimer.gimerstrains.rails;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

public final class TrackLookup {
    private TrackLookup() {
    }

    public static boolean isTrack(BlockState state) {
        return state.getBlock() instanceof BaseRailBlock && BaseRailBlock.isRail(state);
    }

    public static Optional<BlockPos> findRail(Level level, Entity entity) {
        BlockPos base = entity.blockPosition();
        if (isTrack(level.getBlockState(base))) {
            return Optional.of(base);
        }
        if (isTrack(level.getBlockState(base.below()))) {
            return Optional.of(base.below());
        }
        if (isTrack(level.getBlockState(base.above()))) {
            return Optional.of(base.above());
        }
        return Optional.empty();
    }

    public static RailShape shape(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BaseRailBlock rail) {
            return rail.getRailDirection(state, level, pos, null);
        }
        return RailShape.NORTH_SOUTH;
    }

    public static TrackKind kind(Level level, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() instanceof TrackBlock track) {
            return track.kind();
        }
        return TrackKind.STANDARD;
    }
}
