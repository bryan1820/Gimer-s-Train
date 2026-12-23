package com.gimer.gimerstrains.trains;

import java.util.Optional;

import com.gimer.gimerstrains.rails.TrackLookup;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public final class TrackMover {
    private TrackMover() {
    }

    public static boolean snapToTrack(Entity entity) {
        Optional<BlockPos> rail = TrackLookup.findRail(entity.level(), entity);
        if (rail.isEmpty()) {
            return false;
        }
        BlockPos pos = rail.get();
        RailShape shape = TrackLookup.shape(entity.level(), pos);
        double t = TrackPath.closestT(pos, shape, entity.position());
        Vec3 point = TrackPath.point(pos, shape, t);
        entity.setPos(point.x, point.y, point.z);
        Vec3 tangent = TrackPath.tangent(pos, shape, t);
        if (horizontalDot(heading(entity), tangent) < 0.0D) {
            tangent = tangent.scale(-1.0D);
        }
        orient(entity, tangent);
        return true;
    }

    public static MoveResult move(Entity entity, double speed) {
        Level level = entity.level();
        Optional<BlockPos> rail = TrackLookup.findRail(level, entity);
        if (rail.isEmpty()) {
            return MoveResult.DERAILED;
        }

        BlockPos pos = rail.get();
        double remaining = Math.abs(speed);
        boolean moved = false;
        int guard = 0;
        Vec3 heading = heading(entity);
        while (remaining > 1.0E-4D && guard++ < 16) {
            if (!TrackLookup.isTrack(level.getBlockState(pos))) {
                break;
            }
            RailShape shape = TrackLookup.shape(level, pos);
            double length = TrackPath.length(shape);
            double t = TrackPath.closestT(pos, shape, entity.position());
            Vec3 tangent = TrackPath.tangent(pos, shape, t);
            boolean increasing = horizontalDot(heading, tangent) >= 0.0D;
            double room = increasing ? (1.0D - t) * length : t * length;
            double step = Math.min(remaining, Math.max(room, 0.0D));
            double nextT = increasing ? t + step / length : t - step / length;
            nextT = Mth.clamp(nextT, 0.0D, 1.0D);
            Vec3 point = TrackPath.point(pos, shape, nextT);
            Vec3 travel = TrackPath.tangent(pos, shape, nextT);
            if (!increasing) {
                travel = travel.scale(-1.0D);
            }
            entity.setPos(point.x, point.y, point.z);
            orient(entity, travel);
            heading = heading(entity);
            remaining -= step;
            moved = moved || step > 1.0E-5D;

            if (remaining <= 1.0E-4D) {
                break;
            }
            if ((increasing && nextT < 0.999D) || (!increasing && nextT > 0.001D)) {
                break;
            }

            BlockPos next = nextRail(level, pos, shape, increasing);
            if (next == null) {
                remaining = 0.0D;
                break;
            }
            pos = next;
            RailShape nextShape = TrackLookup.shape(level, pos);
            double entryT = entryT(pos, nextShape, entity.position());
            Vec3 entry = TrackPath.point(pos, nextShape, entryT);
            entity.setPos(entry.x, entry.y, entry.z);
            Vec3 nextTangent = TrackPath.tangent(pos, nextShape, entryT);
            if (horizontalDot(heading, nextTangent) < 0.0D) {
                nextTangent = nextTangent.scale(-1.0D);
            }
            orient(entity, nextTangent);
            heading = heading(entity);
        }
        return moved ? MoveResult.MOVED : MoveResult.BLOCKED;
    }

    private static double entryT(BlockPos pos, RailShape shape, Vec3 position) {
        Vec3 start = TrackPath.point(pos, shape, 0.0D);
        Vec3 end = TrackPath.point(pos, shape, 1.0D);
        return start.distanceToSqr(position) <= end.distanceToSqr(position) ? 0.0D : 1.0D;
    }

    private static BlockPos nextRail(Level level, BlockPos pos, RailShape shape, boolean increasing) {
        Vec3i exit = TrackPath.exits(shape)[increasing ? 1 : 0];
        BlockPos column = pos.offset(exit.getX(), 0, exit.getZ());
        int[] heights = exit.getY() != 0 ? new int[] {exit.getY(), 0, 1, -1} : new int[] {0, 1, -1};
        for (int dy : heights) {
            BlockPos candidate = column.offset(0, dy, 0);
            if (TrackLookup.isTrack(level.getBlockState(candidate)) && connectsBack(level, candidate, pos)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean connectsBack(Level level, BlockPos candidate, BlockPos origin) {
        RailShape shape = TrackLookup.shape(level, candidate);
        for (Vec3i exit : TrackPath.exits(shape)) {
            BlockPos column = candidate.offset(exit.getX(), 0, exit.getZ());
            if (column.getX() == origin.getX() && column.getZ() == origin.getZ() && Math.abs(column.getY() - origin.getY()) <= 1) {
                return true;
            }
            if (column.getX() == origin.getX() && column.getZ() == origin.getZ() && Math.abs(candidate.getY() - origin.getY()) <= 1) {
                return true;
            }
        }
        return false;
    }

    private static Vec3 heading(Entity entity) {
        float yaw = entity.getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
    }

    private static double horizontalDot(Vec3 a, Vec3 b) {
        return a.x * b.x + a.z * b.z;
    }

    private static void orient(Entity entity, Vec3 travel) {
        double horizontal = Math.sqrt(travel.x * travel.x + travel.z * travel.z);
        if (horizontal < 1.0E-4D && Math.abs(travel.y) < 1.0E-4D) {
            return;
        }
        entity.setYRot((float) (Mth.atan2(-travel.x, travel.z) * (180.0D / Math.PI)));
        entity.setXRot((float) (-Mth.atan2(travel.y, Math.max(horizontal, 1.0E-4D)) * (180.0D / Math.PI)));
    }

    public enum MoveResult {
        MOVED,
        BLOCKED,
        DERAILED
    }
}
