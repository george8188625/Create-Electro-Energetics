package com.george_vi.electroenergetics.client;

import net.minecraft.util.LightCoordsUtil;

import com.george_vi.electroenergetics.config.CEEConfigs;
import com.george_vi.electroenergetics.foundation.QuadraticWireHelper;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNodeConnection;
import com.george_vi.electroenergetics.simulation.WireType;
import com.george_vi.electroenergetics.simulation.infrastructure.WireData;
import com.zurrtum.create.client.flywheel.api.visual.DynamicVisual;
import com.zurrtum.create.client.flywheel.api.visual.EffectVisual;
import com.zurrtum.create.client.flywheel.api.visual.LightUpdatedVisual;
import com.zurrtum.create.client.flywheel.api.visual.TickableVisual;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.lib.instance.InstanceTypes;
import com.zurrtum.create.client.flywheel.lib.instance.TransformedInstance;
import com.zurrtum.create.client.flywheel.lib.model.Models;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.flywheel.lib.visual.SimpleDynamicVisual;
import com.zurrtum.create.client.flywheel.lib.visual.SimpleTickableVisual;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class WireVisual implements EffectVisual<WireEffect>, LightUpdatedVisual, SimpleTickableVisual, SimpleDynamicVisual {
    private final InWorldNodeConnection connection;
    private final WireType wireType;
    private final WireData wireData;
    private final VisualizationContext visualizationContext;

    private double prevLength;
    private Vec3 prevPos1;
    private Vec3 prevPos2;
    private final List<TransformedInstance> instances = new ArrayList<>();
    private TransformedInstance startInstance;
    private TransformedInstance endInstance;

    final LongSet lightSections;

    public WireVisual(VisualizationContext visualizationContext, InWorldNodeConnection connection, WireType wireType, WireData wireData) {
        this.visualizationContext = visualizationContext;
        this.connection = connection;
        this.wireType = wireType;
        this.wireData = wireData;

        ClientLevel level = Minecraft.getInstance().level;
        Vec3 pos1 = connection.node1().getPosition(level);
        Vec3 pos2 = connection.node2().getPosition(level);

        if (pos1 == null || pos2 == null) {
            pos1 = Vec3.atCenterOf(connection.node1().sourcePos());
            pos2 = Vec3.atCenterOf(connection.node2().sourcePos());
        }
        double distance = pos1.distanceTo(pos2);

        lightSections = new LongOpenHashSet();
        PartialModel endpointModel = wireType.getEndPointModel();

        if (distance > 1000) {
            if (endpointModel != null) {
                startInstance = visualizationContext.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(endpointModel))
                        .createInstance();
                startInstance.setVisible(false);

                endInstance = visualizationContext.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(endpointModel))
                        .createInstance();
                endInstance.setVisible(false);
            }
            return; // Wire is wrong. It's going to be updated at some point.
        }
        int minSectionX = SectionPos.blockToSectionCoord(Math.min(pos1.x, pos2.x));
        int minSectionY = SectionPos.blockToSectionCoord(Math.min(pos1.y, pos2.y));
        int minSectionZ = SectionPos.blockToSectionCoord(Math.min(pos1.z, pos2.z));
        int maxSectionX = SectionPos.blockToSectionCoord(Math.max(pos1.x, pos2.x));
        int maxSectionY = SectionPos.blockToSectionCoord(Math.max(pos1.y, pos2.y));
        int maxSectionZ = SectionPos.blockToSectionCoord(Math.max(pos1.z, pos2.z));

        for (int x = minSectionX; x <= maxSectionX; x++)
            for (int y = minSectionY; y <= maxSectionY; y++)
                for (int z = minSectionZ; z <= maxSectionZ; z++)
                    lightSections.add(SectionPos.asLong(x, y, z));

        pos1 = pos1.subtract(visualizationContext.renderOrigin().getX(), visualizationContext.renderOrigin().getY(),
                visualizationContext.renderOrigin().getZ());
        pos2 = pos2.subtract(visualizationContext.renderOrigin().getX(), visualizationContext.renderOrigin().getY(),
                visualizationContext.renderOrigin().getZ());
        prevPos1 = pos1;
        prevPos2 = pos2;

        recreateInstances(0);
    }

    public void recreateInstances(float partialTick) {

        ClientLevel level = Minecraft.getInstance().level;
        assert level != null;

        Vec3 pos1 = connection.node1().getPosition(level, partialTick);
        Vec3 pos2 = connection.node2().getPosition(level, partialTick);

        if (pos1 == null || pos2 == null) {
            pos1 = Vec3.atCenterOf(connection.node1().sourcePos());
            pos2 = Vec3.atCenterOf(connection.node2().sourcePos());
        }

        boolean isFullyLoaded = connection.isFullyLoaded(level);

        // Check if chunks are loaded on the client
        boolean chunksLoaded = level.isLoaded(BlockPos.containing(pos1)) && level.isLoaded(BlockPos.containing(pos2));
        if (CEEConfigs.client().renderWiresOnUnloadedChunks.get())
            chunksLoaded = true;
        // Clear instances if not loaded
        if (!isFullyLoaded || !chunksLoaded) {
            if (!instances.isEmpty()) {
                for (TransformedInstance instance : instances)
                    instance.delete();
                instances.clear();
            }
            if (startInstance != null)
                startInstance.setVisible(false);
            if (endInstance != null)
                endInstance.setVisible(false);
            return;
        }

        pos1 = pos1.subtract(visualizationContext.renderOrigin().getX(), visualizationContext.renderOrigin().getY(), visualizationContext.renderOrigin().getZ());
        pos2 = pos2.subtract(visualizationContext.renderOrigin().getX(), visualizationContext.renderOrigin().getY(), visualizationContext.renderOrigin().getZ());

        if (pos1.equals(prevPos1) && pos2.equals(prevPos2) && prevLength == wireData.length)
            return;

        prevPos1 = pos1;
        prevPos2 = pos2;
        prevLength = wireData.length;

        double distance = pos1.distanceTo(pos2);
        List<Vec3> points = wireType.shouldScaleLast() ?
                QuadraticWireHelper.cablePoints(pos1, pos2, wireData.getSag(distance)) :
                QuadraticWireHelper.cablePointsRaw(pos1, pos2, wireData.getSag(distance));
        createWire(visualizationContext, wireType, points, pos2, level);

        PartialModel endpointModel = wireType.getEndPointModel();

        if (endpointModel == null)
            return;

        if (startInstance == null)
            startInstance = visualizationContext.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(endpointModel))
                    .createInstance();

        if (endInstance == null)
            endInstance = visualizationContext.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(endpointModel))
                    .createInstance();

        if (points.size() < 2) {
            startInstance.setVisible(false);
            endInstance.setVisible(false);
            return;
        }

        Vec3 start = points.get(0);
        BlockPos startBlockPos = BlockPos.containing(start);
        Vec3 startNext = points.get(1);
        BlockPos startNextBlockPos = BlockPos.containing(startNext);
        Vec3 end = pos2;
        BlockPos endBlockPos = BlockPos.containing(end);
        Vec3 endNext = points.get(points.size() - 1);
        BlockPos endNextBlockPos = BlockPos.containing(endNext);

        startInstance.setVisible(true);
        startInstance.setIdentityTransform()
                .translate(start)
                .rotateY((float) Mth.atan2(startNext.x() - start.x(), startNext.z() - start.z()))
                .rotateX(-(float) Mth.atan2(startNext.y - start.y, Math.hypot(startNext.x - start.x, startNext.z - start.z)))
                .rotateZ(0.001f)
                .light(startBlockPos.equals(startNextBlockPos) ? LightCoordsUtil.getLightCoords(level, startNextBlockPos) :
                        WireRenderer.maxLightLevel(LightCoordsUtil.getLightCoords(level, startNextBlockPos),
                                LightCoordsUtil.getLightCoords(level, startBlockPos)))
                .setChanged();

        endInstance.setVisible(true);
        endInstance.setIdentityTransform()
                .translate(end)
                .rotateY((float) Mth.atan2(endNext.x() - end.x(), endNext.z() - end.z()))
                .rotateX(-(float) Mth.atan2(endNext.y - end.y, Math.hypot(endNext.x - end.x, endNext.z - end.z)))
                .rotateZ(0.001f)
                .light(endBlockPos.equals(endNextBlockPos) ? LightCoordsUtil.getLightCoords(level, endNextBlockPos) :
                        WireRenderer.maxLightLevel(LightCoordsUtil.getLightCoords(level, endNextBlockPos),
                                LightCoordsUtil.getLightCoords(level, endBlockPos)))
                .setChanged();

    }

    @Override
    public void update(float partialTick) {
//        recreateInstances(partialTick);
    }

    @Override
    public void delete() {
        for (TransformedInstance instance : instances)
            instance.delete();

        instances.clear();
        if (startInstance != null)
            startInstance.delete();
        if (endInstance != null)
            endInstance.delete();
    }

    @Override
    public void updateLight(float partialTick) {
        // forces it to recreate the wires on the next frame.
        prevLength = -1;
    }

    private void createWire(VisualizationContext visualizationContext, WireType wireType, List<Vec3> points, Vec3 pos2,
                            ClientLevel level) {
        // The reason that it doesn't remove instances here, is it's not safe to do this here. It just sets to invisible.
        boolean renderEnds = wireType.shouldScaleLast();
        int usedInstances = 0;
        for (int i = 0; i < points.size(); i++) {
            usedInstances++;
            Vec3 point = points.get(i);
            Vec3 nextPoint = i == points.size() - 1 ? pos2 : points.get(i + 1);
            TransformedInstance instance;

            if (i >= instances.size()) {
                instance = visualizationContext.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(wireType.getModel()))
                        .createInstance();
                instances.add(instance);
            } else
                instance = instances.get(i);

            BlockPos pointBlockPos = BlockPos.containing(point).offset(visualizationContext.renderOrigin());
            BlockPos nextBlockPos = BlockPos.containing(nextPoint).offset(visualizationContext.renderOrigin());
            BlockPos middleBlockPos = BlockPos.containing(point.add(nextPoint).multiply(0.5, 0.5, 0.5)).offset(visualizationContext.renderOrigin());
            if (!renderEnds && (i == 0 || i == points.size() - 1)) {
                instance.setVisible(false);
                continue;
            }
            instance.setVisible(true);
            instance.setIdentityTransform()
                    .translate(point)
                    .rotateY((float) Mth.atan2(nextPoint.x() - point.x(), nextPoint.z() - point.z()))
                    .rotateX(-(float) Mth.atan2(nextPoint.y - point.y, Math.hypot(nextPoint.x - point.x, nextPoint.z - point.z)))
                    .rotateZ(0.001f)
                    .scaleZ((float) (point.distanceTo(nextPoint) * 2) + 0.02f)
                    .light(pointBlockPos.equals(nextBlockPos) ? LightCoordsUtil.getLightCoords(level, middleBlockPos) :
                            WireRenderer.maxLightLevel(LightCoordsUtil.getLightCoords(level, pointBlockPos),
                                    LightCoordsUtil.getLightCoords(level, nextBlockPos)))
                    .setChanged();
        }
        for (int i = usedInstances; i < instances.size(); i++) {
            instances.get(i).setVisible(false);
            instances.get(i).setChanged();
        }
    }

    @Override
    public void setSectionCollector(SectionCollector collector) {
        collector.sections(lightSections);
    }

    @Override
    public void tick(TickableVisual.Context context) {
//        update(0);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        recreateInstances(ctx.partialTick());
    }
}
