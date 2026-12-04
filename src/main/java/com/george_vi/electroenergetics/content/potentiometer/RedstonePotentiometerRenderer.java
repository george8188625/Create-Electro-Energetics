package com.george_vi.electroenergetics.content.potentiometer;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.george_vi.electroenergetics.client.render.CEEBlockEntityRenderer;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.catnip.theme.Color;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class RedstonePotentiometerRenderer extends CEEBlockEntityRenderer<RedstonePotentiometerBlockEntity> {

    public RedstonePotentiometerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(RedstonePotentiometerBlockEntity be, float partialTicks, PoseStack ms, SubmitNodeCollector queue, int light, int overlay) {

        int rot = 0;

        Direction facing = be.getBlockState().getValue(PotentiometerBlock.HORIZONTAL_FACING);

        if (facing == Direction.NORTH)
            rot = -135;
        else if (facing == Direction.SOUTH)
            rot = 45;
        else if (facing == Direction.EAST)
            rot = 135;
        else if (facing == Direction.WEST)
            rot = -45;

        float progress = be.smoothProgress.getValue(partialTicks);
        CachedBuffers.partial(CEEPartialModels.REDSTONE_POTENTIOMETER_DIAL, be.getBlockState())
                .center()
                .rotateYDegrees(progress * 270 + rot)
                .uncenter()
                .light(light)
                .submit(ms, queue);


        if (progress < 0.01)
            return;

        CachedBuffers.partial(CEEPartialModels.REDSTONE_POTENTIOMETER_REDSTONE, be.getBlockState())
                .center()
                .rotateYDegrees(-facing.toYRot() + 180)
                .uncenter()
                .light(light)
                .color(Color.mixColors(0x650101, 0xCD0000, progress))
                .submit(ms, queue);
    }
}
