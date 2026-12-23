package com.gimer.gimerstrains.locomotives;

import com.gimer.gimerstrains.GimerTrainsConfig;
import com.gimer.gimerstrains.rails.TrackKind;
import com.gimer.gimerstrains.rails.TrackLookup;
import com.gimer.gimerstrains.registration.ModItems;
import com.gimer.gimerstrains.trains.TrackMover;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class SteamLocomotiveEntity extends VehicleEntity {
    private static final EntityDataAccessor<Float> DATA_SPEED = SynchedEntityData.defineId(SteamLocomotiveEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_FUEL = SynchedEntityData.defineId(SteamLocomotiveEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_WATER = SynchedEntityData.defineId(SteamLocomotiveEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FORWARD = SynchedEntityData.defineId(SteamLocomotiveEntity.class, EntityDataSerializers.BOOLEAN);

    public static final int MAX_FUEL = 3200;
    public static final int MAX_WATER = 3200;
    private static final float MAX_SPEED = 0.22F;
    private static final float ACCELERATION = 0.008F;
    private static final float BRAKE = 0.016F;

    private boolean forward = true;
    private boolean reversing;
    private float wheelAngle;

    public SteamLocomotiveEntity(EntityType<? extends SteamLocomotiveEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_SPEED, 0.0F);
        entityData.define(DATA_FUEL, 0);
        entityData.define(DATA_WATER, 0);
        entityData.define(DATA_FORWARD, true);
    }

    @Override
    public void tick() {
        super.tick();
        this.wheelAngle += this.getSpeed() * 4.0F;
        if (!this.level().isClientSide()) {
            this.serverTick();
        }
    }

    private void serverTick() {
        TrackMover.snapToTrack(this);
        float throttle = this.readThrottle();
        BlockPos rail = TrackLookup.findRail(this.level(), this).orElse(null);
        TrackKind kind = rail == null ? TrackKind.STANDARD : TrackLookup.kind(this.level(), rail);
        float speed = this.getSpeed();
        boolean powered = this.hasPower() || !GimerTrainsConfig.CONSUME_FUEL.get();

        if (!powered) {
            speed = approach(speed, 0.0F, BRAKE);
        } else if (throttle > 0.0F) {
            this.forward = true;
            this.reversing = false;
            speed = approach(speed, Math.min(MAX_SPEED, kind.speedLimit()), ACCELERATION * kind.accelerationScale());
        } else if (throttle < 0.0F) {
            if (!this.reversing && speed > 0.02F) {
                speed = approach(speed, 0.0F, BRAKE);
            } else {
                if (!this.reversing) {
                    this.setYRot(this.getYRot() + 180.0F);
                    this.reversing = true;
                }
                this.forward = false;
                speed = approach(speed, Math.min(MAX_SPEED, kind.speedLimit()) * 0.6F, ACCELERATION * kind.accelerationScale());
            }
        } else {
            this.reversing = false;
            speed = approach(speed, 0.0F, kind.brakes() || kind.stationStop() ? BRAKE * 1.6F : BRAKE * 0.45F);
        }

        if (kind.brakes()) {
            speed = approach(speed, 0.0F, BRAKE);
        }
        if (kind.stationStop() && throttle == 0.0F) {
            speed = approach(speed, 0.0F, BRAKE * 1.8F);
        }
        if (speed > kind.speedLimit()) {
            speed = kind.speedLimit();
        }

        this.setSpeed(speed);
        this.entityData.set(DATA_FORWARD, this.forward);

        if (speed > 0.001F) {
            TrackMover.MoveResult result = TrackMover.move(this, speed);
            if (result != TrackMover.MoveResult.MOVED) {
                this.setSpeed(0.0F);
            } else if (powered && GimerTrainsConfig.CONSUME_FUEL.get()) {
                this.consume();
            }
        }

        if (this.hasPower() && this.tickCount % 6 == 0) {
            this.spawnSmoke();
        }

        this.setDeltaMovement(Vec3.ZERO);
    }

    private float readThrottle() {
        if (this.getFirstPassenger() instanceof ServerPlayer player) {
            Input input = player.getLastClientInput();
            if (input.forward()) {
                return 1.0F;
            }
            if (input.backward()) {
                return -1.0F;
            }
        }
        return 0.0F;
    }

    private void consume() {
        if (this.tickCount % 10 != 0) {
            return;
        }
        this.setFuel(Math.max(0, this.getFuel() - 1));
        this.setWater(Math.max(0, this.getWater() - 1));
    }

    public boolean hasPower() {
        return this.getFuel() > 0 && this.getWater() > 0;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.tryRefuel(player, hand, stack)) {
            return InteractionResult.SUCCESS;
        }
        if (!this.level().isClientSide() && !player.isSecondaryUseActive()) {
            player.startRiding(this);
        }
        return InteractionResult.SUCCESS;
    }

    private boolean tryRefuel(Player player, InteractionHand hand, ItemStack stack) {
        if (stack.is(Items.WATER_BUCKET) && this.getWater() < MAX_WATER) {
            if (!this.level().isClientSide()) {
                this.setWater(Math.min(MAX_WATER, this.getWater() + 1000));
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
            }
            return true;
        }
        int fuel = fuelValue(stack);
        if (fuel > 0 && this.getFuel() < MAX_FUEL) {
            if (!this.level().isClientSide()) {
                this.setFuel(Math.min(MAX_FUEL, this.getFuel() + fuel));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return true;
        }
        return false;
    }

    private static int fuelValue(ItemStack stack) {
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
            return 400;
        }
        if (stack.is(ItemTags.LOGS) || stack.is(ItemTags.PLANKS)) {
            return 120;
        }
        return 0;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof LivingEntity passenger ? passenger : null;
    }

    @Override
    public boolean isClientAuthoritative() {
        return false;
    }

    @Override
    protected boolean isLocalClientAuthoritative() {
        return false;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        // Local +Z is the locomotive nose. The cab sits toward the rear, so the seat uses negative Z.
        return new Vec3(0.0D, 0.91D, -0.62D).yRot(-this.getYRot() * ((float) Math.PI / 180.0F));
    }

    private void spawnSmoke() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        float yaw = this.getYRot() * ((float) Math.PI / 180.0F);
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double x = this.getX() + forwardX * 0.72D;
        double y = this.getY() + 1.42D;
        double z = this.getZ() + forwardZ * 0.72D;
        // Rise from the chimney so the cab window stays clear.
        server.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 1, 0.01D, 0.12D, 0.01D, 0.04D);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.STEAM_LOCOMOTIVE.get();
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.setFuel(input.getIntOr("Fuel", 0));
        this.setWater(input.getIntOr("Water", 0));
        this.setSpeed(input.getFloatOr("Speed", 0.0F));
        this.forward = input.getBooleanOr("Forward", true);
        this.entityData.set(DATA_FORWARD, this.forward);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("Fuel", this.getFuel());
        output.putInt("Water", this.getWater());
        output.putFloat("Speed", this.getSpeed());
        output.putBoolean("Forward", this.forward);
    }

    public float getSpeed() {
        return this.entityData.get(DATA_SPEED);
    }

    public float getWheelAngle(float partialTick) {
        return this.wheelAngle + this.getSpeed() * 4.0F * partialTick;
    }

    public void setSpeed(float speed) {
        this.entityData.set(DATA_SPEED, speed);
    }

    public int getFuel() {
        return this.entityData.get(DATA_FUEL);
    }

    public void setFuel(int fuel) {
        this.entityData.set(DATA_FUEL, fuel);
    }

    public int getWater() {
        return this.entityData.get(DATA_WATER);
    }

    public void setWater(int water) {
        this.entityData.set(DATA_WATER, water);
    }

    public boolean isForward() {
        return this.entityData.get(DATA_FORWARD);
    }

    private static float approach(float value, float target, float step) {
        if (value < target) {
            return Math.min(target, value + step);
        }
        return Math.max(target, value - step);
    }
}
