package com.george_vi.electroenergetics.content.resistive_heater;

import com.george_vi.electroenergetics.client.render.CEEBlockEntityRenderer;

import net.minecraft.util.LightCoordsUtil;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

public class ResistiveHeaterRenderer extends CEEBlockEntityRenderer<ResistiveHeaterBlockEntity> {
    public ResistiveHeaterRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(ResistiveHeaterBlockEntity blockEntity, float partialTicks, PoseStack ms, SubmitNodeCollector queue, int light, int overlay) {

        float t = blockEntity.smoothHeat.getValue(partialTicks);


        SuperByteBuffer heatingElement = CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_HEATING_ELEMENT, blockEntity.getBlockState());
        heatingElement
                .rotateYCenteredDegrees(blockEntity.getBlockState().getValue(ResistiveHeaterBlock.FACING).toYRot())
                .light(light)
                .submit(ms, queue);
        // Цвет свечения показывает режим: тёплый оранжевый = heated, голубой = superheated (как у блейз-горелки)
        var level = blockEntity.getBlockState().getValue(ResistiveHeaterBlock.HEAT_LEVEL);
        if (t > 0.2) {
            int alpha = (int) Mth.clamp(((t - 0.2f)) * 255, 0, 127);
            int red, green, blue;
            switch (level) {
                case SEETHING -> { red = 110; green = 190; blue = 255; alpha = Math.max(alpha, 150); }
                case KINDLED -> { red = 255; green = 150; blue = 50; alpha = Math.max(alpha, 110); }
                default -> { red = 255; green = 70; blue = 40; }
            }
            CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_HEATING_ELEMENT_GLOW, blockEntity.getBlockState())
                    .rotateYCenteredDegrees(blockEntity.getBlockState().getValue(ResistiveHeaterBlock.FACING).toYRot())
                    .color(red, green, blue, alpha)
                    .disableDiffuse()
                    .light(light)
                    .submit(ms, queue);
        }
    }
}
