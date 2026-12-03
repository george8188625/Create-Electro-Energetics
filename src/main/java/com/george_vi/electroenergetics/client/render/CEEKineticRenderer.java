package com.george_vi.electroenergetics.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Кинетический рендерер с дополнительной отрисовкой поверх вала (аналог старого renderSafe). */
public class CEEKineticRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T, CEEKineticRenderer.State<T>> {

    public CEEKineticRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State<T> createRenderState() {
        return new State<>();
    }

    @Override
    public void extractRenderState(T be, State<T> state, float tickProgress, Vec3 cameraPos, @Nullable CrumblingOverlay crumblingOverlay) {
        super.extractRenderState(be, state, tickProgress, cameraPos, crumblingOverlay);
        state.be = be;
        state.partialTicks = tickProgress;
        if (state.lightCoords == 0 && be.getLevel() != null)
            state.lightCoords = com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer.getLightCoords(be.getLevel(), be.getBlockPos());
    }

    @Override
    public void submit(State<T> state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
        super.submit(state, matrices, queue, cameraState);
        if (state.be != null && !state.be.isRemoved())
            renderExtra(state.be, state.partialTicks, matrices, queue, state.lightCoords, 0);
    }

    protected void renderExtra(T be, float partialTicks, PoseStack ms, SubmitNodeCollector queue, int light, int overlay) {
    }

    public static class State<T extends KineticBlockEntity> extends KineticBlockEntityRenderer.KineticRenderState {
        public T be;
        public float partialTicks;
    }
}
