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
        float time = (blockEntity.getLevel() == null ? 0 : blockEntity.getLevel().getGameTime()) + partialTicks;
        float pw = blockEntity.smoothPowered.getValue(partialTicks);

        // Цвет раскала плавно зависит от сглаженного нагрева: тёмно-красный -> красный -> оранжевый -> жёлто-белый -> белый
        float[] hotc = heatColor(t);
        float glowK = Mth.clamp((t - 0.1f) / 0.15f, 0f, 1f);   // плавное появление свечения
        float pulse = t < 0.55f ? 0.8f + 0.2f * (float) Math.sin(time * 0.31f)          // разогрев: ~0.5 Гц
                : t < 0.9f ? 0.93f + 0.07f * (float) Math.sin(time * 0.63f)             // нагрето: мелкий пульс
                : 0.9f + 0.1f * (float) Math.sin(time * 0.38f);                         // белый накал: медленный

        // Плита: остаётся тёмным металлом; цвет лишь слегка отсвечивает по нему
        float tint = 0.35f * glowK;
        CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_HEATING_ELEMENT, state)
                .rotateYCenteredDegrees(yaw)
                .color((int) Mth.lerp(tint, 255, hotc[0]), (int) Mth.lerp(tint, 255, hotc[1]), (int) Mth.lerp(tint, 255, hotc[2]), 255)
                .light(glowK > 0.5f ? LightCoordsUtil.FULL_BRIGHT : light)
                .submit(ms, queue);
        // Свечение только на кромках и рёбрах (маска с вырезом)
        if (glowK > 0f) {
            float f = glowK * pulse * 0.9f;
            CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_HEATING_ELEMENT_GLOW, state)
                    .rotateYCenteredDegrees(yaw)
                    .color((int) (hotc[0] * f), (int) (hotc[1] * f), (int) (hotc[2] * f), 255)
                    .disableDiffuse()
                    .light(LightCoordsUtil.FULL_BRIGHT)
                    .submit(ms, queue);
        }

        // Отсвет раскалённой плиты на верхней грани корпуса (редкий пиксельный узор, только вырез)
        if (glowK > 0f) {
            float hf = glowK * pulse * 0.75f;
            CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_HALO, state)
                    .rotateYCenteredDegrees(yaw)
                    .color((int) (hotc[0] * hf), (int) (hotc[1] * hf), (int) (hotc[2] * hf), 255)
                    .disableDiffuse()
                    .light(LightCoordsUtil.FULL_BRIGHT)
                    .submit(ms, queue);
        }

        // Индикатор: тёмный (нет энергии) -> серо-белый (энергии мало) -> цвет раскала, всё плавными переходами
        float[] idle = {Mth.lerp(pw, 43, 190), Mth.lerp(pw, 46, 194), Mth.lerp(pw, 51, 200)};
        float ik = glowK;
        float ip = Mth.lerp(ik, 1f, pulse);
        int ir = (int) (Mth.lerp(ik, idle[0], hotc[0]) * ip);
        int ig = (int) (Mth.lerp(ik, idle[1], hotc[1]) * ip);
        int ib = (int) (Mth.lerp(ik, idle[2], hotc[2]) * ip);
        boolean glow = pw > 0.5f || ik > 0f;
        CachedBuffers.partial(CEEPartialModels.RESISTIVE_HEATER_INDICATOR, state)
                .rotateYCenteredDegrees(yaw)
                .color(Mth.clamp(ir, 0, 255), Mth.clamp(ig, 0, 255), Mth.clamp(ib, 0, 255), 255)
                .disableDiffuse()
                .light(glow ? LightCoordsUtil.FULL_BRIGHT : light)
                .submit(ms, queue);
    }

    private static final float[][] STOPS = {
            {0.10f, 122, 14, 14}, {0.30f, 176, 30, 16}, {0.50f, 220, 42, 26},
            {0.65f, 255, 122, 26}, {0.85f, 255, 170, 60}, {0.95f, 255, 232, 170}, {1.00f, 255, 244, 214}};

    /** Цвет раскала по нагреву t (0..1), плавная интерполяция между опорными точками. */
    static float[] heatColor(float t) {
        if (t <= STOPS[0][0]) return new float[]{STOPS[0][1], STOPS[0][2], STOPS[0][3]};
        for (int i = 1; i < STOPS.length; i++) {
            if (t <= STOPS[i][0]) {
                float k = (t - STOPS[i - 1][0]) / (STOPS[i][0] - STOPS[i - 1][0]);
                return new float[]{Mth.lerp(k, STOPS[i - 1][1], STOPS[i][1]), Mth.lerp(k, STOPS[i - 1][2], STOPS[i][2]), Mth.lerp(k, STOPS[i - 1][3], STOPS[i][3])};
            }
        }
        return new float[]{255, 255, 255};
    }
}
