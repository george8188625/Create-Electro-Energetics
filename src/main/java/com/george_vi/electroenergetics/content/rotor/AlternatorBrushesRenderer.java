package com.george_vi.electroenergetics.content.rotor;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.george_vi.electroenergetics.client.render.CEEKineticRenderer;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

public class AlternatorBrushesRenderer extends CEEKineticRenderer<AlternatorBrushesBlockEntity> {
    public AlternatorBrushesRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(AlternatorBrushesBlockEntity be, State<AlternatorBrushesBlockEntity> state) {
        return CachedBuffers.partialFacing(CEEPartialModels.ALTERNATOR_BRUSHES_SHAFT, be.getBlockState());
    }
}
