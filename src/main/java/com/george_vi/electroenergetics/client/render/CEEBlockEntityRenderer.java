package com.george_vi.electroenergetics.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Адаптер к схеме рендера 26.2 («извлечь состояние -> отправить на отрисовку»), сохраняющий привычный вид
 * {@code renderSafe(be, partialTicks, ms, queue, light, overlay)}. Рисуем через {@code SuperByteBuffer.submit(ms, queue)}.
 * BlockEntity читается в момент отправки (оба шага выполняются в клиентском потоке).
 */
public abstract class CEEBlockEntityRenderer<T extends SmartBlockEntity> extends SmartBlockEntityRenderer<T, CEEBlockEntityRenderer.State<T>> {

    public CEEBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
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
    }

    @Override
    public void submit(State<T> state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
        super.submit(state, matrices, queue, cameraState);
        if (state.be != null && !state.be.isRemoved())
            renderSafe(state.be, state.partialTicks, matrices, queue, state.lightCoords, 0);
    }

    protected abstract void renderSafe(T be, float partialTicks, PoseStack ms, SubmitNodeCollector queue, int light, int overlay);

    public static class State<T extends SmartBlockEntity> extends SmartBlockEntityRenderer.SmartRenderState {
        public T be;
        public float partialTicks;
    }
}
