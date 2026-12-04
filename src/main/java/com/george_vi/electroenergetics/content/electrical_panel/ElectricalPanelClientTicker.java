package com.george_vi.electroenergetics.content.electrical_panel;

import com.george_vi.electroenergetics.CEETags;
import com.george_vi.electroenergetics.content.electrical_panel.attachments.PanelAttachmentType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.client.content.trains.track.TrackBlockOutline;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ElectricalPanelClientTicker {

    public static float prevCoverAlpha;
    public static float coverAlpha;

    @Environment(EnvType.CLIENT)
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !(mc.hitResult instanceof BlockHitResult result))
            return;

        ItemStack heldItemStack = mc.player.getMainHandItem();

        // Cover See Through:
        float coverAlphaTarget = heldItemStack.is(CEETags.ELECTRICAL_PANEL_SEE_THROUGH) ? 0 : 1;

        if (!Float.isFinite(coverAlpha))
            coverAlpha = 1;

        prevCoverAlpha = coverAlpha;
        coverAlpha = LerpedFloat.Chaser.LINEAR.chase(coverAlpha, 0.3, coverAlphaTarget);

        if (!heldItemStack.is(CEETags.ELECTRICAL_PANEL_ATTACHMENT))
            return;

        Level level = mc.level;
        BlockPos targetPos = result.getBlockPos();
        BlockState targetState = level.getBlockState(targetPos);

        if (!(targetState.getBlock() instanceof ElectricalPanelBlock) ||
                result.getDirection() != targetState.getValue(ElectricalPanelBlock.FACING) ||
                !(level.getBlockEntity(targetPos) instanceof ElectricalPanelBlockEntity be))
            return;

        Direction facing = targetState.getValue(ElectricalPanelBlock.FACING);

        PanelAttachmentType attachmentType = PanelAttachmentType.getForItem(heldItemStack);
        if (attachmentType == null)
            return;

        Vec3 localClickPos = result.getLocation().subtract(Vec3.atLowerCornerOf(targetPos));
        ElectricalPanelSlot slot = be.getHoveringAttachmentIndex(localClickPos);
        if (slot != null)
            return;
        slot = attachmentType.mode.getSlot(facing, localClickPos, be.getAttachments());
        if (slot == null)
            return;

        AABB shape = slot.shape;

        Vec3 lowerCorner = VecHelper.rotateCentered(shape.getMinPosition(), -facing.toYRot() + 180, Direction.Axis.Y);
        Vec3 higherCorner = VecHelper.rotateCentered(shape.getMaxPosition(), -facing.toYRot() + 180, Direction.Axis.Y);

        shape = new AABB(
                lowerCorner.add(Vec3.atLowerCornerOf(targetPos)),
                higherCorner.add(Vec3.atLowerCornerOf(targetPos)));

        Outliner.getInstance().showAABB("CEEPanelPlacementOutline", shape, 3)
                .disableLineNormals();

    }

    @Environment(EnvType.CLIENT)
    public static boolean renderHighlightBlock(BlockHitResult target, PoseStack ms, SubmitNodeCollector queue, Vec3 camPos, BlockState state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return false;
        Level level = mc.level;
        BlockPos pos = target.getBlockPos();
        Vec3 localPos = Vec3.atLowerCornerOf(pos);
        Direction facing = state.getValue(ElectricalPanelBlock.FACING);
        if (target.getDirection() != facing || !(level.getBlockEntity(pos) instanceof ElectricalPanelBlockEntity be))
            return false;

        Vec3 localClickPos = target.getLocation().subtract(localPos);

        ElectricalPanelSlot slot = be.getHoveringAttachmentIndex(localClickPos);

        if (slot == null)
            return false;


        Vec3 rotatedClickPos = VecHelper.rotateCentered(localClickPos, facing.toYRot() + 180, Direction.Axis.Y);
        double x = rotatedClickPos.x;
        double y = rotatedClickPos.y;

        if (x < 2/16f || x > 14/16f || y < 2/16f || y > 14/16f)
            return false;

        ms.pushPose();
        ms.translate(localPos.x - camPos.x, localPos.y - camPos.y, localPos.z - camPos.z);
        AABB shape = slot.shape;

        Vec3 lowerCorner = VecHelper.rotateCentered(shape.getMinPosition(), -facing.toYRot() + 180, Direction.Axis.Y);
        Vec3 higherCorner = VecHelper.rotateCentered(shape.getMaxPosition(), -facing.toYRot() + 180, Direction.Axis.Y);

        shape = new AABB(lowerCorner, higherCorner);

        TrackBlockOutline.submitShape(Shapes.create(shape), ms, queue, 0x66000000, 2.5f);

        ms.popPose();

        return true;

    }
}
