package com.gimer.gimerstrains.items;

import com.gimer.gimerstrains.rails.TrackLookup;
import com.gimer.gimerstrains.registration.ModEntities;
import com.gimer.gimerstrains.trains.TrackMover;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class SteamLocomotiveItem extends Item {
    public SteamLocomotiveItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!TrackLookup.isTrack(level.getBlockState(pos))) {
            pos = pos.relative(context.getClickedFace());
        }
        if (!TrackLookup.isTrack(level.getBlockState(pos))) {
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) {
            var locomotive = ModEntities.STEAM_LOCOMOTIVE.get().create(server, EntitySpawnReason.SPAWN_ITEM_USE);
            if (locomotive == null) {
                return InteractionResult.FAIL;
            }
            locomotive.setPos(pos.getX() + 0.5D, pos.getY() + 0.0625D, pos.getZ() + 0.5D);
            locomotive.setFuel(0);
            locomotive.setWater(0);
            TrackMover.snapToTrack(locomotive);
            server.addFreshEntity(locomotive);
            level.gameEvent(GameEvent.ENTITY_PLACE, pos, GameEvent.Context.of(context.getPlayer()));
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.SUCCESS;
    }
}
