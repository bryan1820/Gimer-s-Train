package com.gimer.gimerstrains.gametest;

import java.util.function.Consumer;

import com.gimer.gimerstrains.GimerTrains;
import com.gimer.gimerstrains.items.SteamLocomotiveItem;
import com.gimer.gimerstrains.locomotives.SteamLocomotiveEntity;
import com.gimer.gimerstrains.rails.TrackLookup;
import com.gimer.gimerstrains.registration.ModBlocks;
import com.gimer.gimerstrains.registration.ModEntities;
import com.gimer.gimerstrains.registration.ModItems;
import com.gimer.gimerstrains.trains.TrackMover;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = GimerTrains.MOD_ID)
public final class ModGameTests {
    public static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, GimerTrains.MOD_ID);

    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STRAIGHT =
            TEST_FUNCTIONS.register("steam_follows_straight_track", () -> ModGameTests::straightTrack);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CURVE =
            TEST_FUNCTIONS.register("steam_follows_curve", () -> ModGameTests::curveTrack);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SLOPE =
            TEST_FUNCTIONS.register("steam_climbs_slope", () -> ModGameTests::slopeTrack);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FUEL =
            TEST_FUNCTIONS.register("steam_needs_fuel", () -> ModGameTests::needsFuel);
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLACE =
            TEST_FUNCTIONS.register("steam_places_on_track", () -> ModGameTests::placesOnTrack);

    private static final Input FORWARD = new Input(true, false, false, false, false, false, false);

    private ModGameTests() {
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                id("default"),
                new TestEnvironmentDefinition.AllOf(java.util.List.of())
        );
        register(event, environment, "steam_follows_straight_track", 160);
        register(event, environment, "steam_follows_curve", 200);
        register(event, environment, "steam_climbs_slope", 200);
        register(event, environment, "steam_needs_fuel", 60);
        register(event, environment, "steam_places_on_track", 40);
    }

    private static void register(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> environment, String name, int maxTicks) {
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, id("rail_yard"), maxTicks, 5, true);
        event.registerTest(id(name), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(name)), data));
    }

    private static void straightTrack(GameTestHelper helper) {
        layStraight(helper);
        SteamLocomotiveEntity loco = spawnFueled(helper, new BlockPos(4, 2, 3));
        ServerPlayer driver = drive(helper, loco);
        double startZ = loco.getZ();
        helper.succeedWhen(() -> {
            driver.setLastClientInput(FORWARD);
            helper.assertTrue(TrackLookup.findRail(helper.getLevel(), loco).isPresent(), "locomotive left the track");
            helper.assertTrue(loco.getZ() > startZ + 3.0D, "locomotive did not advance along the straight track");
            helper.assertTrue(Math.abs(loco.getX() - (helper.absolutePos(new BlockPos(4, 2, 3)).getX() + 0.5D)) < 0.35D, "locomotive drifted off the straight track");
        });
    }

    private static void curveTrack(GameTestHelper helper) {
        for (int z = 2; z <= 6; z++) {
            placeTrack(helper, 4, 2, z, RailShape.NORTH_SOUTH);
        }
        placeTrack(helper, 4, 2, 7, RailShape.SOUTH_EAST);
        for (int x = 5; x <= 10; x++) {
            placeTrack(helper, x, 2, 7, RailShape.EAST_WEST);
        }
        SteamLocomotiveEntity loco = spawnFueled(helper, new BlockPos(4, 2, 3));
        ServerPlayer driver = drive(helper, loco);
        BlockPos corner = helper.absolutePos(new BlockPos(8, 2, 7));
        helper.succeedWhen(() -> {
            driver.setLastClientInput(FORWARD);
            helper.assertTrue(TrackLookup.findRail(helper.getLevel(), loco).isPresent(), "locomotive left the curved track");
            helper.assertTrue(loco.getX() > corner.getX() + 0.2D, "locomotive did not follow the curve onto the east-west track");
            helper.assertTrue(Math.abs(loco.getZ() - (corner.getZ() + 0.5D)) < 0.45D, "locomotive left the east-west track after the curve");
        });
    }

    private static void slopeTrack(GameTestHelper helper) {
        placeTrack(helper, 4, 2, 2, RailShape.NORTH_SOUTH);
        placeTrack(helper, 4, 2, 3, RailShape.NORTH_SOUTH);
        placeTrack(helper, 4, 2, 4, RailShape.ASCENDING_SOUTH);
        helper.setBlock(4, 2, 5, Blocks.STONE);
        placeTrack(helper, 4, 3, 5, RailShape.NORTH_SOUTH);
        placeTrack(helper, 4, 3, 6, RailShape.NORTH_SOUTH);
        placeTrack(helper, 4, 3, 7, RailShape.NORTH_SOUTH);
        SteamLocomotiveEntity loco = spawnFueled(helper, new BlockPos(4, 2, 2));
        ServerPlayer driver = drive(helper, loco);
        double startY = loco.getY();
        helper.succeedWhen(() -> {
            driver.setLastClientInput(FORWARD);
            helper.assertTrue(TrackLookup.findRail(helper.getLevel(), loco).isPresent(), "locomotive left the slope");
            helper.assertTrue(loco.getY() > startY + 0.7D, "locomotive did not climb the slope");
            helper.assertTrue(loco.getZ() > helper.absolutePos(new BlockPos(4, 3, 6)).getZ(), "locomotive did not continue past the slope");
        });
    }

    private static void needsFuel(GameTestHelper helper) {
        layStraight(helper);
        SteamLocomotiveEntity loco = spawn(helper, new BlockPos(4, 2, 3));
        ServerPlayer driver = drive(helper, loco);
        double startZ = loco.getZ();
        helper.startSequence()
                .thenExecuteFor(40, () -> driver.setLastClientInput(FORWARD))
                .thenExecute(() -> helper.assertTrue(Math.abs(loco.getZ() - startZ) < 0.2D, "locomotive moved without fuel and water"))
                .thenSucceed();
    }

    private static void placesOnTrack(GameTestHelper helper) {
        layStraight(helper);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BlockPos rail = helper.absolutePos(new BlockPos(4, 2, 4));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.STEAM_LOCOMOTIVE.get()));
        SteamLocomotiveItem item = ModItems.STEAM_LOCOMOTIVE.get();
        item.useOn(new net.minecraft.world.item.context.UseOnContext(
                helper.getLevel(),
                player,
                InteractionHand.MAIN_HAND,
                player.getItemInHand(InteractionHand.MAIN_HAND),
                new BlockHitResult(Vec3.atCenterOf(rail), Direction.UP, rail, false)
        ));
        helper.succeedWhen(() -> helper.assertTrue(
                !helper.getLevel().getEntities(ModEntities.STEAM_LOCOMOTIVE.get(), new net.minecraft.world.phys.AABB(rail).inflate(2.0D), loco -> true).isEmpty(),
                "locomotive item did not place an entity on the track"
        ));
    }

    private static void layStraight(GameTestHelper helper) {
        for (int z = 2; z <= 12; z++) {
            placeTrack(helper, 4, 2, z, RailShape.NORTH_SOUTH);
        }
    }

    private static void placeTrack(GameTestHelper helper, int x, int y, int z, RailShape shape) {
        helper.setBlock(x, y - 1, z, Blocks.STONE);
        var track = ModBlocks.TRACK.get().defaultBlockState().setValue(ModBlocks.TRACK.get().getShapeProperty(), shape);
        helper.setBlock(new BlockPos(x, y, z), track);
    }

    private static SteamLocomotiveEntity spawnFueled(GameTestHelper helper, BlockPos relative) {
        SteamLocomotiveEntity loco = spawn(helper, relative);
        loco.setFuel(SteamLocomotiveEntity.MAX_FUEL);
        loco.setWater(SteamLocomotiveEntity.MAX_WATER);
        return loco;
    }

    private static SteamLocomotiveEntity spawn(GameTestHelper helper, BlockPos relative) {
        SteamLocomotiveEntity loco = helper.spawn(ModEntities.STEAM_LOCOMOTIVE.get(), relative);
        TrackMover.snapToTrack(loco);
        loco.setYRot(0.0F);
        TrackMover.snapToTrack(loco);
        return loco;
    }

    private static ServerPlayer drive(GameTestHelper helper, SteamLocomotiveEntity loco) {
        ServerPlayer driver = helper.makeMockServerPlayerInLevel();
        driver.startRiding(loco);
        driver.setLastClientInput(FORWARD);
        return driver;
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(GimerTrains.MOD_ID, path);
    }
}
