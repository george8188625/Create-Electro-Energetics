package com.george_vi.electroenergetics.content.synchroscope;

import com.george_vi.electroenergetics.client.render.CEEBlockEntityRenderer;

import net.minecraft.util.LightCoordsUtil;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

public class SynchroscopeRenderer extends CEEBlockEntityRenderer<SynchroscopeBlockEntity> {
    public SynchroscopeRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(SynchroscopeBlockEntity blockEntity, float partialTicks, PoseStack ms, SubmitNodeCollector queue, int light, int overlay) {
        super.renderSafe(blockEntity, partialTicks, ms, buffer, light, overlay);
//        float r = AngleHelper.angleLerp(Mth.clamp((blockEntity.counter + partialTicks - 1) / blockEntity.tickLength, 0, 1.1f), blockEntity.prevPhaseOffset, blockEntity.phaseOffset);
        float r = blockEntity.smoothPhase.getValue(partialTicks);
        float r1 = blockEntity.phaseOffset;
//        float r = AngleHelper.angleLerp(partialTicks, blockEntity.prevPhaseOffset, blockEntity.phaseOffset);
        CachedBuffers.partial(CEEPartialModels.SYNCHROSCOPE_DIAL, blockEntity.getBlockState())
                .light(light)
                .rotateYCenteredDegrees(-blockEntity.getBlockState().getValue(SynchroscopeBlock.FACING).toYRot())
                .translate(0.5f, 0.5f, 7.5f/16f)
                .rotateZDegrees(r)
                .submit(ms, queue);
//
//        CachedBuffers.partial(CEEPartialModels.SYNCHROSCOPE_DIAL, blockEntity.getBlockState())
//                .light(light)
//                .rotateYCenteredDegrees(-blockEntity.getBlockState().getValue(SynchroscopeBlock.FACING).toYRot())
//                .translate(0.5f, 0.5f, 7.5f/16f)
//                .color(255, 0, 0, 0)
//                .rotateZDegrees(r1)
//                .submit(ms, queue);

    }
}
