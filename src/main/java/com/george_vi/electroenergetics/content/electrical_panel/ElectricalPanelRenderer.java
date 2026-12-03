package com.george_vi.electroenergetics.content.electrical_panel;

import com.george_vi.electroenergetics.client.render.CEEBlockEntityRenderer;

import net.minecraft.util.LightCoordsUtil;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.george_vi.electroenergetics.content.electrical_panel.attachments.PanelAttachment;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

public class ElectricalPanelRenderer extends CEEBlockEntityRenderer<ElectricalPanelBlockEntity> {
    public ElectricalPanelRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(ElectricalPanelBlockEntity blockEntity, float partialTicks, PoseStack ms,
                              SubmitNodeCollector queue, int light, int overlay) {
        super.renderSafe(blockEntity, partialTicks, ms, buffer, light, overlay);

        PanelAttachment[] attachments = blockEntity.getAttachments();
        for (PanelAttachment attachment : attachments) {
            if (attachment == null)
                continue;
            ms.pushPose();
            attachment.render(blockEntity, partialTicks, ms, buffer, light, overlay);
            ms.popPose();
            if (attachment.label != null) {
                ms.pushPose();
                attachment.renderLabel(blockEntity, partialTicks, ms, buffer, light, overlay);
                ms.popPose();
            }
        }


        float coverAlpha = Mth.lerp(partialTicks, ElectricalPanelClientTicker.prevCoverAlpha, ElectricalPanelClientTicker.coverAlpha);

        if (coverAlpha != 0) {
            PartialModel panelCover = CEEPartialModels.PANEL_COVER;
            if (blockEntity.getBlockState().getBlock() instanceof ElectricalPanelBlock b && b.color != null)
                panelCover = CEEPartialModels.DYED_ELECTRICAL_PANEL_COVERS[b.color.ordinal()];

            CachedBuffers.partial(panelCover, blockEntity.getBlockState())
                    .rotateYCenteredDegrees(-blockEntity.getBlockState().getValue(ElectricalPanelBlock.FACING).toYRot() + 180)
                    .color(255, 255, 255, (int) (coverAlpha * 255))
                    .light(light)
                    .submit(ms, queue);
        }
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
