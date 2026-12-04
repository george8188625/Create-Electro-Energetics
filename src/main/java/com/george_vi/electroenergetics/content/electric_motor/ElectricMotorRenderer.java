package com.george_vi.electroenergetics.content.electric_motor;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.george_vi.electroenergetics.client.render.CEEKineticRenderer;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

public class ElectricMotorRenderer extends CEEKineticRenderer<ElectricMotorBlockEntity> {
    public ElectricMotorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(ElectricMotorBlockEntity be, State<ElectricMotorBlockEntity> state) {
        return CachedBuffers.partialFacing(CEEPartialModels.ELECTRIC_MOTOR_SHAFT, be.getBlockState());
    }
}
