package com.george_vi.electroenergetics.content.wire;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.List;

public abstract class WireAttachmentType {
    public abstract float getWidth(WireAttachment attachment);

    public abstract float getHeight(WireAttachment attachment);

    @Environment(EnvType.CLIENT)
    public abstract void render(PoseStack pose, SubmitNodeCollector queue, WireAttachment attachment, Vec3 pos, int light, float pitch);

    @Environment(EnvType.CLIENT)
    public void render(PoseStack pose, SubmitNodeCollector queue, LevelRenderer levelRenderer, WireAttachment attachment, Vec3 pos, int light, float pitch) {
        render(pose, queue, attachment, pos, light, pitch);
    };

    @Environment(EnvType.CLIENT)
    public void renderChain(PoseStack pose, SubmitNodeCollector queue, int light) {
        CachedBuffers.partial(CEEPartialModels.ATTACHMENT_CHAIN, Blocks.ANDESITE.defaultBlockState())
                .light(light)
                .submit(pose, queue);
    }

    public abstract List<ItemStack> getDrops(WireAttachment attachment, Level level);

    public List<ItemStack> getItemRequirements(WireAttachment attachment) {
        return List.of(ItemStack.EMPTY);
    }

    public static class Empty extends WireAttachmentType {
        @Override
        public float getWidth(WireAttachment attachment) {
            return 0;
        }

        @Override
        public float getHeight(WireAttachment attachment) {
            return 0;
        }

        @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
        @Override
        public void render(PoseStack pose, SubmitNodeCollector queue, WireAttachment attachment, Vec3 pos, int light, float pitch) {

        }

        @Override
        public List<ItemStack> getDrops(WireAttachment attachment, Level level) {
            return List.of();
        }
    }
}
