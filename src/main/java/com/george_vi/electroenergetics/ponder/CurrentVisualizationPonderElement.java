package com.george_vi.electroenergetics.ponder;

import net.minecraft.util.LightCoordsUtil;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.foundation.QuadraticWireHelper;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNode;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.ponder.api.level.PonderLevel;
import com.zurrtum.create.client.ponder.foundation.element.AnimatedSceneElementBase;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class CurrentVisualizationPonderElement extends AnimatedSceneElementBase {
    final InWorldNode node1, node2;
    final float speed;
    final float sag;
    final float offset;
    final boolean valid;

    public CurrentVisualizationPonderElement(InWorldNode node1, InWorldNode node2, float speed, float sag, float offset, boolean valid) {
        this.node1 = node1;
        this.node2 = node2;
        this.speed = speed;
        this.sag = sag;
        this.offset = offset;
        this.valid = valid;
    }

    @Override
    protected void renderLast(net.minecraft.client.renderer.entity.EntityRenderDispatcher entityRenderManager, net.minecraft.client.renderer.item.ItemModelResolver itemModelManager, PonderLevel world, SubmitNodeCollector queue, net.minecraft.client.renderer.state.level.CameraRenderState cameraRenderState, com.mojang.blaze3d.vertex.PoseStack ms, float fade, float pt) {
        Vec3 pos1 = node1.getPosition(world);
        Vec3 pos2 = node2.getPosition(world);

        if (pos1 == null)
            pos1 = Vec3.atCenterOf(node1.sourcePos());
        if (pos2 == null)
            pos2 = Vec3.atCenterOf(node2.sourcePos());

        float progress = speed == 0 ? 0 : (AnimationTickHolder.getRenderTime(world) % (1 / (speed / 10)) + offset) * (speed / 10);

        if (speed < 0)
            progress = 1 - Math.abs(progress);
        List<Vec3> points = QuadraticWireHelper.cablePointsRaw(pos1, pos2, sag);
        for (int i = 0; i < points.size(); i++) {
            Vec3 point = points.get(i);
            Vec3 nextPoint = i == points.size() - 1 ? pos2 : points.get(i + 1);
            Vec3 position = VecHelper.lerp(progress, point, nextPoint);

            CachedBuffers.block(valid ? Blocks.CONCRETE.yellow().defaultBlockState() : Blocks.CONCRETE.red().defaultBlockState())
                    .translate(position)
                    .scale(0.1875f + 0.0001f)
                    .uncenter()
                    .disableDiffuse()
                    .light(LightCoordsUtil.FULL_BRIGHT)
                    .submit(ms, queue);
        }
    }
}
