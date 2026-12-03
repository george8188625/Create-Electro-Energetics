package com.george_vi.electroenergetics.content.potentiometer;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.george_vi.electroenergetics.client.render.CEEKineticRenderer;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class PotentiometerRenderer extends CEEKineticRenderer<PotentiometerBlockEntity> {

    public PotentiometerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderExtra(PotentiometerBlockEntity be, float partialTicks, PoseStack ms, SubmitNodeCollector queue, int light, int overlay) {

        BlockState state = getRenderedBlockState(be);

        int rot = 0;

        Direction facing = state.getValue(PotentiometerBlock.HORIZONTAL_FACING);

        if (facing == Direction.NORTH)
            rot = -135;
        else if (facing == Direction.SOUTH)
            rot = 45;
        else if (facing == Direction.EAST)
            rot = 135;
        else if (facing == Direction.WEST)
            rot = -45;

        CachedBuffers.partial(CEEPartialModels.POTENTIOMETER_DIAL, state)
                .center()
                .rotateYDegrees(be.smoothProgress.getValue(partialTicks) * 270 + rot)
                .uncenter()
                .light(light)
                .submit(ms, queue);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(PotentiometerBlockEntity be, State<PotentiometerBlockEntity> state) {
        return CachedBuffers.partialFacing(CEEPartialModels.POTENTIOMETER_SHAFT, be.getBlockState(), Direction.WEST);
    }
}
