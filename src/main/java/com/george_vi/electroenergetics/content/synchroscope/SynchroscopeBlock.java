package com.george_vi.electroenergetics.content.synchroscope;

import net.minecraft.util.RandomSource;

import net.minecraft.world.level.ScheduledTickAccess;

import net.minecraft.world.level.LevelReader;

import com.george_vi.electroenergetics.CEEBlockEntityTypes;
import com.george_vi.electroenergetics.CEENodeConfigurations;
import com.george_vi.electroenergetics.CEEShapes;
import com.george_vi.electroenergetics.CEESimulatedDevices;
import com.george_vi.electroenergetics.foundation.CEELang;
import com.george_vi.electroenergetics.foundation.base.SimpleElectricalDeviceBlock;
import com.george_vi.electroenergetics.devices.device.SimulatedDeviceType;
import com.george_vi.electroenergetics.foundation.redstone.DirectionalAnalogOutputBlock;
import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.foundation.block.IBE;
import com.zurrtum.create.foundation.block.ProperWaterloggedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class SynchroscopeBlock extends SimpleElectricalDeviceBlock<SynchroscopeDevice> implements IWrenchable, IBE<SynchroscopeBlockEntity>, ProperWaterloggedBlock, DirectionalAnalogOutputBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public SynchroscopeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public SimulatedDeviceType<SynchroscopeDevice> getDevice() {
        return CEESimulatedDevices.SYNCHROSCOPE.get();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CEEShapes.ENERGY_METER.get(state.getValue(FACING));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withWater(defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()), context);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        updateWater(level, scheduledTickAccess, state, pos);
        return state;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return fluidState(state);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof SynchroscopeBlockEntity be)
            return Mth.clamp(be.redstoneSignal, 0, 15);
        return 0;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction dir) {
        if (level.getBlockEntity(pos) instanceof SynchroscopeBlockEntity be) {
            Direction facing = state.getValue(FACING);
            Axis facingAxis = facing.getAxis();

            Direction side = dir.getOpposite();
            Axis sideAxis = side.getAxis();

            int signal;
            if (sideAxis.isVertical() || sideAxis == facingAxis) {
                signal = be.redstoneSignal;
            } else if (side == facing.getClockWise()) {
                signal = be.cwRedstoneSignal;
            } else { // counterclockwise
                signal = be.ccwRedstoneSignal;
            }

            return Mth.clamp(signal, 0, 15);
        }
        return 0;
    }

    @Override
    public Map<Integer, Vec3> getNodePositions(Level level, BlockPos pos, BlockState state) {
        return CEENodeConfigurations.TRI_POLAR_METERING.getNodes(state.getValue(FACING));
    }

    @Override
    public @Nullable Vec3 getNodePosition(Level level, BlockPos pos, BlockState state, int id) {
        return CEENodeConfigurations.TRI_POLAR_METERING.getNodePos(state.getValue(FACING), id);
    }

    @Override
    public MutableComponent getNodeLabel(Level level, BlockPos pos, BlockState state, int id) {
        int i = id % 3;
        return i == 0 ? CEELang.nodeLabel("phase_1") :
                i == 1 ? CEELang.nodeLabel("phase_2") :
                        CEELang.nodeLabel("phase_3");
    }

    @Override
    public Class<SynchroscopeBlockEntity> getBlockEntityClass() {
        return SynchroscopeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SynchroscopeBlockEntity> getBlockEntityType() {
        return CEEBlockEntityTypes.SYNCHROSCOPE.get();
    }
}
