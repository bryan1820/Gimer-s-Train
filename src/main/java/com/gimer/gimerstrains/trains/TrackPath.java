package com.gimer.gimerstrains.trains;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public final class TrackPath {
    private static final double RAIL_Y = 0.0625D;

    private TrackPath() {
    }

    public static Vec3i[] exits(RailShape shape) {
        return switch (shape) {
            case NORTH_SOUTH -> new Vec3i[] {new Vec3i(0, 0, -1), new Vec3i(0, 0, 1)};
            case EAST_WEST -> new Vec3i[] {new Vec3i(-1, 0, 0), new Vec3i(1, 0, 0)};
            case ASCENDING_EAST -> new Vec3i[] {new Vec3i(-1, -1, 0), new Vec3i(1, 0, 0)};
            case ASCENDING_WEST -> new Vec3i[] {new Vec3i(-1, 0, 0), new Vec3i(1, -1, 0)};
            case ASCENDING_NORTH -> new Vec3i[] {new Vec3i(0, 0, -1), new Vec3i(0, -1, 1)};
            case ASCENDING_SOUTH -> new Vec3i[] {new Vec3i(0, -1, -1), new Vec3i(0, 0, 1)};
            case SOUTH_EAST -> new Vec3i[] {new Vec3i(0, 0, 1), new Vec3i(1, 0, 0)};
            case SOUTH_WEST -> new Vec3i[] {new Vec3i(0, 0, 1), new Vec3i(-1, 0, 0)};
            case NORTH_WEST -> new Vec3i[] {new Vec3i(0, 0, -1), new Vec3i(-1, 0, 0)};
            case NORTH_EAST -> new Vec3i[] {new Vec3i(0, 0, -1), new Vec3i(1, 0, 0)};
        };
    }

    public static double length(RailShape shape) {
        if (shape.isSlope()) {
            return Math.sqrt(2.0D);
        }
        if (isCurve(shape)) {
            return Math.PI * 0.25D;
        }
        return 1.0D;
    }

    public static boolean isCurve(RailShape shape) {
        return shape == RailShape.SOUTH_EAST
                || shape == RailShape.SOUTH_WEST
                || shape == RailShape.NORTH_WEST
                || shape == RailShape.NORTH_EAST;
    }

    public static Vec3 point(BlockPos pos, RailShape shape, double t) {
        double clamped = Mth.clamp(t, 0.0D, 1.0D);
        double x = pos.getX();
        double y = pos.getY() + RAIL_Y;
        double z = pos.getZ();
        return switch (shape) {
            case NORTH_SOUTH -> new Vec3(x + 0.5D, y, z + clamped);
            case EAST_WEST -> new Vec3(x + clamped, y, z + 0.5D);
            case ASCENDING_EAST -> new Vec3(x + clamped, y + clamped, z + 0.5D);
            case ASCENDING_WEST -> new Vec3(x + clamped, y + (1.0D - clamped), z + 0.5D);
            case ASCENDING_NORTH -> new Vec3(x + 0.5D, y + (1.0D - clamped), z + clamped);
            case ASCENDING_SOUTH -> new Vec3(x + 0.5D, y + clamped, z + clamped);
            case SOUTH_EAST -> arc(x + 1.0D, y, z + 1.0D, Math.PI, Math.PI * 1.5D, clamped);
            case SOUTH_WEST -> arc(x, y, z + 1.0D, 0.0D, -Math.PI * 0.5D, clamped);
            case NORTH_WEST -> arc(x, y, z, 0.0D, Math.PI * 0.5D, clamped);
            case NORTH_EAST -> arc(x + 1.0D, y, z, Math.PI, Math.PI * 0.5D, clamped);
        };
    }

    public static Vec3 tangent(BlockPos pos, RailShape shape, double t) {
        Vec3 a = point(pos, shape, Mth.clamp(t - 0.02D, 0.0D, 1.0D));
        Vec3 b = point(pos, shape, Mth.clamp(t + 0.02D, 0.0D, 1.0D));
        Vec3 delta = b.subtract(a);
        double length = delta.length();
        return length < 1.0E-6D ? new Vec3(0.0D, 0.0D, 1.0D) : delta.scale(1.0D / length);
    }

    public static float yaw(BlockPos pos, RailShape shape, double t, boolean forward) {
        Vec3 delta = tangent(pos, shape, t);
        if (!forward) {
            delta = delta.scale(-1.0D);
        }
        return (float) (Mth.atan2(-delta.x, delta.z) * (180.0D / Math.PI));
    }

    public static double closestT(BlockPos pos, RailShape shape, Vec3 position) {
        double bestT = 0.0D;
        double best = Double.MAX_VALUE;
        for (int i = 0; i <= 24; i++) {
            double t = i / 24.0D;
            double dist = point(pos, shape, t).distanceToSqr(position);
            if (dist < best) {
                best = dist;
                bestT = t;
            }
        }
        return bestT;
    }

    private static Vec3 arc(double cx, double y, double cz, double start, double end, double t) {
        double angle = start + (end - start) * t;
        return new Vec3(cx + Math.cos(angle) * 0.5D, y, cz + Math.sin(angle) * 0.5D);
    }
}
