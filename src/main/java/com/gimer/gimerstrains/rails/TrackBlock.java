package com.gimer.gimerstrains.rails;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;

public class TrackBlock extends BaseRailBlock {
    public static final MapCodec<TrackBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TrackKindCodec.CODEC.fieldOf("kind").forGetter(TrackBlock::kind),
            propertiesCodec()
    ).apply(instance, TrackBlock::new));

    public static final EnumProperty<RailShape> SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;

    private static final ThreadLocal<TrackKind> CONSTRUCTING = new ThreadLocal<>();

    private final TrackKind kind;

    public TrackBlock(TrackKind kind, BlockBehaviour.Properties properties) {
        super(prepare(kind), properties);
        this.kind = kind;
        CONSTRUCTING.remove();
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(shapeProperty(), RailShape.NORTH_SOUTH)
                .setValue(WATERLOGGED, false));
    }

    private static boolean prepare(TrackKind kind) {
        CONSTRUCTING.set(kind);
        return kind != TrackKind.STANDARD;
    }

    public TrackKind kind() {
        return this.kind;
    }

    protected EnumProperty<RailShape> shapeProperty() {
        TrackKind current = this.kind != null ? this.kind : CONSTRUCTING.get();
        return current == TrackKind.STANDARD ? BlockStateProperties.RAIL_SHAPE : SHAPE;
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return CODEC;
    }

    @Override
    public Property<RailShape> getShapeProperty() {
        return this.shapeProperty();
    }

    @Override
    protected BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rotation) {
        return state.setValue(this.shapeProperty(), this.rotate(state.getValue(this.shapeProperty()), rotation));
    }

    @Override
    protected BlockState mirror(BlockState state, net.minecraft.world.level.block.Mirror mirror) {
        return state.setValue(this.shapeProperty(), this.mirror(state.getValue(this.shapeProperty()), mirror));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(this.shapeProperty(), WATERLOGGED);
    }

    private static final class TrackKindCodec {
        private static final com.mojang.serialization.Codec<TrackKind> CODEC =
                com.mojang.serialization.Codec.STRING.xmap(TrackKind::valueOf, TrackKind::name);
    }
}
