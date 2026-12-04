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

        // Индикатор режима на боковых гранях: виден и тогда, когда сверху стоит чан и закрывает спираль.
        int ir = 0, ig = 0, ib = 0;
        switch (level) {
            case SEETHING -> { ir = 90; ig = 190; ib = 255; }                       // superheated: голубой
            case KINDLED -> { ir = 255; ig = 140; ib = 30; }                        // heated: оранжевый
            case FADING, SMOULDERING -> {                                           // разогрев: тёмно-красный, пульсирует
                float pulse = 0.55f + 0.45f * (float) Math.sin((blockEntity.getLevel() == null ? 0 : blockEntity.getLevel().getGameTime() + partialTicks) / 6.0);
                ir = (int) (200 * pulse); ig = (int) (30 * pulse); ib = (int) (20 * pulse);
            }
            default -> { }
        }
        if (ir + ig + ib > 0) {
            CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_INDICATOR, blockEntity.getBlockState())
                    .color(ir, ig, ib, 255)
                    .disableDiffuse()
                    .light(LightCoordsUtil.FULL_BRIGHT)
                    .submit(ms, queue);
        }
    }
}
