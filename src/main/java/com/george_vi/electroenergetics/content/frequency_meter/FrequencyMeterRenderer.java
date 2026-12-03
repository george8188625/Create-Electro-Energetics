package com.george_vi.electroenergetics.content.frequency_meter;

import com.george_vi.electroenergetics.client.render.CEEBlockEntityRenderer;

import net.minecraft.util.LightCoordsUtil;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class FrequencyMeterRenderer extends CEEBlockEntityRenderer<FrequencyMeterBlockEntity> {
    public FrequencyMeterRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(FrequencyMeterBlockEntity blockEntity, float partialTicks, PoseStack ms, SubmitNodeCollector queue, int light, int overlay) {
        super.renderSafe(blockEntity, partialTicks, ms, buffer, light, overlay);

        float r = blockEntity.smoothFrequency.getValue(partialTicks);

        r *= -6.75f ;

        CachedBuffers.partial(CEEPartialModels.SYNCHROSCOPE_DIAL, blockEntity.getBlockState())
                .light(light)
                .rotateYCenteredDegrees(-blockEntity.getBlockState().getValue(FrequencyMeterBlock.FACING).toYRot())
                .translate(0.5f, 0.5f, 7.5f/16f)
                .rotateZDegrees(r + 135)
                .submit(ms, queue);

    }
}
