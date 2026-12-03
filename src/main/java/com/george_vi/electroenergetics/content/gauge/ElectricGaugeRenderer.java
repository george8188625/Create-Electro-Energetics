package com.george_vi.electroenergetics.content.gauge;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.client.AllPartialModels;
import com.george_vi.electroenergetics.client.render.CEEBlockEntityRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public class ElectricGaugeRenderer extends CEEBlockEntityRenderer<ElectricGaugeBlockEntity> {
    public final boolean voltmeter;

    ElectricGaugeRenderer(BlockEntityRendererProvider.Context context, boolean voltmeter) {
        super(context);
        this.voltmeter = voltmeter;
    }

    public static ElectricGaugeRenderer voltmeter(BlockEntityRendererProvider.Context context) {
        return new ElectricGaugeRenderer(context, true);
    }

    public static ElectricGaugeRenderer ammeter(BlockEntityRendererProvider.Context context) {
        return new ElectricGaugeRenderer(context, false);
    }

    @Override
    protected void renderSafe(ElectricGaugeBlockEntity be, float partialTicks, PoseStack ms, SubmitNodeCollector queue, int light, int overlay) {
        BlockState gaugeState = be.getBlockState();

        PartialModel partialModel = (voltmeter ? AllPartialModels.GAUGE_HEAD_SPEED : AllPartialModels.GAUGE_HEAD_STRESS);
        SuperByteBuffer headBuffer =
                CachedBuffers.partial(partialModel, gaugeState);
        SuperByteBuffer dialBuffer = CachedBuffers.partial(AllPartialModels.GAUGE_DIAL, gaugeState);

        float dialPivot = 5.75f / 16;
        float progress = Mth.lerp(partialTicks, be.prevDialState, be.dialState);

        for (Direction facing : Iterate.directions) {
            if (!((ElectricGaugeBlock) gaugeState.getBlock()).shouldRenderHeadOnFace(be.getLevel(), be.getBlockPos(), gaugeState,
                    facing))
                continue;

                        rotateBufferTowards(dialBuffer, facing).translate(0, dialPivot, dialPivot)
                    .rotate((float) (Math.PI / 2 * -progress), Direction.EAST)
                    .translate(0, -dialPivot, -dialPivot)
                    .light(light)
                    .submit(ms, queue);
            rotateBufferTowards(headBuffer, facing).light(light)
                    .submit(ms, queue);
        }
    }

    protected SuperByteBuffer rotateBufferTowards(SuperByteBuffer queue, Direction target) {
        return queue.rotateCentered((float) ((-target.toYRot() - 90) / 180 * Math.PI), Direction.UP);
    }
}
