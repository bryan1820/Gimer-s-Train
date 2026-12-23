package com.gimer.gimerstrains;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class GimerTrainsConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue MAX_TRAIN_LENGTH = BUILDER
            .comment("Maximum number of vehicles in one coupled train, including the locomotive.")
            .defineInRange("maxTrainLength", 16, 1, 64);

    public static final ModConfigSpec.BooleanValue CONSUME_FUEL = BUILDER
            .comment("When true, locomotives consume fuel or electricity while moving.")
            .define("consumeFuel", true);

    static final ModConfigSpec SPEC = BUILDER.build();

    private GimerTrainsConfig() {
    }
}
