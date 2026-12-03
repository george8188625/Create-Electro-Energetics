package com.george_vi.electroenergetics.content.electrical_panel.special_interaction;

import net.minecraft.core.component.DataComponents;
import net.minecraft.client.renderer.SubmitNodeCollector;

import com.george_vi.electroenergetics.CEEPartialModels;
import com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelBlockEntity;
import com.george_vi.electroenergetics.content.electrical_panel.attachments.PanelAttachment;
import com.george_vi.electroenergetics.content.electrical_panel.attachments.PanelAttachmentType;
import com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLink;
import com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLinkable;
import com.george_vi.electroenergetics.content.wire_spool.EmptySpoolItem;
import com.george_vi.electroenergetics.content.wire_spool.WireSpoolItem;
import com.george_vi.electroenergetics.foundation.CEEHoldInteractionHandler;
import com.george_vi.electroenergetics.simulation.BridgeCollector;
import com.george_vi.electroenergetics.simulation.SimulationResults;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.catnip.lang.Lang;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AnalogLeverPanelAttachment extends PanelAttachment implements ElectricalPanelLink, IAnalogPanelAttachment, IHoldStatusPanelAttachment {
    public int prevRedstoneSignal = -1;
    public int redstoneSignal;

    public DyeColor color;
    Style style = Style.LEVER;
    public boolean returnToZero = false;
    public boolean holding = false;

    // Rendering
    public float leverAngle = 0;
    public float prevLeverAngle = 0;

    public AnalogLeverPanelAttachment(PanelAttachmentType type) {
        super(type);
    }

    @net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
    @Override
    public void render(ElectricalPanelBlockEntity be, float partialTicks, PoseStack ms,
                       SubmitNodeCollector queue, int light, int overlay) {
        transformPose(ms, be);

        renderLinkAntenna(be, ms, queue, light);

        CachedBuffers.partial(miniature() || slot.isSixth() ?
                        CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER_SMOL :
                        CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER, be.getBlockState())
                .light(light)
                .submit(ms, queue);

        float angle = Mth.lerp(partialTicks, prevLeverAngle, leverAngle);

        if (style.lever != null) {
            CachedBuffers.partial(style.lever, be.getBlockState())
                    .translate(5 / 16f, 8 / 16f, 10 / 16f)
                    .rotateXDegrees(angle)
                    .translate(miniature() ? -6 / 16f : -5 / 16f, -8 / 16f, -10 / 16f)
                    .light(light)
                    .submit(ms, queue);
        }

        if (color == null)
            CachedBuffers.partial(style.leverHead, be.getBlockState())
                    .translate(5 / 16f, 8 / 16f, 10 / 16f)
                    .rotateXDegrees(angle)
                    .translate(miniature() ? -6 / 16f : -5 / 16f, -8 / 16f, -10 / 16f)
                    .light(light)
                    .submit(ms, queue);
        else
            CachedBuffers.partial(style.leverHeadDyeable, be.getBlockState())
                    .translate(5 / 16f, 8 / 16f, 10 / 16f)
                    .rotateXDegrees(angle)
                    .translate(miniature() ? -6 / 16f : -5 / 16f, -8 / 16f, -10 / 16f)
                    .color(color.getFireworkColor())
                    .light(light)
                    .submit(ms, queue);
    }

    @Override
    public void tickClient(ElectricalPanelBlockEntity be) {
        prevLeverAngle = leverAngle;
        float target = Math.clamp(redstoneSignal / 15f, 0f, 1f) * 90 - 45;

        leverAngle = Mth.lerp(0.5f, leverAngle, target);

        if (prevRedstoneSignal != redstoneSignal) {
            prevRedstoneSignal = redstoneSignal;
            updateLinkState(0, Mth.clamp(redstoneSignal, 0, 15));
        }
    }

    @Override
    public void preTick(BridgeCollector bridges) {
        if (returnToZero && !holding && redstoneSignal != 0) {
            if (redstoneSignal > 0)
                redstoneSignal = Math.max(redstoneSignal - 5, 0);
            else
                redstoneSignal = Math.min(redstoneSignal + 5, 0);
        }

        if (prevRedstoneSignal != redstoneSignal) {
            prevRedstoneSignal = redstoneSignal;
            updateLinkState(0, Mth.clamp(redstoneSignal, 0, 15));
            sendData();
        }
    }

    @Override
    public void postTick(SimulationResults results) {
    }

    @Override
    public InteractionResult onInteract(ItemStack stack, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.getItem() instanceof WireSpoolItem ||
                stack.getItem() instanceof EmptySpoolItem ||
                stack.is(AllItems.WRENCH))
            return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (stack.is(AllBlocks.REDSTONE_LINK.asItem())) {
            if (!level.isClientSide() && player instanceof ServerPlayer && player.mayBuild())
                openHandledScreen((net.minecraft.server.level.ServerPlayer) player);
            return InteractionResult.SUCCESS;
        }

        if (stack.getItem() == type.item.asItem()) {
            style = Style.values()[(style.ordinal() + 1) % Style.values().length];
            prevLeverAngle = 0;
            leverAngle = 0;
            sendData();
            return InteractionResult.SUCCESS;
        }

        if (stack.has(DataComponents.DYE)) {
            color = stack.get(DataComponents.DYE);
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS);
            sendData();
            return InteractionResult.SUCCESS;
        }

        if (level.isClientSide()) {
            if (!CEEHoldInteractionHandler.isInteracting())
                CEEHoldInteractionHandler.startInteraction(new AnalogLeverHoldInteraction(pos, slot.ordinal(),
                        redstoneSignal));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void initialize() {
        updateLinkState(-1);
    }

    @Override
    public Level getLevel() {
        return level;
    }

    @Override
    public BlockPos getLocation() {
        return pos;
    }

    @Override
    public void onRemoved(Player player) {
        super.onRemoved(player);
        if (!level.isClientSide())
            removeLinkState(-1);
    }

    @Override
    public void read(CompoundTag tag, boolean clientPacket, HolderLookup.Provider registries) {
        returnToZero = tag.getBooleanOr("ReturnToZero", false);
        color = DyeColor.byName(tag.getStringOr("Color", ""), null);
        redstoneSignal = tag.getByteOr("RedstoneSignal", (byte) 0);
        style = Style.byId(tag.getStringOr("Style", ""));
        readLinkFrequencies(tag, registries);
    }

    @Override
    public void write(CompoundTag tag, boolean clientPacket, HolderLookup.Provider registries) {
        if (returnToZero)
            tag.putBoolean("ReturnToZero", true);
        if (redstoneSignal != 0)
            tag.putByte("RedstoneSignal", (byte) redstoneSignal);
        if (style != Style.LEVER)
            tag.putString("Style", style.getSerializedName());
        if (color != null)
            tag.putString("Color", color.getSerializedName());
        writeLinkFrequencies(tag, registries);
    }

    private boolean miniature() {
        return slot.fullWidth == 14;
    }

    ItemStack[] linkFrequencies = new ItemStack[] {ItemStack.EMPTY, ItemStack.EMPTY};

    @Override
    public ItemStack[] getLinkFrequencies() {
        return linkFrequencies;
    }

    ElectricalPanelLinkable[] linkables = new ElectricalPanelLinkable[] {new ElectricalPanelLinkable(this)};

    @Override
    public ElectricalPanelLinkable[] getLinkables() {
        return linkables;
    }

    @Override
    public int getAnalogState() {
        return redstoneSignal;
    }

    @Override
    public void setAnalogState(int state) {
        redstoneSignal = state;
    }

    private enum Style implements StringRepresentable {
        THROTTLE(CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER_METAL_THINGY,
                CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER_THROTTLE_HEAD,
                CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER_THROTTLE_HEAD_DYEABLE),
        LEVER(null,
                CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER_LEVER,
                CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER_LEVER_DYEABLE),
        BALL(CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER_METAL_THINGY,
                CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER_BALL_HEAD,
                CEEPartialModels.PANEL_ATTACHMENT_ANALOG_LEVER_BALL_HEAD_DYEABLE);

        @Nullable public final PartialModel lever;
        public final PartialModel leverHead;
        public final PartialModel leverHeadDyeable;

        Style(@Nullable PartialModel lever, PartialModel leverHead, PartialModel leverHeadDyeable) {
            this.lever = lever;
            this.leverHead = leverHead;
            this.leverHeadDyeable = leverHeadDyeable;
        }


        @Override
        public @NotNull String getSerializedName() {
            return Lang.asId(name());
        }

        public static Style byId(String id) {
            for (Style type : values())
                if (type.getSerializedName().equals(id))
                    return type;
            return LEVER;
        }
    }

    @Override
    public boolean hasReturnToZeroOption() {
        return true;
    }

    @Override
    public void setReturnToZero(boolean returnToZero) {
        this.returnToZero = returnToZero;
    }

    @Override
    public boolean getReturnToZero() {
        return returnToZero;
    }

    @Override
    public void setHoldStatus(boolean holding) {
        this.holding = holding;
    }
}
