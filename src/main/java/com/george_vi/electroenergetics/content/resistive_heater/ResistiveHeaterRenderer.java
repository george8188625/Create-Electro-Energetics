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


        var state = blockEntity.getBlockState();
        float yaw = state.getValue(ResistiveHeaterBlock.FACING).toYRot();
        var level = state.getValue(ResistiveHeaterBlock.HEAT_LEVEL);

        CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_HEATING_ELEMENT, state)
                .rotateYCenteredDegrees(yaw)
                .light(light)
                .submit(ms, queue);

        // Раскалённость верхней плиты: полупрозрачное свечение поверх, цвет по режиму
        if (t > 0.12f) {
            // Чем выше нагрев, тем ярче: от тускло-красного «тлеющего» металла к цвету режима.
            float k = Mth.clamp((t - 0.12f) / 0.5f, 0f, 1f);
            float hot = 0.55f + 0.45f * k;
            int red, green, blue;
            switch (level) {
                case SEETHING -> { red = 120; green = 200; blue = 255; hot = Math.max(hot, 0.9f); }
                case KINDLED -> { red = 255; green = 150; blue = 45; hot = Math.max(hot, 0.85f); }
                default -> { red = 255; green = 55; blue = 25; }
            }
            CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_HEATING_ELEMENT_GLOW, state)
                    .rotateYCenteredDegrees(yaw)
                    .color((int) (red * hot), (int) (green * hot), (int) (blue * hot), 255)
                    .disableDiffuse()
                    .light(LightCoordsUtil.FULL_BRIGHT)
                    .submit(ms, queue);
        }

        // Индикатор по центру корпуса: белый = под напряжением, но нагрева нет; тёмный = нет энергии;
        // красный (светится) = разогрев; оранжевый = нагрето; синий = перегрето.
        int ir, ig, ib;
        boolean glow = true;
        switch (level) {
            case SEETHING -> { ir = 90; ig = 190; ib = 255; }
            case KINDLED -> { ir = 255; ig = 140; ib = 30; }
            case FADING, SMOULDERING -> {
                float pulse = 0.75f + 0.25f * (float) Math.sin((blockEntity.getLevel() == null ? 0 : blockEntity.getLevel().getGameTime() + partialTicks) / 5.0);
                ir = (int) (255 * pulse); ig = (int) (35 * pulse); ib = (int) (25 * pulse);
            }
            default -> {
                if (blockEntity.powered) { ir = 245; ig = 245; ib = 245; }
                else { ir = 38; ig = 38; ib = 42; glow = false; }
            }
        }
        CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_INDICATOR, state)
                .rotateYCenteredDegrees(yaw)
                .color(ir, ig, ib, 255)
                .disableDiffuse()
                .light(glow ? LightCoordsUtil.FULL_BRIGHT : light)
                .submit(ms, queue);
    }
}
