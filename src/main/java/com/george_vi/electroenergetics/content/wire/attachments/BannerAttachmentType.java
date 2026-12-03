package com.george_vi.electroenergetics.content.wire.attachments;

import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.content.wire.WireAttachment;
import com.george_vi.electroenergetics.content.wire.WireAttachmentType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.zurrtum.create.client.flywheel.lib.transform.PoseTransformStack;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.List;

public class BannerAttachmentType extends WireAttachmentType {
    @Override
    public float getWidth(WireAttachment attachment) {
        return 1f;
    }

    @Override
    public float getHeight(WireAttachment attachment) {
        return 2f;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void render(PoseStack pose, SubmitNodeCollector queue, WireAttachment attachment, Vec3 pos, int light, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return;

        BannerPatternLayers pattern = null;
        if (attachment.data.contains("Pattern"))
            pattern = BannerPatternLayers.CODEC
                    .parse(mc.level.registryAccess().createSerializationContext(NbtOps.INSTANCE), attachment.data.get("Pattern"))
                    .resultOrPartial(s -> LogUtils.getLogger().error("Failed to parse banner patterns: '{}'", s))
                    .orElse(null);

        if (pattern == null)
            pattern = BannerPatternLayers.EMPTY;
        net.minecraft.client.model.object.banner.BannerFlagModel flag = new net.minecraft.client.model.object.banner.BannerFlagModel(mc.getEntityModels().bakeLayer(ModelLayers.STANDING_BANNER_FLAG));
        DyeColor color = DyeColor.byName(attachment.data.getStringOr("BaseColor", ""), DyeColor.WHITE);

        PoseTransformStack msr = TransformStack.of(pose);
        msr.pushPose();
        msr.rotateXDegrees(180);
        msr.rotateYDegrees(90.1f);
        renderChain(pose, queue, light);
        msr.popPose();
        msr.scale(0.66f);

        msr.translate(0, 0.375, 0.07);
        BannerRenderer.submitPatterns(mc.getAtlasManager(), pose, queue, light, OverlayTexture.NO_OVERLAY, flag, 0f, true, color, pattern, null);
        msr.translate(0, 0, -0.07);
        msr.rotateYDegrees(180);
        msr.translate(0, 0, 0.07);
        BannerRenderer.submitPatterns(mc.getAtlasManager(), pose, queue, light, OverlayTexture.NO_OVERLAY, flag, 0f, true, color, pattern, null);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void render(PoseStack pose, SubmitNodeCollector queue, LevelRenderer levelRenderer, WireAttachment attachment, Vec3 pos, int light, float pitch) {
        Frustum frustum = com.george_vi.electroenergetics.client.WireRenderer.frustum();
        if (frustum == null) return;
        if (!frustum.isVisible(AABB.ofSize(pos, 1.2f, 4, 1.2f).setMaxY(pos.y())))
            return;

        render(pose, queue, attachment, pos, light, pitch);
    }

    @Override
    public List<ItemStack> getDrops(WireAttachment attachment, Level level) {
        BannerPatternLayers pattern = null;
        if (attachment.data.contains("Pattern"))
            pattern = BannerPatternLayers.CODEC
                    .parse(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), attachment.data.get("Pattern"))
                    .resultOrPartial(s -> LogUtils.getLogger().error("Failed to parse banner patterns: '{}'", s))
                    .orElse(null);
        if (pattern == null)
            pattern = BannerPatternLayers.EMPTY;

        DyeColor color = DyeColor.byName(attachment.data.getStringOr("BaseColor", ""), DyeColor.WHITE);
        ItemStack stack = net.minecraft.world.level.block.Blocks.BANNER.pick(color).asItem().getDefaultInstance();
        stack.set(DataComponents.BANNER_PATTERNS, pattern);
        return List.of(stack);
    }

    @Override
    public List<ItemStack> getItemRequirements(WireAttachment attachment) {
        BannerPatternLayers pattern = null;
        if (attachment.data.contains("Pattern"))
            pattern = BannerPatternLayers.CODEC
                    .parse(NbtOps.INSTANCE, attachment.data.get("Pattern"))
                    .resultOrPartial(s -> LogUtils.getLogger().error("Failed to parse banner patterns: '{}'", s))
                    .orElse(null);
        if (pattern == null)
            pattern = BannerPatternLayers.EMPTY;

        DyeColor color = DyeColor.byName(attachment.data.getStringOr("BaseColor", ""), DyeColor.WHITE);
        ItemStack stack = net.minecraft.world.level.block.Blocks.BANNER.pick(color).asItem().getDefaultInstance();
        stack.set(DataComponents.BANNER_PATTERNS, pattern);
        return List.of(stack);
    }
}
