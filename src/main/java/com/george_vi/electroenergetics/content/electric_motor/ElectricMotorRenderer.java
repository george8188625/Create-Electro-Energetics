package com.george_vi.electroenergetics.content.electric_motor;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

public class ElectricMotorRenderer extends KineticBlockEntityRenderer<ElectricMotorBlockEntity> {
    public ElectricMotorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(ElectricMotorBlockEntity be, BlockState state) {
        return CachedBuffers.partialFacing(CEEPartialModels.ELECTRIC_MOTOR_SHAFT, state);
    }
}
