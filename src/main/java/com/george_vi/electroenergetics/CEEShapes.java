package com.george_vi.electroenergetics;

import com.zurrtum.create.AllShapes;
import com.zurrtum.create.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CEEShapes {
    public static final VoxelShaper CONNECTOR = shape(6,0, 6,10,10,10).forDirectional();
    public static final VoxelShaper CASING_5PX = shape(0,0, 0,16,5,16).forDirectional();

    public static final VoxelShaper CURRENT_TRANSFORMER_TOP = shape(3, 0, 3, 13, 18, 13).forAxis();
    public static final VoxelShaper CONNECTOR_SHORT = shape(6,0, 6,10,7,10).forDirectional();

    public static final VoxelShaper QUAD_CONNECTOR = shape(6,0, 1,10,7,15)
            .add(1, 0, 6, 15, 7, 10).forDirectional();

    public static final VoxelShaper ALTERNATOR_BRUSHES = shape(2,0, 2,14,11,14)
            .add(AllShapes.SIX_VOXEL_POLE.get(Direction.Axis.Y)).forDirectional();

    public static final VoxelShaper GROUND_ROD = shape(6,0, 6,10,5,10).forDirectional();

    public static final VoxelShaper TRANSFORMER = shape(1,0, 0,15,14,16).forHorizontal(Direction.NORTH);

    public static final VoxelShaper TRANSFORMER_CORE = shape(4, 0, 0, 12, 16, 13).add(2, 4, 2, 14, 12, 14)
            .forHorizontal(Direction.NORTH);

    public static final VoxelShaper VOLTAGE_REGULATOR = shape(3,0, 3,13,16,13)
            .add(-2, 0, 4.5, 3, 16, 11.5)
            .add(13, 0, 4.5, 18, 16, 11.5).forHorizontal(Direction.NORTH);

    public static final VoxelShape ELECTRIC_GAUGE_UP = shape(1,0, 0,15,2,16)
            .add(2,2, 0,14,14,16).build();

    public static final VoxelShaper BULB = shape(5,0, 5,11,10,11)
            .add(0,0, 6,16,5,10).forDirectional();

    public static final VoxelShaper BULB_ROLL = shape(5,0, 5,11,10,11)
            .add(6,0, 0,10,5,16).forDirectional();

    public static final VoxelShaper BULB_COMPACT = shape(5,0, 5,11,10,11).forDirectional();

    public static final VoxelShaper HV_CAPACITOR = shape(0,0, 3,16,16,13).forDirectional();
    public static final VoxelShaper HV_CAPACITOR_ROLL = shape(3,0, 0,13,16,16).forDirectional();

    public static final VoxelShaper DOUBLE_CONNECTOR = shape(1,0, 6,15,7,10).forDirectional();
    public static final VoxelShaper DOUBLE_CONNECTOR_DIAGONAL = shape(1,0, 1,15,7,15).forDirectional();
    public static final VoxelShaper DOUBLE_CONNECTOR_ROLL = shape(6,0, 1,10,7,15).forDirectional();
    public static final VoxelShaper DOUBLE_CONNECTOR_MEDIUM = shape(1,0, 6,15,10,10).forDirectional();
    public static final VoxelShaper DOUBLE_CONNECTOR_MEDIUM_ROLL = shape(6,0, 1,10,10,15).forDirectional();
    public static final VoxelShaper DOUBLE_CONNECTOR_LARGE = shape(-2,0, 6,18,19,10).forDirectional();
    public static final VoxelShaper DOUBLE_CONNECTOR_LARGE_ROLL = shape(6,0, -2,10,19,18).forDirectional();
    public static final VoxelShaper DOUBLE_CONNECTOR_LARGE_ANGLED = shape(-4,0, 6,20,18,10).forDirectional();
    public static final VoxelShaper DOUBLE_CONNECTOR_LARGE_ANGLED_ROLL = shape(6,0, -4,10,18,20).forDirectional();

    public static final VoxelShaper CUT_OFF_SWITCH = shape(4,0, 4,12,5,12)
            .add(0,0, 6,16,5,10).forDirectional();

    public static final VoxelShaper CUT_OFF_SWITCH_ROLL = shape(4,0, 4,12,5,12)
            .add(6,0, 0,10,5,16).forDirectional();

    public static final VoxelShaper DOUBLE_SWITCH = shape(2,0, 2,14,5,14).forDirectional();

    public static final VoxelShaper REDSTONE_RELAY = shape(2,0, 2,14,4,14).forDirectional();

    public static final VoxelShaper ENERGY_METER = shape(2,2, 9,14,14,16).forHorizontal(Direction.NORTH);

    public static final VoxelShaper ELECTRIC_MOTOR =
            shape(1,1, 1,15,11,15)
            .add(AllShapes.SIX_VOXEL_POLE.get(Direction.Axis.Y))
            .forDirectional();

    public static final VoxelShaper ELECTRIC_FAN = shape(0,6, 0,16,10,16)
            .add(5, 3, 5, 11, 11, 11).forDirectional();

    public static final VoxelShaper ELECTRIC_FAN_FORWARD = shape(0,12, 0,16,16,16)
            .add(5, 9, 5, 11, 17, 11).forDirectional();

    public static final VoxelShaper CONVERTER = shape(0, 0, 0, 16, 5, 16).forDirectional();

    public static final VoxelShaper POLE_MOUNT = shape(5, 13, 5, 11, 16, 11)
            .add(7, 5, 7, 9, 15, 22).forHorizontal(Direction.SOUTH);

    public static final VoxelShaper POLE_MOUNT_INVERTED = shape(5, 0, 5, 11, 3, 11)
            .add(7, 1, 7, 9, 11, 22).forHorizontal(Direction.SOUTH);

    public static final VoxelShaper PANTOGRAPH = shape(0, 1, -3, 16, 4, 19)
            .add(1, 0, -2, 15, 5, 18).forHorizontal(Direction.EAST);

    public static final VoxelShaper ELECTRONIC_8 = shape(6, 0, 4, 10, 4, 12).forDirectional();
    public static final VoxelShaper ELECTRONIC_8_ROLL = shape(4, 0, 6, 12, 4, 10).forDirectional();

    public static final VoxelShaper ELECTRONIC_10 = shape(3, 0, 6, 13, 4, 10).forDirectional();

    public static final VoxelShaper ELECTRONIC_10_ROLL = shape(6, 0, 3, 10, 4, 13).forDirectional();

    public static final VoxelShaper BUZZER = shape(5, 0, 5, 11, 4, 11).forDirectional();

    public static final VoxelShaper CAPACITOR = shape(4, 0, 4, 12, 10, 12).forDirectional();
    public static final VoxelShaper INDUCTOR = shape(4, 0, 4, 12, 15, 12).forDirectional();

    public static final VoxelShaper MOMENTARY_SWITCH = shape(1,0, 6,15,4,10).forDirectional();

    public static final VoxelShaper MOMENTARY_SWITCH_ROLL = shape(6,0, 1,10,4,15).forDirectional();

    public static final VoxelShaper INDICATOR_BULB_0_ROLL = shape(5, 0, 9, 11, 11, 15).forDirectional();
    public static final VoxelShaper INDICATOR_BULB_1_ROLL = shape(5, 0, 1, 11, 11, 7).forDirectional();
    public static final VoxelShaper INDICATOR_BULB_0 = shape(1, 0, 5, 7, 11, 11).forDirectional();
    public static final VoxelShaper INDICATOR_BULB_1 = shape(9, 0, 5, 15, 11, 11).forDirectional();

    public static final VoxelShaper WARNING_SIGN = shape(1,2, 0,15,14,2).forHorizontal(Direction.NORTH);

    public static final VoxelShaper POTENTIOMETER = shape(2, 0, 2, 14, 4, 14)
            .add(5, 4, 5, 11, 16, 11).forDirectional();

    public static final VoxelShaper REDSTONE_POTENTIOMETER = shape(2, 0, 2, 14, 4, 14)
            .add(5, 4, 5, 11, 7, 11).forDirectional();

    public static final VoxelShaper VARIAC = shape(2, 0, 2, 14, 4, 14)
            .add(3, 4, 3, 13, 10, 13)
            .add(5, 4, 5, 11, 16, 11).forDirectional();

    public static final VoxelShaper REDSTONE_VARIAC = shape(2, 0, 2, 14, 4, 14)
            .add(3, 4, 3, 13, 10, 13).forDirectional();

    public static final VoxelShaper CATENARY_HOLDER = shape(6, 0, 6, 10, 24, 10)
            .forAxis();

    public static final VoxelShaper CATENARY_HOLDER_LOW = shape(6, 0, 6, 10, 4, 10)
            .forAxis();

    public static final VoxelShaper RAIL_CONTACT_SHOE = shape(6,2, 14,10,10,16).forHorizontal(Direction.NORTH);

    public static final VoxelShaper RESISTIVE_HEATER = shape(2, 0, 2, 14, 9, 14).forDirectional();

    public static final VoxelShaper ACCUMULATOR_SINGLE_ROLL = shape(4, 0, 0, 12, 11, 16).forDirectional();

    public static final VoxelShaper ACCUMULATOR_SINGLE = shape(0, 0, 4, 16, 11, 12).forDirectional();

    public static final VoxelShaper ACCUMULATOR_OUTLINE_F = shape(0, 0, 0, 16, 11, 8).forDirectional();
    public static final VoxelShaper ACCUMULATOR_OUTLINE = shape(0, 0, 8, 16, 11, 16).forDirectional();
    public static final VoxelShaper ACCUMULATOR_OUTLINE_RF = shape(8, 0, 0, 16, 11, 16).forDirectional();
    public static final VoxelShaper ACCUMULATOR_OUTLINE_R = shape(0, 0, 0, 8, 11, 16).forDirectional();

    public static final VoxelShaper DUPLEX_WIRE_TERMINATION = shape(3, 0, 4, 13, 5, 12)
            .forDirectional();

    public static final VoxelShaper DUPLEX_WIRE_TERMINATION_ROLL = shape(4, 0, 3, 12, 5, 13)
            .forDirectional();


    private static VoxelShape cuboid(double x1, double y1, double z1, double x2, double y2, double z2) {
        return Block.box(x1, y1, z1, x2, y2, z2);
    }

    private static AllShapes.Builder shape(double x1, double y1, double z1, double x2, double y2, double z2) {
        return new AllShapes.Builder(cuboid(x1, y1, z1, x2, y2, z2));
    }
}
