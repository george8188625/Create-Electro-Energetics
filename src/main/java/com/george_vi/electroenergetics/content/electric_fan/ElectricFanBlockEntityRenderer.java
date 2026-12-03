package com.george_vi.electroenergetics.content.electric_fan;

import com.george_vi.electroenergetics.client.render.CEEBlockEntityRenderer;

import net.minecraft.util.LightCoordsUtil;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public class ElectricFanBlockEntityRenderer extends CEEBlockEntityRenderer<ElectricFanBlockEntity> {
    public ElectricFanBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(ElectricFanBlockEntity blockEntity, float partialTicks, PoseStack ms, SubmitNodeCollector queue, int light, int overlay) {
        BlockState state = blockEntity.getBlockState();

        Direction facing = blockEntity.getBlockState().getValue(ElectricFanBlock.FACING);
        CachedBuffers.partial(CEEPartialModels.ELECTRIC_FAN_BLADE, state)
                .light(light)
                .rotateXCenteredDegrees(facing == Direction.DOWN ? 180 : facing.getAxis().isHorizontal() ? 270 : 0)
                .rotateZCenteredDegrees(facing.getAxis().isHorizontal() ? (int) -facing.toYRot() + 180 : 0)
                .rotateYCenteredDegrees(Mth.lerp(partialTicks, blockEntity.prevRotation, blockEntity.rotation))
                .translate(0, state.getValue(ElectricFanBlock.FORWARD) ? 6/16f : 0, 0)
                .submit(ms, queue);
    }
}
